import hmac
import logging
import time
from flask import Flask, g, jsonify, request
from werkzeug.exceptions import HTTPException, RequestEntityTooLarge

from config import (
    AI_ALLOWED_CLIENT_IPS,
    AI_HOST,
    AI_INTERNAL_TOKEN,
    AI_PORT,
    AI_REQUIRE_INTERNAL_AUTH,
    APP_ENV,
    DEBUG_MODE,
    MAX_CONTENT_LENGTH_BYTES,
)
from routes import complaint_bp, health_bp, train_bp
from schemas import normalize_request_id
from services.model_service import ModelUnavailableError, load_models


def configure_logging():
    logging.basicConfig(
        level=logging.INFO,
        format="%(asctime)s level=%(levelname)s logger=%(name)s %(message)s",
    )


def _extract_client_ip() -> str:
    return (request.remote_addr or "").strip()


def _is_authorized_service_request() -> bool:
    expected_token = app.config.get("AI_INTERNAL_TOKEN", "")
    require_token = bool(app.config.get("AI_REQUIRE_INTERNAL_AUTH", False)) or bool(expected_token)

    if require_token:
        if not expected_token:
            return False
        provided = (request.headers.get("X-Internal-Token") or "").strip()
        return bool(provided) and hmac.compare_digest(provided, expected_token)

    allowed_ips = app.config.get("AI_ALLOWED_CLIENT_IPS", set())
    client_ip = _extract_client_ip()
    return client_ip in allowed_ips


configure_logging()
logger = logging.getLogger("complaint_ai.app")

app = Flask(__name__)
app.config["JSON_SORT_KEYS"] = False
app.config["MAX_CONTENT_LENGTH"] = MAX_CONTENT_LENGTH_BYTES
app.config["AI_INTERNAL_TOKEN"] = AI_INTERNAL_TOKEN
app.config["AI_REQUIRE_INTERNAL_AUTH"] = AI_REQUIRE_INTERNAL_AUTH
app.config["AI_ALLOWED_CLIENT_IPS"] = AI_ALLOWED_CLIENT_IPS
app.config["AI_ALLOW_RETRAIN"] = False


def initialize_models_at_startup(allow_train_fallback: bool = False) -> bool:
    try:
        load_models(allow_train_fallback=allow_train_fallback)
        logger.info("event=models_loaded_startup")
        return True
    except ModelUnavailableError as exc:
        logger.warning("event=models_not_loaded_startup reason=%s", str(exc))
        return False


@app.before_request
def enforce_service_boundary():
    g.request_started_at = time.monotonic()
    g.request_id = normalize_request_id(request.headers.get("X-Request-Id"))

    if request.path.startswith("/api/"):
        if not _is_authorized_service_request():
            logger.warning(
                "event=unauthorized_api_request request_id=%s method=%s path=%s client_ip=%s",
                g.request_id,
                request.method,
                request.path,
                _extract_client_ip(),
            )
            return jsonify({"error": "Unauthorized service access", "request_id": g.request_id}), 401
    return None


@app.after_request
def log_request_summary(response):
    req_id = getattr(g, "request_id", None)
    if req_id:
        response.headers["X-Request-Id"] = req_id

    elapsed_ms = 0
    if hasattr(g, "request_started_at"):
        elapsed_ms = int((time.monotonic() - g.request_started_at) * 1000)

    logger.info(
        "event=http_request request_id=%s method=%s path=%s status=%s duration_ms=%s",
        req_id,
        request.method,
        request.path,
        response.status_code,
        elapsed_ms,
    )
    return response


@app.errorhandler(RequestEntityTooLarge)
def handle_payload_too_large(_err):
    req_id = getattr(g, "request_id", None)
    return jsonify({"error": "Request payload exceeds maximum allowed size", "request_id": req_id}), 413


@app.errorhandler(HTTPException)
def handle_http_exception(err):
    req_id = getattr(g, "request_id", None)
    return jsonify({"error": err.description or "HTTP error", "request_id": req_id}), err.code or 400


@app.errorhandler(Exception)
def handle_unexpected_exception(err):
    req_id = getattr(g, "request_id", None)
    logger.error("event=unhandled_exception request_id=%s type=%s", req_id, type(err).__name__)
    return jsonify({"error": "Internal server error", "request_id": req_id}), 500


app.register_blueprint(health_bp)
app.register_blueprint(complaint_bp)
app.register_blueprint(train_bp)

if __name__ == "__main__":
    initialize_models_at_startup(allow_train_fallback=False)
    logger.info("event=ai_service_starting env=%s debug=%s host=%s port=%s", APP_ENV, DEBUG_MODE, AI_HOST, AI_PORT)
    app.run(host=AI_HOST, port=AI_PORT, debug=DEBUG_MODE)

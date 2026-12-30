from flask import Blueprint, jsonify

from services.model_service import are_models_ready, get_model_status
from utils.helpers import utc_now

health_bp = Blueprint("health", __name__)


@health_bp.route("/health", methods=["GET"])
def health():
    model_status = get_model_status()
    ready = model_status["models_loaded"]
    return jsonify(
        {
            "status": "ok" if ready else "degraded",
            "ready": ready,
            "service": "complaint-ai-service",
            "time": utc_now(),
            "models": model_status,
        }
    ), 200


@health_bp.route("/ready", methods=["GET"])
def readiness():
    ready = are_models_ready()
    return jsonify(
        {
            "ready": ready,
            "models": get_model_status(),
            "time": utc_now(),
        }
    ), (200 if ready else 503)

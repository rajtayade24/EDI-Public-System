import logging
import time
from flask import Blueprint, g, jsonify, request
from werkzeug.exceptions import HTTPException

from schemas import PayloadValidationError, build_analyze_response, normalize_request_id, parse_analyze_request
from services.fraud_service import classify_fraud, fraud_detection
from services.image_service import validate_image_upload
from services.model_service import ModelUnavailableError
from services.nlp_service import analyze_complaint

complaint_bp = Blueprint("complaint", __name__)
logger = logging.getLogger("complaint_ai.complaints")


@complaint_bp.route("/api/complaints/analyze", methods=["POST"])
def analyze():
    started_at = time.monotonic()
    req_id = getattr(g, "request_id", None) or normalize_request_id(request.headers.get("X-Request-Id"))

    try:
        req = parse_analyze_request(request.form, req_id)
        req_id = req.request_id
        g.request_id = req_id

        file = request.files.get("image")
        image_provided = bool(file and getattr(file, "filename", ""))
        image_validated = False

        if image_provided:
            validate_image_upload(file)
            image_validated = True

        risk_score, risk_flags = fraud_detection(file if image_provided else None, req.complaint_text)
        risk_level = classify_fraud(risk_score)
        result = analyze_complaint(req.complaint_text)

        duration_ms = int((time.monotonic() - started_at) * 1000)

        logger.info(
            "event=complaint_analyzed request_id=%s department=%s priority=%s risk_level=%s manual_review=%s duration_ms=%s",
            req_id,
            result.get("department"),
            result.get("priority"),
            risk_level,
            risk_level in {"HIGH_RISK", "MEDIUM_RISK"},
            duration_ms,
        )

        payload = build_analyze_response(
            req=req,
            analysis=result,
            risk_score=risk_score,
            risk_level=risk_level,
            risk_flags=risk_flags,
            duration_ms=duration_ms,
            image_provided=image_provided,
            image_validated=image_validated,
        )
        return jsonify(payload), 200

    except HTTPException:
        raise
    except PayloadValidationError as err:
        logger.warning(
            "event=complaint_validation_failed request_id=%s status=%s reason=%s",
            req_id,
            err.status_code,
            err.message,
        )
        return jsonify({"error": err.message, "request_id": req_id}), err.status_code
    except ModelUnavailableError:
        logger.error("event=model_unavailable request_id=%s", req_id)
        return jsonify({"error": "AI prediction models are currently unavailable", "request_id": req_id}), 503
    except ValueError as err:
        logger.warning("event=complaint_bad_input request_id=%s reason=%s", req_id, str(err))
        return jsonify({"error": str(err), "request_id": req_id}), 400
    except Exception as exc:
        logger.error("event=analyze_failed request_id=%s error_type=%s", req_id, type(exc).__name__)
        return jsonify({"error": "Complaint analysis failed", "request_id": req_id}), 500

import logging
import os
from flask import Blueprint, current_app, g, jsonify, request

from config import AI_ALLOW_RETRAIN
from services.model_service import get_retrain_job, start_retrain_job

train_bp = Blueprint("train", __name__)
logger = logging.getLogger("complaint_ai.train")


def _retrain_enabled() -> bool:
    allow_env = os.environ.get("AI_ALLOW_RETRAIN", str(AI_ALLOW_RETRAIN)).strip().lower() == "true"
    allow_cfg = bool(current_app.config.get("AI_ALLOW_RETRAIN", False))
    return allow_env or allow_cfg


@train_bp.route("/api/train", methods=["POST"])
def train():
    req_id = getattr(g, "request_id", None)
    if not _retrain_enabled():
        logger.warning("event=retrain_blocked request_id=%s", req_id)
        return jsonify({"error": "Model retraining is disabled", "request_id": req_id}), 403

    sync_mode = (request.args.get("sync") or "false").strip().lower() == "true"
    job, already_running = start_retrain_job(sync=sync_mode)
    if already_running or job is None:
        return jsonify({"error": "Model retraining job already in progress", "request_id": req_id}), 409

    status_code = 200 if sync_mode and job.get("status") == "COMPLETED" else 202
    response_body = dict(job)
    response_body["request_id"] = req_id
    return jsonify(response_body), status_code


@train_bp.route("/api/train/status/<job_id>", methods=["GET"])
def train_status(job_id: str):
    req_id = getattr(g, "request_id", None)
    if not _retrain_enabled():
        return jsonify({"error": "Model retraining is disabled", "request_id": req_id}), 403

    job = get_retrain_job(job_id)
    if job is None:
        return jsonify({"error": "Retrain job not found", "request_id": req_id}), 404

    response_body = dict(job)
    response_body["request_id"] = req_id
    return jsonify(response_body), 200

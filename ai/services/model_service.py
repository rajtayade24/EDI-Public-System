import logging
import threading
import uuid
from datetime import datetime, timezone
from typing import Any, Dict, Optional, Tuple

import joblib
from sklearn.ensemble import RandomForestClassifier
from sklearn.feature_extraction.text import TfidfVectorizer
from sklearn.metrics import accuracy_score, f1_score, precision_score, recall_score
from sklearn.model_selection import train_test_split
from sklearn.pipeline import Pipeline
from sklearn.svm import LinearSVC

from config import (
    DEPARTMENT_MODEL_PATH,
    DEPARTMENT_MODEL_VERSION,
    PRIORITY_MODEL_PATH,
    PRIORITY_MODEL_VERSION,
)
from models.training_data import complaint_training_data

logger = logging.getLogger("complaint_ai.models")

_MODEL_LOCK = threading.RLock()
_DEPARTMENT_MODEL: Optional[Pipeline] = None
_PRIORITY_MODEL: Optional[Pipeline] = None

_JOB_LOCK = threading.Lock()
_RETRAIN_JOBS: Dict[str, Dict[str, Any]] = {}
_RETRAIN_IN_PROGRESS = False


class ModelUnavailableError(RuntimeError):
    """Raised when required ML model artifacts have not been loaded."""


def _utc_iso() -> str:
    return datetime.now(timezone.utc).isoformat()


def train_department_model() -> Dict[str, Any]:
    df = complaint_training_data()

    X_train, X_test, y_train, y_test = train_test_split(
        df["combined_text"],
        df["category_primary"],
        test_size=0.2,
        random_state=42,
        stratify=df["category_primary"],
    )

    model = Pipeline([
        ("tfidf", TfidfVectorizer(ngram_range=(1, 2), max_features=10000)),
        ("clf", LinearSVC()),
    ])

    model.fit(X_train, y_train)
    predictions = model.predict(X_test)

    accuracy = accuracy_score(y_test, predictions)
    precision = precision_score(y_test, predictions, average="weighted", zero_division=0)
    recall = recall_score(y_test, predictions, average="weighted", zero_division=0)
    f1 = f1_score(y_test, predictions, average="weighted", zero_division=0)

    joblib.dump(model, DEPARTMENT_MODEL_PATH)

    return {
        "model": model,
        "version": DEPARTMENT_MODEL_VERSION,
        "accuracy": round(accuracy, 4),
        "precision": round(precision, 4),
        "recall": round(recall, 4),
        "f1": round(f1, 4),
        "train_size": len(X_train),
        "test_size": len(X_test),
    }


def train_priority_model() -> Dict[str, Any]:
    df = complaint_training_data()

    X_train, X_test, y_train, y_test = train_test_split(
        df["combined_text"],
        df["priority"],
        test_size=0.2,
        random_state=42,
        stratify=df["priority"],
    )

    model = Pipeline([
        ("tfidf", TfidfVectorizer(ngram_range=(1, 2), max_features=10000)),
        ("clf", RandomForestClassifier(n_estimators=300, random_state=42, class_weight="balanced")),
    ])

    model.fit(X_train, y_train)
    predictions = model.predict(X_test)

    accuracy = accuracy_score(y_test, predictions)
    precision = precision_score(y_test, predictions, average="weighted", zero_division=0)
    recall = recall_score(y_test, predictions, average="weighted", zero_division=0)
    f1 = f1_score(y_test, predictions, average="weighted", zero_division=0)

    joblib.dump(model, PRIORITY_MODEL_PATH)

    return {
        "model": model,
        "version": PRIORITY_MODEL_VERSION,
        "accuracy": round(accuracy, 4),
        "precision": round(precision, 4),
        "recall": round(recall, 4),
        "f1": round(f1, 4),
        "train_size": len(X_train),
        "test_size": len(X_test),
    }


def load_models(allow_train_fallback: bool = False) -> Tuple[Pipeline, Pipeline]:
    """Load persisted model artifacts explicitly without unexpected import-time training."""
    global _DEPARTMENT_MODEL, _PRIORITY_MODEL

    with _MODEL_LOCK:
        if DEPARTMENT_MODEL_PATH.exists():
            dept_model = joblib.load(DEPARTMENT_MODEL_PATH)
        elif allow_train_fallback:
            logger.warning("event=model_missing_train_fallback target=department")
            dept_model = train_department_model()["model"]
        else:
            raise ModelUnavailableError("Department model artifact is not available")

        if PRIORITY_MODEL_PATH.exists():
            priority_model = joblib.load(PRIORITY_MODEL_PATH)
        elif allow_train_fallback:
            logger.warning("event=model_missing_train_fallback target=priority")
            priority_model = train_priority_model()["model"]
        else:
            raise ModelUnavailableError("Priority model artifact is not available")

        _DEPARTMENT_MODEL = dept_model
        _PRIORITY_MODEL = priority_model
        return _DEPARTMENT_MODEL, _PRIORITY_MODEL


def get_loaded_models() -> Tuple[Pipeline, Pipeline]:
    with _MODEL_LOCK:
        if _DEPARTMENT_MODEL is None or _PRIORITY_MODEL is None:
            return load_models(allow_train_fallback=False)
        return _DEPARTMENT_MODEL, _PRIORITY_MODEL


def are_models_ready() -> bool:
    with _MODEL_LOCK:
        return _DEPARTMENT_MODEL is not None and _PRIORITY_MODEL is not None


def get_model_status() -> Dict[str, Any]:
    return {
        "models_loaded": are_models_ready(),
        "department_artifact_exists": DEPARTMENT_MODEL_PATH.exists(),
        "priority_artifact_exists": PRIORITY_MODEL_PATH.exists(),
        "department_model_version": DEPARTMENT_MODEL_VERSION,
        "priority_model_version": PRIORITY_MODEL_VERSION,
        "calibration_implemented": False,
    }


def start_retrain_job(sync: bool = False) -> Tuple[Optional[Dict[str, Any]], bool]:
    """
    Launch an asynchronous retraining job (or execute inline when sync=True).
    Returns (job_dict, conflict_already_running).
    """
    global _RETRAIN_IN_PROGRESS

    with _JOB_LOCK:
        if _RETRAIN_IN_PROGRESS:
            return None, True
        _RETRAIN_IN_PROGRESS = True
        job_id = f"TRN-{uuid.uuid4().hex[:12].upper()}"
        job: Dict[str, Any] = {
            "job_id": job_id,
            "status": "QUEUED",
            "created_at": _utc_iso(),
            "started_at": None,
            "completed_at": None,
            "metrics": None,
            "error": None,
        }
        _RETRAIN_JOBS[job_id] = job

    def _run():
        global _RETRAIN_IN_PROGRESS, _DEPARTMENT_MODEL, _PRIORITY_MODEL
        with _JOB_LOCK:
            _RETRAIN_JOBS[job_id]["status"] = "RUNNING"
            _RETRAIN_JOBS[job_id]["started_at"] = _utc_iso()

        try:
            dept = train_department_model()
            priority = train_priority_model()

            with _MODEL_LOCK:
                _DEPARTMENT_MODEL = dept["model"]
                _PRIORITY_MODEL = priority["model"]

            metrics = {
                "departmentModel": {
                    "algorithm": "LinearSVC",
                    "version": DEPARTMENT_MODEL_VERSION,
                    "accuracy": dept["accuracy"],
                    "precision": dept["precision"],
                    "recall": dept["recall"],
                    "f1Score": dept["f1"],
                    "trainingSamples": dept["train_size"],
                    "testingSamples": dept["test_size"],
                },
                "priorityModel": {
                    "algorithm": "RandomForest",
                    "version": PRIORITY_MODEL_VERSION,
                    "accuracy": priority["accuracy"],
                    "precision": priority["precision"],
                    "recall": priority["recall"],
                    "f1Score": priority["f1"],
                    "trainingSamples": priority["train_size"],
                    "testingSamples": priority["test_size"],
                },
            }

            with _JOB_LOCK:
                _RETRAIN_JOBS[job_id]["status"] = "COMPLETED"
                _RETRAIN_JOBS[job_id]["completed_at"] = _utc_iso()
                _RETRAIN_JOBS[job_id]["metrics"] = metrics

            logger.info("event=models_retrained job_id=%s", job_id)
        except Exception as exc:
            logger.error("event=retrain_failed job_id=%s error_type=%s", job_id, type(exc).__name__)
            with _JOB_LOCK:
                _RETRAIN_JOBS[job_id]["status"] = "FAILED"
                _RETRAIN_JOBS[job_id]["completed_at"] = _utc_iso()
                _RETRAIN_JOBS[job_id]["error"] = "Model retraining failed"
        finally:
            with _JOB_LOCK:
                _RETRAIN_IN_PROGRESS = False

    if sync:
        _run()
    else:
        thread = threading.Thread(target=_run, daemon=True, name=f"ai-retrain-{job_id}")
        thread.start()

    with _JOB_LOCK:
        return dict(_RETRAIN_JOBS[job_id]), False


def get_retrain_job(job_id: str) -> Optional[Dict[str, Any]]:
    with _JOB_LOCK:
        job = _RETRAIN_JOBS.get(job_id)
        return dict(job) if job is not None else None

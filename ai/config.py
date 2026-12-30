import os
from pathlib import Path

BASE_DIR = Path(__file__).resolve().parent

DATA_DIR = BASE_DIR / "dataset"
ARTIFACT_DIR = BASE_DIR / "artifacts"

DATASET_PATH = DATA_DIR / "raw" / "complaints.csv"

DEPARTMENT_MODEL_PATH = ARTIFACT_DIR / "department_model.joblib"
PRIORITY_MODEL_PATH = ARTIFACT_DIR / "priority_model.joblib"

DEPARTMENT_MODEL_VERSION = os.environ.get("AI_DEPARTMENT_MODEL_VERSION", "linearsvc-tfidf-v1")
PRIORITY_MODEL_VERSION = os.environ.get("AI_PRIORITY_MODEL_VERSION", "rf-tfidf-v1")
SENTIMENT_MODEL_NAME = os.environ.get("AI_SENTIMENT_MODEL", "cardiffnlp/twitter-roberta-base-sentiment")

ALLOWED_EXTENSIONS = {"png", "jpg", "jpeg", "webp"}
ALLOWED_IMAGE_FORMATS = {"PNG", "JPEG", "WEBP"}
MIN_IMAGE_DIMENSION = int(os.environ.get("AI_MIN_IMAGE_DIMENSION", "200"))
MAX_IMAGE_DIMENSION = int(os.environ.get("AI_MAX_IMAGE_DIMENSION", "5000"))
MAX_FILE_SIZE_MB = int(os.environ.get("AI_MAX_FILE_SIZE_MB", "5"))
MAX_CONTENT_LENGTH_BYTES = int(os.environ.get("AI_MAX_CONTENT_LENGTH_MB", "10")) * 1024 * 1024

MIN_COMPLAINT_TEXT_LEN = int(os.environ.get("AI_MIN_COMPLAINT_TEXT_LEN", "3"))
MAX_COMPLAINT_TEXT_LEN = int(os.environ.get("AI_MAX_COMPLAINT_TEXT_LEN", "3000"))
MAX_LOCATION_HINT_LEN = int(os.environ.get("AI_MAX_LOCATION_HINT_LEN", "255"))

APP_ENV = os.environ.get("FLASK_ENV", os.environ.get("APP_ENV", "production")).strip().lower()
IS_LOCAL_DEV = APP_ENV in {"dev", "development", "local"}
DEBUG_MODE = IS_LOCAL_DEV and os.environ.get("FLASK_DEBUG", "false").strip().lower() == "true"

AI_HOST = os.environ.get("AI_HOST", "127.0.0.1")
AI_PORT = int(os.environ.get("AI_PORT", "5000"))

# Service-to-service access restriction
AI_INTERNAL_TOKEN = os.environ.get("AI_INTERNAL_TOKEN", "").strip()
AI_REQUIRE_INTERNAL_AUTH = os.environ.get("AI_REQUIRE_INTERNAL_AUTH", "false").strip().lower() == "true"
AI_ALLOWED_CLIENT_IPS = {
    ip.strip()
    for ip in os.environ.get("AI_ALLOWED_CLIENT_IPS", "127.0.0.1,::1").split(",")
    if ip.strip()
}

# Retraining disabled by default outside explicit administrative configuration
AI_ALLOW_RETRAIN = os.environ.get("AI_ALLOW_RETRAIN", "false").strip().lower() == "true"

DATA_DIR.mkdir(exist_ok=True)
ARTIFACT_DIR.mkdir(exist_ok=True)

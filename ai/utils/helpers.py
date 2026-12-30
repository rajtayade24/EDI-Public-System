import re
import uuid
from datetime import datetime, timezone
from typing import Any

def utc_now() -> str:
    return datetime.now(timezone.utc).isoformat()

def clean_text(text: str) -> str:
    text = (text or "").lower()
    text = re.sub(r"\d+", " ", text)
    text = re.sub(r"[^a-zA-Z\u0900-\u097F\s]", " ", text)
    text = re.sub(r"\s+", " ", text).strip()
    return text

def safe_float(value: Any, default: float = 0.0) -> float:
    try:
        return float(value)
    except Exception:
        return default

def generate_complaint_id() -> str:
    return f"CMP-{uuid.uuid4().hex[:12].upper()}"

def allowed_file(filename: str, allowed_extensions: set[str]) -> bool:
    return "." in filename and filename.rsplit(".", 1)[1].lower() in allowed_extensions

def derive_priority_from_row(status: str, text: str, comment_count: Any) -> str:
    status = (status or "").strip().lower()
    text = (text or "").lower()
    count = safe_float(comment_count, 0)

    high_keywords = {
        "urgent", "immediately", "asap", "danger", "accident", "critical",
        "severe", "broken", "leakage", "fire", "flood", "unsafe", "collapse",
        "pothole", "power cut", "street light not working", "water supply not working"
    }

    medium_keywords = {
        "garbage", "street light", "road", "drainage", "parking", "dogs", "mosquito"
    }

    if any(k in text for k in high_keywords):
        return "high"

    if status in {"open", "on-the-job", "re-opened", "under_review"}:
        if count >= 5:
            return "high"
        if any(k in text for k in medium_keywords):
            return "medium"
        return "medium"

    if status == "resolved":
        return "low"

    if status == "rejected":
        return "low"

    return "medium"
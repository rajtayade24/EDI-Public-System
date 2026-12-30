import math
import re
import uuid
from dataclasses import dataclass
from typing import Any, Dict, List, Optional

from config import (
    DEPARTMENT_MODEL_VERSION,
    MAX_COMPLAINT_TEXT_LEN,
    MAX_LOCATION_HINT_LEN,
    MIN_COMPLAINT_TEXT_LEN,
    PRIORITY_MODEL_VERSION,
    SENTIMENT_MODEL_NAME,
)
from utils.helpers import utc_now

_REQUEST_ID_PATTERN = re.compile(r"^[A-Za-z0-9_.-]{1,64}$")
_UNSAFE_TEXT_PATTERN = re.compile(r"[\x00-\x08\x0b\x0c\x0e-\x1f\x7f<>]")


class PayloadValidationError(ValueError):
    def __init__(self, message: str, status_code: int = 400):
        super().__init__(message)
        self.message = message
        self.status_code = status_code


@dataclass(frozen=True)
class AnalyzeComplaintRequest:
    request_id: str
    complaint_text: str
    latitude: Optional[float]
    longitude: Optional[float]
    location_hint: Optional[str]


def normalize_request_id(candidate: Optional[str]) -> str:
    raw = (candidate or "").strip()
    if raw and _REQUEST_ID_PATTERN.match(raw):
        return raw
    return f"req-{uuid.uuid4().hex[:16]}"


def _parse_coordinate(raw: Optional[str], field_name: str, min_val: float, max_val: float) -> Optional[float]:
    if raw is None:
        return None
    stripped = str(raw).strip()
    if not stripped:
        return None
    try:
        value = float(stripped)
    except (TypeError, ValueError):
        raise PayloadValidationError(f"{field_name} must be a valid number")

    if math.isnan(value) or math.isinf(value) or value < min_val or value > max_val:
        raise PayloadValidationError(f"{field_name} must be between {min_val} and {max_val}")
    return value


def parse_analyze_request(form_data: Any, header_request_id: Optional[str] = None) -> AnalyzeComplaintRequest:
    req_id = normalize_request_id(form_data.get("request_id") or header_request_id)

    complaint_text = (form_data.get("complaint_text") or "").strip()
    if not complaint_text:
        raise PayloadValidationError("complaint_text is required")
    if len(complaint_text) < MIN_COMPLAINT_TEXT_LEN:
        raise PayloadValidationError(
            f"complaint_text must be at least {MIN_COMPLAINT_TEXT_LEN} characters"
        )
    if len(complaint_text) > MAX_COMPLAINT_TEXT_LEN:
        raise PayloadValidationError(
            f"complaint_text must not exceed {MAX_COMPLAINT_TEXT_LEN} characters"
        )
    if _UNSAFE_TEXT_PATTERN.search(complaint_text):
        raise PayloadValidationError("complaint_text contains unsupported control characters or angle brackets")

    latitude = _parse_coordinate(form_data.get("latitude"), "latitude", -90.0, 90.0)
    longitude = _parse_coordinate(form_data.get("longitude"), "longitude", -180.0, 180.0)

    location_hint_raw = form_data.get("location_hint")
    location_hint: Optional[str] = None
    if location_hint_raw is not None:
        trimmed = str(location_hint_raw).strip()
        if trimmed:
            if len(trimmed) > MAX_LOCATION_HINT_LEN:
                raise PayloadValidationError(
                    f"location_hint must not exceed {MAX_LOCATION_HINT_LEN} characters"
                )
            if _UNSAFE_TEXT_PATTERN.search(trimmed):
                raise PayloadValidationError("location_hint contains unsupported characters")
            location_hint = trimmed

    return AnalyzeComplaintRequest(
        request_id=req_id,
        complaint_text=complaint_text,
        latitude=latitude,
        longitude=longitude,
        location_hint=location_hint,
    )


def build_analyze_response(
    *,
    req: AnalyzeComplaintRequest,
    analysis: Dict[str, Any],
    risk_score: int,
    risk_level: str,
    risk_flags: List[str],
    duration_ms: int,
    image_provided: bool,
    image_validated: bool,
) -> Dict[str, Any]:
    manual_review_recommended = risk_level in {"HIGH_RISK", "MEDIUM_RISK"}

    return {
        "request_id": req.request_id,
        "complaint_text": req.complaint_text,
        "analysis": analysis,
        "risk_assessment": {
            "risk_score": risk_score,
            "risk_level": risk_level,
            "risk_flags": risk_flags,
            "manual_review_recommended": manual_review_recommended,
            "advisory_only": True,
            "rejection_permitted": False,
        },
        # Backward-compatible top-level advisory aliases
        "risk_score": risk_score,
        "risk_level": risk_level,
        "risk_flags": risk_flags,
        "fraud_score": risk_score,
        "fraud_level": risk_level,
        "fraud_flags": risk_flags,
        "manual_review_recommended": manual_review_recommended,
        "advisory_only": True,
        "model_metadata": {
            "department_model_version": DEPARTMENT_MODEL_VERSION,
            "priority_model_version": PRIORITY_MODEL_VERSION,
            "sentiment_model": SENTIMENT_MODEL_NAME,
            "calibration_implemented": False,
            "calibrated_probabilities": None,
        },
        "processing_metadata": {
            "request_id": req.request_id,
            "processed_at": utc_now(),
            "duration_ms": duration_ms,
            "image_provided": image_provided,
            "image_validated": image_validated,
        },
        "location": {
            "latitude": req.latitude,
            "longitude": req.longitude,
            "location_hint": req.location_hint,
        },
    }

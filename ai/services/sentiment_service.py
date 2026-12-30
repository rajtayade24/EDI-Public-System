import logging
import threading
from typing import Any, Dict, Optional

from config import SENTIMENT_MODEL_NAME

logger = logging.getLogger("complaint_ai.sentiment")

_SENTIMENT_LOCK = threading.Lock()
_SENTIMENT_MODEL: Optional[Any] = None


def initialize_sentiment_model():
    global _SENTIMENT_MODEL
    with _SENTIMENT_LOCK:
        if _SENTIMENT_MODEL is None:
            from transformers import pipeline

            _SENTIMENT_MODEL = pipeline(
                "sentiment-analysis",
                model=SENTIMENT_MODEL_NAME,
            )
    return _SENTIMENT_MODEL


def get_sentiment_model():
    if _SENTIMENT_MODEL is None:
        return initialize_sentiment_model()
    return _SENTIMENT_MODEL


def map_sentiment_output(result: Dict[str, Any]) -> Dict[str, Any]:
    raw_label = str((result or {}).get("label", "")).lower()
    score = float((result or {}).get("score", 0.0))

    if "label_0" in raw_label or "negative" in raw_label or raw_label == "0":
        mapped_label = "negative"
        mapped_score = -score
    elif "label_2" in raw_label or "positive" in raw_label or raw_label == "2":
        mapped_label = "positive"
        mapped_score = score
    else:
        mapped_label = "neutral"
        mapped_score = 0.0

    return {
        "label": mapped_label,
        "score": round(mapped_score, 4),
    }


def sentiment_analysis(text: str) -> Dict[str, Any]:
    if not text or not text.strip():
        return {"label": "neutral", "score": 0.0}

    try:
        model = get_sentiment_model()
        result = model(text[:512])[0]
        return map_sentiment_output(result)
    except Exception as exc:
        logger.warning("event=sentiment_fallback error_type=%s", type(exc).__name__)
        return {"label": "neutral", "score": 0.0}

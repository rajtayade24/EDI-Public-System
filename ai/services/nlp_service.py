from typing import Any, Dict

from services.model_service import ModelUnavailableError, get_loaded_models
from services.sentiment_service import sentiment_analysis
from utils.helpers import clean_text

URGENCY_KEYWORDS = {
    "urgent", "immediately", "asap", "danger", "critical",
    "severe", "broken", "leakage", "accident", "fire", "flood",
    "unsafe", "fatal", "emergency", "collapse", "stink",
}


def analyze_complaint(text: str) -> Dict[str, Any]:
    cleaned = clean_text(text)

    if not cleaned:
        raise ValueError("complaint_text must contain analyzable text")

    dept_model, priority_model = get_loaded_models()
    if dept_model is None or priority_model is None:
        raise ModelUnavailableError("Prediction models are not loaded")

    department = str(dept_model.predict([cleaned])[0])
    sentiment = sentiment_analysis(text)
    priority_pred = str(priority_model.predict([cleaned])[0]).lower()

    tokens = set(cleaned.split())
    keyword_hits = sorted(list(tokens.intersection(URGENCY_KEYWORDS)))

    # Advisory priority logic combining classifier output, urgency terms, and sentiment polarity
    if keyword_hits:
        priority = "high"
    elif sentiment["label"] == "negative" and sentiment["score"] <= -0.85:
        priority = "high"
    elif sentiment["label"] == "negative" and sentiment["score"] <= -0.60 and priority_pred == "low":
        priority = "medium"
    elif sentiment["label"] == "negative" and sentiment["score"] <= -0.40 and priority_pred == "low":
        priority = "medium"
    else:
        priority = priority_pred

    return {
        "department": department,
        "sentiment": sentiment,
        "priority": priority,
        "keywords": keyword_hits,
    }

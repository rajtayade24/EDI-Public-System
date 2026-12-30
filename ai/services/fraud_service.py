from typing import List, Tuple

from utils.helpers import clean_text
from services.image_service import basic_image_checks

def fraud_detection(file, complaint_text: str) -> Tuple[int, List[str]]:
    fraud_score = 0
    flags: List[str] = []

    if file:
        valid, reason = basic_image_checks(file)
        if not valid:
            fraud_score += 20
            flags.append(reason or "invalid_image")

    text = clean_text(complaint_text)

    if len(text.split()) < 3:
        fraud_score += 15
        flags.append("insufficient_description")

    if "water" in text and "fire" in text:
        fraud_score += 10
        flags.append("context_mismatch")

    spam_words = {"free", "winner", "cash", "loan", "offer", "click", "buy now"}
    if any(word in text for word in spam_words):
        fraud_score += 10
        flags.append("spam_language")

    return fraud_score, flags

def classify_fraud(fraud_score: int) -> str:
    if fraud_score >= 70:
        return "HIGH_RISK"
    elif fraud_score >= 40:
        return "MEDIUM_RISK"
    elif fraud_score >= 20:
        return "LOW_RISK"
    return "SAFE"
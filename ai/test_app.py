import io
import json
import os
import uuid
import requests
from PIL import Image

BASE_URL = os.environ.get("AI_BASE_URL", "http://127.0.0.1:5000")
INTERNAL_TOKEN = os.environ.get("AI_INTERNAL_TOKEN", "")


def _headers():
    headers = {"X-Request-Id": f"smoke-{uuid.uuid4().hex[:10]}"}
    if INTERNAL_TOKEN:
        headers["X-Internal-Token"] = INTERNAL_TOKEN
    return headers


def _sample_png_bytes() -> io.BytesIO:
    buf = io.BytesIO()
    Image.new("RGB", (256, 256), color=(20, 80, 160)).save(buf, format="PNG")
    buf.seek(0)
    return buf


def test_health():
    print("\n--- HEALTH CHECK ---")
    res = requests.get(f"{BASE_URL}/health", timeout=5)
    print(res.status_code, json.dumps(res.json(), indent=2))


def test_analyze_complaint():
    print("\n--- ANALYZE COMPLAINT (MULTIPART) ---")
    form_data = {
        "request_id": f"smoke-{uuid.uuid4().hex[:10]}",
        "complaint_text": "Water leakage and bad smell in my area since 2 days",
        "latitude": "18.5204",
        "longitude": "73.8567",
        "location_hint": "Pune",
    }
    files = {
        "image": ("evidence.png", _sample_png_bytes(), "image/png"),
    }

    res = requests.post(
        f"{BASE_URL}/api/complaints/analyze",
        headers=_headers(),
        data=form_data,
        files=files,
        timeout=15,
    )
    print(res.status_code, json.dumps(res.json(), indent=2))
    return res.json()


def test_retrain():
    print("\n--- TRIGGER RETRAIN JOB ---")
    res = requests.post(f"{BASE_URL}/api/train", headers=_headers(), timeout=15)
    print(res.status_code, json.dumps(res.json(), indent=2))
    job_id = res.json().get("job_id")
    if job_id:
        status_res = requests.get(f"{BASE_URL}/api/train/status/{job_id}", headers=_headers(), timeout=10)
        print("--- RETRAIN STATUS ---")
        print(status_res.status_code, json.dumps(status_res.json(), indent=2))


if __name__ == "__main__":
    test_health()
    test_analyze_complaint()
    test_retrain()

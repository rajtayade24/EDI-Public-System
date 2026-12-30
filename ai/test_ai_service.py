import io
import sys
import time
import unittest
from pathlib import Path
from types import SimpleNamespace
from unittest.mock import MagicMock, patch

from PIL import Image
from werkzeug.datastructures import FileStorage

AI_DIR = Path(__file__).resolve().parent
if str(AI_DIR) not in sys.path:
    sys.path.insert(0, str(AI_DIR))

import app as ai_app_module
import services as ai_services_pkg
from services import image_service, model_service, nlp_service, sentiment_service
from services.model_service import ModelUnavailableError


def _make_image_bytes(fmt: str = "PNG", width: int = 256, height: int = 256) -> io.BytesIO:
    buf = io.BytesIO()
    Image.new("RGB", (width, height), color=(30, 120, 200)).save(buf, format=fmt)
    buf.seek(0)
    return buf


class AiServiceUnitAndContractTest(unittest.TestCase):
    def setUp(self):
        self.app = ai_app_module.app
        self.client = self.app.test_client()
        self._orig_token = self.app.config.get("AI_INTERNAL_TOKEN")
        self._orig_require = self.app.config.get("AI_REQUIRE_INTERNAL_AUTH")
        self._orig_retrain = self.app.config.get("AI_ALLOW_RETRAIN")

        self.app.config["AI_INTERNAL_TOKEN"] = "ai-test-token"
        self.app.config["AI_REQUIRE_INTERNAL_AUTH"] = True
        self.app.config["AI_ALLOW_RETRAIN"] = False

    def tearDown(self):
        self.app.config["AI_INTERNAL_TOKEN"] = self._orig_token
        self.app.config["AI_REQUIRE_INTERNAL_AUTH"] = self._orig_require
        self.app.config["AI_ALLOW_RETRAIN"] = self._orig_retrain

    def _headers(self, request_id: str = "req-unit-123"):
        return {
            "X-Internal-Token": "ai-test-token",
            "X-Request-Id": request_id,
        }

    def test_stale_save_image_removed_from_services_all(self):
        self.assertNotIn("save_image", ai_services_pkg.__all__)

    def test_empty_text_rejected(self):
        with self.assertRaises(ValueError):
            nlp_service.analyze_complaint("   ")

        resp = self.client.post(
            "/api/complaints/analyze",
            headers=self._headers("req-empty-1"),
            data={"complaint_text": "   "},
        )
        self.assertEqual(resp.status_code, 400)
        body = resp.get_json()
        self.assertEqual(body["request_id"], "req-empty-1")
        self.assertEqual(body["error"], "complaint_text is required")

    def test_invalid_coordinates_and_oversized_text_rejected(self):
        resp_lat = self.client.post(
            "/api/complaints/analyze",
            headers=self._headers("req-lat-1"),
            data={"complaint_text": "Road damaged near market", "latitude": "99.5"},
        )
        self.assertEqual(resp_lat.status_code, 400)
        self.assertEqual(resp_lat.get_json()["request_id"], "req-lat-1")

        resp_long = self.client.post(
            "/api/complaints/analyze",
            headers=self._headers("req-len-1"),
            data={"complaint_text": "a" * 3005},
        )
        self.assertEqual(resp_long.status_code, 400)

    def test_normal_text_without_urgency_keywords_uses_model_priority_and_advisory_schema(self):
        dept_model = MagicMock()
        dept_model.predict.return_value = ["Roads"]
        prio_model = MagicMock()
        prio_model.predict.return_value = ["low"]

        with patch("services.nlp_service.get_loaded_models", return_value=(dept_model, prio_model)), patch(
            "services.nlp_service.sentiment_analysis", return_value={"label": "neutral", "score": 0.0}
        ):
            resp = self.client.post(
                "/api/complaints/analyze",
                headers=self._headers("req-normal-1"),
                data={"complaint_text": "Minor footpath crack beside lane 3"},
            )

        self.assertEqual(resp.status_code, 200)
        body = resp.get_json()
        self.assertEqual(body["request_id"], "req-normal-1")
        self.assertNotIn("complaint_id", body)
        self.assertNotIn("status", body)
        self.assertEqual(body["analysis"]["department"], "Roads")
        self.assertEqual(body["analysis"]["priority"], "low")
        self.assertEqual(body["analysis"]["keywords"], [])
        self.assertTrue(body["advisory_only"])
        self.assertFalse(body["manual_review_recommended"])
        self.assertFalse(body["model_metadata"]["calibration_implemented"])
        self.assertIsNone(body["model_metadata"]["calibrated_probabilities"])
        self.assertFalse(body["processing_metadata"]["image_provided"])
        self.assertFalse(body["processing_metadata"]["image_validated"])

    def test_urgency_keyword_override_elevates_priority_to_high(self):
        dept_model = MagicMock()
        dept_model.predict.return_value = ["Electricity"]
        prio_model = MagicMock()
        prio_model.predict.return_value = ["low"]

        with patch("services.nlp_service.get_loaded_models", return_value=(dept_model, prio_model)), patch(
            "services.nlp_service.sentiment_analysis", return_value={"label": "neutral", "score": 0.0}
        ):
            result = nlp_service.analyze_complaint("Urgent fire hazard on electric pole")

        self.assertEqual(result["department"], "Electricity")
        self.assertEqual(result["priority"], "high")
        self.assertEqual(result["keywords"], ["fire", "urgent"])

    def test_sentiment_mapping_covers_negative_positive_neutral_and_empty(self):
        self.assertEqual(sentiment_service.sentiment_analysis(""), {"label": "neutral", "score": 0.0})
        self.assertEqual(
            sentiment_service.map_sentiment_output({"label": "LABEL_0", "score": 0.91234}),
            {"label": "negative", "score": -0.9123},
        )
        self.assertEqual(
            sentiment_service.map_sentiment_output({"label": "LABEL_2", "score": 0.85}),
            {"label": "positive", "score": 0.85},
        )
        self.assertEqual(
            sentiment_service.map_sentiment_output({"label": "LABEL_1", "score": 0.77}),
            {"label": "neutral", "score": 0.0},
        )

    def test_valid_image_passes_and_rewinds_stream_to_zero(self):
        buf = _make_image_bytes(fmt="PNG", width=256, height=256)
        storage = FileStorage(stream=buf, filename="pothole.png", content_type="image/png")

        info = image_service.validate_image_upload(storage)
        self.assertEqual(info["format"], "PNG")
        self.assertEqual(info["width"], 256)
        self.assertEqual(info["height"], 256)
        self.assertEqual(storage.stream.tell(), 0)

        dept_model = MagicMock()
        dept_model.predict.return_value = ["Roads"]
        prio_model = MagicMock()
        prio_model.predict.return_value = ["medium"]

        with patch("services.nlp_service.get_loaded_models", return_value=(dept_model, prio_model)), patch(
            "services.nlp_service.sentiment_analysis", return_value={"label": "negative", "score": -0.5}
        ):
            resp = self.client.post(
                "/api/complaints/analyze",
                headers=self._headers("req-img-ok"),
                data={
                    "complaint_text": "Deep pothole near bus stop",
                    "image": (_make_image_bytes("JPEG", 300, 300), "pothole.jpg"),
                },
                content_type="multipart/form-data",
            )

        self.assertEqual(resp.status_code, 200)
        body = resp.get_json()
        self.assertTrue(body["processing_metadata"]["image_provided"])
        self.assertTrue(body["processing_metadata"]["image_validated"])

    def test_invalid_and_too_large_image_rejected_and_rewound(self):
        # Unsupported extension
        resp_ext = self.client.post(
            "/api/complaints/analyze",
            headers=self._headers("req-bad-ext"),
            data={
                "complaint_text": "Streetlight is broken",
                "image": (io.BytesIO(b"hello world"), "notes.txt"),
            },
            content_type="multipart/form-data",
        )
        self.assertEqual(resp_ext.status_code, 400)

        # Spoofed extension with corrupt bytes
        corrupt = FileStorage(stream=io.BytesIO(b"not-a-real-jpeg"), filename="bad.jpg")
        with self.assertRaises(Exception):
            image_service.validate_image_upload(corrupt)
        self.assertEqual(corrupt.stream.tell(), 0)

        resp_corrupt = self.client.post(
            "/api/complaints/analyze",
            headers=self._headers("req-corrupt-img"),
            data={
                "complaint_text": "Streetlight is broken",
                "image": (io.BytesIO(b"not-a-real-jpeg"), "bad.jpg"),
            },
            content_type="multipart/form-data",
        )
        self.assertEqual(resp_corrupt.status_code, 400)

        # Dimensions below minimum 200x200
        resp_small = self.client.post(
            "/api/complaints/analyze",
            headers=self._headers("req-small-dim"),
            data={
                "complaint_text": "Streetlight is broken",
                "image": (_make_image_bytes("PNG", 64, 64), "tiny.png"),
            },
            content_type="multipart/form-data",
        )
        self.assertEqual(resp_small.status_code, 400)

        # Too-large image bytes
        with patch("services.image_service.MAX_FILE_SIZE_MB", 0):
            resp_large = self.client.post(
                "/api/complaints/analyze",
                headers=self._headers("req-too-large"),
                data={
                    "complaint_text": "Streetlight is broken",
                    "image": (_make_image_bytes("PNG", 256, 256), "big.png"),
                },
                content_type="multipart/form-data",
            )
        self.assertEqual(resp_large.status_code, 413)
        self.assertEqual(resp_large.get_json()["request_id"], "req-too-large")

    def test_model_unavailable_returns_503_and_does_not_train_on_load(self):
        missing_path = Path(AI_DIR / "artifacts" / "does_not_exist_12345.joblib")
        with patch("services.model_service.DEPARTMENT_MODEL_PATH", missing_path):
            with self.assertRaises(ModelUnavailableError):
                model_service.load_models(allow_train_fallback=False)

        with patch(
            "services.nlp_service.get_loaded_models",
            side_effect=ModelUnavailableError("missing artifacts"),
        ):
            resp = self.client.post(
                "/api/complaints/analyze",
                headers=self._headers("req-no-model"),
                data={"complaint_text": "Garbage pile near park gate"},
            )
        self.assertEqual(resp.status_code, 503)
        body = resp.get_json()
        self.assertEqual(body["request_id"], "req-no-model")
        self.assertEqual(body["error"], "AI prediction models are currently unavailable")

    def test_async_retrain_job_lifecycle_and_status_lookup(self):
        self.app.config["AI_ALLOW_RETRAIN"] = True
        fake_metrics = {
            "model": MagicMock(),
            "version": "v1",
            "accuracy": 0.91,
            "precision": 0.9,
            "recall": 0.91,
            "f1": 0.9,
            "train_size": 100,
            "test_size": 25,
        }
        with patch("services.model_service.train_department_model", return_value=fake_metrics), patch(
            "services.model_service.train_priority_model", return_value=fake_metrics
        ):
            trigger = self.client.post("/api/train", headers=self._headers("req-trn-1"))
            self.assertEqual(trigger.status_code, 202)
            job_id = trigger.get_json()["job_id"]
            self.assertEqual(trigger.get_json()["request_id"], "req-trn-1")

            deadline = time.time() + 3.0
            status_body = None
            while time.time() < deadline:
                status_resp = self.client.get(
                    f"/api/train/status/{job_id}",
                    headers=self._headers("req-trn-2"),
                )
                self.assertEqual(status_resp.status_code, 200)
                status_body = status_resp.get_json()
                if status_body["status"] == "COMPLETED":
                    break
                time.sleep(0.05)

            self.assertIsNotNone(status_body)
            self.assertEqual(status_body["status"], "COMPLETED")
            self.assertEqual(status_body["metrics"]["departmentModel"]["version"], "linearsvc-tfidf-v1")

        not_found = self.client.get("/api/train/status/UNKNOWN-JOB", headers=self._headers())
        self.assertEqual(not_found.status_code, 404)


if __name__ == "__main__":
    unittest.main()

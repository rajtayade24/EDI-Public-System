import io
import os
import sys
import unittest
from pathlib import Path
from unittest.mock import patch

from PIL import Image

AI_DIR = Path(__file__).resolve().parent
if str(AI_DIR) not in sys.path:
    sys.path.insert(0, str(AI_DIR))

import app as ai_app_module
import config as ai_config


def _valid_png_bytes(width: int = 256, height: int = 256) -> io.BytesIO:
    buf = io.BytesIO()
    Image.new("RGB", (width, height), color=(15, 65, 130)).save(buf, format="PNG")
    buf.seek(0)
    return buf


class AiSecurityHardeningTest(unittest.TestCase):
    def setUp(self):
        self.app = ai_app_module.app
        self.client = self.app.test_client()
        self._orig_token = self.app.config.get("AI_INTERNAL_TOKEN")
        self._orig_require_auth = self.app.config.get("AI_REQUIRE_INTERNAL_AUTH")
        self._orig_allowed_ips = set(self.app.config.get("AI_ALLOWED_CLIENT_IPS", set()))
        self._orig_allow_retrain = self.app.config.get("AI_ALLOW_RETRAIN")
        self._orig_max_content = self.app.config.get("MAX_CONTENT_LENGTH")

        self.app.config["AI_INTERNAL_TOKEN"] = "unit-test-token"
        self.app.config["AI_REQUIRE_INTERNAL_AUTH"] = True
        self.app.config["AI_ALLOWED_CLIENT_IPS"] = {"127.0.0.1", "::1"}
        self.app.config["AI_ALLOW_RETRAIN"] = False

    def tearDown(self):
        self.app.config["AI_INTERNAL_TOKEN"] = self._orig_token
        self.app.config["AI_REQUIRE_INTERNAL_AUTH"] = self._orig_require_auth
        self.app.config["AI_ALLOWED_CLIENT_IPS"] = self._orig_allowed_ips
        self.app.config["AI_ALLOW_RETRAIN"] = self._orig_allow_retrain
        self.app.config["MAX_CONTENT_LENGTH"] = self._orig_max_content

    def test_debug_mode_off_by_default_outside_local_dev(self):
        self.assertFalse(ai_config.DEBUG_MODE)
        with patch.dict(os.environ, {"FLASK_ENV": "production", "FLASK_DEBUG": "true"}, clear=False):
            is_local = os.environ.get("FLASK_ENV", "production").lower() in {"dev", "development", "local"}
            debug_enabled = is_local and os.environ.get("FLASK_DEBUG", "false").lower() == "true"
            self.assertFalse(debug_enabled)

    def test_health_endpoint_remains_accessible(self):
        resp = self.client.get("/health")
        self.assertEqual(resp.status_code, 200)
        body = resp.get_json()
        self.assertIn("models", body)

    def test_api_blocks_untrusted_ip_without_token(self):
        self.app.config["AI_INTERNAL_TOKEN"] = ""
        self.app.config["AI_REQUIRE_INTERNAL_AUTH"] = False
        self.app.config["AI_ALLOWED_CLIENT_IPS"] = {"127.0.0.1", "::1"}

        resp = self.client.post(
            "/api/complaints/analyze",
            data={"complaint_text": "Streetlight out"},
            environ_base={"REMOTE_ADDR": "203.0.113.25"},
        )
        self.assertEqual(resp.status_code, 401)

    def test_api_requires_valid_internal_token(self):
        missing = self.client.post("/api/complaints/analyze", data={"complaint_text": "Streetlight out"})
        self.assertEqual(missing.status_code, 401)

        wrong = self.client.post(
            "/api/complaints/analyze",
            headers={"X-Internal-Token": "wrong-token"},
            data={"complaint_text": "Streetlight out"},
        )
        self.assertEqual(wrong.status_code, 401)

    def test_retrain_endpoint_blocked_by_default(self):
        with patch.dict(os.environ, {"AI_ALLOW_RETRAIN": "false"}, clear=False):
            resp = self.client.post(
                "/api/train",
                headers={"X-Internal-Token": "unit-test-token"},
            )
        self.assertEqual(resp.status_code, 403)
        self.assertEqual(resp.get_json().get("error"), "Model retraining is disabled")

    def test_retrain_endpoint_works_when_explicitly_enabled(self):
        self.app.config["AI_ALLOW_RETRAIN"] = True
        fake_metrics = {
            "model": object(),
            "version": "v1",
            "accuracy": 0.9,
            "precision": 0.9,
            "recall": 0.9,
            "f1": 0.9,
            "train_size": 80,
            "test_size": 20,
        }
        with patch("services.model_service.train_department_model", return_value=fake_metrics), patch(
            "services.model_service.train_priority_model", return_value=fake_metrics
        ):
            resp = self.client.post(
                "/api/train?sync=true",
                headers={"X-Internal-Token": "unit-test-token"},
            )
        self.assertEqual(resp.status_code, 200)
        body = resp.get_json()
        self.assertEqual(body["status"], "COMPLETED")
        self.assertIn("departmentModel", body["metrics"])

    def test_high_risk_fraud_is_advisory_manual_review_and_never_rejected(self):
        with patch("routes.complaint_routes.fraud_detection", return_value=(95, ["SUSPICIOUS_IMAGE"])), patch(
            "routes.complaint_routes.classify_fraud", return_value="HIGH_RISK"
        ), patch(
            "routes.complaint_routes.analyze_complaint",
            return_value={
                "department": "WATER",
                "priority": "high",
                "sentiment": {"label": "negative", "score": -0.9},
                "keywords": ["burst"],
            },
        ):
            resp = self.client.post(
                "/api/complaints/analyze",
                headers={"X-Internal-Token": "unit-test-token", "X-Request-Id": "req-high-risk-1"},
                data={
                    "complaint_text": "Severe pipeline burst on main road",
                    "image": (_valid_png_bytes(), "evidence.png"),
                },
                content_type="multipart/form-data",
            )

        self.assertEqual(resp.status_code, 200)
        body = resp.get_json()
        self.assertEqual(body["request_id"], "req-high-risk-1")
        self.assertNotIn("complaint_id", body)
        self.assertNotIn("status", body)
        self.assertEqual(body["fraud_level"], "HIGH_RISK")
        self.assertEqual(body["risk_level"], "HIGH_RISK")
        self.assertTrue(body["manual_review_recommended"])
        self.assertTrue(body["advisory_only"])
        self.assertFalse(body["risk_assessment"]["rejection_permitted"])

    def test_payload_size_limit_returns_413(self):
        self.app.config["MAX_CONTENT_LENGTH"] = 64
        resp = self.client.post(
            "/api/complaints/analyze",
            headers={"X-Internal-Token": "unit-test-token"},
            data={"complaint_text": "X" * 512},
        )
        self.assertEqual(resp.status_code, 413)
        self.assertIn("error", resp.get_json())

    def test_internal_exception_does_not_leak_sensitive_details(self):
        with patch(
            "routes.complaint_routes.analyze_complaint",
            side_effect=RuntimeError("db_password=supersecret_leaked"),
        ):
            resp = self.client.post(
                "/api/complaints/analyze",
                headers={"X-Internal-Token": "unit-test-token", "X-Request-Id": "req-err-1"},
                data={"complaint_text": "Broken streetlight"},
            )
        self.assertEqual(resp.status_code, 500)
        body = resp.get_json()
        self.assertEqual(body["error"], "Complaint analysis failed")
        self.assertEqual(body["request_id"], "req-err-1")
        self.assertNotIn("supersecret", resp.get_data(as_text=True))


if __name__ == "__main__":
    unittest.main()

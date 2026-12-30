# import json # Python object → JSON string
# import sqlite3
# from typing import Any, Dict, List, Optional

# from config import DB_PATH
# from utils.helpers import utc_now

# # def ensure_db() -> None:
# #     with sqlite3.connect(DB_PATH) as conn:
# #         cur = conn.cursor()

# #         # You manually create a cursor object
# #         # Then execute queries using that cursor
# #         # Multiple queries
# #         # Fetching data
# #         # Iterating results
# #         cur.execute(
# #             """
# #             CREATE TABLE IF NOT EXISTS complaints (
# #                 complaint_id TEXT PRIMARY KEY,
# #                 complaint_text TEXT NOT NULL,
# #                 image_url TEXT,
# #                 latitude REAL,
# #                 longitude REAL,
# #                 location_hint TEXT,
# #                 department TEXT,
# #                 sentiment_label TEXT,
# #                 sentiment_score REAL,
# #                 priority TEXT,
# #                 fraud_score INTEGER DEFAULT 0,
# #                 fraud_level TEXT DEFAULT 'SAFE',
# #                 fraud_flags TEXT,
# #                 created_at TEXT NOT NULL,
# #                 status TEXT NOT NULL
# #             )
# #             """
# #         )

# #         cur.execute(
# #             """
# #             CREATE TABLE IF NOT EXISTS audit_logs (
# #                 audit_id INTEGER PRIMARY KEY AUTOINCREMENT,
# #                 action TEXT NOT NULL,
# #                 actor TEXT NOT NULL,
# #                 details TEXT NOT NULL,
# #                 created_at TEXT NOT NULL
# #             )
# #             """
# #         )

# #         conn.commit()

# # def log_audit(action: str, actor: str, details: Dict[str, Any]) -> None:
# #     with sqlite3.connect(DB_PATH) as conn:
# #         # Directly executes SQL using the connection object
# #         # Internally creates a temporary cursor
# #         # One-time execution => Insert / update / delete
# #         conn.execute(
# #             "INSERT INTO audit_logs(action, actor, details, created_at) VALUES (?, ?, ?, ?)",
# #             (action, actor, json.dumps(details, ensure_ascii=False), utc_now()),
# #         ) # Keeps original characters  =>  Keeps original characters (don't decode characters)
# #         conn.commit()

# def save_complaint_record(
#     complaint_id: str,
#     payload: Dict[str, Any],
#     result: Dict[str, Any],
#     status: str,
#     fraud_score: int = 0,
#     fraud_level: str = "SAFE",
#     fraud_flags: Optional[List[str]] = None,
# ) -> None:
#     with sqlite3.connect(DB_PATH) as conn:
#         conn.execute(
#             """
#             INSERT INTO complaints(
#                 complaint_id, complaint_text, image_url, latitude, longitude,
#                 location_hint, department, sentiment_label, sentiment_score,
#                 priority, fraud_score, fraud_level, fraud_flags, created_at, status
#             ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
#             """, # ? are placeholders
#             (
#                 complaint_id,
#                 payload.get("complaint_text", ""),
#                 payload.get("image_url"),
#                 payload.get("latitude"),
#                 payload.get("longitude"),
#                 payload.get("location_hint"),
#                 result["department"],
#                 result["sentiment"]["label"],
#                 result["sentiment"]["score"],
#                 result["priority"],
#                 fraud_score,
#                 fraud_level,
#                 json.dumps(fraud_flags or [], ensure_ascii=False),
#                 utc_now(),
#                 status,
#             ),
#         )
#         conn.commit()

# def fetch_complaint(complaint_id: str) -> Dict[str, Any] | None:
#     with sqlite3.connect(DB_PATH) as conn:
#         conn.row_factory = sqlite3.Row # Row conversion
#         row = conn.execute(
#             "SELECT * FROM complaints WHERE complaint_id = ?",
#             (complaint_id,),
#         ).fetchone()
#         return dict(row) if row else None

# def list_complaints() -> List[Dict[str, Any]]:
#     with sqlite3.connect(DB_PATH) as conn:
#         conn.row_factory = sqlite3.Row 
#         rows = conn.execute(
#             """
#             SELECT complaint_id, department, priority, fraud_level, status, created_at
#             FROM complaints
#             ORDER BY created_at DESC
#             """
#         ).fetchall()
#         return [dict(r) for r in rows]
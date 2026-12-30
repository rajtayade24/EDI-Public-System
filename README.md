# Civic Complaint Management System

A multi-module public grievance and complaint management platform combining a **React + Vite** portal frontend, a **Spring Boot 3.5** backend REST API, and a **Flask** advisory AI triage microservice.

## Architecture Overview

```text
EDI-Public-System/
├── frontend/                  # React 19, Vite 7, Tailwind CSS, Zustand, Axios, Recharts
├── complaintManagementSystem/ # Spring Boot 3.5.5 (Java 17), Spring Security/JWT, JPA, RabbitMQ, Redis, PDF reports
├── ai/                        # Python Flask 3.1 advisory NLP, sentiment, priority & heuristic risk-scoring service
└── docs/backend-ai/           # Architecture notes, security audit, and OpenAPI specifications
```

### User Roles & Access Scope

- **Citizen (`CITIZEN`)**: Sign up with OTP verification, submit text/location/image complaints, track complaint timeline and status, upload evidence attachments, receive notifications, and submit resolution feedback.
- **Officer (`OFFICER`)**: View assigned complaints, add work-notes, upload resolution evidence, and transition assigned complaints (`IN_PROGRESS`, `RESOLVED`, `REJECTED`).
- **Department Admin (`DEPARTMENT_ADMIN`)**: Manage department-scoped complaints, assign/re-assign department officers, bulk-assign, escalate complaints, adjust priority, manage department officer accounts, and review department analytics.
- **Super Admin (`SUPER_ADMIN`)**: Manage users, departments, officers, SLA policies, escalations, cross-department analytics, immutable audit logs (including CSV export), PDF complaint reports, system dependency health, and AI model retraining triggers.

> AI predictions (`ai/`) are strictly advisory (department suggestion, urgency keyword escalation, sentiment polarity, and heuristic risk flags). Authoritative complaint status and lifecycle decisions remain controlled by Spring Boot rules and authorized human staff.

---

## Tech Stack

- **Frontend (`frontend/`)**: React 19, Vite 7, Tailwind CSS 3, React Router 7, Zustand, Axios, React Hook Form + Zod, Radix UI primitives, Lucide Icons, Recharts, Google Maps (`@vis.gl/react-google-maps`), STOMP/SockJS WebSockets, Firebase Cloud Messaging.
- **Backend (`complaintManagementSystem/`)**: Java 17, Spring Boot 3.5.5 (`web`, `security`, `oauth2-client`, `validation`, `data-jpa`, `data-redis`, `data-elasticsearch`, `amqp`, `websocket`, `mail`, `actuator`), PostgreSQL (with H2 for in-memory testing), JJWT, OpenCV + ONNX Runtime, iText PDF, SpringDoc OpenAPI (`2.8.6`).
- **AI Microservice (`ai/`)**: Python 3, Flask, scikit-learn, NLTK/VADER / Transformers, Pillow, ImageHash.

---

## Prerequisites

- **Java**: JDK 17+ and Maven (or Maven `3.x`)
- **Node.js**: Node.js 18+ and `npm`
- **Python**: Python 3.10+ and `pip`
- **Infrastructure (for full runtime)**: PostgreSQL, Redis, RabbitMQ (plus optional Elasticsearch, SMTP, Twilio, Cloudinary, Firebase Admin credentials, and Google Maps/Vision API keys configured via environment variables)

---

## Configuration & Secrets

Local secrets (`.env`, `.env.*`, and `complaintManagementSystem/src/main/resources/firebase-service-account.json`) are excluded by `.gitignore`. Configure environment variables locally before running services:

- **Backend (`complaintManagementSystem/.env` or environment variables)**:
  - Database datasource URL, username, password
  - JWT signing secret (`JWT_SECRETKEY`) and expiration (`JWT_EXPIRATION_MS`)
  - `PYTHON_AI_BASE_URL` (e.g., `http://localhost:5000`) and `PYTHON_AI_INTERNAL_TOKEN`
  - Redis, RabbitMQ, SMTP, Twilio, Cloudinary, Google Maps, OAuth2 client ID/secret, and Firebase config/project ID
  - Allowed CORS origins (`APP_CORS_ALLOWED_ORIGINS`)
- **Frontend (`frontend/.env`)**:
  - `VITE_*` API base URL, Google Maps key, and Firebase web configuration
- **AI Microservice (`ai/` environment variables)**:
  - `AI_INTERNAL_TOKEN` (shared secret matching `PYTHON_AI_INTERNAL_TOKEN`)
  - `AI_REQUIRE_INTERNAL_AUTH` (`true` outside local isolated testing)
  - `AI_ALLOW_RETRAIN` (`false` by default; set `true` only when Super Admin retraining is intentionally enabled)

---

## Running Locally

### 1. Flask AI Microservice (`ai/`)

```bash
cd ai
pip install -r requirements.txt
python app.py
```

### 2. Spring Boot Backend (`complaintManagementSystem/`)

```bash
cd complaintManagementSystem
mvn spring-boot:run
```

### 3. React Frontend (`frontend/`)

```bash
cd frontend
npm install
npm run dev
```

---

## Testing & Verification

### Backend Unit, Security, Contract & Regression Suites

```bash
cd complaintManagementSystem
mvn test
mvn package
```

> On Windows environments with JDK 17+, pass ByteBuddy's agent if required by Mockito (`-DargLine=-javaagent:<path-to-byte-buddy-agent.jar>`). The regression suite uses H2 in-memory storage and a local Flask WSGI bridge so full workflows can run offline.

### Flask AI Unit & Security Tests

```bash
cd ai
python -m unittest test_security test_ai_service -v
```

### Frontend Lint & Build

```bash
cd frontend
npm run lint
npm run build
```

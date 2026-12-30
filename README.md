# Study Room & Laboratory Reservation System

A rule-enforced RESTful backend API for university study room and academic laboratory reservations (**Topic 1 — Software Engineering Semester Project, Fall 2026**). Built with **Java 21** and **Spring Boot `4.2.1`**, backed by in-memory **H2** for fast TDD/CI execution and **PostgreSQL 16** via Docker Compose for reproducible deployment.

> **Transparency & Academic Honesty Notice (`ORG-04`):**  
> This project uses an explicitly identified **Simulated Client** (*University Library & Academic Laboratory Operations Coordinator*), an external peer reviewer (**Mehmet Balcı**), **simulated HTTP header authentication** (`X-User-Id` and `X-User-Role`), and strictly **synthetic** room codes (`SR-101`, `LAB-201`), user IDs, and reservations (zero real PII, zero committed secrets). Generative AI usage across all three team members (`17` verified sessions) is transparently logged in [`docs/ai-usage-log.md`](docs/ai-usage-log.md).

---

## Release Status & Verified Quality Snapshot (`v1.0.0` Code Freeze)

| Indicator | Verified Result | Primary Evidence |
| :--- | :--- | :--- |
| **Frozen Release Tag (`v1.0.0`)** | Commit `b98861295ab468c1f53fcd090e2a819d61f8573e` *(tag object `8530e10ba048768d9c6bc24ada266a60e1fb96e8`, `2026-12-28`)* | [`v1.0.0` Release](https://github.com/karadumanemir/study-room-reservation/releases/tag/v1.0.0) |
| **Prior Annotated Tags** | [`v0.1.0`](https://github.com/karadumanemir/study-room-reservation/releases/tag/v0.1.0) (`214f903`) · [`v0.2.0`](https://github.com/karadumanemir/study-room-reservation/releases/tag/v0.2.0) (`9790ab6`) | [`docs/final-report.md`](docs/final-report.md) §1.2 |
| **Automated Test Suite** | **`127 / 127` PASS** (`20` JUnit 5 test classes, `0` failures, `0` errors) | [`docs/evidence/at3-pass.txt`](docs/evidence/at3-pass.txt) |
| **JaCoCo `0.8.12` Coverage** | **`92.00%`** unfiltered bundle (`345/375` lines, `32` classes, `0` `<excludes>`) · **`100.00%`** core `service/` (`184/184` lines) | [`docs/evidence/jacoco-coverage-report.md`](docs/evidence/jacoco-coverage-report.md) |
| **Measurable NFRs (`NFR-01`–`04`)** | `NFR-01` p95 `33.65 / 20.88 ms` (`<= 250 ms`) · `NFR-02` `1×201 + 9×409` (`0` overlaps) · `NFR-03` `10.31 s` author / `15.14 s` clean Win 11 cold start (`<= 20 s`), health `17.3 / 30.0 ms` (`<= 100 ms`) · `NFR-04` `15/15` `403`, `0` leaks | [`docs/evidence/nfr/nfr-summary.md`](docs/evidence/nfr/nfr-summary.md) |
| **TDD & Fault Proofs** | `6` attributable Red–Green–Refactor cycles (`TDD-1`–`TDD-6`, `2+2+2`) · `5`-layer Fault Injection · Controlled CI Failure `#153` → Recovery `#154` | [`docs/tdd-evidence.md`](docs/tdd-evidence.md) · [`docs/evidence/fault-injection-report.md`](docs/evidence/fault-injection-report.md) · [`docs/evidence/ci/ci-failure-evidence.md`](docs/evidence/ci/ci-failure-evidence.md) |
| **Git & Kanban Governance** | **`100%` Merge Commit ONLY** (`39/39` PRs at Day 8 freeze `3073238`) · **`0` WIP breaches** across Days 1–8 · **2 Before/After Process Improvements** | [Jira `RES` Board](https://studyroom-labres4.atlassian.net/jira/software/projects/RES/boards/2) · [`docs/evidence/kanban/day8-frozen-flow-metrics.md`](docs/evidence/kanban/day8-frozen-flow-metrics.md) |

---

## Technology Stack

- **Runtime & Framework:** Java 21 (Eclipse Adoptium), Spring Boot `4.2.1`, Spring Web MVC, Spring Data JPA (`Hibernate ORM 7.4.18.Final`), Bean Validation, Spring Boot Actuator
- **Build & Quality Gates:** Bundled Maven Wrapper (`mvnw` / `mvnw.cmd`), JUnit 5, Mockito, AssertJ, MockMvc, JaCoCo `0.8.12` (`>= 80%` unfiltered line coverage gate in CI)
- **Databases & Packaging:** H2 in-memory (`default` profile for TDD/CI), PostgreSQL 16 (`docker` profile via `Dockerfile` + `docker-compose.yml` + idempotent `seed-postgres.sql`)
- **Governance & CI:** Jira Kanban (`RES`), GitHub protected `main` (Merge Commit ONLY), GitHub Actions (`.github/workflows/ci.yml`)

---

## Quick Start

### 1. Run Full Verification Suite Locally (Default H2 Profile)

No external database or local Maven installation is required:

```powershell
# Windows (PowerShell 5.1+)
.\mvnw.cmd clean verify
```

```bash
# Linux / macOS / Git Bash
./mvnw clean verify
```

This compiles the project, runs all `127` automated tests across `20` classes (unit, MockMvc, integration, concurrency, NFR, and acceptance), and enforces the unfiltered `>= 80%` JaCoCo line-coverage gate.

To start the API locally on port `8080` using the empty in-memory H2 database:

```powershell
.\mvnw.cmd spring-boot:run
```

### 2. Run Containerized PostgreSQL 16 Stack (Pre-Seeded with 12 Synthetic Rooms)

Create your local `.env` file from `.env.example` (`.env` is gitignored and never committed) and launch the stack:

```powershell
# Windows (PowerShell 5.1+)
Copy-Item .env.example .env
docker compose up -d --build
curl.exe -s http://localhost:8080/actuator/health
```

```bash
# Linux / macOS
cp .env.example .env
docker compose up -d --build
curl -s http://localhost:8080/actuator/health
```

Expected health response (`200 OK`):

```json
{"groups":["liveness","readiness"],"status":"UP"}
```

For full Windows 11 / WSL 2 / PowerShell 5.1 setup, clean reset commands, seed data (`10` active + `2` inactive rooms), and `APP_IMAGE` rollback instructions, see [`docs/SETUP.md`](docs/SETUP.md) and [`docs/user-guide.md`](docs/user-guide.md).

---

## Core Business Rules & REST API Summary

Protected endpoints require simulated headers **`X-User-Id`** (non-blank, max `64` chars) and **`X-User-Role`** (`STUDENT` or `ADMIN`). Missing or blank headers return **`403 Forbidden`** (`OQ-05`); unrecognized roles return **`400 Bad Request`**.

- **Operating Hours & Duration (`SYS-01`, `SYS-02`, `OQ-06`):** Same-day bookings in `Europe/Istanbul` within `08:00–20:00`, lasting `30–120` minutes inclusive, with `startTime >= now(clock)`.
- **Overlap & Concurrency (`SYS-04`, `SYS-06`, `REV-06`):** Strict half-open overlap rule (`start1 < end2 && start2 < end1`) permits adjacent back-to-back slots (`10:00–11:00` + `11:00–12:00`); `PESSIMISTIC_WRITE` row locking serializes competing bookings, cancellations, and admin transitions.
- **Laboratory Approval (`CR-01`):** `STUDENT` bookings on `LABORATORY` rooms start in `PENDING_APPROVAL` (holding the slot) until an `ADMIN` approves (`CONFIRMED`) or rejects (`REJECTED`, slot released). `STUDY_ROOM` and `ADMIN` bookings confirm immediately.
- **Student Cancellation Cutoff (`CR-02`):** `STUDENT` owners may cancel active (`CONFIRMED` / `PENDING_APPROVAL`) bookings when `now(clock) <= startTime - 15 min`; `< 15 min` returns `409 Conflict`. `ADMIN` retains unconditional override.
- **Non-Destructive Room Deactivation (`REV-01`):** Setting `active = false` hides the room from availability and blocks new bookings (`409 Conflict`) while preserving pre-existing bookings for admin review.

| Method & Endpoint | Access | Purpose & Key Status Codes |
| :--- | :---: | :--- |
| `GET /actuator/health` | Public | Liveness/readiness probe (`200 OK`, details hidden; `/actuator/env` returns `404`) |
| `GET /api/rooms` | Public | List all study rooms and laboratories (`200 OK`) |
| `GET /api/rooms/available?date=&start=&end=` | Public | List active rooms free in `[start, end)` (`200 OK`, `400`) |
| `POST /api/reservations` | `STUDENT` / `ADMIN` | Create reservation (`201 Created`, `400`, `403`, `404`, `409`) |
| `DELETE /api/reservations/{id}` | Owner / `ADMIN` | Soft-cancel reservation & release slot (`200 OK`, `400`, `403`, `404`, `409`) |
| `GET /api/admin/reservations` | `ADMIN` | List/filter reservations by optional `roomId`, `status`, `date` (`200 OK`, `400`, `403`) |
| `PATCH /api/admin/reservations/{id}/approve` | `ADMIN` | Approve `PENDING_APPROVAL` lab booking (`CR-01`, `200 OK`, `400`, `403`, `404`, `409`) |
| `PATCH /api/admin/reservations/{id}/reject` | `ADMIN` | Reject `PENDING_APPROVAL` lab booking & release slot (`CR-01`, `200 OK`, `400`, `403`, `404`, `409`) |
| `PATCH /api/admin/rooms/{id}/status` | `ADMIN` | Toggle room `active` status (`REV-01`, `200 OK`, `400`, `403`, `404`) |

Full request/response schemas and `ApiError` contracts are defined in [`docs/api-contract.md`](docs/api-contract.md).

---

## Key Documentation & Submission Deliverables

### Exported Submission Deliverables (`docs/deliverables/`)
- **Final Report (`v1.0`):** [`docs/final-report.md`](docs/final-report.md) · [`Final-Report.pdf`](docs/deliverables/Final-Report.pdf) · [`Final-Report.docx`](docs/deliverables/Final-Report.docx)
- **Single-Page Evidence Index (`v1.0`):** [`docs/evidence-index.md`](docs/evidence-index.md) · [`Evidence-Index.pdf`](docs/deliverables/Evidence-Index.pdf) · [`Evidence-Index.docx`](docs/deliverables/Evidence-Index.docx)
- **Software Requirements Specification (`v1.1.2`):** [`docs/SRS.md`](docs/SRS.md) · [`SRS.pdf`](docs/deliverables/SRS.pdf) · [`SRS.docx`](docs/deliverables/SRS.docx)
- **Quick-Start User Guide (`v1.0.1`):** [`docs/user-guide.md`](docs/user-guide.md) · [`Quick-Start-User-Guide.pdf`](docs/deliverables/Quick-Start-User-Guide.pdf) · [`Quick-Start-User-Guide.docx`](docs/deliverables/Quick-Start-User-Guide.docx)

### Core Engineering & Process Artifacts (`docs/`)
- **Planning, Kanban & Risk Governance:** [`docs/proposal.md`](docs/proposal.md) · [`docs/kanban-policies.md`](docs/kanban-policies.md) · [`docs/stakeholders-and-risks.md`](docs/stakeholders-and-risks.md) · [`docs/evidence/kanban/day8-frozen-flow-metrics.md`](docs/evidence/kanban/day8-frozen-flow-metrics.md) · [Jira `RES` Board](https://studyroom-labres4.atlassian.net/jira/software/projects/RES/boards/2)
- **Requirements, Traceability & Change Management:** [`docs/api-contract.md`](docs/api-contract.md) · [`docs/traceability-matrix.md`](docs/traceability-matrix.md) · [`docs/change-log.md`](docs/change-log.md) · [`docs/client-acceptance-feedback.md`](docs/client-acceptance-feedback.md)
- **Verification, Defects & Quality Gates:** [`docs/tdd-evidence.md`](docs/tdd-evidence.md) · [`docs/defect-log.md`](docs/defect-log.md) · [`docs/evidence/fault-injection-report.md`](docs/evidence/fault-injection-report.md) · [`docs/evidence/ci/ci-failure-evidence.md`](docs/evidence/ci/ci-failure-evidence.md)
- **Deployment, Rollback & Governance:** [`docs/SETUP.md`](docs/SETUP.md) · [`docs/evidence/rollback-demo-report.md`](docs/evidence/rollback-demo-report.md) · [`docs/evidence/independent-setup-report.md`](docs/evidence/independent-setup-report.md) · [`docs/unresolved-limitations.md`](docs/unresolved-limitations.md) · [`docs/ai-usage-log.md`](docs/ai-usage-log.md)

---

## Team & Roles

| Team Member | GitHub / Jira | Key Ownership & Attributable TDD Cycles |
| :--- | :--- | :--- |
| **Emir Karaduman** | `karadumanemir` / `EK` | Repository & CI pipeline, Layered Architecture & 4 Trade-Offs, Domain Model (`RES-5`), `TDD-1` (`RES-6`), `TDD-2` (`RES-9`), `IT #1`, `DEF-01`, `NFR-01`–`04`, Docker/PostgreSQL (`SETUP.md`), CI Failure `#153`/`#154`, Rollback Demo, Release Tags (`v0.1.0`–`v1.0.0`) |
| **Abdul Samet Küçük** | `61XeNoN` / `AK` | Jira Kanban Board & Policies (`v1.0`–`v1.2`), Flow Metrics & Process Improvements #1–#2, Client Checkpoints #1–#3 & External Review (`Mehmet Balcı`), `TDD-3` (`RES-7`), `TDD-4` (`RES-10`), `IT #2`, `DEF-02`, `AT #1`–`#2`, Controlled Fault Injection (`RES-22`), Independent Setup (`RES-25`), Root `README.md` |
| **Muhammet Topcu** | `mantuhotep` / `MT` | Project Proposal, Chapter 4 `SRS.md` & 4 UML Diagrams, Traceability Matrix (`v1.0`–`v1.4`), `change-log.md` (`CR-01`/`CR-02`), `TDD-5` (`RES-8`), `TDD-6` (`RES-14`), `IT #3`, `DEF-03`, `AT #3`, JaCoCo Audit, `user-guide.md`, `tdd-evidence.md`, `unresolved-limitations.md`, Final Report Consolidation, Evidence Index & PDF/DOCX Deliverables |
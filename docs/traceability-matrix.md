# Requirement Traceability Matrix (v1.0 — v0.1.0 MVP Baseline)

| Field | Value |
| :--- | :--- |
| **Document Status** | `v1.0` (Day 4 Complete — Synced with `v0.1.0` MVP Baseline) |
| **Work Item** | `RES-13` (`Create Traceability Matrix v1, verify TDD evidence logs, and sync API contract`) |
| **Release Tag (`v0.1.0`)** | `v0.1.0` (`214f903ea5de5d41d4aaf26a47b37b19680909d6`, annotated tag by Emir Karaduman, `2026-12-24`) |
| **Base Commit SHA (`main`)** | `ee48d78` (Merge PR #16, post-`v0.1.0` traceability v1 baseline) |
| **Target Releases** | `v0.1.0` (Released — MVP Baseline) → `v0.2.0` (Post-CR & NFR) → `v1.0.0` (Code Freeze) |
| **Maintainer** | Muhammet Topcu (with contributions from Emir Karaduman & Samet Küçük) |
| **Technology Stack** | Java 21, Spring Boot `4.2.1`, Maven Wrapper, JUnit 5, Mockito, AssertJ, MockMvc, JaCoCo `0.8.12`, H2 (Test/CI), PostgreSQL (Docker Runtime) |

---

> **Transparency Notice (`ORG-04` — Simulated Client & Synthetic Data):**  
> This project uses an explicitly identified **Simulated Client** (*University Library & Academic Laboratory Operations Coordinator*) and strictly **synthetic** room codes (`SR-101`, `LAB-201`, etc.), user IDs, and reservation records. No external institutional records or personal data are represented below. The `v0.1.0` MVP baseline (`RES-1`–`RES-10`, `TDD-1`–`TDD-5`) is complete on `main`; post-`v0.1.0` deliverables (`IT #1–#3`, `AT #1–#3`, `DEF-01`–`DEF-03`, `CR-01`/`CR-02`, `TDD-6`, `NFR-01`/`NFR-03`, `v0.2.0`/`v1.0.0`) remain explicitly marked as pending.

---

## 1. Requirement Traceability Matrices

### 1.1 User Requirements (`UR-01`–`UR-06`)

| Req ID | Summary | Source (Elicitation / Review) | SRS & UML Models | Jira / PR (Merged on `main`) | Code Modules (Verified on `main`) | Automated Tests & TDD Cycle | Status & Version |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **`UR-01`** | Browse room catalog and query available active rooms for a date/time interval | Elicitation #1 (`Q2`, `CAND-01`), Elicitation #2 (`DA-01`, `WF-01`, `E2-CAND-02`), `REV-02` | `SRS.md` §5, §6.1 (`SYS-05`), §6.4 Scenario #1, §8.1.1 Use Case, §8.1.2 Class | `RES-4` (PR #5/#6/#8/#13), `RES-5` (PR #4 `38c8273`), `RES-7` (PR #11 `a7e74f8`) | `Room`, `RoomType`, `RoomRepository`, `ReservationRepository`, `RoomService`, `RoomController`, `RoomResponse` | `TDD-3` (`RoomControllerIntegrationTest`, `RoomServiceTest`); IT #2 & AT #1 planned Day 5–6 | Implemented & Verified (`v0.1.0`) |
| **`UR-02`** | Reserve an active room within `08:00–20:00` and `30–120` min without overlap; adjacent slots allowed | Elicitation #1 (`Q1`, `Q3`, `CAND-02`–`04`, `CAND-06`), Elicitation #2 (`DA-02`, `DA-03`, `WF-02`–`04`), `REV-02`, `REV-06` | `SRS.md` §5, §6.1 (`SYS-01`–`03`, `SYS-06`–`07`), `FBS-01`, Scenario #1–#2, §8.1.1, §8.1.3 Seq #1, §8.1.4 Seq #2 | `RES-5` (PR #4 `38c8273`), `RES-6` (PR #9 `8adc0e0`, PR #15 `ea97907`), `RES-7` (PR #11 `a7e74f8`), `RES-9` (PR #17 `214f903`) | `ClockConfig`, `ReservationTimeValidator`, `ReservationOverlapValidator`, `ReservationService`, `ReservationController`, `CreateReservationRequest`, `ReservationResponse`, `Room`, `Reservation`, `RoomRepository`, `ReservationRepository` | `TDD-1` (`ReservationTimeValidatorTest`), `TDD-2` (`ReservationConcurrencyIntegrationTest`, `ReservationServiceTest`), `TDD-3` (`ReservationOverlapValidatorTest`), `ReservationControllerIntegrationTest` | Implemented & Verified (`v0.1.0`) |
| **`UR-03`** | Owner (`STUDENT`) or `ADMIN` cancels an active reservation, immediately releasing the slot; unauthorized/invalid-state blocked | Elicitation #1 (`Q5`, `CAND-07`), Elicitation #2 (`DA-05`, `DA-06`, `WF-05`–`07`), `REV-03`, `OQ-04`, `OQ-05` | `SRS.md` §5, §6.1 (`SYS-09`–`11`), `FBS-02`, §6.3 Decision Table, Scenario #3, §8.1.1, §8.1.5 State | `RES-5` (PR #4 `38c8273`), `RES-8` (PR #10 `3cffe16`) | `ReservationCancellationController`, `ReservationCancellationResponse`, `ReservationCancellationService` (`CallerIdentity`), `GlobalExceptionHandler` | `TDD-5` (`ReservationCancellationServiceTest`, `ReservationCancellationControllerTest`); IT #3 & AT #3 planned Day 5–6 | Implemented & Verified (`v0.1.0`) |
| **`UR-04`** | `ADMIN` views and filters all reservations (`roomId`, `status`, `date`); non-admins denied (`403`) | Elicitation #1 (`Q6`, `CAND-08`), Elicitation #2 (`DA-07`, `WF-08`, `WF-09`), `REV-01`, `OQ-05` | `SRS.md` §5, §6.1 (`SYS-08`), Scenario #2, §8.1.1 Use Case, §8.1.2 Class | `RES-5` (PR #4 `38c8273`), `RES-10` (PR #14 `d5accff`) | `AdminController`, `AdminReservationResponse` (`dto/`), `AdminService`, `ReservationRepository.findByAdminFilters` | `TDD-4` (`AdminControllerIntegrationTest`, `AdminServiceTest`), `DomainRepositorySmokeTest`; IT #2 & AT #2 planned Day 5–6 | Implemented & Verified (`v0.1.0`) |
| **`UR-05`** | `ADMIN` activates/deactivates rooms; inactive rooms reject new bookings while preserving existing reservations | Elicitation #1 (`Q6`, `CAND-06`, `CAND-08`, `OQ-03`), Elicitation #2 (`DA-07`, `WF-04`, `WF-10`), `REV-01` | `SRS.md` §5, §6.1 (`SYS-07`, `SYS-12`), Scenario #2, §8.1.1 Use Case, §8.1.4 Seq #2 | `RES-5` (PR #4 `38c8273`), `RES-7` (PR #11 `a7e74f8`), `RES-6` (PR #15 `ea97907`), `RES-10` (PR #14 `d5accff`), `RES-9` (PR #17 `214f903`) | `AdminController`, `RoomStatusUpdateRequest` (`dto/`), `RoomResponse` (`dto/`), `AdminService`, `RoomService`, `ReservationService`, `RoomRepository` | `TDD-3`, `TDD-4` (`AdminControllerIntegrationTest`, `AdminServiceTest`), `ReservationControllerIntegrationTest`, `ReservationServiceTest` | Implemented & Verified (`v0.1.0`) |
| **`UR-06`** | Simultaneous competing booking requests never cause double-booking; at most one succeeds (`201`) and others get `409` | Elicitation #1 (`Q4`, `CAND-05`), Elicitation #2 (`DA-04`, `WF-03`), `RSK-01` | `SRS.md` §5, §6.1 (`SYS-04`), Scenario #2, §8.1.1, §8.1.3 Seq #1, §8.1.4 Seq #2 | `RES-5` (PR #4 `38c8273`), `RES-9` (PR #17 `214f903`) | `RoomRepository.findByIdForUpdate`, `ReservationService.lockActiveRoom` (`@Transactional`, `PESSIMISTIC_WRITE`) | `TDD-2` (`ReservationConcurrencyIntegrationTest` — 10 rounds × 2 threads, `ReservationServiceTest`); Day 5 IT #1 adds 10-thread burst for `NFR-02` | Implemented & Verified (`v0.1.0`) |

---

### 1.2 Functional System Requirements (`SYS-01`–`SYS-12`)

| Req ID | Summary | Source (Elicitation / Review) | SRS & UML Models | Jira / PR (Merged on `main`) | Code Modules (Verified on `main`) | Automated Tests & TDD Cycle | Status & Version |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **`SYS-01`** | Reject `POST /api/reservations` outside `08:00–20:00`, cross-day, `end <= start`, or past `startTime` (`Clock`, `OQ-06`) with `400` | `UR-02`, `CAND-02`, `docs/proposal.md` (`CRQ-01`), `docs/api-contract.md`, `OQ-06` | `SRS.md` §6.1, `FBS-01`, Scenario #1, §8.1.3 Seq #1 | `RES-5` (PR #4 `38c8273`), `RES-6` (PR #9 `8adc0e0`, PR #15 `ea97907`) | `ClockConfig`, `ReservationTimeValidator`, `ReservationService`, `ReservationController`, `CreateReservationRequest`, `ReservationResponse`, `GlobalExceptionHandler` | `ReservationTimeValidatorTest` (14, `TDD-1`), `ReservationServiceTest` (8), `ReservationControllerIntegrationTest` (6) | Implemented & Verified (`v0.1.0`) |
| **`SYS-02`** | Accept `POST /api/reservations` duration only within `30–120` min inclusive; reject `<30` or `>120` min with `400` | `UR-02`, `CAND-03`, `docs/proposal.md` (`CRQ-01`), `docs/api-contract.md` | `SRS.md` §6.1, `FBS-01`, Scenario #1, §8.1.3 Seq #1 | `RES-5` (PR #4 `38c8273`), `RES-6` (PR #9 `8adc0e0`, PR #15 `ea97907`) | `ClockConfig`, `ReservationTimeValidator`, `ReservationService`, `ReservationController`, `CreateReservationRequest`, `ReservationResponse`, `GlobalExceptionHandler` | `ReservationTimeValidatorTest` (14, `TDD-1`), `ReservationServiceTest` (8), `ReservationControllerIntegrationTest` (6) | Implemented & Verified (`v0.1.0`) |
| **`SYS-03`** | Verify room existence (`404`) and active status (`409`) on `POST`, derive `userId` from `X-User-Id` (`403` missing/blank, `OQ-05`), persist `CONFIRMED` (`201`) | `UR-02`, `CAND-06`, `docs/api-contract.md`, `REV-02`, `OQ-05` | `SRS.md` §6.1, `FBS-01`, Scenario #1–#2, §8.1.2–§8.1.4 | `RES-5` (PR #4 `38c8273`), `RES-6` (PR #15 `ea97907`), `RES-9` (PR #17 `214f903`) | `Room`, `Reservation`, `RoomRepository`, `ReservationRepository`, `ReservationService`, `ReservationController`, `CreateReservationRequest`, `ReservationResponse` | `DomainRepositorySmokeTest` (3), `ReservationServiceTest` (8), `ReservationControllerIntegrationTest` (6) | Implemented & Verified (`v0.1.0`) |
| **`SYS-04`** | Serialize concurrent `POST` requests per room via `PESSIMISTIC_WRITE` (`findByIdForUpdate`) — 1 wins (`201`), others fail (`409`) | `UR-06`, `CAND-05`, `docs/proposal.md` (`RSK-01`), `docs/api-contract.md` | `SRS.md` §6.1, `FBS-01`, Scenario #2, §8.1.3–§8.1.4, §8.2 Trade-Off #2 | `RES-5` (PR #4 `38c8273`), `RES-9` (PR #17 `214f903`) | `RoomRepository.findByIdForUpdate` (`@Lock(PESSIMISTIC_WRITE)`), `ReservationService.lockActiveRoom` (`@Transactional`) | `ReservationConcurrencyIntegrationTest` (1 test, 10 concurrent 2-thread rounds, `TDD-2`), `ReservationServiceTest` (8) *(Day 5 IT #1 adds 10-thread burst for `NFR-02`)* | Implemented & Verified (`v0.1.0`) |
| **`SYS-05`** | Expose `GET /api/rooms` catalog (incl. `active`) and `GET /api/rooms/available?date=&start=&end=` excluding busy/inactive rooms (`400` bad params) | `UR-01`, `CAND-01`, `E2-CAND-02`, `REV-02`, `REV-03` | `SRS.md` §6.1, Scenario #1, §8.1.1 Use Case, §8.1.2 Class | `RES-5` (PR #4 `38c8273`), `RES-7` (PR #11 `a7e74f8`) | `RoomController`, `RoomResponse` (`dto/`), `RoomService`, `RoomRepository`, `ReservationRepository` | `RoomControllerIntegrationTest` (5), `RoomServiceTest` (4) (`TDD-3`) | Implemented & Verified (`v0.1.0`) |
| **`SYS-06`** | Reject overlapping `CONFIRMED` bookings (`start1 < end2 && start2 < end1`) with `409`; allow adjacent slots and ignore `CANCELLED` | `UR-02`, `CAND-04`, Elicitation #1 (`Res-1`), `REV-03`, `REV-06` | `SRS.md` §6.1, `FBS-01`, Scenario #1–#2, §8.1.3–§8.1.4 | `RES-5` (PR #4 `38c8273`), `RES-7` (PR #11 `a7e74f8`), `RES-6` (PR #15 `ea97907`), `RES-9` (PR #17 `214f903`) | `ReservationOverlapValidator`, `ReservationRepository.existsOverlappingReservation`, `ReservationService`, `ReservationController` | `ReservationOverlapValidatorTest` (11, `TDD-3`), `DomainRepositorySmokeTest` (3), `ReservationServiceTest` (8), `ReservationControllerIntegrationTest` (6) | Implemented & Verified (`v0.1.0`) |
| **`SYS-07`** | Cross-endpoint inactive-room isolation (`GET /available` excludes, `POST` returns `409`) and non-destructive deactivation (`REV-01`) | `UR-02`, `UR-05`, `CAND-06`, `OQ-03` (Closed), `REV-01`, `REV-02` | `SRS.md` §6.1, Scenario #2, §8.1.4 Seq #2 | `RES-7` (PR #11 `a7e74f8`), `RES-6` (PR #15 `ea97907`), `RES-10` (PR #14 `d5accff`), `RES-9` (PR #17 `214f903`) | `RoomService`, `RoomRepository.findByActiveTrue`, `ReservationService.lockActiveRoom`, `AdminService.updateRoomStatus` | `RoomControllerIntegrationTest` (5), `RoomServiceTest` (4), `ReservationServiceTest` (8), `ReservationControllerIntegrationTest` (6), `AdminControllerIntegrationTest` (7), `AdminServiceTest` (6) | Implemented & Verified (`v0.1.0`) |
| **`SYS-08`** | Expose `GET /api/admin/reservations` with optional `roomId`/`status`/`date` filters (`ADMIN` only; `403` `STUDENT`/missing, `400` malformed) | `UR-04`, `CAND-08`, `REV-01`, `WF-09`, `OQ-05` | `SRS.md` §6.1, Scenario #2, §8.1.1 Use Case, §8.1.2 Class | `RES-5` (PR #4 `38c8273`), `RES-10` (PR #14 `d5accff`) | `AdminController`, `AdminReservationResponse` (`dto/`), `AdminService`, `ReservationRepository.findByAdminFilters` | `AdminControllerIntegrationTest` (7), `AdminServiceTest` (6) (`TDD-4`), `DomainRepositorySmokeTest` (3) | Implemented & Verified (`v0.1.0`) |
| **`SYS-09`** | Authorize `DELETE /api/reservations/{id}` only for `ADMIN` or owning `STUDENT`; missing/blank headers & non-owner → `403`; bad role/ID → `400` | `UR-03`, `CAND-07`, `DA-05`, `WF-05`, `WF-06`, `OQ-05` | `SRS.md` §6.1, `FBS-02`, §6.3 Decision Table, Scenario #3, §8.1.5 State | `RES-5` (PR #4 `38c8273`), `RES-8` (PR #10 `3cffe16`) | `ReservationCancellationController`, `ReservationCancellationService` (`CallerIdentity`), `GlobalExceptionHandler` | `ReservationCancellationServiceTest` (14), `ReservationCancellationControllerTest` (7) (`TDD-5`) | Implemented & Verified (`v0.1.0`) |
| **`SYS-10`** | Enforce cancellation existence (`404`) and lifecycle eligibility (`409` on already `CANCELLED` or `COMPLETED`, auth checked first) | `UR-03`, `CAND-07`, `OQ-04` (Closed), `REV-03` | `SRS.md` §6.1, `FBS-02`, §6.3 Decision Table, Scenario #3, §8.1.5 State | `RES-5` (PR #4 `38c8273`), `RES-8` (PR #10 `3cffe16`) | `ReservationCancellationService`, `ResourceNotFoundException`, `ConflictException`, `GlobalExceptionHandler` | `ReservationCancellationServiceTest` (14), `ReservationCancellationControllerTest` (7) (`TDD-5`) | Implemented & Verified (`v0.1.0`) |
| **`SYS-11`** | Soft-cancel reservation (`CONFIRMED → CANCELLED`), return `200 OK` updated DTO, retain audit row, immediately release slot | `UR-03`, `CAND-07`, `DA-06`, `WF-07`, `REV-03` | `SRS.md` §6.1, `FBS-02`, §6.3 Decision Table, Scenario #3, §8.1.5 State | `RES-5` (PR #4 `38c8273`), `RES-8` (PR #10 `3cffe16`) | `ReservationCancellationController`, `ReservationCancellationResponse`, `ReservationCancellationService` | `ReservationCancellationServiceTest` (14), `ReservationCancellationControllerTest` (7) (`TDD-5`); IT #3 & AT #3 planned Day 5–6 | Implemented & Verified (`v0.1.0`) |
| **`SYS-12`** | Expose `PATCH /api/admin/rooms/{id}/status` (`{"active": true|false}`, `ADMIN` only; `403`/`400`/`404`), enforcing `REV-01` (`SYS-07`) | `UR-05`, `CAND-08`, `OQ-03` (Closed), `REV-01`, `WF-08`, `WF-10` | `SRS.md` §6.1, Scenario #2, §8.1.1 Use Case, §8.1.4 Seq #2 | `RES-5` (PR #4 `38c8273`), `RES-10` (PR #14 `d5accff`) | `AdminController`, `RoomStatusUpdateRequest` (`dto/`), `RoomResponse` (`dto/`), `AdminService`, `RoomRepository` | `AdminControllerIntegrationTest` (7), `AdminServiceTest` (6) (`TDD-4`); IT #2 & AT #2 planned Day 5–6 | Implemented & Verified (`v0.1.0`) |

> **Note on `TDD-5` Coverage (`SYS-09`–`SYS-11`):** At Refactor commit `8e5813c` (PR #10), JaCoCo `0.8.12` recorded **100% line & branch coverage** on `ReservationCancellationService` + `CallerIdentity` (`25/25` lines, `14/14` branches), `ReservationCancellationResponse` (`9/9` lines), and `ReservationCancellationController` (`5/5` lines). Full repository-wide core `service/` package coverage (`>= 80%`) will be archived on Day 6.

---

### 1.3 Product Non-Functional Requirements (`NFR-01`–`NFR-04`)

| NFR ID | Metric & Quantitative Threshold | Workload / Environment | Verification Mechanism & Evidence Path | Status & Target Release |
| :--- | :--- | :--- | :--- | :--- |
| **`NFR-01`** | Performance / Latency: `p95 <= 250 ms`, `0%` unexpected `5xx` | 20 concurrent HTTP requests, `50` rooms, `1,000` synthetic reservations in Docker Compose (Spring Boot `4.2.1`, PostgreSQL) | Automated HTTP benchmark archived in `docs/evidence/nfr/` | Pending (`v0.2.0` / Day 6–7) |
| **`NFR-02`** | Concurrency / Integrity: `0` overlapping `CONFIRMED` bookings (`1` `201`, `N-1` `409`) | `10` simultaneous threads targeting same room & overlapping slot (H2 CI + PostgreSQL Docker) | Multithreaded JUnit 5 test (`TDD-2` / `RES-9`) & Day 5 IT #1 (`docs/evidence/tdd/`, `docs/evidence/nfr/`) | Partially Verified in `v0.1.0` (`SYS-04` verified via `TDD-2` / `RES-9` 2-thread × 10 rounds; 10-thread simultaneous burst scheduled in Day 5 IT #1 & PostgreSQL) |
| **`NFR-03`** | Operability: Cold container startup `<= 20 s`; `GET /actuator/health` `200 OK` in `<= 100 ms` | Single-node Docker Compose (`app` + `postgres`) with synthetic seed data (`10+` rooms) | Docker Compose startup & healthcheck log archived in `docs/evidence/nfr/` | Pending (`v0.2.0`–`v1.0.0` / Day 6–7) |
| **`NFR-04`** | Access Control / Security: `100%` unauthorized requests return `403 Forbidden`, `0` unauthorized mutations, `0` leaked stack traces | Full negative auth matrix across `POST`, `DELETE`, `GET /admin`, `PATCH /admin` | `GlobalExceptionHandler` (`RES-5`), `ReservationControllerIntegrationTest` (`RES-6` PR #15), `TDD-5` (`RES-8` PR #10), `TDD-4` (`RES-10` PR #14) | Verified across all MVP endpoints in `v0.1.0` |

---

### 1.4 Organizational & Development Process Requirements (`ORG-01`–`ORG-06`)

| ORG ID | Requirement Summary | Source | Verification Artifact / Mechanism | Status |
| :--- | :--- | :--- | :--- | :--- |
| **`ORG-01`** | Protected `main` branch, short-lived `feat/RES-<id>-*` branches, ≥1 substantive peer review, **Merge Commit ONLY** | `SRS.md` §9.1, `docs/kanban-policies.md` §3 & §5 | GitHub branch protection & PR #1–#17 merge commit history (`git log --merges`) | Active & Verified |
| **`ORG-02`** | Automated CI gate (`./mvnw -B clean test`, JDK 21 Temurin) with uploaded JUnit & JaCoCo artifacts | `SRS.md` §9.1, `docs/proposal.md` | `.github/workflows/ci.yml` (`build-and-test`, `package-release`) | Active & Verified |
| **`ORG-03`** | Core business logic (`com.campus.reservation.service`) achieves **≥80% line coverage** via JaCoCo `0.8.12` | `SRS.md` §9.1, `docs/proposal.md` | `pom.xml` (`jacoco-maven-plugin:0.8.12`); final report archived Day 6 (`docs/evidence/`) | Configured; final ≥80% gate due `v0.2.0` / `v1.0.0` |
| **`ORG-04`** | Synthetic data only, zero committed secrets, transparent simulated client & AI usage logging | `SRS.md` §9.1, Course Guide §15 | Transparency notices across all `docs/*.md`; `docs/ai-usage-log.md` *(to be added/verified before Day 10)* | Partially Complete (`ai-usage-log.md` pending) |
| **`ORG-05`** | Requirements remain traceable to code/tests and aligned with `docs/api-contract.md` | `SRS.md` §9.1 | `docs/traceability-matrix.md` (`RES-13`) & synced `docs/api-contract.md` (`RES-13`) | Active (`v1.0` synced with `v0.1.0`) |
| **`ORG-06`** | Jira Kanban WIP limits (`Ready [3]`, `In Progress [3]`, `Review [2]`), Cycle Time (`In Progress → Done`), DoD, English repo artifacts | `SRS.md` §9.1, `docs/kanban-policies.md` | Jira board (`RES-*`), English commit/PR/doc history, `docs/evidence/kanban/` snapshots | Active (Day 4 baseline snapshot by Samet) |

---

### 1.5 Controlled Post-MVP Change Requests Watchlist (`CR-01`–`CR-02`)

| CR ID | Candidate Scope | Open Question | Target Artifacts | Status |
| :--- | :--- | :--- | :--- | :--- |
| **`CR-01`** | Laboratory approval workflow activating `PENDING_APPROVAL` and adding `REJECTED` + `ADMIN` approve/reject endpoints | `OQ-01` (Closed) | `docs/change-log.md`, `docs/client-cr-feedback.md`, `TDD-6` (`RES-14`), `SRS.md` v1.1 §6.3, §8.1.1–8.1.5 | Implemented & Verified (`TDD-6` / `RES-14` — PR pending merge) |
| **`CR-02`** | Student 15-minute pre-start cancellation cutoff via `Clock` (`409` inside cutoff) with `ADMIN` override | `OQ-02` (Closed) | `docs/change-log.md`, `docs/client-cr-feedback.md`, `TDD-6` (`RES-14`), `SRS.md` v1.1 §6.3–6.4, §8.1.5 | Implemented & Verified (`TDD-6` / `RES-14` — PR pending merge) |

---

## 2. TDD Evidence Inventory & Log Audit (`docs/evidence/tdd/`)

> Existing log files in `docs/evidence/tdd/` were audited **in place** without renaming or modifying historical test outputs.

| Cycle | Jira / Owner / PR | Red Commit & Log Audit | Green Commit & Log Audit | Refactor Commit & Log Audit | Status |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **`TDD-1`** (`SYS-01`, `SYS-02`) | `RES-6` / Emir Karaduman / PR #9 (`8adc0e0`) | `59f76e6` — `docs/evidence/tdd/tdd1-red.txt` (`16,398 B`, UTF-8 BOM, `Tests run: 18, Failures: 9, Errors: 0`, `BUILD FAILURE`) | `da18832` — `docs/evidence/tdd/tdd1-green.txt` (`9,736 B`, UTF-8 BOM, `Tests run: 18, Failures: 0, Errors: 0`, `BUILD SUCCESS`) | `b3568e2` (plus `f89d149` English comments); no separate refactor log file committed | Verified on `main` (`v0.1.0`) |
| **`TDD-2`** (`SYS-03`, `SYS-04`, `NFR-02`) | `RES-9` / Emir Karaduman / PR #17 (`214f903`) | `d902da2` — `docs/evidence/tdd/tdd2-red.txt` (`25,853 B`, UTF-8, `Tests run: 74, Failures: 1, Errors: 0`, `BUILD FAILURE` — reproduced `Round 1: expected: <1> but was: <2>`) | `8fa559b` — `docs/evidence/tdd/tdd2-green.txt` (`24,444 B`, UTF-8, `Tests run: 74, Failures: 0, Errors: 0`, `BUILD SUCCESS`) | `0fda387` — `docs/evidence/tdd/tdd2-refactor.txt` (`24,444 B`, UTF-8, `Tests run: 74, Failures: 0, Errors: 0`, `BUILD SUCCESS`) | Verified on `main` (`v0.1.0`) |
| **`TDD-3`** (`SYS-05`, `SYS-06`, `SYS-07`) | `RES-7` / Samet Küçük / PR #11 (`a7e74f8`) | `1f42e55` — `docs/evidence/tdd/tdd3-red.txt` (`46,162 B`, UTF-8, `Tests run: 20, Failures: 7, Errors: 9`, `BUILD FAILURE`; archived in `c74f1cc`) | `e3bbed8` — `docs/evidence/tdd/tdd3-green.txt` (`13,207 B`, UTF-8, `Tests run: 20, Failures: 0, Errors: 0`, `BUILD SUCCESS`; archived in `c74f1cc`) | `fd54d1d` — `docs/evidence/tdd/tdd3-refactor.txt` (`13,366 B`, UTF-8, `Tests run: 24, Failures: 0, Errors: 0`, `BUILD SUCCESS`) | Verified on `main` (`v0.1.0`) |
| **`TDD-4`** (`SYS-08`, `SYS-12`, `SYS-07`, `NFR-04`) | `RES-10` / Samet Küçük / PR #14 (`d5accff`) | `9b9b1f8` — `docs/evidence/tdd/tdd4-red.txt` (`29,716 B`, UTF-8, `Tests run: 66, Failures: 7, Errors: 0`, `BUILD FAILURE`) | `f1272b6` — `docs/evidence/tdd/tdd4-green.txt` (`22,742 B`, UTF-8, `Tests run: 66, Failures: 0, Errors: 0`, `BUILD SUCCESS`) | `a04cba4` — `docs/evidence/tdd/tdd4-refactor.txt` (`22,858 B`, UTF-8, `Tests run: 72, Failures: 0, Errors: 0`, `BUILD SUCCESS`) | Verified on `main` (`v0.1.0`) |
| **`TDD-5`** (`SYS-09`, `SYS-10`, `SYS-11`, `NFR-04`) | `RES-8` / Muhammet Topcu / PR #10 (`3cffe16`) | `ff92f13` — `docs/evidence/tdd/tdd5-red.txt` (`28,212 B`, UTF-8, `Tests run: 21, Failures: 21, Errors: 0`, `BUILD FAILURE`) | `4a36916` — `docs/evidence/tdd/tdd5-green.txt` (`14,362 B`, UTF-8, `Tests run: 25, Failures: 0, Errors: 0`, `BUILD SUCCESS`) | `8e5813c` (100% JaCoCo line & branch coverage on cancellation classes); no separate refactor log file committed | Verified on `main` (`v0.1.0`) |
| **`TDD-6`** (`CR-01`, `CR-02`) | `RES-14` / Muhammet Topcu / PR pending merge | `30ce630` — `docs/evidence/tdd/tdd6-red.txt` (`65,376 B`, UTF-8, `Tests run: 57, Failures: 13, Errors: 1`, `BUILD FAILURE`) | `e0ac564` — `docs/evidence/tdd/tdd6-green.txt` (`141,968 B`, UTF-8, `Tests run: 120, Failures: 0, Errors: 0`, JaCoCo >=80% PASS, `BUILD SUCCESS`) | Refactor commit on `feat/RES-14-tdd6-cr01-cr02` — `docs/evidence/tdd/tdd6-refactor.txt` (`73,097 B`, UTF-8, `Tests run: 123, Failures: 0, Errors: 0`, JaCoCo >=80% PASS, `BUILD SUCCESS`) | Verified on branch (PR pending merge for `v0.2.0`) |

---

## 3. Merged Pull Requests (`PR #1`–`PR #26`) & Release Tag Tracking

### 3.1 Pull Requests Merged to `main` (Merge Commit Only — `ORG-01`)

| PR # | Merge Commit SHA | Date | Jira Key | Branch | Summary |
| :---: | :---: | :---: | :---: | :--- | :--- |
| **#1** | `0db6256` | 2026-12-21 | `RES-1` | `feat/RES-1-ci-and-docs` | Spring Boot `4.2.1` skeleton, `.github/workflows/ci.yml`, `docs/api-contract.md` |
| **#2** | `fc5d2ad` | 2026-12-21 | `RES-3` | `feat/RES-3-proposal-and-srs` | `docs/proposal.md` and initial Chapter 4 `docs/SRS.md` template |
| **#3** | `cedde33` | 2026-12-21 | `RES-2` | `feat/RES-2-kanban-and-risks` | `docs/kanban-policies.md` and `docs/stakeholders-and-risks.md` |
| **#4** | `38c8273` | 2026-12-22 | `RES-5` | `feat/RES-5-domain-model` | Core entities, enums, repositories (`PESSIMISTIC_WRITE`), `GlobalExceptionHandler`, smoke tests |
| **#5** | `3055b4a` | 2026-12-22 | `RES-4` | `feat/RES-4-elicitation-and-specs` | Elicitation #1, Independent Review Record (`REV-01`–`REV-06`), `SYS-05`–`SYS-08`, `FBS-01` |
| **#6** | `421e7f9` | 2026-12-22 | `RES-4` | `feat/RES-4-elicitation-2` | Elicitation #2 (`docs/elicitation-2-document-analysis.md`) |
| **#7** | `0e53f2d` | 2026-12-22 | `RES-5` | `docs/RES-5-srs-sys-nfr` | `SYS-01`–`SYS-04`, measurable `NFR-01`–`NFR-04`, `ORG-01`–`ORG-05` in `docs/SRS.md` |
| **#8** | `73b8eab` | 2026-12-22 | `RES-4` | `feat/RES-4-srs-specs` | Consolidated Day 2 `docs/SRS.md` (`v0.9` — `UR-01`–`06`, `SYS-01`–`12`, `FBS-01`–`02`, Decision Table) |
| **#9** | `8adc0e0` | 2026-12-23 | `RES-6` | `feat/RES-6-opening-hours` | `TDD-1`: `ClockConfig`, `ReservationTimeValidator`, tests & `tdd1-red/green.txt` |
| **#10** | `3cffe16` | 2026-12-23 | `RES-8` | `feat/RES-8-cancellation` | `TDD-5`: Cancellation controller/response/service, tests & `tdd5-red/green.txt` |
| **#11** | `a7e74f8` | 2026-12-23 | `RES-7` | `feat/RES-7-availability-and-overlap` | `TDD-3`: `RoomController`, `RoomResponse`, `RoomService`, `ReservationOverlapValidator`, tests & `tdd3-red/green/refactor.txt` |
| **#12** | `c6dfdf4` | 2026-12-23 | `RES-4` | `docs/srs-architecture-sequence2` | `SRS.md` Sequence Diagram #2 (§8.1.4) & §8.2 Architecture + 4 justified trade-offs |
| **#13** | `217bb7f` | 2026-12-23 | `RES-4` | `feat/RES-4-uml-and-scenario-3` | Assembled complete `docs/SRS.md` `v1.0` (Scenarios #1–#3, 5 UML diagrams, reconciled IDs) |
| **#14** | `d5accff` | 2026-12-24 | `RES-10` | `feat/RES-10-admin-endpoints` | `TDD-4`: `AdminController`, `AdminReservationResponse`, `RoomStatusUpdateRequest`, `AdminService`, tests & `tdd4-red/green/refactor.txt` |
| **#15** | `ea97907` | 2026-12-24 | `RES-6` | `feat/RES-6-create-reservation` | `POST /api/reservations`: `ReservationController`, `CreateReservationRequest`, `ReservationResponse`, `ReservationService`, unit & integration tests |
| **#16** | `ee48d78` | 2026-12-24 | `RES-13` | `feat/RES-13-traceability-matrix` | `docs/traceability-matrix.md` `v1.0-draft`, `docs/api-contract.md` sync, `TDD-1`/`3`/`5` audit |
| **#17** | `214f903` | 2026-12-24 | `RES-9` | `feat/RES-9-concurrency` | `TDD-2`: `@Transactional` + `PESSIMISTIC_WRITE` (`lockActiveRoom`), `ReservationConcurrencyIntegrationTest`, `tdd2-red/green/refactor.txt` |
| **#18** | `b74de14` | 2026-12-24 | `RES-13` | `feat/RES-13-traceability-v010` | Completed `docs/traceability-matrix.md` `v1.0` & synced `SRS.md` header with `v0.1.0` tag |
| **#19** | `31272ca` | 2026-12-24 | `RES-2` | `docs/day4-kanban-metrics-improvement-1` | Day 4 Kanban flow metrics baseline, Jira snapshot/export, and Process Improvement #1 |
| **#20** | `d8a7b95` | 2026-12-25 | `RES-18` | `feat/RES-18-integration-test-2` | Integration Test #2, `DEF-02` sanitized `400` error fix (`GlobalExceptionHandler`), `AdminService` row-lock alignment |
| **#21** | `933b4ee` | 2026-12-25 | `RES-19` | `feat/RES-19-integration-test-3` | Integration Test #3 (`ReservationCancellationEndToEndIntegrationTest` + `it3-pass.txt`) |
| **#22** | `03910ee` | 2026-12-25 | `RES-18` | `feat/RES-18-defect-log-and-client-cr` | `docs/defect-log.md` (`DEF-02` / `RES-27`) and `docs/client-cr-feedback.md` (`CR-01`/`CR-02`) |
| **#23** | `b7d3309` | 2026-12-25 | `RES-17` | `feat/RES-17-integration-test-1` | Integration Test #1 (`ReservationBookingConcurrencyIntegrationTest` + `it1-pass.txt`, 10-thread bursts) |
| **#24** | `65f8cc8` | 2026-12-25 | `RES-19` / `RES-28` | `feat/RES-19-def03-and-change-log` | `DEF-03` concurrent cancellation lock fix (`2c06018`), `docs/defect-log.md`, `docs/change-log.md` (`CR-01`/`CR-02`) |
| **#25** | `6143959` | 2026-12-25 | `RES-29` | `fix/RES-29-def01-userid-length` | `DEF-01` `X-User-Id` max length (64 chars) validation & `docs/defect-log.md` record |
| **#26** | `06230c6` | 2026-12-26 | `RES-15` | `feat/RES-15-nfr-health-jacoco` | Health/safe logging, `jacoco-check >= 80%` CI gate (`clean verify`), `NfrVerificationIntegrationTest`, `scripts/verify-nfrs.ps1` |

### 3.2 Release Tag Tracking

| Release Tag | Target Scope | Date | Full Commit SHA | Status |
| :--- | :--- | :---: | :---: | :---: |
| **`v0.1.0`** | MVP baseline (`RES-1`–`RES-10`, `TDD-1`–`TDD-5`, `SRS v1.0`) | 2026-12-24 (Day 4) | `214f903ea5de5d41d4aaf26a47b37b19680909d6` | Released |
| **`v0.2.0`** | Integration & Acceptance Tests, `CR-01`/`CR-02` (`TDD-6`), JaCoCo ≥80%, NFR verification | 2026-12-26 (Day 6) | *Pending* | Pending |
| **`v1.0.0`** | Code Freeze (Docker Compose, `SETUP.md`, `user-guide.md`, `tdd-evidence.md`, final traceability) | 2026-12-28 (Day 8) | *Pending* | Pending |

---

## 4. Day 4 v1.0 Audit Summary & Post-`v0.1.0` Traceability Roadmap

- **`v0.1.0` MVP Baseline Complete:** All `UR-01`–`UR-06`, `SYS-01`–`SYS-12`, and `TDD-1`–`TDD-5` cycles are implemented, peer-reviewed, merged via **Merge Commit ONLY**, and traced to annotated release tag **`v0.1.0`** (`214f903ea5de5d41d4aaf26a47b37b19680909d6`).
- **Verified Test Baseline on `main` (`ee48d78`):** **87 / 87 tests passing** (`BUILD SUCCESS`) across **13 test classes** (`AdminControllerIntegrationTest`: 7, `AdminServiceTest`: 6, `DomainRepositorySmokeTest`: 3, `ReservationApplicationTests`: 1, `ReservationCancellationControllerTest`: 7, `ReservationCancellationServiceTest`: 14, `ReservationConcurrencyIntegrationTest`: 1, `ReservationControllerIntegrationTest`: 6, `ReservationOverlapValidatorTest`: 11, `ReservationServiceTest`: 8, `ReservationTimeValidatorTest`: 14, `RoomControllerIntegrationTest`: 5, `RoomServiceTest`: 4).
- **Remaining Day 5–6 Items (`v0.2.0`):**
  - Integration Tests #1–#3 (incl. `NFR-02` 10-thread burst check in IT #1 and `SYS-12` malformed-boolean check + PostgreSQL `findByAdminFilters` validation in IT #2), Acceptance Tests #1–#3.
  - Defect Log (`docs/defect-log.md`, `DEF-01`–`DEF-03`) & Change Log (`docs/change-log.md`, `CR-01`/`CR-02` after Day 5 simulated client checkpoint).
  - `TDD-6` (`CR-01`/`CR-02` requirement change through tests) & repository-wide JaCoCo **≥80% line coverage** report on `com.campus.reservation.service`.
- **Remaining Day 7–8 Items (`v1.0.0` Code Freeze):**
  - `NFR-01` latency benchmark and `NFR-03` container startup/`/actuator/health` evidence (`docs/evidence/nfr/`).
  - Docker Compose & `docs/SETUP.md`, `docs/user-guide.md`, unified `docs/tdd-evidence.md`, `docs/ai-usage-log.md` (`ORG-04`), and final `v1.0.0` SHA sync.

---

## 5. Change History

| Version | Date | Author | Summary of Changes | Jira Key / Tag |
| :--- | :--- | :--- | :--- | :--- |
| `1.0-draft` | 2026-12-24 | Muhammet Topcu | Created initial Traceability Matrix baseline (`UR-01`–`06`, `SYS-01`–`12`, `NFR-01`–`04`, `ORG-01`–`06`, `CR-01`–`02` watchlist), audited `docs/evidence/tdd/` logs in place (`TDD-1`, `TDD-3`, `TDD-5`), indexed merged PR #1–#13, and recorded open `v0.1.0` gaps. | `RES-13` |
| `1.0` | 2026-12-24 | Muhammet Topcu | Completed `v0.1.0` MVP traceability: integrated PR #14 (`RES-10` / `TDD-4`), PR #15 (`RES-6` `POST` endpoint), PR #16 (`RES-13` v1), PR #17 (`RES-9` / `TDD-2`), audited `tdd2`/`tdd4` logs, and recorded annotated release tag `v0.1.0` (`214f903ea5de5d41d4aaf26a47b37b19680909d6`). | `RES-13` / `v0.1.0` |
| `1.1` | 2026-12-26 | Muhammet Topcu | Enacted `CR-01` & `CR-02` traceability (`TDD-6` / `RES-14`: Red `30ce630`, Green `e0ac564`, Refactor, `123/123` passing + JaCoCo >=80% PASS), indexed merged PR #18–#26, and recorded `OQ-01`/`OQ-02` closure. | `RES-14` / `TDD-6` |

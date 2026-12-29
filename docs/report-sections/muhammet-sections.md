# Final Report — Muhammet Topcu Draft Sections (Day 9)

| Field | Value |
| :--- | :--- |
| **Document Status** | Day 9 Individual Draft — Ready for Day 10 Team Merge into `docs/final-report.md` |
| **Work Item** | `RES-16` (Final Packaging, Report Consolidation & Submission Preparation) |
| **Author** | Muhammet Topcu (`mantuhotep` / Jira: `MT`) |
| **Evaluated Release Tag** | `v1.0.0` (`b98861295ab468c1f53fcd090e2a819d61f8573e`, annotated tag object `8530e10ba048768d9c6bc24ada266a60e1fb96e8`, `2026-12-28`) |
| **Repository Baseline (`main`)** | `3073238` (Merge PR #39 — `RES-25` Independent Setup, Client Acceptance & Frozen Jira Metrics) |
| **Technology Stack** | Java 21 (Eclipse Adoptium), **Spring Boot `4.2.1`**, Maven Wrapper, JUnit 5, Mockito, AssertJ, MockMvc, JaCoCo `0.8.12`, H2 (Test/CI), PostgreSQL 16 (Docker Compose) |
| **Course Deadline** | January 1, 2027 — 23:59 (target upload: 15:00–16:30) |

---

> **Transparency & Academic Honesty Notice (`ORG-04`):**  
> This project uses an explicitly identified **Simulated Client** (*University Library & Academic Laboratory Operations Coordinator*) and an external peer reviewer (`Mehmet Balcı`, *Peer Student from Another SWE Project Team*). All room codes (`SR-101`, `LAB-201`, etc.), user identifiers, reservations, and benchmark datasets are strictly **synthetic** (zero real student PII, zero committed secrets). AI assistance is transparently logged in [`docs/ai-usage-log.md`](../ai-usage-log.md). All metrics, commit SHAs, and PR references below are verified directly against `origin/main` (`3073238`).

---

## 0. Team Master Outline (9-Section Plan for Day 10 `docs/final-report.md` Merge)

To coordinate Day 10 assembly cleanly across all three team members without duplicated prose or broken cross-references, this draft follows the shared 9-section outline below:

| Report Section | Title | Assigned Author | Source Draft / Reference |
| :---: | :--- | :--- | :--- |
| **§1** | Executive Summary & Product Scope | **Muhammet Topcu** | This document (§1) |
| **§2** | Kanban Process, Flow Metrics & Process Improvements #1–#2 | Abdul Samet Küçük | Samet Day 9 draft + [`day8-frozen-flow-metrics.md`](../evidence/kanban/day8-frozen-flow-metrics.md) |
| **§3** | Requirements Engineering, Validation & UML Design Evolution | **Muhammet Topcu** | This document (§3) |
| **§4** | Architecture, Justified Trade-Offs & Repository / CI Governance | Emir Karaduman | Emir Day 9 draft + [`SRS.md`](../SRS.md) §8.2 |
| **§5** | Controlled Change Management & Requirement Change Through Tests | **Muhammet Topcu** | This document (§5) |
| **§6.1–6.3** | Test Strategy, JaCoCo Coverage & Measurable NFR Results | **Muhammet Topcu** | This document (§6.1–6.3) |
| **§6.4** | Defect Log (`DEF-01`–`DEF-03`), Fault Injection & CI Gate Proof | Abdul Samet Küçük & Emir Karaduman | Samet/Emir Day 9 drafts + [`defect-log.md`](../defect-log.md), [`fault-injection-report.md`](../evidence/fault-injection-report.md), [`ci-failure-evidence.md`](../evidence/ci/ci-failure-evidence.md) |
| **§7** | Build, Deployment, Rollback Demo & Independent Setup Attempt | Emir Karaduman & Abdul Samet Küçük | Emir/Samet Day 9 drafts + [`SETUP.md`](../SETUP.md), [`rollback-demo-report.md`](../evidence/rollback-demo-report.md), [`independent-setup-report.md`](../evidence/independent-setup-report.md) |
| **§8.1** | Simulated Client Final Acceptance & Sign-Off | Abdul Samet Küçük | [`client-acceptance-feedback.md`](../client-acceptance-feedback.md) |
| **§8.2–8.3** | Unresolved Limitations & External Dependencies / Licenses | **Muhammet Topcu** | This document (§8.2–8.3) |
| **§9.1–9.2** | Individual Contributions: Emir Karaduman & Abdul Samet Küçük | Emir & Samet | Respective Day 9 drafts |
| **§9.3–9.4** | Individual Contribution: Muhammet Topcu & Responsible Use of AI | **Muhammet Topcu** | This document (§9.3–9.4) + [`ai-usage-log.md`](../ai-usage-log.md) |

---

## 1. Executive Summary & Product Scope

### 1.1 Problem Statement & Expected Value
Manual spreadsheet and paper sign-up workflows for shared campus study rooms and laboratories frequently lead to double-bookings, unauthorized cancellations, unclear maintenance closures, and unfair monopolization of peak slots (`08:00–20:00`). The **Study Room & Laboratory Reservation System** (Topic 1) delivers a reliable, rule-enforced **RESTful backend API** (Java 21, Spring Boot `4.2.1`, H2 for fast CI/TDD, PostgreSQL 16 via Docker Compose) that:
- Prevents overlapping active bookings deterministically under concurrent requests via row-level `PESSIMISTIC_WRITE` locking (`NFR-02`).
- Enforces operational window (`08:00–20:00`), duration (`30–120` min), same-day, and past-time guards via an injectable `java.time.Clock` (`OQ-06`).
- Supports immediate slot discovery and release using strict half-open interval semantics (`start1 < end2 && start2 < end1`, `REV-06`).
- Protects cancellation and administrative endpoints through uniform role- and ownership-based access control (`OQ-05`, `NFR-04`) with sanitized error payloads (`DEF-02`).
- Provides repeatable Docker Compose packaging, operational health checks (`/actuator/health`, `NFR-03`), and verified rollback/roll-forward safety.

### 1.2 Release Progression (`v0.1.0` → `v0.2.0` → `v1.0.0`)

| Release Tag | Date | Commit SHA / Tag Object | Key Scope Delivered |
| :---: | :---: | :--- | :--- |
| **`v0.1.0`** | `2026-12-24` | `214f903ea5de5d41d4aaf26a47b37b19680909d6` (tag `760efed`) | **MVP Baseline:** `RES-1`–`RES-10` & `RES-13`, Chapter 4 SRS `v1.0`, 5 UML diagrams, `TDD-1`–`TDD-5`, Traceability Matrix `v1.0`, Day 4 Kanban baseline & Process Improvement #1. |
| **`v0.2.0`** | `2026-12-26` | `9790ab6a9223979eb43ce72cd320c11781fb5def` (tag `3c636e9`) | **Change Requests & NFR Baseline:** `IT #1–#3`, genuine defects `DEF-01`–`DEF-03` closed, `TDD-6` (`CR-01` & `CR-02`), `AT #1–#2`, `/actuator/health`, `NFR-01`–`NFR-04` benchmarks, and enforced `>= 80%` unfiltered JaCoCo CI gate. |
| **`v1.0.0`** | `2026-12-28` | `b98861295ab468c1f53fcd090e2a819d61f8573e` (tag `8530e10`) | **Code Freeze Release:** Docker Compose + PostgreSQL 16 + Criteria `Specification` fix (`PR #33`), Controlled CI Failure `#153`/`#154` (`PR #34`), Controlled Fault Injection & Process Improvement #2 (`PR #35`), Quick-Start Guide (`PR #32`), `tdd-evidence.md` & `unresolved-limitations.md` (`PR #36`), refined `SETUP.md` & `v0.2.0` Rollback Demo (`PR #37`), and full SHA sync (`PR #38`). *(Post-freeze `RES-25` docs/metrics merged on `main` at `3073238`, PR #39.)* |

Across Days 1–8, all **`39 / 39`** Pull Requests entered `main` via **Merge Commit ONLY** (`ORG-01`, Squash Merge disabled), preserving every original Red–Green–Refactor revision.

### 1.3 Simulated Client Transparency & Scope
Per [`docs/proposal.md`](../proposal.md) §2.1 and `ORG-04`, all three client checkpoints—initial elicitation (`RES-4`), mid-project change approval ([`docs/client-cr-feedback.md`](../client-cr-feedback.md)), and final acceptance ([`docs/client-acceptance-feedback.md`](../client-acceptance-feedback.md))—were conducted with an explicitly labeled **Simulated Client** (*University Library & Academic Laboratory Operations Coordinator*).

- **5 Core MVP Capabilities Delivered (`v0.1.0`):**
  1. Room catalog & real-time availability query (`GET /api/rooms`, `GET /api/rooms/available`).
  2. Reservation creation with time/duration/past-time validation & strict overlap protection (`POST /api/reservations`).
  3. Concurrent booking serialization via `@Transactional` + `PESSIMISTIC_WRITE` locking.
  4. Authorized reservation cancellation & immediate slot release (`DELETE /api/reservations/{id}`).
  5. Administrative reservation filtering & non-destructive room active-status toggle (`GET /api/admin/reservations`, `PATCH /api/admin/rooms/{id}/status`, `REV-01`).
- **2 Approved Post-MVP Change Requests Delivered (`v0.2.0`):**
  - **`CR-01`:** `STUDENT` `LABORATORY` bookings start in `PENDING_APPROVAL` (blocking overlaps) until `ADMIN` calls `PATCH /api/admin/reservations/{id}/approve` (`CONFIRMED`) or `/reject` (`REJECTED`, slot released).
  - **`CR-02`:** `STUDENT` cancellations require `now(clock) <= startTime - 15 min` (inclusive); `< 15 min` or past start returns `409 Conflict`, while `ADMIN` retains unconditional override.
- **Explicitly Deferred Scope (Out of Scope for `v1.0.0`):**
  - Real university SSO/JWT authentication (`UL-01`), graphical web frontend UI (`UL-02`), scheduled `COMPLETED` status sweep (`UL-03`), Flyway/Liquibase versioned migrations (`UL-05`), overnight/recurring bookings, external calendar sync (`CAND-11`), recurring weekly series (`CAND-12`), email reminders & color-coded calendar grids (`E2-CAND-01`), booking quotas, waitlists, and room CRUD (`POST`/`DELETE /api/admin/rooms`) (`UL-06`).

### 1.4 Honest Plan Deviations
Documented transparently for auditability rather than silently reconciled:
1. **Spring Boot Version (`4.2.1` vs. Plan Template `3.4.x`):** Initial team execution plans referenced Spring Boot `3.4.x`, whereas the initialized project scaffold (`pom.xml`) used **`Spring Boot 4.2.1`** (Hibernate ORM `7.4.18.Final`, Java 21). All documentation (`SRS.md`, `traceability-matrix.md`, `user-guide.md`, `SETUP.md`, and this report) follows the actual verified `pom.xml` version **`4.2.1`**.
2. **`RES-30` Pre-Slicing Under Process Improvement #1:** Acceptance Test #3 and the Day 6 JaCoCo coverage report were originally planned inside `RES-14`, then cleanly split into single-owner Jira card **`RES-30`** (`PR #29`, `b80bbdf`) to obey the single-PR / `<= 1` working-day pre-slicing rule (`docs/kanban-policies.md` `v1.1`).
3. **Post-`v0.2.0` Tag Merges Folded into `v1.0.0`:** On Day 6, `v0.2.0` was tagged at `9790ab6` (`PR #30`, Emir `RES-15`). Muhammet's `PR #29` (`b80bbdf`, `RES-30` `AT #3` + JaCoCo archive) and Samet's `PR #31` (`c818b34`, Day 6 Kanban metrics) merged immediately afterward on Day 6 and are fully included in the **`v1.0.0`** Code Freeze release (`b988612`).

---

## 3. Requirements Engineering, Validation & UML Design Evolution

### 3.1 Dual Elicitation & Stakeholder Alignment
- **Elicitation #1 — Semi-Structured Simulated Client Interview (`docs/elicitation-1-interview.md`, Owner: Abdul Samet Küçük, `PR #5` `3055b4a`):** Produced initial requirement candidates `CAND-01`–`CAND-13` and open questions `OQ-01`–`OQ-03` covering peak-hour bounds (`08:00–20:00`), duration (`30–120` min), conflict semantics, cancellation, admin oversight, and deferred features.
- **Elicitation #2 — Document & Policy Analysis + Wireframe Walkthrough (`docs/elicitation-2-document-analysis.md`, Owner: Muhammet Topcu, `PR #6` `421e7f9`):** Reviewed facility usage rules and wireframe workflows (`W1`–`W3`) to cross-check completeness and scope discipline:
  - Approved **`E2-CAND-02`** (standardized room code `SR-101`/`LAB-201`, room type, and capacity visibility mapped to `UR-01`, `SYS-05`, `RES-7`).
  - Rejected **`E2-CAND-01`** (email reminders and color-coded calendar grid) as MVP scope creep (`REV-05`).
  - Surfaced `OQ-05` (uniform missing-header behavior) and `OQ-06` (past-interval guard via injectable `Clock`).

### 3.2 Independent Requirement Review (`Mehmet Balcı`, `REV-01`–`REV-06`)
Before freezing the SRS baseline, [`docs/requirement-review-record.md`](../requirement-review-record.md) recorded a structured peer review conducted with **`Mehmet Balcı`** (*Peer Student from Another SWE Project Team*) across all seven course quality criteria (Validity, Consistency, Completeness, Realism, Verifiability, Comprehensibility, Traceability). Six substantive issues were logged and resolved:

| Issue ID | Quality Dimension | Core Resolution Locked into `SRS.md` |
| :---: | :--- | :--- |
| **`REV-01`** | Completeness | Closed `OQ-03`: room deactivation (`active = false`) blocks new bookings (`409`) and hides the room from availability while **preserving existing bookings** for admin review (`SYS-07`, `SYS-08`, `SYS-12`). |
| **`REV-02`** | Consistency & Completeness | Separated malformed query/range (`400`), unknown room ID (`404`), and inactive/conflicting room (`409`). |
| **`REV-03`** | Completeness (State Edge) | Mandated immediate slot release for `CANCELLED` bookings and `409 Conflict` when re-cancelling `CANCELLED`/`COMPLETED` rows (`SYS-09`–`SYS-11`, State Diagram). |
| **`REV-04`** | Verifiability & Comprehensibility | Converted vague NFR wording into quantified thresholds (`p95 <= 250 ms`, `0` overlaps under `10` threads, cold start `<= 20 s` / health `<= 100 ms`, `100%` `403` + `0` leaks). |
| **`REV-05`** | Validity & Classification | Moved process/CI/TDD rules (`CAND-10`) out of functional requirements into `ORG-01`–`ORG-06` (`SRS.md` §9.1); rejected email reminders & rich calendar UI (`E2-CAND-01`). |
| **`REV-06`** | Comprehensibility & Verifiability | Locked strict half-open inequality `start1 < end2 && start2 < end1` so adjacent slots (`10:00–11:00` and `11:00–12:00`) are explicitly permitted (`SYS-06`). |

### 3.3 Chapter 4 SRS (`v1.1.1`) & Traceability Matrix (`v1.4`)
The consolidated [`docs/SRS.md`](../SRS.md) (`v1.1.1`, synced to `v1.0.0` `b988612`) adapts Sommerville Chapter 4 and ISO/IEC/IEEE 29148:2018 principles with zero TBDs remaining:
- **Requirements Baseline:** `6` User Requirements (`UR-01`–`UR-06`), `12` System Requirements (`SYS-01`–`SYS-12`) with Given–When–Then acceptance criteria, `4` quantified Product NFRs (`NFR-01`–`NFR-04`), and `6` Organizational/Process Requirements (`ORG-01`–`ORG-06`).
- **Detailed Specifications:** Form-Based Specs `FBS-01` (*Create Reservation*, Samet) & `FBS-02` (*Cancel Reservation*, Muhammet), the **7-rule Cancellation Decision Table** (§6.3, updated for `CR-01`/`CR-02`), and **Detailed Scenarios #1–#3** (§6.4).
- **Open Questions Closed:** All six tracked questions (`OQ-01`–`OQ-06`) were resolved and closed transparently (`OQ-01` & `OQ-02` enacted via `CR-01`/`CR-02`; `OQ-03` via `REV-01`; `OQ-04` via `REV-03`; `OQ-05` `403` missing/blank headers vs. `400` invalid role; `OQ-06` injectable `Clock` past-time guard).
- **End-to-End Traceability:** [`docs/traceability-matrix.md`](../traceability-matrix.md) (`v1.4`, `RES-13` → `RES-14` → `RES-23` → `RES-26`) maps every `UR-*`, `SYS-*`, `NFR-*`, `ORG-*`, and `CR-*` row from elicitation source → SRS/UML model → Jira card → merged PR → production class → automated test → `v1.0.0` release tag.

### 3.4 UML Design Evolution (`SRS.md` §8.1.1–8.1.5, `v1.0` → `v1.1`)
All five core Mermaid UML diagrams inside [`docs/SRS.md`](../SRS.md) §8.1 evolved cleanly with code and approved change requests (`CR-01`/`CR-02`):

| Diagram (`SRS.md`) | Owner | Key Design Content | Evolution (`v1.0` → `v1.1`) |
| :--- | :--- | :--- | :--- |
| **`8.1.1` Use Case Diagram** | Muhammet Topcu | System boundary, `STUDENT` / `ADMIN` actors, `<<include>>` auth & validation reuse, indirect coordinator note | Updated `v1.1`: added `UC-09: Approve / Reject Pending Lab Reservation (CR-01)` for `ADMIN`. |
| **`8.1.2` Core Domain Class Diagram** | Muhammet Topcu | Pure domain entities & enums (`Room 1 → 0..* Reservation`), header-derived `userId`, zero framework boilerplate | Updated `v1.1`: added `REJECTED` enum literal and activated `PENDING_APPROVAL` in `ReservationStatus`. |
| **`8.1.3` Sequence Diagram #1 (Normal Flow)** | Muhammet Topcu | `Clock` validation, `PESSIMISTIC_WRITE` room lock, strict `<`/`>` overlap check, status resolution | Updated `v1.1`: checks `[CONFIRMED, PENDING_APPROVAL]` and routes `STUDENT + LABORATORY → PENDING_APPROVAL`. |
| **`8.1.4` Sequence Diagram #2 (Conflict Path)** | Emir Karaduman | Inactive room / overlap rejection, `@Transactional` rollback, lock release, sanitized `409 ApiError` | `v1.0` baseline unchanged structurally; `GlobalExceptionHandler` hardened in `DEF-02` (`PR #20`). |
| **`8.1.5` State Diagram (`Reservation`)** | Muhammet Topcu | Lifecycle states, transition guards, `409` invalid transition rejections (`REV-03`), `findByIdForUpdate` (`DEF-03`) | Updated `v1.1`: activated `PENDING_APPROVAL`, added `REJECTED` terminal state, `approve`/`reject` transitions, and `CR-02` 15-min student cutoff guard. |

---

## 5. Controlled Change Management & Requirement Change Through Tests

### 5.1 Mid-Project Change Requests (`CR-01` & `CR-02`)
Following the `v0.1.0` MVP walkthrough, two deferred watchlist questions (`OQ-01` and `OQ-02`) were formally approved at **Simulated Client Checkpoint #2** ([`docs/client-cr-feedback.md`](../client-cr-feedback.md), `2026-12-25`). Before writing any implementation code, full technical, API, UML, risk, and impacted-test analyses were recorded in [`docs/change-log.md`](../change-log.md) (`v1.0` → `v1.1`):

| CR ID | Original `v0.1.0` Rule | Approved Post-CR (`v0.2.0`) Rule | Concurrency & Security Safeguard |
| :---: | :--- | :--- | :--- |
| **`CR-01`** | All valid bookings (`STUDY_ROOM` & `LABORATORY`) entered `CONFIRMED` immediately; `PENDING_APPROVAL` remained dormant. | `STUDENT` `LABORATORY` bookings start in **`PENDING_APPROVAL`** (blocking overlaps and availability). `ADMIN` calls `PATCH /api/admin/reservations/{id}/approve` (`→ CONFIRMED`) or `/reject` (`→ REJECTED`, slot released). `STUDY_ROOM` and `ADMIN` lab bookings remain instant `CONFIRMED`. | Applied `DEF-03` preventive rule: `ReservationRepository.findByIdForUpdate(id)` (`PESSIMISTIC_WRITE`) serializes concurrent approve/reject/cancel races; non-`ADMIN` or missing/blank headers return `403`. |
| **`CR-02`** | `STUDENT` owners could cancel their active booking at any time without cutoff. | `STUDENT` cancellations require **`now(clock) <= startTime - 15 min`** (inclusive). `< 15 min` or past start returns **`409 Conflict`**. `ADMIN` retains unconditional override. | Authorization runs strictly before cutoff evaluation (`403` before `409` — no state/time probing); uses injected `java.time.Clock` (`Europe/Istanbul`). |

### 5.2 Requirement Change Through Tests (`TDD-6` — `RES-14`, PR #28 `8d6cea2`)
Both change requests were enacted through a single auditable **Red → Green → Refactor** cycle documented in [`docs/tdd-evidence.md`](../tdd-evidence.md):
- **Red (`30ce6308d5dc65613c743def4e81ff7527df5fab`, [`tdd6-red.txt`](../evidence/tdd/tdd6-red.txt)):** Added `ChangeRequestTdd6IntegrationTest` (5 end-to-end tests incl. 10-round concurrent approve-vs-reject race) and updated impacted MVP test expectations against compiling stubs → `Tests run: 57, Failures: 13, Errors: 1, Skipped: 0` (proving old `v0.1.0` rules failed specifically).
- **Green (`e0ac564afdddbb5ce636fa5fcd92355ead5f8797`, [`tdd6-green.txt`](../evidence/tdd/tdd6-green.txt)):** Activated `ACTIVE_STATUSES = [CONFIRMED, PENDING_APPROVAL]`, added `ReservationStatus.REJECTED`, implemented locked `approve`/`reject` endpoints, injected `Clock` into `ReservationCancellationService`, and expanded `NFR-04` unauthorized matrix to `15/15` → `Tests run: 120, Failures: 0, Errors: 0, Skipped: 0` (`BUILD SUCCESS`).
- **Refactor (`1e7aabbb749bff4c6ef87361079aafbd13efc9bf`, [`tdd6-refactor.txt`](../evidence/tdd/tdd6-refactor.txt)):** Extracted `AdminService.decidePendingReservation`, `ReservationService.resolveInitialStatus`, and `ReservationCancellationService.enforceStudentCancellationCutoff`, added 3 unit tests, and synced `SRS.md` (`v1.1`), `api-contract.md`, `change-log.md` (`v1.1`), and `traceability-matrix.md` (`v1.1`) → `Tests run: 123, Failures: 0, Errors: 0, Skipped: 0`, `All coverage checks have been met.` (`BUILD SUCCESS`).

### 5.3 Existing MVP Test Classes Intentionally Replaced / Updated

| Test Class | Obsolete `v0.1.0` Expectation Replaced | Post-CR `TDD-6` Verification |
| :--- | :--- | :--- |
| `AdminAvailabilityEndToEndIntegrationTest` | Booked `LAB-201` as `STUDENT` expecting `CONFIRMED` | Expects `PENDING_APPROVAL`, slot holding, and admin filter flow |
| `ReservationCancellationEndToEndIntegrationTest` | `createBooking(...)` helper hardcoded `CONFIRMED` for `LAB-301` (`STUDENT`) | Parameterized expected status (`STUDY_ROOM → CONFIRMED`; `STUDENT` `LAB → PENDING_APPROVAL`) |
| `ReservationServiceTest` | Treated all `POST` requests as instant `CONFIRMED` | Verifies `STUDENT + LAB → PENDING_APPROVAL`, `ADMIN + LAB → CONFIRMED`, `STUDY_ROOM → CONFIRMED` |
| `ReservationOverlapValidatorTest` | Asserted `ACTIVE_STATUSES == [CONFIRMED]` | Updated to `[CONFIRMED, PENDING_APPROVAL]` blocking set |
| `ReservationCancellationServiceTest` | 1-arg constructor without `Clock`; hardcoded past date `2026-12-24`; unrestricted student cancel | Injected `Clock.fixed(...)`; added `15m 00s` (`200`), `14m 59s` (`409`), past (`409`), `ADMIN` override (`200`), non-owner `403` |
| `ReservationCancellationControllerTest` | Hardcoded `2026-12-24` fixture that expires under `CR-02` cutoff | Dynamic `LocalDate.now(clock).plusDays(1)` + near-start sanitized `409` test |

*(Note: `ReservationBookingConcurrencyIntegrationTest` targeted `STUDY_ROOM` exclusively and remained valid unchanged.)*

---

## 6. Verification, Coverage & Measurable NFR Results

### 6.1 Multi-Layer Automated Test Strategy (`127 / 127` Passing Across `20` Classes)
Every PR executes `./mvnw -B clean verify` in GitHub Actions CI (`.github/workflows/ci.yml`), compiling with JDK 21, running all 20 JUnit 5 test classes against H2, and enforcing the unfiltered `>= 80%` JaCoCo line-coverage gate:

| Test Layer (Package) | Classes | Tests | Verified Scope |
| :--- | :---: | :---: | :--- |
| **Acceptance (`acceptance`)** | `2` | **`4`** | `AT #1–#2` (`CoreUserJourneysAcceptanceTest`), `AT #3a–#3b` (`CancellationAndChangeRequestAcceptanceTest`) |
| **Integration E2E (`integration`)** | `4` | **`21`** | `IT #1` (10-thread race, `DEF-01`), `IT #2` (admin/availability, `DEF-02`), `IT #3` (15×2-thread cancel race, `DEF-03`), `TDD-6` (`CR-01`/`CR-02`) |
| **NFR Verification (`nfr`)** | `1` | **`4`** | `NfrVerificationIntegrationTest` (`NFR-01`–`NFR-04` automated measurements & assertions) |
| **Controller / MockMvc (`controller`)** | `4` | **`25`** | `AdminControllerIntegrationTest` (`7`), `ReservationCancellationControllerTest` (`7`), `ReservationControllerIntegrationTest` (`6`), `RoomControllerIntegrationTest` (`5`) |
| **Service & Unit / Concurrency (`service`)** | `7` | **`69`** | `AdminServiceTest` (`9`), `ReservationCancellationServiceTest` (`19`), `ReservationConcurrencyIntegrationTest` (`1`), `ReservationOverlapValidatorTest` (`12`), `ReservationServiceTest` (`10`), `ReservationTimeValidatorTest` (`14`), `RoomServiceTest` (`4`) |
| **Repository & Context (`repository`, root)** | `2` | **`4`** | `DomainRepositorySmokeTest` (`3`), `ReservationApplicationTests` (`1`) |
| **Total (`.\mvnw.cmd clean verify`)** | **`20`** | **`127`** | **`0` failures, `0` errors, `0` skipped — `BUILD SUCCESS`** (archived in [`at3-pass.txt`](../evidence/at3-pass.txt)) |

### 6.2 Balanced Team TDD Evidence (`TDD-1`–`TDD-6`: `2 + 2 + 2`)
Complete 40-character commit SHAs, terminal excerpts, and all `16` raw Red/Green/Refactor logs are consolidated in [`docs/tdd-evidence.md`](../tdd-evidence.md):

| Cycle | Jira & PR | Owner | Key Business Rules Proven First | Red → Green → Refactor (Short SHAs) |
| :---: | :--- | :--- | :--- | :--- |
| **`TDD-1`** | `RES-6`, PR #9 | Emir Karaduman | `SYS-01`, `SYS-02`: `08:00–20:00`, `30–120` min, `OQ-06` past-time guard | `59f76e6` → `da18832` → `b3568e2` |
| **`TDD-2`** | `RES-9`, PR #17 | Emir Karaduman | `SYS-03`, `SYS-04`, `NFR-02`: `PESSIMISTIC_WRITE` booking race serialization | `d902da2` → `8fa559b` → `0fda387` |
| **`TDD-3`** | `RES-7`, PR #11 | Abdul Samet Küçük | `SYS-05`–`SYS-07`, `REV-06`: availability query, strict `<`/`>` overlap & adjacent slots | `1f42e55` → `e3bbed8` → `fd54d1d` |
| **`TDD-4`** | `RES-10`, PR #14 | Abdul Samet Küçük | `SYS-08`, `SYS-12`, `REV-01`: admin filters & non-destructive room toggle | `9b9b1f8` → `f1272b6` → `a04cba4` |
| **`TDD-5`** | `RES-8`, PR #10 | Muhammet Topcu | `SYS-09`–`SYS-11`, `REV-03`: cancellation auth, `409` state guards, slot release | `ff92f13` → `4a36916` → `8e5813c` |
| **`TDD-6`** | `RES-14`, PR #28 | Muhammet Topcu | `CR-01` lab approval (`PENDING_APPROVAL`/`REJECTED`) & `CR-02` 15-min cutoff | `30ce630` → `e0ac564` → `1e7aabb` |

### 6.3 JaCoCo `0.8.12` Coverage Results & Measurable NFR Verification

#### Automated Coverage Gate (Zero `<excludes>` in `pom.xml`)
Configured in [`pom.xml`](../../pom.xml) as `jacoco-check` (`BUNDLE` `LINE COVEREDRATIO >= 0.80` during `verify`):

| Scope & Snapshot | Classes | Line Coverage | Branch Coverage | Instruction Coverage | Method Coverage | Complexity Coverage |
| :--- | :---: | :---: | :---: | :---: | :---: | :---: |
| **Day 6 Archive (`ab9ec7f`, [`jacoco-coverage-report.md`](../evidence/jacoco-coverage-report.md))** | `31` | **`91.74%`** (`333/363`) | **`92.16%`** (`94/102`) | **`92.41%`** (`1,425/1,542`) | **`88.10%`** (`111/126`) | **`87.57%`** (`155/177`) |
| **Day 8 / `v1.0.0` (`0359cd5`+, incl. `ReservationRepository` default method)** | `32` | **`92.00%`** (`345/375`) | **`92.73%`** (`102/110`) | **`92.77%`** (`1,501/1,618`) | **`88.37%`** (`114/129`) | — |
| **Core `com.campus.reservation.service` (Unchanged Business Logic)** | `8` | **`100.00%`** (`184/184`) | **`97.83%`** (`90/92`) | **`100.00%`** (`821/821`) | **`100.00%`** (`45/45`) | **`97.80%`** (`89/91`) |

- **Exact Accounting of `30` Uncovered Non-Business Lines (`375 - 345 = 30`):**
  1. `Room` JPA setters (`setCode`, `setName`, `setType`, `setCapacity`): **`8` lines** (`0` branches; only `setActive` is mutated in production).
  2. `Reservation` unused JPA setters + defensive `@PrePersist` null-fallback branches: **`12` lines** (`2` branches).
  3. `GlobalExceptionHandler` secondary/defensive handlers (`MethodArgumentNotValidException`, `MissingServletRequestParameterException`, `IllegalArgumentException`, unexpected `500` catch-all): **`8` lines** (`3` branches).
  4. `ReservationApplication.main(String[])` JVM entry point: **`2` lines** (`0` branches).
  *(The remaining `3` missed branches are `1` null-body ternary branch in `AdminController` and `2` of `16` boolean sub-branches in 4-way null/blank header guards inside `AdminService` and `ReservationService`.)*
- No assertion-free tests were written to chase `100%` on boilerplate; see [`docs/unresolved-limitations.md`](../unresolved-limitations.md) (`UL-07`).

#### Measurable Product NFR Verification (`NFR-01`–`NFR-04`)

| NFR ID | Target Threshold | Measured Result & Environment | Evidence Artifact | Status |
| :---: | :--- | :--- | :--- | :---: |
| **`NFR-01`** | `p95 <= 250 ms`, `0%` unexpected `5xx` (20 threads, `50` rooms / `1,000` rows) | **GET `p95 = 33.65 ms`**, **POST `p95 = 20.88 ms`**, **`0` `5xx`** (H2 CI, `ab9ec7f`) | [`nfr-summary.md`](../evidence/nfr/nfr-summary.md) | **PASS** *(see `UL-04`)* |
| **`NFR-02`** | `0` overlapping active records (`1×201`, `N-1×409` under `10` threads) | **`1×201 Created`**, **`9×409 Conflict`**, **`1` persisted row**, **`0` overlaps** | [`nfr-summary.md`](../evidence/nfr/nfr-summary.md), [`it1-pass.txt`](../evidence/it1-pass.txt) | **PASS** |
| **`NFR-03`** | Cold startup `<= 20 s`; `/actuator/health` `200 UP` in `<= 100 ms` | **H2 CI:** `/actuator/health` `p95 = 4.82 ms` (`details_hidden=true`, `/actuator/env=404`). **Emir Docker PG16:** cold reset **`10.31 s`** (`app` `5.13 s`, health `17.3 ms`). **Samet fresh Windows 11 PG16:** pure cold start **`15.14 s <= 20 s`** (`app` `7.285 s`, health `30.0 ms`; initial run `63.0 ms`). | [`nfr-summary.md`](../evidence/nfr/nfr-summary.md), [`SETUP.md`](../SETUP.md) §6, [`independent-setup-report.md`](../evidence/independent-setup-report.md) | **PASS** |
| **`NFR-04`** | `100%` unauthorized rejected with `403`, `0` DB mutations, `0` stack traces | **`15 / 15`** unauthorized requests rejected with `403`, **`0`** mutations, **`0`** stack-trace/type leaks | [`nfr-summary.md`](../evidence/nfr/nfr-summary.md) | **PASS** |

> **Section 6.4 Placeholder (For Day 10 Merge):** *Defect Log (`DEF-01`–`DEF-03`, [`docs/defect-log.md`](../defect-log.md)), Controlled Fault Injection (`SYS-06`, [`fault-injection-report.md`](../evidence/fault-injection-report.md)), and Controlled CI Failure & Recovery (`#153`/`#154`, [`ci-failure-evidence.md`](../evidence/ci/ci-failure-evidence.md)) will be inserted here from Abdul Samet Küçük's and Emir Karaduman's Day 9 drafts.*

---

## 8.2–8.3 Unresolved Limitations & External Dependencies / Licenses

### 8.2 Unresolved Limitations Summary (`UL-01`–`UL-08`)
Full technical discussion is maintained in [`docs/unresolved-limitations.md`](../unresolved-limitations.md) (`v1.0.1`):

| ID | Category | Limitation Summary | Risk / Severity | Practical Impact & Future Path |
| :---: | :--- | :--- | :---: | :--- |
| **`UL-01`** | Security / Auth | Header-based simulated auth (`X-User-Id`/`X-User-Role`) instead of SSO/JWT (`A-02`) | Medium | Unsuitable for public internet; replace with Spring Security + OAuth2/OIDC before production deployment. |
| **`UL-02`** | Product Surface | REST API-only delivery (no browser UI) | Low | Consumers use `curl`/Postman/API clients; documented in [`user-guide.md`](../user-guide.md) & [`SETUP.md`](../SETUP.md). |
| **`UL-03`** | Domain Lifecycle | No scheduled sweep transitioning past `CONFIRMED` rows to `COMPLETED` | Low | Overlap checks compare timestamps so bookings still work; add `@Scheduled` job post-`v1.0.0`. |
| **`UL-04`** | Verification Scope | Full `NFR-01` (`1,000`-row) & `NFR-02` benchmarks ran on H2 CI, not multi-node PostgreSQL | Low–Medium | PostgreSQL 16 Docker verified startup, health, CRUD, `Specification` filters & rollback; add k6/Testcontainers load run for prod sizing. |
| **`UL-05`** | Operations / DB | Hibernate `ddl-auto=update` instead of versioned Flyway/Liquibase migrations | Medium | Safe across `v0.1.0`–`v1.0.0` (`VARCHAR(32)` status); add Flyway prior to breaking schema changes. |
| **`UL-06`** | Functional Scope | Single-day, single-timezone (`Europe/Istanbul`), deferred features | Low | Overnight/recurring bookings, calendar sync, email/SMS, quotas, waitlists, and room CRUD intentionally deferred. |
| **`UL-07`** | Test Coverage | `30` non-business lines uncovered in unfiltered `32`-class JaCoCo bundle | Low | Core `service/` has `100.00%` line / `97.83%` branch coverage; zero `<excludes>` configured. |
| **`UL-08`** | Packaging Status | Post-`v1.0.0` submission-prep items closing on Days 9–12 | Informational | `RES-25` is now merged (`3073238`, PR #39) and `docs/ai-usage-log.md` is initialized (Day 9); Day 10 Final Report merge, Evidence Index, PDF/DOCX export, and Day 12 submission remain under `RES-16`. |

### 8.3 External Dependencies, Container Images & Licenses (Course Guide §15)
Derived directly from [`pom.xml`](../../pom.xml), [`Dockerfile`](../../Dockerfile), and [`docker-compose.yml`](../../docker-compose.yml):

| Component / Artifact | Version / Tag | Scope / Role | License |
| :--- | :--- | :--- | :--- |
| **Java 21 / Eclipse Temurin (`jdk-alpine`, `jre-alpine`)** | `21` | Runtime & Docker multi-stage base image | GPL-2.0 with Classpath Exception |
| **Spring Boot Starters & Maven Plugin** (`starter-parent`, `webmvc`, `data-jpa`, `validation`, `actuator`, `h2console`, `*-test`) | **`4.2.1`** | Core web/REST, JPA, validation, health, testing & fat-JAR packaging | Apache-2.0 |
| **Hibernate ORM** *(transitive via `spring-boot-starter-data-jpa`)* | `7.4.18.Final` | JPA persistence provider & JPQL/Criteria engine | Apache-2.0 / LGPL-2.1 |
| **Jackson** *(transitive via `spring-boot-starter-webmvc`)* | Managed by Boot `4.2.1` | JSON serialization / deserialization | Apache-2.0 |
| **H2 Database Engine** (`com.h2database:h2`) | Managed by Boot `4.2.1` | In-memory relational DB for local TDD & CI (`runtime` scope) | MPL-2.0 / EPL-1.0 |
| **PostgreSQL & JDBC Driver** (`postgres:16-alpine`, `org.postgresql:postgresql`) | `16` / Managed by Boot `4.2.1` | Docker Compose persistent runtime DB & JDBC driver | PostgreSQL License / BSD-2-Clause |
| **JaCoCo Maven Plugin** (`org.jacoco:jacoco-maven-plugin`) | **`0.8.12`** | Code coverage instrumentation, reporting & `>= 80%` CI gate | EPL-2.0 |
| **JUnit 5** *(transitive via Spring Boot test starters)* | Managed by Boot `4.2.1` | Unit, integration, concurrency & acceptance test runner | EPL-2.0 |
| **Mockito** *(transitive via Spring Boot test starters)* | Managed by Boot `4.2.1` | Test mocking framework for isolated service unit tests | MIT |
| **AssertJ** *(transitive via Spring Boot test starters)* | Managed by Boot `4.2.1` | Fluent test assertions | Apache-2.0 |
| **Maven Wrapper** (`.mvn/`, `mvnw`, `mvnw.cmd`) | Repo-bundled | Reproducible zero-install Maven build & CI execution | Apache-2.0 |
| **Alpine Linux Base Packages** (`curl`, `tzdata`) | Alpine repo | Container health probe & `Europe/Istanbul` timezone data | MIT / GPL *(base packages)* |

*(Note: No proprietary commercial libraries, external paid APIs, or copyleft source code modifications are bundled into the project repository.)*

---

## 9.3–9.4 Muhammet Topcu Individual Contribution & Responsible Use of AI

### 9.3 Muhammet Topcu — Key Contributions, Code/TDD Narrative & Peer Reviews
Per `day8-frozen-flow-metrics.md`, Muhammet Topcu completed **`9 / 9` assigned top-level Jira cards (`10 / 10` total issues incl. subtask `RES-12`)** plus SRS/Traceability/Consolidation PRs, authoring **`14` merged PRs** across Days 1–8 (`PR #2`, `#6`, `#8`, `#10`, `#13`, `#16`, `#18`, `#21`, `#24`, `#28`, `#29`, `#32`, `#36`, `#38`):

- **Requirements, SRS & Modeling Lead (`RES-3`, `RES-4`, `RES-13`):**
  - Authored [`docs/proposal.md`](../proposal.md) and initial Chapter 4 SRS template (`PR #2` `fc5d2ad`).
  - Executed Elicitation #2 (`PR #6` `421e7f9`), authored `UR-01`–`UR-06`, `SYS-09`–`SYS-12`, `FBS-02`, Cancellation Decision Table, `ORG-01`–`ORG-06` (`PR #8` `73b8eab`), Detailed Scenario #3, and **4 Mermaid UML diagrams** (`8.1.1`, `8.1.2`, `8.1.3`, `8.1.5`) consolidating SRS `v1.0` (`PR #13` `217bb7f`).
  - Built and maintained [`docs/traceability-matrix.md`](../traceability-matrix.md) across `v1.0`–`v1.4` (`PR #16` `ee48d78`, `PR #18` `b74de14`, `PR #32` `3d2b151`, `PR #36` `3994d76`, `PR #38` `2c485cb`).
- **TDD Implementation & Defect Resolution Narrative (`TDD-5`, `IT #3`, `DEF-03`, `TDD-6`, `AT #3`):**
  - **`TDD-5` (`RES-8`, `PR #10` `3cffe16`):** Built cancellation API & service (`ReservationCancellationController`, `ReservationCancellationService`, `ReservationCancellationResponse`) test-first (Red `ff92f13` `21/21` assertions failing → Green `4a36916` `25/25` passing → Refactor `8e5813c` achieving `100%` line & branch coverage on cancellation classes).
  - **`IT #3` & `DEF-03` (`RES-19`, `RES-28`, `PR #21` `933b4ee`, `PR #24` `65f8cc8`):** Authored cancellation/auth end-to-end integration tests and caught a genuine concurrency race where simultaneous `DELETE` calls both returned `200 OK` under `READ_COMMITTED`. Fixed via `ReservationRepository.findByIdForUpdate` (`PESSIMISTIC_WRITE`, commit `2c06018`), verified across `15×2`-thread rounds (`102/102` passing), and established the preventive row-locking rule for `CR-01`. Also authored [`docs/change-log.md`](../change-log.md) (`v1.0` → `v1.1`).
  - **`TDD-6` (`RES-14`, `PR #28` `8d6cea2`):** Led end-to-end implementation of mid-project change requests `CR-01` & `CR-02` (Red `30ce630` → Green `e0ac564` → Refactor `1e7aabb`), updating `6` impacted MVP test classes, adding `ChangeRequestTdd6IntegrationTest` (incl. approve-vs-reject race), and updating `SRS.md` (`v1.1`), `api-contract.md`, `change-log.md` (`v1.1`), and `traceability-matrix.md` (`v1.1`).
  - **`AT #3` & JaCoCo Report (`RES-30`, `PR #29` `b80bbdf`):** Implemented `CancellationAndChangeRequestAcceptanceTest` (`AT #3a` & `AT #3b`), archiving `127/127` passing run ([`at3-pass.txt`](../evidence/at3-pass.txt)), raw CSV ([`jacoco-summary.csv`](../evidence/jacoco-summary.csv)), and honest package/line audit ([`jacoco-coverage-report.md`](../evidence/jacoco-coverage-report.md)).
- **User Guide, Evidence Consolidation & Peer Review Rigor (`RES-23`, `RES-26`, PR Reviews):**
  - Authored [`docs/user-guide.md`](../user-guide.md) (`PR #32` `3d2b151`), unified [`docs/tdd-evidence.md`](../tdd-evidence.md) & [`docs/unresolved-limitations.md`](../unresolved-limitations.md) (`PR #36` `3994d76`), and synced `4` core docs to the exact `v1.0.0` SHA & tag object (`PR #38` `2c485cb`).
  - Performed substantive code and evidence reviews across teammate PRs, notably catching **`7` stray control bytes (`3×0x00` NUL + `4×0x0B` VT)** inside `day8-frozen-flow-metrics.md` during **PR #39 (`RES-25`)** review (which made Git classify the Markdown file as binary) plus a Day 5 retroactive-bug count discrepancy (`3` vs. `1`), resolved by Samet in `e5f2319` prior to approval and merge (`3073238`).

### 9.4 Responsible Use of AI Summary
AI coding/writing assistance was used strictly as an engineering accelerator under human accountability, never to fabricate logs, meetings, or test results. Every generated draft, test, calculation, and documentation edit was independently reviewed, verified against local Maven/Git execution, and corrected when wrong—including fixing Spring Boot version drift (`3.4.x → 4.2.1`), UTF-16LE PowerShell log encodings, a JaCoCo complexity sum typo (`91/93 → 89/91`), hardcoded date fixtures in `CR-02` tests, and binary control bytes in PR #39. Full per-session attribution (Purpose, Adopted Outputs, Verification Performed, and Substantial Corrections) is maintained in [`docs/ai-usage-log.md`](../ai-usage-log.md).

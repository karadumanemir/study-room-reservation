# Requirements Change Log & Impact Analysis (`CR-01` & `CR-02`)

| Field | Value |
| :--- | :--- |
| **Document Status** | `v1.1` — Enacted & Verified (`v0.2.0` — PR #28 `8d6cea2`) |
| **Source Checkpoint** | `docs/client-cr-feedback.md` (Simulated Client Checkpoint #2, `2026-12-25`) |
| **Baseline Release** | `v0.1.0` (`214f903ea5de5d41d4aaf26a47b37b19680909d6`; current `main` `b7d3309`) |
| **Target Release** | `v0.2.0` (Day 6 — `TDD-6` + NFR verification + JaCoCo ≥80%) |
| **Maintainer** | Muhammet Topcu (`RES-19` Change Log; `RES-14` `TDD-6` Lead) |
| **Reviewers / Sign-Off** | Emir Karaduman (DB/API Contract & Concurrency), Abdul Samet Küçük (Kanban & Simulated Client Lead) |

---

> **Transparency Notice (`ORG-04` — Simulated Client):**  
> Both change requests below originate from the explicitly identified **Simulated Client** (*Campus Library & Laboratory Operations Coordinator*) documented in `docs/client-cr-feedback.md` following the `v0.1.0` MVP walkthrough. No external institutional directives are claimed.

---

## 1. Change Request Register

| CR ID | Title | Origin / Prior Open Question | Approval Date | Owner / Jira | Target Release | Status |
| :---: | :--- | :--- | :---: | :--- | :---: | :--- |
| **`CR-01`** | Laboratory Reservation Approval Workflow (`PENDING_APPROVAL` & `REJECTED`) | `OQ-01`, `CAND-13`, `docs/client-cr-feedback.md` §2 | `2026-12-25` | Muhammet Topcu (`RES-14` / `TDD-6`) | `v0.2.0` | **Implemented & Verified (PR #28 `8d6cea2`, `v0.2.0`)** |
| **`CR-02`** | Student 15-Minute Pre-Start Cancellation Cutoff Policy | `OQ-02`, `docs/client-cr-feedback.md` §2 | `2026-12-25` | Muhammet Topcu (`RES-14` / `TDD-6`) | `v0.2.0` | **Implemented & Verified (PR #28 `8d6cea2`, `v0.2.0`)** |

---

## 2. Detailed Impact Analysis — `CR-01`: Laboratory Reservation Approval Workflow

### 2.1 Original (`v0.1.0`) vs. Approved (`v0.2.0`) Behavior

| Aspect | Original `v0.1.0` Behavior | Approved Post-`CR-01` (`v0.2.0`) Behavior |
| :--- | :--- | :--- |
| **`STUDY_ROOM` booking (`STUDENT` / `ADMIN`)** | Created immediately with `status = CONFIRMED` (`201 Created`). | **Unchanged** — instant `CONFIRMED` (`201 Created`). |
| **`LABORATORY` booking (`STUDENT`)** | Created immediately with `status = CONFIRMED` (`201 Created`). | Created with **`status = PENDING_APPROVAL`** (`201 Created`). |
| **`LABORATORY` booking (`ADMIN`)** | Created immediately with `status = CONFIRMED` (`201 Created`). | Remains **`CONFIRMED`** (`201 Created`; admin self-approves). |
| **Slot locking while `PENDING_APPROVAL`** | Not active (dormant enum value). | **Blocks overlapping bookings (`409 Conflict`)** and **excludes the room from `GET /api/rooms/available`**, preventing double-booking races while awaiting review. |
| **Admin approval decision** | Not supported. | `ADMIN` transitions `PENDING_APPROVAL -> CONFIRMED` (`200 OK`, slot remains occupied). |
| **Admin rejection decision** | Not supported. | `ADMIN` transitions `PENDING_APPROVAL -> REJECTED` (`200 OK`, **slot released immediately**, audit row retained for `GET /api/admin/reservations`). |
| **Invalid transitions & auth** | Not applicable. | `STUDENT` or missing/blank headers → `403 Forbidden` (`OQ-05`); invalid role → `400 Bad Request`; unknown ID → `404 Not Found`; approving/rejecting any non-pending reservation (`CONFIRMED`, `CANCELLED`, `COMPLETED`, `REJECTED`) → **`409 Conflict`**. |

### 2.2 Domain & Persistence Impact
- **`ReservationStatus` enum (`src/main/java/com/campus/reservation/domain/ReservationStatus.java`):**
  - `PENDING_APPROVAL` already exists dormant from `RES-5` (`38c8273`) and `docs/api-contract.md` §2 — **activate it** without breaking existing enum values.
  - Add **one new enum literal**: **`REJECTED`**.
- **Shared Active-Status Set:** Replace hardcoded `List.of(ReservationStatus.CONFIRMED)` with a shared constant (e.g., `EnumSet.of(ReservationStatus.CONFIRMED, ReservationStatus.PENDING_APPROVAL)`) across:
  - `ReservationOverlapValidator` (`existsOverlappingReservation`)
  - `RoomService` (`findBusyRoomIds`)
  - `ReservationCancellationService` (active cancellable statuses: both `CONFIRMED` and `PENDING_APPROVAL` may be cancelled by owner/admin, subject to `CR-02` for `STUDENT`).
- **Schema Compatibility:** `Reservation.status` is mapped as `@Enumerated(EnumType.STRING)` with `length = 32` (`PENDING_APPROVAL` = 16 chars, `REJECTED` = 8 chars), so **zero DB table column alteration** is required for H2 or PostgreSQL.

### 2.3 Proposed REST API Additions (for Emir/Samet Sign-Off Before Day 6 `TDD-6`)
- **`PATCH /api/admin/reservations/{id}/approve`**
  - **Headers:** `X-User-Id` (required), `X-User-Role: ADMIN` (required; `required = false` binding per `OQ-05`)
  - **Responses:** `200 OK` (`AdminReservationResponse` with `status = CONFIRMED`) | `400 Bad Request` (unrecognized role / non-numeric `{id}`) | `403 Forbidden` (`STUDENT` or missing/blank headers) | `404 Not Found` (unknown reservation ID) | `409 Conflict` (reservation not in `PENDING_APPROVAL`).
- **`PATCH /api/admin/reservations/{id}/reject`**
  - **Headers:** `X-User-Id` (required), `X-User-Role: ADMIN` (required; `required = false` binding per `OQ-05`)
  - **Responses:** `200 OK` (`AdminReservationResponse` with `status = REJECTED`, slot immediately released) | `400 Bad Request` | `403 Forbidden` | `404 Not Found` | `409 Conflict` (reservation not in `PENDING_APPROVAL`).
- **Concurrency Safety (`DEF-03` Preventive Rule):** Both service methods **must** load the reservation via **`ReservationRepository.findByIdForUpdate(id)` (`PESSIMISTIC_WRITE`)** inside `@Transactional` so simultaneous approve/reject/cancel calls serialize cleanly (`1` `200 OK` + `1` `409 Conflict`).

### 2.4 Affected Requirements, SRS & UML Artifacts
- **Requirements & Specs:** `UR-02`, `UR-04`, `SYS-03`, `SYS-05`, `SYS-06`, `SYS-08`, `SYS-09`, `SYS-10`, `SYS-11`, `FBS-01`, `FBS-02`, `docs/api-contract.md` §2–§4, `docs/traceability-matrix.md`.
- **UML Models (`docs/SRS.md` v1.1):**
  - §6.3 Cancellation Decision Table (include `PENDING_APPROVAL` and `REJECTED` rows).
  - §8.1.1 Use Case Diagram (add `ADMIN` *Approve / Reject Laboratory Reservation* use case).
  - §8.1.2 Core Domain Class Diagram (add `REJECTED` to `ReservationStatus` enum).
  - §8.1.3 Sequence Diagram #1 (branch `RoomType == LABORATORY && role == STUDENT` → `PENDING_APPROVAL`).
  - §8.1.5 Reservation Lifecycle State Diagram (activate `PENDING_APPROVAL`, add `REJECTED` terminal state and `approve` / `reject` / `cancel` transitions with `409` guards).

### 2.5 Existing Tests Intentionally Replaced / Updated in `TDD-6`
*(Per the course guide's "Requirement Change Through Tests" rule, existing tests that assert obsolete `v0.1.0` rules are explicitly cataloged here prior to `TDD-6` Red.)*

| Test Class | Why Impacted by `CR-01` | Planned `TDD-6` Update |
| :--- | :--- | :--- |
| **`AdminAvailabilityEndToEndIntegrationTest`** | Books `LAB-201` (`RoomType.LABORATORY`) as `student-301` expecting `status = CONFIRMED` (`RES-18`). | Update expectation to `PENDING_APPROVAL` (and verify slot held + admin filter / approval flow). |
| **`ReservationCancellationEndToEndIntegrationTest`** | Tests #2 & #5 book `LAB-301` (`RoomType.LABORATORY`) as `student-01` using helper `createBooking(...)`, which currently asserts `$.status == "CONFIRMED"` (`RES-19`). | Parameterize expected creation status (`STUDY_ROOM` → `CONFIRMED`, `LABORATORY` for `STUDENT` → `PENDING_APPROVAL`) and verify cancellation of `PENDING_APPROVAL` releases slot. |
| **`ReservationServiceTest`** | Any `RoomType.LABORATORY` test fixtures expecting `CONFIRMED` for a `STUDENT` caller. | Update `STUDENT` + `LABORATORY` assertion to `PENDING_APPROVAL`; add `ADMIN` + `LABORATORY` → `CONFIRMED` and `STUDY_ROOM` → `CONFIRMED` regression tests. |
| **`ReservationOverlapValidatorTest`** | Asserted `ACTIVE_STATUSES` contained only `[CONFIRMED]` (`RES-7`). | Updated expected active-status list to `[CONFIRMED, PENDING_APPROVAL]` and added explicit `ACTIVE_STATUSES` assertion. |

> **Unaffected Suite Note:** `ReservationBookingConcurrencyIntegrationTest` (`RES-17`, PR #23) tests `RoomType.STUDY_ROOM` (`SR-101`) exclusively and remains valid without change.

### 2.6 Risks & Mitigations
- **Risk:** Concurrent `approve`, `reject`, and `cancel` requests race on the same `PENDING_APPROVAL` row. → **Mitigation:** Enforce `ReservationRepository.findByIdForUpdate(id)` (`DEF-03` preventive rule) and add an `ExecutorService` + `CountDownLatch` concurrency test in `TDD-6`.
- **Risk:** Availability or overlap query omits `PENDING_APPROVAL`, allowing double-booking of a pending lab. → **Mitigation:** Centralize active blocking statuses in a single shared constant referenced by both `RoomService` and `ReservationOverlapValidator`.
- **Risk:** Unintended regression in `STUDY_ROOM` self-service bookings. → **Mitigation:** Execute full Maven regression suite (`.\mvnw.cmd clean test`) and verify all 102+ baseline tests pass.

---

## 3. Detailed Impact Analysis — `CR-02`: Student 15-Minute Cancellation Cutoff Policy

### 3.1 Original (`v0.1.0`) vs. Approved (`v0.2.0`) Behavior

| Aspect | Original `v0.1.0` Behavior | Approved Post-`CR-02` (`v0.2.0`) Behavior |
| :--- | :--- | :--- |
| **`STUDENT` cancelling `>= 15 min` before `startTime`** | Allowed (`200 OK`, `CANCELLED`). | **Allowed** (`200 OK`, `CANCELLED`, slot released; inclusive boundary: `now <= startTime.minusMinutes(15)`). |
| **`STUDENT` cancelling `< 15 min` before `startTime` (e.g., `14m 59s`) or after `startTime`** | Allowed (`200 OK`, `CANCELLED`). | **Rejected with `409 Conflict`** and sanitized `ApiError` message; reservation status unchanged. |
| **`ADMIN` cancelling within `< 15 min` or after `startTime`** | Allowed (`200 OK`, `CANCELLED`). | **Allowed (unconditional override)** (`200 OK`, `CANCELLED`, slot released). |
| **Unauthorized `STUDENT` cancelling another user's booking within `< 15 min`** | `403 Forbidden`. | Still **`403 Forbidden`** (authorization runs before cutoff check — no state/time probing). |

### 3.2 Code & Validation Precedence Impact
- **Clock Injection:** Inject `java.time.Clock` (already exposed as a Spring bean by `ClockConfig` in `Europe/Istanbul`) into `ReservationCancellationService` for deterministic boundary testing (`OQ-06`).
- **Strict Check Precedence Inside `cancelReservation(...)`:**
  1. `authenticateCaller(userId, userRole)` → `403 Forbidden` (missing/blank) / `400 Bad Request` (unrecognized role).
  2. `reservationRepository.findByIdForUpdate(reservationId)` → `404 Not Found` (`PESSIMISTIC_WRITE`, per `DEF-03`).
  3. `authorizeCancellation(caller, reservation)` → `403 Forbidden` (non-owner `STUDENT`).
  4. `ensureCancellableState(reservation)` → `409 Conflict` (status not in `{CONFIRMED, PENDING_APPROVAL}`).
  5. `enforceStudentCancellationCutoff(caller, reservation)` → `409 Conflict` (if `caller.role() == STUDENT && LocalDateTime.now(clock).isAfter(reservation.getStartTime().minusMinutes(15))`).

### 3.3 Affected Requirements, SRS & UML Artifacts
- **Requirements & Specs:** `UR-03`, `SYS-09`, `SYS-10`, `FBS-02`, `docs/api-contract.md` §3–§4, `docs/traceability-matrix.md`.
- **SRS & UML Models (`docs/SRS.md` v1.1):**
  - §6.3 Cancellation Decision Table (add `Time Remaining >= 15 min` condition column + exact `409` rule for `STUDENT` inside cutoff vs. `200` for `ADMIN` override).
  - §6.4 Detailed Scenario #3 (add `< 15 min` student rejection & `ADMIN` override exception paths).
  - §8.1.5 Reservation Lifecycle State Diagram (add `[owner && now <= start - 15m] || admin` guard on active `-> CANCELLED` transitions).

### 3.4 Existing Tests Intentionally Replaced / Updated in `TDD-6`

| Test Class | Why Impacted by `CR-02` | Planned `TDD-6` Update |
| :--- | :--- | :--- |
| **`ReservationCancellationServiceTest`** | Currently constructs `ReservationCancellationService` with 1 argument (`ReservationRepository`) and tests unrestricted student cancellation with hardcoded past date `2026-12-24`. | Update constructor injection to pass `Clock.fixed(...)`; add exact boundary tests: `start - 15m 00s` (`200 OK`), `start - 14m 59s` (`409 Conflict`), past `startTime` (`409 Conflict`), `ADMIN` override at `start - 5m` (`200 OK`), and non-owner `STUDENT` inside cutoff (`403 Forbidden`). |
| **`ReservationCancellationControllerTest`** | Uses hardcoded date `LocalDate.of(2026, 12, 24)` (`start = 10:00`), which becomes a **past** booking relative to `Clock` on `2026-12-25`+ and would fail under `CR-02` for `STUDENT`. | Update valid owner-cancel fixture date to `LocalDate.now(clock).plusDays(1)` and add an explicit near-start (`< 15 min`) `MockMvc` test expecting `409 Conflict` with sanitized `ApiError` (`NFR-04` / `DEF-02`). |

### 3.5 Risks & Mitigations
- **Risk:** Time-sensitive test flakiness on UTC CI runners vs. `Europe/Istanbul` local time. → **Mitigation:** Evaluate cutoff exclusively via injected `Clock` (`Clock.fixed` in unit tests, `LocalDateTime.now(clock)` in integration tests).
- **Risk:** Unauthorized user probing cutoff state. → **Mitigation:** Enforce `authorizeCancellation` strictly before `enforceStudentCancellationCutoff`.

---

## 4. Day 6 Execution & Jira Pre-Slicing Alignment (`RES-14` — Process Improvement #1)

To respect `docs/kanban-policies.md` `v1.1` (single-owner, `<= 1 day` Pre-Slicing before entering `Ready`):
- **Single-Owner Implementation Slice (`feat/RES-14-tdd6-cr01-cr02` — Muhammet Topcu):**
  1. **Red:** Document replaced tests, add/update failing `TDD-6` tests for `CR-01` & `CR-02`, archive `docs/evidence/tdd/tdd6-red.txt`, commit.
  2. **Green:** Activate `PENDING_APPROVAL`, add `REJECTED`, implement `approve` / `reject` endpoints (`findByIdForUpdate`), inject `Clock` into `ReservationCancellationService`, run full regression, archive `docs/evidence/tdd/tdd6-green.txt`, commit.
  3. **Refactor:** Extract shared active-status constant & cohesive transition helpers, archive `docs/evidence/tdd/tdd6-refactor.txt`, update `docs/SRS.md` (`v1.1` + UML/Decision Table), `docs/api-contract.md`, and `docs/traceability-matrix.md`.
- **Cross-Team Dependencies:**
  - **Emir Karaduman:** Confirm proposed `PATCH /api/admin/reservations/{id}/approve` & `/reject` signatures in §2.3 during PR review (before Day 6 `TDD-6` starts) and review `TDD-6` PR.
  - **Abdul Samet Küçük:** Confirm `CR-01`/`CR-02` behavior aligns with simulated client intent (`docs/client-cr-feedback.md`) during Day 6 review and AT #1–#2 authoring.

---

## 5. Change History

| Version | Date | Author | Summary of Changes | Related IDs |
| :--- | :--- | :--- | :--- | :--- |
| `1.0` | 2026-12-25 | Muhammet Topcu | Created formal Change Log with full technical, API, requirement, UML, risk, and impacted-test analysis for approved `CR-01` and `CR-02` based on `docs/client-cr-feedback.md`. | `RES-19`, `CR-01`, `CR-02` |
| `1.1` | 2026-12-26 | Muhammet Topcu | Enacted `CR-01` and `CR-02` via `TDD-6` (`RES-14` Red `30ce630` → Green `e0ac564` → Refactor `1e7aabb`, merged in PR #28 `8d6cea2` for `v0.2.0`), added `ReservationOverlapValidatorTest` to §2.5 replaced tests table, and synced `SRS.md` v1.1 & `api-contract.md`. | `RES-14`, `TDD-6`, `CR-01`, `CR-02` |

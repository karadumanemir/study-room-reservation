# Defect Log — Study Room & Laboratory Reservation

> **Document Purpose:** Centralized, auditable register of verified defects discovered during integration, acceptance, and manual testing (`RES-17`, `RES-18`, `RES-19`). Every defect links to its Jira `Bug` item, root-cause analysis, fix commit SHA, regression test proof, and preventive action.
> **Baseline Version:** `v0.1.0` (`214f903`) -> `v0.2.0` preparation
> **Language & Transparency Policy (`ORG-04` / `ORG-06`):** All entries are written in English. Genuine defects discovered during testing are labeled `Genuine Defect`; any controlled diagnostic exercise is explicitly labeled as such.

---

## 1. Summary Table

| Defect ID | Jira Bug | Owner | Type | Severity | Category | Affected Req(s) | Status | Fix Commit / PR | Preventive Action |
| :---: | :---: | :--- | :--- | :---: | :--- | :--- | :---: | :--- | :--- |
| **`DEF-01`** | *Pending (`RES-17`)* | Emir Karaduman | *Pending* | *Pending* | *Pending* | *Pending* | Open | *Pending* | *Pending* |
| **`DEF-02`** | **`RES-27`** | Abdul Samet Küçük | Genuine Defect | High | Error Handling / Security (`NFR-04`) | `NFR-04`, `SYS-12` | **Closed** | `2dfcb71` (PR #20, merge `d8a7b95`) | Mandatory sanitized-error assertion rule added for all malformed-input negative tests & `GlobalExceptionHandler` review guideline |
| **`DEF-03`** | **`RES-28`** | Muhammet Topcu | Genuine Defect | Medium | Concurrency / State Integrity (`SYS-10`, `REV-03`) | `SYS-10`, `REV-03`, `UR-03` | **Fixed (Pending Merge)** | `2c06018` (`feat/RES-19-def03-and-change-log`) | Mandatory `PESSIMISTIC_WRITE` lock (`findByIdForUpdate`) + concurrency regression rule for all read-check-write state transitions (incl. `CR-01`) |

---

## 2. Detailed Defect Records

### DEF-01 — *(Reserved for Emir Karaduman — `RES-17`)*
* **Jira Bug Key:** *TBD*
* **Status:** Open (Day 5 entry pending)
* **Owner:** Emir Karaduman
* *To be completed upon Integration Test #1 / concurrency verification.*

---

### DEF-02 — Malformed JSON Payloads Leak Internal Java/Jackson Type Names in `400 ApiError` Responses
* **Jira Bug Key:** `RES-27` (`Bug`, Status: `Done`)
* **Discovery Date:** 2026-12-25 (Day 5)
* **Discovered & Fixed By:** Abdul Samet Küçük (`RES-18`)
* **Classification:** Genuine Defect (caught during Integration Test #2 authoring)
* **Severity:** High
* **Category:** Security / Error Sanitization (`NFR-04`)
* **Affected Requirements:** `NFR-04` (Sanitized `ApiError` responses; zero stack traces or internal implementation details), `SYS-12` (Admin room status update validation)

#### Symptom
Sending a malformed boolean payload (`{"active": "yes"}`) to `PATCH /api/admin/rooms/{id}/status` returned HTTP `400 Bad Request`, but the JSON `message` field exposed raw Jackson deserialization internals including the internal Java class name `java.lang.Boolean`:

    {
      "timestamp": "2026-12-25T10:34:31.228376700Z",
      "status": 400,
      "error": "Bad Request",
      "message": "JSON parse error: Cannot deserialize value of type `java.lang.Boolean` from String \"yes\": only \"true\" or \"false\" recognized",
      "path": "/api/admin/rooms/11/status"
    }

#### Discovery Method
Automated end-to-end negative test `AdminAvailabilityEndToEndIntegrationTest.adminRoomStatusRejectsMalformedBooleanWithoutLeakingInternalTypes` (`@SpringBootTest` + `MockMvc`), executed locally via `.\mvnw.cmd test -Dtest=AdminAvailabilityEndToEndIntegrationTest`.
* **Pre-Fix Reproduction Evidence:** `docs/evidence/def02-reproduction.txt` (`Tests run: 5, Failures: 1` on line 246).

#### Root Cause
`GlobalExceptionHandler.handleMalformedRequest(...)` grouped four Spring/Java exceptions (`HttpMessageNotReadableException`, `MethodArgumentTypeMismatchException`, `MissingServletRequestParameterException`, and `IllegalArgumentException`) into a single handler that forwarded `ex.getMessage()` verbatim into `ApiError.message`. For Jackson parse errors and parameter type mismatches, `ex.getMessage()` contains internal JDK/framework class names and parser diagnostics.

#### Resolution
Refactored `src/main/java/com/campus/reservation/exception/GlobalExceptionHandler.java` into dedicated handlers returning fixed, client-safe messages without exposing `ex.getMessage()`:
* `HttpMessageNotReadableException` -> `"Malformed JSON request body or invalid field type"`
* `MethodArgumentTypeMismatchException` -> `"Invalid value for parameter: " + ex.getName()`
* `MissingServletRequestParameterException` -> `"Missing required request parameter: " + ex.getParameterName()`
* `IllegalArgumentException` -> `"Invalid request argument"`

#### Verification & Regression Evidence
* **Fix Commit:** `2dfcb71` (merged into `main` via **PR #20** Merge Commit `d8a7b95`, reviewed and approved by Muhammet Topcu).
* **Regression Test:** `AdminAvailabilityEndToEndIntegrationTest.adminRoomStatusRejectsMalformedBooleanWithoutLeakingInternalTypes` explicitly asserts `status().isBadRequest()` AND `not(containsString("java.lang"))`, `not(containsString("Exception"))`, `not(containsString("com.campus"))`.
* **Full Suite Pass Log:** `docs/evidence/it2-pass.txt` (`Tests run: 92, Failures: 0, Errors: 0, BUILD SUCCESS`).

#### Concrete Preventive Action (Process / Test Policy Change)
To prevent future `NFR-04` regressions across all endpoints, **`DEF-02` produced two concrete project rules** adopted immediately from Day 5 onward:
1. **Mandatory Negative-Test Sanitization Assertions (Test Standard):** Every new integration, acceptance, and `NFR-04` test that exercises malformed JSON, invalid enums, or type mismatches must assert that the HTTP error body does **not** contain `"java.lang"`, `"Exception"`, or `"com.campus"`.
2. **Handler Implementation & PR Review Rule (Code/Review Policy):** `@ExceptionHandler` methods catching framework-level exceptions (`HttpMessageNotReadableException`, `MethodArgumentTypeMismatchException`, `IllegalArgumentException`, `Exception`) must **never** forward raw `ex.getMessage()` into `ApiError`; only domain exceptions (`BadRequestException`, `ForbiddenException`, `ResourceNotFoundException`, `ConflictException`) with author-controlled messages may be passed through.

---

### DEF-03 — Concurrent `DELETE /api/reservations/{id}` Requests Both Succeed (`200 OK`) Instead of Returning `200` + `409 Conflict`
* **Jira Bug Key:** `RES-28` (`Bug`, Priority: `Medium`, Status: `Ready` -> `Done` upon merge)
* **Discovery Date:** 2026-12-25 (Day 5)
* **Discovered & Fixed By:** Muhammet Topcu (`RES-19` / `RES-28`)
* **Classification:** Genuine Defect (caught during Integration Test #3 concurrency hardening)
* **Severity:** Medium
* **Category:** Concurrency / State Integrity (`SYS-10`, `REV-03`)
* **Affected Requirements:** `SYS-10` (Cancellation existence & valid state transition enforcement), `REV-03` (Rejecting cancellation of an already `CANCELLED` reservation with `409 Conflict`), `UR-03`

#### Symptom
When two authenticated callers (owner `student-01` and `admin-01`) submitted simultaneous `DELETE /api/reservations/{id}` requests targeting the same `CONFIRMED` reservation, both transactions read `status = CONFIRMED`, transitioned the record to `CANCELLED`, and succeeded instead of allowing exactly one success and rejecting the competing request with `409 Conflict`:

    org.opentest4j.AssertionFailedError:
    [Round 1: expected exactly 1 successful cancellation]
    expected: 1
     but was: 2
        at com.campus.reservation.integration.ReservationCancellationEndToEndIntegrationTest.shouldSerializeConcurrentCancellationRequestsWithSingleSuccessAndSingleConflict(ReservationCancellationEndToEndIntegrationTest.java:496)

#### Discovery Method
Automated multithreaded integration test `ReservationCancellationEndToEndIntegrationTest.shouldSerializeConcurrentCancellationRequestsWithSingleSuccessAndSingleConflict` (`@SpringBootTest`, `ExecutorService` + `CountDownLatch`, 15 rounds × 2 concurrent threads), executed locally before any production fix via `.\mvnw.cmd test "-Dtest=ReservationCancellationEndToEndIntegrationTest"`.
* **Pre-Fix Reproduction Evidence:** `docs/evidence/def03-reproduction.txt` (`13,166 B`, UTF-8, `Tests run: 6, Failures: 1, Errors: 0, Skipped: 0, BUILD FAILURE`).

#### Root Cause
`ReservationCancellationService.cancelReservation(...)` loaded the target `Reservation` using unlocked `reservationRepository.findById(reservationId)`. Under default `READ_COMMITTED` transaction isolation, both concurrent `@Transactional` calls could read `status = CONFIRMED` before either committed `status = CANCELLED`, bypassing `ensureCancellableState(...)` and violating `REV-03`.

#### Resolution
1. Added `@Lock(LockModeType.PESSIMISTIC_WRITE)` query method `ReservationRepository.findByIdForUpdate(@Param("id") Long id)` mirroring `RoomRepository.findByIdForUpdate`.
2. Updated `ReservationCancellationService.cancelReservation(...)` to acquire the pessimistic row lock via `reservationRepository.findByIdForUpdate(reservationId)` before running authorization and state-transition checks (`ensureCancellableState`).
3. Updated all 7 `findById` mock stubs in `ReservationCancellationServiceTest` to `findByIdForUpdate`.

#### Verification & Regression Evidence
* **Fix Commit:** `2c06018` (`RES-28: Fix DEF-03 concurrent cancellation race with PESSIMISTIC_WRITE lock` on branch `feat/RES-19-def03-and-change-log`).
* **Regression Test:** `ReservationCancellationEndToEndIntegrationTest.shouldSerializeConcurrentCancellationRequestsWithSingleSuccessAndSingleConflict` verifies 15 consecutive concurrent 2-thread rounds produce exactly `1` success + `1` `ConflictException`, zero unexpected errors, `CANCELLED` final status, released availability for `16:00–17:00`, and all 15 retained audit rows.
* **Full Suite Pass Log:** `docs/evidence/def03-fix-pass.txt` (`39,999 B`, UTF-8, `Tests run: 102, Failures: 0, Errors: 0, Skipped: 0, BUILD SUCCESS` across 16 test classes).

#### Concrete Preventive Action (Architecture / Test Policy Change)
1. **Mandatory Row Locking on Read-Check-Write State Transitions:** Every `@Transactional` service method performing a read-check-write lifecycle transition on `Room` or `Reservation` must acquire a `PESSIMISTIC_WRITE` row lock (`findByIdForUpdate`) before checking preconditions. This rule applies directly to Day 6 **`CR-01`** (`PENDING_APPROVAL -> CONFIRMED / REJECTED` admin decision endpoints in `TDD-6`).
2. **Concurrency Regression Requirement:** Any new state-mutating endpoint introduced after `v0.1.0` must include at least one `ExecutorService` + `CountDownLatch` concurrent-race test confirming single-winner serialization (`1` success + `N-1` `409 Conflict`).
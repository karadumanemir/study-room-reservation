# Defect Log — Study Room & Laboratory Reservation

> **Document Purpose:** Centralized, auditable register of verified defects discovered during integration, acceptance, and manual testing (`RES-17`, `RES-18`, `RES-19`). Every defect links to its Jira `Bug` item, root-cause analysis, fix commit SHA, regression test proof, and preventive action.
> **Baseline Version:** `v0.1.0` (`214f903`) -> `v0.2.0` preparation
> **Language & Transparency Policy (`ORG-04` / `ORG-06`):** All entries are written in English. Genuine defects discovered during testing are labeled `Genuine Defect`; any controlled diagnostic exercise is explicitly labeled as such.

---

## 1. Summary Table

| Defect ID | Jira Bug | Owner | Type | Severity | Category | Affected Req(s) | Status | Fix Commit / PR | Preventive Action |
| :---: | :---: | :--- | :--- | :---: | :--- | :--- | :---: | :--- | :--- |
| **`DEF-01`** | **`RES-29`** | Emir Karaduman | Genuine Defect | High | Input Validation / Persistence (`SYS-03`, `NFR-04`) | `SYS-03`, `NFR-04` | **Closed** | `69a37d2` | Schema-to-service max-length validation rule before DB lock + `N+1` overlength boundary negative-test standard |
| **`DEF-02`** | **`RES-27`** | Abdul Samet Küçük | Genuine Defect | High | Error Handling / Security (`NFR-04`) | `NFR-04`, `SYS-12` | **Closed** | `2dfcb71` (PR #20, merge `d8a7b95`) | Mandatory sanitized-error assertion rule added for all malformed-input negative tests & `GlobalExceptionHandler` review guideline |
| **`DEF-03`** | *Pending (`RES-19`)* | Muhammet Topcu | *Pending* | *Pending* | *Pending* | *Pending* | Open | *Pending* | *Pending* |

---

## 2. Detailed Defect Records

### DEF-01 — Overlength `X-User-Id` Header (>64 Chars) Causes HTTP `500 DataIntegrityViolationException` on `POST /api/reservations`
- **Jira Bug Key:** `RES-29` (`Bug`, linked to `RES-17`, Status: `Done`)
- **Discovery Date:** 2026-12-25 (Day 5)
- **Discovered & Fixed By:** Emir Karaduman (`RES-17`)
- **Classification:** Genuine Defect (caught during Integration Test #1 boundary/negative verification)
- **Severity:** High
- **Category:** Input Validation / Persistence Integrity (`SYS-03`, `NFR-04`)
- **Affected Requirements:** `SYS-03` (Reservation creation validation & persistence), `NFR-04` (Sanitized `ApiError` responses and deterministic `4xx` handling for invalid client inputs)

#### Symptom
Sending `POST /api/reservations` with an `X-User-Id` header longer than 64 characters (e.g., 65 characters) bypassed service-layer authentication/input validation, acquired a `PESSIMISTIC_WRITE` row lock on the room, and failed on database `INSERT` with SQLState `22001` (`Value too long for column "USER_ID CHARACTER VARYING(64)"`), returning HTTP `500 Internal Server Error` instead of `400 Bad Request`.

#### Discovery Method
Automated end-to-end negative boundary test `ReservationBookingConcurrencyIntegrationTest.shouldRejectOverlengthUserIdHeaderWithBadRequestInsteadOfInternalServerError` (`@SpringBootTest` + `MockMvc`), executed locally via `.\mvnw.cmd test -Dtest=ReservationBookingConcurrencyIntegrationTest`.
- **Pre-Fix Reproduction Evidence:** `docs/evidence/def01-reproduction.txt` (`Tests run: 5, Failures: 1` on line 251: `Status expected:<400> but was:<500>`).

#### Root Cause
`Reservation.userId` is constrained at the JPA/database schema level with `@Column(name = "user_id", nullable = false, length = 64)`, whereas `ReservationService.authenticateCaller(...)` only checked `rawUserId == null || rawUserId.isBlank()` without enforcing the 64-character upper bound. Oversized identifiers therefore reached `reservationRepository.save(...)` after lock acquisition and triggered an unhandled `DataIntegrityViolationException`.

#### Resolution
Added `public static final int MAX_USER_ID_LENGTH = 64` to `src/main/java/com/campus/reservation/service/ReservationService.java` and enforced `trimmedUserId.length() > MAX_USER_ID_LENGTH` inside `authenticateCaller(...)`, rejecting overlength headers with `BadRequestException("User ID must not exceed 64 characters.")` (`400 Bad Request`) prior to acquiring the room lock or touching the database.

#### Verification & Regression Evidence
- **Fix Commit:** `69a37d2` (branch `fix/RES-29-def01-userid-length`, merged into `main` via Merge Commit after Samet's peer review).
- **Regression Test:** `ReservationBookingConcurrencyIntegrationTest.shouldRejectOverlengthUserIdHeaderWithBadRequestInsteadOfInternalServerError` asserts `status().isBadRequest()`, `$.status == 400`, zero leaked internal tokens (`java.lang`, `Exception`, `com.campus` per `DEF-02` standard), and `reservationRepository.count() == 0`.
- **Full Suite Pass Log:** `docs/evidence/it1-pass.txt` (`Tests run: 102, Failures: 0, Errors: 0, BUILD SUCCESS`).

#### Concrete Preventive Action (Process / Test Policy Change)
To prevent schema-truncation `500` errors on write endpoints, **`DEF-01` introduces two project standards** effective from Day 5 onward:
1. **Schema-to-Service Length Mirroring (Implementation Rule):** Every `@Column(length = N)` constraint on persisted entities (`Reservation`, `Room`) must have an explicit matching service-layer length check executed **before** acquiring database locks or invoking `repository.save(...)`.
2. **Overlength Boundary Negative Testing (Test Standard):** Write-endpoint integration tests (`POST`, `PATCH`) must include at least one `N + 1` overlength boundary case paired with `DEF-02` error-sanitization assertions.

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

### DEF-03 — *(Reserved for Muhammet Topcu — `RES-19`)*
* **Jira Bug Key:** *TBD*
* **Status:** Open (Day 5 entry pending)
* **Owner:** Muhammet Topcu
* *To be completed upon Integration Test #3 verification.*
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
| **`DEF-03`** | *Pending (`RES-19`)* | Muhammet Topcu | *Pending* | *Pending* | *Pending* | *Pending* | Open | *Pending* | *Pending* |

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

### DEF-03 — *(Reserved for Muhammet Topcu — `RES-19`)*
* **Jira Bug Key:** *TBD*
* **Status:** Open (Day 5 entry pending)
* **Owner:** Muhammet Topcu
* *To be completed upon Integration Test #3 verification.*
# Unified TDD Evidence Index (`TDD-1`–`TDD-6`)

| Field | Value |
| :--- | :--- |
| **Document Version** | `v1.0.1` (Day 8 — Synced with `v1.0.0` Code Freeze) |
| **Work Item** | `RES-26` (`Compile unified docs/tdd-evidence.md (TDD-1..6), Unresolved Limitations, and sync docs to v1.0.0`) |
| **Base Commit SHA (`main`)** | `b98861295ab468c1f53fcd090e2a819d61f8573e` (`v1.0.0` Code Freeze — Merge PR #37) |
| **Release Tags** | `v0.1.0` (`214f903ea5de5d41d4aaf26a47b37b19680909d6`), `v0.2.0` (`9790ab6a9223979eb43ce72cd320c11781fb5def`), `v1.0.0` (`b98861295ab468c1f53fcd090e2a819d61f8573e`, tag object `8530e10ba048768d9c6bc24ada266a60e1fb96e8`) |
| **Maintainer** | Muhammet Topcu |
| **Contributors** | Emir Karaduman (`TDD-1`, `TDD-2`), Abdul Samet Küçük (`TDD-3`, `TDD-4`), Muhammet Topcu (`TDD-5`, `TDD-6`) |
| **Git Integration Policy** | **`100%` Merge Commit ONLY** (`ORG-01`, Squash Merge disabled) — every Red commit remains directly auditable on `main` |

---

> **Transparency & Methodology Notice (`ORG-01`, `ORG-04`, Course Guide §7):**  
> All six representative **Red → Green → Refactor** cycles below follow strict test-first discipline: failing tests were written and executed first (`BUILD FAILURE`), minimal production code was added next (`BUILD SUCCESS`), and cohesive refactoring followed while keeping all tests green. Squash merging is disabled in repository branch settings so **every original Red revision remains preserved in Git history**. All `16` archived terminal logs under [`docs/evidence/tdd/`](./evidence/tdd/) are retained verbatim without renaming or retroactive editing. No synthetic or fabricated failure logs exist in this index.

---

## 1. Master Summary Table (`TDD-1`–`TDD-6`)

| Cycle | Req ID(s) & Jira | Owner | Merged PR & SHA | Red Commit & Log | Green Commit & Log | Refactor Commit & Log | Release Tag |
| :---: | :--- | :--- | :--- | :--- | :--- | :--- | :---: |
| **`TDD-1`** | `SYS-01`, `SYS-02` (`RES-6`) | Emir Karaduman | PR #9 (`8adc0e0`) | `59f76e6` — [`tdd1-red.txt`](./evidence/tdd/tdd1-red.txt) | `da18832` — [`tdd1-green.txt`](./evidence/tdd/tdd1-green.txt) | `b3568e2` *(+ `f89d149` EN comments)*; no separate `.txt` | `v0.1.0` |
| **`TDD-2`** | `SYS-03`, `SYS-04`, `NFR-02` (`RES-9`) | Emir Karaduman | PR #17 (`214f903`) | `d902da2` — [`tdd2-red.txt`](./evidence/tdd/tdd2-red.txt) | `8fa559b` — [`tdd2-green.txt`](./evidence/tdd/tdd2-green.txt) | `0fda387` — [`tdd2-refactor.txt`](./evidence/tdd/tdd2-refactor.txt) | `v0.1.0` |
| **`TDD-3`** | `SYS-05`, `SYS-06`, `SYS-07` (`RES-7`) | Abdul Samet Küçük | PR #11 (`a7e74f8`) | `1f42e55` — [`tdd3-red.txt`](./evidence/tdd/tdd3-red.txt) *(archived `c74f1cc`)* | `e3bbed8` — [`tdd3-green.txt`](./evidence/tdd/tdd3-green.txt) *(archived `c74f1cc`)* | `fd54d1d` — [`tdd3-refactor.txt`](./evidence/tdd/tdd3-refactor.txt) | `v0.1.0` |
| **`TDD-4`** | `SYS-08`, `SYS-12`, `SYS-07`, `NFR-04` (`RES-10`) | Abdul Samet Küçük | PR #14 (`d5accff`) | `9b9b1f8` — [`tdd4-red.txt`](./evidence/tdd/tdd4-red.txt) | `f1272b6` — [`tdd4-green.txt`](./evidence/tdd/tdd4-green.txt) | `a04cba4` — [`tdd4-refactor.txt`](./evidence/tdd/tdd4-refactor.txt) | `v0.1.0` |
| **`TDD-5`** | `SYS-09`, `SYS-10`, `SYS-11`, `NFR-04` (`RES-8`) | Muhammet Topcu | PR #10 (`3cffe16`) | `ff92f13` — [`tdd5-red.txt`](./evidence/tdd/tdd5-red.txt) | `4a36916` — [`tdd5-green.txt`](./evidence/tdd/tdd5-green.txt) | `8e5813c` *(100% JaCoCo on cancel classes)*; no separate `.txt` | `v0.1.0` |
| **`TDD-6`** | `CR-01`, `CR-02` (`RES-14`) | Muhammet Topcu | PR #28 (`8d6cea2`) | `30ce630` — [`tdd6-red.txt`](./evidence/tdd/tdd6-red.txt) | `e0ac564` — [`tdd6-green.txt`](./evidence/tdd/tdd6-green.txt) | `1e7aabb` — [`tdd6-refactor.txt`](./evidence/tdd/tdd6-refactor.txt) | `v0.2.0` |

---

## 2. Detailed Per-Cycle Audit (`TDD-1`–`TDD-6`)

### `TDD-1` — Opening Hours (`08:00–20:00`), Past-Time Guard (`OQ-06`) & Duration Bounds (`30–120` min)

- **Requirements / Work Item:** `SYS-01`, `SYS-02`, `UR-02`, `OQ-06` | `RES-6` | PR #9 (`8adc0e0`) | Release `v0.1.0`
- **Owner:** Emir Karaduman
- **Full Commit SHAs:**
  - **Red:** `59f76e6d97338bacd51730d716e76e9025131f9c` (`2026-12-23`)
  - **Green:** `da1883242450e0cf7d74d9e0301574ebe4b5205d` (`2026-12-23`)
  - **Refactor:** `b3568e2ac80b9d72c73697cd8dd1983457f0789f` *(+ `f89d1491fe4c15b2de009c7459b9df392ba479b2` English comment alignment)* (`2026-12-23`)
- **Test Description:** `ReservationTimeValidatorTest` (14 unit tests using fixed `Clock`) covering opening/closing boundaries (`07:59`, `08:00`, `20:00`, `20:01`), overnight cross-day spans, zero/negative duration, `29`/`30`/`120`/`121` min boundaries, null timestamps, and past `startTime` rejection.
- **Red Phase — Failure Proof & Missing Behavior:**
  - Log: [`docs/evidence/tdd/tdd1-red.txt`](./evidence/tdd/tdd1-red.txt) (`16,398 B`, UTF-8 BOM)
  - Excerpt:
    ```text
    [ERROR]   ReservationTimeValidatorTest.shouldRejectDurationAboveMaximum:114 Expected com.campus.reservation.exception.BadRequestException to be thrown, but nothing was thrown.
    [ERROR]   ReservationTimeValidatorTest.shouldRejectStartBeforeOpeningHours:36 Expected com.campus.reservation.exception.BadRequestException to be thrown, but nothing was thrown.
    [ERROR]   ReservationTimeValidatorTest.shouldRejectPastStartTime:87 Expected com.campus.reservation.exception.BadRequestException to be thrown, but nothing was thrown.
    [ERROR] Tests run: 18, Failures: 9, Errors: 0, Skipped: 0
    ```
  - **Why Red proved missing behavior:** Compilation succeeded and all 9 negative boundary tests specifically failed on `AssertionFailedError` because the no-op validator accepted invalid intervals instead of throwing `BadRequestException`.
- **Green Phase — Minimal Fix & Passing Output:**
  - Log: [`docs/evidence/tdd/tdd1-green.txt`](./evidence/tdd/tdd1-green.txt) (`9,736 B`, UTF-8 BOM)
  - Implemented `ClockConfig` (`Europe/Istanbul`) and `ReservationTimeValidator` checks for null/ordering, same-day rule, past-time guard, `08:00–20:00` window, and `30–120` min inclusive bounds (`Tests run: 18, Failures: 0, Errors: 0, Skipped: 0`, `BUILD SUCCESS`).
- **Refactor Phase:** Commit `b3568e2` extracted cohesive temporal validation helper methods in `ReservationTimeValidator`, followed by `f89d149` translating test comments to English (`ORG-06`). No separate refactor `.txt` log was committed for `TDD-1` (verified via subsequent full-suite runs from `TDD-3` onward and `PR #9` CI).

---

### `TDD-2` — Concurrency Control for Simultaneous Booking Requests (`PESSIMISTIC_WRITE`)

- **Requirements / Work Item:** `SYS-03`, `SYS-04`, `UR-06`, `NFR-02` | `RES-9` | PR #17 (`214f903`) | Release `v0.1.0`
- **Owner:** Emir Karaduman
- **Full Commit SHAs:**
  - **Red:** `d902da214a2eeec255eb74cdd7c06fedb169ab39` (`2026-12-24`)
  - **Green:** `8fa559b3c75cfe9ed34eb6ca300b76064dbeb7b2` (`2026-12-24`)
  - **Refactor:** `0fda38717af6c7a57b88feb4838eb0bbd4f0c1a5` (`2026-12-24`)
- **Test Description:** `ReservationConcurrencyIntegrationTest` (`@SpringBootTest`, `ExecutorService` + `CountDownLatch`, 10 rounds × 2 competing threads submitting overlapping booking requests for the same room and time slot).
- **Red Phase — Failure Proof & Missing Behavior:**
  - Log: [`docs/evidence/tdd/tdd2-red.txt`](./evidence/tdd/tdd2-red.txt) (`25,853 B`, UTF-8)
  - Excerpt:
    ```text
    [ERROR]   ReservationConcurrencyIntegrationTest.concurrentOverlappingReservations_forSameRoom_onlyOneSucceedsAndOneGetsConflict:103 Round 1: expected exactly 1 successful reservation ==> expected: <1> but was: <2>
    [ERROR] Tests run: 74, Failures: 1, Errors: 0, Skipped: 0
    ```
  - **Why Red proved missing behavior:** Reproduced a genuine double-booking race condition under default `READ_COMMITTED` isolation where both concurrent threads passed the unlocked overlap check and committed (`2` successes instead of `1` success + `1` `ConflictException`).
- **Green Phase — Minimal Fix & Passing Output:**
  - Log: [`docs/evidence/tdd/tdd2-green.txt`](./evidence/tdd/tdd2-green.txt) (`24,444 B`, UTF-8)
  - Switched `ReservationService` to `@Transactional` with row-level `PESSIMISTIC_WRITE` locking via `RoomRepository.findByIdForUpdate(roomId)` (`Tests run: 74, Failures: 0, Errors: 0, Skipped: 0`, `BUILD SUCCESS`).
- **Refactor Phase:** Commit `0fda387` extracted `lockActiveRoom(roomId)` in `ReservationService` to separate locking + active-status validation cleanly. Verified in [`docs/evidence/tdd/tdd2-refactor.txt`](./evidence/tdd/tdd2-refactor.txt) (`24,444 B`, UTF-8, `Tests run: 74, Failures: 0, Errors: 0, Skipped: 0`, `BUILD SUCCESS`).

---

### `TDD-3` — Room Catalog, Availability Query & Strict Half-Open Interval Overlap Rules

- **Requirements / Work Item:** `SYS-05`, `SYS-06`, `SYS-07`, `UR-01`, `UR-02`, `REV-06` | `RES-7` | PR #11 (`a7e74f8`) | Release `v0.1.0`
- **Owner:** Abdul Samet Küçük
- **Full Commit SHAs:**
  - **Red:** `1f42e557ca36edb899c500c17c935057f64233cc` (`2026-12-23`; logs archived in `c74f1cc69f84cb435d20295b3ef1765781373a8d`)
  - **Green:** `e3bbed8d3d750e9147a8d6232edbcfccf1c87d87` (`2026-12-23`; logs archived in `c74f1cc69f84cb435d20295b3ef1765781373a8d`)
  - **Refactor:** `fd54d1d07bf77a65b17b8a487215a1ad22cc590b` (`2026-12-23`)
- **Test Description:** `RoomControllerIntegrationTest` (5 tests: catalog incl. `active`, availability excluding busy/inactive rooms, adjacent slots, bad params `400`), `ReservationOverlapValidatorTest` (11 parameterized half-open boundary tests: `10:00–11:00` vs `10:30–11:30` conflict, `11:00–12:00` adjacent allowed, cancelled ignored), and `RoomServiceTest` (4 unit tests added in Refactor).
- **Red Phase — Failure Proof & Missing Behavior:**
  - Log: [`docs/evidence/tdd/tdd3-red.txt`](./evidence/tdd/tdd3-red.txt) (`46,162 B`, UTF-8)
  - Excerpt:
    ```text
    [ERROR]   ReservationOverlapValidatorTest.shouldEvaluateStrictHalfOpenOverlapFormula:53 » UnsupportedOperation TDD RED phase: not implemented yet
    [ERROR] Tests run: 20, Failures: 7, Errors: 9, Skipped: 0
    ```
  - **Why Red proved missing behavior:** Executed against compiling stubs for `RoomController`, `RoomService`, and `ReservationOverlapValidator` that threw `UnsupportedOperationException("TDD RED phase: not implemented yet")`, failing all 16 new availability and overlap assertions while the 4 pre-existing repository/context tests passed.
- **Green Phase — Minimal Fix & Passing Output:**
  - Log: [`docs/evidence/tdd/tdd3-green.txt`](./evidence/tdd/tdd3-green.txt) (`13,207 B`, UTF-8)
  - Implemented `RoomController`, `RoomResponse`, `RoomService`, and `ReservationOverlapValidator` (`start1 < end2 && start2 < end1`, ignoring `CANCELLED`, excluding inactive rooms) (`Tests run: 20, Failures: 0, Errors: 0, Skipped: 0`, `BUILD SUCCESS`).
- **Refactor Phase:** Commit `fd54d1d` extracted clean helpers, marked queries `@Transactional(readOnly = true)`, enforced deterministic room-code sorting, and expanded `RoomServiceTest` (`4` new unit tests). Verified in [`docs/evidence/tdd/tdd3-refactor.txt`](./evidence/tdd/tdd3-refactor.txt) (`13,366 B`, UTF-8, `Tests run: 24, Failures: 0, Errors: 0, Skipped: 0`, `BUILD SUCCESS`).

---

### `TDD-4` — Administrator Reservation Filtering & Room Active-Status Toggle (`REV-01`)

- **Requirements / Work Item:** `SYS-08`, `SYS-12`, `SYS-07`, `UR-04`, `UR-05`, `NFR-04` | `RES-10` | PR #14 (`d5accff`) | Release `v0.1.0`
- **Owner:** Abdul Samet Küçük
- **Full Commit SHAs:**
  - **Red:** `9b9b1f80cc183e4fa3b6ede8f7eee7b501072732` (`2026-12-24`)
  - **Green:** `f1272b6eb2f01d07e68d22f8ed2bcc2b01a21205` (`2026-12-24`)
  - **Refactor:** `a04cba461b0bc4994f03e8b79387ec5f3954bfd2` (`2026-12-24`)
- **Test Description:** `AdminControllerIntegrationTest` (7 integration tests: unfiltered list sorted by `startTime`, `roomId`/`status`/`date` filters, `STUDENT`/missing header `403`, malformed role/filter/payload `400`, unknown room `404`, non-destructive deactivation & reactivation per `REV-01`) and `AdminServiceTest` (6 unit tests added in Refactor).
- **Red Phase — Failure Proof & Missing Behavior:**
  - Log: [`docs/evidence/tdd/tdd4-red.txt`](./evidence/tdd/tdd4-red.txt) (`29,716 B`, UTF-8)
  - Excerpt:
    ```text
    [ERROR]   AdminControllerIntegrationTest.shouldDeactivateAndReactivateRoomWhilePreservingConfirmedReservations:222 Status expected:<200> but was:<500>
    [ERROR]   AdminControllerIntegrationTest.shouldFilterAdminReservationsByRoomStatusAndDate:122 Status expected:<200> but was:<500>
    [ERROR]   AdminControllerIntegrationTest.shouldRejectStudentAndMissingAuthHeadersOnAdminReservations:167 Status expected:<403> but was:<500>
    [ERROR] Tests run: 66, Failures: 7, Errors: 0, Skipped: 0
    ```
  - **Why Red proved missing behavior:** All 7 new admin integration tests failed with assertion mismatches (`500` from unimplemented service stubs instead of expected `200`/`400`/`403`) while all 59 prior tests passed cleanly.
- **Green Phase — Minimal Fix & Passing Output:**
  - Log: [`docs/evidence/tdd/tdd4-green.txt`](./evidence/tdd/tdd4-green.txt) (`22,742 B`, UTF-8)
  - Implemented `AdminController`, `AdminReservationResponse`, `RoomStatusUpdateRequest`, and `AdminService` enforcing `ADMIN` role checks (`OQ-05` `403` missing/blank, `400` invalid role) and `REV-01` room toggling (`Tests run: 66, Failures: 0, Errors: 0, Skipped: 0`, `BUILD SUCCESS`).
- **Refactor Phase:** Commit `a04cba4` extracted `parseStatus`, enforced constructor null guards, and added `AdminServiceTest` (`6` unit tests). Verified in [`docs/evidence/tdd/tdd4-refactor.txt`](./evidence/tdd/tdd4-refactor.txt) (`22,858 B`, UTF-8, `Tests run: 72, Failures: 0, Errors: 0, Skipped: 0`, `BUILD SUCCESS`).

---

### `TDD-5` — Reservation Cancellation, Owner/Admin Authorization & Slot Release

- **Requirements / Work Item:** `SYS-09`, `SYS-10`, `SYS-11`, `UR-03`, `REV-03`, `NFR-04` | `RES-8` | PR #10 (`3cffe16`) | Release `v0.1.0`
- **Owner:** Muhammet Topcu
- **Full Commit SHAs:**
  - **Red:** `ff92f1340b85d2bdfec9a7bf98ebee72f126cbf2` (`2026-12-23`)
  - **Green:** `4a369169ae9bf767d5e0864a0ebcf7306b54d53d` (`2026-12-23`)
  - **Refactor:** `8e5813c1f32e90e4949340e262a41bebaeed8028` (`2026-12-23`)
- **Test Description:** `ReservationCancellationServiceTest` (14 unit tests) and `ReservationCancellationControllerTest` (7 MockMvc tests) covering owner cancel (`200`), admin cancel (`200`), other student denied (`403`), missing/blank auth headers (`403`), unrecognized role / non-numeric `{id}` (`400`), unknown ID (`404`), re-cancelling `CANCELLED`/`COMPLETED` (`409`), auth-before-state precedence (Decision Table Rule 4), and immediate slot release.
- **Red Phase — Failure Proof & Missing Behavior:**
  - Log: [`docs/evidence/tdd/tdd5-red.txt`](./evidence/tdd/tdd5-red.txt) (`28,212 B`, UTF-8)
  - Excerpt:
    ```text
    [ERROR]   ReservationCancellationControllerTest.shouldReturn200PreserveAuditRecordAndReleaseSlotImmediatelyWhenOwnerCancels:77 JSON path "$.status" expected:<CANCELLED> but was:<CONFIRMED>
    [ERROR]   ReservationCancellationControllerTest.shouldReturn403WithoutStackTraceWhenDifferentStudentAttemptsCancel:119 Status expected:<403> but was:<200>
    [ERROR]   ReservationCancellationControllerTest.shouldReturn409WhenCancellingAlreadyCancelledOrCompletedReservation:177 Status expected:<409> but was:<200>
    [ERROR] Tests run: 21, Failures: 21, Errors: 0, Skipped: 0
    ```
  - **Why Red proved missing behavior:** Executed against compiling pass-through stubs returning the untouched `CONFIRMED` entity with `200 OK`; all 21 tests failed on exact behavioral assertions (`CONFIRMED` instead of `CANCELLED`, `200` instead of `400`/`403`/`404`/`409`) with zero compilation or environment errors.
- **Green Phase — Minimal Fix & Passing Output:**
  - Log: [`docs/evidence/tdd/tdd5-green.txt`](./evidence/tdd/tdd5-green.txt) (`14,362 B`, UTF-8)
  - Implemented `ReservationCancellationController`, `ReservationCancellationResponse`, and `ReservationCancellationService` (`Tests run: 25, Failures: 0, Errors: 0, Skipped: 0`, `BUILD SUCCESS`).
- **Refactor Phase:** Commit `8e5813c` decomposed `authenticateCaller`, `authorizeCancellation`, and `ensureCancellableState` helpers, achieving **100% JaCoCo line & branch coverage** on cancellation classes (`25/25` lines, `14/14` branches at `v0.1.0`). No separate refactor `.txt` log was committed for `TDD-5` (verified continuously in `TDD-4`/`TDD-2` and all later full-suite runs).

---

### `TDD-6` — Post-MVP Change Requests: `CR-01` Lab Approval & `CR-02` 15-Min Student Cutoff

- **Requirements / Work Item:** `CR-01`, `CR-02`, `UR-02`, `UR-03`, `UR-04`, `SYS-03`, `SYS-05`–`SYS-11`, `NFR-04` | `RES-14` | PR #28 (`8d6cea2`) | Release `v0.2.0`
- **Owner:** Muhammet Topcu
- **Full Commit SHAs:**
  - **Red:** `30ce6308d5dc65613c743def4e81ff7527df5fab` (`2026-12-26`)
  - **Green:** `e0ac564afdddbb5ce636fa5fcd92355ead5f8797` (`2026-12-26`)
  - **Refactor:** `1e7aabbb749bff4c6ef87361079aafbd13efc9bf` (`2026-12-26`)
- **Test Description:** Added `ChangeRequestTdd6IntegrationTest` (5 end-to-end tests covering `PENDING_APPROVAL` booking & slot blocking, `ADMIN` approve/reject, `REJECTED` terminal state + slot release, auth/non-pending `403`/`400`/`404`/`409`, 10-round concurrent approve-vs-reject `PESSIMISTIC_WRITE` serialization per `DEF-03`, and deterministic `Clock`-relative 15-min cutoff with `ADMIN` override), plus updated 6 impacted MVP test classes (see §3 below).
- **Red Phase — Failure Proof & Missing Behavior:**
  - Log: [`docs/evidence/tdd/tdd6-red.txt`](./evidence/tdd/tdd6-red.txt) (`65,376 B`, UTF-8)
  - Excerpt:
    ```text
    [ERROR]   ChangeRequestTdd6IntegrationTest.cr01StudentLaboratoryBookingStartsPendingApprovalAndBlocksOverlapUntilRejected:95->createBooking:398 JSON path "$.status" expected:<PENDING_APPROVAL> but was:<CONFIRMED>
    [ERROR]   ReservationServiceTest.createReservation_whenStudentBooksLaboratory_persistsPendingApproval:181 expected: <PENDING_APPROVAL> but was: <CONFIRMED>
    [ERROR]   ReservationCancellationServiceTest.shouldAllowOwnerToCancelPendingApprovalReservationBeforeCutoff:168 » Conflict Reservation cannot be cancelled from status: PENDING_APPROVAL
    [ERROR] Tests run: 57, Failures: 13, Errors: 1, Skipped: 0
    ```
  - **Why Red proved missing behavior:** Compiling stubs (`ReservationStatus.REJECTED`, `/approve` & `/reject` endpoints, `Clock` injection in `ReservationCancellationService`) ran cleanly; all 14 failures/errors specifically proved the old `v0.1.0` rules (`CONFIRMED` for student labs, `[CONFIRMED]`-only overlap set, missing approve/reject logic, and no 15-min cutoff).
- **Green Phase — Minimal Fix & Passing Output:**
  - Log: [`docs/evidence/tdd/tdd6-green.txt`](./evidence/tdd/tdd6-green.txt) (`141,968 B`, UTF-8)
  - Implemented `ACTIVE_STATUSES = [CONFIRMED, PENDING_APPROVAL]`, `STUDENT + LABORATORY -> PENDING_APPROVAL`, locked `ADMIN` approve/reject (`findByIdForUpdate`), `Clock`-based 15-min student cutoff + `ADMIN` override, and expanded `NfrVerificationIntegrationTest` `NFR-04` matrix to `15/15` (`Tests run: 120, Failures: 0, Errors: 0, Skipped: 0`, `All coverage checks have been met.`, `BUILD SUCCESS`).
- **Refactor Phase:** Commit `1e7aabb` extracted `AdminService.decidePendingReservation`, `ReservationService.resolveInitialStatus`, and `ReservationCancellationService.enforceStudentCancellationCutoff`, added 3 `AdminServiceTest` unit tests, and synced `docs/SRS.md` (`v1.1`), `docs/api-contract.md`, `docs/change-log.md` (`v1.1`), and `docs/traceability-matrix.md` (`v1.1`). Verified in [`docs/evidence/tdd/tdd6-refactor.txt`](./evidence/tdd/tdd6-refactor.txt) (`73,097 B`, UTF-8, `Tests run: 123, Failures: 0, Errors: 0, Skipped: 0`, `All coverage checks have been met.`, `BUILD SUCCESS`).

---

## 3. Requirement Change Through Tests (`TDD-6` — `CR-01` & `CR-02`)

Approved via **Simulated Client Checkpoint #2** ([`docs/client-cr-feedback.md`](./client-cr-feedback.md)) and analyzed prior to implementation in [`docs/change-log.md`](./change-log.md), `TDD-6` replaced two obsolete `v0.1.0` assumptions with revised post-CR rules:
- **`CR-01`:** `STUDENT` `LABORATORY` bookings changed from instant `CONFIRMED` → `PENDING_APPROVAL` (slot held until `ADMIN` approves → `CONFIRMED` or rejects → `REJECTED`, immediately releasing the slot). `STUDY_ROOM` (any role) and `ADMIN` `LABORATORY` bookings remain instant `CONFIRMED`.
- **`CR-02`:** `STUDENT` cancellations changed from unrestricted → inclusive 15-minute cutoff (`now(clock) <= startTime - 15 min`; `< 15 min` or past → `409 Conflict`). `ADMIN` retains unconditional override.

### Existing MVP Test Classes Intentionally Replaced / Updated

| Test Class | Obsolete `v0.1.0` Expectation Replaced | Post-CR `TDD-6` Verification |
| :--- | :--- | :--- |
| `AdminAvailabilityEndToEndIntegrationTest` | Booked `LAB-201` as `STUDENT` expecting `CONFIRMED` | Updated to expect `PENDING_APPROVAL`, slot holding, and admin filter flow |
| `ReservationCancellationEndToEndIntegrationTest` | `createBooking(...)` helper hardcoded `CONFIRMED` for `LAB-301` (`STUDENT`) | Parameterized expected status (`STUDY_ROOM` → `CONFIRMED`; `STUDENT` `LAB` → `PENDING_APPROVAL`) |
| `ReservationServiceTest` | Treated all `POST` requests as instant `CONFIRMED` | Verifies `STUDENT + LAB -> PENDING_APPROVAL`, `ADMIN + LAB -> CONFIRMED`, `STUDY_ROOM -> CONFIRMED` |
| `ReservationOverlapValidatorTest` | Asserted `ACTIVE_STATUSES == [CONFIRMED]` | Updated to `[CONFIRMED, PENDING_APPROVAL]` blocking set |
| `ReservationCancellationServiceTest` | 1-arg constructor without `Clock`; hardcoded past date `2026-12-24`; unrestricted student cancel | Injected `Clock.fixed(...)`; added `15m 00s` (`200`), `14m 59s` (`409`), past (`409`), `ADMIN` override (`200`), non-owner `403` |
| `ReservationCancellationControllerTest` | Hardcoded `2026-12-24` fixture that fails under `CR-02` cutoff once past | Dynamic `LocalDate.now(clock).plusDays(1)` + near-start sanitized `409` test |

Full regression suite confirmed **`123/123` passing** at `TDD-6` Refactor (`tdd6-refactor.txt`), and **`127/127` passing** after `AT #1–#3` ([`docs/evidence/at3-pass.txt`](./evidence/at3-pass.txt)).

---

## 4. Complementary Verification Evidence Cross-Links

| Verification Area | Artifact Link | Result Summary |
| :--- | :--- | :--- |
| **Integration Tests (`IT #1–#3`)** | [`it1-pass.txt`](./evidence/it1-pass.txt), [`it2-pass.txt`](./evidence/it2-pass.txt), [`it3-pass.txt`](./evidence/it3-pass.txt) | 10-thread booking burst, admin/availability E2E, cancellation + 15×2-thread race |
| **Acceptance Tests (`AT #1–#3`)** | [`at1-at2-pass.txt`](./evidence/at1-at2-pass.txt), [`at3-pass.txt`](./evidence/at3-pass.txt) | Scenarios #1–#3 + `CR-01`/`CR-02` end-to-end (`127/127` PASS) |
| **Defect Log (`DEF-01`–`DEF-03`)** | [`defect-log.md`](./defect-log.md), [`def01`](./evidence/def01-reproduction.txt), [`def02`](./evidence/def02-reproduction.txt), [`def03`](./evidence/def03-reproduction.txt) / [`fix`](./evidence/def03-fix-pass.txt) | 3 genuine defects reproduced, fixed, closed with preventive policy rules |
| **Controlled Fault Injection** | [`fault-injection-report.md`](./evidence/fault-injection-report.md), [`fail`](./evidence/fault-injection-fail.txt), [`pass`](./evidence/fault-injection-pass.txt) | `SYS-06` `<`/`>` → `<=`/`>=` caught across `5` test layers (`5` failures → `127/127` restored) |
| **Controlled CI Failure & Recovery** | [`ci/ci-failure-evidence.md`](./evidence/ci/ci-failure-evidence.md), [`#153`](./evidence/ci/ci-failure-153-log.txt), [`#154`](./evidence/ci/ci-recovery-154-log.txt) | `SYS-02` break failed `#153` (`package-release` skipped), revert recovered `#154` |
| **`v0.2.0` Rollback Demo** | [`rollback-demo-report.md`](./evidence/rollback-demo-report.md), [`rollback-demo-log.txt`](./evidence/rollback-demo-log.txt) | Verified rollback & recovery between `v0.2.0` and latest image (`RES-24`, PR #37 `b988612`) |
| **JaCoCo `0.8.12` Coverage Report** | [`jacoco-coverage-report.md`](./evidence/jacoco-coverage-report.md), [`jacoco-summary.csv`](./evidence/jacoco-summary.csv) | `31`-class archive: `91.74%` bundle / `100.00%` `service/`; `32`-class Day 8 verify: `92.00%` bundle (`345/375`) / `100.00%` `service/` |
| **Unresolved Limitations** | [`unresolved-limitations.md`](./unresolved-limitations.md) | Transparent `UL-01`–`UL-08` register (`ORG-04`) |

---

## 5. Individual TDD Attribution Summary

| Team Member | Attributable TDD Cycles | Count | Core Rule Ownership |
| :--- | :--- | :---: | :--- |
| **Emir Karaduman** | `TDD-1` (`RES-6`), `TDD-2` (`RES-9`) | **`2`** | Opening hours (`08:00–20:00`), past-time guard, duration (`30–120` min), concurrency locking (`PESSIMISTIC_WRITE`) |
| **Abdul Samet Küçük** | `TDD-3` (`RES-7`), `TDD-4` (`RES-10`) | **`2`** | Availability query, half-open overlap & adjacent slots, admin filters & room active/inactive toggle (`REV-01`) |
| **Muhammet Topcu** | `TDD-5` (`RES-8`), `TDD-6` (`RES-14`) | **`2`** | Cancellation authorization/state/slot release, post-MVP `CR-01` lab approval & `CR-02` 15-min cutoff |
| **Total** | **`TDD-1`–`TDD-6`** | **`6`** | Exceeds course minimum `max(5, 3) = 5` with balanced ownership across all 3 members |

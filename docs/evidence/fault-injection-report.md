# Controlled Fault Injection Verification Report (Day 7)

| Field | Value |
| :--- | :--- |
| **Work Item** | `RES-22` (`Execute Controlled Fault Injection and apply Process Improvement #2`) |
| **Execution Date** | `2026-12-27` (`12:22 (+03:00)`) — Day 7 |
| **Base Commit / Release** | `main` commit `c818b34` (Post-`v0.2.0` baseline) |
| **Owner** | Abdul Samet Küçük |
| **Target Requirement** | `SYS-06` / `UR-02` — Strict half-open interval overlap rule (`start1 < end2 && start2 < end1`; adjacent back-to-back slots such as `10:00–11:00` and `11:00–12:00` must be allowed) |
| **Target Production File** | `src/main/java/com/campus/reservation/repository/ReservationRepository.java` (lines 31–32, `existsOverlappingReservation`) |
| **Raw Evidence Logs** | [`docs/evidence/fault-injection-fail.txt`](./fault-injection-fail.txt) (Fault Active — `BUILD FAILURE`), [`docs/evidence/fault-injection-pass.txt`](./fault-injection-pass.txt) (Restored — `BUILD SUCCESS`) |

---

> **Integrity Notice (`ORG-04`):**  
> The fault below was injected **strictly in an isolated local working copy**, executed against the full automated test suite, and immediately reverted via `git checkout --` inside a `try / finally` block. Zero mutated production code was ever staged or committed (`git status --short src/` confirmed clean before restoring verification).

---

## 1. Injected Fault Specification (Mutation Diff)

In `ReservationRepository.existsOverlappingReservation`, the strict half-open JPQL interval predicates (`<` and `>`) were intentionally weakened to inclusive closed-interval comparisons (`<=` and `>=`), causing back-to-back adjacent reservations sharing a single boundary timestamp to be falsely rejected as conflicts (`409 Conflict`):

```diff
--- a/src/main/java/com/campus/reservation/repository/ReservationRepository.java
+++ b/src/main/java/com/campus/reservation/repository/ReservationRepository.java
@@ -28,8 +28,8 @@ public interface ReservationRepository extends JpaRepository<Reservation, Long>
             SELECT COUNT(r) > 0 FROM Reservation r
             WHERE r.roomId = :roomId
               AND r.status IN :statuses
-              AND r.startTime < :endTime
-              AND r.endTime > :startTime
+              AND r.startTime <= :endTime
+              AND r.endTime >= :startTime
             """)
     boolean existsOverlappingReservation(
```

---

## 2. Step 1 — Fault Detection Proof (`BUILD FAILURE`)

- **Command:** `.\mvnw.cmd test`
- **Finished At:** `2026-12-27T12:22:20+03:00` (`Total time: 29.065 s`)
- **Result:** **`Tests run: 127, Failures: 5, Errors: 0, Skipped: 0`** — **`BUILD FAILURE`**
- **Log Archive:** [`docs/evidence/fault-injection-fail.txt`](./fault-injection-fail.txt)

### Failing Tests That Caught the Fault Across 5 Verification Layers

| # | Layer | Test Class & Method | Line | Observed Failure |
| :---: | :--- | :--- | :---: | :--- |
| 1 | **Repository / Persistence** | `DomainRepositorySmokeTest.shouldDetectOverlappingSlotsAndAllowAdjacentOrCancelledSlots` | `61` | `Expecting value to be false but was true` |
| 2 | **Controller / API** | `ReservationControllerIntegrationTest.createReservation_validRequest_returns201AndAllowsAdjacentSlot` | `79` | `Status expected:<201> but was:<409>` |
| 3 | **Integration (`IT #1`)** | `ReservationBookingConcurrencyIntegrationTest.shouldPersistConfirmedReservationUpdateAvailabilityAndAllowAdjacentSlot` | `137` | `Status expected:<201> but was:<409>` |
| 4 | **Change Request (`TDD-6`)** | `ChangeRequestTdd6IntegrationTest.cr01AdminApprovesPendingLaboratoryReservationAndAdminDirectBookingIsConfirmed` | `176` (`createBooking:396`) | `Status expected:<201> but was:<409>` |
| 5 | **Acceptance (`AT #1`)** | `CoreUserJourneysAcceptanceTest.acceptanceTest1_studentRoomDiscoveryValidBookingAdjacentSlotAndConflictHandling` | `187` | `Status expected:<201> but was:<409>` |

**Diagnostic Insight:** A single-character boundary regression in the JPQL overlap query was caught immediately at **every architectural layer**—persistence smoke test, controller test, integration test, post-CR `TDD-6` test, and end-to-end acceptance test—confirming that the test suite validates real domain behavior (`SYS-06`) rather than trivial coverage targets.

---

## 3. Step 2 — Code Restoration & Full Recovery Proof (`BUILD SUCCESS`)

- **Restore Command:** `git checkout -- src/main/java/com/campus/reservation/repository/ReservationRepository.java` (verified empty diff under `src/`)
- **Verification Command:** `.\mvnw.cmd clean verify`
- **Finished At:** `2026-12-27T12:22:57+03:00` (`Total time: 34.442 s`)
- **Result:** **`Tests run: 127, Failures: 0, Errors: 0, Skipped: 0`** | JaCoCo `0.8.12`: `Analyzed bundle 'reservation' with 31 classes` — **`All coverage checks have been met.`** (**`BUILD SUCCESS`**)
- **Log Archive:** [`docs/evidence/fault-injection-pass.txt`](./fault-injection-pass.txt)
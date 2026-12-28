# Final Client Acceptance Feedback Record — Checkpoint #3 (`v1.0.0`)

| Field | Value |
| :--- | :--- |
| **Document Status** | Final Acceptance Record (Day 8 — `v1.0.0` Code Freeze) |
| **Work Item** | `RES-25` (Execute Independent Setup Attempt, record client acceptance, and export frozen Jira Kanban metrics) |
| **Client Role** | **Simulated Client** — University Library & Academic Laboratory Operations Coordinator *(transparently labeled per `ORG-04`)* |
| **Recorded By** | Abdul Samet Küçük (on behalf of the 3-member team: Emir Karaduman, Abdul Samet Küçük, Muhammet Topcu) |
| **Review Date** | `2026-12-28` (Day 8) |
| **Evaluated Release** | Annotated Git Tag `v1.0.0` (Commit `b98861295ab468c1f53fcd090e2a819d61f8573e` / `b988612`) |
| **Prior Checkpoints** | Checkpoint #1: Requirements Elicitation & Review (`RES-4`) · Checkpoint #2: Change Requests `CR-01` & `CR-02` ([`docs/client-cr-feedback.md`](./client-cr-feedback.md)) |

---

> **Transparency Notice (`ORG-04`):**  
> In accordance with Course Guide §15 and `ORG-04`, this document records a **simulated client acceptance session** conducted using the agreed persona (*University Library & Academic Laboratory Operations Coordinator*) against real, reproducible API runs, automated acceptance tests (`AT #1–#3`), Docker Compose PostgreSQL deployment, and verified repository artifacts. All room codes, user IDs, and reservations are strictly synthetic.

---

## 1. Acceptance Criteria Walkthrough (MVP + Approved Change Requests)

| Scope Area | Requirement IDs | Verified Evidence Reviewed | Simulated Client Outcome |
| :--- | :--- | :--- | :---: |
| **Room Catalog & Availability** | `UR-01`, `SYS-05`, `SYS-07` | `AT #1` (`CoreUserJourneysAcceptanceTest`), `IT #2`, live PostgreSQL Docker smoke (`12` rooms, `10` active, `2` maintenance excluded) | **ACCEPTED** |
| **Booking Rules, Overlap & Concurrency** | `UR-02`, `UR-06`, `SYS-01`–`SYS-04`, `SYS-06`, `NFR-02` | `TDD-1`–`TDD-3`, `IT #1` (10-thread race: `1×201`, `9×409`), Controlled Fault Injection (`SYS-06` caught across `5` test layers) | **ACCEPTED** |
| **Change Request `CR-01` (Lab Approval)** | `CR-01`, `SYS-03`, `SYS-08` | `TDD-6` (`ChangeRequestTdd6IntegrationTest`), `AT #3b` (`CancellationAndChangeRequestAcceptanceTest`), live Docker `PENDING_APPROVAL` → `ADMIN` approve/reject | **ACCEPTED** |
| **Change Request `CR-02` (15-Min Cutoff)** | `CR-02`, `UR-03`, `SYS-09`–`SYS-11` | `TDD-5` & `TDD-6`, `IT #3` (15×2-thread concurrent cancel race), `AT #3a`/`#3b` (student `14m 59s` → `409`, `ADMIN` override → `200`) | **ACCEPTED** |
| **Admin Oversight & Non-Destructive Room Toggle** | `UR-04`, `UR-05`, `REV-01`, `SYS-08`, `SYS-12` | `TDD-4`, `IT #2`, `AT #2`, PostgreSQL nullable filters verified via `JpaSpecificationExecutor` (`PR #33`) | **ACCEPTED** |
| **Quality, Security & Operability NFRs** | `NFR-01`–`NFR-04`, `ORG-02`, `ORG-03` | `127/127` tests passing, JaCoCo `92.00%` bundle / `100.00%` core `service/`, `NFR-01` p95 `33.65 ms`/`20.88 ms`, `NFR-03` Docker cold start `15.14 s <= 20 s` & health `30.0 ms`, `NFR-04` `15/15` `403` + `0` stack-trace leaks | **ACCEPTED** |
| **Deployment, Rollback & User Docs** | `ORG-05`, `RES-21`, `RES-23`, `RES-24`, `RES-25` | Independent Setup Attempt + `5/5` `SETUP.md` fixes verified, `v0.2.0` ↔ `v1.0.0-rc` Rollback Demo (`0` data loss), [`docs/user-guide.md`](./user-guide.md), [`docs/unresolved-limitations.md`](./unresolved-limitations.md) | **ACCEPTED** |

---

## 2. Simulated Client Feedback Summary

### What Met Expectations
1. **Zero Double-Booking Confidence:** Demonstrating both multi-threaded concurrency tests (`1×201` + `9×409`) and the Controlled Fault Injection proof gave clear confidence that overlapping bookings are prevented deterministically while adjacent slots (e.g., `10:00–11:00` followed by `11:00–12:00`) remain bookable.
2. **Smooth Integration of Mid-Project Changes (`CR-01` & `CR-02`):** Laboratory reservations now pause in `PENDING_APPROVAL` until coordinator approval while study rooms stay instant `CONFIRMED`, and the 15-minute student cancellation cutoff prevents last-minute no-shows without blocking emergency `ADMIN` overrides.
3. **Clear, Actionable Setup & Rollback Operations:** Re-running `docs/SETUP.md` on a fresh Windows machine surfaced real PowerShell usability gaps (`curl.exe`, `;`, future dates, WSL 2 steps), all of which were fixed and re-verified before freeze. The `v0.2.0` rollback proof confirmed existing reservations survive version switches safely.

### Acknowledged Limitations & Deferred Post-`v1.0.0` Backlog
The simulated client reviewed [`docs/unresolved-limitations.md`](./unresolved-limitations.md) (`UL-01`–`UL-08`) and explicitly accepted the following boundaries for `v1.0.0`:
- **Campus SSO / Real Authentication (`UL-01`):** Header-based simulated identity (`X-User-Id` / `X-User-Role`) is accepted for local academic evaluation; campus SSO/JWT integration is deferred to a future production phase.
- **REST-Only Surface (`UL-02`):** API-first delivery documented in `docs/user-guide.md` meets MVP needs; a student/admin web UI is deferred.
- **Versioned Migrations & Automated `COMPLETED` Sweep (`UL-03`, `UL-05`):** Acceptable for `v1.0.0` given schema parity between `v0.2.0` and `v1.0.0`; Flyway migrations and a scheduled completion job are recommended first items for `v1.1.0`.
- **Deferred Functional Features (`UL-06`):** Recurring weekly bookings, email/SMS notifications, booking quotas, and waitlists remain intentionally out of `v1.0.0` scope.

---

## 3. Formal Simulated Sign-Off

> **Decision:** **ACCEPTED FOR `v1.0.0` CODE FREEZE (Simulated Client Sign-Off — `ORG-04`).**  
> All mandatory MVP requirements (`UR-01`–`UR-06`, `SYS-01`–`SYS-12`, `NFR-01`–`NFR-04`) and both approved change requests (`CR-01`, `CR-02`) are verified against automated tests and live PostgreSQL Docker Compose execution, with known boundaries transparently documented in `docs/unresolved-limitations.md`.
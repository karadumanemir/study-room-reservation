# Requirements Elicitation Record #2: Document Analysis & Low-Fidelity Wireframe Walkthrough

| Field | Value |
| :--- | :--- |
| **Document ID** | `ELIC-02` |
| **Project** | Study Room & Laboratory Reservation System (Topic 1) |
| **Elicitation Techniques** | Technique 2A: Document Analysis of Operational Policy & Manual Booking Logs<br>Technique 2B: Low-Fidelity Wireframe & REST Workflow Walkthrough |
| **Date** | 2026-12-22 (Day 2) |
| **Facilitator / Author** | Muhammet Topcu |
| **Participants (Simulated Roles)** | Muhammet Topcu (Requirements Analyst), Simulated Client (*University Library & Academic Laboratory Operations Coordinator*), Simulated End-User Representative (*University Student* perspective) |
| **Related Work Item** | `RES-4` (*Complete requirements elicitation, review, and SRS specifications*) |
| **Companion Elicitation Record** | `docs/elicitation-1-interview.md` (Elicitation #1 — Structured Stakeholder Interview, owned by Samet Küçük) |
| **Baseline References** | `docs/proposal.md`, `docs/stakeholders-and-risks.md`, `docs/api-contract.md`, `docs/SRS.md` |
| **Status** | Draft v1.0 — Ready for Independent Requirement Review |

---

> **Transparency Notice (Simulated Client & Synthetic Artifacts):**  
> This project uses an explicitly identified **Simulated Client** (*University Library & Academic Laboratory Operations Coordinator*) rather than an external organization, as documented in `docs/proposal.md` and `docs/stakeholders-and-risks.md`. The baseline facility policy excerpt, sample spreadsheet log anomalies, departmental memo, and low-fidelity wireframes analyzed below are **synthetic academic artifacts** constructed to model realistic campus study room and laboratory operations. They are not presented as real institutional records. All unresolved rules are logged explicitly as Assumptions (`ASM-XX`) or Open Questions (`OQ-XX`) rather than silently invented.

---

## 1. Objective & Technique Selection Rationale

While Elicitation #1 (`docs/elicitation-1-interview.md`) captures high-level goals and stakeholder expectations through a structured interview, verbal interviews alone frequently miss boundary values, malformed input handling, authorization edge cases, and constraints from indirectly affected stakeholders.

To triangulate and verify requirements before finalizing `docs/SRS.md`, this second elicitation activity combines two complementary techniques:
1. **Document Analysis (Part A):** Inspects synthetic baseline facility policies, manual sign-up sheet failure patterns, and an Academic Department Coordinator memo to uncover implicit business rules, operational exceptions, and future policy change candidates.
2. **Low-Fidelity Wireframe & REST Workflow Walkthrough (Part B):** Walks through three simplified UI/API interaction screens aligned strictly with `docs/api-contract.md` to validate inputs, outputs, HTTP status outcomes (`200`, `201`, `400`, `403`, `404`, `409`), cancellation authority, and room deactivation behavior.

---

## 2. Part A — Document Analysis (Synthetic Operational Artifacts)

### 2.1 Analyzed Baseline Artifacts

#### Artifact A1 — Campus Library & Laboratory Operating Policy *(Simulated Excerpt)*
- **Facility Scope:** Managed spaces are classified into two room types: **Study Rooms** (`STUDY_ROOM`, e.g., `SR-101`) and **Academic Laboratories** (`LABORATORY`, e.g., `LAB-201`), each with a unique room code, name, seating capacity, and operational status (`active` / inactive).
- **Daily Operating Window:** Facilities are open for student bookings from **`08:00` to `20:00`** on a single calendar day. Bookings must start at or after `08:00` and finish at or before `20:00`; overnight bookings spanning midnight are not permitted.
- **Session Duration Bounds:** To balance study utility with fair access during peak periods, each reservation must last **at least `30` minutes** and **at most `120` minutes**, with `endTime > startTime`.
- **Slot Allocation & Turnover:** Overlapping reservations for the same room are strictly forbidden. Back-to-back (**adjacent**) bookings where one ends exactly when the next begins (e.g., `10:00–11:00` followed by `11:00–12:00`) are permitted without mandatory buffer gaps.
- **Maintenance Closures:** Administrators may temporarily mark any room inactive (`active = false`) during equipment maintenance, cleaning, or departmental closures so that no new bookings can be placed for that room.

#### Artifact A2 — Manual Spreadsheet Sign-Up Log Audit *(Simulated Failure Sample)*
Reviewing recurring failure patterns observed in informal paper/spreadsheet booking logs identified five concrete operational defects:

| Sample Failure | Observed Pattern in Manual Process | Operational Impact |
| :--- | :--- | :--- |
| **Log Defect 1** | Student A booked `SR-101` for `10:00–11:00`; Student B later wrote `10:30–11:30` for `SR-101` on a separate row. | Double-booking conflict; students disputed room access at `10:30`. |
| **Log Defect 2** | Two students edited the shared sign-up sheet concurrently for `LAB-201` (`14:00–15:00`) and both believed their booking succeeded. | Race-condition double-booking (`RSK-01`). |
| **Log Defect 3** | A student erased another student's booking entry to claim a peak afternoon slot. | Unauthorized cancellation and loss of trust in the system. |
| **Log Defect 4** | A student crossed out a reservation manually, but staff failed to update the availability board for hours. | Phantom occupancy; unused rooms remained blocked instead of being immediately re-bookable. |
| **Log Defect 5** | Students continued booking `LAB-201` while hardware maintenance was underway because the sheet had no active/inactive enforcement. | Wasted student visits and disrupted lab preparation. |

#### Artifact A3 — Departmental Laboratory Usage Memo *(Indirect Stakeholder: Academic Department Coordinator)*
- **Context:** Although the Academic Department Coordinator does not operate the reservation UI directly, departmental courses depend on predictable laboratory availability.
- **Immediate MVP Need:** Administrators must be able to filter reservations by room, status, or date and deactivate laboratories (`active = false`) cleanly when lab setups or maintenance are scheduled.
- **Potential Future Policy Evolutions (Explicitly Deferred Beyond MVP Baseline `v0.1.0`):**
  - Introducing an administrator approval step (`PENDING_APPROVAL`) and/or daily student booking quota for `LABORATORY` rooms — recorded as candidate **`CR-01`** (aligned with the reserved `PENDING_APPROVAL` value in `ReservationStatus`).
  - Introducing a student cancellation cutoff window before session start to reduce last-minute no-shows — recorded as candidate **`CR-02`**.
- **Scope Guardrail (`RSK-05`):** External calendar sync (Google/Outlook), recurring reservation series, real university SSO, and physical door locks are confirmed out of scope.

---

### 2.2 Document Analysis Findings Summary (`DA-01`–`DA-08`)

| Finding ID | Source Artifact | Elicited Operational Rule / Finding | Contract Reference (`docs/api-contract.md`) | Target Requirement Area |
| :--- | :--- | :--- | :--- | :--- |
| **`DA-01`** | A1 | Room catalog must distinguish `STUDY_ROOM` vs. `LABORATORY` with `code`, `name`, `capacity`, and `active` flag. | `Room`, `RoomType`, `GET /api/rooms` | `UR-01`, `SYS-05` |
| **`DA-02`** | A1 | Every reservation must stay within same-day opening hours (`08:00–20:00`) and duration bounds (`30–120` minutes, `endTime > startTime`). | `POST /api/reservations` → `400 Bad Request` | `UR-02`, `SYS-01`, `SYS-02` |
| **`DA-03`** | A1, A2 | Active reservations for the same room overlap iff `start1 < end2 && start2 < end1`; adjacent slots (`10:00–11:00` and `11:00–12:00`) must be accepted. | `POST /api/reservations` → `201 Created` / `409 Conflict` | `UR-02`, `SYS-06` |
| **`DA-04`** | A2 | Simultaneous competing requests for the same room and overlapping slot must allow at most one persisted booking and reject the other(s). | `POST /api/reservations` → `201 Created` + `409 Conflict` | `UR-06`, `SYS-04`, `NFR-02` |
| **`DA-05`** | A2 | Only the reservation owner (`X-User-Id == reservation.userId`) or an `ADMIN` (`X-User-Role == ADMIN`) may cancel a reservation; non-owners must be blocked. | `DELETE /api/reservations/{id}` → `200 OK` / `403 Forbidden` / `404 Not Found` | `UR-03`, `SYS-09`, `SYS-10`, `NFR-04` |
| **`DA-06`** | A2 | Cancelling a reservation transitions its status to `CANCELLED` and immediately releases the time slot for subsequent availability queries and bookings. | `ReservationStatus.CANCELLED`, `GET /api/rooms/available`, `POST /api/reservations` | `UR-03`, `SYS-11` |
| **`DA-07`** | A1, A2, A3 | Administrators must view/filter reservations (`roomId`, `status`, `date`) and toggle room `active` status; inactive rooms reject new booking attempts. | `GET /api/admin/reservations`, `PATCH /api/admin/rooms/{id}/status`, `POST /api/reservations` → `409 Conflict` | `UR-04`, `UR-05`, `SYS-03` / `SYS-07` *(to be deduplicated in SRS)*, `SYS-08`, `SYS-12`, `NFR-04` |
| **`DA-08`** | A3 | Laboratory approval (`PENDING_APPROVAL`) / daily quota and cancellation cutoffs are real stakeholder needs, but must wait for controlled post-MVP change requests (`CR-01`, `CR-02`). | `ReservationStatus.PENDING_APPROVAL` *(reserved for CR-01)* | `CR-01`, `CR-02` *(Post-MVP)* |

---

## 3. Part B — Low-Fidelity Wireframe & REST Workflow Walkthrough

Although the MVP deliverables focus on a RESTful Spring Boot backend (verified via MockMvc, integration tests, and HTTP clients), walking through low-fidelity UI wireframes with the simulated Student and Administrator roles validates every input parameter, authorization header, state transition, and error outcome defined in `docs/api-contract.md`.

### 3.1 Wireframe W1 — Student Availability Search & Reservation Creation

```text
+------------------------------------------------------------------------+
| CAMPUS ROOM & LAB RESERVATION           Headers: X-User-Id, X-User-Role|
+------------------------------------------------------------------------+
| [1. Search Available Rooms]                                            |
|   Date: [ 2026-12-24 ]   Start: [ 10:00 ]   End: [ 11:00 ]  [ Search ] |
|   --> GET /api/rooms/available?date=2026-12-24&start=10:00&end=11:00   |
|                                                                        |
| [Available Active Rooms]                                               |
|   Code    | Name                 | Type        | Capacity | Action     |
|   SR-101  | Quiet Study Room 101 | STUDY_ROOM  | 6        | [ Book ]   |
|   LAB-201 | Systems Lab 201      | LABORATORY  | 20       | [ Book ]   |
|                                                                        |
|   --> POST /api/reservations                                           |
|       Outcomes: 201 Created | 400 Bad Request | 404 Not Found |        |
|                 409 Conflict (overlap or inactive room)                |
+------------------------------------------------------------------------+
```

**Walkthrough Observations (`WF-01`–`WF-04`):**
- **`WF-01` (Invalid Query Input):** Searching with malformed `date`/`start`/`end` formats or `end <= start` (e.g., `11:00` to `10:00` or `10:00` to `10:00`) must return `400 Bad Request` with a clear diagnostic message rather than an empty `200 OK` list.
- **`WF-02` (Time & Duration Boundaries):** Booking requests outside `08:00–20:00` (e.g., `07:30–08:30` or `19:30–20:30`), shorter than `30` minutes (e.g., `29` min), or longer than `120` minutes (e.g., `121` min) must return `400 Bad Request`. Exact boundaries (`08:00–08:30`, `18:00–20:00`, `30` min, `120` min) must succeed (`201 Created`).
- **`WF-03` (Conflict vs. Adjacent Slot):** Attempting to book `10:30–11:30` when `10:00–11:00` is `CONFIRMED` returns `409 Conflict`. Booking `11:00–12:00` immediately after `10:00–11:00` returns `201 Created`.
- **`WF-04` (Unknown or Inactive Room):** Submitting a `POST /api/reservations` with a non-existent `roomId` returns `404 Not Found`; submitting for an existing room with `active = false` returns `409 Conflict`.

---

### 3.2 Wireframe W2 — Reservation Cancellation & Immediate Slot Release

```text
+------------------------------------------------------------------------+
| CANCEL RESERVATION                      Headers: X-User-Id, X-User-Role|
+------------------------------------------------------------------------+
|   Reservation ID: #42   Room: SR-101   User: student-01                |
|   Slot: 2026-12-24  10:00 - 11:00      Status: CONFIRMED               |
|                                                                        |
|   [ Cancel Reservation ]  --> DELETE /api/reservations/42              |
|                                                                        |
|   Authorization Matrix Check:                                          |
|     - X-User-Role=STUDENT & X-User-Id=student-01  --> 200 OK           |
|     - X-User-Role=ADMIN   & any X-User-Id         --> 200 OK           |
|     - X-User-Role=STUDENT & X-User-Id=student-02  --> 403 Forbidden    |
|     - Non-existent Reservation ID                 --> 404 Not Found    |
|                                                                        |
|   Post-Action Effect: status = CANCELLED; slot immediately appears     |
|   in GET /api/rooms/available and accepts new POST /api/reservations.  |
+------------------------------------------------------------------------+
```

**Walkthrough Observations (`WF-05`–`WF-07`):**
- **`WF-05` (Owner vs. Non-Owner Authorization):** A `STUDENT` must be able to cancel their own reservation (`200 OK`) and must receive `403 Forbidden` when attempting to cancel another student's reservation, leaving the existing booking untouched.
- **`WF-06` (Administrator Override):** An `ADMIN` must be able to cancel any student's active reservation (`200 OK`) to handle emergencies or policy violations.
- **`WF-07` (Audit Preservation & Slot Release):** Cancellation updates `Reservation.status` to `CANCELLED` (preserving the record for administrative visibility rather than hard-deleting it from the database) while immediately freeing the time slot so another student can book the exact same interval (`201 Created`).

---

### 3.3 Wireframe W3 — Administrator Oversight & Room Status Management

```text
+------------------------------------------------------------------------+
| ADMINISTRATOR CONSOLE               Headers: X-User-Id, X-User-Role    |
+------------------------------------------------------------------------+
| [1. Filter All Reservations]                                           |
|   Room ID: [ all ]  Status: [ CONFIRMED ]  Date: [ 2026-12-24 ] [Apply]|
|   --> GET /api/admin/reservations?status=CONFIRMED&date=2026-12-24       |
|   Outcomes: 200 OK (ADMIN) | 403 Forbidden (STUDENT)                   |
|                                                                        |
| [2. Room Operational Status Control]                                   |
|   Room ID: 2 (LAB-201)   Current Status: active = true                 |
|   [ Deactivate Room ] --> PATCH /api/admin/rooms/2/status              |
|                           Body: {"active": false}                      |
|   Outcomes: 200 OK (ADMIN) | 400 Bad Request (missing/invalid body)    |
|             403 Forbidden (STUDENT) | 404 Not Found (unknown room ID)  |
+------------------------------------------------------------------------+
```

**Walkthrough Observations (`WF-08`–`WF-10`):**
- **`WF-08` (Role Enforcement on Admin Endpoints):** Any request with `X-User-Role: STUDENT` to `GET /api/admin/reservations` or `PATCH /api/admin/rooms/{id}/status` must be rejected with `403 Forbidden`.
- **`WF-09` (Optional Filter Combinations):** `GET /api/admin/reservations` must function with zero, one, or multiple optional query parameters (`roomId`, `status`, `date`) so administrators can inspect either the full ledger or targeted slices (including `CANCELLED` records for audit). Unselected optional filters (e.g., `roomId`) should be omitted from the query string rather than sent empty, or blank values must be normalized to `null` to avoid Spring `400` type-conversion errors.
- **`WF-10` (Payload & Existence Validation on Status Toggle):** `PATCH /api/admin/rooms/{id}/status` requires a valid JSON body `{"active": true | false}`. A missing or non-boolean `active` field returns `400 Bad Request`, and a non-existent room ID returns `404 Not Found`.

---

### 3.4 Simulated Stakeholder Walkthrough Reactions

| Stakeholder Perspective | Wireframe Reviewed | Key Feedback Recorded | Action / Decision |
| :--- | :---: | :--- | :--- |
| **University Student** *(Simulated)* | W1, W2 | Clear distinction between `400` (invalid time/duration) and `409` (already booked or room inactive) helps users know whether to adjust time or pick another room. Standardized room code (`SR-101`, `LAB-201`) and capacity visibility (`E2-CAND-02`) aid quick room selection. Also suggested automated email reminders and a color-coded calendar grid (`E2-CAND-01`). | Confirmed `SYS-01`, `SYS-02`, `SYS-05` (`E2-CAND-02`), `SYS-06`, `SYS-03`/`SYS-07`, `SYS-11`; flagged `E2-CAND-01` for rejection as Out of Scope (`docs/proposal.md` §4.2, `RSK-05`). |
| **Library / Lab Administrator** *(Simulated Client)* | W2, W3 | Retaining cancelled bookings with `status = CANCELLED` instead of hard deletion improves audit visibility in `GET /api/admin/reservations`. Wants clarity on what happens if someone cancels an already cancelled booking (`OQ-04`) or when a room with existing future bookings is deactivated (`OQ-03`). | Logged explicitly as `OQ-03` and `OQ-04` for Independent Requirement Review and team alignment. |
| **Academic Department Coordinator** *(Indirect, via Artifact A3)* | W3 | Deactivating a laboratory (`active = false`) covers immediate maintenance needs in MVP; lab approval workflows (`PENDING_APPROVAL`) and cancellation cutoffs should be revisited once MVP is stable. | Deferred cleanly to planned change requests `CR-01` and `CR-02`. |

---

## 4. Consolidated Elicitation-to-Requirement Mapping Seed

This mapping feeds directly into `docs/SRS.md` (`RES-4`) and respects team requirement ownership:

| Elicitation Findings | Candidate User Requirements (Muhammet) | Candidate System Requirements (Emir / Samet / Muhammet) | Candidate NFR / Operational Notes |
| :--- | :--- | :--- | :--- |
| `DA-01`, `WF-01` | `UR-01` (Browse rooms & check active slot availability) | `SYS-05` (Room catalog & active room availability query — Samet) | `NFR-01` (Latency `p95 <= 250 ms`, `0%` unexpected `5xx` — Emir) |
| `DA-02`, `DA-03`, `WF-02`, `WF-03`, `WF-04` | `UR-02` (Book active room within opening hours, duration limits & non-overlapping rules) | `SYS-01` (Opening hours `08:00–20:00`), `SYS-02` (Duration `30–120` min), `SYS-03` (Room existence `404` & active-state `409` precondition — Emir; deduplicate with Samet's `SYS-07` during SRS consolidation); `SYS-06` (Overlap rejection & adjacent acceptance), `SYS-07` (Inactive-room booking guard & `REV-01` policy — Samet) | `NFR-01` (Booking latency `p95 <= 250 ms` — Emir) & consistent `400` / `404` / `409` error responses |
| `DA-05`, `DA-06`, `WF-05`, `WF-06`, `WF-07` | `UR-03` (Authorized cancellation, state protection & immediate slot release) | `SYS-09` (Owner/Admin cancellation auth & non-owner `403`), `SYS-10` (Missing reservation `404` & invalid-state transition check), `SYS-11` (Status → `CANCELLED` & immediate slot release) — Muhammet | `NFR-04` (Access control `403 Forbidden`, `0` stack traces — Emir); feeds Form-Based Spec #2 (`Cancel Reservation`) and Cancellation Decision Table |
| `DA-07`, `WF-08`, `WF-09` | `UR-04` (Administrator reservation listing & optional filtering) | `SYS-08` (Admin filtered reservation view & `403` guard — Samet) | `NFR-04` (Role-based access control `403 Forbidden` via simulated headers — Emir) |
| `DA-07`, `WF-04`, `WF-08`, `WF-10` | `UR-05` (Administrator room activation/deactivation & inactive-room policy) | `SYS-03` / `SYS-07` *(inactive-room booking block; single ID to be locked in SRS consolidation)*; `SYS-12` (Admin room active/inactive toggle & existing-booking preservation per `OQ-03` / `REV-01` — Muhammet) | `NFR-03` (Container startup `<= 20 s` & `GET /actuator/health <= 100 ms` — Emir); `NFR-04` (Admin access control — Emir) |
| `DA-04`, `WF-03` | `UR-06` (Prevent double-booking under simultaneous competing requests) | `SYS-04` (Transactional `PESSIMISTIC_WRITE` concurrency serialization — Emir) | `NFR-02` (`0` overlapping `CONFIRMED` records under concurrent contention — Emir) |

### 4.1 Candidate Items Submitted to Independent Requirement Review (`E2-CAND-XX`)

To ensure direct traceability into Samet Küçük's Day 2 Independent Requirement Review disposition table, two distinct candidate requirements surfaced during Elicitation #2 are logged explicitly below:

| Candidate ID | Source in Elicitation #2 | Candidate Summary | Recommended Disposition | Rationale & Traceability |
| :--- | :--- | :--- | :---: | :--- |
| **`E2-CAND-01`** | Wireframe W1/W2 Walkthrough (Simulated Student feedback) | Send automated email reminders before bookings and display a color-coded weekly calendar grid. | **Rejected (Out of Scope)** | Exceeds the MVP boundary (`docs/proposal.md` §4.2 explicitly defers email/SMS notifications and calendar UI/sync; enforces `RSK-05` scope control). |
| **`E2-CAND-02`** | Artifact A1 Policy (`DA-01`) & Wireframe W1 | Display standardized room code (e.g., `SR-101`, `LAB-201`), room type (`STUDY_ROOM` / `LABORATORY`), and seating capacity in room listings and availability queries. | **Approved** | Directly aligned with `Room` in `docs/api-contract.md` (`GET /api/rooms`, `GET /api/rooms/available`); traces to `UR-01` and `SYS-05` (`RES-4`, implemented in `RES-7`). |

---

## 5. Assumptions & Open Questions

To preserve requirements honesty and avoid silently inventing undocumented rules, all assumptions and unresolved questions uncovered during Elicitation #2 are recorded explicitly below.

### 5.1 Working Assumptions (`ASM-01`–`ASM-05`)

| ID | Assumption | Rationale / Impact | Revisit Checkpoint |
| :--- | :--- | :--- | :--- |
| **`ASM-01`** | All `LocalDateTime` values operate in a single campus local timezone (`Europe/Istanbul`, aligned with `A-01` in `docs/elicitation-1-interview.md`) without timezone offset conversion. | Simplifies opening-hour (`08:00–20:00`) comparison across H2 tests and PostgreSQL Docker runtime. | Day 2 SRS Review |
| **`ASM-02`** | Room catalog and initial test scenarios use synthetic seed data (`SR-101`, `LAB-201`, etc.); no real personal student data is stored. | Meets academic privacy rules and avoids institutional IT dependencies (`docs/proposal.md` §3.3). | Code Freeze (Day 8) |
| **`ASM-03`** | Caller identity and role are supplied via simulated HTTP headers `X-User-Id` and `X-User-Role` (`STUDENT`, `ADMIN`) without real university SSO or token issuance. | Fixed in `docs/api-contract.md` §3. | Fixed for MVP |
| **`ASM-04`** | In the MVP baseline (`v0.1.0`), every valid booking enters `CONFIRMED` directly; `PENDING_APPROVAL` remains inactive until `CR-01`. | Keeps MVP aligned with `docs/api-contract.md` §2 note on `PENDING_APPROVAL`. | Day 5 Change Review (`CR-01`) |
| **`ASM-05`** | `GET /api/rooms/available` excludes both inactive rooms (`active = false`) and rooms with any overlapping active reservation (`CONFIRMED`, and `PENDING_APPROVAL` once activated in `CR-01`). | Prevents students from seeing rooms that cannot be booked for the requested interval. | Day 2 SRS Review |

### 5.2 Open Questions (`OQ-01`–`OQ-06`)

*(Note: `OQ-01`–`OQ-03` share unified numbering with `docs/elicitation-1-interview.md`; `OQ-04`–`OQ-06` record additional technical edge-case questions surfaced during Elicitation #2.)*

| ID | Open Question | Candidate Options | Impacted Artifacts | Status / Resolution |
| :--- | :--- | :--- | :--- | :--- |
| **`OQ-01`** | **Laboratory Approval & Daily Quota (`CR-01` Candidate):** For post-MVP change `CR-01`, should `LABORATORY` bookings require `PENDING_APPROVAL` status, a daily booking quota per student, or both? | Confirm exact trigger, status transition (`PENDING_APPROVAL` → `CONFIRMED` / `CANCELLED`), and error code (`409` vs. `400`) during Day 5 simulated client review. | `docs/change-log.md`, `docs/SRS.md`, `TDD-6` | Open — Day 5 Mid-Project Simulated Client Review |
| **`OQ-02`** | **Cancellation Cutoff Window (`CR-02` Candidate):** For post-MVP change `CR-02`, should students be prevented from cancelling within `N` minutes before `startTime` while `ADMIN` retains override rights? | Confirm exact cutoff threshold and HTTP response code (`409 Conflict` vs. `400 Bad Request`) during Day 5 simulated client review. | `docs/change-log.md`, `docs/SRS.md`, Decision Table, `TDD-6` | Open — Day 5 Mid-Project Simulated Client Review |
| **`OQ-03`** | **Existing Bookings When Deactivating a Room:** When an `ADMIN` sets `active = false` on a room that already has future `CONFIRMED` reservations, what happens to those bookings? | (A) Existing `CONFIRMED` bookings remain intact for manual admin review/cancellation, and only *new* bookings are blocked with `409 Conflict`; or (B) Future bookings are automatically bulk-cancelled. | `SYS-03` / `SYS-07`, `SYS-08`, `SYS-12`, `TDD-4` (`RES-10`) | **Closed via `REV-01` (Option A):** Existing bookings preserved for admin review; new bookings blocked with `409 Conflict` |
| **`OQ-04`** | **Cancelling a Non-Active Reservation:** If `DELETE /api/reservations/{id}` is called on a reservation that is already `CANCELLED` or `COMPLETED`, what should the API return? | (A) Reject as an invalid state transition (`409 Conflict` or `400 Bad Request`); or (B) Treat repeated cancel of `CANCELLED` as idempotent `200 OK` while rejecting `COMPLETED`. | `docs/api-contract.md`, `SYS-10`, `SYS-11`, Form Spec #2, Decision Table, State Diagram, `TDD-5` (`RES-8`) | **Closed via `REV-03` (Option A):** Invalid state transition rejected (`409 Conflict` in SRS consolidation) |
| **`OQ-05`** | **Missing or Malformed Auth Headers:** When `X-User-Id` or `X-User-Role` is omitted, blank, or has an unrecognized role value, which HTTP status should be returned? | (A) `400 Bad Request` for malformed/missing required headers; or (B) `403 Forbidden` uniformly for missing/unauthorized headers (aligned with `NFR-04` on `/api/admin/**`), reserving `400` for malformed values. | `docs/api-contract.md`, `SYS-08`, `SYS-09`, `SYS-12`, `NFR-04`, `GlobalExceptionHandler` | Open — Day 2 SRS Consolidation Sync |
| **`OQ-06`** | **Past Date/Time Booking Guard:** Should `POST /api/reservations` reject reservations whose `startTime` is earlier than the current server timestamp? | (A) Reject past intervals with `400 Bad Request` using an injectable `Clock` for deterministic TDD *(recommended by Emir Karaduman, to be reflected in `SYS-01` & `docs/api-contract.md`)*; or (B) Validate only `08:00–20:00` and `30–120` min in MVP. | `docs/api-contract.md`, `SYS-01`, `SYS-02`, `TDD-1` (`RES-6`) | Open — Day 2 SRS Consolidation Sync |

---

## 6. Decisions & Next Steps

1. **Cross-Check with Elicitation #1:** Reconcile findings `DA-01`–`DA-08`, `WF-01`–`WF-10`, and Open Questions `OQ-01`–`OQ-06` against Samet Küçük's `docs/elicitation-1-interview.md` and `docs/requirement-review-record.md`.
2. **Independent Requirement Review Input:** Submit this elicitation record (including `E2-CAND-01` and `E2-CAND-02`) alongside Elicitation #1 and initial SRS drafts into Samet's Day 2 Independent Requirement Review (`docs/requirement-review-record.md`).
3. **SRS Authoring (`RES-4`):** Use the validated baseline to write `UR-01`–`UR-06`, `SYS-09`–`SYS-12` (with Given–When–Then acceptance criteria), Form-Based Specification #2 (`Cancel Reservation`), and the Cancellation Decision Table in `docs/SRS.md`.

# Software Requirements Specification (SRS)
## Study Room & Laboratory Reservation System

| Field | Value |
| :--- | :--- |
| **Document Status** | Frozen Baseline (`v1.1.2` — Synced with `v1.0.0` Code Freeze; Mermaid 11 & Decision Table count polish) |
| **Target Release Tag** | `v0.1.0` (MVP Baseline) → `v0.2.0` (Post-CR & NFR) → `v1.0.0` (Code Freeze) |
| **Base Commit SHA** | `b98861295ab468c1f53fcd090e2a819d61f8573e` (`v1.0.0` Code Freeze; annotated tag object `8530e10ba048768d9c6bc24ada266a60e1fb96e8`, `2026-12-28`) |
| **Maintainer** | Muhammet Topcu (with contributions from Emir Karaduman & Samet Küçük) |
| **Reference Structure** | Ian Sommerville, *Software Engineering* Chapter 4 (educational adaptation) & ISO/IEC/IEEE 29148:2018 principles |

---

> **Transparency Notice (Simulated Client):**  
> This project uses an explicitly identified **Simulated Client** (*University Library & Academic Laboratory Operations Coordinator*) rather than an external organization, in accordance with the course project guide. All elicitation findings, review records, change approvals (`CR-01`/`CR-02`), and acceptance notes are transparently labeled as simulated.

---

## 1. Introduction

### 1.1 Purpose
This Software Requirements Specification (SRS) defines the validated functional, non-functional, interface, and organizational requirements for the **Study Room & Laboratory Reservation System** (Topic 1). Its intended audience includes:
- The development team (Emir Karaduman, Samet Küçük, Muhammet Topcu) as the single source of truth for Test-Driven Development (`TDD-1`–`TDD-6`), integration/acceptance testing, and UML modeling.
- The **Simulated Client** (*University Library & Academic Laboratory Operations Coordinator*) and Independent Reviewer for validating scope, business rules, and acceptance criteria.
- The course instructor for auditing requirement quality, traceability, and controlled evolution from the MVP baseline (`v0.1.0`) through change requests (`v0.2.0`) to Code Freeze (`v1.0.0`).

### 1.2 Document Conventions
- Mandatory requirements use **shall**; recommendations or deferred possibilities use **should** or **may**.
- Fixed identifier conventions (aligned with `docs/api-contract.md` and `docs/requirement-review-record.md`):
  - `UR-01`–`UR-06`: User Requirements
  - `SYS-01`–`SYS-12`: Functional System Requirements
  - `NFR-01`–`NFR-04`: Measurable Product Non-Functional Requirements
  - `ORG-01`–`ORG-06`: Organizational & Development Process Requirements (`REV-05` / `CAND-10`)
  - `FBS-01`–`FBS-02`: Form-Based Specifications
  - `REV-01`–`REV-06`: Independent Requirement Review Findings & Decisions
  - `OQ-01`–`OQ-06`: Open Questions (tracked transparently rather than silently assumed)
  - `CR-01`–`CR-02`: Controlled Post-MVP Change Requests

### 1.3 References
- `docs/proposal.md` — Project Proposal & Initial Scope/Risks
- `docs/api-contract.md` — Fixed REST API, Package, Entity, Enum & HTTP Status Contract
- `docs/stakeholders-and-risks.md` — Simulated Client Profile, Stakeholder Register & Risk Register
- `docs/kanban-policies.md` — Kanban Workflow Policies, WIP Limits & Definition of Done
- `docs/elicitation-1-interview.md` — Elicitation Technique #1 (Simulated Client Interview, Samet Küçük)
- `docs/elicitation-2-document-analysis.md` — Elicitation Technique #2 (Document Analysis & Wireframe Walkthrough, Muhammet Topcu)
- `docs/requirement-review-record.md` — Day 2 Independent Requirement Review Record (`REV-01`–`REV-06`, Samet Küçük)
- `docs/samet-sys-05-08-and-form-spec-1.md` — Source Specification Draft for `SYS-05`–`SYS-08` & `FBS-01` (Samet Küçük)
- `docs/traceability-matrix.md` — End-to-End Requirement Traceability Matrix *(Day 4)*
- `docs/change-log.md` — Requirements Change Log (`CR-01`, `CR-02`) *(Day 5)*

---

## 2. Scope & System Boundary

### 2.1 Product Perspective & Boundary
The system is a standalone, layered RESTful backend built with **Java 21** and **Spring Boot 4.2.1** (`com.campus.reservation`) backed by Spring Data JPA (H2 in-memory for automated tests; PostgreSQL in Docker Compose runtime).

- **Inside the System Boundary:**
  - Study room and academic laboratory catalog listing and real-time slot availability querying.
  - Same-day reservation creation enforcing opening hours (`08:00–20:00`), non-past start times (`OQ-06`), duration limits (`30–120` minutes), room existence/active-status checks, strict overlap prevention, adjacent-slot allowance, and atomic concurrency control.
  - Role- and ownership-based reservation cancellation (`STUDENT` owner or `ADMIN`) with invalid-state transition protection (`REV-03`), audit retention (`status = CANCELLED`), and immediate slot release.
  - Administrative reservation listing/filtering (`roomId`, `status`, `date`) and room activation/deactivation (`active = true | false`) preserving existing bookings (`REV-01`).
  - Operational health inspection via Spring Boot Actuator (`GET /actuator/health`).
- **Outside the System Boundary:**
  - Real institutional identity/SSO servers (replaced by fixed simulated HTTP headers `X-User-Id` and `X-User-Role`).
  - External email/SMS gateways, third-party calendar providers, and physical room door-lock/card-reader hardware.

### 2.2 Core MVP Capabilities
1. **Room & Laboratory Catalog and Availability Query:** List rooms with standardized metadata (`code`, `name`, `type`, `capacity`, `active`) and query active rooms available for a specified date and time interval.
2. **Reservation Creation & Temporal Validation:** Create same-day future bookings strictly within `08:00–20:00` and `30–120` minutes inclusive.
3. **Overlap Prevention & Concurrency Control:** Reject overlapping active bookings (`start1 < end2 && start2 < end1`) while permitting adjacent back-to-back slots (`10:00–11:00` and `11:00–12:00`), and guarantee zero double-bookings under simultaneous competing requests.
4. **Authorized Cancellation & Immediate Slot Release:** Permit only the booking owner or an administrator to cancel an active reservation, reject invalid state transitions on already `CANCELLED` or `COMPLETED` bookings, and immediately release the slot for subsequent queries and bookings.
5. **Administrator Oversight & Room Lifecycle Control:** Enable administrators to list/filter all reservations (`roomId`, `status`, `date`), cancel any active reservation, and toggle room `active` status while keeping existing bookings intact for administrative review.

### 2.3 Explicitly Deferred Features (Out of Scope)
To guard against scope creep (`RSK-05`, validated in `REV-05`), the following items are explicitly excluded from the MVP:
1. **External Calendar Synchronization & Color-Coded Calendar Grid** (`CAND-11`, `E2-CAND-01`): Two-way Google Calendar / Outlook / iCal sync and rich calendar grid UI views.
2. **Complex Recurring Reservations** (`CAND-12`): Automated weekly/monthly booking series and exception schedules.
3. **Production Identity, Notification & Hardware Integrations** (`E2-CAND-01`, `docs/proposal.md` §4.2): Real university SSO/LDAP authentication, automated email/SMS reminders, and physical card-reader/door-lock integrations.

> **Controlled Post-MVP Watchlist (`CR-01` / `CR-02`):** Laboratory approval workflows activating `ReservationStatus.PENDING_APPROVAL` and/or daily booking quotas (`CAND-13`, `OQ-01`) and student cancellation cutoff windows (`OQ-02`) are intentionally held back from the MVP baseline (`v0.1.0`) and will only be introduced if formally approved at the Day 5 simulated client checkpoint (`docs/change-log.md`).

---

## 3. Stakeholders & User Classes

*(Aligned with `docs/stakeholders-and-risks.md` and `docs/proposal.md`.)*

| Stakeholder Role | Category (Direct / Indirect / Operator) | Goals | Authority & Responsibilities |
| :--- | :--- | :--- | :--- |
| **Library / Lab Administrator** *(Simulated Client)* | Direct User / System Operator (`ADMIN`) | Prevent double-bookings, enforce fair usage policies, oversee/filter all reservations, cancel policy-violating bookings, and deactivate rooms during maintenance or lab preparation. | **High** — Approves MVP scope, business rules, change requests (`CR-01`/`CR-02`), and final acceptance; exercises full admin endpoints (`GET /api/admin/reservations`, `PATCH /api/admin/rooms/{id}/status`, admin cancellation). |
| **University Student** | Direct User / Primary End User (`STUDENT`) | Quickly discover open study rooms/labs with clear codes and capacities, book valid non-overlapping or adjacent slots, and cancel own bookings effortlessly with immediate slot release. | **Low** — Cannot modify institutional rules or other users' bookings; provides workflow feedback (represented via Elicitation #1–#2 and acceptance tests). |
| **Academic Department Coordinator** | Indirectly Affected Stakeholder *(Non-User)* | Relies on conflict-free laboratory availability for departmental coursework and timely laboratory deactivation (`active = false`) during scheduled prep/maintenance. | **Advisory / Policy Input** — Escalates departmental lab constraints and future approval/quota needs (`CR-01`) via the Library / Lab Administrator. |

---

## 4. Glossary

| Term | Definition |
| :--- | :--- |
| **Active Reservation** | A reservation whose `status` currently blocks a room time slot from new bookings. In MVP baseline (`v0.1.0`), only `CONFIRMED` is active; `PENDING_APPROVAL` becomes active if enabled by `CR-01`. `CANCELLED` and `COMPLETED` reservations are non-active and never block slots. |
| **Active / Inactive Room** | Operational flag (`Room.active`). When `true`, the room appears in availability queries and accepts valid bookings. When `false`, the room is hidden from `GET /api/rooms/available` and rejects new bookings (`409 Conflict`), while pre-existing bookings remain stored for admin review (`REV-01`). |
| **Adjacent Interval** | Two reservations for the same room where one ends at the exact timestamp the other begins (e.g., `10:00–11:00` and `11:00–12:00`, i.e., `existing.endTime == requested.startTime` or `existing.startTime == requested.endTime`). Adjacent intervals are explicitly **allowed** (`REV-06`). |
| **Overlapping Interval** | Two time intervals `[start1, end1)` and `[start2, end2)` on the same room that share at least one overlapping moment, defined strictly by `start1 < end2 && start2 < end1`. Overlapping active reservations are **rejected** (`409 Conflict`). |
| **Room / Laboratory** | A reservable campus facility represented by `Room` (`id`, `code`, `name`, `type`, `capacity`, `active`), categorized via `RoomType` as `STUDY_ROOM` (e.g., `SR-101`) or `LABORATORY` (e.g., `LAB-201`). |
| **Simulated Authentication Headers** | Fixed HTTP headers `X-User-Id` (caller identifier, non-blank string up to 64 chars) and `X-User-Role` (`STUDENT` or `ADMIN`) used in place of institutional SSO per `docs/api-contract.md`. |
| **Slot** | A bounded same-day time interval `[startTime, endTime)` for a specific room within `08:00–20:00` (`Europe/Istanbul` campus local time) with duration between `30` and `120` minutes inclusive. |
| **Slot Release** | The immediate effect of transitioning an active reservation to `CANCELLED`, causing its room and interval to reappear in `GET /api/rooms/available` and become bookable again via `POST /api/reservations`. |

---

## 5. User Requirements (`UR-01`–`UR-06`)

> *Owner: Muhammet Topcu (Day 2 — Aligned with `docs/requirement-review-record.md` Section 4 Baseline Allocation)*

| ID | Statement | Classification | Source | Rationale | Priority | Dependencies | Status | Version | Verification Method |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **`UR-01`** | A campus user **shall** be able to browse the room catalog (code, name, room type, capacity, active status) and query which active study rooms and laboratories are available for a specified date and time interval. | User / Functional (Product) | Elicitation #1 (`Q2`, `CAND-01`), Elicitation #2 (`DA-01`, `WF-01`, `E2-CAND-02`), Review (`REV-02`) | Enables students and staff to locate suitable open facilities before attempting to book. | High (MVP) | None | Approved | 1.0 | Unit & MockMvc Tests (`RES-7`), Integration Test #2, Acceptance Test #1, `NFR-01` |
| **`UR-02`** | A campus user **shall** be able to reserve an active study room or laboratory for a valid same-day interval within campus opening hours (`08:00–20:00`) and duration bounds (`30–120` minutes) without overlapping existing active reservations, while being permitted to book adjacent back-to-back slots. | User / Functional (Product / Domain Policy) | Elicitation #1 (`Q1`, `Q3`, `CAND-02`–`04`, `CAND-06`), Elicitation #2 (`DA-02`, `DA-03`, `WF-02`–`04`), Review (`REV-02`, `REV-06`) | Enforces fair campus facility allocation, prevents scheduling conflicts, and avoids wasting turnaround time between consecutive sessions. | High (MVP) | `UR-01` | Approved | 1.0 | TDD Unit Tests (`RES-6`, `RES-7`), Integration Test #1, Acceptance Test #1, `NFR-01` |
| **`UR-03`** | A student **shall** be able to cancel their own active reservation, and an administrator **shall** be able to cancel any active reservation, immediately releasing the time slot for subsequent bookings while blocking unauthorized or invalid-state cancellations. | User / Functional (Product / Authorization) | Elicitation #1 (`Q5`, `CAND-07`), Elicitation #2 (`DA-05`, `DA-06`, `WF-05`–`07`), Review (`REV-03`) | Prevents unauthorized deletion of peers' bookings and eliminates phantom occupancy when plans change. | High (MVP) | `UR-02` | Approved | 1.0 | TDD Unit Tests (`RES-8`), Integration Test #3, Acceptance Test #3, `NFR-04` |
| **`UR-04`** | An administrator **shall** be able to view and filter all campus reservations by room, status, and date while denying access to non-admin users. | User / Functional (Product / Administrative) | Elicitation #1 (`Q6`, `CAND-08`), Elicitation #2 (`DA-07`, `WF-08`, `WF-09`), Review (`REV-01`) | Provides real-time operational oversight and audit visibility across active and cancelled bookings. | Medium-High (MVP) | `UR-02` | Approved | 1.0 | TDD Unit Tests (`RES-10`), Integration Test #2, Acceptance Test #2, `NFR-04` |
| **`UR-05`** | An administrator **shall** be able to deactivate or reactivate any study room or laboratory so inactive rooms cannot accept new bookings while existing reservations remain preserved for administrative review. | User / Functional (Product / Operational) | Elicitation #1 (`Q6`, `CAND-06`, `CAND-08`, `OQ-03`), Elicitation #2 (`DA-07`, `WF-04`, `WF-10`), Review (`REV-01`) | Supports scheduled maintenance and departmental laboratory preparation without accidental bulk loss of existing bookings. | Medium-High (MVP) | `UR-01`, `UR-04` | Approved | 1.0 | TDD Unit Tests (`RES-10`), Integration Test #2, Acceptance Test #2, `NFR-03`, `NFR-04` |
| **`UR-06`** | Campus users submitting simultaneous competing booking requests for the same room and overlapping time slot **shall** never cause a double-booking; at most one request shall succeed and competing requests shall receive a clear conflict error. | User / Functional & Reliability (Product) | Elicitation #1 (`Q4`, `CAND-05`), Elicitation #2 (`DA-04`, `WF-03`) | Eliminates peak-hour race-condition double-bookings observed in manual sign-up sheets (`RSK-01`). | High (MVP) | `UR-02` | Approved | 1.0 | Multi-Threaded TDD (`RES-9`), Integration Test #1, `NFR-02` Verification |

---

## 6. System Requirements (`SYS-01`–`SYS-12`)

### 6.1 Functional System Requirements Summary
- **`SYS-01`–`SYS-04`:** Opening hours, past-time & duration validation, room precondition/persistence on creation & concurrency serialization *(Owner: Emir Karaduman — Consolidated from PR #7 `0e53f2d`)*
- **`SYS-05`–`SYS-08`:** Room catalog, availability queries, strict overlap prevention, inactive-room isolation/preservation policy (`REV-01`) & admin reservation listing *(Owner: Samet Küçük — Consolidated from PR #5 `3055b4a`)*
- **`SYS-09`–`SYS-12`:** Reservation cancellation authorization, existence & invalid-state transition enforcement (`REV-03`), immediate slot release & admin room status toggle endpoint *(Owner: Muhammet Topcu — Consolidated in `RES-4`)*

> **Deduplication Note (`SYS-03` vs. `SYS-07`):** To eliminate duplication identified during PR #6/#7 reviews, **`SYS-03`** (Emir, `TDD-1`) owns the `POST /api/reservations` room existence (`404`), active-status (`409`) precondition, and `CONFIRMED` persistence contract, whereas **`SYS-07`** (Samet, `TDD-3`/`TDD-4`) owns cross-endpoint inactive-room isolation (`GET /api/rooms/available` exclusion + `REV-01` preservation of pre-existing bookings in Admin View).

| ID | Statement | Classification | Source | Rationale | Priority | Dependencies | Status | Version | Verification Method |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **`SYS-01`** | The system **shall** reject any `POST /api/reservations` request whose start time is before `08:00`, whose end time is after `20:00`, that spans multiple calendar days (`startTime.toLocalDate() != endTime.toLocalDate()`), where `endTime <= startTime`, or whose `startTime` is in the past relative to the injectable system `Clock` (`OQ-06`), returning HTTP `400 Bad Request` with a structured `ApiError` payload. | System / Functional (Domain Rule) | `UR-02`, `CAND-02`, `docs/proposal.md` (`CRQ-01`), `docs/api-contract.md`, `OQ-06` | Enforces campus daily operating hours (`Europe/Istanbul`), prevents overnight/past/malformed intervals, and supports deterministic testing via injectable `Clock`. | Must Have (MVP) | `RES-5` | Approved | 1.0 | Automated Unit & MockMvc Tests (`TDD-1` / `RES-6`) |
| **`SYS-02`** | The system **shall** accept `POST /api/reservations` requests only when the duration (`endTime - startTime`) is between `30` and `120` minutes inclusive, rejecting shorter (`< 30` min) or longer (`> 120` min) requests with HTTP `400 Bad Request`. | System / Functional (Domain Rule) | `UR-02`, `CAND-03`, `docs/proposal.md` (`CRQ-01`), `docs/api-contract.md` | Prevents trivial micro-bookings and monopolization of shared study rooms and laboratories during peak hours. | Must Have (MVP) | `SYS-01` | Approved | 1.0 | Automated Unit & MockMvc Tests (`TDD-1` / `RES-6`) |
| **`SYS-03`** | When processing `POST /api/reservations`, the system **shall** verify that the target `roomId` exists (otherwise returning HTTP `404 Not Found`) and is active (`active = true`, otherwise returning HTTP `409 Conflict`), derive `userId` strictly from the `X-User-Id` header (never from request body; missing/blank auth headers rejected with `403 Forbidden` per `OQ-05`), and upon passing all checks persist a `CONFIRMED` reservation with immutable `createdAt`, returning `201 Created`. | System / Functional (Domain Rule & Persistence) | `UR-02`, `CAND-06`, `docs/api-contract.md`, `REV-02`, `OQ-05` | Guarantees referential integrity, blocks booking inactive rooms, prevents user-ID spoofing, and anchors atomic reservation creation. | Must Have (MVP) | `SYS-01`, `SYS-02`, `RES-5` | Approved | 1.0 | Automated Unit & Integration Tests (`TDD-1` / `RES-6`) |
| **`SYS-04`** | Under simultaneous competing reservation requests for the same room and overlapping time intervals, the system **shall** serialize access via transactional pessimistic write locking (`PESSIMISTIC_WRITE` on `RoomRepository.findByIdForUpdate`) so that at most one request succeeds (`201 Created`) and all competing overlapping requests are rejected with HTTP `409 Conflict`. | System / Functional (Concurrency & Integrity) | `UR-06`, `CAND-05`, `docs/proposal.md` (`RSK-01`), `docs/api-contract.md` | Eliminates race-condition double-bookings when multiple students submit competing requests at the exact same moment. | Must Have (MVP) | `SYS-01`, `SYS-02`, `SYS-03`, `SYS-06` | Approved | 1.0 | Multithreaded JUnit 5 Integration Test (`TDD-2` / `RES-9`), `NFR-02` |
| **`SYS-05`** | The system **shall** expose a room catalog endpoint (`GET /api/rooms`) returning each room's `id`, `code` (e.g., `SR-101`, `LAB-201`), `name`, `type` (`STUDY_ROOM` or `LABORATORY`), `capacity`, and `active` flag, and an availability endpoint (`GET /api/rooms/available?date=YYYY-MM-DD&start=HH:mm&end=HH:mm`) returning only **active** rooms (`active = true`) having no overlapping **active** reservations (`CONFIRMED`) in the requested interval (`CANCELLED` ignored). Missing, malformed, or inverted date/time query parameters (`end <= start`) **shall** be rejected with `400 Bad Request`. | System / Functional (Query) | `UR-01`, `CAND-01`, `E2-CAND-02`, `REV-02`, `REV-03` | Allows campus users to identify open, active facilities accurately before booking. | Must Have (MVP) | `RES-5` (`RoomRepository.findByActiveTrue`, `ReservationRepository.findBusyRoomIds`) | Approved | 1.0 | `TDD-3` Unit & MockMvc Tests (`RES-7`), Integration Test #2, `NFR-01` |
| **`SYS-06`** | When processing `POST /api/reservations`, the system **shall** reject the request with `409 Conflict` if any existing active reservation (`CONFIRMED`) for the same `roomId` overlaps the requested interval under the strict half-open formula `existing.startTime < requested.endTime && existing.endTime > requested.startTime`. Adjacent back-to-back intervals (`existing.endTime == requested.startTime` or `existing.startTime == requested.endTime`) **shall** be permitted, and `CANCELLED` reservations **shall** be ignored in overlap detection. | System / Functional (Domain Rule) | `UR-02`, `CAND-04`, Elicitation #1 (`Res-1`), `REV-03`, `REV-06` | Prevents overlapping bookings while maximizing room utilization via allowed back-to-back slots. | Must Have (MVP) | `RES-5` (`ReservationRepository.existsOverlappingReservation`) | Approved | 1.0 | `TDD-3` Parameterized Unit & Repository Tests (`RES-7`) |
| **`SYS-07`** | Across room availability and booking workflows, the system **shall** enforce inactive-room isolation and non-destructive deactivation (`REV-01`): any room with `active = false` **shall** be excluded from `GET /api/rooms/available` (`SYS-05`) and reject new bookings with `409 Conflict` (via `SYS-03`), while deactivating a room **shall not** automatically delete or cancel pre-existing `CONFIRMED` future reservations so administrators retain full inspection and selective cancellation control (`SYS-08`, `SYS-12`). | System / Functional (Operational Policy) | `UR-02`, `UR-05`, `CAND-06`, `OQ-03` (Closed), `REV-01`, `REV-02` | Prevents unintended mass loss of existing bookings during maintenance closures while stopping new bookings immediately. | Must Have (MVP) | `SYS-03`, `SYS-05`, `SYS-12` | Approved | 1.0 | `TDD-3` (`RES-7`), `TDD-4` (`RES-10`), Integration Test #2 |
| **`SYS-08`** | The system **shall** expose `GET /api/admin/reservations` to allow callers with header `X-User-Role: ADMIN` (and non-blank `X-User-Id`) to list all reservations across all rooms (including deactivated rooms) and optionally filter by any combination of `roomId` (`Long`), `status` (`ReservationStatus`), and `date` (`YYYY-MM-DD`, mapped to `[date 00:00:00, date+1 00:00:00)`), ordered chronologically by `startTime` ascending. Unselected optional filters should be omitted or normalized to `null` (`WF-09`). Calls with `X-User-Role: STUDENT` or missing/blank auth headers **shall** return `403 Forbidden` (`OQ-05`, `NFR-04`); malformed `status` enum, `date`, or `X-User-Role` value **shall** return `400 Bad Request`. | System / Functional (Admin Query) | `UR-04`, `CAND-08`, `REV-01`, `WF-09`, `OQ-05` | Gives administrators targeted operational visibility and audit filtering across all campus bookings. | High (MVP) | `RES-5` (`ReservationRepository.findByAdminFilters`) | Approved | 1.0 | `TDD-4` Service & MockMvc Tests (`RES-10`, H2 & PostgreSQL), Integration Test #2, `NFR-04` |
| **`SYS-09`** | When processing `DELETE /api/reservations/{id}`, the system **shall** authorize cancellation only if the request headers satisfy `X-User-Role == ADMIN` (with non-blank `X-User-Id`) or (`X-User-Role == STUDENT` and `X-User-Id` matches `reservation.userId`). Missing/blank `X-User-Id` or `X-User-Role` headers, or any `STUDENT` attempting to cancel another user's reservation, **shall** be rejected with `403 Forbidden` (`ForbiddenException`, per `OQ-05` & `NFR-04`), leaving the reservation unchanged. Malformed/unrecognized `X-User-Role` values or non-numeric `{id}` path variables **shall** be rejected with `400 Bad Request`. | System / Functional (Authorization) | `UR-03`, Elicitation #1 (`Q5`, `CAND-07`), Elicitation #2 (`DA-05`, `WF-05`, `WF-06`, `OQ-05`) | Prevents unauthorized students from tampering with peers' bookings while empowering administrators to intervene when needed. | Must Have (MVP) | `RES-5` (`Reservation`, `UserRole`, `ForbiddenException`) | Approved | 1.0 | `TDD-5` Unit & MockMvc Tests (`RES-8`), Integration Test #3, `NFR-04` |
| **`SYS-10`** | When processing `DELETE /api/reservations/{id}`, the system **shall** verify reservation existence and lifecycle eligibility. If no reservation exists with `{id}`, the system **shall** return `404 Not Found` (`ResourceNotFoundException`). If the reservation exists and the caller is authorized (`SYS-09`), but `reservation.status` is already `CANCELLED` or `COMPLETED`, the system **shall** reject the request as an invalid state transition with `409 Conflict` (`ConflictException`, per `REV-03`). | System / Functional (State Integrity) | `UR-03`, Elicitation #1 (`CAND-07`), Elicitation #2 (`OQ-04`), Review (`REV-03`) | Ensures deterministic lifecycle transitions and prevents silent no-op or illegal re-cancellation of completed/cancelled bookings. | Must Have (MVP) | `SYS-09`, `RES-5` (`ResourceNotFoundException`, `ConflictException`) | Approved | 1.0 | `TDD-5` Unit & MockMvc Tests (`RES-8`), State Diagram Verification |
| **`SYS-11`** | Upon an authorized, valid-state cancellation via `DELETE /api/reservations/{id}`, the system **shall** transition `reservation.status` from `CONFIRMED` to `CANCELLED` (retaining the persisted row in `reservations` for audit rather than hard-deleting it), return `200 OK` with the updated reservation representation (`id`, `roomId`, `userId`, `startTime`, `endTime`, `status = CANCELLED`, `createdAt`), and immediately release the time interval `[startTime, endTime)` so the room appears in `GET /api/rooms/available` and accepts new `POST /api/reservations` requests for the same slot. | System / Functional (Domain Rule) | `UR-03`, Elicitation #1 (`Q5`, `CAND-07`), Elicitation #2 (`DA-06`, `WF-07`), Review (`REV-03`) | Guarantees immediate slot turnover while preserving cancellation history for administrative oversight (`GET /api/admin/reservations`). | Must Have (MVP) | `SYS-05`, `SYS-06`, `SYS-09`, `SYS-10` | Approved | 1.0 | `TDD-5` Unit & MockMvc Tests (`RES-8`), Integration Test #3, Acceptance Test #3 |
| **`SYS-12`** | The system **shall** expose `PATCH /api/admin/rooms/{id}/status` accepting JSON body `{"active": true | false}` exclusively to callers with `X-User-Role: ADMIN` (and non-blank `X-User-Id`). Non-admin callers (`STUDENT`) or missing/blank auth headers **shall** receive `403 Forbidden` (`OQ-05`, `NFR-04`); missing, null, or non-boolean `active` payloads or unrecognized `X-User-Role` values **shall** return `400 Bad Request`; a non-existent room `{id}` **shall** return `404 Not Found`. On valid update, the system **shall** persist `Room.active` and return `200 OK` with the updated `Room` representation, enforcing `REV-01` (`SYS-07`). | System / Functional (Admin Control) | `UR-05`, Elicitation #1 (`Q6`, `CAND-08`, `OQ-03`), Elicitation #2 (`DA-07`, `WF-08`, `WF-10`), Review (`REV-01`) | Supports maintenance and lab preparation closures safely without risking unintended bulk deletion of existing reservations. | High (MVP) | `SYS-05`, `SYS-07`, `SYS-08`, `RES-5` (`RoomRepository`) | Approved | 1.0 | `TDD-4` Unit & MockMvc Tests (`RES-10`), Integration Test #2, Acceptance Test #2, `NFR-04` |

---

#### Acceptance Criteria (Given–When–Then), Boundaries & Error Outcomes

##### `SYS-01` — Opening Hours, Same-Day, Past-Time & Time Order Validation *(Owner: Emir Karaduman)*
- **Boundary values:** Valid lower bound `08:00` (accepted), invalid `07:59` (rejected); valid upper bound `20:00` (accepted), invalid `20:01` (rejected); cross-day booking (e.g., `2026-12-24 19:30` to `2026-12-25 08:30`, rejected); `startTime == endTime` or `endTime < startTime` (rejected); `startTime < LocalDateTime.now(clock)` (rejected per `OQ-06`).
1. **Given** an active room `SR-101` exists and the injected `Clock` is before `2026-12-24 08:00`, **When** a student submits `POST /api/reservations` for `2026-12-24 08:00–09:00` or `2026-12-24 19:00–20:00`, **Then** the request passes opening-hours validation and returns `201 Created` (assuming no overlap).
2. **Given** an active room `SR-101` exists, **When** a student submits `POST /api/reservations` for `07:30–08:30`, `19:30–20:30`, a cross-day interval, `14:00–13:00`, or an interval whose `startTime` is earlier than `LocalDateTime.now(clock)`, **Then** the system returns `400 Bad Request` with a structured `ApiError` JSON body and persists no record.

##### `SYS-02` — Booking Duration Limits (`30–120` Minutes) *(Owner: Emir Karaduman)*
- **Boundary values:** `29` min (rejected), `30` min (accepted), `120` min (accepted), `121` min (rejected).
1. **Given** an active room `SR-101` exists within `08:00–20:00`, **When** a student requests `10:00–10:30` (`30` min) or `10:00–12:00` (`120` min), **Then** the request passes duration validation and returns `201 Created` (assuming no overlap).
2. **Given** an active room `SR-101` exists within `08:00–20:00`, **When** a student requests `10:00–10:29` (`29` min) or `10:00–12:01` (`121` min), **Then** the system returns `400 Bad Request` (`ApiError`) and persists no record.

##### `SYS-03` — Room Existence, Active-Status Precondition & Creation Persistence *(Owner: Emir Karaduman)*
- **Error outcomes:** Missing/blank `X-User-Id` or `X-User-Role` → `403 Forbidden` (`OQ-05`); missing `roomId` → `404 Not Found`; existing room with `active = false` → `409 Conflict`.
1. **Given** no room exists with `id = 999`, **When** a student submits a valid booking request for `roomId = 999`, **Then** the system returns `404 Not Found` and persists no record.
2. **Given** room `LAB-201` exists with `active = false`, **When** a student submits a valid booking request for `LAB-201`, **Then** the system returns `409 Conflict` indicating the room is inactive and persists no record.
3. **Given** active room `SR-101` is free for `10:00–11:00`, **When** `student-01` sends `POST /api/reservations` with valid headers `X-User-Id: student-01`, `X-User-Role: STUDENT`, **Then** the system persists a new row with `userId = "student-01"`, `status = CONFIRMED`, non-null `createdAt`, and returns `201 Created`.

##### `SYS-04` — Concurrent Reservation Serialization *(Owner: Emir Karaduman)*
- **Error outcome:** Exactly one winning thread receives `201 Created`; all losing threads targeting overlapping intervals receive `409 Conflict`.
1. **Given** an active room `SR-101` has no reservations on `2026-12-24`, **When** two or more concurrent requests are submitted simultaneously for `SR-101` from `10:00` to `11:00`, **Then** database row locking (`RoomRepository.findByIdForUpdate` with `PESSIMISTIC_WRITE`) serializes the transactions so exactly one `CONFIRMED` reservation is persisted (`201 Created`) and all competing requests fail cleanly with `409 Conflict`.

##### `SYS-05` — Room Catalog & Active Room Availability Query *(Owner: Samet Küçük)*
1. **Given** `SR-101` (`active = true`) has a `CONFIRMED` reservation for `2026-12-24 10:00–11:00`, `SR-102` (`active = true`) is free, and `LAB-201` (`active = false`) has no bookings, **When** a client calls `GET /api/rooms/available?date=2026-12-24&start=10:30&end=11:30`, **Then** the system returns `200 OK` containing only `SR-102`.
2. **Given** `SR-101` (`active = true`) has a `CANCELLED` reservation for `2026-12-24 14:00–15:00`, **When** a client queries `date=2026-12-24&start=14:00&end=15:00`, **Then** the system returns `200 OK` including `SR-101`.
3. **Given** `SR-101` (`active = true`) has a `CONFIRMED` reservation for `2026-12-24 10:00–11:00`, **When** a client queries `date=2026-12-24&start=11:00&end=12:00`, **Then** the system returns `200 OK` including `SR-101` (adjacent slot allowed).
4. **Given** a client passes an invalid format (e.g., `date=24-12-2026`) or `end <= start` (e.g., `start=11:00&end=10:00` or `start=10:00&end=10:00`), **When** calling `GET /api/rooms/available`, **Then** the system returns `400 Bad Request` with an `ApiError` JSON body.

##### `SYS-06` — Strict Half-Open Interval Overlap Rejection *(Owner: Samet Küçük)*
1. **Given** `SR-101` has a `CONFIRMED` reservation `10:00–11:00`, **When** a student requests `10:30–11:30`, `09:30–10:30`, `10:00–11:00`, or `09:30–11:30` for `SR-101` on the same date, **Then** the system rejects each with `409 Conflict` and creates no new row.
2. **Given** `SR-101` has a `CONFIRMED` reservation `10:00–11:00`, **When** a student requests `11:00–12:00` or `09:00–10:00` for `SR-101` on the same date, **Then** the system returns `201 Created`.
3. **Given** `SR-101` has a `CANCELLED` reservation `10:00–11:00`, **When** a student requests `10:00–11:00` for `SR-101` on the same date, **Then** the system returns `201 Created`.
4. **Given** `SR-101` has a `CONFIRMED` reservation `10:00–11:00`, **When** a student requests `10:00–11:00` for a different active room `SR-102`, **Then** the system returns `201 Created`.

##### `SYS-07` — Inactive-Room Isolation & Existing-Booking Preservation Policy (`REV-01`) *(Owner: Samet Küçük)*
1. **Given** room `SR-101` (`active = true`) already has a `CONFIRMED` future reservation `#20`, **When** an `ADMIN` sets `SR-101` to `active = false` via `SYS-12`, **Then** `SR-101` is immediately omitted from `GET /api/rooms/available`, new `POST /api/reservations` requests for `SR-101` return `409 Conflict` (`SYS-03`), AND pre-existing reservation `#20` remains `CONFIRMED` and visible in `GET /api/admin/reservations`.
2. **Given** room `LAB-201` (`active = false`) is later reactivated (`active = true`), **When** a student queries `GET /api/rooms/available` and books an open slot, **Then** `LAB-201` appears in availability results and accepts valid bookings (`201 Created`) while respecting any preserved existing bookings.

##### `SYS-08` — Administrative Reservation Listing & Optional Filtering *(Owner: Samet Küçük)*
1. **Given** reservations exist across multiple rooms, dates, and statuses (`CONFIRMED`, `CANCELLED`), **When** an `ADMIN` calls `GET /api/admin/reservations` with no query parameters, **Then** the system returns `200 OK` with all reservations ordered by `startTime` ascending.
2. **Given** matching reservations exist, **When** an `ADMIN` calls `GET /api/admin/reservations?roomId=1&status=CONFIRMED&date=2026-12-24` (or supplies only a subset such as `?status=CANCELLED`, omitting unselected parameters per `WF-09`), **Then** the system returns `200 OK` with only reservations matching all supplied filters.
3. **Given** a request arrives with `X-User-Role: STUDENT` or missing/blank `X-User-Id`/`X-User-Role` headers, **When** calling `GET /api/admin/reservations`, **Then** the system returns `403 Forbidden` (`NFR-04`).
4. **Given** a request supplies an invalid enum value for `status` or `X-User-Role`, or a malformed `date`, **When** calling `GET /api/admin/reservations`, **Then** the system returns `400 Bad Request` (`ApiError`).

##### `SYS-09` — Reservation Cancellation Authorization *(Owner: Muhammet Topcu)*
1. **Given** reservation `#10` exists with `userId = "student-01"` and `status = CONFIRMED`, **When** a client sends `DELETE /api/reservations/10` with headers `X-User-Id: student-01` and `X-User-Role: STUDENT`, **Then** the request is authorized and returns `200 OK` with `status = CANCELLED`.
2. **Given** reservation `#10` exists with `userId = "student-01"` and `status = CONFIRMED`, **When** an administrator sends `DELETE /api/reservations/10` with headers `X-User-Id: admin-01` and `X-User-Role: ADMIN`, **Then** the request is authorized (admin override) and returns `200 OK` with `status = CANCELLED`.
3. **Given** reservation `#10` exists with `userId = "student-01"` and `status = CONFIRMED`, **When** another student sends `DELETE /api/reservations/10` with `X-User-Id: student-02` and `X-User-Role: STUDENT`, OR a caller omits/leaves blank `X-User-Id` or `X-User-Role`, **Then** the system returns `403 Forbidden` (`ApiError`, `NFR-04`), and reservation `#10` remains `CONFIRMED` in the database.
4. **Given** a client sends `DELETE /api/reservations/10` with an unrecognized role value (e.g., `X-User-Role: GUEST`) or a non-numeric path ID (e.g., `/api/reservations/abc`), **When** processed, **Then** the system returns `400 Bad Request` (`ApiError`) and modifies no data.

##### `SYS-10` — Cancellation Existence & Valid State Transition Enforcement (`REV-03`) *(Owner: Muhammet Topcu)*
1. **Given** no reservation exists with `id = 9999`, **When** an authenticated `STUDENT` or `ADMIN` sends `DELETE /api/reservations/9999`, **Then** the system returns `404 Not Found` (`ApiError`).
2. **Given** reservation `#11` exists with `userId = "student-01"` and `status = CANCELLED`, **When** `student-01` (`STUDENT`) or `admin-01` (`ADMIN`) sends `DELETE /api/reservations/11`, **Then** the system rejects the invalid state transition with `409 Conflict` (`ApiError`) and leaves the record unchanged.
3. **Given** reservation `#12` exists with `userId = "student-01"` and `status = COMPLETED`, **When** `student-01` (`STUDENT`) or `admin-01` (`ADMIN`) sends `DELETE /api/reservations/12`, **Then** the system rejects the invalid state transition with `409 Conflict` (`ApiError`) and leaves `status = COMPLETED` unchanged.
4. **Given** reservation `#11` exists with `userId = "student-01"` and `status = CANCELLED`, **When** unauthorized `student-02` (`STUDENT`) sends `DELETE /api/reservations/11`, **Then** the authorization check precedes the state check and returns `403 Forbidden` (preventing unauthorized state probing).

##### `SYS-11` — Soft Cancellation Persistence & Immediate Slot Release *(Owner: Muhammet Topcu)*
1. **Given** active room `SR-101` has a `CONFIRMED` reservation `#15` by `student-01` for `2026-12-24 10:00–11:00`, **When** `student-01` cancels `#15` via `DELETE /api/reservations/15`, **Then** the response is `200 OK` with JSON containing `id = 15`, `roomId`, `userId = "student-01"`, `startTime`, `endTime`, `status = "CANCELLED"`, and `createdAt`, and row `#15` still exists in `reservations` with `status = CANCELLED` (visible in `GET /api/admin/reservations?status=CANCELLED`).
2. **Given** reservation `#15` (`SR-101`, `2026-12-24 10:00–11:00`) has just been transitioned to `CANCELLED`, **When** any client calls `GET /api/rooms/available?date=2026-12-24&start=10:00&end=11:00`, **Then** `SR-101` immediately appears in the `200 OK` available room list.
3. **Given** reservation `#15` (`SR-101`, `2026-12-24 10:00–11:00`) has been `CANCELLED`, **When** `student-02` submits `POST /api/reservations` for `SR-101` on `2026-12-24 10:00–11:00`, **Then** the system accepts the booking with `201 Created` and persists a new `CONFIRMED` reservation for `student-02`.

##### `SYS-12` — Administrator Room Activation/Deactivation Endpoint (`REV-01`) *(Owner: Muhammet Topcu)*
1. **Given** room `LAB-201` (`id = 2`, `active = true`) exists and has a future `CONFIRMED` reservation `#20`, **When** an `ADMIN` sends `PATCH /api/admin/rooms/2/status` with body `{"active": false}`, **Then** the system returns `200 OK` with `LAB-201` showing `active = false`, enforces `SYS-07` (`LAB-201` excluded from availability & new bookings rejected with `409 Conflict`), AND preserves reservation `#20` untouched in `GET /api/admin/reservations`.
2. **Given** room `LAB-201` (`id = 2`, `active = false`) exists, **When** an `ADMIN` sends `PATCH /api/admin/rooms/2/status` with body `{"active": true}`, **Then** the system returns `200 OK` with `active = true`, restoring booking eligibility.
3. **Given** a caller supplies `X-User-Role: STUDENT` or omits/leaves blank `X-User-Id` or `X-User-Role`, **When** calling `PATCH /api/admin/rooms/2/status` with `{"active": false}`, **Then** the system returns `403 Forbidden` (`NFR-04`) and leaves `Room.active` unchanged.
4. **Given** an `ADMIN` calls `PATCH /api/admin/rooms/2/status` with an empty body `{}`, `{"active": null}`, or malformed JSON (e.g., `{"active": "yes"}`), **When** validated, **Then** the system returns `400 Bad Request` (`ApiError`).
5. **Given** no room exists with `id = 999`, **When** an `ADMIN` calls `PATCH /api/admin/rooms/999/status` with `{"active": false}`, **Then** the system returns `404 Not Found` (`ApiError`).

---

### 6.2 Form-Based Specifications

#### Form-Based Specification #1: `Create Reservation` (`FBS-01`) *(Owner: Samet Küçük — Day 2)*

| Field | Specification |
| :--- | :--- |
| **Function** | `FBS-01` — `Create Reservation` (`POST /api/reservations`) |
| **Description** | Allows a campus user (`STUDENT` or `ADMIN`) to reserve an active study room or laboratory for a single same-day future time interval while enforcing operating hours, duration limits, room availability, overlap rules, and atomic concurrency control. |
| **Related Requirements** | `UR-02`, `UR-06`, `SYS-01`, `SYS-02`, `SYS-03`, `SYS-04`, `SYS-06`, `SYS-07`, `NFR-01`, `NFR-02` (`RES-6`, `RES-7`, `RES-9`) |
| **Inputs** | **Headers:** `X-User-Id` (required, non-blank string, max 64 chars); `X-User-Role` (required, `STUDENT` or `ADMIN`).<br>**Body (JSON):** `roomId` (required, positive `Long`); `startTime` (required, ISO-8601 `YYYY-MM-DDTHH:mm`); `endTime` (required, ISO-8601 `YYYY-MM-DDTHH:mm`).<br>**Domain Constraints:** Same calendar date (`startTime.toLocalDate().equals(endTime.toLocalDate())`); `startTime >= LocalDateTime.now(clock)` (`OQ-06`); `startTime >= 08:00` and `endTime <= 20:00` (`A-01`, `Europe/Istanbul`); `endTime > startTime`; duration `>= 30` min and `<= 120` min. |
| **Source** | Authenticated REST client supplying `X-User-Id` and `X-User-Role` (`STUDENT` or `ADMIN`) HTTP headers and JSON request body. *(Note: `userId` is always taken from `X-User-Id`, never trusted from request body.)* |
| **Outputs** | **Success (`201 Created`):** Persisted reservation DTO: `id`, `roomId`, `userId`, `startTime`, `endTime`, `status` (`CONFIRMED` in MVP baseline; `PENDING_APPROVAL` dormant until `CR-01`), and `createdAt`.<br>**Errors:** Frozen `ApiError` JSON (`timestamp`, `status`, `error`, `message`, `path`):<br>- **`400 Bad Request`:** Missing/malformed JSON, unrecognized `X-User-Role` value, `endTime <= startTime`, past `startTime` (`OQ-06`), cross-day booking, outside `08:00–20:00`, or duration `< 30` min or `> 120` min.<br>- **`403 Forbidden`:** Missing or blank `X-User-Id` or `X-User-Role` header (`OQ-05`, `NFR-04`).<br>- **`404 Not Found`:** No `Room` exists with the given `roomId`.<br>- **`409 Conflict`:** Room exists with `active = false`, OR an overlapping active reservation exists (including when lost in a concurrent race). |
| **Destination** | Calling REST client (response payload) and persistent `reservations` relational table via `ReservationRepository` (H2 in tests / PostgreSQL in Docker). |
| **Action / Business Rules** | 1. Validate caller identity headers (`403` if missing/blank; `400` if unrecognized role) and JSON payload syntax/non-null fields (`400` on failure).<br>2. Validate temporal rules (`SYS-01`, `SYS-02`): same calendar day, non-past `startTime` via injectable `Clock`, `startTime >= 08:00`, `endTime <= 20:00`, `endTime > startTime`, and `30 <= duration <= 120` minutes (`400` on failure).<br>3. Inside a `@Transactional` boundary, acquire a row-level pessimistic write lock via `RoomRepository.findByIdForUpdate(roomId)` (`SYS-04`).<br>4. Verify room exists (`404` otherwise) and `room.isActive() == true` (`409` otherwise) (`SYS-03`, `SYS-07`).<br>5. Check overlapping active reservations via `ReservationRepository.existsOverlappingReservation(roomId, startTime, endTime, activeStatuses)` using strict `<` / `>` boundaries (`SYS-06`; `409` if overlap exists).<br>6. Persist new `Reservation` with `userId = X-User-Id` and `status = CONFIRMED`, commit transaction, and return `201 Created`. |
| **Preconditions** | 1. Service and persistence layer (H2 in tests / PostgreSQL in Docker) are running.<br>2. Client provides valid `X-User-Id` and `X-User-Role` headers.<br>3. For success, the target `Room` exists with `active = true` and has no overlapping active reservation. |
| **Postconditions** | **On `201 Created`:** Exactly one new row is committed to `reservations` with `status = CONFIRMED` and `created_at` set.<br>**On `4xx` Failure:** Zero rows are inserted; database state remains unchanged (transaction rolled back). |
| **Side Effects / Error Outcomes** | The booked room no longer appears in `GET /api/rooms/available` for any interval overlapping `[startTime, endTime)`. Under simultaneous requests targeting the same `roomId`, `RoomRepository.findByIdForUpdate` (`PESSIMISTIC_WRITE`) serializes access inside a single `@Transactional` boundary so exactly one request commits (`201 Created`) and competing requests receive `409 Conflict`. |

##### Normal Flow (`201 Created`)
1. Client sends `POST /api/reservations` with valid `X-User-Id`, `X-User-Role`, and JSON body (`roomId`, `startTime`, `endTime`).
2. System validates identity headers, payload syntax, and non-null fields.
3. System validates temporal rules (`SYS-01`, `SYS-02`): same calendar day, non-past `startTime`, `startTime >= 08:00`, `endTime <= 20:00`, `endTime > startTime`, and `30 <= duration <= 120` minutes.
4. Within a database transaction, system acquires a pessimistic write lock on the target room via `RoomRepository.findByIdForUpdate(roomId)`.
5. System verifies the room exists (`404` otherwise) and is `active = true` (`409` otherwise) (`SYS-03`, `SYS-07`).
6. System checks for overlapping active reservations via `ReservationRepository.existsOverlappingReservation(roomId, startTime, endTime, activeStatuses)` using strict `<` / `>` boundaries (`SYS-06`).
7. Finding no overlap, system persists a new `Reservation` with `userId = X-User-Id`, `status = CONFIRMED`, and commits the transaction.
8. System returns `201 Created` with the created reservation payload.

##### Alternative & Error Flows
- **A1 — Invalid Time Window, Past Start or Duration (`400 Bad Request`):** Step 3 fails for `07:59–09:00`, `19:00–20:01`, `23:30–00:30` (cross-day), past `startTime` (`OQ-06`), `10:00–10:29` (29 min), `10:00–12:01` (121 min), or `11:00–10:00` (`end <= start`). No lock is acquired and no record is saved.
- **A2 — Missing/Blank Auth Headers (`403 Forbidden`):** Step 2 rejects omitted or blank `X-User-Id` / `X-User-Role` (`OQ-05`, `NFR-04`).
- **A3 — Non-Existent Room (`404 Not Found`):** Step 5 finds no row for `roomId`. Transaction ends cleanly with `ResourceNotFoundException` mapped to `404`.
- **A4 — Inactive Room (`409 Conflict`):** Step 5 finds `room.isActive() == false`. Transaction rolls back with `ConflictException` mapped to `409`.
- **A5 — Overlapping Reservation (`409 Conflict`):** Step 6 returns `true`. Transaction rolls back with `ConflictException` mapped to `409`.
- **A6 — Concurrent Race Condition (`1 x 201`, `N-1 x 409`):** Two or more threads call Step 4 simultaneously for the same `roomId` and overlapping slot. Thread 1 acquires `PESSIMISTIC_WRITE`, passes Step 6, inserts, and commits (`201`). Thread 2 waits until Thread 1 releases the lock, re-runs Step 6, observes Thread 1's committed row, and returns `409 Conflict` (`SYS-04`, `TDD-2`).

##### Quick Boundary Reference Table (for Day 3 `TDD-1` / `TDD-3`)

| Case | Interval / Input | Expected Status | Rule Verified |
| :--- | :--- | :---: | :--- |
| Opening lower bound | `08:00–08:30` (30 min, future) | `201 Created` | `SYS-01`, `SYS-02` |
| Closing upper bound | `18:00–20:00` (120 min, future) | `201 Created` | `SYS-01`, `SYS-02` |
| Just before open | `07:59–08:30` | `400 Bad Request` | `SYS-01` |
| Just after close | `19:30–20:01` | `400 Bad Request` | `SYS-01` |
| Past start timestamp | `startTime < now(clock)` | `400 Bad Request` | `SYS-01` (`OQ-06`) |
| Just under min duration | `10:00–10:29` (29 min) | `400 Bad Request` | `SYS-02` |
| Just over max duration | `10:00–12:01` (121 min) | `400 Bad Request` | `SYS-02` |
| Adjacent after existing `10:00–11:00` | `11:00–12:00` | `201 Created` | `SYS-06` (`REV-06`) |
| Overlapping existing `10:00–11:00` | `10:30–11:30` | `409 Conflict` | `SYS-06` (`REV-06`) |
| Inactive room (`active = false`) | Valid `10:00–11:00` | `409 Conflict` | `SYS-03`, `SYS-07` (`REV-01`) |
| Missing room (`id = 999`) | Valid `10:00–11:00` | `404 Not Found` | `SYS-03` (`REV-02`) |

---

#### Form-Based Specification #2: `Cancel Reservation` (`FBS-02`) *(Owner: Muhammet Topcu — Day 2)*

| Field | Specification |
| :--- | :--- |
| **Function** | `FBS-02` — `Cancel Reservation` (`DELETE /api/reservations/{id}`) |
| **Description** | Enables the reservation owner (`STUDENT`) or an `ADMIN` to cancel an active (`CONFIRMED`) reservation by its unique ID, transitioning its status to `CANCELLED`, preserving the row for administrative audit, and immediately releasing the room time slot for subsequent availability searches and bookings. |
| **Related Requirements** | `UR-03`, `SYS-09`, `SYS-10`, `SYS-11`, `NFR-04`, `REV-03` (`RES-8` / `TDD-5`) |
| **Inputs** | **Path Variable:** `id` (`Long`, positive numeric reservation ID).<br>**Headers:** `X-User-Id` (required, non-blank string, max 64 chars); `X-User-Role` (required, `UserRole` enum: `STUDENT` or `ADMIN`).<br>**Request Body:** None. |
| **Source** | Authenticated REST client acting on behalf of a `University Student` (`STUDENT`) or `Library / Lab Administrator` (`ADMIN`). |
| **Outputs** | **Success (`200 OK`):** JSON representation of the updated reservation (`id`, `roomId`, `userId`, `startTime`, `endTime`, `status = "CANCELLED"`, `createdAt`).<br>**Errors:** Frozen `ApiError` JSON (`timestamp`, `status`, `error`, `message`, `path`):<br>- **`400 Bad Request`:** Unrecognized/malformed `X-User-Role` value or non-numeric `{id}` path variable.<br>- **`403 Forbidden`:** Missing/blank `X-User-Id` or `X-User-Role` header (`OQ-05`, `NFR-04`), OR caller has `X-User-Role: STUDENT` and `X-User-Id` does not match `reservation.userId`.<br>- **`404 Not Found`:** No `Reservation` record matches `{id}`.<br>- **`409 Conflict` (`REV-03`):** Reservation exists and caller is authorized, but `reservation.status` is already `CANCELLED` or `COMPLETED` (invalid state transition). *(Note: `docs/api-contract.md` §4 `DELETE` line to be synced with `409 Conflict`.)* |
| **Destination** | Calling REST client (response payload) and persistent `reservations` relational table via `ReservationRepository` (H2 in tests / PostgreSQL in Docker). |
| **Action / Business Rules** | 1. Validate path ID syntax and identity headers: reject non-numeric `{id}` or unrecognized `X-User-Role` with `400 Bad Request`; reject missing/blank `X-User-Id` or `X-User-Role` with `403 Forbidden` (`OQ-05`, `NFR-04`).<br>2. Execute inside a `@Transactional` service boundary: look up reservation via `ReservationRepository.findById(id)`; if absent, throw `ResourceNotFoundException` (`404 Not Found`).<br>3. Check cancellation authority: permit iff `role == UserRole.ADMIN` OR `reservation.getUserId().equals(callerUserId)`; otherwise throw `ForbiddenException` (`403 Forbidden`).<br>4. Validate lifecycle transition (`REV-03`): permit cancellation only when `reservation.getStatus() == ReservationStatus.CONFIRMED` *(and `PENDING_APPROVAL` once activated by `CR-01`)*. If `status` is `CANCELLED` or `COMPLETED`, throw `ConflictException` (`409 Conflict`).<br>5. Set `reservation.setStatus(ReservationStatus.CANCELLED)`, save via `ReservationRepository.save(reservation)`, and return `200 OK` with the updated DTO. |
| **Preconditions** | 1. Backend service and database (`reservations` table) are operational.<br>2. Client supplies valid `X-User-Id` and `X-User-Role` headers.<br>3. For success, a `Reservation` with `id` exists, caller is owner or `ADMIN`, and `status == CONFIRMED`. |
| **Postconditions** | **On `200 OK`:** Exactly one existing row in `reservations` has its `status` updated to `CANCELLED`; `id`, `roomId`, `userId`, `startTime`, `endTime`, and `createdAt` remain immutable.<br>**On `4xx` Failure:** Database state remains completely unchanged. |
| **Side Effects / Error Outcomes** | Because `ReservationRepository.findBusyRoomIds` and `existsOverlappingReservation` filter strictly on active statuses (`CONFIRMED`; plus `PENDING_APPROVAL` in `CR-01`), transitioning the row to `CANCELLED` immediately releases `[startTime, endTime)` for `GET /api/rooms/available` and `POST /api/reservations`. The cancelled row remains queryable via `GET /api/admin/reservations?status=CANCELLED` for operational audit. |

##### Normal Flow (`200 OK`)
1. Client sends `DELETE /api/reservations/{id}` with valid `X-User-Id` and `X-User-Role`.
2. Controller parses `{id}` and validates identity headers.
3. Service locates the reservation via `ReservationRepository.findById(id)`.
4. Service confirms caller is either `ADMIN` or the `STUDENT` matching `reservation.userId`.
5. Service confirms `reservation.status == CONFIRMED`.
6. Service updates `reservation.status = CANCELLED`, persists the entity, and commits the transaction.
7. Controller returns `200 OK` with the updated reservation JSON.

##### Alternative & Error Flows
- **A1 — Malformed Path ID or Unrecognized Role Value (`400 Bad Request`):** Step 2 rejects non-numeric `{id}` or unknown `X-User-Role` (e.g., `GUEST`) before hitting the database.
- **A2 — Missing/Blank Auth Headers (`403 Forbidden`):** Step 2 rejects omitted or blank `X-User-Id` / `X-User-Role` (`OQ-05`, `NFR-04`).
- **A3 — Unknown Reservation ID (`404 Not Found`):** Step 3 finds no matching row; `ResourceNotFoundException` maps to `404` (`ApiError`).
- **A4 — Unauthorized Student (`403 Forbidden`):** Step 4 detects `X-User-Role == STUDENT` and `X-User-Id != reservation.userId`; `ForbiddenException` maps to `403` (`ApiError`), and the reservation stays untouched.
- **A5 — Already Cancelled or Completed (`409 Conflict`, `REV-03`):** Step 5 detects `status == CANCELLED` or `status == COMPLETED`; `ConflictException` maps to `409` (`ApiError`), preserving the existing terminal status.

##### Quick Boundary Reference Table (for Day 3 `TDD-5` / `RES-8`)

| Test Case | Caller (`X-User-Role` / `X-User-Id`) | Target Reservation State | Expected Status | Post-Condition |
| :--- | :--- | :--- | :---: | :--- |
| Owner cancels active booking | `STUDENT` / `student-01` | `#10`, owner `student-01`, `CONFIRMED` | `200 OK` | `status = CANCELLED`; slot immediately re-bookable |
| Admin cancels any active booking | `ADMIN` / `admin-01` | `#10`, owner `student-01`, `CONFIRMED` | `200 OK` | `status = CANCELLED`; slot immediately re-bookable |
| Different student attempts cancel | `STUDENT` / `student-02` | `#10`, owner `student-01`, `CONFIRMED` | `403 Forbidden` | Record remains `CONFIRMED` |
| Missing/blank auth header | *(omitted/blank `X-User-Id` or `X-User-Role`)* | `#10`, `CONFIRMED` | `403 Forbidden` | Rejected (`OQ-05`, `NFR-04`); no DB change |
| Unrecognized role or bad path ID | `GUEST` / `student-01` (or `/abc`) | `#10`, `CONFIRMED` | `400 Bad Request` | Rejected before service execution |
| Non-existent reservation ID | `STUDENT` or `ADMIN` | `#9999` (does not exist) | `404 Not Found` | No DB change |
| Re-cancelling already cancelled booking | `STUDENT` (owner) or `ADMIN` | `#11`, `CANCELLED` | `409 Conflict` | Remains `CANCELLED` (`REV-03`) |
| Cancelling completed booking | `STUDENT` (owner) or `ADMIN` | `#12`, `COMPLETED` | `409 Conflict` | Remains `COMPLETED` (`REV-03`) |
| Unauthorized student on cancelled booking | `STUDENT` / `student-02` | `#11`, owner `student-01`, `CANCELLED` | `403 Forbidden` | Auth evaluated before state transition |

---

### 6.3 Decision Table — Cancellation Authority & State Transition Rules *(Owner: Muhammet Topcu — Day 2; Updated `v1.1` for `CR-01`/`CR-02`)*

Evaluation order is strictly deterministic: **(1) Input Syntax (`{id}`, role enum) → (2) Auth Header Presence (`OQ-05`) → (3) Reservation Existence (locked via `findByIdForUpdate`, `DEF-03`) → (4) Role/Ownership Authorization → (5) Lifecycle State Eligibility (`REV-03`, `CR-01`) → (6) Student 15-Minute Cutoff (`CR-02`)**.

| Condition / Action | Rule 1 | Rule 2 | Rule 3 | Rule 4 | Rule 5 | Rule 6 | Rule 7 | Rule 8 |
| :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| **C1:** Syntactically valid `{id}` & recognized role enum? | No | Yes | Yes | Yes | Yes | Yes | Yes | Yes |
| **C2:** Non-blank `X-User-Id` & `X-User-Role` headers present? | — | No | Yes | Yes | Yes | Yes | Yes | Yes |
| **C3:** Reservation `{id}` exists? | — | — | No | Yes | Yes | Yes | Yes | Yes |
| **C4:** Requester role & ownership? | — | — | — | `STUDENT` (Non-Owner) | Owner or `ADMIN` | `STUDENT` (Owner) | `STUDENT` (Owner) | `ADMIN` (Any) |
| **C5:** Current status is active (`CONFIRMED` or `PENDING_APPROVAL`)? | — | — | — | — | No (`CANCELLED` / `COMPLETED` / `REJECTED`) | Yes | Yes | Yes |
| **C6:** `now(clock) <= startTime - 15 min`? (`CR-02`) | — | — | — | — | — | **No** (`< 15 min` or past) | **Yes** (`>= 15 min`) | *(Overridden)* |
| **A1: Transition `status` → `CANCELLED` & release slot?** | No | No | No | No | No | No | **Yes** | **Yes** |
| **A2: HTTP Status & Exception** | **`400 Bad Request`** | **`403 Forbidden`** (`ForbiddenException`, `OQ-05`) | **`404 Not Found`** (`ResourceNotFoundException`) | **`403 Forbidden`** (`ForbiddenException`, `NFR-04`) | **`409 Conflict`** (`ConflictException`, `REV-03`) | **`409 Conflict`** (`ConflictException`, `CR-02`) | **`200 OK`** (Owner Cancel) | **`200 OK`** (Admin Override) |

> **Post-MVP Change Note (`v1.1` — `CR-01` & `CR-02` Enacted via `TDD-6` / `RES-14`):** Condition **C5** now includes both `CONFIRMED` and `PENDING_APPROVAL` (while `CANCELLED`, `COMPLETED`, and `REJECTED` return `409 Conflict`), and **C6** enforces the inclusive 15-minute student cancellation cutoff evaluated against the injected `Europe/Istanbul` `Clock` (`ADMIN` retains unconditional override in Rule 8).

---

### 6.4 Detailed Scenarios

#### Detailed Scenario #1 — Room Availability Discovery, Normal Booking & Adjacent Slot Chaining *(Owner: Samet Küçük — Day 3)*
- **Traces to:** `UR-01`, `UR-02`, `SYS-01`, `SYS-02`, `SYS-03`, `SYS-05`, `SYS-06` (`REV-06`, `OQ-05`, `OQ-06`)
- **Initial Conditions:**
  - The backend service and database are running with campus timezone `Europe/Istanbul` (`A-01`) and system `Clock` at `2026-12-24 08:30`.
  - Room `SR-101` (`id = 1`, `STUDY_ROOM`, `capacity = 6`, `active = true`) has no active reservations for `2026-12-24`.
  - Room `SR-102` (`id = 2`, `STUDY_ROOM`, `capacity = 4`, `active = true`) already has a `CONFIRMED` reservation for `2026-12-24 10:00–11:00`.
  - Room `LAB-201` (`id = 3`, `LABORATORY`, `capacity = 20`, `active = false`) is deactivated for maintenance.
- **Normal Flow:**
  1. `student-01` calls `GET /api/rooms/available?date=2026-12-24&start=10:00&end=11:00`.
  2. `RoomService` validates `end > start`, queries `ReservationRepository.findBusyRoomIds` (ignoring `CANCELLED`), filters `RoomRepository.findByActiveTrue()`, and returns `200 OK` containing only `SR-101` (excluding busy `SR-102` and inactive `LAB-201`), sorted by room code.
  3. `student-01` submits `POST /api/reservations` with headers `X-User-Id: student-01`, `X-User-Role: STUDENT` and body `{"roomId": 1, "startTime": "2026-12-24T10:00", "endTime": "2026-12-24T11:00"}`.
  4. The system validates auth headers (`OQ-05`) and runs `ReservationTimeValidator` (same-day, non-past via `Clock`, within `08:00–20:00`, `60` min within `30–120` min).
  5. Inside a `@Transactional` boundary, the system locks `SR-101` via `RoomRepository.findByIdForUpdate(1L)`, verifies it exists and `active = true`, runs `ReservationOverlapValidator.validateNoOverlap(...)` (returns no overlap), persists a `CONFIRMED` reservation (`#101`) with `userId = "student-01"`, and returns `201 Created`.
  6. Immediately afterward, `student-02` queries `GET /api/rooms/available?date=2026-12-24&start=11:00&end=12:00`. Under the strict half-open formula (`existing.startTime < requested.endTime && existing.endTime > requested.startTime`), `10:00–11:00` and `11:00–12:00` do not overlap (`REV-06`), so `SR-101` appears as available.
  7. `student-02` books `SR-101` for `11:00–12:00` via `POST /api/reservations` and receives `201 Created` (`#102`).
- **Exceptions:**
  - **E1 (Malformed availability query):** If `student-01` calls `GET /api/rooms/available` with `end <= start` or non-ISO date (`24-12-2026`), the system returns `400 Bad Request` (`ApiError`) without querying repositories.
  - **E2 (Invalid booking window / past start):** If `startTime` is before `08:00`, `endTime` is after `20:00`, duration is `< 30` or `> 120` min, spans midnight, or `startTime < now(clock)`, the system returns `400 Bad Request` before acquiring any DB lock.
  - **E3 (Missing or malformed auth headers):** Missing/blank `X-User-Id` or `X-User-Role` returns `403 Forbidden` (`OQ-05`, `NFR-04`); an unrecognized role value returns `400 Bad Request`.
- **Concurrency Note:** Even if `student-01` (`10:00–11:00`) and `student-02` (`11:00–12:00`) submit simultaneously for `SR-101`, `PESSIMISTIC_WRITE` on Room `#1` serializes both transactions; since their intervals are adjacent rather than overlapping, both commit cleanly (`201 Created`).
- **Final State:**
  - Two `CONFIRMED` reservations exist for `SR-101` on `2026-12-24`: `#101` (`student-01`, `10:00–11:00`) and `#102` (`student-02`, `11:00–12:00`).
  - `SR-101` is excluded from `GET /api/rooms/available` for any interval overlapping `10:00–12:00`, while remaining available for `08:00–10:00` and `12:00–20:00`.

#### Detailed Scenario #2 — Overlap Conflict, Concurrent Race Serialization & Room Deactivation (`REV-01`) *(Owner: Samet Küçük — Day 3)*
- **Traces to:** `UR-02`, `UR-04`, `UR-05`, `UR-06`, `SYS-03`, `SYS-04`, `SYS-06`, `SYS-07`, `SYS-08`, `SYS-12`, `NFR-02`, `NFR-04` (`REV-01`, `REV-06`)
- **Initial Conditions:**
  - System `Clock` is at `2026-12-24 08:30` (`Europe/Istanbul`).
  - Room `LAB-201` (`id = 3`, `LABORATORY`, `capacity = 20`, `active = true`) has no reservations for `2026-12-24`.
  - Two students (`student-01` and `student-02`) intend to book `LAB-201` for overlapping afternoon slots; `admin-01` (`X-User-Role: ADMIN`) later needs to close `LAB-201` for urgent equipment maintenance.
- **Normal Flow (Conflict & Policy Enforcement Path):**
  1. `student-01` (`14:00–15:00`) and `student-02` (`14:30–15:30`) submit `POST /api/reservations` for `LAB-201` at the exact same moment.
  2. Both pass `ReservationTimeValidator` and enter the `@Transactional` service method calling `RoomRepository.findByIdForUpdate(3L)`.
  3. Transaction 1 (`student-01`) acquires the `PESSIMISTIC_WRITE` row lock on `LAB-201`, passes `ReservationOverlapValidator.validateNoOverlap(...)`, persists reservation `#201` (`CONFIRMED`, `14:00–15:00`), commits, and returns `201 Created`.
  4. Transaction 2 (`student-02`), which blocked on the row lock, now acquires the lock, re-runs `existsOverlappingReservation(...)`, observes `#201` (`14:00 < 15:30 && 15:00 > 14:30`), throws `ConflictException`, rolls back, and returns `409 Conflict` (`ApiError`).
  5. Later, `admin-01` sends `PATCH /api/admin/rooms/3/status` with headers `X-User-Id: admin-01`, `X-User-Role: ADMIN` and body `{"active": false}`. The system updates `LAB-201.active = false` and returns `200 OK`, intentionally preserving `#201` (`REV-01`).
  6. `student-03` queries `GET /api/rooms/available?date=2026-12-24&start=16:00&end=17:00` (`LAB-201` is omitted) and still attempts `POST /api/reservations` directly for `roomId = 3` (`16:00–17:00`); the system detects `active = false` and rejects it with `409 Conflict`.
  7. `admin-01` calls `GET /api/admin/reservations?roomId=3&status=CONFIRMED&date=2026-12-24` and receives `200 OK` listing preserved reservation `#201` for administrative review or selective cancellation (`DELETE /api/reservations/201`).
- **Exceptions:**
  - **E1 (Non-existent room):** If a client submits `POST /api/reservations` or `PATCH /api/admin/rooms/999/status` for an unknown room ID, the system returns `404 Not Found` (`ResourceNotFoundException`).
  - **E2 (Unauthorized admin action):** If `student-01` (`X-User-Role: STUDENT`) or a caller with missing/blank auth headers calls `PATCH /api/admin/rooms/3/status` or `GET /api/admin/reservations`, the system rejects the request with `403 Forbidden` (`NFR-04`) and mutates zero records.
  - **E3 (Invalid status toggle payload):** If `admin-01` sends `{}` or `{"active": null}` to `PATCH /api/admin/rooms/3/status`, the system returns `400 Bad Request` (`ApiError`).
- **Concurrency Note:** `NFR-02` guarantees `0` double-bookings under `10` concurrent threads targeting the same room (`1 x 201 Created`, `N-1 x 409 Conflict`). Additionally, if a `POST /api/reservations` and an admin `PATCH /api/admin/rooms/{id}/status` (`active = false`) race for the same `Room`, transactional locking ensures either the booking completes before deactivation (preserved per `REV-01`) or observes `active = false` and fails cleanly with `409 Conflict`.
- **Final State:**
  - `LAB-201` has `active = false`, is excluded from `GET /api/rooms/available`, and rejects new bookings with `409 Conflict`.
  - Exactly one `CONFIRMED` reservation (`#201`, `student-01`, `14:00–15:00`) exists in `reservations` with zero overlaps and remains visible to `ADMIN` via `GET /api/admin/reservations`.

#### Detailed Scenario #3 — Authorized Reservation Cancellation, Access Protection & Immediate Slot Re-Booking *(Owner: Muhammet Topcu — Day 3)*
- **Related Requirements:** `UR-03`, `SYS-09`, `SYS-10`, `SYS-11`, `FBS-02`, Decision Table Rules 1–7, `REV-03`, `OQ-05`, `NFR-04`.
- **Initial Conditions:** Active study room `SR-101` (`id = 1`, `type = STUDY_ROOM`, `capacity = 6`, `active = true`) has a `CONFIRMED` reservation `#15` owned by `student-01` for `2026-12-24 10:00–11:00` (`Europe/Istanbul`, with injected `Clock` set prior to `2026-12-24 10:00`). Calling `GET /api/rooms/available?date=2026-12-24&start=10:00&end=11:00` currently excludes `SR-101`.
- **Normal Flow:**
  1. `student-01` sends `DELETE /api/reservations/15` with headers `X-User-Id: student-01` and `X-User-Role: STUDENT`.
  2. `ReservationCancellationController` accepts `{id} = 15` and optional headers (`required = false`), delegating to `ReservationCancellationService.cancelReservation(15L, "student-01", "STUDENT")`.
  3. Inside a `@Transactional` boundary, `authenticateCaller` confirms non-blank headers and valid role `UserRole.STUDENT`.
  4. `ReservationRepository.findByIdForUpdate(15L)` (`PESSIMISTIC_WRITE`, per `DEF-03`) locates and locks reservation `#15`.
  5. `authorizeCancellation` verifies caller ID matches `reservation.userId` (`"student-01"`).
  6. `ensureCancellableState` verifies `reservation.status` is in active statuses (`CONFIRMED` or `PENDING_APPROVAL`, `CR-01`).
  7. `enforceStudentCancellationCutoff` verifies `now(clock) <= startTime - 15 min` for `STUDENT` callers (`CR-02`).
  8. Service transitions `reservation.status` to `ReservationStatus.CANCELLED`, persists via `ReservationRepository.save`, commits the transaction, and returns `200 OK` with `ReservationCancellationResponse` (`id = 15`, `roomId = 1`, `userId = "student-01"`, `startTime`, `endTime`, `status = "CANCELLED"`, `createdAt`).
  9. Immediately afterward, `student-02` calls `GET /api/rooms/available?date=2026-12-24&start=10:00&end=11:00`; because `ReservationRepository.findBusyRoomIds` ignores `CANCELLED` rows, `SR-101` is now included (`200 OK`).
  10. `student-02` submits `POST /api/reservations` for `SR-101` (`2026-12-24 10:00–11:00`), which succeeds with `201 Created` (persisting new reservation `#16` with `status = CONFIRMED`).
  11. An `ADMIN` calls `GET /api/admin/reservations?status=CANCELLED` and confirms row `#15` remains preserved for audit visibility.
- **Exceptions:**
  - **E1 — Unauthorized Student (`403 Forbidden`, `NFR-04`):** `student-02` (`X-User-Role: STUDENT`) sends `DELETE /api/reservations/15` (whether `#15` is `CONFIRMED`, `PENDING_APPROVAL`, or already `CANCELLED`, and even inside the 15-minute cutoff). Because `authorizeCancellation` executes before state and cutoff checks, the system throws `ForbiddenException` (`403`), returns `ApiError` without stack traces, and leaves the database untouched.
  - **E2 — Missing/Blank Auth Headers (`403 Forbidden`, `OQ-05`) or Malformed Inputs (`400 Bad Request`):** Omitting or blanking `X-User-Id` or `X-User-Role` yields `403 Forbidden`; supplying an unrecognized role (e.g., `X-User-Role: GUEST`) or a non-numeric `{id}` (e.g., `/api/reservations/abc`) yields `400 Bad Request`.
  - **E3 — Non-Existent Reservation (`404 Not Found`):** Sending `DELETE /api/reservations/9999` with valid auth headers throws `ResourceNotFoundException` (`404`).
  - **E4 — Invalid State Transition (`409 Conflict`, `REV-03`):** Repeating `DELETE /api/reservations/15` once `#15` is `CANCELLED`, or attempting to cancel a `COMPLETED` or `REJECTED` reservation (by either owner or `ADMIN`), throws `ConflictException` (`409`) and leaves the terminal status unchanged.
  - **E5 — Admin Override (`200 OK`):** `admin-01` (`X-User-Role: ADMIN`) cancels `#15` regardless of ownership or the 15-minute cutoff window, transitioning it to `CANCELLED` and releasing the slot immediately.
  - **E6 — Student Cancellation Inside 15-Minute Cutoff (`409 Conflict`, `CR-02`):** If `student-01` calls `DELETE /api/reservations/15` when fewer than 15 minutes remain before `startTime` (e.g., `09:45:01` for a `10:00` slot, or after `startTime`), `enforceStudentCancellationCutoff` throws `ConflictException` (`409`, sanitized `ApiError`), leaving the reservation unchanged. Exactly 15 minutes remaining (`09:45:00`) is accepted (`200 OK`).
- **Concurrency Note:** (a) If `DELETE /api/reservations/15` runs concurrently with `POST /api/reservations` for `SR-101` (`10:00–11:00`), transaction isolation (`READ_COMMITTED`) plus row-level pessimistic write locking on `Room` (`RoomRepository.findByIdForUpdate`, `PESSIMISTIC_WRITE`) ensures a deterministic outcome: either cancellation commits first and `POST` observes no active overlap (`201 Created`), or `POST` runs its overlap check while `#15` is still `CONFIRMED` and safely rejects with `409 Conflict` — zero double-booking can occur. (b) If two concurrent `DELETE /api/reservations/15` requests arrive simultaneously, only one transitions `CONFIRMED` → `CANCELLED` (`200 OK`), while the subsequent request observes `CANCELLED` and rejects with `409 Conflict` (`REV-03`).
- **Final State:** Row `#15` remains stored in `reservations` with `status = CANCELLED` (audit trail preserved), row `#16` is stored with `userId = "student-02"` and `status = CONFIRMED`, and `SR-101` remains `active = true` with zero overlapping active reservations.

---

## 7. External & API Interfaces

- **REST API Contract:** Canonical endpoints, request/response payloads, entities, enums, and HTTP status codes (`200`, `201`, `400`, `403`, `404`, `409`) are frozen in `docs/api-contract.md`. Error responses follow the standardized `ApiError` JSON record (`timestamp`, `status`, `error`, `message`, `path`) implemented in `com.campus.reservation.exception.GlobalExceptionHandler` (`RES-5`), never leaking internal stack traces (`NFR-04`).
  - *Contract Clarifications Locked on Day 2:* (a) Missing or blank `X-User-Id` / `X-User-Role` headers return `403 Forbidden` uniformly across protected endpoints (`OQ-05`, `NFR-04`), while unrecognized role values return `400 Bad Request`; (b) `DELETE /api/reservations/{id}` returns `409 Conflict` on already `CANCELLED` or `COMPLETED` bookings (`REV-03`); (c) `POST /api/reservations` rejects past `startTime` values (`< now(clock)`) with `400 Bad Request` (`OQ-06`); (d) optional query filters on `GET /api/admin/reservations` should be omitted when unselected or normalized to `null` (`WF-09`).
- **Authentication / Authorization Interface:** Simulated HTTP headers `X-User-Id` (non-blank string, max 64 chars) and `X-User-Role` (`STUDENT` or `ADMIN`). For `POST /api/reservations`, `userId` is always derived from `X-User-Id`, never trusted from request payloads.
- **Database Interface:** Spring Data JPA over H2 in-memory (`jdbc:h2:mem:reservationdb`) for automated unit/integration tests and PostgreSQL in Docker Compose runtime (`rooms` and `reservations` tables with composite index `idx_reservations_room_time` on `(room_id, start_time, end_time)` and pessimistic locking via `RoomRepository.findByIdForUpdate`).
- **Operational Interface:** Spring Boot Actuator `GET /actuator/health` returning `200 OK` (`{"status": "UP"}`) in `<= 100 ms` (`NFR-03`) for liveness and Docker Compose healthchecks.

---

## 8. System Models & High-Level Architecture

### 8.1 Required UML Diagrams

#### 8.1.1 Use Case Diagram *(Owner: Muhammet Topcu — Day 3)*

```mermaid
flowchart LR
    Student["University Student (STUDENT)"]
    Admin["Library / Lab Administrator (ADMIN)"]

    subgraph System["Study Room & Laboratory Reservation System (REST API)"]
        UC1["UC-01: Browse Room Catalog & Query Availability (UR-01)"]
        UC2["UC-02: Create Room / Lab Reservation (UR-02, UR-06)"]
        UC3["UC-03: Cancel Reservation & Release Slot (UR-03)"]
        UC4["UC-04: List & Filter All Reservations (UR-04)"]
        UC5["UC-05: Activate / Deactivate Room (UR-05)"]
        UC6["UC-06: Inspect Service Health /actuator/health (NFR-03)"]
        UC7["UC-07: Validate Hours, Duration, Overlap & Lock"]
        UC8["UC-08: Enforce Simulated Role & Ownership Auth"]
        UC9["UC-09: Approve / Reject Pending Lab Reservation (CR-01)"]
    end

    Student --> UC1
    Student --> UC2
    Student --> UC3

    Admin --> UC1
    Admin --> UC2
    Admin --> UC3
    Admin --> UC4
    Admin --> UC5
    Admin --> UC6
    Admin --> UC9

    UC2 -. "«include»" .-> UC7
    UC2 -. "«include»" .-> UC8
    UC3 -. "«include»" .-> UC8
    UC4 -. "«include»" .-> UC8
    UC5 -. "«include»" .-> UC8
    UC9 -. "«include»" .-> UC8
```

> *Note:* The **Academic Department Coordinator** is an indirectly affected stakeholder who does not operate the REST API directly (`docs/stakeholders-and-risks.md`); departmental maintenance closures and lab policy needs enter through the `ADMIN` actor (`UC-05` and post-MVP `CR-01`). Consistent with software engineering modeling principles, this diagram illustrates system boundary, actors, and core capabilities — exact validation boundaries, authorization matrices, and error codes are governed by Section 6 (`SYS-01`–`SYS-12`, `FBS-01`–`FBS-02`, and §6.3 Decision Table).

#### 8.1.2 Core Domain Class Diagram *(Owner: Muhammet Topcu — Day 3)*

```mermaid
classDiagram
    class Room {
        -Long id
        -String code
        -String name
        -RoomType type
        -int capacity
        -boolean active
        +isActive() boolean
        +setActive(active boolean) void
    }

    class Reservation {
        -Long id
        -Long roomId
        -String userId
        -LocalDateTime startTime
        -LocalDateTime endTime
        -ReservationStatus status
        -LocalDateTime createdAt
        +getStatus() ReservationStatus
        +setStatus(status ReservationStatus) void
    }

    class RoomType {
        <<enumeration>>
        STUDY_ROOM
        LABORATORY
    }

    class ReservationStatus {
        <<enumeration>>
        PENDING_APPROVAL
        CONFIRMED
        CANCELLED
        COMPLETED
        REJECTED
    }

    class UserRole {
        <<enumeration>>
        STUDENT
        ADMIN
    }

    Room "1" --> "0..*" Reservation : hosts via roomId
    Room "*" --> "1" RoomType : categorized as
    Reservation "*" --> "1" ReservationStatus : has lifecycle state
    Reservation ..> UserRole : authorized via X-User-Role
```

> *Design Scope Note:* In accordance with modeling guidelines, this diagram depicts strictly the **core domain entities and enumerations** matching `docs/api-contract.md` and `RES-5` (`com.campus.reservation.domain`), excluding Spring framework classes, controllers, repositories, and DTO boilerplate. Caller identity (`userId`) is intentionally modeled as a `String` (max 64 chars) rather than a `User` entity because institutional SSO is out of scope and identity/role arrive via simulated headers (`A-02` / `ASM-03`). `ReservationStatus.PENDING_APPROVAL` is modeled in the domain enum now but remains dormant in MVP `v0.1.0` pending `CR-01`.

#### 8.1.3 Sequence Diagram #1 — Normal Booking Flow *(Owner: Muhammet Topcu — Day 3)*

```mermaid
sequenceDiagram
    actor Student as Student (STUDENT)
    participant Ctrl as ReservationController
    participant Svc as ReservationService
    participant TimeVal as ReservationTimeValidator
    participant RoomRepo as RoomRepository
    participant OverlapVal as ReservationOverlapValidator
    participant ResRepo as ReservationRepository
    participant DB as DB (H2 / PostgreSQL)

    Student->>Ctrl: POST /api/reservations (X-User-Id, X-User-Role, roomId, startTime, endTime)
    Ctrl->>Svc: createReservation(request, userId, userRole)
    Svc->>Svc: authenticateCaller(userId, userRole) [OQ-05]
    Svc->>TimeVal: validate(startTime, endTime) [Clock, 08:00-20:00, same-day, 30-120 min]
    TimeVal-->>Svc: valid
    Note over Svc,DB: @Transactional boundary begins
    Svc->>RoomRepo: findByIdForUpdate(roomId) [PESSIMISTIC_WRITE]
    RoomRepo->>DB: SELECT ... FROM rooms WHERE id = ? FOR UPDATE
    DB-->>RoomRepo: Room (exists, active = true)
    RoomRepo-->>Svc: Room
    Svc->>Svc: verify room.isActive() == true [SYS-03, SYS-07]
    Svc->>OverlapVal: validateNoOverlap(roomId, startTime, endTime)
    OverlapVal->>ResRepo: existsOverlappingReservation(roomId, start, end, [CONFIRMED, PENDING_APPROVAL])
    ResRepo->>DB: SELECT COUNT(*) > 0 WHERE status IN ('CONFIRMED','PENDING_APPROVAL') AND start < end AND end > start
    DB-->>ResRepo: false (no active overlap)
    ResRepo-->>OverlapVal: false
    OverlapVal-->>Svc: ok
    Svc->>Svc: resolveInitialStatus(room, caller) [CR-01: STUDENT+LAB -> PENDING_APPROVAL, else CONFIRMED]
    Svc->>ResRepo: save(Reservation[userId=X-User-Id, status=initialStatus])
    ResRepo->>DB: INSERT INTO reservations ...
    DB-->>ResRepo: saved Reservation (id, createdAt)
    ResRepo-->>Svc: Reservation
    Note over Svc,DB: Transaction commits & row lock released
    Svc-->>Ctrl: Reservation
    Ctrl-->>Student: 201 Created (Reservation DTO)
```

> *Scope Note:* This diagram traces the **happy path** of `POST /api/reservations` (`FBS-01`, `SYS-01`–`SYS-04`, `SYS-06`) across the real `RES-5`/`RES-6`/`RES-7` collaborators (`ReservationTimeValidator`, `RoomRepository.findByIdForUpdate`, `ReservationOverlapValidator`). Alternative conflict, inactive-room, and concurrency-rejection paths are owned by Emir Karaduman in Section 8.1.4.

#### 8.1.4 Sequence Diagram #2 — Conflict / Rejection Path (`POST /api/reservations` → `409 Conflict`) *(Owner: Emir Karaduman — Day 3)*

This sequence traces the failure and rollback path when an authenticated student submits a syntactically valid booking request (`SYS-01`, `SYS-02`) that violates either room availability (`SYS-03` / `SYS-07` / `OQ-03`) or temporal exclusivity (`SYS-06` overlap check under `SYS-04` / `NFR-02` locking).

```mermaid
sequenceDiagram
    autonumber
    actor Client as Student / Client
    participant Ctrl as ReservationController
    participant Svc as ReservationService
    participant TimeVal as ReservationTimeValidator
    participant RoomRepo as RoomRepository
    participant OverlapVal as ReservationOverlapValidator
    participant ResRepo as ReservationRepository
    participant ExHandler as GlobalExceptionHandler

    Client->>Ctrl: POST /api/reservations (X-User-Id, X-User-Role, roomId, startTime, endTime)
    Ctrl->>Svc: createReservation(request, userId, userRole)
    Note over Svc: @Transactional starts and validates auth headers (OQ-05)
    Svc->>TimeVal: validate(startTime, endTime)
    TimeVal-->>Svc: Valid (08:00-20:00, 30-120 min, not in past)
    Svc->>RoomRepo: findByIdForUpdate(roomId)
    Note over RoomRepo: SELECT ... FOR UPDATE (PESSIMISTIC_WRITE lock on Room)
    RoomRepo-->>Svc: Locked Room entity

    alt Room is inactive (SYS-03 / SYS-07 / OQ-03)
        Svc-->>Ctrl: throws ConflictException (room inactive)
    else Overlapping CONFIRMED reservation exists (SYS-06 under SYS-04 lock)
        Svc->>OverlapVal: validateNoOverlap(roomId, startTime, endTime)
        OverlapVal->>ResRepo: existsOverlappingReservation(roomId, startTime, endTime, [CONFIRMED])
        ResRepo-->>OverlapVal: true (overlap detected)
        OverlapVal-->>Svc: throws ConflictException (slot already booked)
        Svc-->>Ctrl: propagates ConflictException
    end

    Note over Svc,RoomRepo: Transaction rolls back, no reservation saved, Room lock released
    Ctrl-->>ExHandler: Unhandled ConflictException routed to @RestControllerAdvice
    ExHandler-->>Client: HTTP 409 Conflict (sanitized ApiError JSON, NFR-04)
```

- **Overlap Rule & Boundary Semantics (`SYS-06`):** Two intervals conflict strictly when `existingStart < requestedEnd && existingEnd > requestedStart` for active (`CONFIRMED`) records only. Adjacent bookings (e.g., `10:00–11:00` and `11:00–12:00`) and previously `CANCELLED` rows do not trigger a conflict (`SYS-11`).
- **Concurrency & Atomicity (`SYS-04`, `NFR-02`):** Acquiring a `PESSIMISTIC_WRITE` lock on the target `Room` row before querying overlaps serializes concurrent requests for the same room, preventing race-condition double bookings. Throwing `ConflictException` (a `RuntimeException`) triggers an automatic Spring `@Transactional` rollback and immediately releases the database lock.
- **Error Contract (`NFR-04`):** `GlobalExceptionHandler` converts `ConflictException` into a structured `ApiError` payload (`timestamp`, `status: 409`, `error`, `message`, `path`) without leaking internal exception classes or stack traces.

#### 8.1.5 State Diagram — `Reservation` Lifecycle *(Owner: Muhammet Topcu — Day 3; Updated `v1.1` for `CR-01`/`CR-02`)*

```mermaid
stateDiagram-v2
    [*] --> CONFIRMED : POST /api/reservations [STUDY_ROOM or ADMIN on LAB]
    [*] --> PENDING_APPROVAL : POST /api/reservations [STUDENT on LABORATORY — CR-01]

    PENDING_APPROVAL --> CONFIRMED : PATCH /api/admin/reservations/{id}/approve [ADMIN]
    PENDING_APPROVAL --> REJECTED : PATCH /api/admin/reservations/{id}/reject [ADMIN — slot released]
    PENDING_APPROVAL --> CANCELLED : DELETE [owner (now <= start - 15m) or ADMIN — CR-02]

    CONFIRMED --> CANCELLED : DELETE [owner (now <= start - 15m) or ADMIN — CR-02]
    CONFIRMED --> COMPLETED : Session endTime elapsed [lifecycle progression]

    CANCELLED --> [*] : Terminal state (audit row retained, slot released)
    REJECTED --> [*] : Terminal state (audit row retained, slot released)
    COMPLETED --> [*] : Terminal state (history retained)

    note right of PENDING_APPROVAL
        Activated in v0.2.0 (CR-01 / TDD-6).
        Holds slot against overlapping bookings
        until approved, rejected, or cancelled.
    end note

    note right of CANCELLED
        Invalid transitions (409 Conflict):
        - DELETE on CANCELLED, COMPLETED, or REJECTED (REV-03).
        - approve/reject on non-PENDING_APPROVAL (CR-01).
        - STUDENT cancel when now > startTime - 15m (CR-02).
    end note
```

> *State Integrity Note (`v1.1`):* Soft cancellation (`CANCELLED`) and admin rejection (`REJECTED`) preserve rows in `reservations` for audit visibility (`GET /api/admin/reservations`), while `ReservationOverlapValidator.ACTIVE_STATUSES` (`[CONFIRMED, PENDING_APPROVAL]`) keeps pending lab bookings blocking slots and immediately releases slots upon `CANCELLED` or `REJECTED`. All state-mutating transitions acquire a `PESSIMISTIC_WRITE` row lock via `ReservationRepository.findByIdForUpdate` (`DEF-03`).

### 8.2 High-Level Architecture & Justified Trade-Offs *(Owner: Emir Karaduman — Day 3)*

#### High-Level Layered Component View

```mermaid
flowchart TB
    Client["HTTP Client (Student / Admin)"] --> Ctrl["Controller Layer<br/>ReservationController, ReservationCancellationController, RoomController"]
    Ctrl --> Svc["Service Layer (@Transactional)<br/>ReservationService, ReservationCancellationService, RoomService<br/>Validators: ReservationTimeValidator, ReservationOverlapValidator"]
    Svc --> Repo["Repository Layer (Spring Data JPA)<br/>RoomRepository (PESSIMISTIC_WRITE), ReservationRepository"]
    Repo --> DB[("Relational Database<br/>H2 In-Memory (Test/CI) / PostgreSQL (Docker Runtime)")]
    Ctrl -.-> Ex["Cross-Cutting: GlobalExceptionHandler & ApiError"]
    Svc -.-> Cfg["Cross-Cutting: ClockConfig (Europe/Istanbul)"]
```

#### Component Responsibilities & Layering
The backend enforces a strict unidirectional dependency chain (`Controller → Service → Repository → Domain`). Controllers never query repositories directly, and domain entities stay free of HTTP concerns.

| Layer / Package | Key Components | Primary Responsibilities |
| :--- | :--- | :--- |
| **API / Controller & DTO** (`com.campus.reservation.controller`, `com.campus.reservation.dto`) | `ReservationController`, `ReservationCancellationController`, `RoomController`, `RoomResponse` (`RES-7`), Request/Response DTOs | HTTP routing, JSON serialization, `@Valid` payload validation, header extraction (`X-User-Id`, `X-User-Role`), HTTP status mapping (`200`, `201`). |
| **Business / Service** (`com.campus.reservation.service`) | `ReservationService`, `ReservationCancellationService`, `RoomService`, `ReservationTimeValidator`, `ReservationOverlapValidator` | Transaction boundaries (`@Transactional`), auth/role enforcement (`OQ-05`), temporal & duration validation (`SYS-01`, `SYS-02`), concurrency serialization (`SYS-04`), overlap detection (`SYS-06`), state transition checks (`SYS-09`, `SYS-10`). |
| **Persistence / Repository** (`com.campus.reservation.repository`) | `RoomRepository`, `ReservationRepository` | Spring Data JPA CRUD queries, custom JPQL overlap/availability/audit queries, row-level `PESSIMISTIC_WRITE` locking (`findByIdForUpdate`). |
| **Domain Model** (`com.campus.reservation.domain`) | `Room`, `Reservation`, `RoomType`, `ReservationStatus`, `UserRole` | Core JPA entities, enum definitions, table constraints, and audit timestamps (`createdAt`). |
| **Cross-Cutting** (`exception`, `config`) | `GlobalExceptionHandler`, `ApiError`, custom domain exceptions, `ClockConfig` | Deterministic exception-to-HTTP mapping (`400`/`403`/`404`/`409`) without stack traces (`NFR-04`); injectable `java.time.Clock` (`Europe/Istanbul`) for deterministic TDD (`OQ-06`). |

#### Justified Architectural Trade-Offs

1. **Trade-Off #1 — Layered Monolithic REST Architecture vs. Microservices / Hexagonal Architecture**
   - **Decision:** Single deployable Spring Boot layered monolith (`Controller → Service → Repository`) with focused validator components (`ReservationTimeValidator`, `ReservationOverlapValidator`).
   - **Alternatives Considered:** Microservices (separate Room and Reservation services) or strict Hexagonal (Ports & Adapters) architecture.
   - **Rationale:** The system serves a cohesive single-campus domain built by a 3-developer team under an 8-day delivery schedule. A modular layered monolith keeps local debugging, ACID transactions across `Room` and `Reservation`, CI execution, and Spring Boot onboarding simple while still isolating business rules into unit-testable validators.
   - **Accepted Consequences & Mitigation:** All modules scale together as one JVM process and share a single schema. To prevent business logic from bloating into a "god service", validation concerns are decomposed into small, single-responsibility Spring components (`ReservationTimeValidator`, `ReservationOverlapValidator`).

2. **Trade-Off #2 — Pessimistic Database Locking (`PESSIMISTIC_WRITE`) vs. Optimistic Locking (`@Version`) or JVM `synchronized`**
   - **Decision:** Lock the target `Room` row using `@Lock(LockModeType.PESSIMISTIC_WRITE)` (`SELECT ... FOR UPDATE`) inside `@Transactional` before checking for overlapping reservations (`SYS-04`, `NFR-02`).
   - **Alternatives Considered:** Optimistic locking (`@Version` on `Room`), database exclusion constraints only, or in-memory Java `synchronized` blocks.
   - **Rationale:** Overlap checks are range queries across multiple `Reservation` rows rather than a single-row update; plain `@Version` on `Reservation` cannot detect phantom inserts by concurrent transactions, and JVM-level `synchronized` locks break under horizontal scaling. Locking the parent `Room` row serializes booking attempts *only* for that specific room while keeping bookings for other rooms fully concurrent.
   - **Accepted Consequences & Mitigation:** Concurrent bursts targeting the same room queue briefly behind the row lock. Because reservation transactions execute only 2–3 indexed SQL statements (no external network calls), lock hold times stay in the low-millisecond range, meeting `NFR-01` latency budgets.

3. **Trade-Off #3 — Dual Database Profile (In-Memory H2 for Test/CI vs. PostgreSQL in Docker Runtime)**
   - **Decision:** Run JUnit 5 / MockMvc tests and GitHub Actions CI against in-memory H2 (`jdbc:h2:mem:reservationdb`), while targeting PostgreSQL via Docker Compose for runtime deployment.
   - **Alternatives Considered:** Running PostgreSQL Testcontainers in every unit/CI run, or shipping H2 in production.
   - **Rationale:** In-memory H2 gives fast, zero-dependency, repeatable TDD cycles (`.\mvnw.cmd test` in seconds) without requiring a Docker daemon during local development or every CI runner step, while PostgreSQL provides real multi-connection ACID durability and production-grade row locking.
   - **Accepted Consequences & Mitigation:** Minor SQL dialect and locking differences exist between H2 and PostgreSQL. Mitigation: keep all queries in standard JPQL (avoiding vendor-specific SQL), keep schema definitions portable through JPA annotations, and verify end-to-end persistence and Docker startup against PostgreSQL prior to release (`v0.1.0` / `v1.0.0`).

4. **Trade-Off #4 — Header-Based Simulated Authentication (`X-User-Id`, `X-User-Role`) vs. Full JWT / OAuth2 Security Stack**
   - **Decision:** Extract caller identity and role from `X-User-Id` and `X-User-Role` HTTP headers validated uniformly in the service layer (`OQ-05`, `NFR-04`).
   - **Alternatives Considered:** Spring Security with JWT token issuance, login/password storage, or campus SSO (OAuth2/OIDC).
   - **Rationale:** Full identity management is explicitly out of scope for the MVP (Section 2.3). Header-based simulation lets the team fully implement and test role-based access control (`STUDENT` vs. `ADMIN`), ownership enforcement (`SYS-09`), and error precedence (`403` vs. `400`/`409`) without spending schedule budget on auth boilerplate.
   - **Accepted Consequences & Mitigation:** Headers can be spoofed by untrusted clients and are unsuitable for direct public internet exposure. Mitigation: isolate header parsing behind a clean validation boundary so a real Spring Security / JWT filter can later populate the exact same `CallerIdentity` abstraction without altering domain services.

### 8.3 Model Evolution & Consistency Notes

| Diagram | Owner | Traced Requirements | Key Design Decisions Illustrated | Evolution / Consistency Status |
| :--- | :---: | :--- | :--- | :--- |
| **Use Case Diagram (`8.1.1`)** | Muhammet Topcu | `UR-01`–`UR-06`, `NFR-03`, `NFR-04`, `CR-01` | System boundary, `STUDENT` vs. `ADMIN` capabilities, `<<include>>` reuse of validation & auth, indirect `Academic Department Coordinator` note. | `v1.1` updated — added `UC-09: Approve / Reject Pending Lab Reservation (CR-01)` for `ADMIN`. |
| **Core Domain Class Diagram (`8.1.2`)** | Muhammet Topcu | `SYS-03`, `SYS-05`–`SYS-12`, `api-contract.md` §2, `CR-01` | Entities & enums only (zero framework boilerplate), `Room 1 → 0..* Reservation` multiplicity, `userId` as header-derived `String`, active `PENDING_APPROVAL` & `REJECTED`. | `v1.1` updated — added `REJECTED` enum literal to `ReservationStatus`. |
| **Sequence Diagram #1 (`8.1.3`)** | Muhammet Topcu | `UR-02`, `UR-06`, `SYS-01`–`SYS-04`, `SYS-06`, `FBS-01`, `CR-01` | Injectable `Clock` validation (`ReservationTimeValidator`), `PESSIMISTIC_WRITE` row lock (`findByIdForUpdate`), strict `<` / `>` overlap check over `[CONFIRMED, PENDING_APPROVAL]`, and `resolveInitialStatus`. | `v1.1` updated — reflects `CR-01` active statuses and `STUDENT + LABORATORY -> PENDING_APPROVAL` routing. |
| **Sequence Diagram #2 (`8.1.4`)** | Emir Karaduman | `SYS-03`, `SYS-04`, `SYS-06`, `SYS-07`, `NFR-02`, `NFR-04` | Conflict, inactive-room, and overlap rejection with `@Transactional` rollback, lock release, and sanitized `ApiError` response. | `v1.0` baseline — unchanged structure (`GlobalExceptionHandler` hardened in `DEF-02` / PR #20). |
| **State Diagram (`8.1.5`)** | Muhammet Topcu | `UR-03`, `SYS-09`–`SYS-11`, `FBS-02`, `REV-03`, `CR-01`, `CR-02` | Deterministic lifecycle across `PENDING_APPROVAL`, `CONFIRMED`, `CANCELLED`, `COMPLETED`, and `REJECTED` with `PESSIMISTIC_WRITE` locking (`DEF-03`), `approve`/`reject` endpoints, and 15-min student cutoff guard. | `v1.1` updated — enacted `CR-01` & `CR-02` alongside §6.3 Decision Table (`TDD-6` / `RES-14`). |

> **Consistency Statement:** All five UML diagrams (`8.1.1`–`8.1.5`), Section 8.2 Architecture & 4 justified trade-offs, all three Detailed Scenarios (§6.4), Form-Based Specifications #1–#2 (§6.2), the 8-rule Cancellation Decision Table (§6.3), `docs/api-contract.md`, and the merged `RES-5`/`RES-6`/`RES-7`/`RES-8` Java classes (`c6dfdf4`) use identical entity names, enum literals, endpoint paths, header rules (`OQ-05`), Clock-based temporal checks (`OQ-06`), and HTTP status codes (`200/201/400/403/404/409`).

---

## 9. Non-Functional Requirements (`NFR-01`–`NFR-04`)

> *Owner: Emir Karaduman (Day 2 — Consolidated from PR #7 `0e53f2d`). Each product NFR specifies an observable metric, quantitative threshold, workload, data size, execution environment, and verification method (`REV-04`).*

| ID | Statement | Category | Metric & Threshold | Workload / Data Size / Environment | Source | Priority | Status | Version | Verification Method |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **`NFR-01`** | The system **shall** serve availability queries (`GET /api/rooms/available`) and reservation creations (`POST /api/reservations`) within acceptable interactive latency under normal campus load. | Product / Performance (Latency) | 95th percentile (`p95`) response time `<= 250 ms` and `0%` unexpected `5xx` errors | 20 concurrent HTTP requests over a dataset of `50` rooms and `1,000` synthetic reservations running locally in Docker Compose (Spring Boot `4.2.1`, Java 21, PostgreSQL) on a standard dev machine | `docs/proposal.md` §3.1, `CAND-09`, `REV-04` | High | Approved | 1.0 | Automated HTTP benchmark/timing test archived in `docs/evidence/nfr/` |
| **`NFR-02`** | The system **shall** preserve strict reservation data integrity with zero overlapping active bookings under concurrent write contention. | Product / Reliability & Data Integrity | `0` overlapping `CONFIRMED` records per room (`0%` double-booking anomaly rate; `1` `201 Created` and `N-1` `409 Conflict`) | `10` simultaneous competing threads targeting the same room and overlapping slot; tested against H2 (CI) and PostgreSQL (Docker Compose) | `docs/proposal.md` `RSK-01`, `docs/stakeholders-and-risks.md`, `CAND-09`, `REV-04` | Must Have | Approved | 1.0 | Multithreaded JUnit 5 concurrency test (`TDD-2` / `RES-9`) & Integration Test #1 |
| **`NFR-03`** | The containerized service **shall** start predictably and expose a responsive operational health endpoint for deployment and rollback verification. | Product / Operability & Availability | Cold container startup to healthy state `<= 20 s`; `GET /actuator/health` returns HTTP `200 OK` (`{"status":"UP"}`) in `<= 100 ms` | Single-node Docker Compose stack (`app` + `postgres`) initialized with synthetic seed data (`10+` rooms) on local host | `docs/proposal.md` §3.2 & §7, `docs/kanban-policies.md` §5, `REV-04` | High | Approved | 1.0 | Docker Compose startup timing & `curl` healthcheck verification logged in `docs/evidence/nfr/` |
| **`NFR-04`** | The system **shall** enforce role-based and ownership-based access control on all protected endpoints without leaking internal stack traces. | Product / Security (Access Control) | `100%` of unauthorized requests (non-owner `STUDENT` cancellations, `STUDENT` or missing/blank-header calls to protected/admin endpoints) rejected with `403 Forbidden` (`OQ-05`), `0` unauthorized DB mutations, and `0` stack traces in responses | Full negative authorization test matrix covering `POST /api/reservations`, `DELETE /api/reservations/{id}`, `GET /api/admin/reservations`, and `PATCH /api/admin/rooms/{id}/status` in H2/MockMvc and GitHub Actions CI | `docs/api-contract.md`, `docs/proposal.md` (`CRQ-03`), `OQ-05`, `REV-04` | Must Have | Approved | 1.0 | Automated JUnit 5 + MockMvc authorization test suite (`TDD-4`, `TDD-5`) |

### 9.1 Organizational & Development Requirements (`ORG-01`–`ORG-06`, per `REV-05` / `CAND-10`)
Unlike the product NFRs above (which measure runtime system behavior), the following **organizational and process requirements** govern how the team builds, verifies, and delivers the software:

- **Version Control & Peer Review (`ORG-01`):** Direct pushes to `main` are blocked; every change must enter via a short-lived feature branch (`feat/RES-<id>-*`) and Pull Request with at least **1 substantive peer approval** and **Merge Commit ONLY** (Squash Merge disabled to preserve attributable TDD Red–Green–Refactor commit hashes, mitigating `RSK-03`).
- **Continuous Integration Gate (`ORG-02`):** The GitHub Actions `build-and-test` pipeline (JDK 21 Temurin + `./mvnw -B clean test`) must pass green before any PR can merge, and JUnit/JaCoCo artifacts must be uploaded on every run.
- **Automated Test Coverage (`ORG-03`):** Core business logic packages (`com.campus.reservation.service` and domain validation rules) shall achieve **>= 80% line coverage** measured by JaCoCo (`0.8.12`) before `v0.2.0` and `v1.0.0` releases, with scope and exclusions explicitly documented.
- **Synthetic Data & Academic Honesty (`ORG-04`):** All database seed scripts, test fixtures, and simulated client records shall use strictly synthetic data (zero real student PII, zero committed secrets, and no fabricated external organizational claims). AI assistance is transparently logged in `docs/ai-usage-log.md`.
- **Documentation & Traceability (`ORG-05`):** Every requirement (`UR-*`, `SYS-*`, `NFR-*`, `CR-*`) must remain traceable to code modules and automated tests in `docs/traceability-matrix.md` and aligned with `docs/api-contract.md`.
- **Kanban Flow & English Language Rule (`ORG-06`):** Work is managed via Jira Kanban (`RES-*`) obeying WIP limits (`Ready [3]`, `In Progress [3]`, `Review [2]`), Cycle Time (`In Progress → Done`), Incomplete Work Honesty Rule, and Definition of Done (`docs/kanban-policies.md`). All repository files, code, commits, PRs, Jira cards, diagrams, and final deliverables must be written in English.

---

## 10. Assumptions, Constraints & Dependencies

### 10.1 Assumptions
- **`A-01` / `ASM-01` (Single Timezone & Same-Day Booking):** All `LocalDateTime` timestamps operate in a single campus local timezone (`Europe/Istanbul`) without timezone offset conversion; overnight bookings spanning midnight are disallowed.
- **`A-02` / `ASM-03` (Simulated Identity):** User identity and role are passed via `X-User-Id` and `X-User-Role` (`STUDENT`, `ADMIN`) without real university SSO or password management.
- **`A-03` / `ASM-02` (Synthetic Data Only):** All room codes (`SR-101`, `LAB-201`, etc.) and student IDs are synthetic test/seed records.
- **`ASM-04` (MVP Instant Confirmation):** Valid reservations enter `CONFIRMED` directly in `v0.1.0`; `PENDING_APPROVAL` remains dormant until `CR-01`.
- **`ASM-05` (Active Room Visibility):** `GET /api/rooms/available` returns only rooms with `active = true` and no overlapping active reservations.

### 10.2 Open Questions Log (Transparent Tracking)
- **`OQ-01` (Closed — Enacted in `CR-01` / `TDD-6` / `RES-14`):** `STUDENT` bookings for `LABORATORY` rooms enter `PENDING_APPROVAL` (blocking overlaps), while `ADMIN` approves (`CONFIRMED`) or rejects (`REJECTED`, slot released) via `PATCH /api/admin/reservations/{id}/approve|reject`. `STUDY_ROOM` and `ADMIN` lab bookings remain instant `CONFIRMED`.
- **`OQ-02` (Closed — Enacted in `CR-02` / `TDD-6` / `RES-14`):** `STUDENT` callers may cancel their own active reservation only when `now(clock) <= startTime - 15 min` (inclusive); `< 15 min` or past start returns `409 Conflict`, while `ADMIN` retains unconditional override authority.
- **`OQ-03` (Closed — `REV-01`):** Deactivating a room blocks new bookings (`409 Conflict`) and hides the room from availability queries while preserving existing bookings for admin review (`SYS-07`, `SYS-12`).
- **`OQ-04` (Closed — `REV-03`):** Attempting to cancel an already `CANCELLED` or `COMPLETED` reservation is rejected as an invalid state transition with `409 Conflict` (`SYS-10`, `FBS-02`).
- **`OQ-05` (Closed — Day 2 SRS Consolidation):** Missing or blank `X-User-Id` / `X-User-Role` headers return `403 Forbidden` uniformly across protected endpoints (aligned with `NFR-04` and `docs/api-contract.md`), while unrecognized role values return `400 Bad Request`.
- **`OQ-06` (Closed — Day 2 SRS Consolidation):** `POST /api/reservations` rejects past intervals (`startTime < LocalDateTime.now(clock)`) with `400 Bad Request` using an injectable `java.time.Clock` bean for deterministic TDD (`SYS-01`, `TDD-1`).

### 10.3 Constraints & Dependencies
- **Technical Constraints:** Java 21 (Eclipse Adoptium), **Spring Boot 4.2.1**, Maven Wrapper (`mvnw` / `mvnw.cmd`), JUnit 5, Mockito, AssertJ, MockMvc, JaCoCo `0.8.12`, H2 (test), PostgreSQL (Docker Compose), GitHub Actions CI.
- **Schedule Constraints:** MVP baseline `v0.1.0` targeted Day 4 (Dec 24), change-request & NFR release `v0.2.0` Day 6 (Dec 26), Code Freeze `v1.0.0` Day 8 (Dec 28, 17:30), final submission prior to Jan 1, 2027 23:59.
- **Dependencies:** All Day 2 requirements (`UR-01`–`UR-06`, `SYS-01`–`SYS-12`, `NFR-01`–`NFR-04`, `ORG-01`–`ORG-06`, `FBS-01`, `FBS-02`, Cancellation Decision Table) are consolidated on top of `RES-5` (`38c8273`), unlocking Day 3 parallel TDD (`RES-6` / `TDD-1`, `RES-7` / `TDD-3`, `RES-8` / `TDD-5`) and Day 3 UML/Scenario completion (`SRS.md` v1.0).

---

## 11. Change History & Document Control

> *Detailed impact analysis for approved change requests (`CR-01`, `CR-02`) is maintained in `docs/change-log.md`.*

| Version | Date | Author | Summary of Changes | Related CR / Tag |
| :--- | :--- | :--- | :--- | :--- |
| `0.1` | 2026-12-21 | Muhammet Topcu | Created initial Chapter 4-adapted SRS template. | `RES-3` |
| `0.2` | 2026-12-22 | Muhammet Topcu | Populated Sections 1–4, `UR-01`–`UR-06`, `SYS-09`–`SYS-12` (with Given–When–Then), Form-Based Spec #2 (`Cancel Reservation`), Cancellation Decision Table, Section 7, Section 9.1 (`REV-05` / `CAND-10`), and Section 10 aligned with `docs/requirement-review-record.md` (`REV-01`–`REV-06`) and `RES-5` (`38c8273`). | `RES-4` |
| `0.3` | 2026-12-22 | Muhammet Topcu | Integrated Samet Küçük's `SYS-05`–`SYS-08` (with full 10-column SRS metadata and Given–When–Then criteria) and Form-Based Spec #1 (`Create Reservation` / `FBS-01`) from merged PR #5 (`3055b4a`). | `RES-4` |
| `0.9` | 2026-12-22 | Muhammet Topcu | Consolidated Emir Karaduman's `SYS-01`–`SYS-04`, `NFR-01`–`NFR-04`, and `ORG-01`–`ORG-05` from merged PR #7 (`0e53f2d`); deduplicated `SYS-03` vs. `SYS-07`, locked `OQ-05` (`403` missing auth headers / `400` malformed role) and `OQ-06` (injectable `Clock` past-time guard), and unified `ORG-01`–`ORG-06`. Ready for Day 3 TDD and UML/Scenario additions (`v1.0`). | `RES-4` |
| `0.9.1` | 2026-12-23 | Emir Karaduman | Added Sequence Diagram #2 (Conflict / Rejection Path, Section 8.1.4) and Section 8.2 (High-Level Architecture, layer responsibilities, and 4 justified architectural trade-offs). | `RES-4` |
| `0.95` | 2026-12-23 | Muhammet Topcu | Added Detailed Scenario #3 (authorized cancellation, access protection, immediate slot re-booking), 4 core UML diagrams (`8.1.1` Use Case, `8.1.2` Core Domain Class, `8.1.3` Sequence #1 Normal Booking Flow, `8.1.5` Reservation Lifecycle State), and Section 8.3 model traceability & consistency baseline aligned with `RES-5`, `RES-6`, `RES-7`, and `RES-8` (`3cffe16`). | `RES-4` |
| `1.0` | 2026-12-23 | Muhammet Topcu & Samet Küçük | Integrated Samet Küçük's Detailed Scenarios #1–#2 (§6.4), merged Emir Karaduman's Sequence Diagram #2 (§8.1.4) & Architecture Trade-Offs (§8.2) from PR #12 (`c6dfdf4`), reconciled `NFR-04` / `SYS-06` / `dto` package notes, and finalized SRS `v1.0` baseline with zero remaining TBDs. | `RES-4` |
| `1.0.1` | 2026-12-24 | Muhammet Topcu | Synced SRS header Base Commit SHA with annotated MVP release tag `v0.1.0` (`214f903ea5de5d41d4aaf26a47b37b19680909d6`). | `RES-13` / `v0.1.0` |
| `1.1` | 2026-12-26 | Muhammet Topcu | Enacted `CR-01` (`LABORATORY` `PENDING_APPROVAL` + `ADMIN` approve/reject + `REJECTED`) and `CR-02` (15-min student cancellation cutoff via `Clock`) across §6.3 Decision Table, §6.4 Scenario #3, §8.1.1/8.1.2/8.1.3/8.1.5 UML diagrams, §8.3 Model Evolution, and §10.2 `OQ-01`/`OQ-02`. | `RES-14` / `CR-01`, `CR-02` |
| `1.1.1` | 2026-12-28 | Muhammet Topcu | Synced SRS header Base Commit SHA with annotated Code Freeze release tag `v1.0.0` (`b98861295ab468c1f53fcd090e2a819d61f8573e`, tag object `8530e10ba048768d9c6bc24ada266a60e1fb96e8`). | `RES-26` / `v1.0.0` |
| `1.1.2` | 2026-12-30 | Muhammet Topcu | Doc-only read-through polish: Mermaid 11 rendering fixes (`«include»` labels in §8.1.1, comma separators replacing `;` in §8.1.4 Note and §8.1.5 State labels) and updated §8.3 Cancellation Decision Table count to `8-rule` (`CR-02`). Zero requirement or code changes. | `RES-16` / `v1.0.0` |

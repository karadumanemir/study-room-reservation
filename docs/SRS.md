# Software Requirements Specification (SRS)
## Study Room & Laboratory Reservation System

| Field | Value |
| :--- | :--- |
| **Document Status** | Draft v0.3 *(Muhammet's & Samet's Day 2 sections consolidated; awaiting Emir's `SYS-01..04` & `NFR-01..04`)* |
| **Target Release Tag** | `v0.1.0` (MVP Baseline) → `v0.2.0` (Post-CR & NFR) → `v1.0.0` (Code Freeze) |
| **Base Commit SHA** | `3055b4a` (`RES-5` & PR #5 merged to `main`; to be updated at `v0.1.0` / `v1.0.0`) |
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
  - `NFR-01`–`NFR-04`: Measurable Non-Functional Requirements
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
- `docs/traceability-matrix.md` — End-to-End Requirement Traceability Matrix *(Day 4)*
- `docs/change-log.md` — Requirements Change Log (`CR-01`, `CR-02`) *(Day 5)*

---

## 2. Scope & System Boundary

### 2.1 Product Perspective & Boundary
The system is a standalone, layered RESTful backend built with **Java 21** and **Spring Boot 4.2.1** (`com.campus.reservation`) backed by Spring Data JPA (H2 in-memory for automated tests; PostgreSQL in Docker Compose runtime).

- **Inside the System Boundary:**
  - Study room and academic laboratory catalog listing and real-time slot availability querying.
  - Same-day reservation creation enforcing opening hours (`08:00–20:00`), duration limits (`30–120` minutes), active-room status, strict overlap prevention, adjacent-slot allowance, and atomic concurrency control.
  - Role- and ownership-based reservation cancellation (`STUDENT` owner or `ADMIN`) with invalid-state transition protection (`REV-03`), audit retention (`status = CANCELLED`), and immediate slot release.
  - Administrative reservation listing/filtering (`roomId`, `status`, `date`) and room activation/deactivation (`active = true | false`) preserving existing bookings (`REV-01`).
  - Operational health inspection via Spring Boot Actuator (`GET /actuator/health`).
- **Outside the System Boundary:**
  - Real institutional identity/SSO servers (replaced by fixed simulated HTTP headers `X-User-Id` and `X-User-Role`).
  - External email/SMS gateways, third-party calendar providers, and physical room door-lock/card-reader hardware.

### 2.2 Core MVP Capabilities
1. **Room & Laboratory Catalog and Availability Query:** List rooms with standardized metadata (`code`, `name`, `type`, `capacity`, `active`) and query active rooms available for a specified date and time interval.
2. **Reservation Creation & Temporal Validation:** Create same-day bookings strictly within `08:00–20:00` and `30–120` minutes inclusive.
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
| **`UR-01`** | A campus user **shall** be able to browse the room catalog (code, name, room type, capacity, active status) and query which active study rooms and laboratories are available for a specified date and time interval. | User / Functional (Product) | Elicitation #1 (`Q2`, `CAND-01`), Elicitation #2 (`DA-01`, `WF-01`, `E2-CAND-02`), Review (`REV-02`) | Enables students and staff to locate suitable open facilities before attempting to book. | High (MVP) | None | Approved | 1.0 | Unit & MockMvc Tests (`RES-7`), Integration Test #2, Acceptance Test #1 |
| **`UR-02`** | A campus user **shall** be able to reserve an active study room or laboratory for a valid same-day interval within campus opening hours (`08:00–20:00`) and duration bounds (`30–120` minutes) without overlapping existing active reservations, while being permitted to book adjacent back-to-back slots. | User / Functional (Product / Domain Policy) | Elicitation #1 (`Q1`, `Q3`, `CAND-02`–`04`, `CAND-06`), Elicitation #2 (`DA-02`, `DA-03`, `WF-02`–`04`), Review (`REV-02`, `REV-06`) | Enforces fair campus facility allocation, prevents scheduling conflicts, and avoids wasting turnaround time between consecutive sessions. | High (MVP) | `UR-01` | Approved | 1.0 | TDD Unit Tests (`RES-6`, `RES-7`), Integration Test #1, Acceptance Test #1 |
| **`UR-03`** | A student **shall** be able to cancel their own active reservation, and an administrator **shall** be able to cancel any active reservation, immediately releasing the time slot for subsequent bookings while blocking unauthorized or invalid-state cancellations. | User / Functional (Product / Authorization) | Elicitation #1 (`Q5`, `CAND-07`), Elicitation #2 (`DA-05`, `DA-06`, `WF-05`–`07`), Review (`REV-03`) | Prevents unauthorized deletion of peers' bookings and eliminates phantom occupancy when plans change. | High (MVP) | `UR-02` | Approved | 1.0 | TDD Unit Tests (`RES-8`), Integration Test #3, Acceptance Test #3 |
| **`UR-04`** | An administrator **shall** be able to view and filter all campus reservations by room, status, and date while denying access to non-admin users. | User / Functional (Product / Administrative) | Elicitation #1 (`Q6`, `CAND-08`), Elicitation #2 (`DA-07`, `WF-08`, `WF-09`), Review (`REV-01`) | Provides real-time operational oversight and audit visibility across active and cancelled bookings. | Medium-High (MVP) | `UR-02` | Approved | 1.0 | TDD Unit Tests (`RES-10`), Integration Test #2, Acceptance Test #2 |
| **`UR-05`** | An administrator **shall** be able to deactivate or reactivate any study room or laboratory so inactive rooms cannot accept new bookings while existing reservations remain preserved for administrative review. | User / Functional (Product / Operational) | Elicitation #1 (`Q6`, `CAND-06`, `CAND-08`, `OQ-03`), Elicitation #2 (`DA-07`, `WF-04`, `WF-10`), Review (`REV-01`) | Supports scheduled maintenance and departmental laboratory preparation without accidental bulk loss of existing bookings. | Medium-High (MVP) | `UR-01`, `UR-04` | Approved | 1.0 | TDD Unit Tests (`RES-10`), Integration Test #2, Acceptance Test #2 |
| **`UR-06`** | Campus users submitting simultaneous competing booking requests for the same room and overlapping time slot **shall** never cause a double-booking; at most one request shall succeed and competing requests shall receive a clear conflict error. | User / Functional & Reliability (Product) | Elicitation #1 (`Q4`, `CAND-05`), Elicitation #2 (`DA-04`, `WF-03`) | Eliminates peak-hour race-condition double-bookings observed in manual sign-up sheets (`RSK-01`). | High (MVP) | `UR-02` | Approved | 1.0 | Multi-Threaded TDD (`RES-9`), Integration Test #1, `NFR-01` Verification |

---

## 6. System Requirements (`SYS-01`–`SYS-12`)

### 6.1 Functional System Requirements Summary
- **`SYS-01`–`SYS-04`:** Opening hours, duration validation & concurrency *(Owner: Emir Karaduman — Pending Day 2 Step 4 consolidation)*
- **`SYS-05`–`SYS-08`:** Room catalog, availability queries, overlap/active-room booking validation & admin reservation listing *(Owner: Samet Küçük — Integrated from `docs/samet-sys-05-08-and-form-spec-1.md`)*
- **`SYS-09`–`SYS-12`:** Reservation cancellation authorization, existence & invalid-state transition enforcement, immediate slot release & admin room active/inactive policy *(Owner: Muhammet Topcu — Complete below)*

| ID | Statement | Classification | Source | Rationale | Priority | Dependencies | Status | Version | Verification Method |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| `SYS-01` | *[Pending Step 4 consolidation — Emir Karaduman]* | System / Functional | `UR-02`, `CAND-02` | *[TBD — Emir]* | High (MVP) | `RES-5` | Pending Merge | 0.2 | `TDD-1` (`RES-6`) |
| `SYS-02` | *[Pending Step 4 consolidation — Emir Karaduman]* | System / Functional | `UR-02`, `CAND-03` | *[TBD — Emir]* | High (MVP) | `RES-5` | Pending Merge | 0.2 | `TDD-1` (`RES-6`) |
| `SYS-03` | *[Pending Step 4 consolidation — Emir Karaduman]* | System / Functional | `UR-06`, `CAND-05` | *[TBD — Emir]* | High (MVP) | `SYS-01`, `SYS-02`, `SYS-06` | Pending Merge | 0.2 | `TDD-2` (`RES-9`) |
| `SYS-04` | *[Pending Step 4 consolidation — Emir Karaduman]* | System / Functional | `UR-06`, `CAND-05` | *[TBD — Emir]* | High (MVP) | `SYS-03` | Pending Merge | 0.2 | `TDD-2` (`RES-9`) |
| **`SYS-05`** | The system **shall** expose a room catalog endpoint (`GET /api/rooms`) returning each room's `id`, `code` (e.g., `SR-101`, `LAB-201`), `name`, `type` (`STUDY_ROOM` or `LABORATORY`), `capacity`, and `active` flag, and an availability endpoint (`GET /api/rooms/available?date=YYYY-MM-DD&start=HH:mm&end=HH:mm`) returning only **active** rooms (`active = true`) having no overlapping **active** reservations (`CONFIRMED`) in the requested interval (`CANCELLED` ignored). Missing, malformed, or inverted date/time query parameters (`end <= start`) **shall** be rejected with `400 Bad Request`. | System / Functional (Query) | `UR-01`, `CAND-01`, `E2-CAND-02`, `REV-02`, `REV-03` | Allows campus users to identify open, active facilities accurately before booking. | High (MVP) | `RES-5` (`RoomRepository.findByActiveTrue`, `ReservationRepository.findBusyRoomIds`) | Approved | 1.0 | `TDD-3` Unit & MockMvc Tests (`RES-7`), Integration Test #2 |
| **`SYS-06`** | When processing `POST /api/reservations`, the system **shall** reject the request with `409 Conflict` if any existing active reservation (`CONFIRMED`) for the same `roomId` overlaps the requested interval under the strict half-open formula `existing.startTime < requested.endTime && existing.endTime > requested.startTime`. Adjacent back-to-back intervals (`existing.endTime == requested.startTime` or `existing.startTime == requested.endTime`) **shall** be permitted, and `CANCELLED` reservations **shall** be ignored in overlap detection. | System / Functional (Domain Rule) | `UR-02`, `CAND-04`, Elicitation #1 (`Res-1`), `REV-03`, `REV-06` | Prevents overlapping bookings while maximizing room utilization via allowed back-to-back slots. | High (MVP) | `RES-5` (`ReservationRepository.existsOverlappingReservation`) | Approved | 1.0 | `TDD-3` Parameterized Unit & Repository Tests (`RES-7`) |
| **`SYS-07`** | Before creating a reservation via `POST /api/reservations`, the system **shall** verify that the requested `roomId` exists and is active. If no room matches `roomId`, the system **shall** return `404 Not Found`. If the room exists with `active = false`, the system **shall** return `409 Conflict` and persist no reservation. Deactivating a room **shall not** automatically delete or cancel existing future reservations (`REV-01`). | System / Functional (Validation) | `UR-02`, `UR-05`, `CAND-06`, `OQ-03` (Closed), `REV-01`, `REV-02` | Enforces referential integrity and maintenance closures without losing historical or existing future bookings. | High (MVP) | `RES-5` (`RoomRepository.findByIdForUpdate`) | Approved | 1.0 | `TDD-3` (`RES-7`), `TDD-4` (`RES-10`), Service & MockMvc Tests |
| **`SYS-08`** | The system **shall** expose `GET /api/admin/reservations` to allow users with header `X-User-Role: ADMIN` to list all reservations across all rooms (including reservations belonging to deactivated rooms) and optionally filter results by any combination of `roomId` (`Long`), `status` (`ReservationStatus`), and `date` (`YYYY-MM-DD`, mapped to `[date 00:00:00, date+1 00:00:00)`), ordered chronologically by `startTime` ascending. Requests from non-admin roles (`X-User-Role: STUDENT`) **shall** be rejected with `403 Forbidden`; invalid `status` enum or malformed `date` **shall** return `400 Bad Request`. | System / Functional (Admin Query) | `UR-04`, `CAND-08`, `REV-01` | Gives administrators targeted operational visibility and audit filtering across all campus bookings. | Medium-High (MVP) | `RES-5` (`ReservationRepository.findByAdminFilters`) | Approved | 1.0 | `TDD-4` Service & MockMvc Tests (`RES-10`, H2 & PostgreSQL), Integration Test #2 |
| **`SYS-09`** | When processing `DELETE /api/reservations/{id}`, the system **shall** authorize cancellation only if the request headers satisfy `X-User-Role == ADMIN` or (`X-User-Role == STUDENT` and `X-User-Id` matches `reservation.userId`). Any `STUDENT` attempting to cancel another user's reservation **shall** be rejected with `403 Forbidden` (`ForbiddenException`), leaving the reservation unchanged. Missing, blank, or invalid `X-User-Id` / `X-User-Role` headers **shall** be rejected with `400 Bad Request`. | System / Functional (Authorization) | `UR-03`, Elicitation #1 (`Q5`, `CAND-07`), Elicitation #2 (`DA-05`, `WF-05`, `WF-06`, `OQ-05`) | Prevents unauthorized students from tampering with peers' bookings while empowering administrators to intervene when needed. | High (MVP) | `RES-5` (`Reservation`, `UserRole`, `ForbiddenException`) | Approved | 1.0 | `TDD-5` Unit & MockMvc Tests (`RES-8`), Integration Test #3 |
| **`SYS-10`** | When processing `DELETE /api/reservations/{id}`, the system **shall** verify reservation existence and lifecycle eligibility. If no reservation exists with `{id}`, the system **shall** return `404 Not Found` (`ResourceNotFoundException`). If the reservation exists and the caller is authorized (`SYS-09`), but `reservation.status` is already `CANCELLED` or `COMPLETED`, the system **shall** reject the request as an invalid state transition with `409 Conflict` (`ConflictException`, per `REV-03`). | System / Functional (State Integrity) | `UR-03`, Elicitation #1 (`CAND-07`), Elicitation #2 (`OQ-04`), Review (`REV-03`) | Ensures deterministic lifecycle transitions and prevents silent no-op or illegal re-cancellation of completed/cancelled bookings. | High (MVP) | `SYS-09`, `RES-5` (`ResourceNotFoundException`, `ConflictException`) | Approved | 1.0 | `TDD-5` Unit & MockMvc Tests (`RES-8`), State Diagram Verification |
| **`SYS-11`** | Upon an authorized, valid-state cancellation via `DELETE /api/reservations/{id}`, the system **shall** transition `reservation.status` from `CONFIRMED` to `CANCELLED` (retaining the persisted row in `reservations` for audit rather than hard-deleting it), return `200 OK` with the updated reservation representation (`id`, `roomId`, `userId`, `startTime`, `endTime`, `status = CANCELLED`, `createdAt`), and immediately release the time interval `[startTime, endTime)` so the room appears in `GET /api/rooms/available` and accepts new `POST /api/reservations` requests for the same slot. | System / Functional (Domain Rule) | `UR-03`, Elicitation #1 (`Q5`, `CAND-07`), Elicitation #2 (`DA-06`, `WF-07`), Review (`REV-03`) | Guarantees immediate slot turnover while preserving cancellation history for administrative oversight (`GET /api/admin/reservations`). | High (MVP) | `SYS-05`, `SYS-06`, `SYS-09`, `SYS-10` | Approved | 1.0 | `TDD-5` Unit & MockMvc Tests (`RES-8`), Integration Test #3, Acceptance Test #3 |
| **`SYS-12`** | The system **shall** expose `PATCH /api/admin/rooms/{id}/status` accepting JSON body `{"active": true | false}` exclusively to callers with `X-User-Role: ADMIN`. Non-admin callers (`STUDENT`) **shall** receive `403 Forbidden`; missing, null, or non-boolean `active` payloads **shall** return `400 Bad Request`; a non-existent room `{id}` **shall** return `404 Not Found`. On valid update, the system **shall** persist `Room.active` and return `200 OK` with the updated `Room` representation. Per `REV-01` (`OQ-03`), setting `active = false` **shall** immediately exclude the room from `GET /api/rooms/available` and block new bookings (`409 Conflict` per `SYS-07`) while **preserving all existing reservations** untouched for admin inspection or manual cancellation. | System / Functional (Admin Policy) | `UR-05`, Elicitation #1 (`Q6`, `CAND-08`, `OQ-03`), Elicitation #2 (`DA-07`, `WF-08`, `WF-10`), Review (`REV-01`) | Supports maintenance and lab preparation closures safely without risking unintended bulk deletion of existing reservations. | Medium-High (MVP) | `SYS-05`, `SYS-07`, `SYS-08`, `RES-5` (`RoomRepository`) | Approved | 1.0 | `TDD-4` Unit & MockMvc Tests (`RES-10`), Integration Test #2, Acceptance Test #2 |

---

#### Acceptance Criteria (Given–When–Then), Boundaries & Error Outcomes

##### `SYS-01`–`SYS-04` *(Owner: Emir Karaduman)*
*[Pending Day 2 Step 4 consolidation from Emir Karaduman's `SYS-01`–`SYS-04` draft.]*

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

##### `SYS-07` — Room Existence & Active-State Validation on Reservation Creation *(Owner: Samet Küçük)*
1. **Given** no room exists with `id = 999`, **When** a student submits `POST /api/reservations` with `roomId = 999` and a valid time range, **Then** the system returns `404 Not Found`.
2. **Given** room `LAB-201` exists with `active = false`, **When** a student submits `POST /api/reservations` for `LAB-201` with a valid time range, **Then** the system returns `409 Conflict`.
3. **Given** room `SR-101` (`active = true`) already has a `CONFIRMED` future reservation, **When** an Admin sets `SR-101` to `active = false`, **Then** new bookings for `SR-101` return `409 Conflict` while the pre-existing `CONFIRMED` reservation remains visible in `GET /api/admin/reservations`.

##### `SYS-08` — Administrative Reservation Listing & Optional Filtering *(Owner: Samet Küçük)*
1. **Given** reservations exist across multiple rooms, dates, and statuses (`CONFIRMED`, `CANCELLED`), **When** an `ADMIN` calls `GET /api/admin/reservations` with no query parameters, **Then** the system returns `200 OK` with all reservations ordered by `startTime` ascending.
2. **Given** matching reservations exist, **When** an `ADMIN` calls `GET /api/admin/reservations?roomId=1&status=CONFIRMED&date=2026-12-24` (or passes only one filter such as `?status=CANCELLED`), **Then** the system returns `200 OK` with only reservations matching all supplied filters.
3. **Given** a request arrives with `X-User-Role: STUDENT`, **When** calling `GET /api/admin/reservations`, **Then** the system returns `403 Forbidden`.
4. **Given** a request supplies an invalid enum value for `status` or malformed `date`, **When** calling `GET /api/admin/reservations`, **Then** the system returns `400 Bad Request`.

##### `SYS-09` — Reservation Cancellation Authorization *(Owner: Muhammet Topcu)*
1. **Given** reservation `#10` exists with `userId = "student-01"` and `status = CONFIRMED`, **When** a client sends `DELETE /api/reservations/10` with headers `X-User-Id: student-01` and `X-User-Role: STUDENT`, **Then** the request is authorized and returns `200 OK` with `status = CANCELLED`.
2. **Given** reservation `#10` exists with `userId = "student-01"` and `status = CONFIRMED`, **When** an administrator sends `DELETE /api/reservations/10` with headers `X-User-Id: admin-01` and `X-User-Role: ADMIN`, **Then** the request is authorized (admin override) and returns `200 OK` with `status = CANCELLED`.
3. **Given** reservation `#10` exists with `userId = "student-01"` and `status = CONFIRMED`, **When** another student sends `DELETE /api/reservations/10` with headers `X-User-Id: student-02` and `X-User-Role: STUDENT`, **Then** the system returns `403 Forbidden` with an `ApiError` body, and reservation `#10` remains `CONFIRMED` in the database.
4. **Given** a client sends `DELETE /api/reservations/10` with a missing or blank `X-User-Id` header, a missing `X-User-Role` header, or an unrecognized role value (e.g., `X-User-Role: GUEST`), **When** the request is processed, **Then** the system returns `400 Bad Request` with an `ApiError` body and modifies no data.

##### `SYS-10` — Cancellation Existence & Valid State Transition Enforcement (`REV-03`) *(Owner: Muhammet Topcu)*
1. **Given** no reservation exists with `id = 9999`, **When** a `STUDENT` or `ADMIN` sends `DELETE /api/reservations/9999` with valid headers, **Then** the system returns `404 Not Found` with an `ApiError` body.
2. **Given** reservation `#11` exists with `userId = "student-01"` and `status = CANCELLED`, **When** `student-01` (`STUDENT`) or `admin-01` (`ADMIN`) sends `DELETE /api/reservations/11`, **Then** the system rejects the invalid state transition with `409 Conflict` (`ApiError`) and leaves the record unchanged.
3. **Given** reservation `#12` exists with `userId = "student-01"` and `status = COMPLETED`, **When** `student-01` (`STUDENT`) or `admin-01` (`ADMIN`) sends `DELETE /api/reservations/12`, **Then** the system rejects the invalid state transition with `409 Conflict` (`ApiError`) and leaves `status = COMPLETED` unchanged.
4. **Given** reservation `#11` exists with `userId = "student-01"` and `status = CANCELLED`, **When** unauthorized `student-02` (`STUDENT`) sends `DELETE /api/reservations/11`, **Then** the authorization check precedes the state check and returns `403 Forbidden` (preventing unauthorized state probing).

##### `SYS-11` — Soft Cancellation Persistence & Immediate Slot Release *(Owner: Muhammet Topcu)*
1. **Given** active room `SR-101` has a `CONFIRMED` reservation `#15` by `student-01` for `2026-12-24 10:00–11:00`, **When** `student-01` cancels `#15` via `DELETE /api/reservations/15`, **Then** the response is `200 OK` with JSON containing `id = 15`, `roomId`, `userId = "student-01"`, `startTime`, `endTime`, `status = "CANCELLED"`, and `createdAt`, and row `#15` still exists in `reservations` with `status = CANCELLED` (visible in `GET /api/admin/reservations?status=CANCELLED`).
2. **Given** reservation `#15` (`SR-101`, `2026-12-24 10:00–11:00`) has just been transitioned to `CANCELLED`, **When** any client calls `GET /api/rooms/available?date=2026-12-24&start=10:00&end=11:00`, **Then** `SR-101` immediately appears in the `200 OK` available room list.
3. **Given** reservation `#15` (`SR-101`, `2026-12-24 10:00–11:00`) has been `CANCELLED`, **When** `student-02` submits `POST /api/reservations` for `SR-101` on `2026-12-24 10:00–11:00`, **Then** the system accepts the booking with `201 Created` and persists a new `CONFIRMED` reservation for `student-02`.

##### `SYS-12` — Administrator Room Activation/Deactivation & Inactive-Room Policy (`REV-01`) *(Owner: Muhammet Topcu)*
1. **Given** room `LAB-201` (`id = 2`, `active = true`) exists and has a future `CONFIRMED` reservation `#20`, **When** an `ADMIN` sends `PATCH /api/admin/rooms/2/status` with body `{"active": false}`, **Then** the system returns `200 OK` with `LAB-201` showing `active = false`, `LAB-201` is excluded from `GET /api/rooms/available`, new `POST /api/reservations` for `LAB-201` return `409 Conflict`, AND pre-existing reservation `#20` remains `CONFIRMED` in `GET /api/admin/reservations`.
2. **Given** room `LAB-201` (`id = 2`, `active = false`) exists, **When** an `ADMIN` sends `PATCH /api/admin/rooms/2/status` with body `{"active": true}`, **Then** the system returns `200 OK` with `active = true`, and `LAB-201` again becomes eligible for availability queries and new bookings.
3. **Given** a caller supplies `X-User-Role: STUDENT`, **When** calling `PATCH /api/admin/rooms/2/status` with `{"active": false}`, **Then** the system returns `403 Forbidden` and leaves `Room.active` unchanged.
4. **Given** an `ADMIN` calls `PATCH /api/admin/rooms/2/status` with an empty body `{}`, `{"active": null}`, or malformed JSON (e.g., `{"active": "yes"}`), **When** validated, **Then** the system returns `400 Bad Request` (`ApiError`).
5. **Given** no room exists with `id = 999`, **When** an `ADMIN` calls `PATCH /api/admin/rooms/999/status` with `{"active": false}`, **Then** the system returns `404 Not Found` (`ApiError`).

---

### 6.2 Form-Based Specifications

#### Form-Based Specification #1: `Create Reservation` (`FBS-01`) *(Owner: Samet Küçük — Day 2)*

| Field | Specification |
| :--- | :--- |
| **Function** | `FBS-01` — `Create Reservation` (`POST /api/reservations`) |
| **Description** | Allows a campus user (`STUDENT` or `ADMIN`) to reserve an active study room or laboratory for a single same-day time interval while enforcing operating hours, duration limits, room availability, overlap rules, and atomic concurrency control. |
| **Related Requirements** | `UR-02`, `UR-06`, `SYS-01`, `SYS-02`, `SYS-03`, `SYS-04`, `SYS-06`, `SYS-07` (`RES-6`, `RES-7`, `RES-9`) |
| **Inputs** | **Headers:** `X-User-Id` (non-blank string, max 64 chars); `X-User-Role` (`STUDENT` or `ADMIN`).<br>**Body (JSON):** `roomId` (required, positive `Long`); `startTime` (required, ISO-8601 `YYYY-MM-DDTHH:mm`); `endTime` (required, ISO-8601 `YYYY-MM-DDTHH:mm`).<br>**Domain Constraints:** Same calendar date (`startTime.toLocalDate().equals(endTime.toLocalDate())`); `startTime >= 08:00` and `endTime <= 20:00` (`A-01`, `Europe/Istanbul`); `endTime > startTime`; duration `>= 30` min and `<= 120` min. |
| **Source** | Authenticated REST client supplying `X-User-Id` and `X-User-Role` (`STUDENT` or `ADMIN`) HTTP headers and JSON request body. *(Note: `userId` is always taken from `X-User-Id`, never trusted from request body.)* |
| **Outputs** | **Success (`201 Created`):** Persisted reservation DTO: `id`, `roomId`, `userId`, `startTime`, `endTime`, `status` (`CONFIRMED` in MVP baseline; `PENDING_APPROVAL` dormant until `CR-01`), and `createdAt`.<br>**Errors:** Frozen `ApiError` JSON (`timestamp`, `status`, `error`, `message`, `path`):<br>- **`400 Bad Request`:** Missing/malformed JSON, missing/invalid required headers (pending `MissingRequestHeaderException` addition noted in `RES-5` review), `endTime <= startTime`, cross-day booking, outside `08:00–20:00`, or duration `< 30` min or `> 120` min.<br>- **`404 Not Found`:** No `Room` exists with the given `roomId`.<br>- **`409 Conflict`:** Room exists with `active = false`, OR an overlapping active reservation exists (including when lost in a concurrent race). |
| **Destination** | Calling REST client (response payload) and persistent `reservations` relational table via `ReservationRepository` (H2 in tests / PostgreSQL in Docker). |
| **Action / Business Rules** | 1. Validate required headers, payload syntax, and non-null fields (`400` on failure).<br>2. Validate temporal rules (`SYS-01`, `SYS-02`): same calendar day, `startTime >= 08:00`, `endTime <= 20:00`, `endTime > startTime`, and `30 <= duration <= 120` minutes (`400` on failure).<br>3. Inside a `@Transactional` boundary, acquire a row-level pessimistic write lock via `RoomRepository.findByIdForUpdate(roomId)`.<br>4. Verify room exists (`404` otherwise) and `room.isActive() == true` (`409` otherwise) (`SYS-07`).<br>5. Check overlapping active reservations via `ReservationRepository.existsOverlappingReservation(roomId, startTime, endTime, activeStatuses)` using strict `<` / `>` boundaries (`SYS-06`; `409` if overlap exists).<br>6. Persist new `Reservation` with `userId = X-User-Id` and `status = CONFIRMED`, commit transaction, and return `201 Created`. |
| **Preconditions** | 1. Service and persistence layer (H2 in tests / PostgreSQL in Docker) are running.<br>2. Client provides valid `X-User-Id` and `X-User-Role` headers.<br>3. For success, the target `Room` exists with `active = true` and has no overlapping active reservation. |
| **Postconditions** | **On `201 Created`:** Exactly one new row is committed to `reservations` with `status = CONFIRMED` and `created_at` set.<br>**On `4xx` Failure:** Zero rows are inserted; database state remains unchanged (transaction rolled back). |
| **Side Effects / Error Outcomes** | The booked room no longer appears in `GET /api/rooms/available` for any interval overlapping `[startTime, endTime)`. Under simultaneous requests targeting the same `roomId`, `RoomRepository.findByIdForUpdate` (`PESSIMISTIC_WRITE`) serializes access inside a single `@Transactional` boundary so exactly one request commits (`201 Created`) and competing requests receive `409 Conflict`. |

##### Normal Flow (`201 Created`)
1. Client sends `POST /api/reservations` with valid `X-User-Id`, `X-User-Role`, and JSON body (`roomId`, `startTime`, `endTime`).
2. System validates required headers, payload syntax, and non-null fields.
3. System validates temporal rules (`SYS-01`, `SYS-02`): same calendar day, `startTime >= 08:00`, `endTime <= 20:00`, `endTime > startTime`, and `30 <= duration <= 120` minutes.
4. Within a database transaction, system acquires a pessimistic write lock on the target room via `RoomRepository.findByIdForUpdate(roomId)`.
5. System verifies the room exists (`404` otherwise) and is `active = true` (`409` otherwise) (`SYS-07`).
6. System checks for overlapping active reservations via `ReservationRepository.existsOverlappingReservation(roomId, startTime, endTime, activeStatuses)` using strict `<` / `>` boundaries (`SYS-06`).
7. Finding no overlap, system persists a new `Reservation` with `userId = X-User-Id`, `status = CONFIRMED`, and commits the transaction.
8. System returns `201 Created` with the created reservation payload.

##### Alternative & Error Flows
- **A1 — Invalid Time Window / Duration (`400 Bad Request`):** Step 3 fails for `07:59–09:00`, `19:00–20:01`, `23:30–00:30` (cross-day), `10:00–10:29` (29 min), `10:00–12:01` (121 min), or `11:00–10:00` (`end <= start`). No lock is acquired and no record is saved.
- **A2 — Non-Existent Room (`404 Not Found`):** Step 5 finds no row for `roomId`. Transaction ends cleanly with `ResourceNotFoundException` mapped to `404`.
- **A3 — Inactive Room (`409 Conflict`):** Step 5 finds `room.isActive() == false`. Transaction rolls back with `ConflictException` mapped to `409`.
- **A4 — Overlapping Reservation (`409 Conflict`):** Step 6 returns `true`. Transaction rolls back with `ConflictException` mapped to `409`.
- **A5 — Concurrent Race Condition (`1 x 201`, `N-1 x 409`):** Two or more threads call Step 4 simultaneously for the same `roomId` and overlapping slot. Thread 1 acquires `PESSIMISTIC_WRITE`, passes Step 6, inserts, and commits (`201`). Thread 2 waits until Thread 1 releases the lock, re-runs Step 6, observes Thread 1's committed row, and returns `409 Conflict`. *(Multi-threaded verification belongs to Emir's `RES-9` / `TDD-2`.)*

##### Quick Boundary Reference Table (for Day 3 `TDD-1` / `TDD-3`)

| Case | Interval / Input | Expected Status | Rule Verified |
| :--- | :--- | :---: | :--- |
| Opening lower bound | `08:00–08:30` (30 min) | `201 Created` | `SYS-01`, `SYS-02` |
| Closing upper bound | `18:00–20:00` (120 min) | `201 Created` | `SYS-01`, `SYS-02` |
| Just before open | `07:59–08:30` | `400 Bad Request` | `SYS-01` |
| Just after close | `19:30–20:01` | `400 Bad Request` | `SYS-01` |
| Just under min duration | `10:00–10:29` (29 min) | `400 Bad Request` | `SYS-02` |
| Just over max duration | `10:00–12:01` (121 min) | `400 Bad Request` | `SYS-02` |
| Adjacent after existing `10:00–11:00` | `11:00–12:00` | `201 Created` | `SYS-06` (`REV-06`) |
| Overlapping existing `10:00–11:00` | `10:30–11:30` | `409 Conflict` | `SYS-06` (`REV-06`) |
| Inactive room (`active = false`) | Valid `10:00–11:00` | `409 Conflict` | `SYS-07` (`REV-01`) |
| Missing room (`id = 999`) | Valid `10:00–11:00` | `404 Not Found` | `SYS-07` (`REV-02`) |

---

#### Form-Based Specification #2: `Cancel Reservation` (`FBS-02`) *(Owner: Muhammet Topcu — Day 2)*

| Field | Specification |
| :--- | :--- |
| **Function** | `FBS-02` — `Cancel Reservation` (`DELETE /api/reservations/{id}`) |
| **Description** | Enables the reservation owner (`STUDENT`) or an `ADMIN` to cancel an active (`CONFIRMED`) reservation by its unique ID, transitioning its status to `CANCELLED`, preserving the row for administrative audit, and immediately releasing the room time slot for subsequent availability searches and bookings. |
| **Related Requirements** | `UR-03`, `SYS-09`, `SYS-10`, `SYS-11`, `REV-03` (`RES-8` / `TDD-5`) |
| **Inputs** | **Path Variable:** `id` (`Long`, positive numeric reservation ID).<br>**Headers:** `X-User-Id` (required, non-blank string, max 64 chars); `X-User-Role` (required, `UserRole` enum: `STUDENT` or `ADMIN`).<br>**Request Body:** None. |
| **Source** | Authenticated REST client acting on behalf of a `University Student` (`STUDENT`) or `Library / Lab Administrator` (`ADMIN`). |
| **Outputs** | **Success (`200 OK`):** JSON representation of the updated reservation (`id`, `roomId`, `userId`, `startTime`, `endTime`, `status = "CANCELLED"`, `createdAt`).<br>**Errors:** Frozen `ApiError` JSON (`timestamp`, `status`, `error`, `message`, `path`):<br>- **`400 Bad Request`:** Missing/blank `X-User-Id`, missing/invalid `X-User-Role`, or non-numeric `{id}` path variable.<br>- **`404 Not Found`:** No `Reservation` record matches `{id}`.<br>- **`403 Forbidden`:** Caller has `X-User-Role: STUDENT` and `X-User-Id` does not match `reservation.userId`.<br>- **`409 Conflict` (`REV-03`):** Reservation exists and caller is authorized, but `reservation.status` is already `CANCELLED` or `COMPLETED` (invalid state transition). *(Note: `docs/api-contract.md` §4 `DELETE` line to be synced with `409 Conflict` upon team sign-off.)* |
| **Destination** | Calling REST client (response payload) and persistent `reservations` relational table via `ReservationRepository` (H2 in tests / PostgreSQL in Docker). |
| **Action / Business Rules** | 1. Validate required headers (`X-User-Id` non-blank; `X-User-Role` in `{STUDENT, ADMIN}`) and numeric path ID (`400 Bad Request` on failure).<br>2. Execute inside a `@Transactional` service boundary: look up reservation via `ReservationRepository.findById(id)`; if absent, throw `ResourceNotFoundException` (`404 Not Found`).<br>3. Check cancellation authority: permit iff `role == UserRole.ADMIN` OR `reservation.getUserId().equals(callerUserId)`; otherwise throw `ForbiddenException` (`403 Forbidden`).<br>4. Validate lifecycle transition (`REV-03`): permit cancellation only when `reservation.getStatus() == ReservationStatus.CONFIRMED` *(and `PENDING_APPROVAL` once activated by `CR-01`)*. If `status` is `CANCELLED` or `COMPLETED`, throw `ConflictException` (`409 Conflict`).<br>5. Set `reservation.setStatus(ReservationStatus.CANCELLED)`, save via `ReservationRepository.save(reservation)`, and return `200 OK` with the updated DTO. |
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
- **A1 — Missing/Invalid Identity Headers or Malformed Path ID (`400 Bad Request`):** Step 2 rejects missing/blank `X-User-Id`, unknown `X-User-Role`, or non-numeric `{id}` before hitting the database.
- **A2 — Unknown Reservation ID (`404 Not Found`):** Step 3 finds no matching row; `ResourceNotFoundException` maps to `404` (`ApiError`).
- **A3 — Unauthorized Student (`403 Forbidden`):** Step 4 detects `X-User-Role == STUDENT` and `X-User-Id != reservation.userId`; `ForbiddenException` maps to `403` (`ApiError`), and the reservation stays untouched.
- **A4 — Already Cancelled or Completed (`409 Conflict`, `REV-03`):** Step 5 detects `status == CANCELLED` or `status == COMPLETED`; `ConflictException` maps to `409` (`ApiError`), preserving the existing terminal status.

##### Quick Boundary Reference Table (for Day 3 `TDD-5` / `RES-8`)

| Test Case | Caller (`X-User-Role` / `X-User-Id`) | Target Reservation State | Expected Status | Post-Condition |
| :--- | :--- | :--- | :---: | :--- |
| Owner cancels active booking | `STUDENT` / `student-01` | `#10`, owner `student-01`, `CONFIRMED` | `200 OK` | `status = CANCELLED`; slot immediately re-bookable |
| Admin cancels any active booking | `ADMIN` / `admin-01` | `#10`, owner `student-01`, `CONFIRMED` | `200 OK` | `status = CANCELLED`; slot immediately re-bookable |
| Different student attempts cancel | `STUDENT` / `student-02` | `#10`, owner `student-01`, `CONFIRMED` | `403 Forbidden` | Record remains `CONFIRMED` |
| Non-existent reservation ID | `STUDENT` or `ADMIN` | `#9999` (does not exist) | `404 Not Found` | No DB change |
| Re-cancelling already cancelled booking | `STUDENT` (owner) or `ADMIN` | `#11`, `CANCELLED` | `409 Conflict` | Remains `CANCELLED` (`REV-03`) |
| Cancelling completed booking | `STUDENT` (owner) or `ADMIN` | `#12`, `COMPLETED` | `409 Conflict` | Remains `COMPLETED` (`REV-03`) |
| Unauthorized student on cancelled booking | `STUDENT` / `student-02` | `#11`, owner `student-01`, `CANCELLED` | `403 Forbidden` | Auth evaluated before state transition |
| Missing/blank auth header | *(missing `X-User-Id` or invalid role)* | `#10`, `CONFIRMED` | `400 Bad Request` | Rejected before service execution |

---

### 6.3 Decision Table — Cancellation Authority & State Transition Rules *(Owner: Muhammet Topcu — Day 2)*

Evaluation order is strictly deterministic: **(1) Header/Input Validity → (2) Existence → (3) Role/Ownership Authorization → (4) Lifecycle State Eligibility**.

| Condition / Action | Rule 1 | Rule 2 | Rule 3 | Rule 4 | Rule 5 | Rule 6 |
| :--- | :---: | :---: | :---: | :---: | :---: | :---: |
| **C1:** Valid `X-User-Id` & `X-User-Role` headers? | No | Yes | Yes | Yes | Yes | Yes |
| **C2:** Reservation `{id}` exists? | — | No | Yes | Yes | Yes | Yes |
| **C3:** Requester role & ownership? | — | — | `STUDENT` (Non-Owner) | Owner or `ADMIN` | `STUDENT` (Owner) | `ADMIN` (Any) |
| **C4:** Current status is active (`CONFIRMED`)? *(MVP Baseline)* | — | — | — | No (`CANCELLED` / `COMPLETED`) | Yes (`CONFIRMED`) | Yes (`CONFIRMED`) |
| **A1: Transition `status` → `CANCELLED` & release slot?** | No | No | No | No | **Yes** | **Yes** |
| **A2: HTTP Status & Exception** | **`400 Bad Request`** | **`404 Not Found`** (`ResourceNotFoundException`) | **`403 Forbidden`** (`ForbiddenException`) | **`409 Conflict`** (`ConflictException`, `REV-03`) | **`200 OK`** (Owner Cancel) | **`200 OK`** (Admin Override) |

> **Planned Post-MVP Extension Notes (Tracked for Day 5–6 `CR-01` / `CR-02`):**
> - **`CR-01` (Laboratory Approval / `PENDING_APPROVAL`):** If activated, condition **C4** expands to `CONFIRMED` or `PENDING_APPROVAL` as cancellable active states (Rule 5 & Rule 6 permit cancelling pending lab requests).
> - **`CR-02` (Cancellation Cutoff Window):** If approved on Day 5, an additional condition **C5 (`Current time < startTime - cutoff`)** will apply to Rule 5 (`STUDENT` Owner): cancelling inside the cutoff window will be rejected (`409 Conflict`), whereas Rule 6 (`ADMIN`) will retain emergency override authority (`200 OK`). This table and the State Diagram will be updated alongside `TDD-6` when `CR-01`/`CR-02` are enacted.

---

### 6.4 Detailed Scenarios

#### Detailed Scenario #1 *(Owner: Samet Küçük — Day 3)*
- **Initial Conditions:** *[TBD — Day 3]*
- **Normal Flow:** *[TBD — Day 3]*
- **Exceptions:** *[TBD — Day 3]*
- **Concurrency Note:** *[TBD — Day 3]*
- **Final State:** *[TBD — Day 3]*

#### Detailed Scenario #2 *(Owner: Samet Küçük — Day 3)*
- **Initial Conditions:** *[TBD — Day 3]*
- **Normal Flow:** *[TBD — Day 3]*
- **Exceptions:** *[TBD — Day 3]*
- **Concurrency Note:** *[TBD — Day 3]*
- **Final State:** *[TBD — Day 3]*

#### Detailed Scenario #3 *(Owner: Muhammet Topcu — Day 3)*
- **Initial Conditions:** *[TBD — Day 3]*
- **Normal Flow:** *[TBD — Day 3]*
- **Exceptions:** *[TBD — Day 3]*
- **Concurrency Note:** *[TBD — Day 3]*
- **Final State:** *[TBD — Day 3]*

---

## 7. External & API Interfaces

- **REST API Contract:** Canonical endpoints, request/response payloads, entities, enums, and HTTP status codes (`200`, `201`, `400`, `403`, `404`, `409`) are frozen in `docs/api-contract.md`. Error responses follow the standardized `ApiError` JSON record (`timestamp`, `status`, `error`, `message`, `path`) implemented in `com.campus.reservation.exception.GlobalExceptionHandler` (`RES-5`).
  - *Contract Sync Items Identified in Day 2 Review:* (a) Add `409 Conflict` (already `CANCELLED` or `COMPLETED`, `REV-03`) to `DELETE /api/reservations/{id}` in `docs/api-contract.md` upon team sign-off; (b) map `MissingRequestHeaderException` to `400 Bad Request` in `GlobalExceptionHandler` (noted during `RES-5` review).
- **Authentication / Authorization Interface:** Simulated HTTP headers `X-User-Id` (non-blank string, max 64 chars) and `X-User-Role` (`STUDENT` or `ADMIN`). For `POST /api/reservations`, `userId` is always derived from `X-User-Id`, never trusted from request payloads.
- **Database Interface:** Spring Data JPA over H2 in-memory (`jdbc:h2:mem:reservationdb`) for automated unit/integration tests and PostgreSQL in Docker Compose runtime (`rooms` and `reservations` tables with composite index `idx_reservations_room_time` on `(room_id, start_time, end_time)` and pessimistic locking via `RoomRepository.findByIdForUpdate`).
- **Operational Interface:** Spring Boot Actuator `GET /actuator/health` returning `200 OK` (`{"status": "UP"}`) for liveness and Docker Compose healthchecks.

---

## 8. System Models & High-Level Architecture

### 8.1 Required UML Diagrams
1. **Use Case Diagram** *(Owner: Muhammet Topcu — Day 3)* — *[TBD: System boundary, actors (`Student`, `Administrator`), and core use cases.]*
2. **Core Domain Class Diagram** *(Owner: Muhammet Topcu — Day 3)* — *[TBD: Domain entities (`Room`, `Reservation`, enums), key attributes, methods, and multiplicities — excluding framework boilerplate.]*
3. **Sequence Diagram #1 — Normal Booking Flow** *(Owner: Muhammet Topcu — Day 3)* — *[TBD]*
4. **Sequence Diagram #2 — Conflict / Failure Path** *(Owner: Emir Karaduman — Day 3)* — *[TBD]*
5. **State Diagram — `Reservation` Lifecycle** *(Owner: Muhammet Topcu — Day 3)* — *[TBD: Valid states (`CONFIRMED`, `CANCELLED`, `COMPLETED`, plus `PENDING_APPROVAL` for `CR-01`), transition triggers, guards, invalid transition rejections (`REV-03`), and post-CR updates.]*

### 8.2 High-Level Architecture & Justified Trade-Offs *(Owner: Emir Karaduman — Day 3)*
- **Component Responsibilities & Layering:** *[TBD — Day 3]*
- **Architectural Trade-Off #1:** *[TBD — Day 3]*
- **Architectural Trade-Off #2:** *[TBD — Day 3]*

### 8.3 Model Evolution & Consistency Notes
*[TBD — Document how diagrams trace to requirements and how models evolved after `CR-01`/`CR-02`.]*

---

## 9. Non-Functional Requirements (`NFR-01`–`NFR-04`)

> *Owner: Emir Karaduman (Day 2) — Each NFR specifies an observable metric, threshold, workload, data size, environment, and verification method (`REV-04`). Pending Step 4 consolidation from Emir's draft.*

| ID | Statement | Category | Metric & Threshold | Workload / Data Size / Environment | Source | Priority | Status | Version | Verification Method |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| `NFR-01` | *[Pending Step 4 consolidation — Emir]* | *[TBD]* | *[TBD]* | *[TBD]* | `UR-06`, `CAND-09`, `REV-04` | High | Pending Merge | 0.2 | *[TBD]* |
| `NFR-02` | *[Pending Step 4 consolidation — Emir]* | *[TBD]* | *[TBD]* | *[TBD]* | `UR-01`, `CAND-09`, `REV-04` | High | Pending Merge | 0.2 | *[TBD]* |
| `NFR-03` | *[Pending Step 4 consolidation — Emir]* | *[TBD]* | *[TBD]* | *[TBD]* | `CAND-09`, `REV-04` | Medium-High | Pending Merge | 0.2 | *[TBD]* |
| `NFR-04` | *[Pending Step 4 consolidation — Emir]* | *[TBD]* | *[TBD]* | *[TBD]* | `CAND-09`, `REV-04` | Medium-High | Pending Merge | 0.2 | *[TBD]* |

### 9.1 Organizational & Development Requirements (`REV-05` / `CAND-10`)
Per Independent Requirement Review decision **`REV-05`**, process and engineering quality rules (`CAND-10`) are documented separately from functional product requirements:
1. **Kanban Flow Control:** All work is managed on the Jira Kanban board (`RES-*`) obeying WIP limits (`Ready [3]`, `In Progress [3]`, `Review [2]`), explicit entry/exit and blocked policies, Cycle Time (`In Progress → Done`), and Definition of Done (`docs/kanban-policies.md`).
2. **Test-Driven Development & Git History Integrity (`RSK-03`):** Core business rules (`TDD-1`–`TDD-6`) must follow verifiable Red–Green–Refactor cycles on short-lived feature branches (`feat/RES-<id>-*`), merged strictly via **Merge Commit ONLY** (Squash Merge disabled) with raw test logs archived in `docs/evidence/tdd/`.
3. **Peer Review & Continuous Integration:** Every PR to `main` requires at least **1 substantive peer review approval** and a green GitHub Actions `build-and-test` pipeline check.
4. **Core Code Coverage Target:** Core business logic in `com.campus.reservation.service` must achieve **≥80% JaCoCo line coverage** (verified on `v0.2.0` and `v1.0.0`, with documented scope and exclusions).
5. **Data Privacy & Transparency:** Only synthetic room/user seed data may be stored or committed; no real personal data or secrets are permitted. All simulated client sessions and AI tool assistance (`docs/ai-usage-log.md`) must be transparently disclosed.
6. **Language Consistency:** All repository files, commit messages, PR descriptions/comments, Jira cards, diagrams, and final deliverables must be written in English.

---

## 10. Assumptions, Constraints & Dependencies

### 10.1 Assumptions
- **`A-01` / `ASM-01` (Single Timezone & Same-Day Booking):** All `LocalDateTime` timestamps operate in a single campus local timezone (`Europe/Istanbul`) without timezone offset conversion; overnight bookings spanning midnight are disallowed.
- **`A-02` / `ASM-03` (Simulated Identity):** User identity and role are passed via `X-User-Id` and `X-User-Role` (`STUDENT`, `ADMIN`) without real university SSO or password management.
- **`A-03` / `ASM-02` (Synthetic Data Only):** All room codes (`SR-101`, `LAB-201`, etc.) and student IDs are synthetic test/seed records.
- **`ASM-04` (MVP Instant Confirmation):** Valid reservations enter `CONFIRMED` directly in `v0.1.0`; `PENDING_APPROVAL` remains dormant until `CR-01`.
- **`ASM-05` (Active Room Visibility):** `GET /api/rooms/available` returns only rooms with `active = true` and no overlapping active reservations.

### 10.2 Open Questions Tracked Transparently
- **`OQ-01` (Open — Day 5 Client Checkpoint):** Whether `LABORATORY` bookings should require `PENDING_APPROVAL` or a daily per-student booking quota (`CR-01` candidate).
- **`OQ-02` (Open — Day 5 Client Checkpoint):** Whether students should face a pre-start cancellation cutoff window while `ADMIN` keeps override rights (`CR-02` candidate).
- **`OQ-03` (Closed — `REV-01`):** Resolved; deactivating a room blocks new bookings (`409 Conflict`) and hides the room from availability queries while preserving existing bookings for admin review.
- **`OQ-04` (Closed — `REV-03`):** Resolved; attempting to cancel an already `CANCELLED` or `COMPLETED` reservation is rejected as an invalid state transition (`409 Conflict`).
- **`OQ-05` (Pending Implementation Sync):** Missing/blank `X-User-Id` or invalid `X-User-Role` returns `400 Bad Request` (pending `MissingRequestHeaderException` handler addition noted in `RES-5` review).
- **`OQ-06` (Pending Sync with Emir Karaduman):** Confirm whether MVP `POST /api/reservations` enforces a past-timestamp guard (using injectable `Clock`) or validates only opening hours (`08:00–20:00`) and duration (`30–120` min) in `TDD-1`.

### 10.3 Constraints & Dependencies
- **Technical Constraints:** Java 21 (Eclipse Adoptium), **Spring Boot 4.2.1**, Maven Wrapper (`mvnw` / `mvnw.cmd`), JUnit 5, Mockito, AssertJ, MockMvc, JaCoCo `0.8.12`, H2 (test), PostgreSQL (Docker Compose), GitHub Actions CI.
- **Schedule Constraints:** MVP baseline `v0.1.0` targeted Day 4 (Dec 24), change-request & NFR release `v0.2.0` Day 6 (Dec 26), Code Freeze `v1.0.0` Day 8 (Dec 28, 17:30), final submission prior to Jan 1, 2027 23:59.
- **Cross-Team Dependencies:** Final Day 2 Step 4 consolidation of `docs/SRS.md` awaits only Emir Karaduman's `SYS-01`–`SYS-04` and `NFR-01`–`NFR-04` specifications (Samet Küçük's `SYS-05`–`SYS-08` and `FBS-01` from PR #5 `3055b4a` are now integrated). Day 3 parallel TDD (`RES-6`, `RES-7`, `RES-8`) is unlocked by `RES-5` (`38c8273`) on `main`.

---

## 11. Change History & Document Control

> *Detailed impact analysis for approved change requests (`CR-01`, `CR-02`) is maintained in `docs/change-log.md`.*

| Version | Date | Author | Summary of Changes | Related CR / Tag |
| :--- | :--- | :--- | :--- | :--- |
| `0.1` | 2026-12-21 | Muhammet Topcu | Created initial Chapter 4-adapted SRS template. | `RES-3` |
| `0.2` | 2026-12-22 | Muhammet Topcu | Populated Sections 1–4, `UR-01`–`UR-06`, `SYS-09`–`SYS-12` (with Given–When–Then), Form-Based Spec #2 (`Cancel Reservation`), Cancellation Decision Table, Section 7, Section 9.1 (`REV-05` / `CAND-10`), and Section 10 aligned with `docs/requirement-review-record.md` (`REV-01`–`REV-06`) and `RES-5` (`38c8273`). | `RES-4` |
| `0.3` | 2026-12-22 | Muhammet Topcu | Integrated Samet Küçük's `SYS-05`–`SYS-08` (with full 10-column SRS metadata and Given–When–Then criteria) and Form-Based Spec #1 (`Create Reservation` / `FBS-01`) from merged PR #5 (`3055b4a`). | `RES-4` |

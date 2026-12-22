# Software Requirements Specification (SRS)
## Study Room & Laboratory Reservation System

| Field | Value |
| :--- | :--- |
| **Document Status** | Template (Draft v0.1) |
| **Target Release Tag** | `TBD` (`v0.1.0` → `v0.2.0` → `v1.0.0`) |
| **Base Commit SHA** | `TBD` |
| **Maintainer** | Muhammet Topcu (with contributions from Emir & Samet) |
| **Reference Structure** | Ian Sommerville, *Software Engineering* Chapter 4 (educational adaptation) & ISO/IEC/IEEE 29148:2018 principles |

---

## 1. Introduction

### 1.1 Purpose
*[TBD — State the purpose of this SRS, intended audience (team, simulated client, instructor), and how it evolves iteratively across releases.]*

### 1.2 Document Conventions
- Mandatory requirement language uses **shall**; optional/recommended statements use **should** or **may**.
- Requirement ID conventions:
  - `UR-XX`: User Requirements
  - `SYS-XX`: System Requirements (Functional)
  - `NFR-XX`: Measurable Non-Functional Requirements
  - `CR-XX`: Approved Change Requests

### 1.3 References
- `docs/proposal.md` — Project Proposal
- `docs/api-contract.md` — Fixed REST API, Package & Entity Naming Contract
- `docs/traceability-matrix.md` — End-to-End Requirement Traceability Matrix
- `docs/change-log.md` — Requirements Change Log
- `docs/kanban-policies.md` — Workflow Policies, WIP Limits & Definition of Done
- `docs/stakeholders-and-risks.md` — Simulated Client Profile, Stakeholder Register & Risk Register

---

## 2. Scope & System Boundary

### 2.1 Product Perspective & Boundary
*[TBD — Describe the system boundary, core workflow, and separation from external university systems.]*

### 2.2 Core MVP Capabilities
1. *[TBD]*
2. *[TBD]*
3. *[TBD]*
4. *[TBD]*
5. *[TBD]*

### 2.3 Explicitly Deferred Features (Out of Scope)
1. *[TBD]*
2. *[TBD]*
3. *[TBD]*

---

## 3. Stakeholders & User Classes

| Stakeholder Role | Category (Direct / Indirect / Operator) | Goals | Authority & Responsibilities |
| :--- | :--- | :--- | :--- |
| *[TBD]* | *[TBD]* | *[TBD]* | *[TBD]* |

---

## 4. Glossary

| Term | Definition |
| :--- | :--- |
| **Active Reservation** | *[TBD]* |
| **Adjacent Interval** | *[TBD — e.g., `10:00–11:00` and `11:00–12:00`]* |
| **Overlapping Interval** | *[TBD — `start1 < end2 && start2 < end1`]* |
| **Room / Laboratory** | *[TBD]* |
| **Slot** | *[TBD]* |

---

## 5. User Requirements (`UR-01`–`UR-06`)

> *Owner: Muhammet (Day 2)*  
> *Mandatory metadata fields per course guide: ID, Statement, Classification (Level + Nature + Domain/Org note), Source, Rationale, Priority, Dependencies, Status, Version, Verification Method.*

| ID | Statement | Classification | Source | Rationale | Priority | Dependencies | Status | Version | Verification Method |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| `UR-01` | *[TBD]* | User / Functional | *[TBD]* | *[TBD]* | *[TBD]* | None | Draft | 0.1 | *[TBD]* |
| `UR-02` | *[TBD]* | User / Functional | *[TBD]* | *[TBD]* | *[TBD]* | *[TBD]* | Draft | 0.1 | *[TBD]* |
| `UR-03` | *[TBD]* | User / Functional | *[TBD]* | *[TBD]* | *[TBD]* | *[TBD]* | Draft | 0.1 | *[TBD]* |
| `UR-04` | *[TBD]* | User / Functional | *[TBD]* | *[TBD]* | *[TBD]* | *[TBD]* | Draft | 0.1 | *[TBD]* |
| `UR-05` | *[TBD]* | User / Functional | *[TBD]* | *[TBD]* | *[TBD]* | *[TBD]* | Draft | 0.1 | *[TBD]* |
| `UR-06` | *[TBD]* | User / Functional | *[TBD]* | *[TBD]* | *[TBD]* | *[TBD]* | Draft | 0.1 | *[TBD]* |

---

## 6. System Requirements (`SYS-01`–`SYS-12`)

### 6.1 Functional System Requirements Summary
- **`SYS-01`–`SYS-04`:** Opening hours, duration validation & concurrency *(Owner: Emir — Day 2)*
- **`SYS-05`–`SYS-08`:** Availability queries, overlap prevention & admin controls *(Owner: Samet — Day 2)*
- **`SYS-09`–`SYS-12`:** Cancellation, authorization, slot release & status transitions *(Owner: Muhammet — Day 2)*

| ID | Statement | Classification | Source | Rationale | Priority | Dependencies | Status | Version | Verification Method |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| `SYS-01` | The system shall reject any reservation request whose start time is before `08:00`, whose end time is after `20:00`, or where `endTime <= startTime`, returning HTTP `400 Bad Request` with a structured error payload. | System / Functional (Domain Rule) | `docs/proposal.md` (`CRQ-01`); `docs/api-contract.md` | Enforces campus library and laboratory daily operating hours and prevents malformed or zero/negative intervals. | Must Have | `UR-02` | Draft | 0.1 | Automated Unit & MockMvc Tests (`TDD-1`) |
| `SYS-02` | The system shall accept reservation requests only when the duration (`endTime - startTime`) is between `30` and `120` minutes inclusive, rejecting shorter or longer requests with HTTP `400 Bad Request`. | System / Functional (Domain Rule) | `docs/proposal.md` (`CRQ-01`); `docs/api-contract.md` | Prevents trivial micro-bookings and monopolization of shared study rooms and laboratories during peak hours. | Must Have | `SYS-01` | Draft | 0.1 | Automated Unit & MockMvc Tests (`TDD-1`) |
| `SYS-03` | When processing `POST /api/reservations`, the system shall verify that the target `roomId` exists (otherwise returning HTTP `404 Not Found`) and that the room is active (`active = true`, otherwise returning HTTP `409 Conflict`) before creating a reservation. | System / Functional (Domain Rule) | `docs/api-contract.md`; `docs/proposal.md` Section 4.1 | Prevents bookings against non-existent rooms or rooms temporarily deactivated by administrators for maintenance. | Must Have | `UR-02` | Draft | 0.1 | Automated Unit & Integration Tests (`TDD-1`) |
| `SYS-04` | Under simultaneous competing reservation requests for the same room and overlapping time intervals, the system shall serialize access via transactional pessimistic write locking (`PESSIMISTIC_WRITE`) so that at most one request succeeds (`201 Created`) and all competing overlapping requests are rejected with HTTP `409 Conflict`. | System / Functional (Concurrency & Integrity) | `docs/proposal.md` Section 4.1 & `RSK-01`; `docs/api-contract.md` | Eliminates race-condition double-bookings when multiple students submit requests for the same slot at the exact same moment. | Must Have | `SYS-01`, `SYS-02`, `SYS-03`, `SYS-06` | Draft | 0.1 | Multithreaded JUnit 5 Integration Test (`TDD-2`) |
| `SYS-05` | *[TBD — Samet]* | System / Functional | *[TBD]* | *[TBD]* | *[TBD]* | *[TBD]* | Draft | 0.1 | *[TBD]* |
| `SYS-06` | *[TBD — Samet]* | System / Functional | *[TBD]* | *[TBD]* | *[TBD]* | *[TBD]* | Draft | 0.1 | *[TBD]* |
| `SYS-07` | *[TBD — Samet]* | System / Functional | *[TBD]* | *[TBD]* | *[TBD]* | *[TBD]* | Draft | 0.1 | *[TBD]* |
| `SYS-08` | *[TBD — Samet]* | System / Functional | *[TBD]* | *[TBD]* | *[TBD]* | *[TBD]* | Draft | 0.1 | *[TBD]* |
| `SYS-09` | *[TBD — Muhammet]* | System / Functional | *[TBD]* | *[TBD]* | *[TBD]* | *[TBD]* | Draft | 0.1 | *[TBD]* |
| `SYS-10` | *[TBD — Muhammet]* | System / Functional | *[TBD]* | *[TBD]* | *[TBD]* | *[TBD]* | Draft | 0.1 | *[TBD]* |
| `SYS-11` | *[TBD — Muhammet]* | System / Functional | *[TBD]* | *[TBD]* | *[TBD]* | *[TBD]* | Draft | 0.1 | *[TBD]* |
| `SYS-12` | *[TBD — Muhammet]* | System / Functional | *[TBD]* | *[TBD]* | *[TBD]* | *[TBD]* | Draft | 0.1 | *[TBD]* |

#### Acceptance Criteria (Given–When–Then), Boundaries & Error Outcomes

##### `SYS-01` — Opening Hours & Time Order Validation
- **Boundary values:** Valid lower bound `08:00` (accepted), invalid `07:59` (rejected); valid upper bound `20:00` (accepted), invalid `20:01` (rejected); `startTime == endTime` or `endTime < startTime` (rejected).
- **Given** an active room `R1` exists, **When** a student submits `POST /api/reservations` for `08:00–09:00` or `19:00–20:00`, **Then** the request passes opening-hours validation and returns `201 Created` (assuming no overlap).
- **Given** an active room `R1` exists, **When** a student submits `POST /api/reservations` for `07:30–08:30`, `19:30–20:30`, or `14:00–13:00`, **Then** the system returns `400 Bad Request` with a structured JSON error message and persists no record.

##### `SYS-02` — Booking Duration Limits (`30–120` Minutes)
- **Boundary values:** `29` min (rejected), `30` min (accepted), `120` min (accepted), `121` min (rejected).
- **Given** an active room `R1` exists within `08:00–20:00`, **When** a student requests `10:00–10:30` (`30` min) or `10:00–12:00` (`120` min), **Then** the request passes duration validation and returns `201 Created` (assuming no overlap).
- **Given** an active room `R1` exists within `08:00–20:00`, **When** a student requests `10:00–10:29` (`29` min) or `10:00–12:01` (`121` min), **Then** the system returns `400 Bad Request` and persists no record.

##### `SYS-03` — Room Existence & Active Status Enforcement
- **Error outcomes:** Missing `roomId` -> `404 Not Found`; existing room with `active = false` -> `409 Conflict`.
- **Given** no room exists with ID `999`, **When** a student submits a valid booking request for `roomId = 999`, **Then** the system returns `404 Not Found` and persists no record.
- **Given** room `R2` exists with `active = false`, **When** a student submits a valid booking request for `R2`, **Then** the system returns `409 Conflict` indicating the room is inactive and persists no record.

##### `SYS-04` — Concurrent Reservation Serialization
- **Error outcome:** Exactly one winning thread receives `201 Created`; all losing threads targeting overlapping intervals receive `409 Conflict`.
- **Given** an active room `R1` has no reservations on `2026-12-24`, **When** two or more concurrent requests are submitted simultaneously for `R1` from `10:00` to `11:00`, **Then** database row locking serializes the transactions so exactly one `CONFIRMED` reservation is persisted (`201 Created`) and all competing requests fail cleanly with `409 Conflict`.

##### `SYS-05`–`SYS-08` *(Owner: Samet — Day 2)*
*[TBD — Samet]*

##### `SYS-09`–`SYS-12` *(Owner: Muhammet — Day 2)*
*[TBD — Muhammet]*

---

### 6.2 Form-Based Specifications

#### Form-Based Specification #1: `Create Reservation` *(Owner: Samet — Day 2)*
- **Function:** `Create Reservation`
- **Description:** *[TBD]*
- **Inputs:** *[TBD]*
- **Source:** *[TBD]*
- **Outputs:** *[TBD]*
- **Destination:** *[TBD]*
- **Action / Business Rules:** *[TBD]*
- **Preconditions:** *[TBD]*
- **Postconditions:** *[TBD]*
- **Side Effects / Error Outcomes:** *[TBD]*

#### Form-Based Specification #2: `Cancel Reservation` *(Owner: Muhammet — Day 2)*
- **Function:** `Cancel Reservation`
- **Description:** *[TBD]*
- **Inputs:** *[TBD]*
- **Source:** *[TBD]*
- **Outputs:** *[TBD]*
- **Destination:** *[TBD]*
- **Action / Business Rules:** *[TBD]*
- **Preconditions:** *[TBD]*
- **Postconditions:** *[TBD]*
- **Side Effects / Error Outcomes:** *[TBD]*

---

### 6.3 Decision Table — Cancellation Authority & Approval Rules *(Owner: Muhammet — Day 2)*

| Condition / Action | Rule 1 | Rule 2 | Rule 3 | Rule 4 |
| :--- | :---: | :---: | :---: | :---: |
| Reservation exists? | *[TBD]* | *[TBD]* | *[TBD]* | *[TBD]* |
| Reservation is active (`CONFIRMED`)? | *[TBD]* | *[TBD]* | *[TBD]* | *[TBD]* |
| Requester is owner or `ADMIN`? | *[TBD]* | *[TBD]* | *[TBD]* | *[TBD]* |
| **Action / HTTP Outcome** | *[TBD]* | *[TBD]* | *[TBD]* | *[TBD]* |

---

### 6.4 Detailed Scenarios

#### Detailed Scenario #1 *(Owner: Samet — Day 3)*
- **Initial Conditions:** *[TBD]*
- **Normal Flow:** *[TBD]*
- **Exceptions:** *[TBD]*
- **Concurrency Note:** *[TBD]*
- **Final State:** *[TBD]*

#### Detailed Scenario #2 *(Owner: Samet — Day 3)*
- **Initial Conditions:** *[TBD]*
- **Normal Flow:** *[TBD]*
- **Exceptions:** *[TBD]*
- **Concurrency Note:** *[TBD]*
- **Final State:** *[TBD]*

#### Detailed Scenario #3 *(Owner: Muhammet — Day 3)*
- **Initial Conditions:** *[TBD]*
- **Normal Flow:** *[TBD]*
- **Exceptions:** *[TBD]*
- **Concurrency Note:** *[TBD]*
- **Final State:** *[TBD]*

---

## 7. External & API Interfaces

- **REST API Contract:** Refer to `docs/api-contract.md` for canonical endpoints, DTOs, HTTP status codes, and error payload schema.
- **Authentication / Authorization Interface:** *[TBD — Simulated header-based user ID and role (`STUDENT`, `ADMIN`).]*
- **Database Interface:** *[TBD — Spring Data JPA over H2 (tests) and PostgreSQL (Docker).]*
- **Operational Interface:** *[TBD — Spring Boot Actuator `/actuator/health`.]*

---

## 8. System Models & High-Level Architecture

### 8.1 Required UML Diagrams
1. **Use Case Diagram** *(Owner: Muhammet — Day 3)* — *[TBD: System boundary, actors (`Student`, `Administrator`), and core use cases.]*
2. **Core Domain Class Diagram** *(Owner: Muhammet — Day 3)* — *[TBD: Domain entities (`Room`, `Reservation`, enums), key attributes, methods, and multiplicities — excluding framework boilerplate.]*
3. **Sequence Diagram #1 — Normal Booking Flow** *(Owner: Muhammet — Day 3)* — *[TBD]*
4. **Sequence Diagram #2 — Conflict / Failure Path** *(Owner: Emir — Day 3)* — *[TBD]*
5. **State Diagram — `Reservation` Lifecycle** *(Owner: Muhammet — Day 3)* — *[TBD: Valid states, transition triggers, guards, and updates after `CR-01`/`CR-02`.]*

### 8.2 High-Level Architecture & Justified Trade-Offs *(Owner: Emir — Day 3)*
- **Component Responsibilities & Layering:** *[TBD]*
- **Architectural Trade-Off #1:** *[TBD]*
- **Architectural Trade-Off #2:** *[TBD]*

### 8.3 Model Evolution & Consistency Notes
*[TBD — Document how diagrams relate to requirements and how they evolved after requirement changes (`CR-01`/`CR-02`).]*

---

## 9. Non-Functional Requirements (`NFR-01`–`NFR-04`)

> *Owner: Emir (Day 2) — Each product NFR specifies an observable metric, quantitative threshold, workload, data size, execution environment, and verification method.*

| ID | Statement | Category | Metric & Threshold | Workload / Data Size / Environment | Source | Priority | Status | Version | Verification Method |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| `NFR-01` | The system shall serve availability queries (`GET /api/rooms/available`) and reservation creations (`POST /api/reservations`) within acceptable interactive latency under normal campus load. | Product / Performance (Latency) | 95th percentile (`p95`) response time `<= 250 ms` and `0%` unexpected `5xx` errors | 20 concurrent HTTP requests over a dataset of `50` rooms and `1,000` synthetic reservations running locally in Docker Compose (Spring Boot `4.2.1`, Java 21, PostgreSQL) on a standard dev machine | `docs/proposal.md` Section 3.1 | High | Draft | 0.1 | Automated HTTP benchmark/timing test archived in `docs/evidence/nfr/` |
| `NFR-02` | The system shall preserve strict reservation data integrity with zero overlapping active bookings under concurrent write contention. | Product / Reliability & Data Integrity | `0` overlapping `CONFIRMED` records per room (`0%` double-booking anomaly rate; `1` `201 Created` and `N-1` `409 Conflict`) | `10` simultaneous competing threads targeting the same room and overlapping slot; tested against H2 (CI) and PostgreSQL (Docker Compose) | `docs/proposal.md` `RSK-01`; `docs/stakeholders-and-risks.md` | Must Have | Draft | 0.1 | Multithreaded JUnit 5 concurrency test (`TDD-2`) & Integration Test #1 |
| `NFR-03` | The containerized service shall start predictably and expose a responsive operational health endpoint for deployment and rollback verification. | Product / Operability & Availability | Cold container startup to healthy state `<= 20 s`; `GET /actuator/health` returns HTTP `200 OK` (`{"status":"UP"}`) in `<= 100 ms` | Single-node Docker Compose stack (`app` + `postgres`) initialized with synthetic seed data (`10+` rooms) on local host | `docs/proposal.md` Section 3.2 & 7; `docs/kanban-policies.md` Section 5 | High | Draft | 0.1 | Docker Compose startup timing & `curl` healthcheck verification logged in `docs/evidence/nfr/` |
| `NFR-04` | The system shall enforce role-based and ownership-based access control on all protected endpoints without leaking internal stack traces. | Product / Security (Access Control) | `100%` of unauthorized requests (non-owner `STUDENT` cancellations, `STUDENT` or missing-header calls to `/api/admin/**`) rejected with `403 Forbidden`, `0` unauthorized DB mutations, and `0` stack traces in responses | Full negative authorization test matrix covering `DELETE /api/reservations/{id}`, `GET /api/admin/reservations`, and `PATCH /api/admin/rooms/{id}/status` in H2/MockMvc and GitHub Actions CI | `docs/api-contract.md`; `docs/proposal.md` (`CRQ-03`) | Must Have | Draft | 0.1 | Automated JUnit 5 + MockMvc authorization test suite (`TDD-4`, `TDD-5`) |

### 9.1 Organizational & Development Requirements
Unlike the product NFRs above (which measure runtime system behavior), the following **organizational and process requirements** govern how the team builds, verifies, and delivers the software:

- **Version Control & Peer Review (`ORG-01`):** Direct pushes to `main` are blocked; every change must enter via a Pull Request with at least **1 substantive peer approval** and **Merge Commit ONLY** (Squash Merge disabled to preserve attributable TDD Red–Green–Refactor commit hashes).
- **Continuous Integration Gate (`ORG-02`):** The GitHub Actions `build-and-test` pipeline (JDK 21 Temurin + `./mvnw -B clean test`) must pass green before any PR can merge, and test/coverage artifacts must be uploaded on every run.
- **Automated Test Coverage (`ORG-03`):** Core business logic packages (`service` and domain validation rules) shall achieve **>= 80% line coverage** measured by JaCoCo before `v0.2.0` and `v1.0.0` releases.
- **Synthetic Data & Academic Honesty (`ORG-04`):** All database seed scripts, test fixtures, and simulated client records shall use strictly synthetic data (zero real student PII or fabricated external organizational claims).
- **Documentation & Traceability (`ORG-05`):** Every requirement (`UR-*`, `SYS-*`, `NFR-*`, `CR-*`) must remain traceable to code modules and automated tests in `docs/traceability-matrix.md` and aligned with `docs/api-contract.md`.

---

## 10. Assumptions, Constraints & Dependencies

### 10.1 Assumptions
- *[TBD — e.g., All timestamps operate in a single campus local timezone; synthetic seed data is used.]*

### 10.2 Constraints & Dependencies
- *[TBD — e.g., Java 21, Spring Boot 4.2.1, Docker Compose local execution, simulated authentication headers.]*

---

## 11. Change History & Document Control

> *Detailed impact analysis for approved change requests (`CR-01`, `CR-02`) is maintained in `docs/change-log.md`.*

| Version | Date | Author | Summary of Changes | Related CR / Tag |
| :--- | :--- | :--- | :--- | :--- |
| `0.1` | 2026-12-21 | Muhammet Topcu | Created initial Chapter 4-adapted SRS template. | `RES-3` |
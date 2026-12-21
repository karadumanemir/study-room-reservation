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
| `SYS-01` | *[TBD — Emir]* | System / Functional | *[TBD]* | *[TBD]* | *[TBD]* | *[TBD]* | Draft | 0.1 | *[TBD]* |
| `SYS-02` | *[TBD — Emir]* | System / Functional | *[TBD]* | *[TBD]* | *[TBD]* | *[TBD]* | Draft | 0.1 | *[TBD]* |
| `SYS-03` | *[TBD — Emir]* | System / Functional | *[TBD]* | *[TBD]* | *[TBD]* | *[TBD]* | Draft | 0.1 | *[TBD]* |
| `SYS-04` | *[TBD — Emir]* | System / Functional | *[TBD]* | *[TBD]* | *[TBD]* | *[TBD]* | Draft | 0.1 | *[TBD]* |
| `SYS-05` | *[TBD — Samet]* | System / Functional | *[TBD]* | *[TBD]* | *[TBD]* | *[TBD]* | Draft | 0.1 | *[TBD]* |
| `SYS-06` | *[TBD — Samet]* | System / Functional | *[TBD]* | *[TBD]* | *[TBD]* | *[TBD]* | Draft | 0.1 | *[TBD]* |
| `SYS-07` | *[TBD — Samet]* | System / Functional | *[TBD]* | *[TBD]* | *[TBD]* | *[TBD]* | Draft | 0.1 | *[TBD]* |
| `SYS-08` | *[TBD — Samet]* | System / Functional | *[TBD]* | *[TBD]* | *[TBD]* | *[TBD]* | Draft | 0.1 | *[TBD]* |
| `SYS-09` | *[TBD — Muhammet]* | System / Functional | *[TBD]* | *[TBD]* | *[TBD]* | *[TBD]* | Draft | 0.1 | *[TBD]* |
| `SYS-10` | *[TBD — Muhammet]* | System / Functional | *[TBD]* | *[TBD]* | *[TBD]* | *[TBD]* | Draft | 0.1 | *[TBD]* |
| `SYS-11` | *[TBD — Muhammet]* | System / Functional | *[TBD]* | *[TBD]* | *[TBD]* | *[TBD]* | Draft | 0.1 | *[TBD]* |
| `SYS-12` | *[TBD — Muhammet]* | System / Functional | *[TBD]* | *[TBD]* | *[TBD]* | *[TBD]* | Draft | 0.1 | *[TBD]* |

#### Acceptance Criteria (Given–When–Then), Boundaries & Error Outcomes
*[TBD — Add Given–When–Then acceptance criteria, boundary conditions, exceptions, and error outcomes for `SYS-01` through `SYS-12`.]*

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

> *Owner: Emir (Day 2) — Each NFR must specify an observable metric, threshold, workload, data size, environment, and verification method.*

| ID | Statement | Category | Metric & Threshold | Workload / Data Size / Environment | Source | Priority | Status | Version | Verification Method |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| `NFR-01` | *[TBD]* | *[TBD]* | *[TBD]* | *[TBD]* | *[TBD]* | *[TBD]* | Draft | 0.1 | *[TBD]* |
| `NFR-02` | *[TBD]* | *[TBD]* | *[TBD]* | *[TBD]* | *[TBD]* | *[TBD]* | Draft | 0.1 | *[TBD]* |
| `NFR-03` | *[TBD]* | *[TBD]* | *[TBD]* | *[TBD]* | *[TBD]* | *[TBD]* | Draft | 0.1 | *[TBD]* |
| `NFR-04` | *[TBD]* | *[TBD]* | *[TBD]* | *[TBD]* | *[TBD]* | *[TBD]* | Draft | 0.1 | *[TBD]* |

### 9.1 Organizational & Development Requirements
*[TBD — Distinguish process/development requirements (e.g., peer review, CI passing, ≥80% core line coverage, synthetic-only test data) from product requirements.]*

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
# Project Proposal: Study Room & Laboratory Reservation System

- **Course:** Software Engineering Semester Project (2026 Fall)
- **Selected Topic:** Topic 1 — Study Room and Laboratory Reservation
- **Version:** 0.1 (Draft)
- **Date:** December 21, 2026
- **Team Members:** Emir Karaduman, Samet Küçük, Muhammet Topcu

---

## 1. Team Members, Accountabilities & Method Rationale

### 1.1 Team Roles
Every member contributes to requirements, automated tests (TDD), implementation, and peer code reviews alongside their coordination responsibilities:

| Member | Coordination Ownership | Core Technical & TDD Focus |
| :--- | :--- | :--- |
| **Emir Karaduman** | GitHub repository, branch protection, GitHub Actions CI, Docker/Compose, releases (`v0.1.0`–`v1.0.0`), `SETUP.md`, rollback demo | `SYS-01`–`SYS-04`, `NFR-01`–`NFR-04`, Sequence #2, Architecture trade-offs, `TDD-1` (opening hours & duration), `TDD-2` (concurrency) |
| **Samet Küçük** | Jira Kanban board, WIP limits, policies, DoD, flow metrics, bottleneck & process improvements, client/stakeholder & risk records | Elicitation #1, Independent Review, `SYS-05`–`SYS-08`, Form Spec #1, Scenarios #1–#2, `TDD-3` (availability & overlap), `TDD-4` (admin view) |
| **Muhammet Topcu** | `proposal.md`, Chapter 4 `SRS.md`, Traceability Matrix, Change Log (`CR-01`/`CR-02`), TDD Evidence, Quick-Start Guide, Final Report merger, Evidence Index | Elicitation #2, `UR-01`–`UR-06`, `SYS-09`–`SYS-12`, Form Spec #2, Decision Table, Scenario #3, 4 UML diagrams, `TDD-5` (cancellation & auth), `TDD-6` (rule change) |

### 1.2 Why Kanban?
We selected **Kanban** as our primary process method for a 3-person team (aligned with the course rule of 3–5 students for Kanban) working under a compressed delivery schedule. Instead of introducing artificial fixed-length Sprints, Kanban supports continuous flow, visual bottleneck detection, explicit entry/exit and blocked policies, and measurable flow control.

- **Workflow Columns:** `Backlog` → `Ready [WIP: 3]` → `In Progress [WIP: 3]` → `Review [WIP: 2]` → `Done`
- **Cycle Time Definition:** Measured strictly from the moment a work item enters `In Progress` until it reaches `Done`.
- **Engineering Practices:** Test-Driven Development (Red–Green–Refactor), peer code reviews, and Continuous Integration run continuously within the `In Progress` and `Review` stages rather than in a separate late testing phase.

---

## 2. Simulated Client Profile, Feedback & Independent Review Plan

### 2.1 Simulated Client Profile
> **Transparency Note:** This project uses an explicitly identified **simulated client** rather than an external organization. No meetings or statements will be presented as real organizational evidence.

- **Role:** University Library & Academic Laboratory Operations Coordinator (Simulated Client)
- **Operating Context:** Manages shared campus study rooms and computer/engineering laboratories used daily by undergraduate and graduate students between `08:00` and `20:00`.
- **Primary Goals:** Eliminate double-bookings caused by manual/spreadsheet sign-ups, enforce fair room duration limits, maintain reliable cancellation rules so unused rooms are released promptly, and gain visibility into active bookings and room availability.

### 2.2 Feedback & Independent Review Plan
- **Client Feedback Cadence:** Scheduled simulated client checkpoints (initial elicitation, mid-project change request approval for `CR-01`/`CR-02`, and final acceptance review). Every session records date, participants, questions, findings, assumptions, and decisions. Unresolved questions are logged explicitly rather than silently assumed.
- **Independent Requirement Review:** Before finalizing the requirements baseline, the team will conduct a documented independent review with a peer from another course team (or designated role-player) to evaluate validity, consistency, completeness, realism, and verifiability.

---

## 3. Problem Statement, Expected Value, System Boundary & Feasibility

### 3.1 Problem & Expected Value
Campus study rooms and laboratories frequently experience scheduling conflicts, unauthorized cancellations, and unfair monopolization of peak time slots when managed informally. Our system delivers a reliable, rule-enforced RESTful reservation backend that guarantees conflict-free allocations, handles simultaneous booking attempts safely, enforces role-based cancellation authority, and gives administrators real-time control over rooms and reservations.

### 3.2 System Boundary & Interfaces
- **Inside the Boundary:** Room and laboratory catalog management, real-time slot availability querying, reservation creation with validation and concurrency control, authorized reservation cancellation with slot release, administrator filtering/management, and operational health checks (`/actuator/health`).
- **Interfaces:** JSON-over-HTTP REST API (defined in `docs/api-contract.md`), header-based simulated role/user identity (`STUDENT` / `ADMIN`), and relational persistence via JPA (H2 for automated tests, PostgreSQL in Docker Compose).

### 3.3 Feasibility Assessment
- **Technical & Team Capability:** All team members have university coursework experience in Java, Spring Boot, SQL, Git, and automated testing.
- **Data & Infrastructure:** Uses synthetic room/reservation seed data and local Docker Compose packaging, avoiding external cloud spend or institutional IT dependencies.
- **External Integrations:** Real university SSO, physical door locks, and email gateways are simulated or excluded to fit the project window cleanly.

---

## 4. Product Scope

### 4.1 Minimum Viable Product (5 Core Capabilities)
1. **Room & Laboratory Availability Query:** Check active rooms and open time slots for a specified date and interval.
2. **Reservation Creation & Core Validation:** Create bookings strictly within opening hours (`08:00–20:00`) and allowed duration limits (`30–120 minutes`).
3. **Overlap Prevention & Concurrency Control:** Reject overlapping time intervals (while permitting adjacent slots such as `10:00–11:00` and `11:00–12:00`) and guarantee that simultaneous competing requests for the same room never double-book.
4. **Authorized Cancellation & Slot Release:** Allow only the booking owner or an administrator to cancel a reservation, immediately releasing the time slot for new bookings.
5. **Administrator View & Room Management:** Enable administrators to list/filter reservations, cancel any booking, and toggle room active/inactive status.

### 4.2 Explicitly Deferred Features (Out of Scope)
1. **External Calendar Synchronization:** Two-way sync with Google Calendar, Outlook, or iCal feeds.
2. **Complex Recurring Reservations:** Automated weekly/monthly series bookings with exception rules.
3. **Production Identity & Notification Services:** Real university SSO/LDAP integration, real SMTP email/SMS reminders, and physical card-reader/door-lock hardware integration.

### 4.3 Plausible Change Challenge
After the initial MVP baseline (`v0.1.0`), the system is prepared to accommodate a rule-level requirement change (e.g., introducing a daily booking quota / approval requirement for laboratory rooms as `CR-01`, and a cancellation cutoff window as `CR-02`) driven through updated tests and regression verification.

---

## 5. Stakeholders

| Stakeholder Role | Relationship to System | Goals | Potential Conflicts | Decision Authority | Contact / Engagement |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **Library / Lab Administrator** *(Simulated Client & Operator)* | Directly operates and administers the system | Prevent double-bookings, enforce fair usage, disable rooms under maintenance, oversee active reservations | Strict booking limits and admin controls may conflict with students' desire for maximum flexibility | Approves scope, business rules, change requests (`CR-01`/`CR-02`), and final acceptance | Scheduled simulated client elicitation, CR review, and acceptance checkpoints |
| **University Student** *(Primary End User)* | Directly queries availability, books, and cancels own reservations | Quickly find open study rooms, book adjacent or flexible slots, cancel plans easily without friction | Wants longer sessions and last-minute cancellations, conflicting with fair access and lab policies | Provides usability feedback; no authority to override institutional rules | Represented via scenarios, wireframe review (Elicitation #2), and acceptance tests |
| **Academic Department Coordinator** *(Indirectly Affected Stakeholder)* | Does not operate the booking UI directly, but relies on lab readiness and fair allocation | Ensure laboratories remain available for scheduled academic needs and are not monopolized by single groups | Prioritizes lab preservation and approval controls over open self-service access | Advises on lab policy rules and maintenance blackout needs through the Administrator | Reflected in document analysis (Elicitation #2) and policy constraints |

---

## 6. Initial Risk Register

*(Aligned with `docs/stakeholders-and-risks.md`. Reviewed at mid-project checkpoint Day 5 and prior to Code Freeze Day 8.)*

| Risk ID | Risk Description | Owner | Likelihood | Impact | Mitigation / Contingency Plan | Status |
| :---: | :--- | :---: | :---: | :---: | :--- | :---: |
| **RSK-01** | **Concurrency & Double-Booking Race Condition:** Two simultaneous requests attempt to book the same room and overlapping time slot, leading to conflicting persisted records. | Emir | High | High | Enforce `@Transactional` with pessimistic database locking (`PESSIMISTIC_WRITE`) or an atomic DB constraint; verify via multi-threaded TDD (`RES-9`) and Integration Test #1. | Open |
| **RSK-02** | **API & Domain Naming Mismatch:** Parallel feature branches (`RES-6`, `RES-7`, `RES-8`, `RES-10`) diverge on endpoint paths, entity/DTO field names, roles, or HTTP error codes. | Emir | Medium | High | Freeze fixed endpoints, enums, DTOs, and status codes (`400/403/404/409`) in `docs/api-contract.md` on Day 1 and merge the shared domain skeleton (`RES-5`) before Day 3 TDD starts. | Open |
| **RSK-03** | **Loss of Attributable TDD Commit History:** Accidental squash merging or rebasing erases Red–Green–Refactor commit hashes required for assessment evidence. | Muhammet | Medium | High | Disable Squash Merge in GitHub settings (Merge Commit ONLY, configured by Emir on Day 1), save raw Red/Green test outputs in `docs/evidence/tdd/`, and audit hashes in `docs/tdd-evidence.md`. | Mitigated (Day 1) |
| **RSK-04** | **Review Column Bottleneck / WIP Breach:** Pull Requests accumulate in `Review`, inflating Cycle Time and delaying dependent tasks. | Samet | Medium | Medium | Enforce `Review [WIP:2]` limit strictly, monitor Jira Work Item Age daily, prioritize reviewing open PRs before pulling new work, and introduce a PR review checklist if delays arise. | Open |
| **RSK-05** | **Scope Creep Under Tight Schedule:** Adding deferred features (e.g., external calendar sync, recurring bookings, complex UI) threatens core TDD, CI, and documentation quality before Code Freeze (Dec 28). | Muhammet | Medium | High | Strictly bound the MVP to the 5 core capabilities in `docs/proposal.md` and `docs/SRS.md`; reject unapproved additions unless formally logged and evaluated in `docs/change-log.md`. | Open |
---

## 7. Technology Stack & Planned Toolchain

- **Language & Framework:** Java 21, Spring Boot 4.2.1 (`Web`, `Data JPA`, `Validation`, `Actuator`)
- **Base Package:** `com.campus.reservation`
- **Build & Test Automation:** Maven (`mvnw`), JUnit 5, Mockito, AssertJ, MockMvc, JaCoCo (target: ≥80% line coverage on core business logic)
- **Databases:** H2 in-memory database (automated test suite), PostgreSQL (Docker Compose runtime with synthetic seed data)
- **Work Management:** Jira Kanban board (`RES-*` work items, WIP limits, flow metrics)
- **Version Control & Reviews:** Git & GitHub (`main` branch protection, short-lived `feat/RES-<id>-*` branches, Merge Commit only, mandatory peer review + green CI)
- **CI/CD & Packaging:** GitHub Actions (`.github/workflows/ci.yml`), multi-stage `Dockerfile`, `docker-compose.yml`, `/actuator/health`
- **Documentation:** Versioned Markdown in repository (`docs/`) exported to PDF/DOCX for submission

---

## 8. Preliminary Requirements Artifacts

### 8.1 Three Candidate Requirements
1. **CRQ-01 (Opening Hours & Duration):** The system shall only accept reservation requests whose start and end times fall within `08:00` to `20:00` and whose duration is between `30` and `120` minutes inclusive.
2. **CRQ-02 (Non-Overlapping Allocation):** The system shall reject any reservation request that overlaps with an existing active reservation for the same room, while allowing adjacent non-overlapping bookings.
3. **CRQ-03 (Cancellation Authorization):** The system shall allow an active reservation to be cancelled only by the student who created it or by an administrator, immediately freeing the room slot for subsequent bookings.

### 8.2 Preliminary Scenario — Overlapping Booking Rejection
- **Initial Condition:** Study Room A (`active = true`) has an existing `CONFIRMED` reservation owned by Student S1 from `10:00` to `11:00` on `2026-12-24`.
- **Trigger:** Student S2 submits a reservation request for Study Room A from `10:30` to `11:30` on the same date.
- **System Behavior:** The system validates opening hours and duration (both valid), checks existing active bookings for Study Room A, detects an interval overlap (`10:00 < 11:30 && 10:30 < 11:00`), rejects the request with HTTP `409 Conflict`, and returns a clear error message.
- **Final State:** Student S1's original reservation (`10:00–11:00`) remains unchanged, and no new reservation record is created for Student S2.

### 8.3 Example of a Testable Business Rule
> **Rule (Overlap vs. Adjacent Interval):**  
> **Given** an active reservation exists for Room `R1` from `10:00` to `11:00`,  
> **When** a request is submitted for Room `R1` from `10:30` to `11:30`, **then** the system **rejects** the request (`409 Conflict`) and creates no record;  
> **When** a request is submitted for Room `R1` from `11:00` to `12:00`, **then** the system **accepts** the request (`201 Created`) because adjacent boundary intervals do not overlap (`start1 < end2 && start2 < end1` evaluates to `false`).
# Client Profile, Stakeholders & Risk Register

**Project:** Study Room and Laboratory Reservation (Topic 1)  
**Owner:** Samet (Process, Client Coordination & Risk Management)  
**Last Updated:** 2026-12-21 (Baseline v1.0 — Aligned with `docs/proposal.md`)

---

## 1. Simulated Client Profile
> **Transparency Notice:** This project uses a clearly identified **Simulated Client** as permitted by Section 2 of the course guide. All client interviews, change approvals, and acceptance notes are explicitly labeled as simulated and are never presented as statements from a real organization.

- **Simulated Client Role:** University Library & Academic Laboratory Operations Coordinator
- **Primary Goals:**
  - Provide fair, transparent, self-service booking for campus study rooms and academic laboratories.
  - Eliminate overlapping and double bookings, including simultaneous competing requests.
  - Enforce operational policies: opening hours (`08:00–20:00`), valid booking duration (`30–120 minutes`), and clear cancellation authority.
  - Maintain administrative oversight to filter bookings, cancel policy-violating reservations, and temporarily deactivate rooms when unavailable.
- **Operating Context:** Single-campus academic facility managing a fixed catalog of study rooms and laboratories using synthetic seed data. External calendar synchronization (Google/Outlook), complex recurring schedules, and real university SSO authentication are explicitly out of scope for the MVP.
- **Feedback & Independent Review Plan:**
  - **Day 2 (2026-12-22):** Simulated client elicitation interview (Elicitation #1) + **Independent Requirement Review** conducted with a peer outside the team / agreed role-player to validate consistency, completeness, and verifiability.
  - **Day 5 (2026-12-25):** Mid-project simulated client review approving requirement changes (`CR-01` and `CR-02`).
  - **Day 8 (2026-12-28):** Final simulated client acceptance review on the frozen release (`v1.0.0`).
  - *Rule on Missing Feedback:* Any unresolved question is logged explicitly as an open question/assumption rather than silently invented.

---

## 2. Stakeholder Register

| Stakeholder Role | Category | Primary Goals | Potential Conflicts | Decision Authority | Contact / Feedback Arrangement |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **Library / Lab Administrator** *(Simulated Client)* | **System Operator** *(Direct User)* | Enforce room rules cleanly, monitor/filter all reservations, cancel bookings when needed, and deactivate rooms during maintenance or closures. | Wants strict policy compliance and operational visibility without excessive manual approval workload. | **High** — Approves MVP scope, business rule changes (`CR-01`/`CR-02`), and final client acceptance. | Scheduled simulated checkpoints (Days 2, 5, 8) documented in `docs/evidence/`. |
| **University Student** | **End User** *(Direct User)* | Quickly check room availability, reserve study rooms/labs without conflicts, and cancel own bookings easily. | Wants maximum booking duration and flexible last-minute cancellations, which can conflict with fair-access rules and cancellation cutoffs. | **Low** — Cannot modify operational rules; provides workflow and usability feedback. | Represented via Elicitation #1 scenarios and acceptance/usability verification. |
| **Academic Department Coordinator** | **Indirectly Affected Party** *(Non-User)* | Relies on fair, conflict-free laboratory availability for departmental coursework and timely room deactivation during scheduled lab prep/maintenance without necessarily operating the booking UI directly. | Prioritizes academic lab readiness and structured access rules (e.g., approval or quota constraints for laboratories), which can restrict ad-hoc student study slots. | **Advisory / Policy Input** — Escalates departmental lab constraints and change requests through the Library / Lab Administrator. | Communicated indirectly via the Simulated Client; reflected in lab rules, room active/inactive toggle (`RES-10`), and change requests. |

---

## 3. Initial Risk Register
*(Aligned with `docs/proposal.md`. Reviewed at mid-project checkpoint Day 5 and prior to Code Freeze Day 8.)*

| Risk ID | Risk Description | Owner | Likelihood | Impact | Mitigation / Contingency Plan | Status |
| :---: | :--- | :---: | :---: | :---: | :--- | :---: |
| **RSK-01** | **Concurrency & Double-Booking Race Condition:** Two simultaneous requests attempt to book the same room and overlapping time slot, leading to conflicting persisted records. | Emir | High | High | Enforce `@Transactional` with pessimistic database locking (`PESSIMISTIC_WRITE`) or an atomic DB constraint; verify via multi-threaded TDD (`RES-9`) and Integration Test #1. | Open |
| **RSK-02** | **API & Domain Naming Mismatch:** Parallel feature branches (`RES-6`, `RES-7`, `RES-8`, `RES-10`) diverge on endpoint paths, entity/DTO field names, roles, or HTTP error codes. | Emir | Medium | High | Freeze fixed endpoints, enums, DTOs, and status codes (`400/403/404/409`) in `docs/api-contract.md` on Day 1 and merge the shared domain skeleton (`RES-5`) before Day 3 TDD starts. | Open |
| **RSK-03** | **Loss of Attributable TDD Commit History:** Accidental squash merging or rebasing erases Red–Green–Refactor commit hashes required for assessment evidence. | Muhammet | Medium | High | Disable Squash Merge in GitHub settings (Merge Commit ONLY, configured by Emir on Day 1), save raw Red/Green test outputs in `docs/evidence/tdd/`, and audit hashes in `docs/tdd-evidence.md`. | Mitigated (Day 1) |
| **RSK-04** | **Review Column Bottleneck / WIP Breach:** Pull Requests accumulate in `Review`, inflating Cycle Time and delaying dependent tasks. | Samet | Medium | Medium | Enforce `Review [WIP:2]` limit strictly, monitor Jira Work Item Age daily, prioritize reviewing open PRs before pulling new work, and introduce a PR review checklist if delays arise. | Open |
| **RSK-05** | **Scope Creep Under Tight Schedule:** Adding deferred features (e.g., external calendar sync, recurring bookings, complex UI) threatens core TDD, CI, and documentation quality before Code Freeze (Dec 28). | Muhammet | Medium | High | Strictly bound the MVP to the 5 core capabilities in `docs/proposal.md` and `docs/SRS.md`; reject unapproved additions unless formally logged and evaluated in `docs/change-log.md`. | Open |
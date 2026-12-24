# Kanban Workflow Policies & Definition of Done (DoD)

**Project:** Study Room and Laboratory Reservation (Topic 1)  
**Team Members:** Emir (Infra/CI/Docker & Core Booking Rules), Samet (Kanban/Metrics/Client & Availability/Admin), Muhammet (SRS/UML/Traceability & Cancellation/Change Challenge)  
**Board Tool:** Jira (Project Key: `RES`)  
**Policy Version:** 1.1 (2026-12-24)

---

## 1. Method Selection Rationale
Our team consists of **3 students**, which aligns directly with the course guideline for **Kanban (3–5 students)**. Kanban fits our short, execution-focused schedule because it emphasizes continuous flow, explicit work-in-progress (WIP) limits, fast feedback through peer review, and measurable bottleneck reduction without imposing artificial Sprint ceremonies or story-point velocity metrics. We integrate XP engineering practices—specifically **Test-Driven Development (TDD)** and **Continuous Integration (CI)**—directly inside the development column rather than treating testing as a separate phase after coding.

---

## 2. Work Item Definition
Every card on the Jira board (`RES-<id>`) represents a small, independently verifiable unit of work linked to one or more requirements (`UR-xx`, `SYS-xx`, `NFR-xx`) or change/defect records (`CR-xx`, `DEF-xx`):
- **Story:** User-visible capability or core business rule implemented via TDD (e.g., `RES-6` to `RES-10`).
- **Task:** Technical foundation, CI/Docker infrastructure, requirements documentation, or verification activity (e.g., `RES-1` to `RES-5`).
- **Bug:** Significant defect tracked in `docs/defect-log.md` (`DEF-01` to `DEF-03`).

Every card must have an explicit **Assignee**, **Priority**, **Description**, and verifiable **Acceptance Criteria** before entering `Ready`.

---

## 3. Workflow Columns, WIP Limits & Explicit Policies

| Column | WIP Limit | Entry Policy (Pull Criteria) | Exit Policy (Ready to Move Next) |
| :--- | :---: | :--- | :--- |
| **Backlog** | Unlimited | Item is identified and titled in English with initial goal and owner. | Scope is refined, dependencies are identified, and verifiable Acceptance Criteria are written. |
| **Ready** | **3** | Item has clear Acceptance Criteria, linked requirement/contract references, and no active blockers. | A team member has capacity (respecting `In Progress` WIP limit) and pulls the item to start work. |
| **In Progress** | **3** (max 1 per member) | Pulled from `Ready`; short-lived feature branch `feat/RES-<id>-short-name` is created from up-to-date `main`. | Implementation and TDD cycle (Red–Green–Refactor commits + saved test logs in `docs/evidence/tdd/`) are complete, local tests pass (`.\mvnw.cmd clean test`), and a Pull Request is opened with green CI. |
| **Review** | **2** | Pull Request is opened referencing `RES-<id>`, CI checks (`build-and-test`) are green, and a peer reviewer is assigned. | At least **1 substantive peer approval** is received, all review comments are resolved, PR is merged to `main` via **Merge Commit ONLY**, and required docs are updated. |
| **Done** | Unlimited | All Definition of Done (DoD) criteria are satisfied and merged to `main`. | End of workflow. Items are never moved to `Done` solely because a checkpoint or deadline arrived. |

### WIP Limit Breach Policy
- WIP limits are strict team agreements, not passive labels.
- If `Review` reaches **2/2**, team members must prioritize reviewing open PRs before pulling new work into `In Progress`.
- Any unavoidable WIP breach must be logged with its reason and resolved within the same working day during team sync.

### Blocked Work Policy
1. Immediately add the **`blocked`** label (and Jira Flag) to the blocked card.
2. Post a comment stating the exact blocker, affected dependency, and who is needed to unblock it.
3. Do **not** silently pull another item if doing so would violate the `In Progress` WIP limit; prioritize resolving the blocker or swarming to clear `Review` items first.
4. Once unblocked, remove the `blocked` label and record the resolution in the card comments.

---

## 4. Flow Metrics & Improvement Cadence
We track four core Kanban flow metrics directly from Jira history and archive snapshots in `docs/evidence/kanban/`:
- **Work in Progress (WIP):** Count of active items currently in `In Progress` and `Review`.
- **Throughput:** Number of items completed (`Done`) per day / checkpoint window.
- **Cycle Time:** Elapsed time from the exact moment an item enters **`In Progress`** until it enters **`Done`** (`In Progress → Done`).
- **Work Item Age:** Elapsed time an unfinished item has spent since entering `In Progress`.

### Inspection & Improvement Rules
- The team inspects flow metrics and active blockers daily and at mid-project checkpoints.
- We will formally document at least **1 observed bottleneck** and execute at least **2 process improvements with before-and-after metric evidence**.

---

## 5. Definition of Done (DoD) vs. Release Readiness

### Item-Level Definition of Done (Code / Artifact Completion)
A work item may move to **`Done`** only when ALL of the following are true:
1. All Acceptance Criteria stated on the Jira card are met.
2. Relevant automated tests (unit/TDD, integration, or acceptance) are written and passing locally and in CI.
3. For core business rules, attributable TDD Red–Green–Refactor commit hashes and terminal outputs are saved in `docs/evidence/tdd/`.
4. Peer review is completed on GitHub with substantive technical comments and at least **1 approval**.
5. GitHub Actions CI (`build-and-test`) passes green on the Pull Request.
6. The branch is merged to `main` using **Merge Commit ONLY** (Squash Merge is disabled to preserve Red commit history).
7. Related project documentation (`docs/api-contract.md`, `docs/SRS.md`, `docs/traceability-matrix.md`, etc.) is updated where impacted.
8. No unresolved critical defect prevents the intended behavior.

### Release Readiness Policy (Distinct from Item Done)
Code merged to `main` is considered **Release-Ready** (`v0.1.0`, `v0.2.0`, `v1.0.0`) only when:
1. End-to-end core workflow checks pass on `main` with green CI and versioned package artifacts.
2. Core business logic achieves the target **≥80% JaCoCo line coverage** (for `v0.2.0` and `v1.0.0`).
3. Docker Compose packaging, `/actuator/health` check, synthetic seed data, and `docs/SETUP.md` are verified (for `v1.0.0`).
4. An annotated Git release tag (`vX.Y.Z`) is pushed and linked to the exact commit SHA.

### Incomplete Work Honesty Rule
Unfinished items are **never** moved to `Done` before submission or checkpoints. Any incomplete item remains in its true column and is documented under *Unresolved Limitations* with remaining risks.

---

## 6. Policy Change History
| Version | Date | Author | Change Summary |
| :---: | :---: | :--- | :--- |
| 1.0 | 2026-12-21 | Samet | Initial Kanban workflow, WIP limits, Cycle Time definition, Blocked policy, and DoD baseline. |
| 1.1 | 2026-12-24 | Samet | **Process Improvement #1 (Day 4):** Added Pre-Slicing rule (multi-member/multi-PR cards such as `RES-14`–`RES-16` must be decomposed into single-owner `<=1 day` Subtasks before entering `Ready`) and Mandatory Pre-PR Readiness Checklist (`tddX-*.txt` logs, `ORG-06` English check, local `mvnw clean test` green) based on `docs/evidence/kanban/day4-flow-metrics.md`. |
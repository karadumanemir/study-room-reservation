# Final Report — Study Room & Laboratory Reservation System

**Topic 1 · Software Engineering Semester Project (2026 Fall)**

| Field | Value |
| :--- | :--- |
| **Document Version** | `v1.0` — Consolidated Team Final Report (Day 10) |
| **Work Item** | `RES-16` (`RES-31` / `RES-32` / `RES-33` — Final Packaging, Consolidation & Submission) |
| **Team Members** | **Emir Karaduman** (`karadumanemir` / `EK`) · **Abdul Samet Küçük** (`61XeNoN` / `AK`) · **Muhammet Topcu** (`mantuhotep` / `MT`) |
| **Editor / Consolidator** | Muhammet Topcu *(merged from `docs/report-sections/{emir,samet,muhammet}-sections.md`)* |
| **Evaluated Release Tag** | **`v1.0.0`** — Commit `b98861295ab468c1f53fcd090e2a819d61f8573e` *(annotated tag object `8530e10ba048768d9c6bc24ada266a60e1fb96e8`, `2026-12-28`)* |
| **Day 8 Freeze Baseline** | `3073238` (`39/39` Merge Commit ONLY PRs, `67` non-merge commits, `26/28` frozen `Done` cards + `RES-25` merged post-freeze) |
| **Report Consolidation Base** | `087be64` (post-PR #42 — all three Day 9 section drafts & `docs/ai-usage-log.md` `v1.0`) |
| **Repository URL** | https://github.com/karadumanemir/study-room-reservation |
| **Technology Stack** | Java 21 (Eclipse Adoptium), **Spring Boot `4.2.1`**, Hibernate ORM `7.4.18.Final`, Maven Wrapper, JUnit 5, Mockito, AssertJ, MockMvc, JaCoCo `0.8.12`, H2 (Test/CI), PostgreSQL 16 (Docker Compose) |
| **Submission Deadline** | January 1, 2027 — 23:59 *(target upload: 15:00–16:30)* |

---

> **Transparency & Academic Honesty Notice (`ORG-04`):**  
> This project uses an explicitly identified **Simulated Client** (*University Library & Academic Laboratory Operations Coordinator*) and an external peer reviewer (**Mehmet Balcı**, *Peer Student from Another SWE Project Team*). All room codes (`SR-101`, `LAB-201`, etc.), user identifiers, reservations, and benchmark datasets are strictly **synthetic** (zero real student PII, zero committed secrets). Controlled diagnostic exercises (CI Failure `#153`/`#154`, Fault Injection `RES-22`, and the `v0.2.0` worktree container build) are explicitly labeled as such. Generative AI assistance across all 3 team members (`17` verified sessions) is transparently logged in [`docs/ai-usage-log.md`](./ai-usage-log.md).

---

## Table of Contents

1. [Executive Summary & Product Scope](#1-executive-summary--product-scope)
2. [Kanban Process, Stakeholders, Risks, Flow Metrics & Process Improvements](#2-kanban-process-stakeholders-risks-flow-metrics--process-improvements)
3. [Requirements Engineering, Validation & UML Design Evolution](#3-requirements-engineering-validation--uml-design-evolution)
4. [Architecture, Justified Trade-Offs & Repository / CI Governance](#4-architecture-justified-trade-offs--repository--ci-governance)
5. [Controlled Change Management & Requirement Change Through Tests](#5-controlled-change-management--requirement-change-through-tests)
6. [Verification, Coverage, Measurable NFRs & Quality Gate Proofs](#6-verification-coverage-measurable-nfrs--quality-gate-proofs)
7. [Build, Deployment, Operational Health, Rollback & Independent Setup](#7-build-deployment-operational-health-rollback--independent-setup)
8. [Client Acceptance, Unresolved Limitations & External Dependencies / Licenses](#8-client-acceptance-unresolved-limitations--external-dependencies--licenses)
9. [Individual Contributions & Responsible Use of AI](#9-individual-contributions--responsible-use-of-ai)

*Companion navigation artifact:* [`docs/evidence-index.md`](./evidence-index.md) (single-page Course Guide §10 evidence index).

---

## 1. Executive Summary & Product Scope

### 1.1 Problem Statement & Expected Value
Manual spreadsheet and paper sign-up workflows for shared campus study rooms and laboratories frequently lead to double-bookings, unauthorized cancellations, unclear maintenance closures, and unfair monopolization of peak slots (`08:00–20:00`). The **Study Room & Laboratory Reservation System** (Topic 1) delivers a reliable, rule-enforced **RESTful backend API** (Java 21, Spring Boot `4.2.1`, H2 for fast CI/TDD, PostgreSQL 16 via Docker Compose) that:
- Prevents overlapping active bookings deterministically under concurrent requests via row-level `PESSIMISTIC_WRITE` locking (`NFR-02`).
- Enforces operational window (`08:00–20:00`), duration (`30–120` min), same-day, and past-time guards via an injectable `java.time.Clock` (`OQ-06`).
- Supports immediate slot discovery and release using strict half-open interval semantics (`start1 < end2 && start2 < end1`, `REV-06`).
- Protects cancellation and administrative endpoints through uniform role- and ownership-based access control (`OQ-05`, `NFR-04`) with sanitized error payloads (`DEF-02`).
- Provides repeatable Docker Compose packaging, operational health checks (`/actuator/health`, `NFR-03`), and verified rollback/roll-forward safety.

### 1.2 Release Progression (`v0.1.0` → `v0.2.0` → `v1.0.0`)

#### Table 1.1 — Annotated Release Tag Progression

| Release Tag | Date | Commit SHA / Tag Object | Key Scope Delivered |
| :---: | :---: | :--- | :--- |
| **`v0.1.0`** | `2026-12-24` | `214f903ea5de5d41d4aaf26a47b37b19680909d6` *(tag `760efed`)* | **MVP Baseline:** `RES-1`–`RES-10` & `RES-13`, Chapter 4 SRS `v1.0`, 5 UML diagrams, `TDD-1`–`TDD-5`, Traceability Matrix `v1.0`, Day 4 Kanban baseline & Process Improvement #1. |
| **`v0.2.0`** | `2026-12-26` | `9790ab6a9223979eb43ce72cd320c11781fb5def` *(tag `3c636e9`)* | **Change Requests & NFR Baseline:** `IT #1–#3`, genuine defects `DEF-01`–`DEF-03` closed, `TDD-6` (`CR-01` & `CR-02`), `AT #1–#2`, `/actuator/health`, `NFR-01`–`NFR-04` benchmarks, and enforced `>= 80%` unfiltered JaCoCo CI gate. |
| **`v1.0.0`** | `2026-12-28` | `b98861295ab468c1f53fcd090e2a819d61f8573e` *(tag `8530e10`)* | **Code Freeze Release:** Docker Compose + PostgreSQL 16 + Criteria `Specification` fix (`PR #33`), Controlled CI Failure `#153`/`#154` (`PR #34`), Controlled Fault Injection & Process Improvement #2 (`PR #35`), Quick-Start Guide (`PR #32`), `tdd-evidence.md` & `unresolved-limitations.md` (`PR #36`), refined `SETUP.md` & `v0.2.0` Rollback Demo (`PR #37`), and full SHA sync (`PR #38`). *(Post-freeze `RES-25` docs/metrics merged on `main` at `3073238`, PR #39.)* |

Across Days 1–8 (`3073238`), all **`39 / 39`** Pull Requests entered `main` via **Merge Commit ONLY** (`ORG-01`, Squash Merge disabled), preserving every original Red–Green–Refactor revision (`37/37` up to the `v1.0.0` Code Freeze tag `b988612`).

### 1.3 Simulated Client Transparency & Scope
Per [`docs/proposal.md`](./proposal.md) §2.1 and `ORG-04`, all three client checkpoints—initial elicitation (`RES-4`), mid-project change approval ([`docs/client-cr-feedback.md`](./client-cr-feedback.md)), and final acceptance ([`docs/client-acceptance-feedback.md`](./client-acceptance-feedback.md))—were conducted with an explicitly labeled **Simulated Client** (*University Library & Academic Laboratory Operations Coordinator*).

- **5 Core MVP Capabilities Delivered (`v0.1.0`):**
  1. Room catalog & real-time availability query (`GET /api/rooms`, `GET /api/rooms/available`).
  2. Reservation creation with time/duration/past-time validation & strict overlap protection (`POST /api/reservations`).
  3. Concurrent booking serialization via `@Transactional` + `PESSIMISTIC_WRITE` locking.
  4. Authorized reservation cancellation & immediate slot release (`DELETE /api/reservations/{id}`).
  5. Administrative reservation filtering & non-destructive room active-status toggle (`GET /api/admin/reservations`, `PATCH /api/admin/rooms/{id}/status`, `REV-01`).
- **2 Approved Post-MVP Change Requests Delivered (`v0.2.0`):**
  - **`CR-01`:** `STUDENT` `LABORATORY` bookings start in `PENDING_APPROVAL` (blocking overlaps) until `ADMIN` calls `PATCH /api/admin/reservations/{id}/approve` (`CONFIRMED`) or `/reject` (`REJECTED`, slot released).
  - **`CR-02`:** `STUDENT` cancellations require `now(clock) <= startTime - 15 min` (inclusive); `< 15 min` or past start returns `409 Conflict`, while `ADMIN` retains unconditional override.
- **Explicitly Deferred Scope (Out of Scope for `v1.0.0`):**
  - Real university SSO/JWT authentication (`UL-01`), graphical web frontend UI (`UL-02`), scheduled `COMPLETED` status sweep (`UL-03`), Flyway/Liquibase versioned migrations (`UL-05`), overnight/recurring bookings, external calendar sync (`CAND-11`), recurring weekly series (`CAND-12`), email reminders & color-coded calendar grids (`E2-CAND-01`), booking quotas, waitlists, and room CRUD (`POST`/`DELETE /api/admin/rooms`) (`UL-06`).

### 1.4 Honest Plan Deviations
Documented transparently for auditability rather than silently reconciled:
1. **Spring Boot Version (`4.2.1` vs. Plan Template `3.4.x`):** Initial team execution plans referenced Spring Boot `3.4.x`, whereas the initialized project scaffold ([`pom.xml`](../pom.xml)) used **`Spring Boot 4.2.1`** (Hibernate ORM `7.4.18.Final`, Java 21). All documentation (`SRS.md`, `traceability-matrix.md`, `user-guide.md`, `SETUP.md`, and this report) follows the actual verified `pom.xml` version **`4.2.1`**.
2. **`RES-30` Pre-Slicing Under Process Improvement #1:** Acceptance Test #3 and the Day 6 JaCoCo coverage report were originally planned inside `RES-14`, then cleanly split into single-owner Jira card **`RES-30`** (`PR #29`, `b80bbdf`) to obey the single-PR / `<= 1` working-day pre-slicing rule ([`docs/kanban-policies.md`](./kanban-policies.md) `v1.1`).
3. **Post-`v0.2.0` Tag Merges Folded into `v1.0.0`:** On Day 6, `v0.2.0` was tagged at `9790ab6` (`PR #30`, Emir `RES-15`). Muhammet's `PR #29` (`b80bbdf`, `RES-30` `AT #3` + JaCoCo archive) and Samet's `PR #31` (`c818b34`, Day 6 Kanban metrics) merged immediately afterward on Day 6 and are fully included in the **`v1.0.0`** Code Freeze release (`b988612`).

---

## 2. Kanban Process, Stakeholders, Risks, Flow Metrics & Process Improvements

### 2.1 Kanban Method Selection Rationale
Our team consists of **three undergraduate software engineering students** (Emir Karaduman, Abdul Samet Küçük, and Muhammet Topcu), which aligns directly with the course guideline recommending **Kanban** for 3–5 student teams under a compressed delivery window. Selecting Kanban over fixed-length Scrum sprints was a deliberate process decision grounded in four factors:
1. **Continuous Flow Over Artificial Sprint Boundaries:** Across an 8-day build-to-freeze schedule (`2026-12-21` to `2026-12-28`), multi-day sprint planning, story-point velocity estimation, and sprint-end batching would add ceremony without improving predictability. Kanban let each teammate pull small, single-owner vertical slices as soon as upstream dependencies merged to `main`.
2. **Explicit WIP Caps Prevent Review Starvation:** Because all three teammates simultaneously authored code and performed mandatory peer reviews (`1` peer approval + green CI on `main`), an unconstrained `In Review` column would quickly stall dependent tasks (such as `RES-5` unlocking Day 3 parallel TDD or `v0.1.0` unlocking Day 5 integration testing). Strict column caps (`Ready: 3`, `In Progress: 3`, `In Review: 2`) kept feedback loops fast.
3. **Direct Embedding of XP Practices:** **Test-Driven Development (`TDD-1`–`TDD-6`, Red–Green–Refactor)**, **peer code review**, and **GitHub Actions CI (`./mvnw -B clean verify`)** were embedded directly inside `In Progress` and `In Review` exit criteria rather than deferred to a late testing phase.
4. **Empirical Flow Measurement & Iterative Policy Evolution:** Exporting Jira board snapshots and CSV histories at four checkpoints (Days 4, 6, 7, and 8) enabled objective diagnosis of bottlenecks and execution of **two before-and-after process improvements** ([`docs/kanban-policies.md`](./kanban-policies.md) `v1.1` and `v1.2`).

### 2.2 Board Policies, WIP Limits & Definition of Done (DoD)
The team operated a Jira Kanban board (`Project Key: RES`) governed by explicit, versioned policies in [`docs/kanban-policies.md`](./kanban-policies.md) (`v1.0` on Day 1 → `v1.1` on Day 4 → `v1.2` on Day 7). Every work item (`RES-1`–`RES-30`, plus Days 9–12 subtasks `RES-31`–`RES-33` under `RES-16`) carried an explicit Issue Type (**Story**, **Task**, **Bug**, or **Subtask**), Assignee, Priority, Description, and verifiable Acceptance Criteria strictly in English (`ORG-06`).

#### Table 2.1 — Kanban Workflow Columns, WIP Limits & Explicit Pull/Exit Policies (`v1.2`)

| Column | WIP Limit | Entry Policy (Pull Criteria) | Exit Policy (Ready to Move Next) |
| :--- | :---: | :--- | :--- |
| **Backlog** | Unlimited | Item titled in English with clear goal and owner. | Scope refined, dependencies mapped, verifiable Acceptance Criteria written, and multi-member/multi-deliverable items pre-sliced into single-owner `<= 1 day` units (`v1.1`). |
| **Ready** | **3** | Verifiable Acceptance Criteria, linked requirement/contract IDs, single owner, zero active blockers. | Teammate has capacity under `In Progress` WIP cap and pulls item to begin work. |
| **In Progress** | **3** *(max 1/member)* | Pulled from `Ready`; short-lived branch `feat/RES-<id>-*` or `fix/RES-<id>-*` cut from latest `main`. | Code, tests, and evidence bundled into **1 cohesive PR per card** where practical (`v1.2`); local Pre-PR Readiness Checklist green (`.\mvnw.cmd clean verify`, JaCoCo `>= 80%`, `ORG-06` English check, zero unintended diffs); PR opened with green CI. |
| **In Review** | **2** | PR references `RES-<id>`, CI (`./mvnw -B clean verify`) green, peer reviewer assigned; target first-PR cutover before `13:00 (+03:00)` (`v1.2`). | At least **1 substantive peer approval**, all comments resolved, merged to `main` via **Merge Commit ONLY** (`ORG-01`), impacted docs updated. |
| **Done** | Unlimited | All Item-Level DoD criteria satisfied and **zero follow-up PRs remain** under the card key (`v1.1`). | End of workflow. Cards are never moved to `Done` solely because a checkpoint or deadline arrived. |

**Core Governance Safeguards:**
- **WIP Limit Breach & Swarming:** Whenever `In Review` reached `2/2`, teammates paused pulling new work and cleared open PRs first (**`0` WIP limit breaches across Days 1–8**).
- **Blocked Work Policy:** Any blocked item receives a `blocked` label/flag and a comment identifying the dependency and owner; teammates resolve blockers or swarm `In Review` rather than silently exceeding WIP.
- **Defect Card Entry Gate (`v1.2`):** Defects discovered during testing must be opened as Jira `Bug` cards in `In Progress` *before* committing the fix—preventing retroactive `0.00 h` records such as `RES-27`.
- **Item-Level DoD vs. Release Readiness:** The team explicitly separated **Item-Level DoD** (acceptance criteria met, automated tests passing locally and in CI, verbatim TDD Red–Green–Refactor logs archived in `docs/evidence/tdd/`, peer approval, Merge Commit ONLY, impacted docs synced, zero open critical defects) from **Release Readiness** (end-to-end verification on `main`, `>= 80%` JaCoCo line coverage on core logic for `v0.2.0`/`v1.0.0`, Docker Compose + `/actuator/health` + synthetic seed + verified `docs/SETUP.md` for `v1.0.0`, and an annotated Git tag pinned to an exact commit SHA).
- **Incomplete Work Honesty Rule (Course Guide §15 & `ORG-06`):** At the Day 8 `v1.0.0` Code Freeze snapshot (`2026-12-28 11:43 +03:00`), `RES-25` remained honestly in `In Progress` (pending PR #39 review/merge) and `RES-16` (Days 9–12 final packaging) remained honestly in `Backlog`.

#### Table 2.2 — Kanban Policy Evolution Log ([`docs/kanban-policies.md`](./kanban-policies.md))

| Policy Version | Date | Triggering Evidence | Key Additions |
| :---: | :---: | :--- | :--- |
| **`v1.0`** | 2026-12-21 | Initial setup (`RES-2`, PR #3) | 5 columns, WIP caps (`3/3/2`), Cycle Time = `In Progress → Done`, Blocked Policy, Item DoD vs. Release Readiness, Honesty Rule. |
| **`v1.1`** | 2026-12-24 | Day 4 Bottleneck #1 ([`day4-flow-metrics.md`](./evidence/kanban/day4-flow-metrics.md), PR #19) | **Process Improvement #1:** Single-owner Pre-Slicing (`<= 1 day`) before `Ready`, zero post-`Done` follow-up PRs, Mandatory Pre-PR Readiness Checklist (`tddX-*.txt`, `ORG-06`, local `clean test`). |
| **`v1.2`** | 2026-12-27 | Days 5–6 friction ([`day6-flow-metrics.md`](./evidence/kanban/day6-flow-metrics.md) §5, PR #35) | **Process Improvement #2:** Defect Card Entry Gate, Single-PR Bundling Default, `13:00` Mid-Day Review Cutover, Shared-File Stagger Rule, CI gate synced to `./mvnw -B clean verify` (`>= 80%` JaCoCo). |

### 2.3 Simulated Client, Stakeholders & Structured Feedback Cadence
Three distinct stakeholder roles—direct operator, direct end user, and indirectly affected non-user—were established on Day 1 in [`docs/stakeholders-and-risks.md`](./stakeholders-and-risks.md) and [`docs/proposal.md`](./proposal.md) and engaged across three formal checkpoints:

#### Table 2.3 — Stakeholder Register & Alignment Summary

| Stakeholder Role | Category | Primary Goals | Key Tensions / Conflicts | Decision Authority | Project Evidence |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **Library / Lab Administrator** *(Simulated Client)* | Direct System Operator | Prevent double-bookings, enforce `08:00–20:00` & `30–120` min policies, filter reservations, cancel violations, deactivate rooms during maintenance. | Needs strict operational visibility without excessive manual approval burden on standard study rooms. | **High** — Approves MVP scope, `CR-01`/`CR-02`, and `v1.0.0` acceptance. | [`elicitation-1-interview.md`](./elicitation-1-interview.md), [`client-cr-feedback.md`](./client-cr-feedback.md), [`client-acceptance-feedback.md`](./client-acceptance-feedback.md). |
| **University Student** | Direct End User | Discover available active rooms quickly, book adjacent slots without friction, cancel own bookings cleanly. | Wants longer sessions and last-minute cancellations, conflicting with fair turnover and no-show prevention. | **Low** — Usability/workflow feedback; cannot override policy. | Elicitation #1–#2 wireframes/scenarios, `AT #1`–`#3`, `CR-02` 15-min cutoff boundary. |
| **Academic Department Coordinator** | Indirectly Affected Party *(Non-User)* | Relies on predictable lab availability for coursework and safe deactivation during lab prep without directly operating the UI. | Advocates lab access controls (`PENDING_APPROVAL` / quotas) that restrict open self-service access. | **Advisory** — Escalates lab policy needs via Library/Lab Admin. | Artifact A3 ([`elicitation-2-document-analysis.md`](./elicitation-2-document-analysis.md)), `REV-01` room toggle (`RES-10`), and `CR-01` lab approval (`RES-14`). |

**Structured Client & Independent Review Cadence:**
1. **Checkpoint #1 — Elicitation #1 & External Independent Review (Day 2, `2026-12-22`, `RES-4`):** Conducted a 7-question structured simulated client interview ([`docs/elicitation-1-interview.md`](./elicitation-1-interview.md)), generating 13 candidates (`CAND-01`–`CAND-13`), 3 assumptions (`A-01`–`A-03`), and 3 open questions (`OQ-01`–`OQ-03`), while resolving **Ambiguity #1** (allowing adjacent slots via strict half-open `start1 < end2 && start2 < end1` rather than an automatic cleaning buffer) and **Stakeholder Conflict #1** (balancing student flexibility against fair turnover and lab governance). Facilitated the **Independent Requirement Review** ([`docs/requirement-review-record.md`](./requirement-review-record.md)) with external peer **Mehmet Balcı**, logging **6 concrete revisions (`REV-01`–`REV-06`)** including non-destructive room deactivation (`REV-01`, closing `OQ-03`) and strict MVP scope protection (`REV-05`).
2. **Checkpoint #2 — Mid-Project Change Request Approval (Day 5, `2026-12-25`, `RES-18`):** Recorded simulated client approval ([`docs/client-cr-feedback.md`](./client-cr-feedback.md)) for **`CR-01`** (student `LABORATORY` bookings start in `PENDING_APPROVAL` until `ADMIN` approves/rejects) and **`CR-02`** (15-minute `Clock`-evaluated student cancellation cutoff with `ADMIN` override), handing impact notes directly to Muhammet ([`docs/change-log.md`](./change-log.md), `TDD-6`) and Emir.
3. **Checkpoint #3 — Final Release Acceptance (Day 8, `2026-12-28`, `RES-25`):** Recorded formal simulated client acceptance on `v1.0.0` (`b988612`) — detailed in **§8.1**.

### 2.4 Risk Register Outcomes (`RSK-01`–`RSK-05`)
All five initial risks logged on Day 1 ([`docs/stakeholders-and-risks.md`](./stakeholders-and-risks.md)) were monitored at Day 5 and audited prior to `v1.0.0` Code Freeze. **Zero risks materialized into unresolved defects or missed milestones:**

#### Table 2.4 — Risk Register: Initial Assessment vs. Final `v1.0.0` Outcomes

| Risk ID | Risk Description | Owner | Initial L / I | Executed Mitigation & Verification Evidence | Final Status (`v1.0.0`) |
| :---: | :--- | :---: | :---: | :--- | :---: |
| **`RSK-01`** | **Concurrency & Double-Booking Race Condition** | Emir | High / High | Enforced `@Transactional` + `PESSIMISTIC_WRITE` (`RoomRepository.findByIdForUpdate`) in `TDD-2` (`RES-9`, PR #17); extended to `ReservationRepository.findByIdForUpdate` after `DEF-03` (`RES-28`, PR #24) and `CR-01` approve/reject (`TDD-6`, PR #28). Proven across `IT #1` (`10` threads → `1×201`, `9×409`) and `IT #3` (`15×2` threads → `1×200`, `1×409`). | **Closed / Mitigated** |
| **`RSK-02`** | **API & Domain Naming Mismatch Across Parallel Branches** | Emir | Med / High | Froze endpoints, enums, DTOs, headers, and error codes (`400/403/404/409`) in [`docs/api-contract.md`](./api-contract.md) (PR #1) and merged shared skeleton (`RES-5`, PR #4) before Day 3 parallel TDD; synced `CR-01`/`CR-02` in PR #28. Result: **`0` contract mismatches or merge conflicts**. | **Closed / Mitigated** |
| **`RSK-03`** | **Loss of Attributable TDD Commit History** | Muhammet | Med / High | Disabled Squash Merge on Day 1 (`ORG-01` Merge Commit ONLY), archived `16` verbatim terminal logs in `docs/evidence/tdd/`, and audited `TDD-1`–`TDD-6` in [`docs/tdd-evidence.md`](./tdd-evidence.md). Result: **`39/39` Day 8 PRs (`100%`) Merge Commit ONLY**; every Red SHA preserved on `main`. | **Closed / Mitigated** |
| **`RSK-04`** | **Review Column Bottleneck / WIP Breach** | Samet | Med / Med | Enforced `In Review [WIP:2]` & `In Progress [WIP:3]` (**`0` breaches** Days 1–8). Caught Days 2–4 oversizing/rework (`RES-6` `28.6 h`, `PR #9`/`#11`) and Days 5–6 merge bursts (`39–43 min`), remediating both via **Process Improvements #1 (`v1.1`) & #2 (`v1.2`)**. | **Closed / Mitigated** |
| **`RSK-05`** | **Scope Creep Under Tight Schedule** | Muhammet | Med / High | Enforced 5-capability MVP boundary during Day 2 Independent Review (`REV-05` rejected `E2-CAND-01` email/calendar UI; deferred `CAND-11`/`CAND-12`). Controlled post-MVP changes strictly via [`docs/change-log.md`](./change-log.md) (`CR-01`/`CR-02` only) and disclosed boundaries in [`docs/unresolved-limitations.md`](./unresolved-limitations.md). | **Closed / Mitigated** |

### 2.5 Kanban Flow Metrics & Quantitative Trajectory (Days 1–8)
Kanban flow metrics were computed directly from four archived Jira CSV exports and board screenshots ([`day4-flow-metrics.md`](./evidence/kanban/day4-flow-metrics.md), [`day6-flow-metrics.md`](./evidence/kanban/day6-flow-metrics.md), [`day7-flow-metrics.md`](./evidence/kanban/day7-flow-metrics.md), [`day8-frozen-flow-metrics.md`](./evidence/kanban/day8-frozen-flow-metrics.md)) cross-referenced against first-parent Git merges. Subtasks (`RES-11`, `RES-12` under `RES-4`) are separated from the `28` top-level board cards (`30` total issues) so throughput is never inflated.

> **Measurement Transparency (`ORG-04`):**  
> 1. **Honest `v1.0.0` Freeze (`2026-12-28 11:43 +03:00`):** Captured right after `RES-24` and `RES-26` closed. **`RES-25`** stayed honestly in **`In Progress`** (closing at `12:05` after PR #39 merged, bringing post-Day 8 completion to `27/28`) and **`RES-16`** stayed honestly in **`Backlog`** for Days 9–12 packaging.  
> 2. **Retroactive Defect Reporting (`RES-27` / `DEF-02`):** `RES-27` was fixed inline during `RES-18` (PR #20) and logged retroactively in `Done` (`0.00 h` Lead Time). For complete auditability, summary statistics report **both** the complete frozen set (`n = 26`) and the distortion-adjusted set excluding retroactive `RES-27` (`n = 25`, consistent with Days 6–7 checkpoints).

![Figure 2.1: Frozen Jira Kanban Flow Metrics Dashboard — Throughput, Daily WIP vs. Policy Caps, Active Cycle Time Across Process Improvements #1 & #2, and Work Item Age at Honest Code Freeze](./evidence/kanban/day8-kanban-flow-charts.png)

*Figure 2.1: Four-panel frozen Jira Kanban flow dashboard ([`docs/evidence/kanban/day8-kanban-flow-charts.png`](./evidence/kanban/day8-kanban-flow-charts.png)) derived from [`day8-jira-export.csv`](./evidence/kanban/day8-jira-export.csv) (`2026-12-28 11:43 +03:00`). Supporting board snapshots: `day8-kanban-snapshot.png`, `-1.png`, `-2.png`.*

#### Table 2.5 — Frozen Board State & Team Workload Balance (`2026-12-28 11:43 +03:00`)

| Column | Policy WIP Cap | Frozen Cards (`28` Top-Level) | Status | Keys / Workload Notes |
| :--- | :---: | :---: | :---: | :--- |
| **Backlog** | Unlimited | **1** | Compliant | `RES-16` (Days 9–12 final packaging) |
| **Ready** | **3** | **0** | Compliant | — |
| **In Progress** | **3** | **1** | Compliant | `RES-25` (Active Day 8 PR #39; closed `12:05`) |
| **In Review** | **2** | **0** | Compliant | — |
| **Done** | Unlimited | **26** *(+`2` subtasks = `28`)* | Verified | Emir **9/9**, Muhammet **9/9** *(+`RES-12`)*, Samet **8/10** *(+`RES-11`; `RES-25` & `RES-16` open at freeze)* |

#### Table 2.6 — Daily & Cumulative Flow Trajectory (Days 1–8)

| Day | Date | Era / Policy | Completed Board Cards (`All / Excl. RES-27`) | Cumulative `Done` | Peak Active WIP (`In Prog` / `In Rev`) | Merged PRs (`main`) | Completed Card Keys |
| :---: | :---: | :--- | :---: | :---: | :---: | :---: | :--- |
| **D1** | Dec 21 | Pre-Imp #1 (`v1.0`) | 3 / 3 | 3 | 3 / 1 | 3 (`#1`–`#3`) | `RES-1`, `RES-2`, `RES-3` |
| **D2** | Dec 22 | Pre-Imp #1 (`v1.0`) | 2 / 2 | 5 | 2 / 1 | 5 (`#4`–`#8`) | `RES-4` *(+`RES-11/12`)*, `RES-5` |
| **D3** | Dec 23 | Pre-Imp #1 (`v1.0`) | 2 / 2 | 7 | 3 / 2 | 5 (`#9`–`#13`) | `RES-7`, `RES-8` |
| **D4** | Dec 24 | Imp #1 Enacted (`v1.1`) | 4 / 4 | 11 | 3 / 2 | 6 (`#14`–`#19`) | `RES-6`, `RES-9`, `RES-10`, `RES-13` |
| **D5** | Dec 25 | Post-Imp #1 (`v1.1`) | 6 / 5 | 17 | 3 / 2 | 6 (`#20`–`#25`) | `RES-17`, `RES-18`, `RES-19`, `RES-27`*, `RES-28`, `RES-29` |
| **D6** | Dec 26 | Post-Imp #1 (`v1.1`) | 4 / 4 | 21 | 3 / 2 | 6 (`#26`–`#31`) | `RES-14`, `RES-15`, `RES-20`, `RES-30` |
| **D7** | Dec 27 | Imp #2 Enacted (`v1.2`) | 3 / 3 | 24 | 3 / 2 | 4 (`#32`–`#35`) | `RES-21`, `RES-22`, `RES-23` |
| **D8** | Dec 28 | Post-Imp #2 (`v1.2`) | 2 / 2 *(at 11:43 freeze)* | **26** | 3 / 2 | 3 (`#36`–`#38`)* | `RES-24`, `RES-26` *(+ `RES-25` PR #39 merged `12:05`)* |

*\*Note: `RES-27` was logged retroactively (`0.00 h`). PR #39 (`RES-25`) merged at `12:05` post-freeze export, bringing Day 8 `main` merges to `39` PRs (`100%` Merge Commit ONLY).*

**Frozen Flow Summary (`day8-jira-export.csv`, Days 1–8):**
- **WIP Compliance:** **`0` breaches** across all 8 days (`In Progress <= 3`, `In Review <= 2`, `Ready <= 3`).
- **Throughput (8 days):** Total **`26`** board cards (`28` issues incl. subtasks); Mean **`3.25` cards/day**, Median **`3.00`**, Min `2`, Max `6`, Std Dev `1.39` *(excl. retroactive `RES-27`: `25` cards, Mean **`3.13` cards/day**, Median **`3.00`**, Std Dev `1.13`)*.
- **Active Cycle Time (`In Progress → Done`, `n = 26`):** Mean **`5.94 h` (`0.25 d`)**, Median **`5.75 h` (`0.24 d`)**, Min `0.3 h`, Max **`28.6 h` (`1.19 d`, `RES-6`)**, Std Dev `5.26 h`. By era: Era 1 Pre-Imp #1 (`n = 11`) Mean **`8.56 h`**, Max `28.6 h` → Era 2 Post-Imp #1 (`n = 10`) Mean **`3.71 h`**, Max `6.5 h` → Era 3 Post-Imp #2 (`n = 5`) Mean **`4.64 h`** (Day 8 `RES-24`/`RES-26` at **`1.9–2.1 h`**), Max `7.2 h`.
- **Total Lead Time (`Created → Resolved` CSV):** All `26` frozen `Done` cards: Mean **`40.76 h` (`1.70 d`)**, Median **`36.73 h` (`1.53 d`)**, Min `0.00 h`, Max `90.62 h` (`3.78 d`), Std Dev `30.88 h` (`1.29 d`) *(excl. `RES-27`, `n = 25`: Mean **`42.39 h` (`1.77 d`)**, Median **`47.00 h` (`1.96 d`)**, Min `0.25 h`, Max `90.62 h`, Std Dev `30.36 h`)*. Elevated Lead Time reflects intentional upfront Day 4 backlog creation (`2026-12-24 16:55–17:00`) for pull-based Days 5–8 queuing rather than slow active work.
- **Work Item Age at Honest Freeze (`11:43`):** **`RES-25`** (`In Progress`, Samet) = **`1.07 h` (`64 min`)** active WIP age (`<< 24 h` 1-day SLE; total age `3.78 d`); **`RES-16`** (`Backlog`, Samet) = **`0 h`** active WIP age (queue age `4.81 d`).

### 2.6 Bottleneck #1 Analysis (Observed Days 2–4)
Analyzing [`docs/evidence/kanban/day4-flow-metrics.md`](./evidence/kanban/day4-flow-metrics.md) diagnosed one primary structural bottleneck: **Oversized Multi-PR / Multi-Owner Work Items Coupled with Pre-PR Review Rework**.
1. **Card Oversizing & Dependency Carry-Over (`RES-6`):** Combining temporal validation (`TDD-1`: `SYS-01`/`SYS-02`, PR #9) and `POST /api/reservations` wiring (`SYS-03`, PR #15) inside one Story kept `RES-6` open across **2 working days** (`28.6 h` active cycle time; **`+22.92 h`** after PR #9 merged). Because `RES-9` (`TDD-2` concurrency) depended on `POST /api/reservations`, this pushed `RES-9` to the longest Day 4 Lead Time (`71.40 h`).
2. **Multi-Owner Sprawl & Post-`Done` PR Drift (`RES-4`):** Aggregating all three members' elicitation, SRS, UML, and scenario deliverables under `RES-4` generated **6 PRs** (`PR #5`–`#8`, `#12`, `#13`), forced retroactive Subtasks (`RES-11`, `RES-12`), and resulted in **2 follow-up PRs (`PR #12` & `#13`) merging `22.73 h` *after* `RES-4` was marked `Done`**.
3. **Avoidable Pre-PR Review Rework (Day 3):** Both `PR #9` (`RES-6`, commit `f89d149` translating 4 Turkish comments per `ORG-06`) and `PR #11` (`RES-7`, commit `c74f1cc` archiving missing `tdd3-red.txt`/`tdd3-green.txt` logs) required extra review-fix commits before merge.

### 2.7 Two Before-and-After Process Improvements (`ORG-06`)

#### Process Improvement #1 — Pre-Slicing & Mandatory Pre-PR Readiness Checklist (`v1.1`, Day 4)
Enacted on `2026-12-24` (PR #19) to eliminate Bottleneck #1 by (1) pre-slicing all Days 5–8 cards upfront into single-owner `<= 1 day` items (`RES-17`–`RES-26`, later `RES-30`) with zero post-`Done` follow-up PRs permitted, and (2) enforcing a local Pre-PR Readiness Checklist (`tddX-*.txt` logs, `ORG-06` English compliance, local `clean test` green).

#### Table 2.7 — Process Improvement #1: Quantitative Before-and-After Verification

| Indicator | Before (Days 1–4, `v1.0`, `n = 11`) | Target Set Day 4 | After (Days 5–6 `v1.1` / Sustained Days 5–8) | Verdict |
| :--- | :---: | :---: | :---: | :---: |
| **Max Active Cycle Time (`In Progress → Done`)** | `2.0` working days / **`28.6 h`** (`RES-6`) | `<= 1.0` working day (`<= 24 h`) | **`1.0` working day / `<= 6.5 h`** (Days 5–6); **`<= 7.2 h`** (`15/15` cards Days 5–8) | **IMPROVED (`-74.8%` max)** |
| **Mean Active Cycle Time** | **`8.56 h`** (`0.36 d`) | Reduce carry-over | **`3.71 h`** (Days 5–6) / **`4.02 h`** (Days 5–8) | **IMPROVED (`-56.7%` D5–6)** |
| **Post-`Done` Follow-Up PRs** | **`2`** (`PR #12`, `#13` on `RES-4`) | **`0`** | **`0`** across `PR #20`–`#39` | **IMPROVED (`-100%`)** |
| **Pre-PR Review Rework (`ORG-06` / TDD Logs)** | **`2`** PRs (`PR #9`, `#11`) | **`0`** | **`0`** across `PR #20`–`#38` (`100%` first-pass approval)* | **IMPROVED (`-100%`)** |
| **Pre-Sliced Single-Owner Cards Entering `Ready`** | **`0%`** (`RES-4` split retroactively) | **`100%`** | **`100%`** (`RES-17`–`26`, `RES-30`) | **IMPROVED (`+100 pp`)** |
| **Daily Throughput (Excl. Retroactive `RES-27`)** | **`2.75`** cards/day (`4.75` PRs/day) | Sustain/improve | **`4.50`** cards/day (Days 5–6 complete; `3.50` planned tasks/day) | **IMPROVED (`+63.6%`)** |

*\*Note: On Day 8 PR #39 (`RES-25`), peer review caught a PowerShell here-string encoding artifact (`NUL`/`VT` bytes in `day8-frozen-flow-metrics.md`), fixed within minutes in `e5f2319`—demonstrating substantive technical review rather than an `ORG-06`/TDD-log omission.*

#### Process Improvement #2 — Single-PR Bundling, `13:00` Cutover & Defect Entry Gate (`v1.2`, Day 7)
Days 5–6 data ([`day6-flow-metrics.md`](./evidence/kanban/day6-flow-metrics.md) §5) revealed narrower secondary friction: `4/7` (`57.1%`) planned tasks still split across 2 sequential PRs (`1.57` PRs/task), merges clustered into `39–43 min` afternoon bursts (`14:15–15:46`), and `1` bug (`RES-27`) was logged retroactively (`0.00 h`). Enacted on `2026-12-27` (`RES-22`, PR #35), `kanban-policies.md` `v1.2` added five controls: **Defect Card Entry Gate**, **Single-PR Bundling Default**, **`13:00 (+03:00)` Mid-Day Review Cutover**, **Shared-File Stagger Rule**, and **Mandatory Local `./mvnw -B clean verify` (`>= 80%` JaCoCo) Gate**.

#### Table 2.8 — Process Improvement #2: Quantitative Before-and-After Verification

| Indicator | Before Imp. #2 (Days 5–6 Complete) | Transition (Day 7 Enactment) | Verified Post-`v1.2` (Day 8) | Verdict |
| :--- | :---: | :---: | :---: | :---: |
| **PRs Opened & Merged Before `13:00` Cutover** | `0 / 7` planned tasks (`39–43 min` bursts `14:15–15:46`) | `0 / 4` merged pre-`13:00` (`15:11–16:38`; `PR #32` opened pre-`13:00`) | **`3 / 3` (`100%`) pre-freeze PRs merged pre-`13:00`** (`#36` `11:01`, `#37` `11:17`, `#38` `11:35`; plus `#39` `12:05`) | **IMPROVED** |
| **Active Cycle Time on Closed Feature Cards** | `4.8–6.5 h` | `5.7–7.2 h` | **`1.9–2.1 h`** (`RES-24`, `RES-26`; `RES-25` closed in `1.43 h` active WIP) | **IMPROVED (`~-65%`)** |
| **Single-PR Card Bundling Rate** | **`1.57` PRs/task** (`57.1%` multi-PR) | **`1.33` PRs/card** (`RES-22` & `RES-23` = `1` PR; `RES-21` split only for CI failure demo) | **`RES-24` = `1` PR (`#37`); `RES-25` = `1` PR (`#39`)** *(`RES-26` had planned pre/post-tag SHA sync `#36`+`#38`, held `In Progress` until done)* | **IMPROVED** |
| **Retroactive `0.00 h` Bug Cards** | **`1`** (`RES-27`, `0.00 h`) + `2` opened during fix (`RES-28`, `RES-29`) | **`0`** | **`0`** | **IMPROVED** |
| **Shared-File Merge Conflicts & Post-`Done` PRs** | `0` conflicts / `0` post-`Done` | `0` / `0` | **`0` conflicts / `0` post-`Done` PRs** | **SUSTAINED** |
| **Git Integration & CI Gate Compliance** | `100%` Merge Commit ONLY | `100%` (`35/35` PRs) | **`100%` (`39/39` PRs, `127/127` tests + JaCoCo PASS)** | **SUSTAINED** |

---

## 3. Requirements Engineering, Validation & UML Design Evolution

### 3.1 Dual Elicitation & Stakeholder Alignment
- **Elicitation #1 — Semi-Structured Simulated Client Interview ([`docs/elicitation-1-interview.md`](./elicitation-1-interview.md), Owner: Abdul Samet Küçük, `PR #5` `3055b4a`):** Produced initial requirement candidates `CAND-01`–`CAND-13` and open questions `OQ-01`–`OQ-03` covering peak-hour bounds (`08:00–20:00`), duration (`30–120` min), conflict semantics, cancellation, admin oversight, and deferred features.
- **Elicitation #2 — Document & Policy Analysis + Wireframe Walkthrough ([`docs/elicitation-2-document-analysis.md`](./elicitation-2-document-analysis.md), Owner: Muhammet Topcu, `PR #6` `421e7f9`):** Reviewed facility usage rules and wireframe workflows (`W1`–`W3`) to cross-check completeness and scope discipline:
  - Approved **`E2-CAND-02`** (standardized room code `SR-101`/`LAB-201`, room type, and capacity visibility mapped to `UR-01`, `SYS-05`, `RES-7`).
  - Rejected **`E2-CAND-01`** (email reminders and color-coded calendar grid) as MVP scope creep (`REV-05`).
  - Surfaced `OQ-05` (uniform missing-header behavior) and `OQ-06` (past-interval guard via injectable `Clock`).

### 3.2 Independent Requirement Review (`Mehmet Balcı`, `REV-01`–`REV-06`)
Before freezing the SRS baseline, [`docs/requirement-review-record.md`](./requirement-review-record.md) recorded a structured peer review conducted with **`Mehmet Balcı`** (*Peer Student from Another SWE Project Team*) across all seven course quality criteria (Validity, Consistency, Completeness, Realism, Verifiability, Comprehensibility, Traceability). Six substantive issues were logged and resolved:

#### Table 3.1 — Independent Requirement Review Issues & Resolutions (`REV-01`–`REV-06`)

| Issue ID | Quality Dimension | Core Resolution Locked into `SRS.md` |
| :---: | :--- | :--- |
| **`REV-01`** | Completeness | Closed `OQ-03`: room deactivation (`active = false`) blocks new bookings (`409`) and hides the room from availability while **preserving existing bookings** for admin review (`SYS-07`, `SYS-08`, `SYS-12`). |
| **`REV-02`** | Consistency & Completeness | Separated malformed query/range (`400`), unknown room ID (`404`), and inactive/conflicting room (`409`). |
| **`REV-03`** | Completeness (State Edge) | Mandated immediate slot release for `CANCELLED` bookings and `409 Conflict` when re-cancelling `CANCELLED`/`COMPLETED` rows (`SYS-09`–`SYS-11`, State Diagram). |
| **`REV-04`** | Verifiability & Comprehensibility | Converted vague NFR wording into quantified thresholds (`p95 <= 250 ms`, `0` overlaps under `10` threads, cold start `<= 20 s` / health `<= 100 ms`, `100%` `403` + `0` leaks). |
| **`REV-05`** | Validity & Classification | Moved process/CI/TDD rules (`CAND-10`) out of functional requirements into `ORG-01`–`ORG-06` (`SRS.md` §9.1); rejected email reminders & rich calendar UI (`E2-CAND-01`). |
| **`REV-06`** | Comprehensibility & Verifiability | Locked strict half-open inequality `start1 < end2 && start2 < end1` so adjacent slots (`10:00–11:00` and `11:00–12:00`) are explicitly permitted (`SYS-06`). |

### 3.3 Chapter 4 SRS (`v1.1.1`) & Traceability Matrix (`v1.4`)
The consolidated [`docs/SRS.md`](./SRS.md) (`v1.1.1`, synced to `v1.0.0` `b988612`) adapts Sommerville Chapter 4 and ISO/IEC/IEEE 29148:2018 principles with zero TBDs remaining:
- **Requirements Baseline:** `6` User Requirements (`UR-01`–`UR-06`), `12` System Requirements (`SYS-01`–`SYS-12`) with Given–When–Then acceptance criteria, `4` quantified Product NFRs (`NFR-01`–`NFR-04`), and `6` Organizational/Process Requirements (`ORG-01`–`ORG-06`).
- **Detailed Specifications:** Form-Based Specs `FBS-01` (*Create Reservation*, Samet) & `FBS-02` (*Cancel Reservation*, Muhammet), the **7-rule Cancellation Decision Table** (§6.3, updated for `CR-01`/`CR-02`), and **Detailed Scenarios #1–#3** (§6.4).
- **Open Questions Closed:** All six tracked questions (`OQ-01`–`OQ-06`) were resolved and closed transparently (`OQ-01` & `OQ-02` enacted via `CR-01`/`CR-02`; `OQ-03` via `REV-01`; `OQ-04` via `REV-03`; `OQ-05` `403` missing/blank headers vs. `400` invalid role; `OQ-06` injectable `Clock` past-time guard).
- **End-to-End Traceability:** [`docs/traceability-matrix.md`](./traceability-matrix.md) (`v1.4`, `RES-13` → `RES-14` → `RES-23` → `RES-26`) maps every `UR-*`, `SYS-*`, `NFR-*`, `ORG-*`, and `CR-*` row from elicitation source → SRS/UML model → Jira card → merged PR → production class → automated test → `v1.0.0` release tag.

### 3.4 UML Design Evolution (`SRS.md` §8.1.1–8.1.5, `v1.0` → `v1.1`)
All five core Mermaid UML diagrams inside [`docs/SRS.md`](./SRS.md) §8.1 (rendered visually in the exported `SRS.pdf` / `SRS.docx`) evolved cleanly with code and approved change requests (`CR-01`/`CR-02`):

#### Table 3.2 — UML Design Evolution (`SRS.md` §8.1.1–8.1.5)

| Diagram (`SRS.md`) | Owner | Key Design Content | Evolution (`v1.0` → `v1.1`) |
| :--- | :--- | :--- | :--- |
| **`8.1.1` Use Case Diagram** | Muhammet Topcu | System boundary, `STUDENT` / `ADMIN` actors, `<<include>>` auth & validation reuse, indirect coordinator note | Updated `v1.1`: added `UC-09: Approve / Reject Pending Lab Reservation (CR-01)` for `ADMIN`. |
| **`8.1.2` Core Domain Class Diagram** | Muhammet Topcu | Pure domain entities & enums (`Room 1 → 0..* Reservation`), header-derived `userId`, zero framework boilerplate | Updated `v1.1`: added `REJECTED` enum literal and activated `PENDING_APPROVAL` in `ReservationStatus`. |
| **`8.1.3` Sequence Diagram #1 (Normal Flow)** | Muhammet Topcu | `Clock` validation, `PESSIMISTIC_WRITE` room lock, strict `<`/`>` overlap check, status resolution | Updated `v1.1`: checks `[CONFIRMED, PENDING_APPROVAL]` and routes `STUDENT + LABORATORY → PENDING_APPROVAL`. |
| **`8.1.4` Sequence Diagram #2 (Conflict Path)** | Emir Karaduman | Inactive room / overlap rejection, `@Transactional` rollback, lock release, sanitized `409 ApiError` | `v1.0` baseline unchanged structurally; `GlobalExceptionHandler` hardened in `DEF-02` (`PR #20`). |
| **`8.1.5` State Diagram (`Reservation`)** | Muhammet Topcu | Lifecycle states, transition guards, `409` invalid transition rejections (`REV-03`), `findByIdForUpdate` (`DEF-03`) | Updated `v1.1`: activated `PENDING_APPROVAL`, added `REJECTED` terminal state, `approve`/`reject` transitions, and `CR-02` 15-min student cutoff guard. |

---

## 4. Architecture, Justified Trade-Offs & Repository / CI Governance

### 4.1 Git Collaboration & Code Review Summary (`ORG-01`)

#### Branching Strategy & 100% Merge Commit ONLY Policy
All development on `study-room-reservation` followed a strict trunk-based feature-branch workflow anchored on a protected `main` branch. Direct commits to `main` were disabled; every code, test, infrastructure, and documentation change was developed on a short-lived, Jira-linked branch (`feat/RES-<id>-*` or `chore/RES-<id>-*`) and integrated exclusively via Pull Requests. Branch protection rules enforced two mandatory merge gates on every PR: (1) a passing GitHub Actions CI run (`build-and-test`, including the JaCoCo `>= 80%` coverage gate) and (2) at least one substantive peer review approval from a teammate who did not author the branch.

Squash merging and rebase merging were intentionally disabled at the repository level so that **100% of Pull Requests (`37/37` up to `v1.0.0` Code Freeze; `39/39` as of the Day 8 post-freeze baseline `3073238`)** were integrated using **Merge Commit ONLY**. Preserving full commit topology on `main` directly supports Test-Driven Development auditability (`ORG-01`, [`docs/tdd-evidence.md`](./tdd-evidence.md)): every individual **Red**, **Green**, and **Refactor** commit across all six TDD cycles (`TDD-1`–`TDD-6`) remains permanently verifiable by its 40-character SHA without synthetic log reconstruction.

#### Substantive Peer Review Highlights & Workflow Evolution
Peer reviews functioned as an active defect-prevention gate rather than superficial sign-offs:
- **Security & Concurrency Hardening (`PR #20` / `RES-18`):** Review and integration testing surfaced `DEF-02` (leaking internal `java.lang.Boolean` Jackson types in `400` responses) and aligned `AdminService.updateRoomStatus` with `PESSIMISTIC_WRITE` (`findByIdForUpdate`) locking.
- **Documentation & Traceability Precision (`PR #36` & `PR #38` / `RES-26`):** Cross-checks verified all 40-character Red/Green/Refactor SHAs across `TDD-1`–`TDD-6`, flagged an exception-handler count discrepancy in `docs/unresolved-limitations.md`, and coordinated keeping `RES-26` open until the final `v1.0.0` tag SHA was synchronized.
- **Independent Setup Verification (`PR #37` / `RES-24` & `PR #39` / `RES-25`):** Executing `docs/SETUP.md` on a clean Windows 11 machine surfaced five concrete platform friction points (`F-01`–`F-05`), all resolved in `PR #37` and independently re-verified on `v1.0.0` (`b988612`). On `PR #39`, peer review also caught `7` stray binary control bytes (`3×0x00` NUL, `4×0x0B` VT) in `day8-frozen-flow-metrics.md` and a Day 5 retroactive-bug count discrepancy, resolved in `e5f2319` prior to merge.
- **Kanban Workflow Iterations ([`docs/kanban-policies.md`](./kanban-policies.md)):** Process Improvement #1 (`v1.1`, Day 4 → Day 6) introduced the Pre-PR Readiness Checklist (`.\mvnw.cmd clean verify` + `ORG-06`), achieving `0` rework rounds across `PR #20`–`#30` and keeping max active Cycle Time `<= 1.0 day`. Process Improvement #2 (`v1.2`, Day 7 → Day 8) enforced single-PR bundling and a `13:00` review cutover, enabling all Day 8 freeze and evidence PRs (`PR #36`–`#39`) to merge before `13:00`.

#### Table 4.1 — Git Collaboration Governance Summary (Day 8 Baseline `3073238`)

| Metric / Policy | Verified Result | Evidence / Reference |
| :--- | :--- | :--- |
| **Branching Model** | Protected `main` + short-lived `feat/RES-*` / `chore/RES-*` | GitHub branch protection (`ORG-01`) |
| **Merge Strategy** | **100% Merge Commit ONLY** (Squash/Rebase disabled) | `37/37` PRs at `v1.0.0` (`39/39` as of Day 8 `3073238`) |
| **Peer Review Gate** | `>= 1` substantive approval + green CI required | GitHub PR history (`PR #1`–`PR #39`) |
| **TDD History Integrity** | All `6` Red → Green → Refactor cycles preserved verbatim | [`docs/tdd-evidence.md`](./tdd-evidence.md), `docs/evidence/tdd/` |
| **Workflow Improvements** | `0` rework rounds (`PR #20`–`#30`); pre-`13:00` Day 8 merges | [`docs/kanban-policies.md`](./kanban-policies.md) (`v1.1`, `v1.2`) |

#### Table 4.2 — Non-Merge Commit Distribution (`main`, Day 8 Baseline `3073238`)

| Contributor | Git Author Name | Non-Merge Commits (`main`) | Share |
| :--- | :--- | :---: | :---: |
| **Emir Karaduman** | `Emir Karaduman` | `25` | `37.3%` |
| **Muhammet Topcu** | `mantuhotep` | `23` | `34.3%` |
| **Abdul Samet Küçük** | `61XeNoN` | `19` | `28.4%` |
| **Total** | — | **`67`** | **`100.0%`** |

### 4.2 High-Level Layered Architecture (`v1.0.0`)
The Study Room & Laboratory Reservation backend is structured as a modular, layered monolithic REST API built with **Java 21** and **Spring Boot `4.2.1`**. The codebase enforces a strict unidirectional dependency chain (`Controller → Service → Repository → Domain`): HTTP controllers never invoke repositories directly, and JPA entities remain isolated from transport concerns.

```mermaid
flowchart TB
    Client["HTTP Client (STUDENT / ADMIN)"] --> Ctrl["API / Controller Layer<br/>RoomController · ReservationController<br/>ReservationCancellationController · AdminController"]
    Ctrl --> Svc["Service Layer (@Transactional)<br/>RoomService · ReservationService<br/>ReservationCancellationService · AdminService<br/>Validators: ReservationTimeValidator · ReservationOverlapValidator"]
    Svc --> Repo["Persistence Layer (Spring Data JPA)<br/>RoomRepository (PESSIMISTIC_WRITE)<br/>ReservationRepository (JpaSpecificationExecutor + PESSIMISTIC_WRITE)"]
    Repo --> DB[("Relational Database<br/>H2 In-Memory (Test/CI) · PostgreSQL 16 (Docker Runtime)")]
    Ctrl -.-> Ex["Cross-Cutting: GlobalExceptionHandler & ApiError (NFR-04)"]
    Svc -.-> Cfg["Cross-Cutting: ClockConfig (Europe/Istanbul, OQ-06)"]
```

*Figure 4.1: High-level layered backend architecture (`v1.0.0`), showing unidirectional dependencies and cross-cutting `GlobalExceptionHandler` and `ClockConfig` boundaries.*

#### Table 4.3 — Package & Layer Responsibilities (`v1.0.0`)

| Layer / Package | Key Components (`v1.0.0`) | Primary Responsibilities |
| :--- | :--- | :--- |
| **API / Controller & DTO** (`controller`, `dto`) | `RoomController`, `ReservationController`, `ReservationCancellationController`, `AdminController`, Request/Response DTOs | HTTP routing, JSON serialization, `@Valid` payload validation, header extraction (`X-User-Id`, `X-User-Role`), and deterministic HTTP status codes (`200`, `201`). |
| **Business / Service** (`service`) | `RoomService`, `ReservationService`, `ReservationCancellationService`, `AdminService`, `ReservationTimeValidator`, `ReservationOverlapValidator` | `@Transactional` boundaries, role/ownership authorization (`OQ-05`), campus hours & duration validation (`SYS-01`, `SYS-02`), concurrency serialization (`SYS-04`), overlap checks (`SYS-06`), `CR-01` lab approval workflow, and `CR-02` 15-minute student cancellation cutoff. |
| **Persistence / Repository** (`repository`) | `RoomRepository`, `ReservationRepository` | Spring Data JPA queries, `JpaSpecificationExecutor` dynamic admin filtering (`SYS-08`), JPQL overlap/availability queries, and row-level `PESSIMISTIC_WRITE` locks (`findByIdForUpdate`). |
| **Domain Model** (`domain`) | `Room`, `Reservation`, `RoomType`, `ReservationStatus`, `UserRole` | Core JPA entities, `VARCHAR(32)` string-mapped enums (`PENDING_APPROVAL`, `CONFIRMED`, `CANCELLED`, `COMPLETED`, `REJECTED`), constraints, and audit timestamps (`createdAt`). |
| **Cross-Cutting** (`exception`, `config`) | `GlobalExceptionHandler`, `ApiError`, custom domain exceptions, `ClockConfig` | Sanitized exception-to-HTTP mapping (`400`/`403`/`404`/`409`) with zero stack-trace or internal class leaks (`NFR-04`, `DEF-02`); injectable `java.time.Clock` (`Europe/Istanbul`) for deterministic testing (`OQ-06`, `CR-02`). |

### 4.3 Justified Architectural Trade-Offs

1. **Trade-Off #1 — Layered Monolithic REST API vs. Microservices / Hexagonal Architecture**
   - **Decision:** Deploy a single Spring Boot layered monolith (`Controller → Service → Repository`) with focused validator components (`ReservationTimeValidator`, `ReservationOverlapValidator`).
   - **Alternatives Considered:** Separate `Room` and `Reservation` microservices, or strict Hexagonal (Ports & Adapters) architecture.
   - **Rationale:** The domain is cohesive and delivered by a 3-developer team under an 8-day implementation schedule. A layered monolith keeps cross-entity ACID transactions (`Room` + `Reservation`), local debugging, and CI execution simple while isolating core rules into unit-testable validators (`100.00%` line coverage in `com.campus.reservation.service`).
   - **Accepted Consequences & Mitigation:** All endpoints scale as a single JVM process sharing one schema. Decomposing validation logic into single-responsibility beans prevented "god service" bloat across `CR-01` and `CR-02`.

2. **Trade-Off #2 — Pessimistic Database Locking (`PESSIMISTIC_WRITE`) vs. Optimistic Locking (`@Version`) or JVM `synchronized`**
   - **Decision:** Acquire a row-level `@Lock(LockModeType.PESSIMISTIC_WRITE)` (`SELECT ... FOR UPDATE`) inside `@Transactional` on the target `Room` row before overlap validation (`SYS-04`, `NFR-02`) and room-status updates (`RES-18`), and on the `Reservation` row during concurrent cancellation (`DEF-03`) and **`CR-01` approve/reject decisions (`AdminService.decidePendingReservation`)**.
   - **Alternatives Considered:** Optimistic locking (`@Version`), PostgreSQL exclusion constraints alone, or JVM-level `synchronized` blocks.
   - **Rationale:** Overlap prevention is a multi-row range query where `@Version` on `Reservation` cannot block phantom inserts, and JVM locks fail across multiple instances. Locking the parent `Room` row serializes competing requests *only* for that room while keeping other rooms concurrent.
   - **Accepted Consequences & Mitigation:** Competing requests for the same room queue briefly. Because each booking executes only indexed SQL operations with no external I/O, lock hold time stays in the low milliseconds—verified under `NFR-02` (`10` threads: `1×201 Created`, `9×409 Conflict`, `0` overlaps) and `NFR-01` (`p95 <= 250 ms`).

3. **Trade-Off #3 — Dual Database Profile (In-Memory H2 for Test/CI vs. PostgreSQL 16 in Docker Runtime)**
   - **Decision:** Execute unit, integration, NFR, and CI tests against in-memory H2 (`default` profile) while running PostgreSQL 16 (`docker` profile) via Docker Compose for deployment.
   - **Alternatives Considered:** Running PostgreSQL Testcontainers on every TDD cycle, or deploying H2 in production.
   - **Rationale:** H2 keeps `.\mvnw.cmd clean verify` fast (~24 s Maven execution in CI `#154` for `127` tests + JaCoCo) with zero Docker dependency during rapid Red–Green–Refactor loops, whereas PostgreSQL 16 ensures real multi-connection ACID durability and production-grade row locking.
   - **Accepted Consequences & Mitigation (Validated in Practice):** Dialect differences between H2 and PostgreSQL surfaced directly during `RES-21` (PR #33): a nullable-parameter JPQL filter in `GET /api/admin/reservations` passed on H2 but failed on PostgreSQL (`SQLState 42P18`: untyped `NULL` parameter). Migrating the query to Spring Data `JpaSpecificationExecutor` resolved the issue cleanly and validated our policy of always running end-to-end smoke checks against live PostgreSQL before release. Similarly, Hibernate `ddl-auto=update` was accepted for `v1.0.0` schema parity with Flyway migrations logged as the next step for breaking schema changes (`UL-05`).

4. **Trade-Off #4 — Header-Based Simulated Authentication (`X-User-Id`, `X-User-Role`) vs. Full JWT / Campus SSO**
   - **Decision:** Parse caller identity and role from HTTP headers (`X-User-Id`, `X-User-Role`) enforced uniformly in the service layer (`OQ-05`, `NFR-04`).
   - **Alternatives Considered:** Full Spring Security with JWT issuance or campus OAuth2/OIDC SSO.
   - **Rationale:** Real identity management is outside the academic MVP boundary (`UL-01`). Simulated headers enabled full verification of role-based access control (`STUDENT` vs. `ADMIN`), ownership boundaries (`SYS-09`), and `403` precedence (`NFR-04`: `15/15` unauthorized requests rejected with `403`) without consuming core domain schedule.
   - **Accepted Consequences & Mitigation:** Raw headers are spoofable and unsuitable for public exposure. Keeping header validation isolated at the boundary allows plugging in a Spring Security / JWT filter later without modifying core booking or cancellation rules.

### 4.4 End-to-End Toolchain Integration (Jira – GitHub – Actions – Docker)
To enforce traceability (`ORG-05`), automated quality gates (`ORG-02`, `ORG-03`), and reproducible delivery (`NFR-03`), four engineering tools were integrated into a single closed-loop workflow from requirement card to containerized runtime.

```mermaid
flowchart LR
    Jira["1. Jira Kanban<br/>RES-* cards · WIP limits<br/>Ready[3] · In Progress[3] · Review[2]"] -->|Branch naming feat/RES-id-*| Git["2. GitHub Repository<br/>Protected main · PRs<br/>Peer Review · Merge Commit ONLY"]
    Git -->|push / pull_request trigger| CI["3. GitHub Actions CI<br/>Job 1: build-and-test (JDK 21, clean verify, JaCoCo >=80%)<br/>Job 2: package-release (needs: build-and-test, JAR)"]
    CI -->|Green check required + Artifacts| Git
    Git -->|Annotated tags v0.1.0 / v0.2.0 / v1.0.0| Docker["4. Docker Compose Runtime<br/>Multi-stage JDK/JRE 21 + postgres:16-alpine<br/>seed-postgres.sql · /actuator/health · APP_IMAGE rollback"]
    Docker -->|Verified logs & setup feedback| Jira
```

*Figure 4.2: Closed-loop toolchain integration connecting Jira Kanban planning, protected GitHub PR governance, GitHub Actions CI quality gates, and containerized Docker Compose delivery.*

#### Table 4.4 — Toolchain Integration Matrix

| Pipeline Stage | Tool | Trigger / Input | Automated / Policy Gate | Outputs & Verifiable Artifacts |
| :--- | :--- | :--- | :--- | :--- |
| **1. Work Planning & Flow** | **Jira Kanban** | Requirements (`SRS.md`) & Change Requests (`CR-01`/`CR-02`) | Explicit WIP limits (`Ready [3]`, `In Progress [3]`, `Review [2]`), Pre-PR Checklist (`v1.1`), single-PR bundling (`v1.2`), DoD | Tracked `RES-1`–`RES-30` cards, Day 4/6/7/8 CSV exports & flow metrics (`docs/evidence/kanban/`) |
| **2. Source Control & Review** | **GitHub (`main` + PRs)** | Short-lived branch (`feat/RES-<id>-*`, `chore/RES-<id>-*`) linked to Jira key | Branch protection on `main`: `>= 1` peer approval, green `build-and-test` check, **100% Merge Commit ONLY** (Squash/Rebase disabled) | `39` auditable Day 8 PR merge commits, `67` non-merge commits, intact `TDD-1`–`TDD-6` SHAs, annotated tags (`v0.1.0`, `v0.2.0`, `v1.0.0`) |
| **3. Continuous Integration** | **GitHub Actions** ([`ci.yml`](../.github/workflows/ci.yml)) | `push` (`main`, `feat/**`, `fix/**`, `chore/**`) & `pull_request` (`main`) | `build-and-test` (`ubuntu-latest`, Temurin JDK 21, `./mvnw -B clean verify`, JaCoCo `>= 80%` line gate); `package-release` gated by `needs: build-and-test` & `if: success()` | `junit-test-reports-<run>` & `jacoco-coverage-<run>` uploaded `if: always()`; `reservation-app-<sha>` JAR uploaded on green runs only; proven via `#153` → `#154` |
| **4. Reproducible Delivery & Operations** | **Docker & Docker Compose** | [`Dockerfile`](../Dockerfile) (multi-stage JDK/JRE 21 Alpine), [`docker-compose.yml`](../docker-compose.yml), `.env` (gitignored) | PostgreSQL 16 `pg_isready` healthcheck before `app` start; `/actuator/health` liveness/readiness probe (`NFR-03`); `APP_IMAGE` override for rollback | One-command startup (`10.31 s` author / `15.14 s` independent reset), `12` idempotently seeded rooms, `v0.2.0` ↔ `v1.0.0-rc` rollback proof (`0` data loss) |

---

## 5. Controlled Change Management & Requirement Change Through Tests

### 5.1 Mid-Project Change Requests (`CR-01` & `CR-02`)
Following the `v0.1.0` MVP walkthrough, two deferred watchlist questions (`OQ-01` and `OQ-02`) were formally approved at **Simulated Client Checkpoint #2** ([`docs/client-cr-feedback.md`](./client-cr-feedback.md), `2026-12-25`). Before writing any implementation code, full technical, API, UML, risk, and impacted-test analyses were recorded in [`docs/change-log.md`](./change-log.md) (`v1.0` → `v1.1`):

#### Table 5.1 — Approved Mid-Project Change Requests (`CR-01` & `CR-02`)

| CR ID | Original `v0.1.0` Rule | Approved Post-CR (`v0.2.0`) Rule | Concurrency & Security Safeguard |
| :---: | :--- | :--- | :--- |
| **`CR-01`** | All valid bookings (`STUDY_ROOM` & `LABORATORY`) entered `CONFIRMED` immediately; `PENDING_APPROVAL` remained dormant. | `STUDENT` `LABORATORY` bookings start in **`PENDING_APPROVAL`** (blocking overlaps and availability). `ADMIN` calls `PATCH /api/admin/reservations/{id}/approve` (`→ CONFIRMED`) or `/reject` (`→ REJECTED`, slot released). `STUDY_ROOM` and `ADMIN` lab bookings remain instant `CONFIRMED`. | Applied `DEF-03` preventive rule: `ReservationRepository.findByIdForUpdate(id)` (`PESSIMISTIC_WRITE`) serializes concurrent approve/reject/cancel races; non-`ADMIN` or missing/blank headers return `403`. |
| **`CR-02`** | `STUDENT` owners could cancel their active booking at any time without cutoff. | `STUDENT` cancellations require **`now(clock) <= startTime - 15 min`** (inclusive). `< 15 min` or past start returns **`409 Conflict`**. `ADMIN` retains unconditional override. | Authorization runs strictly before cutoff evaluation (`403` before `409` — no state/time probing); uses injected `java.time.Clock` (`Europe/Istanbul`). |

### 5.2 Requirement Change Through Tests (`TDD-6` — `RES-14`, PR #28 `8d6cea2`)
Both change requests were enacted through a single auditable **Red → Green → Refactor** cycle documented in [`docs/tdd-evidence.md`](./tdd-evidence.md):
- **Red (`30ce6308d5dc65613c743def4e81ff7527df5fab`, [`tdd6-red.txt`](./evidence/tdd/tdd6-red.txt)):** Added `ChangeRequestTdd6IntegrationTest` (5 end-to-end tests incl. 10-round concurrent approve-vs-reject race) and updated impacted MVP test expectations against compiling stubs → `Tests run: 57, Failures: 13, Errors: 1, Skipped: 0` (proving old `v0.1.0` rules failed specifically).
- **Green (`e0ac564afdddbb5ce636fa5fcd92355ead5f8797`, [`tdd6-green.txt`](./evidence/tdd/tdd6-green.txt)):** Activated `ACTIVE_STATUSES = [CONFIRMED, PENDING_APPROVAL]`, added `ReservationStatus.REJECTED`, implemented locked `approve`/`reject` endpoints, injected `Clock` into `ReservationCancellationService`, and expanded `NFR-04` unauthorized matrix to `15/15` → `Tests run: 120, Failures: 0, Errors: 0, Skipped: 0` (`BUILD SUCCESS`).
- **Refactor (`1e7aabbb749bff4c6ef87361079aafbd13efc9bf`, [`tdd6-refactor.txt`](./evidence/tdd/tdd6-refactor.txt)):** Extracted `AdminService.decidePendingReservation`, `ReservationService.resolveInitialStatus`, and `ReservationCancellationService.enforceStudentCancellationCutoff`, added 3 unit tests, and synced `SRS.md` (`v1.1`), `api-contract.md`, `change-log.md` (`v1.1`), and `traceability-matrix.md` (`v1.1`) → `Tests run: 123, Failures: 0, Errors: 0, Skipped: 0`, `All coverage checks have been met.` (`BUILD SUCCESS`).

### 5.3 Existing MVP Test Classes Intentionally Replaced / Updated

#### Table 5.2 — Impacted MVP Test Classes Updated for `CR-01` / `CR-02` (`TDD-6`)

| Test Class | Obsolete `v0.1.0` Expectation Replaced | Post-CR `TDD-6` Verification |
| :--- | :--- | :--- |
| `AdminAvailabilityEndToEndIntegrationTest` | Booked `LAB-201` as `STUDENT` expecting `CONFIRMED` | Expects `PENDING_APPROVAL`, slot holding, and admin filter flow |
| `ReservationCancellationEndToEndIntegrationTest` | `createBooking(...)` helper hardcoded `CONFIRMED` for `LAB-301` (`STUDENT`) | Parameterized expected status (`STUDY_ROOM → CONFIRMED`; `STUDENT` `LAB → PENDING_APPROVAL`) |
| `ReservationServiceTest` | Treated all `POST` requests as instant `CONFIRMED` | Verifies `STUDENT + LAB → PENDING_APPROVAL`, `ADMIN + LAB → CONFIRMED`, `STUDY_ROOM → CONFIRMED` |
| `ReservationOverlapValidatorTest` | Asserted `ACTIVE_STATUSES == [CONFIRMED]` | Updated to `[CONFIRMED, PENDING_APPROVAL]` blocking set |
| `ReservationCancellationServiceTest` | 1-arg constructor without `Clock`; hardcoded past date `2026-12-24`; unrestricted student cancel | Injected `Clock.fixed(...)`; added `15m 00s` (`200`), `14m 59s` (`409`), past (`409`), `ADMIN` override (`200`), non-owner `403` |
| `ReservationCancellationControllerTest` | Hardcoded `2026-12-24` fixture that expires under `CR-02` cutoff | Dynamic `LocalDate.now(clock).plusDays(1)` + near-start sanitized `409` test |

*(Note: Both existing booking-concurrency suites—`integration/ReservationBookingConcurrencyIntegrationTest` (`IT #1` / `RES-17`) and `service/ReservationConcurrencyIntegrationTest` (`TDD-2` / `RES-9`)—targeted `RoomType.STUDY_ROOM` exclusively and remained valid unchanged.)*

---

## 6. Verification, Coverage, Measurable NFRs & Quality Gate Proofs

### 6.1 Multi-Layer Automated Test Strategy (`127 / 127` Passing Across `20` Classes)
Every PR executes `./mvnw -B clean verify` in GitHub Actions CI ([`.github/workflows/ci.yml`](../.github/workflows/ci.yml)), compiling with JDK 21, running all 20 JUnit 5 test classes against H2, and enforcing the unfiltered `>= 80%` JaCoCo line-coverage gate:

#### Table 6.1 — Automated Test Suite Breakdown (`.\mvnw.cmd clean verify`)

| Test Layer (Package) | Classes | Tests | Verified Scope |
| :--- | :---: | :---: | :--- |
| **Acceptance (`acceptance`)** | `2` | **`4`** | `AT #1–#2` (`CoreUserJourneysAcceptanceTest`), `AT #3a–#3b` (`CancellationAndChangeRequestAcceptanceTest`) |
| **Integration E2E (`integration`)** | `4` | **`21`** | `IT #1` (10-thread race, `DEF-01`), `IT #2` (admin/availability, `DEF-02`), `IT #3` (15×2-thread cancel race, `DEF-03`), `TDD-6` (`CR-01`/`CR-02`) |
| **NFR Verification (`nfr`)** | `1` | **`4`** | `NfrVerificationIntegrationTest` (`NFR-01`–`NFR-04` automated measurements & assertions) |
| **Controller / MockMvc (`controller`)** | `4` | **`25`** | `AdminControllerIntegrationTest` (`7`), `ReservationCancellationControllerTest` (`7`), `ReservationControllerIntegrationTest` (`6`), `RoomControllerIntegrationTest` (`5`) |
| **Service & Unit / Concurrency (`service`)** | `7` | **`69`** | `AdminServiceTest` (`9`), `ReservationCancellationServiceTest` (`19`), `ReservationConcurrencyIntegrationTest` (`1`), `ReservationOverlapValidatorTest` (`12`), `ReservationServiceTest` (`10`), `ReservationTimeValidatorTest` (`14`), `RoomServiceTest` (`4`) |
| **Repository & Context (`repository`, root)** | `2` | **`4`** | `DomainRepositorySmokeTest` (`3`), `ReservationApplicationTests` (`1`) |
| **Total (`.\mvnw.cmd clean verify`)** | **`20`** | **`127`** | **`0` failures, `0` errors, `0` skipped — `BUILD SUCCESS`** (archived in [`at3-pass.txt`](./evidence/at3-pass.txt)) |

### 6.2 Balanced Team TDD Evidence (`TDD-1`–`TDD-6`: `2 + 2 + 2`)
Complete 40-character commit SHAs, terminal excerpts, and all `16` raw Red/Green/Refactor logs are consolidated in [`docs/tdd-evidence.md`](./tdd-evidence.md):

#### Table 6.2 — Master TDD Attribution Matrix (`TDD-1`–`TDD-6`)

| Cycle | Jira & PR | Owner | Key Business Rules Proven First | Red → Green → Refactor (Short SHAs) |
| :---: | :--- | :--- | :--- | :--- |
| **`TDD-1`** | `RES-6`, PR #9 | Emir Karaduman | `SYS-01`, `SYS-02`: `08:00–20:00`, `30–120` min, `OQ-06` past-time guard | `59f76e6` → `da18832` → `b3568e2` |
| **`TDD-2`** | `RES-9`, PR #17 | Emir Karaduman | `SYS-03`, `SYS-04`, `NFR-02`: `PESSIMISTIC_WRITE` booking race serialization | `d902da2` → `8fa559b` → `0fda387` |
| **`TDD-3`** | `RES-7`, PR #11 | Abdul Samet Küçük | `SYS-05`–`SYS-07`, `REV-06`: availability query, strict `<`/`>` overlap & adjacent slots | `1f42e55` → `e3bbed8` → `fd54d1d` |
| **`TDD-4`** | `RES-10`, PR #14 | Abdul Samet Küçük | `SYS-08`, `SYS-12`, `REV-01`: admin filters & non-destructive room toggle | `9b9b1f8` → `f1272b6` → `a04cba4` |
| **`TDD-5`** | `RES-8`, PR #10 | Muhammet Topcu | `SYS-09`–`SYS-11`, `REV-03`: cancellation auth, `409` state guards, slot release | `ff92f13` → `4a36916` → `8e5813c` |
| **`TDD-6`** | `RES-14`, PR #28 | Muhammet Topcu | `CR-01` lab approval (`PENDING_APPROVAL`/`REJECTED`) & `CR-02` 15-min cutoff | `30ce630` → `e0ac564` → `1e7aabb` |

### 6.3 JaCoCo `0.8.12` Coverage Results & Measurable NFR Verification

#### Automated Coverage Gate (Zero `<excludes>` in `pom.xml`)
Configured in [`pom.xml`](../pom.xml) as `jacoco-check` (`BUNDLE` `LINE COVEREDRATIO >= 0.80` during `verify`):

#### Table 6.3 — JaCoCo `0.8.12` Unfiltered Bundle & Core `service/` Coverage

| Scope & Snapshot | Classes | Line Coverage | Branch Coverage | Instruction Coverage | Method Coverage | Complexity Coverage |
| :--- | :---: | :---: | :---: | :---: | :---: | :---: |
| **Day 6 Archive (`ab9ec7f`, [`jacoco-coverage-report.md`](./evidence/jacoco-coverage-report.md))** | `31` | **`91.74%`** (`333/363`) | **`92.16%`** (`94/102`) | **`92.41%`** (`1,425/1,542`) | **`88.10%`** (`111/126`) | **`87.57%`** (`155/177`) |
| **Day 8 / `v1.0.0` (`0359cd5`+, incl. `ReservationRepository` default method)** | `32` | **`92.00%`** (`345/375`) | **`92.73%`** (`102/110`) | **`92.77%`** (`1,501/1,618`) | **`88.37%`** (`114/129`) | **`88.04%`** (`162/184`) |
| **Core `com.campus.reservation.service` (Unchanged Business Logic)** | `8` | **`100.00%`** (`184/184`) | **`97.83%`** (`90/92`) | **`100.00%`** (`821/821`) | **`100.00%`** (`45/45`) | **`97.80%`** (`89/91`) |

- **Exact Accounting of `30` Uncovered Non-Business Lines (`375 - 345 = 30`):**
  1. `Room` JPA setters (`setCode`, `setName`, `setType`, `setCapacity`): **`8` lines** (`0` branches; only `setActive` is mutated in production).
  2. `Reservation` unused JPA setters + defensive `@PrePersist` null-fallback branches: **`12` lines** (`2` branches).
  3. `GlobalExceptionHandler` secondary/defensive handlers (`MethodArgumentNotValidException`, `MissingServletRequestParameterException`, `IllegalArgumentException`, unexpected `500` catch-all): **`8` lines** (`3` branches).
  4. `ReservationApplication.main(String[])` JVM entry point: **`2` lines** (`0` branches).
  *(The remaining `3` missed branches are `1` null-body ternary branch in `AdminController` and `2` of `16` boolean sub-branches in 4-way null/blank header guards inside `AdminService` and `ReservationService`.)*
- No assertion-free tests were written to chase `100%` on boilerplate; see [`docs/unresolved-limitations.md`](./unresolved-limitations.md) (`UL-07`).

#### Table 6.4 — Measurable Product NFR Verification (`NFR-01`–`NFR-04`)

| NFR ID | Target Threshold | Measured Result & Environment | Evidence Artifact | Status |
| :---: | :--- | :--- | :--- | :---: |
| **`NFR-01`** | `p95 <= 250 ms`, `0%` unexpected `5xx` (20 threads, `50` rooms / `1,000` rows) | **GET `p95 = 33.65 ms`**, **POST `p95 = 20.88 ms`**, **`0` `5xx`** (H2 CI, `ab9ec7f`) | [`nfr-summary.md`](./evidence/nfr/nfr-summary.md) | **PASS** *(see `UL-04`)* |
| **`NFR-02`** | `0` overlapping active records (`1×201`, `N-1×409` under `10` threads) | **`1×201 Created`**, **`9×409 Conflict`**, **`1` persisted row**, **`0` overlaps** | [`nfr-summary.md`](./evidence/nfr/nfr-summary.md), [`it1-pass.txt`](./evidence/it1-pass.txt) | **PASS** |
| **`NFR-03`** | Cold startup `<= 20 s`; `/actuator/health` `200 UP` in `<= 100 ms` | **H2 CI:** `/actuator/health` `p95 = 4.82 ms` (`details_hidden=true`, `/actuator/env=404`). **Emir Docker PG16:** cold reset **`10.31 s`** (`app` `5.13 s`, health `17.3 ms`). **Samet fresh Windows 11 PG16:** pure cold start **`15.14 s <= 20 s`** (`app` `7.285 s`, health `30.0 ms`; initial run `63.0 ms`). | [`nfr-summary.md`](./evidence/nfr/nfr-summary.md), [`SETUP.md`](./SETUP.md) §6, [`independent-setup-report.md`](./evidence/independent-setup-report.md) | **PASS** |
| **`NFR-04`** | `100%` unauthorized rejected with `403`, `0` DB mutations, `0` stack traces | **`15 / 15`** unauthorized requests rejected with `403`, **`0`** mutations, **`0`** stack-trace/type leaks | [`nfr-summary.md`](./evidence/nfr/nfr-summary.md) | **PASS** |

### 6.4 Defect Learning, Controlled Fault Injection & CI Gate Proofs

#### 6.4.1 Defect Log Analysis & Preventive Quality Rules ([`docs/defect-log.md`](./defect-log.md))
During Day 5 integration and concurrency hardening (`RES-17`, `RES-18`, `RES-19`), the team discovered, reproduced, fixed, and regression-tested **three genuine defects**—one owned by each member—with raw pre-fix failure logs ([`def01-reproduction.txt`](./evidence/def01-reproduction.txt), [`def02-reproduction.txt`](./evidence/def02-reproduction.txt), [`def03-reproduction.txt`](./evidence/def03-reproduction.txt)). **Every defect yielded a concrete, enforceable engineering or testing policy** applied across all subsequent `v0.2.0` and `v1.0.0` work:

#### Table 6.5 — Defect Log Summary & Preventive Policy Changes (`DEF-01`–`DEF-03`)

| Defect & Jira | Owner | Severity & Category | Root Cause | Fix Commit / PR & Proof | Concrete Preventive Action Adopted |
| :---: | :--- | :--- | :--- | :--- | :--- |
| **`DEF-01`** (`RES-29`) | Emir Karaduman | **High** — Input Validation / Persistence (`SYS-03`, `NFR-04`) | `Reservation.userId` had `@Column(length = 64)`, but `ReservationService.authenticateCaller(...)` only checked blankness; a `65`-char `X-User-Id` hit DB `INSERT` after lock acquisition and threw `HTTP 500 DataIntegrityViolationException` (`SQLState 22001`). | `69a37d2` (PR #25, merge `6143959`); verified in `ReservationBookingConcurrencyIntegrationTest` & [`it1-pass.txt`](./evidence/it1-pass.txt) (`102/102`). | **Schema-to-Service Length Mirroring & `N+1` Boundary Rule:** Every `@Column(length = N)` field must be checked in the service layer *before* acquiring DB locks, paired with an `N+1` negative test. |
| **`DEF-02`** (`RES-27`) | Abdul Samet Küçük | **High** — Security / Error Sanitization (`NFR-04`, `SYS-12`) | `GlobalExceptionHandler.handleMalformedRequest(...)` forwarded raw `ex.getMessage()` verbatim, leaking `java.lang.Boolean` and Jackson parser internals on malformed JSON (`{"active": "yes"}`). | `2dfcb71` (PR #20, merge `d8a7b95`); fixed-message handlers verified in `AdminAvailabilityEndToEndIntegrationTest` & [`it2-pass.txt`](./evidence/it2-pass.txt) (`92/92`). | **Mandatory Sanitized-Error Assertion & Handler Rule:** All malformed-input tests assert `not(containsString("java.lang" / "Exception" / "com.campus"))`, and framework `@ExceptionHandler` methods never forward raw `ex.getMessage()`. |
| **`DEF-03`** (`RES-28`) | Muhammet Topcu | **Medium** — Concurrency / State Integrity (`SYS-10`, `REV-03`) | `ReservationCancellationService.cancelReservation(...)` used unlocked `findById(...)`; under `READ_COMMITTED`, simultaneous owner+admin `DELETE` calls both read `CONFIRMED` and succeeded (`200` + `200` instead of `200` + `409`). | `2c06018` (PR #24, merge `65f8cc8`); added `@Lock(PESSIMISTIC_WRITE)` `findByIdForUpdate`, verified across `15×2` concurrent rounds ([`def03-fix-pass.txt`](./evidence/def03-fix-pass.txt), `102/102`). | **Mandatory Row-Locking & Concurrency Regression Rule:** Every `@Transactional` read-check-write state transition must acquire `PESSIMISTIC_WRITE` (`findByIdForUpdate`) and include an `ExecutorService` + `CountDownLatch` race test—applied directly to Day 6 `CR-01` approve/reject (`TDD-6`). |

#### 6.4.2 Controlled Fault Injection Proof (`RES-22`, Day 7)
To prove our automated suite validates true domain invariants rather than superficial coverage, a **Controlled Fault Injection** experiment was executed on Day 7 (`2026-12-27 12:22 +03:00`, base commit `c818b34`, [`docs/evidence/fault-injection-report.md`](./evidence/fault-injection-report.md)) strictly inside an isolated local working copy (`try / finally` automatic `git checkout --`; zero mutated lines ever committed).

- **Injected Mutation (`SYS-06` / `UR-02`):** Weakened the strict half-open JPQL overlap predicates in `ReservationRepository.existsOverlappingReservation` (lines 31–32) from `r.startTime < :endTime AND r.endTime > :startTime` to inclusive `<=` and `>=`, falsely rejecting valid back-to-back adjacent slots (`10:00–11:00` + `11:00–12:00`) as `409 Conflict`.
- **Detection Proof ([`fault-injection-fail.txt`](./evidence/fault-injection-fail.txt)):** `.\mvnw.cmd test` immediately failed (**`Tests run: 127, Failures: 5, Errors: 0, BUILD FAILURE`**), catching the single-character regression across **five architectural layers**:
  1. **Repository / Persistence:** `DomainRepositorySmokeTest.shouldDetectOverlappingSlotsAndAllowAdjacentOrCancelledSlots` (`Expecting value to be false but was true`)
  2. **Controller / API:** `ReservationControllerIntegrationTest.createReservation_validRequest_returns201AndAllowsAdjacentSlot` (`201` vs. `409`)
  3. **Integration (`IT #1`):** `ReservationBookingConcurrencyIntegrationTest.shouldPersistConfirmedReservationUpdateAvailabilityAndAllowAdjacentSlot` (`201` vs. `409`)
  4. **Post-CR (`TDD-6`):** `ChangeRequestTdd6IntegrationTest.cr01AdminApprovesPendingLaboratoryReservationAndAdminDirectBookingIsConfirmed` (`201` vs. `409`)
  5. **Acceptance (`AT #1`):** `CoreUserJourneysAcceptanceTest.acceptanceTest1_studentRoomDiscoveryValidBookingAdjacentSlotAndConflictHandling` (`201` vs. `409`)
- **Clean Restoration ([`fault-injection-pass.txt`](./evidence/fault-injection-pass.txt)):** Reverting `ReservationRepository.java` and running `.\mvnw.cmd clean verify` confirmed **`Tests run: 127, Failures: 0, Errors: 0`** and JaCoCo `All coverage checks have been met.` (`BUILD SUCCESS`).

#### 6.4.3 Controlled CI Failure & Recovery Gate Proof (`RES-21`, Day 7)
Every push to `main`, `feat/**`, `fix/**`, and `chore/**` as well as every Pull Request targeting `main` triggers a two-job GitHub Actions workflow ([`.github/workflows/ci.yml`](../.github/workflows/ci.yml)) on `ubuntu-latest` with Temurin JDK 21 and Maven caching:
1. **`build-and-test`:** Executes `./mvnw -B clean verify`, running all `127` JUnit 5 tests across `20` classes and enforcing the unfiltered JaCoCo `0.8.12` bundle line-coverage check (`>= 80%` per `ORG-03`). Both `junit-test-reports-<run>` and `jacoco-coverage-<run>` upload with `if: always()` so diagnostic evidence is preserved even on failing runs.
2. **`package-release`:** Explicitly gated by `needs: build-and-test` and `if: success()`. Only when compilation, tests, and coverage pass does the pipeline package and upload the versioned JAR artifact (`reservation-app-<sha>`).

Earlier failed runs in repository history (`#13`, `#47`, `#92`) exited within `12–16 s` before producing test/coverage artifacts. To prove the complete failure-to-recovery quality gate cleanly while keeping `main` green, a **Controlled CI Failure Exercise** (`ORG-04`) was executed on branch `chore/RES-21-ci-failure-evidence` (PR #34, `09a3374`, [`docs/evidence/ci/ci-failure-evidence.md`](./evidence/ci/ci-failure-evidence.md)):
- **Injected Fault (`b9a867e`, Run `#153`):** Reduced `MAX_DURATION` (`SYS-02`) in `ReservationTimeValidator.java` from `120` to `90` minutes. `build-and-test` failed (`exit code 1`, `38 s`), catching two boundary failures in `ReservationTimeValidatorTest` (`shouldAcceptOpeningBoundaryMaxDuration` line `125` and `shouldAcceptClosingBoundaryMaxDuration` line `134`). `package-release` was automatically **skipped**, while `junit-test-reports-153` (`95.8 KB`) still uploaded for diagnostics.
- **Clean Recovery (`89a86b9`, Run `#154`):** Reverted `b9a867e` (`0` net diff to `src/`). Run `#154` passed `127/127` tests, passed the JaCoCo `>= 80%` gate across `32` compiled classes (`92.00%` bundle / `100.00%` `service/`), executed `package-release`, and published all `3` artifacts with verified SHA-256 digests.

#### Table 6.6 — Controlled CI Failure (`#153`) vs. Green Recovery (`#154`) Comparison

| Dimension | Failure Run (`#153` — `b9a867e`) | Green Recovery Run (`#154` — `89a86b9`) |
| :--- | :--- | :--- |
| **Overall Workflow Status** | **Failure** (`46 s` total) | **Success** (`1 m 21 s` total) |
| **`build-and-test` Job** | **Failed** (`38 s`, exit code `1`) | **Succeeded** (`37 s`, Maven `23.846 s`) |
| **`package-release` Job** | **Skipped** (`needs: build-and-test`, `if: success()`) | **Succeeded** (`23 s`) |
| **JUnit Suite Result** | `127` run, **`2` failures**, `0` errors | **`127/127` passed**, `0` failures, `0` errors |
| **JaCoCo Gate (`>= 80%`)** | Halted before check (failed at `surefire:test`) | **Passed** (`32` classes; `92.00%` bundle / `100.00%` `service/`) |
| **Uploaded Artifacts** | `1` (`junit-test-reports-153`, `95.8 KB`) | `3` (`junit-test-reports-154` `95.2 KB`, `jacoco-coverage-154` `314 KB`, `reservation-app-89a86b9...` `50.1 MB`) |

![Figure 6.1: GitHub Actions CI Failure Run #153 Summary — build-and-test failed, package-release skipped, JUnit report uploaded](./evidence/ci/ci-failure-summary.png)

*Figure 6.1: Controlled CI failure run `#153` summary (`b9a867e`), proving that `package-release` is skipped while `junit-test-reports-153` is still archived on failure.*

![Figure 6.2: GitHub Actions CI Failure Run #153 Maven Log — SYS-02 boundary test failures](./evidence/ci/ci-failure-log.png)

*Figure 6.2: Maven failure output from run `#153`, showing the two `ReservationTimeValidatorTest` boundary assertions catching the injected `MAX_DURATION` fault.*

![Figure 6.3: GitHub Actions CI Recovery Run #154 Summary — both jobs green, all 3 artifacts published](./evidence/ci/ci-recovery-summary.png)

*Figure 6.3: Green recovery run `#154` summary (`89a86b9`), confirming `build-and-test` and `package-release` pass with all three artifacts uploaded.*

![Figure 6.4: GitHub Actions CI Recovery Run #154 Maven Log — 127/127 passing and JaCoCo gate met](./evidence/ci/ci-recovery-log.png)

*Figure 6.4: Maven verification log from run `#154`, confirming `127/127` passing tests, JaCoCo `32`-class check met, and `BUILD SUCCESS`.*

---

## 7. Build, Deployment, Operational Health, Rollback & Independent Setup

### 7.1 Reproducible Docker Packaging & PostgreSQL 16 Stack (`RES-21`, `RES-24`)
The runtime environment is packaged via a multi-stage [`Dockerfile`](../Dockerfile) (`eclipse-temurin:21-jdk-alpine` builder → non-root `eclipse-temurin:21-jre-alpine` runtime) and [`docker-compose.yml`](../docker-compose.yml) orchestrating two services: `study-room-postgres` (`postgres:16-alpine` with `pg_isready` healthcheck and persistent `postgres_data` volume) and `study-room-app` (`docker` Spring profile). Secrets are excluded from Git (`.env` is gitignored; `.env.example` holds placeholder defaults per `ORG-04`). On startup, `src/main/resources/db/seed-postgres.sql` idempotently seeds `12` synthetic rooms (`10` active, `2` inactive).

Author verification (`RES-21`, PR #33) recorded a **`10.31 s`** cold startup (`<= 20 s` `NFR-03` threshold; JVM `5.13 s`, health `17.3 ms`) and resolved a PostgreSQL-only `SQLState 42P18` untyped-`NULL` error on `GET /api/admin/reservations` by migrating dynamic filtering to Spring Data `JpaSpecificationExecutor`. Following Abdul Samet Küçük's clean Windows 11 setup attempt (`RES-25`), all five platform friction points (`F-01`–`F-05`) were resolved in [`docs/SETUP.md`](./SETUP.md) (`RES-24`, PR #37, `b988612`) and independently re-verified on `v1.0.0` (see **§7.4**). Operator REST examples are documented in [`docs/user-guide.md`](./user-guide.md) (`v1.0.1`).

### 7.2 Operational Health (`/actuator/health`) & Sanitized Error Logging (`NFR-03`, `NFR-04`)
- **Actuator Health Probes (`NFR-03`):** Spring Boot Actuator exposes `/actuator/health` with liveness and readiness groups (`{"groups":["liveness","readiness"],"status":"UP"}`) used by both Docker's `HEALTHCHECK` and external smoke scripts. Measured latencies stayed well below the `<= 100 ms` target (`4.82 ms` H2 CI p95; `17.3 ms` author PG16; `63.0 ms` initial / `30.0 ms` post-fix on the independent Windows 11 host), while `/actuator/env` remains unexposed (`404`). Standard Spring Boot and HikariCP startup logs confirm the active `PostgreSQL JDBC Driver`, `PostgreSQLDialect`, and JVM startup time (`7.285 s` on the independent host).
- **Centralized Sanitized Error Responses (`NFR-04`, `DEF-01`, `DEF-02`):** All REST error responses flow through `GlobalExceptionHandler` returning a consistent `ApiError` JSON payload (`timestamp`, `status`, `error`, `message`, `path`) with deterministic HTTP status mapping (`400`, `403`, `404`, `409`). Closing `DEF-01` (`X-User-Id > 64` chars `500` → `400`) and `DEF-02` (eliminating `java.lang.Boolean` Jackson leaks) established permanent regression assertions across integration/acceptance tests, yielding **`15/15` unauthorized `403` rejections** and **`0` stack-trace or internal class leaks**.

### 7.3 Release Rollback & Database Schema Compatibility (`RES-24`)
To verify safe operational recovery without wiping persistent data, [`docker-compose.yml`](../docker-compose.yml) was parameterized with `image: ${APP_IMAGE:-study-room-reservation:latest}`. A three-phase rollback and roll-forward demonstration was executed on `2026-12-28` ([`docs/evidence/rollback-demo-report.md`](./evidence/rollback-demo-report.md)) between **`v1.0.0-rc`** (`0359cd5`, ImageID `99de7d767347`) and **`v0.2.0`** (`9790ab6`, ImageID `064bcd6a92aa`). Because `v0.2.0` (Day 6) predated Day 7 containerization, its image was transparently built from an isolated `git worktree` at tag `v0.2.0` using only the container packaging files—leaving `v0.2.0` Java source code untouched (`ORG-04`).

#### Table 7.1 — Three-Phase Rollback & Roll-Forward Verification (`v1.0.0-rc` ↔ `v0.2.0`)

| Phase | Active Container Image (`ImageID`) | `/actuator/health` | `postgres_data` Volume | Data & Functional Verification |
| :--- | :--- | :---: | :--- | :--- |
| **1. Initial (`v1.0.0-rc`)** | `study-room-reservation:v1.0.0-rc` (`99de7d767347`) | `200 OK` (`UP`) | Freshly seeded (`12` rooms) | Created Reservation `#1` (`10:00–11:00`, `201 Created`); `GET /api/admin/reservations` returned `[#1]`. |
| **2. Rollback (`v0.2.0`)** | `study-room-reservation:v0.2.0` (`064bcd6a92aa`) | `200 OK` (`UP`) | **Preserved** (`postgres` stayed continuously `Up`) | Verified Reservation `#1` intact in PostgreSQL; created adjacent Reservation `#2` (`11:00–12:00`, `201 Created`). |
| **3. Roll-Forward (`v1.0.0-rc`)** | `study-room-reservation:v1.0.0-rc` (`99de7d767347`) | `200 OK` (`UP`) | **Preserved** (`postgres` stayed continuously `Up`) | `GET /api/admin/reservations` returned **both `#1` and `#2`** (`200 OK`); `0` data loss confirmed via SQL. |

**Schema & Migration Compatibility (`UL-05`):** Both `v0.2.0` and `v1.0.0` share identical `rooms` and `reservations` schemas (`VARCHAR(32)` string-mapped `ReservationStatus` enum, identical constraints) managed via Hibernate `ddl-auto=update`, and `seed-postgres.sql` uses `ON CONFLICT DO NOTHING` for idempotent restarts. Rolling back to `v0.2.0` preserves all core booking, availability, cancellation, and persisted data, while rolling forward to `v1.0.0` restores the `RES-21` `JpaSpecificationExecutor` fix (`SQLState 42P18`). Introducing versioned **Flyway** migrations is the recommended prerequisite before any future schema-breaking release (`v1.1.0`).

### 7.4 Independent Setup Attempt & Post-Fix Re-Verification (`RES-25`, Day 8)
On Day 8 (`2026-12-28 11:02 +03:00`), Abdul Samet Küçük—who did not author `Dockerfile`, `docker-compose.yml`, or [`docs/SETUP.md`](./SETUP.md)—executed `docs/SETUP.md` v1 from scratch on a clean **Windows 11 / PowerShell 5.1** machine (`0359cd5`, Docker `29.10.2`, Compose `v5.8.1`, WSL 2 backend; full logs in [`independent-setup-report.md`](./evidence/independent-setup-report.md), [`independent-setup-attempt.txt`](./evidence/independent-setup-attempt.txt), and [`independent-setup-reverify.txt`](./evidence/independent-setup-reverify.txt)). While all `8/8` live PostgreSQL 16 API smoke flows passed once launched, the independent run surfaced **5 platform usability gaps (`F-01`–`F-05`)**:
1. **`F-01` (Prerequisites):** Missing first-time Windows 11 WSL 2 and Docker Desktop installation instructions.
2. **`F-02` (PowerShell `curl`):** Literal `curl -s` resolves to `Invoke-WebRequest` in PowerShell 5.1 and Bash `\` continuations/single-quoted JSON fail.
3. **`F-03` (Past-Time Guard `OQ-06`):** Hardcoded `2026-12-28T10:00:00` examples failed at `11:02` with `HTTP 400` (`"Reservation start time must not be in the past."`).
4. **`F-04` (Reset Operator):** `docker compose down -v && docker compose up -d` threw a `ParserError` on `&&` in PowerShell 5.1.
5. **`F-05` (Timing & Encoding Polish):** First-build Maven download duration (~1.5–2 min) and `NFR-03` cold-start measurement boundary were ambiguous, and UTF-8 en-dashes rendered poorly in PowerShell 5.1.

Emir fixed all five items in **PR #37 (`b988612`, `v1.0.0`)**, and Samet re-verified **`5/5` fixes PASS** at `11:21 +03:00`. **Clarification on `NFR-03` Startup Measurements:** In `independent-setup-reverify.txt`, §3's initial `docker compose up -d` (which included local image build/pull overhead) took `20.26 s`, whereas §6's pure cold-start benchmark after clean teardown (`docker compose down -v` `1.71 s`, then `docker compose up -d` → `HTTP 200 UP` on the pre-built image) measured **`15.14 s <= 20.00 s`** (`NFR-03` PASS), with `/actuator/health` responding in **`30.0 ms <= 100 ms`** and resetting cleanly to `12` seeded rooms / `0` reservations.

---

## 8. Client Acceptance, Unresolved Limitations & External Dependencies / Licenses

### 8.1 Simulated Client Final Acceptance & Sign-Off (`v1.0.0`)
At **Simulated Client Checkpoint #3** (`2026-12-28`, [`docs/client-acceptance-feedback.md`](./client-acceptance-feedback.md)), all seven functional, quality, and operational acceptance areas were walked through against reproducible evidence on frozen release **`v1.0.0` (`b98861295ab468c1f53fcd090e2a819d61f8573e`)** and formally **ACCEPTED for `v1.0.0` Code Freeze** *(transparently labeled as a simulated client sign-off per `ORG-04`)*:
- **Core MVP & Concurrency (`UR-01`–`UR-06`, `SYS-01`–`SYS-12`, `NFR-02`):** Verified via `TDD-1`–`TDD-5`, `IT #1`–`#3` (`10`-thread booking race `1×201` + `9×409`; `15×2`-thread cancel race `1×200` + `1×409`), `AT #1`–`#3`, live PostgreSQL Docker smoke (`12` rooms, `10` active, `2` inactive), and 5-layer Controlled Fault Injection.
- **Approved Change Requests (`CR-01` & `CR-02`):** Verified via `TDD-6`, `AT #3`, and live Docker runs confirming instant `STUDY_ROOM` confirmation, student `LABORATORY` `PENDING_APPROVAL` → `ADMIN` approve/reject, student `14m 59s` rejection (`409`), and `ADMIN` override (`200`).
- **Quality, Security & Operability (`NFR-01`–`NFR-04`, `ORG-02`, `ORG-03`):** Confirmed `127/127` tests passing, JaCoCo `92.00%` bundle (`345/375`) / `100.00%` `service/` line coverage, `NFR-01` p95 `33.65 ms`/`20.88 ms` (`<= 250 ms`), `NFR-03` pure cold start `15.14 s <= 20 s` & health `30.0 ms <= 100 ms`, and `NFR-04` `15/15` `403` rejections with `0` stack-trace leaks.
- **Deployment, Rollback & Documentation (`ORG-05`):** Confirmed `5/5` Independent Setup fixes verified, zero-data-loss rollback/roll-forward (`v0.2.0` ↔ `v1.0.0-rc`), and clear operator steps in [`docs/user-guide.md`](./user-guide.md).
- **Acknowledged Boundaries (`UL-01`–`UL-08`):** The simulated client reviewed and explicitly accepted header-based simulated auth (`UL-01`), REST-only delivery (`UL-02`), no automated `COMPLETED` sweep job (`UL-03`), Hibernate schema parity without Flyway in `v1.0.0` (`UL-05`), and deferred post-`v1.0.0` features (`UL-06`) as documented in [`docs/unresolved-limitations.md`](./unresolved-limitations.md).

### 8.2 Unresolved Limitations Summary (`UL-01`–`UL-08`)
Full technical discussion is maintained in [`docs/unresolved-limitations.md`](./unresolved-limitations.md) (`v1.0.1`):

#### Table 8.1 — Unresolved Limitations & Deferred Scope (`UL-01`–`UL-08`)

| ID | Category | Limitation Summary | Risk / Severity | Practical Impact & Future Path |
| :---: | :--- | :--- | :---: | :--- |
| **`UL-01`** | Security / Auth | Header-based simulated auth (`X-User-Id`/`X-User-Role`) instead of SSO/JWT (`A-02`) | Medium | Unsuitable for public internet; replace with Spring Security + OAuth2/OIDC before production deployment. |
| **`UL-02`** | Product Surface | REST API-only delivery (no browser UI) | Low | Consumers use `curl`/Postman/API clients; documented in [`user-guide.md`](./user-guide.md) & [`SETUP.md`](./SETUP.md). |
| **`UL-03`** | Domain Lifecycle | No scheduled sweep transitioning past `CONFIRMED` rows to `COMPLETED` | Low | Overlap checks compare timestamps so bookings still work; add `@Scheduled` job post-`v1.0.0`. |
| **`UL-04`** | Verification Scope | Full `NFR-01` (`1,000`-row) & `NFR-02` benchmarks ran on H2 CI, not multi-node PostgreSQL | Low–Medium | PostgreSQL 16 Docker verified startup, health, CRUD, `Specification` filters & rollback; add k6/Testcontainers load run for prod sizing. |
| **`UL-05`** | Operations / DB | Hibernate `ddl-auto=update` instead of versioned Flyway/Liquibase migrations | Medium | Safe across `v0.1.0`–`v1.0.0` (`VARCHAR(32)` status); add Flyway prior to breaking schema changes. |
| **`UL-06`** | Functional Scope | Single-day, single-timezone (`Europe/Istanbul`), deferred features | Low | Overnight/recurring bookings, calendar sync, email/SMS, quotas, waitlists, and room CRUD intentionally deferred. |
| **`UL-07`** | Test Coverage | `30` non-business lines uncovered in unfiltered `32`-class JaCoCo bundle | Low | Core `service/` has `100.00%` line / `97.83%` branch coverage; zero `<excludes>` configured. |
| **`UL-08`** | Packaging Status | Final pre-submission audit & upload scheduled for Days 11–12 | Informational | Day 10 deliverables (`final-report.md`, `evidence-index.md`, `ai-usage-log.md` `v1.0.1`, `user-guide.md` `v1.0.1`, PDF/DOCX exports) are assembled; Course Guide §15 checklist audit, offline archive bundling, demo rehearsal (Day 11), and final upload (Day 12) remain open under `RES-16`. |

### 8.3 External Dependencies, Container Images & Licenses (Course Guide §15)
Derived directly from [`pom.xml`](../pom.xml), [`Dockerfile`](../Dockerfile), and [`docker-compose.yml`](../docker-compose.yml):

#### Table 8.2 — External Dependencies, Base Images & Licenses

| Component / Artifact | Version / Tag | Scope / Role | License |
| :--- | :--- | :--- | :--- |
| **Java 21 / Eclipse Temurin (`jdk-alpine`, `jre-alpine`)** | `21` | Runtime & Docker multi-stage base image | GPL-2.0 with Classpath Exception |
| **Spring Boot Starters & Maven Plugin** (`starter-parent`, `webmvc`, `data-jpa`, `validation`, `actuator`, `h2console`, `*-test`) | **`4.2.1`** | Core web/REST, JPA, validation, health, testing & fat-JAR packaging | Apache-2.0 |
| **Hibernate ORM** *(transitive via `spring-boot-starter-data-jpa`)* | `7.4.18.Final` | JPA persistence provider & JPQL/Criteria engine | **Apache-2.0** *(relicensed from LGPL-2.1 in Hibernate 7.x)* |
| **Jackson** *(transitive via `spring-boot-starter-webmvc`)* | Managed by Boot `4.2.1` | JSON serialization / deserialization | Apache-2.0 |
| **H2 Database Engine** (`com.h2database:h2`) | Managed by Boot `4.2.1` | In-memory relational DB for local TDD & CI (`runtime` scope) | MPL-2.0 / EPL-1.0 |
| **PostgreSQL & JDBC Driver** (`postgres:16-alpine`, `org.postgresql:postgresql`) | `16` / Managed by Boot `4.2.1` | Docker Compose persistent runtime DB & JDBC driver | PostgreSQL License / BSD-2-Clause |
| **JaCoCo Maven Plugin** (`org.jacoco:jacoco-maven-plugin`) | **`0.8.12`** | Code coverage instrumentation, reporting & `>= 80%` CI gate | EPL-2.0 |
| **JUnit 5** *(transitive via Spring Boot test starters)* | Managed by Boot `4.2.1` | Unit, integration, concurrency & acceptance test runner | EPL-2.0 |
| **Mockito** *(transitive via Spring Boot test starters)* | Managed by Boot `4.2.1` | Test mocking framework for isolated service unit tests | MIT |
| **AssertJ** *(transitive via Spring Boot test starters)* | Managed by Boot `4.2.1` | Fluent test assertions | Apache-2.0 |
| **Maven Wrapper** (`.mvn/`, `mvnw`, `mvnw.cmd`) | Repo-bundled | Reproducible zero-install Maven build & CI execution | Apache-2.0 |
| **Alpine Linux Base Packages** (`curl`, `tzdata`) | Alpine repo | Container health probe & `Europe/Istanbul` timezone data | MIT / GPL *(base packages)* |

*(Note: No proprietary commercial libraries, external paid APIs, or copyleft source code modifications are bundled into the project repository.)*

---

## 9. Individual Contributions & Responsible Use of AI

### 9.1 Emir Karaduman (`karadumanemir` / Jira: `EK`) — Contribution & `TDD-1` / `TDD-2`
Across Days 1–8 (`25/67` non-merge commits on `main`, `37.3%`; **`9/9`** assigned top-level Jira cards completed by Day 8 freeze), responsibilities focused on backend foundation, concurrency control, non-functional verification, CI/Docker infrastructure, and release management:

#### Table 9.1 — Emir Karaduman Delivered Work Items

| Jira Key(s) | Scope & Delivered Artifacts | Milestone |
| :--- | :--- | :---: |
| **`RES-1`** | Spring Boot/Maven skeleton, GitHub Actions CI pipeline ([`.github/workflows/ci.yml`](../.github/workflows/ci.yml)), initial [`docs/api-contract.md`](./api-contract.md), branch protection setup. | `v0.1.0` |
| **`RES-4` (part)** | Authored `SYS-01`–`SYS-04`, `NFR-01`–`NFR-04` (§9), Sequence Diagram #2 (§8.1.4), and Architecture & 4 Trade-Offs (§8.2, PR #12 `c6dfdf4`; `PR #7` `0e53f2d`). | `v0.1.0` |
| **`RES-5`** | Core domain entities/enums (`Room`, `Reservation`, `RoomType`, `ReservationStatus`, `UserRole`), JPA repositories, custom domain exceptions & `GlobalExceptionHandler`. | `v0.1.0` |
| **`RES-6`** | **`TDD-1`** (`SYS-01`, `SYS-02`, `OQ-06`) and `POST /api/reservations` booking workflow (PR #9 `8adc0e0`, PR #15). | `v0.1.0` |
| **`RES-9`** | **`TDD-2`** (`SYS-03`, `SYS-04`, `NFR-02`) row-level `PESSIMISTIC_WRITE` concurrency control and annotated release tag **`v0.1.0`** (`214f903`, PR #17). | `v0.1.0` |
| **`RES-17`, `RES-29`** | Integration Test #1 (DB persistence + 10-thread concurrency burst: `1×201`, `9×409`), logged & fixed **`DEF-01`** (`X-User-Id > 64` chars `500` → `400`, commit `69a37d2`, PR #25 `6143959`), CR impact review. | `v0.2.0` |
| **`RES-15`** | Objective verification of `NFR-01`–`NFR-04`, JaCoCo `>= 80%` enforcement, and annotated release tag **`v0.2.0`** (`9790ab6`, PR #30). | `v0.2.0` |
| **`RES-21`** | Multi-stage `Dockerfile`, `docker-compose.yml` (PostgreSQL 16 + seed SQL), `.env.example`, `docs/SETUP.md`, PostgreSQL `JpaSpecificationExecutor` fix (PR #33), Controlled CI Failure `#153`/`#154` (PR #34). | `v1.0.0` |
| **`RES-24`** | Resolved `5/5` independent setup friction points (`F-01`–`F-05`) in `docs/SETUP.md`, executed `v0.2.0` ↔ `v1.0.0-rc` Rollback Demo, and pushed **`v1.0.0`** Code Freeze tag (`b988612`, PR #37). | `v1.0.0` |

- **`TDD-1` (`RES-6`, PR #9 `8adc0e0`, `v0.1.0`):** Red `59f76e6` ([`tdd1-red.txt`](./evidence/tdd/tdd1-red.txt)) authored `14` fixed-`Clock` unit tests in `ReservationTimeValidatorTest` (`07:59`/`08:00`/`20:00`/`20:01`, `29`/`30`/`120`/`121` min, cross-day, past start); Green `da18832` ([`tdd1-green.txt`](./evidence/tdd/tdd1-green.txt)) implemented validation rules; Refactor `b3568e2` (+ `f89d149` EN comments per `ORG-06`) extracted cohesive helpers.
- **`TDD-2` (`RES-9`, PR #17 `214f903`, `v0.1.0`):** Red `d902da2` ([`tdd2-red.txt`](./evidence/tdd/tdd2-red.txt)) reproduced a genuine double-booking race across `10×2` competing threads in `ReservationConcurrencyIntegrationTest`; Green `8fa559b` ([`tdd2-green.txt`](./evidence/tdd/tdd2-green.txt)) added `@Lock(PESSIMISTIC_WRITE)` (`RoomRepository.findByIdForUpdate`) inside `@Transactional`; Refactor `0fda387` ([`tdd2-refactor.txt`](./evidence/tdd/tdd2-refactor.txt)) extracted `lockActiveRoom(roomId)`.

### 9.2 Abdul Samet Küçük (`61XeNoN` / Jira: `AK`) — Contribution & `TDD-3` / `TDD-4`
Across Days 1–8 (`19/67` non-merge commits on `main`, `28.4%`; **`8/10`** top-level cards `Done` at `11:43` freeze, **`9/10`** once `RES-25` merged at `12:05`, plus Subtask `RES-11`; `RES-16` active for Days 9–12 packaging):
- **Kanban & Risk Governance:** Built and maintained the Jira Kanban board (`RES-1`–`RES-30`, subtasks `RES-31`–`RES-33`), authored [`docs/kanban-policies.md`](./kanban-policies.md) (`v1.0` → `v1.1` → `v1.2`), [`docs/stakeholders-and-risks.md`](./stakeholders-and-risks.md), all four quantitative flow checkpoints (`day4`–`day8`), Bottleneck #1 analysis, both before-and-after process improvements, and the frozen flow dashboard (`day8-kanban-flow-charts.png`).
- **Requirements & Client Coordination:** Led Elicitation #1 ([`docs/elicitation-1-interview.md`](./elicitation-1-interview.md)), facilitated the external Independent Requirement Review ([`docs/requirement-review-record.md`](./requirement-review-record.md) with Mehmet Balcı), authored `SYS-05`–`SYS-08`, Form-Based Spec #1 (`Create Reservation`), and Detailed Scenarios #1–#2, and recorded Simulated Client Checkpoints #2 ([`docs/client-cr-feedback.md`](./client-cr-feedback.md)) and #3 ([`docs/client-acceptance-feedback.md`](./client-acceptance-feedback.md)).
- **Testing, Defects & Independent Setup:** Delivered `IT #2` (`AdminAvailabilityEndToEndIntegrationTest`), `AT #1–#2` (`CoreUserJourneysAcceptanceTest`), genuine defect **`DEF-02` (`RES-27`)** and its error-sanitization standard, **Controlled Fault Injection** (`RES-22`), **Independent Setup Attempt & Re-Verification** (`RES-25`), and peer reviews across teammate PRs (`PR #1`, `#4`, `#9`, `#17`, `#23`, `#25`, `#28`, `#37`, etc.).
- **`TDD-3` (`RES-7`, PR #11 `a7e74f8`, `v0.1.0`):** Red `1f42e55` ([`tdd3-red.txt`](./evidence/tdd/tdd3-red.txt), archived `c74f1cc`) ran `16` failing assertions across `RoomControllerIntegrationTest` & `ReservationOverlapValidatorTest`; Green `e3bbed8` ([`tdd3-green.txt`](./evidence/tdd/tdd3-green.txt)) implemented catalog, availability, and strict `<`/`>` overlap logic; Refactor `fd54d1d` ([`tdd3-refactor.txt`](./evidence/tdd/tdd3-refactor.txt)) added `@Transactional(readOnly = true)`, room-code sorting, and `4` `RoomServiceTest` unit tests (`24/24` pass).
- **`TDD-4` (`RES-10`, PR #14 `d5accff`, `v0.1.0`):** Red `9b9b1f8` ([`tdd4-red.txt`](./evidence/tdd/tdd4-red.txt)) failed `7/7` new tests in `AdminControllerIntegrationTest`; Green `f1272b6` ([`tdd4-green.txt`](./evidence/tdd/tdd4-green.txt)) added admin filtering, `OQ-05` role checks, and `REV-01` non-destructive room toggling; Refactor `a04cba4` ([`tdd4-refactor.txt`](./evidence/tdd/tdd4-refactor.txt)) extracted `parseStatus(...)` and added `6` `AdminServiceTest` unit tests (`72/72` pass).

### 9.3 Muhammet Topcu (`mantuhotep` / Jira: `MT`) — Contribution & `TDD-5` / `TDD-6`
Across Days 1–8 (`23/67` non-merge commits on `main`, `34.3%`; **`9/9`** assigned top-level Jira cards `Done`, **`10/10`** total issues incl. subtask `RES-12`), Muhammet authored **`14` merged PRs** across Days 1–8 (`PR #2`, `#6`, `#8`, `#10`, `#13`, `#16`, `#18`, `#21`, `#24`, `#28`, `#29`, `#32`, `#36`, `#38`):
- **Requirements, SRS & Modeling Lead (`RES-3`, `RES-4`, `RES-13`):** Authored [`docs/proposal.md`](./proposal.md) and Chapter 4 SRS template (`PR #2` `fc5d2ad`), Elicitation #2 (`PR #6` `421e7f9`), `UR-01`–`UR-06`, `SYS-09`–`SYS-12`, `FBS-02`, Cancellation Decision Table, `ORG-01`–`ORG-06` (`PR #8` `73b8eab`), Detailed Scenario #3, **4 Mermaid UML diagrams** (`8.1.1`, `8.1.2`, `8.1.3`, `8.1.5`) consolidating SRS `v1.0` (`PR #13` `217bb7f`), and [`docs/traceability-matrix.md`](./traceability-matrix.md) `v1.0`–`v1.4` (`PR #16`, `#18`, `#32`, `#36`, `#38`).
- **`TDD-5` (`RES-8`, PR #10 `3cffe16`, `v0.1.0`):** Red `ff92f13` ([`tdd5-red.txt`](./evidence/tdd/tdd5-red.txt)) failed `21/21` behavioral assertions across `ReservationCancellationServiceTest` & `ReservationCancellationControllerTest`; Green `4a36916` ([`tdd5-green.txt`](./evidence/tdd/tdd5-green.txt)) implemented cancellation authorization, `409` state guards (`REV-03`), and immediate slot release (`25/25` pass); Refactor `8e5813c` achieved `100%` line & branch coverage on cancellation classes.
- **`IT #3`, `DEF-03` & Change Log (`RES-19`, `RES-28`, `PR #21` `933b4ee`, `PR #24` `65f8cc8`):** Built cancellation/auth end-to-end integration tests, caught the concurrent `DELETE` race (`200` + `200`), fixed it with `ReservationRepository.findByIdForUpdate` (`2c06018`, verified across `15×2` rounds, `102/102` pass), and authored [`docs/change-log.md`](./change-log.md) (`v1.0` → `v1.1`).
- **`TDD-6` (`RES-14`, PR #28 `8d6cea2`, `v0.2.0`):** Led `CR-01` & `CR-02` implementation (Red `30ce630` → Green `e0ac564` → Refactor `1e7aabb`), updating `6` impacted MVP test classes, adding `ChangeRequestTdd6IntegrationTest`, and syncing `SRS.md` (`v1.1`), `api-contract.md`, `change-log.md` (`v1.1`), and `traceability-matrix.md` (`v1.1`).
- **`AT #3`, JaCoCo Audit, User Guide, Evidence & Reviews (`RES-30`, `RES-23`, `RES-26`):** Implemented `CancellationAndChangeRequestAcceptanceTest` (`PR #29` `b80bbdf`, `127/127` pass & `jacoco-coverage-report.md`), authored [`docs/user-guide.md`](./user-guide.md) (`PR #32` `3d2b151`), unified [`docs/tdd-evidence.md`](./tdd-evidence.md) & [`docs/unresolved-limitations.md`](./unresolved-limitations.md) (`PR #36` `3994d76`), synced `4` core docs to `v1.0.0` (`PR #38` `2c485cb`), led Day 10 consolidation (`docs/final-report.md`, `docs/evidence-index.md`, PDF/DOCX exports), and performed rigorous peer reviews (including catching PR #39's `7` stray NUL/VT bytes and Day 5 bug-count mismatch, plus PR #41/#42 reference cross-checks).

### 9.4 Team Responsible Use of AI Summary (`ORG-04`)
Generative AI tools were used strictly as drafting, pair-programming, and audit accelerators under full human accountability across all three team members (**`17` verified sessions** recorded in [`docs/ai-usage-log.md`](./ai-usage-log.md) `v1.0.1`). AI was **never** used to fabricate client meetings, Jira histories, failing TDD logs, peer reviews, or CI runs. Every adopted output was verified locally (`.\mvnw.cmd clean verify`, raw byte/link scans, Git object checks, or Docker Compose), and substantial AI mistakes were caught and corrected before submission:

#### Table 9.2 — Summary of Verified AI Usage & Human Corrections ([`docs/ai-usage-log.md`](./ai-usage-log.md))

| Team Member | Logged Sessions | Key Verified Uses | Representative AI Errors Caught & Corrected |
| :--- | :---: | :--- | :--- |
| **Emir Karaduman** (`EK`) | **`5`** | Scaffolding/CI, `TDD-1`/`TDD-2`, `DEF-01`, `NFR-01`–`04`, Docker/Rollback, Day 9 sections | Translated `4` Turkish comments in `TDD-1` (`f89d149`), migrated PostgreSQL `SQLState 42P18` query to `JpaSpecificationExecutor`, fixed `5/5` Windows PowerShell setup gaps (`F-01`–`F-05`), and caught `UL-03`/`UL-05` swap in PR #41. |
| **Abdul Samet Küçük** (`AK`) | **`6`** | Kanban policies, Elicitation #1, `TDD-3`/`TDD-4`, `DEF-02`, Fault Injection, `RES-25` charts/setup, Day 9 sections | Archived missing `tdd3-red/green.txt` logs (`c74f1cc`), replaced raw `ex.getMessage()` leaks (`DEF-02`), excluded retroactive `RES-27` (`0.00 h`) from flow means, and fixed `7` PowerShell here-string NUL/VT bytes + Day 5 bug count in `e5f2319`. |
| **Muhammet Topcu** (`MT`) | **`6`** | Proposal/SRS/UML, `TDD-5`, `IT #3`/`DEF-03`, `TDD-6`/`AT #3`/JaCoCo, Evidence & PR #39 review, Day 9 sections | Corrected Spring Boot `3.4.x → 4.2.1` drift, UTF-16LE → UTF-8 no-BOM logs, JaCoCo `service/` complexity typo (`91/93 → 89/91`), hardcoded `CR-02` test dates → `Clock`-relative fixtures, and caught PR #39 NUL/VT bytes via raw byte scan. |
| **Total Team** | **`17`** | **Full lifecycle documented (`Days 1–9`, synced `v1.0.1` Day 10)** | **All substantive corrections verified & preserved in Git history** |

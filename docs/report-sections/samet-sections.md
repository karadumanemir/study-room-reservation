# Final Report — Abdul Samet Küçük Draft Sections (Day 9)

| Field | Value |
| :--- | :--- |
| **Document Status** | Day 9 Individual Draft — Ready for Day 10 Team Merge into `docs/final-report.md` |
| **Work Item** | `RES-16` (Final Packaging, Report Consolidation & Submission Preparation) |
| **Author** | Abdul Samet Küçük (`61XeNoN` / Jira: `AK`) |
| **Evaluated Release Tag** | `v1.0.0` (`b98861295ab468c1f53fcd090e2a819d61f8573e`, annotated tag object `8530e10ba048768d9c6bc24ada266a60e1fb96e8`, `2026-12-28`) |
| **Repository Baseline (`main`)** | `3073238` (Day 8 Close — `39` PRs / `67` non-merge commits, `100%` Merge Commit ONLY; `e4c5f73` post-PR #40) |
| **Assigned Master Outline Sections** | **§2** (Kanban Process, Policies, Stakeholders, Risks, Flow Metrics, Bottleneck #1 & Improvements #1–#2) · **§6.4** (Defect Log `DEF-01`–`DEF-03` & Fault Injection) · **§7.4** (Independent Setup Attempt & Re-Verification) · **§8.1** (Simulated Client Final Acceptance) · **§9.2** (Individual Contribution & `TDD-3`/`TDD-4` Narrative) |
| **Technology Stack** | Java 21 (Eclipse Adoptium), **Spring Boot `4.2.1`**, Maven Wrapper, JUnit 5, Mockito, AssertJ, MockMvc, JaCoCo `0.8.12`, H2 (Test/CI), PostgreSQL 16 (Docker Compose) |

---

> **Transparency & Academic Honesty Notice (`ORG-04`):**  
> This project uses an explicitly identified **Simulated Client** (*University Library & Academic Laboratory Operations Coordinator*) and an external peer reviewer (**Mehmet Balcı**, *Peer Student from Another SWE Project Team*). All room codes (`SR-101`, `LAB-201`, etc.), user IDs, reservations, and datasets are strictly synthetic. AI assistance is logged transparently in [`docs/ai-usage-log.md`](../ai-usage-log.md). All Kanban metrics, commit SHAs, and test results below are verified directly against `origin/main` (`3073238`) and archived Jira exports.

---

## 2. Kanban Process, Stakeholders, Risks, Flow Metrics & Process Improvements

### 2.1 Kanban Method Selection Rationale

Our team consists of **three undergraduate software engineering students** (Emir Karaduman, Abdul Samet Küçük, and Muhammet Topcu), which aligns directly with the course guideline recommending **Kanban** for 3–5 student teams under a compressed delivery window. Selecting Kanban over fixed-length Scrum sprints was a deliberate process decision grounded in four factors:

1. **Continuous Flow Over Artificial Sprint Boundaries:** Across an 8-day build-to-freeze schedule (`2026-12-21` to `2026-12-28`), multi-day sprint planning, story-point velocity estimation, and sprint-end batching would add ceremony without improving predictability. Kanban let each teammate pull small, single-owner vertical slices as soon as upstream dependencies merged to `main`.
2. **Explicit WIP Caps Prevent Review Starvation:** Because all three teammates simultaneously authored code and performed mandatory peer reviews (`1` peer approval + green CI on `main`), an unconstrained `In Review` column would quickly stall dependent tasks (such as `RES-5` unlocking Day 3 parallel TDD or `v0.1.0` unlocking Day 5 integration testing). Strict column caps (`Ready: 3`, `In Progress: 3`, `In Review: 2`) kept feedback loops fast.
3. **Direct Embedding of XP Practices:** **Test-Driven Development (`TDD-1`–`TDD-6`, Red–Green–Refactor)**, **peer code review**, and **GitHub Actions CI (`./mvnw -B clean verify`)** were embedded directly inside `In Progress` and `In Review` exit criteria rather than deferred to a late testing phase.
4. **Empirical Flow Measurement & Iterative Policy Evolution:** Exporting Jira board snapshots and CSV histories at four checkpoints (Days 4, 6, 7, and 8) enabled objective diagnosis of bottlenecks and execution of **two before-and-after process improvements** ([`docs/kanban-policies.md`](../kanban-policies.md) `v1.1` and `v1.2`).

---

### 2.2 Board Policies, WIP Limits & Definition of Done (DoD)

The team operated a Jira Kanban board (`Project Key: RES`) governed by explicit, versioned policies in [`docs/kanban-policies.md`](../kanban-policies.md) (`v1.0` on Day 1 → `v1.1` on Day 4 → `v1.2` on Day 7). Every work item (`RES-1`–`RES-30`) carried an explicit Issue Type (**Story**, **Task**, **Bug**, or **Subtask**), Assignee, Priority, Description, and verifiable Acceptance Criteria strictly in English (`ORG-06`).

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

#### Table 2.2 — Kanban Policy Evolution Log ([`docs/kanban-policies.md`](../kanban-policies.md))

| Policy Version | Date | Triggering Evidence | Key Additions |
| :---: | :---: | :--- | :--- |
| **`v1.0`** | 2026-12-21 | Initial setup (`RES-2`, PR #3) | 5 columns, WIP caps (`3/3/2`), Cycle Time = `In Progress → Done`, Blocked Policy, Item DoD vs. Release Readiness, Honesty Rule. |
| **`v1.1`** | 2026-12-24 | Day 4 Bottleneck #1 ([`day4-flow-metrics.md`](../evidence/kanban/day4-flow-metrics.md), PR #19) | **Process Improvement #1:** Single-owner Pre-Slicing (`<= 1 day`) before `Ready`, zero post-`Done` follow-up PRs, Mandatory Pre-PR Readiness Checklist (`tddX-*.txt`, `ORG-06`, local `clean test`). |
| **`v1.2`** | 2026-12-27 | Days 5–6 friction ([`day6-flow-metrics.md`](../evidence/kanban/day6-flow-metrics.md) §5, PR #35) | **Process Improvement #2:** Defect Card Entry Gate, Single-PR Bundling Default, `13:00` Mid-Day Review Cutover, Shared-File Stagger Rule, CI gate synced to `./mvnw -B clean verify` (`>= 80%` JaCoCo). |

---

### 2.3 Simulated Client, Stakeholders & Structured Feedback Cadence

Three distinct stakeholder roles—direct operator, direct end user, and indirectly affected non-user—were established on Day 1 in [`docs/stakeholders-and-risks.md`](../stakeholders-and-risks.md) and [`docs/proposal.md`](../proposal.md) and engaged across three formal checkpoints:

#### Table 2.3 — Stakeholder Register & Alignment Summary

| Stakeholder Role | Category | Primary Goals | Key Tensions / Conflicts | Decision Authority | Project Evidence |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **Library / Lab Administrator** *(Simulated Client)* | Direct System Operator | Prevent double-bookings, enforce `08:00–20:00` & `30–120` min policies, filter reservations, cancel violations, deactivate rooms during maintenance. | Needs strict operational visibility without excessive manual approval burden on standard study rooms. | **High** — Approves MVP scope, `CR-01`/`CR-02`, and `v1.0.0` acceptance. | [`elicitation-1-interview.md`](../elicitation-1-interview.md), [`client-cr-feedback.md`](../client-cr-feedback.md), [`client-acceptance-feedback.md`](../client-acceptance-feedback.md). |
| **University Student** | Direct End User | Discover available active rooms quickly, book adjacent slots without friction, cancel own bookings cleanly. | Wants longer sessions and last-minute cancellations, conflicting with fair turnover and no-show prevention. | **Low** — Usability/workflow feedback; cannot override policy. | Elicitation #1–#2 wireframes/scenarios, `AT #1`–`#3`, `CR-02` 15-min cutoff boundary. |
| **Academic Department Coordinator** | Indirectly Affected Party *(Non-User)* | Relies on predictable lab availability for coursework and safe deactivation during lab prep without directly operating the UI. | Advocates lab access controls (`PENDING_APPROVAL` / quotas) that restrict open self-service access. | **Advisory** — Escalates lab policy needs via Library/Lab Admin. | Artifact A3 ([`elicitation-2-document-analysis.md`](../elicitation-2-document-analysis.md)), `REV-01` room toggle (`RES-10`), and `CR-01` lab approval (`RES-14`). |

**Structured Client & Independent Review Cadence:**
1. **Checkpoint #1 — Elicitation #1 & External Independent Review (Day 2, `2026-12-22`, `RES-4`):** Conducted a 7-question structured simulated client interview ([`docs/elicitation-1-interview.md`](../elicitation-1-interview.md)), generating 13 candidates (`CAND-01`–`CAND-13`), 3 assumptions (`A-01`–`A-03`), and 3 open questions (`OQ-01`–`OQ-03`), while resolving **Ambiguity #1** (allowing adjacent slots via strict half-open `start1 < end2 && start2 < end1` rather than an automatic cleaning buffer) and **Stakeholder Conflict #1** (balancing student flexibility against fair turnover and lab governance). Facilitated the **Independent Requirement Review** ([`docs/requirement-review-record.md`](../requirement-review-record.md)) with external peer **Mehmet Balcı**, logging **6 concrete revisions (`REV-01`–`REV-06`)** including non-destructive room deactivation (`REV-01`, closing `OQ-03`) and strict MVP scope protection (`REV-05`).
2. **Checkpoint #2 — Mid-Project Change Request Approval (Day 5, `2026-12-25`, `RES-18`):** Recorded simulated client approval ([`docs/client-cr-feedback.md`](../client-cr-feedback.md)) for **`CR-01`** (student `LABORATORY` bookings start in `PENDING_APPROVAL` until `ADMIN` approves/rejects) and **`CR-02`** (15-minute `Clock`-evaluated student cancellation cutoff with `ADMIN` override), handing impact notes directly to Muhammet (`docs/change-log.md`, `TDD-6`) and Emir.
3. **Checkpoint #3 — Final Release Acceptance (Day 8, `2026-12-28`, `RES-25`):** Recorded formal simulated client acceptance on `v1.0.0` (`b988612`) — detailed in **§8.1**.

---

### 2.4 Risk Register Outcomes (`RSK-01`–`RSK-05`)

All five initial risks logged on Day 1 ([`docs/stakeholders-and-risks.md`](../stakeholders-and-risks.md)) were monitored at Day 5 and audited prior to `v1.0.0` Code Freeze. **Zero risks materialized into unresolved defects or missed milestones:**

#### Table 2.4 — Risk Register: Initial Assessment vs. Final `v1.0.0` Outcomes

| Risk ID | Risk Description | Owner | Initial L / I | Executed Mitigation & Verification Evidence | Final Status (`v1.0.0`) |
| :---: | :--- | :---: | :---: | :--- | :---: |
| **`RSK-01`** | **Concurrency & Double-Booking Race Condition** | Emir | High / High | Enforced `@Transactional` + `PESSIMISTIC_WRITE` (`RoomRepository.findByIdForUpdate`) in `TDD-2` (`RES-9`, PR #17); extended to `ReservationRepository.findByIdForUpdate` after `DEF-03` (`RES-28`, PR #24) and `CR-01` approve/reject (`TDD-6`, PR #28). Proven across `IT #1` (`10` threads → `1×201`, `9×409`) and `IT #3` (`15×2` threads → `1×200`, `1×409`). | **Closed / Mitigated** |
| **`RSK-02`** | **API & Domain Naming Mismatch Across Parallel Branches** | Emir | Med / High | Froze endpoints, enums, DTOs, headers, and error codes (`400/403/404/409`) in [`docs/api-contract.md`](../api-contract.md) (PR #1) and merged shared skeleton (`RES-5`, PR #4) before Day 3 parallel TDD; synced `CR-01`/`CR-02` in PR #28. Result: **`0` contract mismatches or merge conflicts**. | **Closed / Mitigated** |
| **`RSK-03`** | **Loss of Attributable TDD Commit History** | Muhammet | Med / High | Disabled Squash Merge on Day 1 (`ORG-01` Merge Commit ONLY), archived `16` verbatim terminal logs in `docs/evidence/tdd/`, and audited `TDD-1`–`TDD-6` in [`docs/tdd-evidence.md`](../tdd-evidence.md). Result: **`39/39` Day 8 PRs (`100%`) Merge Commit ONLY**; every Red SHA preserved on `main`. | **Closed / Mitigated** |
| **`RSK-04`** | **Review Column Bottleneck / WIP Breach** | Samet | Med / Med | Enforced `In Review [WIP:2]` & `In Progress [WIP:3]` (**`0` breaches** Days 1–8). Caught Days 2–4 oversizing/rework (`RES-6` `28.6 h`, `PR #9`/`#11`) and Days 5–6 merge bursts (`39–43 min`), remediating both via **Process Improvements #1 (`v1.1`) & #2 (`v1.2`)**. | **Closed / Mitigated** |
| **`RSK-05`** | **Scope Creep Under Tight Schedule** | Muhammet | Med / High | Enforced 5-capability MVP boundary during Day 2 Independent Review (`REV-05` rejected `E2-CAND-01` email/calendar UI; deferred `CAND-11`/`CAND-12`). Controlled post-MVP changes strictly via [`docs/change-log.md`](../change-log.md) (`CR-01`/`CR-02` only) and disclosed boundaries in [`docs/unresolved-limitations.md`](../unresolved-limitations.md). | **Closed / Mitigated** |

---

### 2.5 Kanban Flow Metrics & Quantitative Trajectory (Days 1–8)

Kanban flow metrics were computed directly from four archived Jira CSV exports and board screenshots ([`day4-flow-metrics.md`](../evidence/kanban/day4-flow-metrics.md), [`day6-flow-metrics.md`](../evidence/kanban/day6-flow-metrics.md), [`day7-flow-metrics.md`](../evidence/kanban/day7-flow-metrics.md), [`day8-frozen-flow-metrics.md`](../evidence/kanban/day8-frozen-flow-metrics.md)) cross-referenced against first-parent Git merges. Subtasks (`RES-11`, `RES-12` under `RES-4`) are separated from the `28` top-level board cards (`30` total issues) so throughput is never inflated.

> **Measurement Transparency (`ORG-04`):**  
> 1. **Honest `v1.0.0` Freeze (`2026-12-28 11:43 +03:00`):** Captured right after `RES-24` and `RES-26` closed. **`RES-25`** stayed honestly in **`In Progress`** (closing at `12:05` after PR #39 merged, bringing post-Day 8 completion to `27/28`) and **`RES-16`** stayed honestly in **`Backlog`** for Days 9–12 packaging.  
> 2. **Retroactive Defect Reporting (`RES-27` / `DEF-02`):** `RES-27` was fixed inline during `RES-18` (PR #20) and logged retroactively in `Done` (`0.00 h` Lead Time). For complete auditability, summary statistics report **both** the complete frozen set (`n = 26`) and the distortion-adjusted set excluding retroactive `RES-27` (`n = 25`, consistent with Days 6–7 checkpoints).

![Figure 2.1: Frozen Jira Kanban Flow Metrics Dashboard — Throughput, Daily WIP vs. Policy Caps, Active Cycle Time Across Process Improvements #1 & #2, and Work Item Age at Honest Code Freeze](../evidence/kanban/day8-kanban-flow-charts.png)

*Figure 2.1: Four-panel frozen Jira Kanban flow dashboard ([`docs/evidence/kanban/day8-kanban-flow-charts.png`](../evidence/kanban/day8-kanban-flow-charts.png)) derived from [`day8-jira-export.csv`](../evidence/kanban/day8-jira-export.csv) (`2026-12-28 11:43 +03:00`). Supporting board snapshots: `day8-kanban-snapshot.png`, `-1.png`, `-2.png`.*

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

---

### 2.6 Bottleneck #1 Analysis (Observed Days 2–4)

Analyzing [`docs/evidence/kanban/day4-flow-metrics.md`](../evidence/kanban/day4-flow-metrics.md) diagnosed one primary structural bottleneck: **Oversized Multi-PR / Multi-Owner Work Items Coupled with Pre-PR Review Rework**.

1. **Card Oversizing & Dependency Carry-Over (`RES-6`):** Combining temporal validation (`TDD-1`: `SYS-01`/`SYS-02`, PR #9) and `POST /api/reservations` wiring (`SYS-03`, PR #15) inside one Story kept `RES-6` open across **2 working days** (`28.6 h` active cycle time; **`+22.92 h`** after PR #9 merged). Because `RES-9` (`TDD-2` concurrency) depended on `POST /api/reservations`, this pushed `RES-9` to the longest Day 4 Lead Time (`71.40 h`).
2. **Multi-Owner Sprawl & Post-`Done` PR Drift (`RES-4`):** Aggregating all three members' elicitation, SRS, UML, and scenario deliverables under `RES-4` generated **6 PRs** (`PR #5`–`#8`, `#12`, `#13`), forced retroactive Subtasks (`RES-11`, `RES-12`), and resulted in **2 follow-up PRs (`PR #12` & `#13`) merging `22.73 h` *after* `RES-4` was marked `Done`**.
3. **Avoidable Pre-PR Review Rework (Day 3):** Both `PR #9` (`RES-6`, commit `f89d149` translating 4 Turkish comments per `ORG-06`) and `PR #11` (`RES-7`, commit `c74f1cc` archiving missing `tdd3-red.txt`/`tdd3-green.txt` logs) required extra review-fix commits before merge.

---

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
Days 5–6 data ([`day6-flow-metrics.md`](../evidence/kanban/day6-flow-metrics.md) §5) revealed narrower secondary friction: `4/7` (`57.1%`) planned tasks still split across 2 sequential PRs (`1.57` PRs/task), merges clustered into `39–43 min` afternoon bursts (`14:15–15:46`), and `1` bug (`RES-27`) was logged retroactively (`0.00 h`). Enacted on `2026-12-27` (`RES-22`, PR #35), `kanban-policies.md` `v1.2` added five controls: **Defect Card Entry Gate**, **Single-PR Bundling Default**, **`13:00 (+03:00)` Mid-Day Review Cutover**, **Shared-File Stagger Rule**, and **Mandatory Local `./mvnw -B clean verify` (`>= 80%` JaCoCo) Gate**.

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

## 6.4 Defect Log (`DEF-01`–`DEF-03`) & Controlled Fault Injection Proof

*(Note for Day 10 Merge: Pairs directly with Emir Karaduman's Controlled CI Failure & Recovery Proof in §6.4.)*

### 6.4.1 Defect Log Analysis & Preventive Quality Rules ([`docs/defect-log.md`](../defect-log.md))

During Day 5 integration and concurrency hardening (`RES-17`, `RES-18`, `RES-19`), the team discovered, reproduced, fixed, and regression-tested **three genuine defects**—one owned by each member—with raw pre-fix failure logs ([`def01-reproduction.txt`](../evidence/def01-reproduction.txt), [`def02-reproduction.txt`](../evidence/def02-reproduction.txt), [`def03-reproduction.txt`](../evidence/def03-reproduction.txt)). **Every defect yielded a concrete, enforceable engineering or testing policy** applied across all subsequent `v0.2.0` and `v1.0.0` work:

#### Table 6.4 — Defect Log Summary & Preventive Policy Changes

| Defect & Jira | Owner | Severity & Category | Root Cause | Fix Commit / PR & Proof | Concrete Preventive Action Adopted |
| :---: | :--- | :--- | :--- | :--- | :--- |
| **`DEF-01`** (`RES-29`) | Emir Karaduman | **High** — Input Validation / Persistence (`SYS-03`, `NFR-04`) | `Reservation.userId` had `@Column(length = 64)`, but `ReservationService.authenticateCaller(...)` only checked blankness; a `65`-char `X-User-Id` hit DB `INSERT` after lock acquisition and threw `HTTP 500 DataIntegrityViolationException` (`SQLState 22001`). | `69a37d2` (PR #25, merge `6143959`); verified in `ReservationBookingConcurrencyIntegrationTest` & [`it1-pass.txt`](../evidence/it1-pass.txt) (`102/102`). | **Schema-to-Service Length Mirroring & `N+1` Boundary Rule:** Every `@Column(length = N)` field must be checked in the service layer *before* acquiring DB locks, paired with an `N+1` negative test. |
| **`DEF-02`** (`RES-27`) | Abdul Samet Küçük | **High** — Security / Error Sanitization (`NFR-04`, `SYS-12`) | `GlobalExceptionHandler.handleMalformedRequest(...)` forwarded raw `ex.getMessage()` verbatim, leaking `java.lang.Boolean` and Jackson parser internals on malformed JSON (`{"active": "yes"}`). | `2dfcb71` (PR #20, merge `d8a7b95`); fixed-message handlers verified in `AdminAvailabilityEndToEndIntegrationTest` & [`it2-pass.txt`](../evidence/it2-pass.txt) (`92/92`). | **Mandatory Sanitized-Error Assertion & Handler Rule:** All malformed-input tests assert `not(containsString("java.lang" / "Exception" / "com.campus"))`, and framework `@ExceptionHandler` methods never forward raw `ex.getMessage()`. |
| **`DEF-03`** (`RES-28`) | Muhammet Topcu | **Medium** — Concurrency / State Integrity (`SYS-10`, `REV-03`) | `ReservationCancellationService.cancelReservation(...)` used unlocked `findById(...)`; under `READ_COMMITTED`, simultaneous owner+admin `DELETE` calls both read `CONFIRMED` and succeeded (`200` + `200` instead of `200` + `409`). | `2c06018` (PR #24, merge `65f8cc8`); added `@Lock(PESSIMISTIC_WRITE)` `findByIdForUpdate`, verified across `15×2` concurrent rounds ([`def03-fix-pass.txt`](../evidence/def03-fix-pass.txt), `102/102`). | **Mandatory Row-Locking & Concurrency Regression Rule:** Every `@Transactional` read-check-write state transition must acquire `PESSIMISTIC_WRITE` (`findByIdForUpdate`) and include an `ExecutorService` + `CountDownLatch` race test—applied directly to Day 6 `CR-01` approve/reject (`TDD-6`). |

### 6.4.2 Controlled Fault Injection Proof (`RES-22`, Day 7)

To prove our automated suite validates true domain invariants rather than superficial coverage, a **Controlled Fault Injection** experiment was executed on Day 7 (`2026-12-27 12:22 +03:00`, base commit `c818b34`, [`docs/evidence/fault-injection-report.md`](../evidence/fault-injection-report.md)) strictly inside an isolated local working copy (`try / finally` automatic `git checkout --`; zero mutated lines ever committed).

- **Injected Mutation (`SYS-06` / `UR-02`):** Weakened the strict half-open JPQL overlap predicates in `ReservationRepository.existsOverlappingReservation` (lines 31–32) from `r.startTime < :endTime AND r.endTime > :startTime` to inclusive `<=` and `>=`, falsely rejecting valid back-to-back adjacent slots (`10:00–11:00` + `11:00–12:00`) as `409 Conflict`.
- **Detection Proof ([`docs/evidence/fault-injection-fail.txt`](../evidence/fault-injection-fail.txt)):** `.\mvnw.cmd test` immediately failed (**`Tests run: 127, Failures: 5, Errors: 0, BUILD FAILURE`**), catching the single-character regression across **five architectural layers**:
  1. **Repository / Persistence:** `DomainRepositorySmokeTest.shouldDetectOverlappingSlotsAndAllowAdjacentOrCancelledSlots` (`Expecting value to be false but was true`)
  2. **Controller / API:** `ReservationControllerIntegrationTest.createReservation_validRequest_returns201AndAllowsAdjacentSlot` (`201` vs. `409`)
  3. **Integration (`IT #1`):** `ReservationBookingConcurrencyIntegrationTest.shouldPersistConfirmedReservationUpdateAvailabilityAndAllowAdjacentSlot` (`201` vs. `409`)
  4. **Post-CR (`TDD-6`):** `ChangeRequestTdd6IntegrationTest.cr01AdminApprovesPendingLaboratoryReservationAndAdminDirectBookingIsConfirmed` (`201` vs. `409`)
  5. **Acceptance (`AT #1`):** `CoreUserJourneysAcceptanceTest.acceptanceTest1_studentRoomDiscoveryValidBookingAdjacentSlotAndConflictHandling` (`201` vs. `409`)
- **Clean Restoration ([`docs/evidence/fault-injection-pass.txt`](../evidence/fault-injection-pass.txt)):** Reverting `ReservationRepository.java` and running `.\mvnw.cmd clean verify` confirmed **`Tests run: 127, Failures: 0, Errors: 0`** and JaCoCo `All coverage checks have been met.` (`BUILD SUCCESS`).

---

## 7.4 Independent Setup Attempt & Post-Fix Re-Verification (`RES-25`, Day 8)

*(Note for Day 10 Merge: Complements Emir Karaduman's §7.1–§7.3 Docker/Compose, `/actuator/health`, and Rollback Demo sections; full evidence in [`docs/evidence/independent-setup-report.md`](../evidence/independent-setup-report.md), [`independent-setup-attempt.txt`](../evidence/independent-setup-attempt.txt), and [`independent-setup-reverify.txt`](../evidence/independent-setup-reverify.txt).)*

On Day 8 (`2026-12-28 11:02 +03:00`), Abdul Samet Küçük—who did not author `Dockerfile`, `docker-compose.yml`, or [`docs/SETUP.md`](../SETUP.md)—executed `docs/SETUP.md` v1 from scratch on a clean **Windows 11 / PowerShell 5.1** machine (`0359cd5`, Docker `29.10.2`, Compose `v5.8.1`, WSL 2 backend). While all `8/8` live PostgreSQL 16 API smoke flows passed once launched, the independent run surfaced **5 platform usability gaps (`F-01`–`F-05`)**:
1. **`F-01` (Prerequisites):** Missing first-time Windows 11 WSL 2 and Docker Desktop installation instructions.
2. **`F-02` (PowerShell `curl`):** Literal `curl -s` resolves to `Invoke-WebRequest` in PowerShell 5.1 and Bash `\` continuations/single-quoted JSON fail.
3. **`F-03` (Past-Time Guard `OQ-06`):** Hardcoded `2026-12-28T10:00:00` examples failed at `11:02` with `HTTP 400` (`"Reservation start time must not be in the past."`).
4. **`F-04` (Reset Operator):** `docker compose down -v && docker compose up -d` threw a `ParserError` on `&&` in PowerShell 5.1.
5. **`F-05` (Timing & Encoding Polish):** First-build Maven download duration (~1.5–2 min) and `NFR-03` cold-start measurement boundary were ambiguous, and UTF-8 en-dashes rendered poorly in PowerShell 5.1.

Emir fixed all five items in **PR #37 (`b988612`, `v1.0.0`)**, and Samet re-verified **`5/5` fixes PASS** at `11:21 +03:00`. **Clarification on `NFR-03` Startup Measurements:** In `independent-setup-reverify.txt`, §3's initial `docker compose up -d` (which included local image build/pull overhead) took `20.26 s`, whereas §6's pure cold-start benchmark after clean teardown (`docker compose down -v` `1.71 s`, then `docker compose up -d` → `HTTP 200 UP` on the pre-built image) measured **`15.14 s <= 20.00 s`** (`NFR-03` PASS), with `/actuator/health` responding in **`30.0 ms <= 100 ms`** and resetting cleanly to `12` seeded rooms / `0` reservations.

---

## 8.1 Simulated Client Final Acceptance & Sign-Off (`v1.0.0`)

At **Simulated Client Checkpoint #3** (`2026-12-28`, [`docs/client-acceptance-feedback.md`](../client-acceptance-feedback.md)), all seven functional, quality, and operational acceptance areas were walked through against reproducible evidence on frozen release **`v1.0.0` (`b98861295ab468c1f53fcd090e2a819d61f8573e`)** and formally **ACCEPTED for `v1.0.0` Code Freeze** *(transparently labeled as a simulated client sign-off per `ORG-04`)*:

- **Core MVP & Concurrency (`UR-01`–`UR-06`, `SYS-01`–`SYS-12`, `NFR-02`):** Verified via `TDD-1`–`TDD-5`, `IT #1`–`#3` (`10`-thread booking race `1×201` + `9×409`; `15×2`-thread cancel race `1×200` + `1×409`), `AT #1`–`#3`, live PostgreSQL Docker smoke (`12` rooms, `10` active, `2` inactive), and 5-layer Controlled Fault Injection.
- **Approved Change Requests (`CR-01` & `CR-02`):** Verified via `TDD-6`, `AT #3`, and live Docker runs confirming instant `STUDY_ROOM` confirmation, student `LABORATORY` `PENDING_APPROVAL` → `ADMIN` approve/reject, student `14m 59s` rejection (`409`), and `ADMIN` override (`200`).
- **Quality, Security & Operability (`NFR-01`–`NFR-04`, `ORG-02`, `ORG-03`):** Confirmed `127/127` tests passing, JaCoCo `92.00%` bundle (`345/375`) / `100.00%` `service/` line coverage, `NFR-01` p95 `33.65 ms`/`20.88 ms` (`<= 250 ms`), `NFR-03` pure cold start `15.14 s <= 20 s` & health `30.0 ms <= 100 ms`, and `NFR-04` `15/15` `403` rejections with `0` stack-trace leaks.
- **Deployment, Rollback & Documentation (`ORG-05`):** Confirmed `5/5` Independent Setup fixes verified, zero-data-loss rollback/roll-forward (`v0.2.0` ↔ `v1.0.0-rc`), and clear operator steps in [`docs/user-guide.md`](../user-guide.md).
- **Acknowledged Boundaries (`UL-01`–`UL-08`):** The simulated client reviewed and explicitly accepted header-based simulated auth (`UL-01`), REST-only delivery (`UL-02`), Hibernate schema parity without Flyway in `v1.0.0` (`UL-03`), no automated `COMPLETED` sweep job (`UL-05`), and deferred post-`v1.0.0` features (`UL-06`) as documented in [`docs/unresolved-limitations.md`](../unresolved-limitations.md).

---

## 9.2 Individual Contribution & `TDD-3` / `TDD-4` Narrative (Abdul Samet Küçük)

### 9.2.1 Individual Ownership Summary
- **Kanban & Risk Governance:** Built and maintained the Jira Kanban board (`RES-1`–`RES-30`), authored [`docs/kanban-policies.md`](../kanban-policies.md) (`v1.0` → `v1.1` → `v1.2`), [`docs/stakeholders-and-risks.md`](../stakeholders-and-risks.md), all four quantitative flow checkpoints (`day4`–`day8`), Bottleneck #1 analysis, both before-and-after process improvements, and the frozen flow dashboard (`day8-kanban-flow-charts.png`).
- **Requirements & Client Coordination:** Led Elicitation #1 ([`docs/elicitation-1-interview.md`](../elicitation-1-interview.md)), facilitated the external Independent Requirement Review ([`docs/requirement-review-record.md`](../requirement-review-record.md) with Mehmet Balcı), authored `SYS-05`–`SYS-08`, Form-Based Spec #1 (`Create Reservation`), and Detailed Scenarios #1–#2, and recorded Simulated Client Checkpoints #2 ([`docs/client-cr-feedback.md`](../client-cr-feedback.md)) and #3 ([`docs/client-acceptance-feedback.md`](../client-acceptance-feedback.md)).
- **Implementation, Verification & Peer Review:** Delivered **2 complete TDD cycles** (`TDD-3` & `TDD-4`), **Integration Test #2** (`AdminAvailabilityEndToEndIntegrationTest`), **Acceptance Tests #1–#2** (`CoreUserJourneysAcceptanceTest`), genuine defect **`DEF-02` (`RES-27`)** and its error-sanitization standard, **Controlled Fault Injection** (`RES-22`), **Independent Setup Attempt & Re-Verification** (`RES-25`), and substantive code reviews across Emir's and Muhammet's PRs (`PR #1`, `#4`, `#9`, `#17`, `#23`, `#25`, `#28`, `#37`, etc.). Completed **`8/10`** top-level cards at the `11:43` freeze (`9/10` once `RES-25` PR #39 merged at `12:05`, plus Subtask `RES-11`), with `RES-16` active for Days 9–12 final packaging.

### 9.2.2 Attributable TDD Narrative — `TDD-3` (`RES-7`) & `TDD-4` (`RES-10`)

#### `TDD-3` — Room Catalog, Availability Query & Strict Half-Open Overlap Rules (`RES-7`, PR #11 `a7e74f8`, `v0.1.0`)
- **Requirements Covered:** `SYS-05`, `SYS-06`, `SYS-07`, `UR-01`, `UR-02`, `REV-06`.
- **Red (`1f42e557ca36edb899c500c17c935057f64233cc` — [`docs/evidence/tdd/tdd3-red.txt`](../evidence/tdd/tdd3-red.txt), archived `c74f1cc`):** Authored compiling stubs with `RoomControllerIntegrationTest` (5 tests: catalog, active availability, inactive-room exclusion, adjacent slots, `400` invalid ranges) and `ReservationOverlapValidatorTest` (11 parameterized strict half-open tests: `10:00–11:00` vs. `10:30–11:30` conflict, `11:00–12:00` adjacent allowed, cancelled ignored). All 16 new assertions failed deterministically (`Tests run: 20, Failures: 7, Errors: 9`) while 4 existing tests stayed green.
- **Green (`e3bbed8d3d750e9147a8d6232edbcfccf1c87d87` — [`docs/evidence/tdd/tdd3-green.txt`](../evidence/tdd/tdd3-green.txt)):** Implemented minimal `RoomController`, `RoomResponse`, `RoomService`, and `ReservationOverlapValidator` enforcing `start1 < end2 && start2 < end1` and excluding inactive rooms and `CANCELLED` records (`Tests run: 20, Failures: 0, Errors: 0, BUILD SUCCESS`).
- **Refactor (`fd54d1d07bf77a65b17b8a487215a1ad22cc590b` — [`docs/evidence/tdd/tdd3-refactor.txt`](../evidence/tdd/tdd3-refactor.txt)):** Extracted validation/mapping helpers, marked queries `@Transactional(readOnly = true)`, enforced deterministic room-code sorting, and added 4 unit tests in `RoomServiceTest` (`Tests run: 24, Failures: 0, Errors: 0, BUILD SUCCESS`).

#### `TDD-4` — Administrator Reservation Filtering & Non-Destructive Room Toggle (`RES-10`, PR #14 `d5accff`, `v0.1.0`)
- **Requirements Covered:** `SYS-08`, `SYS-12`, `SYS-07`, `UR-04`, `UR-05`, `REV-01`, `NFR-04`.
- **Red (`9b9b1f80cc183e4fa3b6ede8f7eee7b501072732` — [`docs/evidence/tdd/tdd4-red.txt`](../evidence/tdd/tdd4-red.txt)):** Authored `AdminControllerIntegrationTest` (7 tests: unfiltered `startTime`-sorted listing, `roomId`/`status`/`date` filters, `STUDENT`/missing header `403`, invalid role/filter/payload `400`, unknown room `404`, and `REV-01` non-destructive deactivation/reactivation). All 7 new tests failed cleanly (`Tests run: 66, Failures: 7, Errors: 0`) against unimplemented stubs while all 59 prior tests passed.
- **Green (`f1272b6eb2f01d07e68d22f8ed2bcc2b01a21205` — [`docs/evidence/tdd/tdd4-green.txt`](../evidence/tdd/tdd4-green.txt)):** Implemented `AdminController`, `AdminReservationResponse`, `RoomStatusUpdateRequest`, and `AdminService` enforcing `ADMIN` role checks (`OQ-05` `403` missing/blank vs. `400` unrecognized role) and `REV-01` room toggling (`Tests run: 66, Failures: 0, Errors: 0, BUILD SUCCESS`).
- **Refactor (`a04cba461b0bc4994f03e8b79387ec5f3954bfd2` — [`docs/evidence/tdd/tdd4-refactor.txt`](../evidence/tdd/tdd4-refactor.txt)):** Extracted `parseStatus(...)`, added constructor null guards, and added `AdminServiceTest` (`6` unit tests) locking service edge cases (`Tests run: 72, Failures: 0, Errors: 0, BUILD SUCCESS`).
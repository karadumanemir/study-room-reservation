# Kanban Flow Metrics Baseline (Days 1–4) & Process Improvement #1

| Field | Value |
| :--- | :--- |
| **Snapshot Timestamp** | `2026-12-24 14:53 (+03:00)` — End of Day 4 (`v0.1.0` MVP Baseline Complete) |
| **Repository Reference** | `main` commit `b74de14` (Merge PR #18); MVP Release Tag `v0.1.0` (`214f903`) |
| **Owner** | Abdul Samet Küçük (Kanban & Flow Metrics Lead) |
| **Source Evidence** | `docs/evidence/kanban/day4-kanban-snapshot.jpeg`, `docs/evidence/kanban/day4-jira-export.csv`, Git merge history (`PR #1`–`PR #18`) |
| **Policy Reference** | `docs/kanban-policies.md` (`v1.0` → updated to `v1.1` with Process Improvement #1) |

---

> **Measurement Transparency Note (`ORG-04` / `ORG-06`):**  
> All counts and timestamps below are derived directly from the exported Jira CSV (`day4-jira-export.csv`), the board snapshot (`day4-kanban-snapshot.jpeg`), and first-parent Git merge commits (`git log --merges --first-parent`). Because standard Jira CSV exports record `Created` and `Resolved` timestamps (exact **Lead Time**) rather than column transition history, **Active Cycle Time (`In Progress → Done`)** is reported at working-day granularity cross-referenced against Jira issue comments and Git PR merge timestamps. Subtasks (`RES-11`, `RES-12` under `RES-4`) are reported separately so top-level board throughput is not artificially inflated.

---

## 1. Board Snapshot & Work in Progress (WIP)

| Column | WIP Limit (`kanban-policies.md`) | Count at Snapshot | Work Items | Limit Status |
| :--- | :---: | :---: | :--- | :---: |
| **Backlog** | Unlimited | **3** | `RES-14`, `RES-15`, `RES-16` | Within Policy |
| **Ready** | **3** | **0** | *(None — Day 5 cards to be sliced before pulling)* | **0 / 3** (Compliant) |
| **In Progress** | **3** (max 1/member) | **0** | *(None)* | **0 / 3** (Compliant) |
| **In Review** | **2** | **0** | *(None)* | **0 / 2** (Compliant) |
| **Done** | Unlimited | **11** *(+2 subtasks)* | `RES-1`–`RES-10`, `RES-13` *(+ `RES-11`, `RES-12` under `RES-4`)* | MVP Complete |

- **Active WIP (`In Progress + In Review`):** **`0 / 5`** at Day 4 checkpoint.
- **WIP Limit Breaches (Days 1–4):** **`0`** recorded violations; team members prioritized peer reviews whenever open PRs queued.

---

## 2. Throughput (Days 1–4)

### 2.1 Daily Throughput & Merged Pull Requests

| Day | Date | Top-Level Items Moved to `Done` | Completed Keys | Merged PRs (`main`) |
| :---: | :---: | :---: | :--- | :---: |
| Day 1 | `2026-12-21` | **3** | `RES-1`, `RES-2`, `RES-3` | **3** (`PR #1`–`#3`) |
| Day 2 | `2026-12-22` | **2** | `RES-4` *(+ subtasks `RES-11`, `RES-12`)*, `RES-5` | **5** (`PR #4`–`#8`) |
| Day 3 | `2026-12-23` | **2** | `RES-7`, `RES-8` | **5** (`PR #9`–`#13`) |
| Day 4 | `2026-12-24` | **4** | `RES-6`, `RES-9`, `RES-10`, `RES-13` | **5** (`PR #14`–`#18`) |
| **Total** | **4 Days** | **11** *(+2 subtasks)* | **11 top-level / 13 total Jira issues** | **18 PRs** |

- **Daily Throughput Summary (Top-Level Items):** Mean **`2.75` items/day**, Median **`2.50`**, Min **`2`**, Max **`4`**, Std Dev **`0.96`**.
- **PR Merge Rate:** Mean **`4.50` PRs/day** (`18` Merge Commits total, `100%` Merge Commit ONLY compliance per `ORG-01`).
- **Completed Top-Level Items by Assignee:** Emir Karaduman **`4`** (`RES-1`, `RES-5`, `RES-6`, `RES-9`), Abdul Samet Küçük **`4`** (`RES-2`, `RES-4`, `RES-7`, `RES-10`), Muhammet Topcu **`3`** (`RES-3`, `RES-8`, `RES-13`; plus `RES-12` subtask and SRS/Traceability consolidation PRs).

---

## 3. Cycle Time, Lead Time & Work Item Age

### 3.1 Per-Item Delivery Metrics (Top-Level `Done` Items, `n = 11`)

| Key | Type | Assignee | Created (Jira) | Resolved (Jira) | Lead Time (`Created → Resolved`) | Active Cycle Time (`In Progress → Done`) | Merged PR(s) |
| :--- | :---: | :--- | :---: | :---: | :---: | :---: | :--- |
| **`RES-1`** | Task | Emir Karaduman | `2026-12-21 14:40` | `2026-12-21 22:26` | `7.77 h` (`0.32 d`) | `1.0` working day | `PR #1` |
| **`RES-2`** | Task | Abdul Samet Küçük | `2026-12-21 14:40` | `2026-12-21 23:12` | `8.53 h` (`0.36 d`) | `1.0` working day | `PR #3` |
| **`RES-3`** | Task | Muhammet Topcu | `2026-12-21 14:40` | `2026-12-21 23:25` | `8.75 h` (`0.36 d`) | `1.0` working day | `PR #2` |
| **`RES-4`** | Task | Abdul Samet Küçük *(+Team)* | `2026-12-21 14:45` | `2026-12-22 17:12` | `26.45 h` (`1.10 d`) | `1.0` working day *(+Day 3 PR #12/#13)* | `PR #5`–`#8`, `#12`–`#13` |
| **`RES-5`** | Task | Emir Karaduman | `2026-12-21 14:46` | `2026-12-22 14:50` | `24.07 h` (`1.00 d`) | `1.0` working day | `PR #4` |
| **`RES-6`** | Story | Emir Karaduman | `2026-12-21 15:01` | `2026-12-24 14:05` | `71.07 h` (`2.96 d`) | **`2.0` working days** *(+22.92 h post-PR #9)* | `PR #9`, `PR #15` |
| **`RES-7`** | Story | Abdul Samet Küçük | `2026-12-21 15:02` | `2026-12-23 15:37` | `48.58 h` (`2.02 d`) | `1.0` working day | `PR #11` |
| **`RES-8`** | Story | Muhammet Topcu | `2026-12-21 15:03` | `2026-12-23 15:41` | `48.63 h` (`2.03 d`) | `1.0` working day | `PR #10` |
| **`RES-9`** | Story | Emir Karaduman | `2026-12-21 15:04` | `2026-12-24 14:28` | `71.40 h` (`2.98 d`) | `1.0` working day | `PR #17` |
| **`RES-10`** | Story | Abdul Samet Küçük | `2026-12-21 15:05` | `2026-12-24 14:18` | `71.22 h` (`2.97 d`) | `1.0` working day | `PR #14` |
| **`RES-13`** | Task | Muhammet Topcu | `2026-12-23 16:06` | `2026-12-24 14:53` | `22.78 h` (`0.95 d`) | `1.0` working day | `PR #16`, `PR #18` |

### 3.2 Summary Statistics
- **Lead Time (`Created → Resolved`, `n = 11`):** Mean **`37.20 h` (`1.55 d`)**, Median **`26.45 h` (`1.10 d`)**, Min **`7.77 h`** (`RES-1`), Max **`71.40 h`** (`RES-9`), Std Dev **`25.94 h` (`1.08 d`)**.
  - *Interpretation:* High Lead Time on `RES-9` (`71.40 h`) and `RES-10` (`71.22 h`) reflects intentional Day 1 upfront backlog creation (`2026-12-21 15:04–15:05`) followed by planned dependency queuing behind `RES-5` and `RES-6`–`RES-8`, rather than slow execution once pulled.
- **Active Working-Day Cycle Time (`In Progress → Done`, `n = 11`):** Mean **`1.09` working days**, Median **`1.00`**, Min **`1.0`**, Max **`2.0`** (`RES-6`).

### 3.3 Work Item Age (Unfinished Items at Day 4 Close)
- **Active Unfinished Items (`In Progress` + `In Review`):** **`0`** items (`Work Item Age = N/A` at snapshot `2026-12-24 14:53`).
- **Peak Observed Active Work Item Age (Days 1–4):** **`RES-6`** remained in `In Progress` across **2 working days** (`+22.92 h` between `PR #9` merge at `2026-12-23 15:10` and `PR #15` merge at `2026-12-24 14:05`), as documented by the Jira comment on `2026-12-23 15:50`: *"TDD-1 (SYS-01/SYS-02) merged to main. Keeping in In Progress until SYS-03 (POST /api/reservations) PR is completed."*
- **Backlog Queue Age (Not Active Work Item Age):** `RES-14`, `RES-15`, and `RES-16` were created on `2026-12-23 16:20–16:23` (`~22.5 h` in `Backlog` as of `2026-12-24 14:53`) and have not yet been pulled into `Ready` or `In Progress`.

---

## 4. Bottleneck #1 — Diagnosis (Observed Days 2–4)

**Primary Bottleneck:** **Oversized Multi-PR / Multi-Owner Work Items Coupled with Pre-PR Review Rework**

### Objective Evidence
1. **Card Oversizing & Dependency Carry-Over (`RES-6`):** Combining both time/duration validation (`TDD-1`: `SYS-01`/`SYS-02`) and full booking endpoint wiring (`SYS-03`) inside a single Story (`RES-6`) caused `RES-6` to stay open in `In Progress` for **`+22.92 hours`** after `PR #9` merged. Because `RES-9` (`TDD-2` concurrency) depended on `POST /api/reservations`, this directly delayed `RES-9` start until Day 4 afternoon (`Lead Time = 71.40 h`, longest on the board).
2. **Multi-Owner Card Sprawl (`RES-4`):** `RES-4` aggregated elicitation, SRS drafting, UML modeling, and scenarios across all three teammates, generating **6 separate PRs** (`PR #5`–`#8`, `#12`, `#13`), requiring retroactive Subtasks (`RES-11`, `RES-12`) to clarify attribution, and producing two follow-up PRs (`PR #12` & `PR #13`) **`22.73 hours` after** `RES-4` was marked `Done` (`2026-12-22 17:12`).
3. **Pre-PR Review Rework on Day 3 (`RES-6` & `RES-7`):** On Day 3, `PR #9` (`RES-6`) required a follow-up commit (`f89d149`) to translate 4 Turkish comments into English (`ORG-06`), and `PR #11` (`RES-7`) required an extra commit (`c74f1cc`) to archive missing `tdd3-red.txt` and `tdd3-green.txt` logs, adding avoidable `In Review` turnaround latency.

---

## 5. Process Improvement #1 — Action Plan & Measurable Targets

Initiated at the Day 4 checkpoint (`2026-12-24`) and codified in `docs/kanban-policies.md` (`v1.1`) for execution across Days 5–6 (`RES-14`, `RES-15`, `RES-16`):

### Concrete Workflow Changes
1. **Single-PR / Single-Owner Pre-Slicing Rule (`Ready` Entry Gate):**
   - Any multi-member or multi-deliverable `Backlog` card (`RES-14` Change Requests/`TDD-6`, `RES-15` NFR/JaCoCo/`v0.2.0`, `RES-16` Code Freeze/`v1.0.0`) **must** be decomposed into single-owner Subtasks (or single-PR cards sized to `<= 1 working day`) *before* moving into `Ready`.
   - A card moves to `Done` only when **zero** follow-up PRs remain under that key (preventing post-`Done` PR drift observed on `RES-4`).
2. **Mandatory Pre-PR Readiness Checklist (`In Progress → In Review` Exit Gate):**
   - Before requesting peer review, the author verifies locally:
     1. All applicable TDD evidence logs (`tddX-red.txt`, `tddX-green.txt`, `tddX-refactor.txt`) are committed in the corresponding Red/Green/Refactor commits.
     2. 100% of code, comments, commit messages, and docs comply with English-only `ORG-06`.
     3. `.\mvnw.cmd clean test` passes locally with zero failures and no unintended shared-file diffs.

### Early Validation Signal & Before/After Verification Targets

| Metric | Baseline (Days 1–4 — Before) | Early Day 4 Signal (`RES-9`, `RES-10`) | Target (Days 5–6 — After) |
| :--- | :---: | :---: | :---: |
| **Active Cycle Time (`In Progress → Done`)** | Mean `1.09 d` / Max `2.0 d` (`RES-6`) | `1.0 d` (`RES-9`, `RES-10`, `RES-13`) | **`<= 1.0` working day** (`0` cards > 1 d) |
| **Post-`Done` Follow-Up PRs on Closed Cards** | `2` PRs (`PR #12`, `PR #13` on `RES-4`) | `0` | **`0`** |
| **Review Rework Rounds (`ORG-06` / Missing TDD Log)** | `2` PRs (`PR #9`, `PR #11`) | **`0` rework** (`PR #14` & `PR #17` approved first pass) | **`0`** rework rounds |
| **Pre-Sliced Multi-Member Cards Entering `Ready`** | `0%` (`RES-4` split retroactively) | — | **`100%`** (`RES-14`, `RES-15`, `RES-16`) |

*Before-and-after measurement evidence for Process Improvement #1 (plus Process Improvement #2) will be captured in `docs/evidence/kanban/day6-flow-metrics.md` before `v1.0.0` Code Freeze.*
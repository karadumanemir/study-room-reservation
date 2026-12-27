# Kanban Flow Metrics Checkpoint (Day 7) & Process Improvement #2 Enactment

| Field | Value |
| :--- | :--- |
| **Snapshot Timestamp** | `2026-12-27 15:50 (+03:00)` — End of Day 7 (Docker/PostgreSQL Setup, Failed CI Evidence, User Guide & Fault Injection Complete) |
| **Repository Reference** | `origin/main` commit `09a3374` (Merge PR #34); Annotated Release Tags `v0.1.0` (`214f903`) and `v0.2.0` (`9790ab6`) |
| **Work Item** | `RES-22` (`Execute Controlled Fault Injection and apply Process Improvement #2`) |
| **Owner** | Abdul Samet Küçük (Kanban & Flow Metrics Lead) |
| **Source Evidence** | `docs/evidence/kanban/day7-kanban-snapshot.png`, `docs/evidence/kanban/day7-kanban-snapshot-1.png`, `docs/evidence/kanban/day7-kanban-snapshot-2.png`, `docs/evidence/kanban/day7-jira-export.csv`, Git merge history (`PR #1`–`PR #34`) |
| **Policy Reference** | `docs/kanban-policies.md` (`v1.2`, enacted `2026-12-27` — Process Improvement #2 active for Day 7–8 `v1.0.0` Code Freeze) |

---

> **Measurement Transparency Note (`ORG-04` / `ORG-06`):**  
> All metrics below are computed directly from `day7-jira-export.csv` (`30` total issues: `28` top-level + `2` subtasks), the three scrolled board screenshots (`day7-kanban-snapshot.png`, `-1.png`, `-2.png`), and first-parent Git merge commits (`git log origin/main --merges --first-parent`).  
> - **Retroactive Defect Exclusion (`RES-27` / `DEF-02`):** Consistently excluded from Lead Time and Active Cycle Time averages (`n = 22` cumulative measured items) while retained in total `Done` traceability counts (`23` top-level + `2` subtasks).  
> - **Day 6 Finalization (`RES-20`):** `RES-20` closed on `2026-12-26 15:57` (`PR #31`, `c818b34`) immediately after the Day 6 snapshot (`15:01`). Complete Days 5–6 statistics below include `RES-20` (`n = 9` measured items) to serve as an accurate **Before Improvement #2** baseline.

---

## 1. Board Snapshot & Work in Progress (WIP)

| Column | WIP Limit (`kanban-policies.md` `v1.2`) | Count at Snapshot | Work Items | Limit Status |
| :--- | :---: | :---: | :--- | :---: |
| **Backlog** | Unlimited | **2** | `RES-16`, `RES-25` *(Day 8 final audit & independent setup)* | Within Policy |
| **Ready** | **3** | **2** | `RES-24`, `RES-26` *(Day 8 pre-sliced single-owner tasks)* | **2 / 3** (Compliant) |
| **In Progress** | **3** (max 1/member) | **1** | `RES-22` *(Samet — single bundled PR pending merge)* | **1 / 3** (Compliant) |
| **In Review** | **2** | **0** | *(None — PR #32, #33, #34 all merged)* | **0 / 2** (Compliant) |
| **Done** | Unlimited | **23** *(+2 subtasks)* | `RES-1`–`RES-10`, `RES-13`–`RES-15`, `RES-17`–`RES-21`, `RES-23`, `RES-27`–`RES-30` *(+ `RES-11`, `RES-12`)* | Day 7 Ready |

- **Active WIP (`In Progress + In Review`):** **`1 / 5`** at Day 7 snapshot (`RES-22` held open until this single bundled PR merges, maintaining zero post-`Done` follow-up PRs).
- **WIP Limit Breaches (Days 1–7 Cumulative):** **`0`** recorded violations.

---

## 2. Throughput (Days 1–7 — Complete Trajectory)

### 2.1 Daily Throughput & Merged Pull Requests

| Window | Day | Date | Top-Level `Done` (All / Excl. `RES-27`) | Planned Tasks & Stories | Defect Bugs | Completed Keys | Merged PRs (`main`) |
| :---: | :---: | :---: | :---: | :---: | :---: | :--- | :---: |
| **Before Imp. #1** | Day 1 | `2026-12-21` | **3 / 3** | 3 | 0 | `RES-1`, `RES-2`, `RES-3` | **3** (`PR #1`–`#3`) |
| **Before Imp. #1** | Day 2 | `2026-12-22` | **2 / 2** | 2 | 0 | `RES-4` *(+`RES-11`, `RES-12`)*, `RES-5` | **5** (`PR #4`–`#8`) |
| **Before Imp. #1** | Day 3 | `2026-12-23` | **2 / 2** | 2 | 0 | `RES-7`, `RES-8` | **5** (`PR #9`–`#13`) |
| **Before Imp. #1** | Day 4 | `2026-12-24` | **4 / 4** | 4 | 0 | `RES-6`, `RES-9`, `RES-10`, `RES-13` | **6** (`PR #14`–`#19`) |
| **After #1 / Before #2** | Day 5 | `2026-12-25` | **6 / 5** | 3 | 3 *(2 tracked + `RES-27`)* | `RES-17`, `RES-18`, `RES-19`, `RES-28`, `RES-29` *(+ `RES-27`)* | **6** (`PR #20`–`#25`) |
| **After #1 / Before #2** | Day 6 | `2026-12-26` | **4 / 4** | 4 | 0 | `RES-14`, `RES-15`, `RES-20`, `RES-30` | **6** (`PR #26`–`#31`) |
| **Enacting Imp. #2** | Day 7 | `2026-12-27` | **2 / 2** *(+`RES-22` closing)* | 2 *(+`RES-22`)* | 0 | `RES-21`, `RES-23` *(+ `RES-22` pending this PR)* | **3** (`PR #32`–`#34`) |
| **Total** | **7 Days** | **Dec 21–27** | **23 / 22** *(+2 subtasks)* | **20** | **3** | **23 top-level / 25 total `Done` issues** | **34 PRs** |

- **Daily Throughput Summary (Top-Level, Excluding Retroactive `RES-27`):**
  - **Days 1–4 Baseline (`n = 11`):** Mean **`2.75`** items/day, Median **`2.50`**, Std Dev **`0.96`**.
  - **Days 5–6 Complete (After Imp. #1 / Before Imp. #2, `n = 9`):** Mean **`4.50`** items/day (`3.50` planned tasks/day; `6.00` PRs/day).
  - **Days 5–7 Post-Improvement #1 (`n = 11` at snapshot):** Mean **`3.67`** items/day (`3.00` planned tasks/day; rises to `4.00` items/day once `RES-22` merges).
  - **Cumulative Days 1–7 (`n = 22`, excl. `RES-27`):** Mean **`3.14`** items/day, Median **`3.00`**, Min **`2`**, Max **`5`**, Std Dev **`1.21`**.
- **PR Merge Discipline:** **`34 / 34`** merged PRs on `main` use **Merge Commit ONLY** (`100%` `ORG-01` compliance; Mean **`4.86` PRs/day**).
- **Cumulative Completed Top-Level Items by Assignee (`n = 23` / `n = 22` excl. `RES-27`):**
  - Emir Karaduman: **`8`** (`RES-1`, `RES-5`, `RES-6`, `RES-9`, `RES-15`, `RES-17`, `RES-21`, `RES-29`)
  - Muhammet Topcu: **`8`** (`RES-3`, `RES-8`, `RES-13`, `RES-14`, `RES-19`, `RES-23`, `RES-28`, `RES-30`; plus `RES-12` subtask)
  - Abdul Samet Küçük: **`7`** (`6` excl. `RES-27`: `RES-2`, `RES-4`, `RES-7`, `RES-10`, `RES-18`, `RES-20`, plus `RES-27` & `RES-11` subtask; reaches `8` / `7` when `RES-22` merges)

---

## 3. Cycle Time, Lead Time & Work Item Age (Newly Completed & Cumulative)

### 3.1 Items Completed Since Day 6 Snapshot (`RES-20`, `RES-21`, `RES-23`)

| Key | Type | Assignee | Created (Jira) | Resolved (Jira) | Lead Time (`Created → Resolved`) | Active Cycle Time (`In Progress → Done`) | Merged PR(s) |
| :--- | :---: | :--- | :---: | :---: | :---: | :---: | :--- |
| **`RES-20`** | Task | Abdul Samet Küçük | `2026-12-24 16:57` | `2026-12-26 15:57` | `47.00 h` (`1.96 d`) | **`1.0` working day** (`2.27 h` / `136 min`) | `PR #27`, `PR #31` |
| **`RES-23`** | Task | Muhammet Topcu | `2026-12-24 16:59` | `2026-12-27 15:14` | `70.25 h` (`2.93 d`) | **`1.0` working day** | **`PR #32`** *(1 cohesive PR)* |
| **`RES-21`** | Task | Emir Karaduman | `2026-12-24 16:58` | `2026-12-27 15:45` | `70.78 h` (`2.95 d`) | **`1.0` working day** | `PR #33`, `PR #34` *(isolated CI failure demo)* |

### 3.2 Summary Statistics (Days 1–4 vs. Days 5–6 vs. Cumulative Days 1–7)
- **Active Working-Day Cycle Time (`In Progress → Done`):**
  - **Days 1–4 Baseline (`n = 11`):** Mean **`1.09 d`**, Median **`1.00 d`**, Max **`2.0 d`** (`RES-6`).
  - **Days 5–7 Sustained Post-Improvement #1 (`n = 11`, excl. `RES-27`):** Mean **`1.00 d`**, Median **`1.00 d`**, Max **`1.0 d`** (**`11 / 11` cards finished within a single working day**, `0` multi-day carry-overs).
  - **Cumulative Days 1–7 (`n = 22`, excl. `RES-27`):** Mean **`1.05 d`**, Median **`1.00 d`**, Min **`1.0 d`**, Max **`2.0 d`**.
- **Lead Time (`Created → Resolved`):**
  - **Days 1–4 Baseline (`n = 11`):** Mean **`37.20 h` (`1.55 d`)**, Median **`26.45 h` (`1.10 d`)**, Std Dev **`25.94 h` (`1.08 d`)**.
  - **Days 5–6 Complete (`n = 9`, excl. `RES-27`, incl. `RES-20`):** Mean **`28.54 h` (`1.19 d`)**, Median **`22.83 h` (`0.95 d`)**, Std Dev **`28.06 h` (`1.17 d`)**.
  - **Day 7 Completed at Snapshot (`n = 2`: `RES-21`, `RES-23`):** Mean **`70.52 h` (`2.94 d`)**, Min **`70.25 h`**, Max **`70.78 h`** *(both pre-created upfront on Day 4 `2026-12-24 16:58–16:59` as part of Improvement #1 pre-slicing and intentionally queued behind Days 5–6 work; once pulled on Day 7, both completed within `1.0` working day)*.
  - **Cumulative Days 1–7 (`n = 22`, excl. `RES-27`):** Mean **`36.69 h` (`1.53 d`)**, Median **`25.26 h` (`1.05 d`)**, Min **`0.25 h`**, Max **`71.40 h`**, Std Dev **`27.53 h` (`1.15 d`)**.

### 3.3 Work Item Age (Unfinished Items at `2026-12-27 15:50`)
- **Active Unfinished Items (`In Progress + In Review`):** **`1`** item:
  - **`RES-22` (`In Progress` — Abdul Samet Küçük):** Entered `In Progress` on `2026-12-27 12:18`. Active Work Item Age at snapshot = **`3.53 h` (`212 min`, `1.0` working day)**. Bundles Fault Injection (`fault-injection-report.md`, `fail`/`pass` logs), `docs/kanban-policies.md` `v1.2`, and this Day 7 metrics report into a **single PR** before transitioning to `Done`.
- **Queue Age (`Ready` & `Backlog` — Not Active Work Item Age):**
  - `Ready` (`2 / 3`): `RES-24` (`70.85 h` since `2026-12-24 16:59`), `RES-26` (`70.83 h` since `2026-12-24 17:00`) — queued for Day 8 `v1.0.0`.
  - `Backlog` (`2`): `RES-16` (`95.45 h` since `2026-12-23 16:23`), `RES-25` (`70.83 h` since `2026-12-24 17:00`).

---

## 4. Process Improvement #2 (`docs/kanban-policies.md` `v1.2`) — Problem, Action & Early Results

### 4.1 Observed Bottleneck / Friction #2 (From Days 5–6 Complete Data)
1. **Multi-PR Fragmentation Inside Single-Day Cards:** Across Days 5–6 complete planned tasks, **`4 / 7` (`57.1%`)** cards (`RES-18`, `RES-19`, `RES-15`, `RES-20`) were split into `2` sequential PRs (`11` PRs across `7` planned tasks = **`1.57` PRs/task**), multiplying review context switches.
2. **Afternoon Merge Clustering & Shared-File Contention:** **`5 / 6`** Day 5 PRs merged inside a **`39-minute`** burst (`15:07–15:46`) and **`4 / 6`** Day 6 PRs merged inside a **`43-minute`** burst (`14:15–14:58`), creating short peer-review spikes and elevated merge-conflict risk on shared docs (`docs/defect-log.md`, `docs/traceability-matrix.md`).
3. **Retroactive Defect Logging Distortion:** `RES-27` (`DEF-02`) was fixed inline during `RES-18` and logged retroactively in `Done` (`0.00 h` Lead Time), requiring manual exclusion from flow statistics.

### 4.2 Policy Upgrade Applied (`docs/kanban-policies.md` `v1.2`, `2026-12-27`)
1. **Single-PR Bundling Default:** Bundle code/tests and accompanying evidence/docs for single-day cards into **1 cohesive PR** unless an isolated CI failure demonstration requires separation.
2. **Defect Card Entry Gate:** Create any Jira `Bug` card and move it into `In Progress` *before* committing the fix (zero `0.00 h` retroactive cards).
3. **Mid-Day Review Cutover (`13:00` target) & Shared-File Stagger Rule:** Open primary daily PRs earlier and merge shared-doc changes sequentially after syncing `main`.
4. **CI Gate Synchronization:** Updated DoD and Review entry policy from `clean test` to `./mvnw -B clean verify` (enforcing the automated JaCoCo `>= 80%` gate).

### 4.3 Before vs. Day 7 Early Signals & Day 8 Verification Targets

| Metric | Before Imp. #2 (Days 5–6 Complete) | Day 7 Enactment (Early Signal) | Target for Day 8 (`RES-25` Frozen Verification) | Status |
| :--- | :---: | :---: | :---: | :---: |
| **PRs per Planned Task Card** | **`1.57`** (`11` PRs / `7` tasks; `57.1%` multi-PR) | **`1.33`** (`4` PRs / `3` Day 7 tasks incl. `RES-22` single PR; `RES-23` & `RES-22` = `1` PR each; `RES-21` split only for CI failure demo) | **`<= 1.25`** (`1` PR/card for `RES-24`, `RES-25`, `RES-26`) | **IMPROVING** (`-15.3%`) |
| **Retroactive `0.00 h` Bug Cards** | **`1`** (`RES-27`) | **`0`** | **`0`** | **TARGET MET** |
| **Shared-File Rebase / Merge Conflicts** | High exposure (`defect-log.md`, `traceability-matrix.md`) | **`0`** conflicts across `PR #32`–`#34` & `RES-22` | **`0`** conflicts through `v1.0.0` Code Freeze | **TARGET MET** |
| **Review Rework Rounds & Post-`Done` PRs** | **`0`** rework / **`0`** post-`Done` PRs (sustained from Imp. #1) | **`0`** rework / **`0`** post-`Done` PRs (`PR #32`–`#34` first-pass approved) | **`0`** rework / **`0`** post-`Done` PRs | **SUSTAINED** |
| **Primary PR Opened Before `13:00` Cutover** | `0 / 7` planned tasks | **`1 / 3`** (`PR #32` opened pre-`13:00`; Day 7 merges still clustered `15:11–15:44`, `33 min`) | **`>= 2 / 3`** Day 8 PRs opened pre-`13:00` to flatten merge bursts | **IN PROGRESS (Verify Day 8)** |

*Final before-and-after verification of Process Improvement #2 across Days 7–8 (`RES-22`, `RES-24`, `RES-25`, `RES-26`, `v1.0.0`) will be archived in **`RES-25`** using the frozen Jira export.*
# Kanban Flow Metrics Checkpoint (Days 5–6) & Process Improvement #1 Verification

| Field | Value |
| :--- | :--- |
| **Snapshot Timestamp** | `2026-12-26 15:01 (+03:00)` — End of Day 6 (`v0.2.0` Post-CR, AT #1–#3 & NFR Milestone Complete) |
| **Repository Reference** | `main` commit `b80bbdf` (Merge PR #29); Annotated Release Tags `v0.1.0` (`214f903`) and `v0.2.0` (`2026-12-26`) |
| **Work Item** | `RES-20` (`Implement Acceptance Tests #1-#2 and capture Day 6 Kanban flow metrics`) |
| **Owner** | Abdul Samet Küçük (Kanban & Flow Metrics Lead) |
| **Source Evidence** | `docs/evidence/kanban/day6-kanban-snapshot.png`, `docs/evidence/kanban/day6-kanban-snapshot-1.png`, `docs/evidence/kanban/day6-kanban-snapshot-2.png`, `docs/evidence/kanban/day6-jira-export.csv`, Git merge history (`PR #1`–`PR #30`) |
| **Policy Reference** | `docs/kanban-policies.md` (`v1.1` — Process Improvement #1 active across Days 5–6; `v1.2` scheduled for Day 7 `RES-22`) |

---

> **Measurement Transparency Note (`ORG-04` / `ORG-06`):**  
> All counts, durations, and timestamps below are computed directly from the exported Jira CSV (`day6-jira-export.csv`, `30` total issues: `28` top-level + `2` subtasks), the three scrolled board screenshots (`day6-kanban-snapshot.png`, `-1.png`, `-2.png`), and first-parent Git merge commits (`git log --merges --first-parent`).  
> - **Retroactive Defect Exclusion (`RES-27` / `DEF-02`):** `RES-27` was discovered and fixed inline during `RES-18` (`PR #20`, commit `2dfcb71`) and logged retroactively directly in `Done` on `2026-12-25 14:26` (`Created == Resolved`, `0.00 h`) for defect traceability. As documented in the `RES-27` Jira comment (`2026-12-25 15:58`), `RES-27` is **retained in traceability counts** (`20` top-level `Done` items) but **excluded from Lead Time and Cycle Time averages** (`n = 8` for Days 5–6; `n = 19` cumulative) so its `0.00 h` duration does not artificially skew Kanban metrics.  
> - **Subtasks (`RES-11`, `RES-12` under `RES-4`):** Continued to be reported separately from top-level board throughput.  
> - **Active Cycle Time Granularity:** As on Day 4, active working-day Cycle Time (`In Progress → Done`) is cross-referenced against Jira issue comments, `Status category changed`, and Git PR merge timestamps; exact `Created → Resolved` Lead Time is reported to 2 decimal places directly from Jira CSV timestamps.

---

## 1. Board Snapshot & Work in Progress (WIP)

| Column | WIP Limit (`kanban-policies.md`) | Count at Snapshot | Work Items | Limit Status |
| :--- | :---: | :---: | :--- | :---: |
| **Backlog** | Unlimited | **5** | `RES-16`, `RES-22`, `RES-24`, `RES-25`, `RES-26` | Within Policy |
| **Ready** | **3** | **2** | `RES-21`, `RES-23` *(Day 7 pre-sliced single-owner tasks)* | **2 / 3** (Compliant) |
| **In Progress** | **3** (max 1/member) | **1** | `RES-20` *(Samet — AT #1–#2 merged in PR #27; metrics PR pending)* | **1 / 3** (Compliant) |
| **In Review** | **2** | **0** | *(None — PR #26–#30 all merged)* | **0 / 2** (Compliant) |
| **Done** | Unlimited | **20** *(+2 subtasks)* | `RES-1`–`RES-10`, `RES-13`–`RES-15`, `RES-17`–`RES-19`, `RES-27`–`RES-30` *(+ `RES-11`, `RES-12`)* | `v0.2.0` Complete |

- **Active WIP (`In Progress + In Review`):** **`1 / 5`** at Day 6 snapshot (`RES-20` held open intentionally per Process Improvement #1 until this Day 6 metrics PR merges, preventing post-`Done` follow-up PR drift).
- **WIP Limit Breaches (Days 5–6):** **`0`** recorded violations (`0` cumulative across Days 1–6).

---

## 2. Throughput (Days 1–6 — Before vs. After Process Improvement #1)

### 2.1 Daily Throughput & Merged Pull Requests

| Window | Day | Date | Top-Level `Done` (All / Excl. `RES-27`) | Planned Tasks & Stories | Defect Bugs | Completed Keys | Merged PRs (`main`) |
| :---: | :---: | :---: | :---: | :---: | :---: | :--- | :---: |
| **Before** | Day 1 | `2026-12-21` | **3 / 3** | 3 | 0 | `RES-1`, `RES-2`, `RES-3` | **3** (`PR #1`–`#3`) |
| **Before** | Day 2 | `2026-12-22` | **2 / 2** | 2 | 0 | `RES-4` *(+`RES-11`, `RES-12`)*, `RES-5` | **5** (`PR #4`–`#8`) |
| **Before** | Day 3 | `2026-12-23` | **2 / 2** | 2 | 0 | `RES-7`, `RES-8` | **5** (`PR #9`–`#13`) |
| **Before** | Day 4 | `2026-12-24` | **4 / 4** | 4 | 0 | `RES-6`, `RES-9`, `RES-10`, `RES-13` | **6** (`PR #14`–`#19`*) |
| **After** | Day 5 | `2026-12-25` | **6 / 5** | 3 | 3 *(2 tracked + `RES-27`)* | `RES-17`, `RES-18`, `RES-19`, `RES-28`, `RES-29` *(+ retroactive `RES-27`)* | **6** (`PR #20`–`#25`) |
| **After** | Day 6 | `2026-12-26` | **3 / 3** | 3 | 0 | `RES-14`, `RES-15`, `RES-30` *(+ `RES-20` in progress)* | **5** (`PR #26`–`#30`) |
| **Total** | **6 Days** | **Dec 21–26** | **20 / 19** *(+2 subtasks)* | **17** | **3** | **20 top-level / 22 total `Done` issues** | **30 PRs** |

*\*Note on Day 4 PR count: Day 4 snapshot (`14:53`) closed at `PR #18`; `PR #19` (`31272ca`, Day 4 Kanban metrics baseline) merged at `2026-12-24 15:23`.*

- **Daily Throughput Summary (Top-Level, Excluding Retroactive `RES-27`):**
  - **Days 1–4 Baseline (Before):** Mean **`2.75`** items/day, Median **`2.50`**, Min **`2`**, Max **`4`**, Std Dev **`0.96`** (`11` items).
  - **Days 5–6 Post-Improvement #1 (After):** Mean **`4.00`** items/day (`+45.5%`, `8` items including `RES-28`/`RES-29` bug fixes); **Planned Tasks Only:** steady **`3.00`** items/day (`+9.1%`, `3` on Day 5 and `3` on Day 6, with `RES-20` closing immediately after this PR).
  - **Cumulative Days 1–6 (`n = 19`, excl. `RES-27`):** Mean **`3.17`** items/day, Median **`3.00`**, Min **`2`**, Max **`5`**, Std Dev **`1.17`**.
- **PR Merge Rate:** **`30`** total Merge Commits across 6 days (Mean **`5.00` PRs/day**; Days 5–6 Mean **`5.50` PRs/day**), maintaining **`100%` Merge Commit ONLY** compliance (`ORG-01`).
- **Cumulative Completed Top-Level Items by Assignee (`n = 20` / `n = 19` excl. `RES-27`):**
  - Emir Karaduman: **`7`** (`RES-1`, `RES-5`, `RES-6`, `RES-9`, `RES-15`, `RES-17`, `RES-29`)
  - Muhammet Topcu: **`7`** (`RES-3`, `RES-8`, `RES-13`, `RES-14`, `RES-19`, `RES-28`, `RES-30`; plus `RES-12` subtask)
  - Abdul Samet Küçük: **`6`** (`5` excl. `RES-27`: `RES-2`, `RES-4`, `RES-7`, `RES-10`, `RES-18`, plus `RES-27` & `RES-11` subtask; `RES-20` closing Day 6)

---

## 3. Cycle Time, Lead Time & Work Item Age (Days 5–6)

### 3.1 Per-Item Delivery Metrics (Days 5–6 `Done` Items, `n = 9` total / `n = 8` measured)

| Key | Type | Assignee | Created (Jira) | Resolved (Jira) | Lead Time (`Created → Resolved`) | Active Cycle Time (`In Progress → Done`) | Merged PR(s) |
| :--- | :---: | :--- | :---: | :---: | :---: | :---: | :--- |
| **`RES-17`** | Task | Emir Karaduman | `2026-12-24 16:55` | `2026-12-25 15:46` | `22.85 h` (`0.95 d`) | **`1.0` working day** | `PR #23` |
| **`RES-18`** | Task | Abdul Samet Küçük | `2026-12-24 16:56` | `2026-12-25 15:17` | `22.35 h` (`0.93 d`) | **`1.0` working day** | `PR #20`, `PR #22` |
| **`RES-19`** | Task | Muhammet Topcu | `2026-12-24 16:57` | `2026-12-25 15:47` | `22.83 h` (`0.95 d`) | **`1.0` working day** | `PR #21`, `PR #24` |
| **`RES-27`** | Bug | Abdul Samet Küçük | `2026-12-25 14:26` | `2026-12-25 14:26` | *`0.00 h` (Excluded — retroactive)* | *Excluded (fixed inline in `RES-18`)* | `PR #20` (`2dfcb71`) |
| **`RES-28`** | Bug | Muhammet Topcu | `2026-12-25 15:18` | `2026-12-25 15:47` | `0.48 h` (`0.02 d`) | **`1.0` working day** (`0.48 h`) | `PR #24` (`2c06018`) |
| **`RES-29`** | Bug | Emir Karaduman | `2026-12-25 15:30` | `2026-12-25 15:45` | `0.25 h` (`0.01 d`) | **`1.0` working day** (`0.25 h`) | `PR #25` (`69a37d2`) |
| **`RES-14`** | Task | Muhammet Topcu | `2026-12-23 16:20` | `2026-12-26 14:16` | `69.93 h` (`2.91 d`) | **`1.0` working day** | `PR #28` |
| **`RES-15`** | Task | Emir Karaduman | `2026-12-23 16:22` | `2026-12-26 14:58` | `70.60 h` (`2.94 d`) | **`1.0` working day** | `PR #26`, `PR #30` |
| **`RES-30`** | Task | Muhammet Topcu | `2026-12-26 14:25` | `2026-12-26 14:58` | `0.55 h` (`0.02 d`) | **`1.0` working day** (`0.55 h`) | `PR #29` |

### 3.2 Summary Statistics (Before vs. After)
- **Active Working-Day Cycle Time (`In Progress → Done`):**
  - **Days 1–4 Baseline (`n = 11`):** Mean **`1.09` working days**, Median **`1.00`**, Min **`1.0`**, Max **`2.0`** (`RES-6`).
  - **Days 5–6 Post-Improvement #1 (`n = 8`, excl. `RES-27`):** Mean **`1.00` working day** (`-8.3%`), Median **`1.00`**, Min **`1.0`**, Max **`1.0`** (`-50.0%` max; **`0`** cards carried across multiple working days).
  - **Cumulative Days 1–6 (`n = 19`, excl. `RES-27`):** Mean **`1.05` working days**, Median **`1.00`**, Min **`1.0`**, Max **`2.0`**.
- **Lead Time (`Created → Resolved`):**
  - **Days 1–4 Baseline (`n = 11`):** Mean **`37.20 h` (`1.55 d`)**, Median **`26.45 h` (`1.10 d`)**, Min **`7.77 h`**, Max **`71.40 h`**, Std Dev **`25.94 h` (`1.08 d`)**.
  - **Days 5–6 Post-Improvement #1 (`n = 8`, excl. `RES-27`):** Mean **`26.23 h` (`1.09 d`)** (`-29.5%`), Median **`22.59 h` (`0.94 d`)**, Min **`0.25 h`** (`RES-29`), Max **`70.60 h`** (`RES-15`), Std Dev **`29.07 h` (`1.21 d`)**.
  - **Days 5–6 Planned Tasks Only (`n = 6`: `RES-14`, `RES-15`, `RES-17`, `RES-18`, `RES-19`, `RES-30`):** Mean **`34.85 h` (`1.45 d`)**, Median **`22.84 h` (`0.95 d`)**, Min **`0.55 h`**, Max **`70.60 h`**, Std Dev **`28.74 h` (`1.20 d`)**.
  - *Interpretation:* The two outliers (`RES-14` at `69.93 h`, `RES-15` at `70.60 h`) were created upfront on Day 3 (`2026-12-23 16:20–16:22`) and intentionally queued behind Day 4 `v0.1.0` and Day 5 Integration Tests/CR approval; once pulled on Day 6, both completed within a single working day. All Day 5 pre-sliced tasks (`RES-17`, `RES-18`, `RES-19`) achieved consistent `22.35–22.85 h` total Lead Time.
  - **Cumulative Days 1–6 (`n = 19`, excl. `RES-27`):** Mean **`32.58 h` (`1.36 d`)**, Median **`22.85 h` (`0.95 d`)**, Min **`0.25 h`**, Max **`71.40 h`**, Std Dev **`27.08 h` (`1.13 d`)**.

### 3.3 Work Item Age (Unfinished Items at Day 6 Snapshot `2026-12-26 15:01`)
- **Active Unfinished Items (`In Progress + In Review`):** **`1`** item:
  - **`RES-20` (`In Progress` — Abdul Samet Küçük):** Entered `In Progress` on `2026-12-26 13:41` (`Status category changed`). Active Work Item Age at snapshot = **`1.33 h` (`80 min`, `1.0` working day)**. Core deliverable (`AT #1`–`#2`, `PR #27`) merged at `14:19`; held open cleanly while completing this metrics PR so zero post-`Done` PRs occur.
- **Peak Observed Active Work Item Age (Days 5–6):** **`<= 1.0` working day** across every pulled card (down from `2.0` working days / `+22.92 h` carry-over on `RES-6` during Days 3–4).
- **Queue Age (Not Active Work Item Age — `Ready` & `Backlog`):**
  - `Ready` (`2 / 3`): `RES-21` (`46.05 h` since `2026-12-24 16:58`), `RES-23` (`46.03 h` since `2026-12-24 16:59`) — pre-sliced single-owner cards queued for Day 7.
  - `Backlog` (`5`): `RES-16` (`70.63 h` since `2026-12-23 16:23`), `RES-22` (`46.05 h`), `RES-24` (`46.03 h`), `RES-25` (`46.02 h`), `RES-26` (`46.02 h`).

---

## 4. Process Improvement #1 — Before & After Evaluation

Process Improvement #1 was codified in `docs/kanban-policies.md` (`v1.1`, `2026-12-24`) to eliminate **Bottleneck #1** (*oversized multi-PR/multi-owner cards and pre-PR review rework*). Comparing Days 1–4 (Before) against Days 5–6 (After) confirms that **all four quantitative targets were met**:

| Metric | Baseline (Days 1–4 — Before) | Target (Set Day 4) | Measured (Days 5–6 — After) | Outcome |
| :--- | :---: | :---: | :---: | :---: |
| **Active Cycle Time (`In Progress → Done`)** | Mean `1.09 d` / Max `2.0 d` (`RES-6`) | **`<= 1.0` d** (`0` cards > 1 d) | Mean **`1.00 d`** / Max **`1.0 d`** (`0` cards > 1 d) | **TARGET MET** (`-50.0%` max) |
| **Post-`Done` Follow-Up PRs on Closed Cards** | `2` PRs (`PR #12`, `PR #13` on `RES-4`) | **`0`** | **`0`** across `PR #20`–`#30` | **TARGET MET** (`-100%`) |
| **Review Rework Rounds (`ORG-06` / Missing TDD Log)** | `2` PRs (`PR #9`, `PR #11`) | **`0`** rework rounds | **`0`** across `11` PRs (`PR #20`–`#30`, 100% first-pass approval) | **TARGET MET** (`-100%`) |
| **Pre-Sliced Single-Owner Cards Entering `Ready`** | `0%` (`RES-4` split retroactively) | **`100%`** | **`100%`** (`RES-17`–`20`, `RES-14`, `RES-15`, `RES-30`, plus Day 7 `RES-21`/`23`) | **TARGET MET** (`+100 pp`) |
| **Daily Throughput (Excl. Retroactive `RES-27`)** | `2.75` items/day (`4.75` PRs/day incl. `PR #19`) | Sustain/improve | **`4.00`** items/day (`3.00` planned tasks/day; **`5.50`** PRs/day) | **IMPROVED** (`+45.5%` / `+9.1%`) |
| **Mean Lead Time (Excl. Retroactive `RES-27`)** | `37.20 h` (`1.55 d`, `n = 11`) | Reduce queue drag | **`26.23 h`** (`1.09 d`, `n = 8`) | **IMPROVED** (`-29.5%`) |

### Qualitative Evidence of Effectiveness
1. **Effective Pre-Slicing:** Immediately following the Day 4 checkpoint (`2026-12-24 16:55–17:00`), the team decomposed remaining Days 5–8 work into 10 single-owner cards (`RES-17`–`RES-26`). On Day 6, Muhammet further sliced `RES-30` (*Acceptance Test #3 & JaCoCo Report*) cleanly into its own single-PR card (`0.55 h` Lead Time, `PR #29`) instead of bloating `RES-14` or `RES-15`.
2. **Zero Post-`Done` Drift:** Keeping `RES-18`, `RES-19`, `RES-15`, and `RES-20` in `In Progress` until their secondary documentation/evidence PRs merged completely eliminated the post-`Done` PR drift observed on `RES-4`.
3. **Zero Review Rework & Strict Quality Gate:** Every PR from `PR #20` through `PR #30` passed peer review on the first round with zero `ORG-06` language fixes or missing TDD/evidence logs—even after Emir introduced the automated `>= 80%` JaCoCo CI gate (`./mvnw -B clean verify`, `PR #26`) and Muhammet shipped `TDD-6` (`PR #28`, `tdd6-red/green/refactor.txt`).

---

## 5. Emerging Friction Observed (Days 5–6) — Input for Day 7 Process Improvement #2 (`RES-22`)

While Process Improvement #1 eliminated multi-day carry-over and review rework, Days 5–6 data surfaced **two narrower flow friction signals** to address formally in **`RES-22` (`docs/kanban-policies.md` `v1.2`)** on Day 7:

1. **Late-Window PR Merge Clustering & Multi-PR Split Within Single Cards:**
   - Four cards across Days 5–6 still required two sequential PRs (`RES-18`: `PR #20` & `#22`; `RES-19`: `PR #21` & `#24`; `RES-15`: `PR #26` & `#30`; `RES-20`: `PR #27` & Day 6 metrics PR).
   - As a result, merges clustered tightly into narrow afternoon bursts: **5 of 6 Day 5 PRs** (`PR #21`–`#25`) merged within a **`39-minute`** window (`15:07–15:46`), and **4 of 5 Day 6 PRs** (`PR #27`–`#30`) merged within a **`43-minute`** window (`14:15–14:58`), creating brief peer-review concurrency spikes and increasing shared-file rebase risk (`docs/defect-log.md`, `docs/traceability-matrix.md`).
2. **Inconsistent Inline Defect Logging Timing (`RES-27` vs. `RES-28`/`RES-29`):**
   - `RES-27` (`DEF-02`) was fixed inline inside `RES-18` (`PR #20`, `14:13`) and logged retroactively in `Done` (`14:26`, `0.00 h`), whereas `RES-28` (`DEF-03`, `0.48 h`) and `RES-29` (`DEF-01`, `0.25 h`) were opened in Jira *prior* to resolution.
   - Standardizing an explicit **Defect Card Entry Gate** (create the Bug card and move it to `In Progress` *before* committing the fix) plus a **Shared-File Stagger / Mid-Day Review Cutover** rule in `kanban-policies.md` `v1.2` (`RES-22`) will keep defect metrics distortion-free and smooth out PR review arrival across Days 7–8 through `v1.0.0` Code Freeze.
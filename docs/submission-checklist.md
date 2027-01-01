# Course Guide §15 Submission Checklist & Pre-Submission Audit

| Field | Value |
| :--- | :--- |
| **Document Version** | `v1.1` (Day 12 — Pre-Upload Final Sign-Off, `2027-01-01`) |
| **Work Item** | `RES-16` (`RES-33` — Final Packaging, Consolidation & Submission Preparation) |
| **Auditor / Maintainer** | Muhammet Topcu (`mantuhotep` / Jira: `MT`) |
| **Evaluated Release Tag** | [**`v1.0.0`**](https://github.com/karadumanemir/study-room-reservation/releases/tag/v1.0.0) — Commit `b98861295ab468c1f53fcd090e2a819d61f8573e` *(annotated tag object `8530e10ba048768d9c6bc24ada266a60e1fb96e8`, `2026-12-28`)* |
| **Audited `main` SHA** | `9791269` (post-PR #44 — root `README.md`, `final-report.md`, `evidence-index.md`, `SRS.md` `v1.1.2`, `ai-usage-log.md` `v1.0.1`, `user-guide.md` `v1.0.1`, and `8` PDF/DOCX deliverables) |
| **Submission Deadline** | January 1, 2027 — 23:59 *(target upload: 15:00–16:30)* |

---

> **Transparency & Academic Honesty Notice (`ORG-04`):**  
> This audit evaluates every mandatory item in **Course Guide §15** and **§12 Rubric** against live repository artifacts on `origin/main` (`9791269`) and frozen release tag `v1.0.0` (`b988612`). Samet (`RES-31`) completed the Day 11 offline Jira archive (`33/33` issues) and incognito GitHub check, Emir (`RES-32`) verified `v1.0.0` release and CI Runs `#153`/`#154` in a logged-out incognito browser (`2027-01-01`), and all teammates gave joint Final Approval; only the final LMS/portal upload, post-upload re-download check, and `RES-16` closeout remain honestly marked as **Pending** rather than prematurely checked off.

---

## 1. Course Guide §15 Submission Checklist (`14` Items)

| # | Course Guide §15 Requirement | Status | Verified Artifact(s) & Audit Note |
| :---: | :--- | :---: | :--- |
| **1** | Release revision is clearly identified | **PASS** | Annotated tag [`v1.0.0`](https://github.com/karadumanemir/study-room-reservation/releases/tag/v1.0.0) (`b98861295ab468c1f53fcd090e2a819d61f8573e`, tag `8530e10`) synced across [`README.md`](../README.md), [`SRS.md`](./SRS.md) `v1.1.2`, [`traceability-matrix.md`](./traceability-matrix.md) `v1.4`, [`tdd-evidence.md`](./tdd-evidence.md) `v1.0.1`, [`final-report.md`](./final-report.md), and [`evidence-index.md`](./evidence-index.md). |
| **2** | Product can be started using the guide | **PASS** | [`docs/SETUP.md`](./SETUP.md) refined after `5/5` independent Windows 11 setup findings (`F-01`–`F-05`) and re-verified on `v1.0.0` ([`independent-setup-report.md`](./evidence/independent-setup-report.md): pure cold start **`15.14 s <= 20 s`**, `/actuator/health` **`30.0 ms`**); operator guide in [`user-guide.md`](./user-guide.md) `v1.0.1`. |
| **3** | Board reflects actual work (no premature `Done`) | **PASS** | Live [Jira `RES` Board](https://studyroom-labres4.atlassian.net/jira/software/projects/RES/boards/2) and frozen snapshot [`day8-frozen-flow-metrics.md`](./evidence/kanban/day8-frozen-flow-metrics.md) / [`day8-jira-export.csv`](./evidence/kanban/day8-jira-export.csv) (`0` WIP breaches; `RES-25` stayed honestly `In Progress` at freeze; `RES-16` with subtasks `RES-31`–`RES-33` remains active for Days 9–12). |
| **4** | Requirements and diagrams are current | **PASS** | [`SRS.md`](./SRS.md) `v1.1.2` reflects `CR-01`/`CR-02`, `8-rule` Cancellation Decision Table, Mermaid 11 rendering polish (`«include»`, comma separators in §8.1.4/§8.1.5), and `0` TBDs; exported with `6/6` unclipped diagrams in [`SRS.pdf`](./deliverables/SRS.pdf) / [`SRS.docx`](./deliverables/SRS.docx). |
| **5** | Implemented behavior links to acceptance tests | **PASS** | [`traceability-matrix.md`](./traceability-matrix.md) `v1.4` maps `UR-01`–`06`, `SYS-01`–`12`, `NFR-01`–`04`, and `CR-01`/`CR-02` to `CoreUserJourneysAcceptanceTest` (`AT #1–#2`, [`at1-at2-pass.txt`](./evidence/at1-at2-pass.txt)) and `CancellationAndChangeRequestAcceptanceTest` (`AT #3a–#3b`, [`at3-pass.txt`](./evidence/at3-pass.txt)). |
| **6** | Representative TDD cycles are attributable | **PASS** | `6` complete Red–Green–Refactor cycles (`TDD-1`–`TDD-6`, `2+2+2` balanced ownership) indexed with 40-char SHAs and `16` raw terminal logs in [`tdd-evidence.md`](./tdd-evidence.md) & [`docs/evidence/tdd/`](./evidence/tdd/); `100%` Merge Commit ONLY preserves every Red commit on `main`. |
| **7** | CI results and failures are accessible | **PASS** | Pipeline [`.github/workflows/ci.yml`](../.github/workflows/ci.yml), [Actions](https://github.com/karadumanemir/study-room-reservation/actions), Controlled Failure [Run #153](https://github.com/karadumanemir/study-room-reservation/actions/runs/52107703130) (`package-release` skipped, JUnit uploaded) → Recovery [Run #154](https://github.com/karadumanemir/study-room-reservation/actions/runs/52108999247) (`3` artifacts + SHA-256), archived in [`ci-failure-evidence.md`](./evidence/ci/ci-failure-evidence.md). |
| **8** | Changes and process improvements include evidence | **PASS** | Requirement changes `CR-01`/`CR-02` (`change-log.md`, `TDD-6` + `6` replaced MVP tests) and Kanban Process Improvements #1 (`v1.1`, `28.6 h → <= 6.5 h` max cycle time) & #2 (`v1.2`, `3/3` pre-freeze Day 8 PRs `< 13:00`, `0` retroactive bugs) verified in [`final-report.md`](./final-report.md) §§2.7, 5. |
| **9** | Client review / simulated-client feedback recorded | **PASS** | Explicitly labeled **Simulated Client** across Checkpoints #1 ([`elicitation-1-interview.md`](./elicitation-1-interview.md)), #2 ([`client-cr-feedback.md`](./client-cr-feedback.md)), and #3 ([`client-acceptance-feedback.md`](./client-acceptance-feedback.md)), plus external peer review by `Mehmet Balcı` ([`requirement-review-record.md`](./requirement-review-record.md)). |
| **10** | Test data are synthetic & zero secrets committed | **PASS** | Strictly synthetic room codes (`SR-101`, `LAB-201`), user IDs, and reservations; Day 11 automated scan confirmed **`.env` untracked**, **`0` private keys/API tokens**, and **only placeholder `change_me_local_only`** in `.env.example` / `docker-compose.yml`. |
| **11** | Relevant licenses and external dependencies documented | **PASS** | Complete license matrix derived from `pom.xml`, `Dockerfile`, and `docker-compose.yml` in [`final-report.md`](./final-report.md) §8.3 (incl. Spring Boot `4.2.1`, Hibernate ORM `7.4.18.Final` `Apache-2.0`, JaCoCo `0.8.12`, PostgreSQL 16, Temurin 21, H2, JUnit 5, Mockito, AssertJ). |
| **12** | Individual contributions can be defended | **PASS** | Balanced Git non-merge commits (`25 / 23 / 19 = 67` at Day 8 `3073238`), balanced TDD (`2+2+2`), defect ownership (`DEF-01`–`03`), `17` verified AI log entries ([`ai-usage-log.md`](./ai-usage-log.md) `v1.0.1`), and §§9.1–9.3 narratives in [`final-report.md`](./final-report.md). |
| **13** | Unresolved limitations are explicitly stated | **PASS** | Honest `UL-01`–`UL-08` register in [`unresolved-limitations.md`](./unresolved-limitations.md) `v1.0.1` and [`final-report.md`](./final-report.md) §8.2 (incl. simulated auth, REST-only surface, no `COMPLETED` sweep, H2 vs. PG16 benchmarks, Flyway next step, `30` non-business uncovered lines). |
| **14** | Downloadable offline archive & instructor access check | **PARTIAL** *(Day 12 upload pending)* | Offline archive **`study-room-reservation-v1.0.0-evidence-archive.zip`** bundles Samet's verified Day 11 offline Jira export (`33/33` issues: `29 Done`, `4 In Progress` — CSV, JSON, board & issues PDFs; frozen `day8-jira-export.csv` untouched) and is CRC-verified via `zipfile.testzip()` (Section 4 below). Incognito logged-out access verified by Samet (repo, `README.md`, `docs/deliverables/`) and Emir (`v1.0.0` release `b988612`, CI Run `#153` & `#154` screenshots; offline Jira archive covers hosted Jira login requirements). **Pending:** Day 12 LMS/portal upload + post-upload re-download open check. |

---

## 2. Course Guide §12 Rubric Coverage Matrix (`100%`)

| Rubric Category | Weight | Primary Evidence Pointer(s) | Audit Status |
| :--- | :---: | :--- | :---: |
| **Method & Process Management** | `25%` | [`kanban-policies.md`](./kanban-policies.md) `v1.0`–`1.2`, [`day4`](./evidence/kanban/day4-flow-metrics.md)–[`day8-frozen-flow-metrics.md`](./evidence/kanban/day8-frozen-flow-metrics.md), `day8-kanban-flow-charts.png`, `0` WIP breaches, `2` before/after improvements | **READY** |
| **TDD & Testing** | `25%` | [`tdd-evidence.md`](./tdd-evidence.md) (`6` cycles `2+2+2`, `16` logs), `127/127` passing (`20` classes), JaCoCo `92.00%` bundle / `100.00%` `service/`, `DEF-01`–`03`, 5-layer Fault Injection | **READY** |
| **Requirements Engineering & Modeling** | `15%` | Elicitation #1–#2, `Mehmet Balcı` review (`REV-01`–`06`), [`SRS.md`](./SRS.md) `v1.1.2` (`6` rendered UML/arch diagrams), [`traceability-matrix.md`](./traceability-matrix.md) `v1.4`, [`change-log.md`](./change-log.md) | **READY** |
| **Continuous Integration** | `15%` | [`.github/workflows/ci.yml`](../.github/workflows/ci.yml), `build-and-test` (`clean verify` + JaCoCo `>=80%`) → `package-release`, Controlled Failure `#153` → Recovery `#154` + SHA-256 digests | **READY** |
| **Git Collaboration & Reviews** | `10%` | Protected `main`, **`44` PR merges on `main` (`100%` Merge Commit ONLY)**, substantive PR catches (`PR #20`, `#36`, `#37`, `#39`, `#41`, `#42`, `#43`), balanced commits (`25/23/19` at freeze) | **READY** |
| **Reproducible Delivery & Operation** | `5%` | Multi-stage [`Dockerfile`](../Dockerfile), [`docker-compose.yml`](../docker-compose.yml), [`SETUP.md`](./SETUP.md), `NFR-03` (`15.14 s` cold start / `30.0 ms` health), [`independent-setup-report.md`](./evidence/independent-setup-report.md), [`rollback-demo-report.md`](./evidence/rollback-demo-report.md) | **READY** |
| **Product Behavior & Client Acceptance** | `5%` | `AT #1–#3`, [`client-acceptance-feedback.md`](./client-acceptance-feedback.md) (`v1.0.0` ACCEPTED), [`user-guide.md`](./user-guide.md) `v1.0.1`, [`unresolved-limitations.md`](./unresolved-limitations.md) | **READY** |

---

## 3. Day 11 Automated Audit Results (`HEAD = 9791269`)

- **Secrets & Sensitive Files Scan (`git ls-files`):**
  - Tracked `.env`, `.pem`, `.key`, `.p12`, `.jks`, credential, or secret files: **`0`**.
  - Secret token / private-key regex matches across all tracked text files: **`0`**.
  - Password assignment check: **`0` real passwords** *(only Apache Maven Wrapper's own env check `MVNW_PASSWORD` in `mvnw:189`, plus synthetic `change_me_local_only` placeholder in `.env.example` / `docker-compose.yml`)*.
- **Git Tag & Integration Policy Audit:**
  - Annotated tags verified: `v0.1.0` (`214f903`, tag `760efed`), `v0.2.0` (`9790ab6`, tag `3c636e9`), `v1.0.0` (`b988612`, tag `8530e10`).
  - First-parent merges: `37` at `v1.0.0` (`b988612`), `39` at Day 8 freeze (`3073238`), **`44` at `HEAD` (`9791269`)** — `100%` Merge Commit ONLY (`1` expected initial scaffold commit `355eea2` prior to branch protection).
- **Documentation Encoding, Language & Link Audit (`8` Core Markdown Files):**
  - Checked: `README.md`, `docs/final-report.md`, `docs/evidence-index.md`, `docs/SRS.md`, `docs/tdd-evidence.md`, `docs/traceability-matrix.md`, `docs/ai-usage-log.md`, `docs/user-guide.md`.
  - Result: **`BOM=False`**, **`BadCtrl=0`**, **`TurkishOutsideNames=0`** (`Küçük`, `Balcı` preserved), **`312 / 312` relative links valid (`Broken=0`)**.
- **Exported Deliverables Integrity (`docs/deliverables/`):**
  - `Final-Report.docx` (`1,253,288 B`, `287` paras, `31` tables, `7` embedded images) & `Final-Report.pdf` (`3,554,490 B`).
  - `Evidence-Index.docx` (`44,891 B`, `8` paras, `4` tables) & `Evidence-Index.pdf` (`368,995 B`, `1` A4 page).
  - `SRS.docx` (`993,200 B`, `277` paras, `26` tables, `6` embedded UML/arch diagrams) & `SRS.pdf` (`3,242,273 B`).
  - `Quick-Start-User-Guide.docx` (`47,683 B`, `97` paras, `25` tables) & `Quick-Start-User-Guide.pdf` (`422,631 B`).
- **Build & Test Verification (`.\mvnw.cmd clean verify`):**
  - **`Tests run: 127, Failures: 0, Errors: 0, Skipped: 0`**, `Analyzed bundle 'reservation' with 32 classes`, **`All coverage checks have been met.`**, **`BUILD SUCCESS`**.

---

## 4. Offline Evidence Archive Layout

To keep the Git repository lightweight while satisfying Course Guide §15 (*"Keep a downloadable export or archive of essential evidence in case a hosted account later becomes unavailable"*), the offline bundle **`study-room-reservation-v1.0.0-evidence-archive.zip`** is packaged outside Git with the following structure and verified via `zipfile.ZipFile.testzip()` + SHA-256 manifest:

```text
study-room-reservation-v1.0.0-evidence-archive.zip
├── ARCHIVE-MANIFEST.txt              # Timestamp, SHAs, file counts & SHA-256 digests
├── 01-Deliverables/                  # All 8 PDF & DOCX deliverables
├── 02-Core-Docs/                     # README.md, submission-checklist.md, docs/*.md, report-sections/*.md
├── 03-Jira-Offline-Export/           # Day 4/6/7/8 frozen exports + Day 11 full Jira export (33/33 CSV/JSON, board & issues PDFs), metrics, charts, snapshots
├── 04-Verification-And-CI-Evidence/  # TDD logs (16), CI #153/#154, NFR, IT/AT, JaCoCo, DEF-01..03, fault/setup/rollback
├── 05-Git-History-Snapshot/          # git-tags.txt, git-merge-history.txt, git-contributor-summary.txt, git-tdd-commits.txt
└── 06-Source-v1.0.0/                 # Exact frozen `git archive v1.0.0` source ZIP
```

---

## 5. Remaining Day 11–12 Pre-Upload Sign-Off (`RES-16`)

- [x] **Emir Karaduman (`RES-32`):** Verified logged-out **incognito browser** access to `v1.0.0` release (`b988612` / tag `8530e10`), CI Failure Run `#153` (`52107703130`), and CI Recovery Run `#154` (`52108999247`) with screenshots (`2027-01-01`), confirmed clean local `main` / secret scan / `8/8` deliverables, and gave Final Approval *(hosted Jira login requirement is covered by Samet's Day 11 offline Jira archive)*.
- [x] **Abdul Samet Küçük (`RES-31`):** Verified final Jira `RES` board reflects actual status (`33/33` issues: `29 Done`, `4 In Progress` — `RES-16` and subtasks `RES-31`–`RES-33`, zero premature `Done`), exported Day 11 offline Jira archive (`day11-jira-all-issues.{csv,json}`, `day11-jira-{board,issues}.pdf`; frozen `day8-jira-export.csv` untouched), and verified GitHub repo + `README.md` + `docs/deliverables/` in an incognito browser.
- [x] **All 3 Members (Day 12 — `2027-01-01`):** Joint Final Approval confirmed by Emir, Samet, and Muhammet on `docs/deliverables/` (`8/8` PDF+DOCX) and offline evidence archives (`RES-offline-jira-evidence-archive.zip` & `study-room-reservation-v1.0.0-evidence-archive.zip`), with `RES-16` / `RES-31`–`RES-33` moved to `In Review` prior to upload.
- [ ] **Muhammet Topcu (`RES-33`, Day 12 — target 15:00–16:30, deadline 23:59):** Verify all exported PDF/DOCX files and the `.zip` archive open cleanly after upload to the course submission portal, then mark `RES-31`/`RES-32`/`RES-33` and `RES-16` as `Done`.

# Evidence Index — Study Room & Laboratory Reservation System

**Single-Page Course Guide §10 & §15 Assessment Index · Topic 1 (2026 Fall)**

| Field | Value |
| :--- | :--- |
| **Repository URL** | https://github.com/karadumanemir/study-room-reservation |
| **Frozen Release Tag ([`v1.0.0`](https://github.com/karadumanemir/study-room-reservation/releases/tag/v1.0.0))** | Commit **`b98861295ab468c1f53fcd090e2a819d61f8573e`** · Annotated Tag Object **`8530e10ba048768d9c6bc24ada266a60e1fb96e8`** (`2026-12-28`) |
| **Prior Release Tags** | [**`v0.1.0`**](https://github.com/karadumanemir/study-room-reservation/releases/tag/v0.1.0) (`214f903ea5de5d41d4aaf26a47b37b19680909d6`, tag `760efed`) · [**`v0.2.0`**](https://github.com/karadumanemir/study-room-reservation/releases/tag/v0.2.0) (`9790ab6a9223979eb43ce72cd320c11781fb5def`, tag `3c636e9`) |
| **Day 8 Freeze Baseline (`main`)** | `3073238` (`39/39` Merge Commit ONLY PRs, `67` non-merge commits, `26/28` frozen `Done` cards + `RES-25` merged `12:05`) |
| **Jira Kanban Board & Export** | Project Key [**`RES` Board**](https://studyroom-labres4.atlassian.net/jira/software/projects/RES/boards/2) · Offline CSV Snapshot: [`day8-jira-export.csv`](./evidence/kanban/day8-jira-export.csv) *(frozen `2026-12-28 11:43 +03:00`)* |
| **Stack & Build Verification** | Java 21 · **Spring Boot `4.2.1`** · JaCoCo `0.8.12` · H2 (Test/CI) · PostgreSQL 16 (Docker) · **`127/127` tests PASS (`BUILD SUCCESS`)** |
| **Accessibility & Honesty (`ORG-04`)** | All repo evidence is versioned in Git and bundled offline in `docs/deliverables/` + archive; **Simulated Client** & **synthetic data** explicitly disclosed. |

---

## 1. Master Evidence Matrix (Course Guide §10 & §12 Rubric Alignment)

| Category (Weight) | Primary Artifact(s) | Key Verified Evidence / Outcome |
| :--- | :--- | :--- |
| **Proposal & Final Report** | [`proposal.md`](./proposal.md) · [`final-report.md`](./final-report.md) | 9-section consolidated English report (`§1`–`§9`), `v0.1.0` → `v0.2.0` → `v1.0.0`, honest plan deviations, 7 embedded diagrams/screenshots. |
| **Kanban Process, Metrics & Improvements (25%)** | [`kanban-policies.md`](./kanban-policies.md) · [`stakeholders-and-risks.md`](./stakeholders-and-risks.md) · [`day4`](./evidence/kanban/day4-flow-metrics.md) / [`day6`](./evidence/kanban/day6-flow-metrics.md) / [`day7`](./evidence/kanban/day7-flow-metrics.md) / [`day8-frozen-flow-metrics.md`](./evidence/kanban/day8-frozen-flow-metrics.md) · [`day8-jira-export.csv`](./evidence/kanban/day8-jira-export.csv) · [`charts`](./evidence/kanban/day8-kanban-flow-charts.png) · [`snapshot`](./evidence/kanban/day8-kanban-snapshot.png) ([`-1`](./evidence/kanban/day8-kanban-snapshot-1.png), [`-2`](./evidence/kanban/day8-kanban-snapshot-2.png)) | `v1.0` → `v1.1` → `v1.2`; **`0` WIP breaches** Days 1–8; Bottleneck #1 diagnosed; **Imp. #1** (`max` cycle time `28.6 h → <= 6.5 h`, `0` post-`Done` PRs) & **Imp. #2** (`3/3` pre-freeze Day 8 PRs `< 13:00`, `1.9–2.1 h` cycle time, `0` retroactive bugs). |
| **Requirements, Review, SRS, UML & Traceability (15%)** | [`elicitation-1-interview.md`](./elicitation-1-interview.md) · [`elicitation-2-document-analysis.md`](./elicitation-2-document-analysis.md) · [`requirement-review-record.md`](./requirement-review-record.md) · [`SRS.md`](./SRS.md) · [`api-contract.md`](./api-contract.md) · [`traceability-matrix.md`](./traceability-matrix.md) | Independent peer review (`Mehmet Balcı`, `REV-01`–`REV-06`); SRS `v1.1.2` (`UR-01`–`06`, `SYS-01`–`12`, `NFR-01`–`04`, `ORG-01`–`06`, `FBS-01`–`02`, Decision Table, Scenarios #1–#3, **5 UML diagrams**); Traceability `v1.4` (`0` TBDs). |
| **Simulated Client Feedback & Change Mgmt** | [`client-cr-feedback.md`](./client-cr-feedback.md) · [`change-log.md`](./change-log.md) · [`client-acceptance-feedback.md`](./client-acceptance-feedback.md) | Checkpoint #1 (`RES-4`), Checkpoint #2 (`CR-01` lab approval & `CR-02` 15-min cutoff with full impact & replaced-test matrix), Checkpoint #3 (**ACCEPTED for `v1.0.0`**). |
| **TDD Red–Green–Refactor (25%)** | [`tdd-evidence.md`](./tdd-evidence.md) · [`docs/evidence/tdd/`](./evidence/tdd/) (`16` raw logs) | **6 attributable cycles (`2+2+2`)** with 40-char SHAs preserved on `main`: `TDD-1` (`RES-6`), `TDD-2` (`RES-9`), `TDD-3` (`RES-7`), `TDD-4` (`RES-10`), `TDD-5` (`RES-8`), `TDD-6` (`RES-14` `CR-01`/`CR-02`). |
| **Automated Tests, JaCoCo & NFRs** | [`it1`](./evidence/it1-pass.txt) · [`it2`](./evidence/it2-pass.txt) · [`it3`](./evidence/it3-pass.txt) · [`at1-at2`](./evidence/at1-at2-pass.txt) · [`at3-pass.txt`](./evidence/at3-pass.txt) · [`jacoco-coverage-report.md`](./evidence/jacoco-coverage-report.md) · [`jacoco-summary.csv`](./evidence/jacoco-summary.csv) · [`nfr-summary.md`](./evidence/nfr/nfr-summary.md) | **`127/127` passing** (`20` classes); JaCoCo `0.8.12` (zero `<excludes>`): **`92.00%` bundle** (`345/375` lines, `92.73%` branch, `88.04%` complexity) & **`100.00%` core `service/`** (`184/184` lines); `NFR-01` `33.65/20.88 ms`, `NFR-02` `1×201 + 9×409`, `NFR-03` `4.82 ms` H2 / `15.14 s` PG16, `NFR-04` `15/15` `403`. |
| **Defect Learning & Fault Injection** | [`defect-log.md`](./defect-log.md) · [`def01`](./evidence/def01-reproduction.txt) / [`def02`](./evidence/def02-reproduction.txt) / [`def03`](./evidence/def03-reproduction.txt) / [`def03-fix`](./evidence/def03-fix-pass.txt) · [`fault-injection-report.md`](./evidence/fault-injection-report.md) ([`fail`](./evidence/fault-injection-fail.txt) / [`pass`](./evidence/fault-injection-pass.txt)) | **3 genuine defects closed** with preventive rules (`DEF-01` `X-User-Id` `>64` chars, `DEF-02` JSON leak sanitization, `DEF-03` concurrent `DELETE` lock); `SYS-06` fault caught across **`5` test layers** (`5` failures → `127/127` restored). |
| **CI Pipeline & Failure Recovery (15%)** | [`.github/workflows/ci.yml`](../.github/workflows/ci.yml) · [Actions](https://github.com/karadumanemir/study-room-reservation/actions) · [`ci-failure-evidence.md`](./evidence/ci/ci-failure-evidence.md) · [`#153 log`](./evidence/ci/ci-failure-153-log.txt) / [`#154 log`](./evidence/ci/ci-recovery-154-log.txt) · [Run #153](https://github.com/karadumanemir/study-room-reservation/actions/runs/52107703130) · [Run #154](https://github.com/karadumanemir/study-room-reservation/actions/runs/52108999247) · [PR #34](https://github.com/karadumanemir/study-room-reservation/pull/34) | Controlled Failure **`#153`** (`b9a867e`: `build-and-test` failed, `package-release` skipped, JUnit uploaded) → Recovery **`#154`** (`89a86b9`: `127/127` + JaCoCo + `3` artifacts with SHA-256 digests). |
| **Git Collaboration & Reviews (10%)** | [`final-report.md`](./final-report.md) §4.1 · [`report-sections/`](./report-sections/) (`3` Day 9 PR drafts) | **`100%` Merge Commit ONLY** (`37/37` at `v1.0.0`, `39/39` at `3073238`), protected `main`, `>=1` peer approval, zero Squash/Rebase, substantive PR catches (`PR #20`, `#36`, `#37`, `#39`, `#41`, `#42`). |
| **Delivery, Setup, Rollback & User Guide (5%)** | [`Dockerfile`](../Dockerfile) · [`docker-compose.yml`](../docker-compose.yml) · [`SETUP.md`](./SETUP.md) · [`user-guide.md`](./user-guide.md) · [`independent-setup-report.md`](./evidence/independent-setup-report.md) ([`attempt`](./evidence/independent-setup-attempt.txt) / [`reverify`](./evidence/independent-setup-reverify.txt)) · [`rollback-demo-report.md`](./evidence/rollback-demo-report.md) | Clean Windows 11 setup (`5/5` fixes `F-01`–`F-05` re-verified, pure cold start **`15.14 s <= 20 s`**, health **`30.0 ms`**), `v0.2.0` ↔ `v1.0.0-rc` rollback (`0` data loss), PostgreSQL `JpaSpecificationExecutor` fix (`PR #33`). |
| **Limitations, Licenses & AI Log (5%)** | [`unresolved-limitations.md`](./unresolved-limitations.md) · [`final-report.md`](./final-report.md) §8.3 · [`ai-usage-log.md`](./ai-usage-log.md) | Transparent `UL-01`–`UL-08` register; full dependency & license matrix (`pom.xml`, `Dockerfile`, `docker-compose.yml`); **`17` verified AI sessions** across all 3 members (`v1.0.1`). |

---

## 2. Individual Contribution & TDD Attribution Summary (Day 8 Baseline `3073238`)

| Team Member | Non-Merge Commits (`main`) | Jira Cards (`Done` at Freeze) | Attributable TDD Cycles | Key Ownership Areas |
| :--- | :---: | :---: | :---: | :--- |
| **Emir Karaduman** (`EK`) | `25` (`37.3%`) | `9 / 9` | `TDD-1` (`RES-6`), `TDD-2` (`RES-9`) | CI, Docker/PG16, `SETUP.md`, Rollback, `v0.1.0`/`v0.2.0`/`v1.0.0`, `RES-5`, `IT #1`, `DEF-01`, `NFR-01`–`04`, Arch/Seq #2 |
| **Muhammet Topcu** (`MT`) | `23` (`34.3%`) | `9 / 9` *(+`RES-12`)* | `TDD-5` (`RES-8`), `TDD-6` (`RES-14`) | Proposal, `SRS.md`, 4 UML diagrams, Traceability `v1.0`–`1.4`, `change-log.md`, `IT #3`, `DEF-03`, `AT #3`, JaCoCo, User Guide, Final Report & Index |
| **Abdul Samet Küçük** (`AK`) | `19` (`28.4%`) | `8 / 10` *(+`RES-11`; `9/10` post-PR #39)* | `TDD-3` (`RES-7`), `TDD-4` (`RES-10`) | Jira Kanban, `kanban-policies.md` `v1.0`–`1.2`, Flow Metrics & Imp. #1–#2, Client Checkpoints #1–#3, `IT #2`, `DEF-02`, `AT #1`–`#2`, Fault Injection, `RES-25` |

---

## 3. Exported Submission Deliverables (`docs/deliverables/`)

| Deliverable | PDF Export | DOCX Export | Notes |
| :--- | :--- | :--- | :--- |
| **Final Report (`v1.0`)** | [`Final-Report.pdf`](./deliverables/Final-Report.pdf) | [`Final-Report.docx`](./deliverables/Final-Report.docx) | Unified §§1–9 report with embedded Kanban chart, 2 Mermaid architecture/toolchain diagrams & 4 CI screenshots. |
| **Evidence Index (`v1.0`)** | [`Evidence-Index.pdf`](./deliverables/Evidence-Index.pdf) | [`Evidence-Index.docx`](./deliverables/Evidence-Index.docx) | Executive single-page Course Guide §10 assessment index (this document). |
| **Software Requirements Spec (`v1.1.2`)** | [`SRS.pdf`](./deliverables/SRS.pdf) | [`SRS.docx`](./deliverables/SRS.docx) | Chapter 4-adapted SRS with all 6 rendered Mermaid UML & architecture diagrams. |
| **Quick-Start User Guide (`v1.0.1`)** | [`Quick-Start-User-Guide.pdf`](./deliverables/Quick-Start-User-Guide.pdf) | [`Quick-Start-User-Guide.docx`](./deliverables/Quick-Start-User-Guide.docx) | Operator quick-start synced to `v1.0.0` with active `SETUP.md` links & troubleshooting matrix. |

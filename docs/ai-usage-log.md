# AI Usage Log (`ORG-04` — Responsible Use of AI)

| Field | Value |
| :--- | :--- |
| **Document Status** | `v0.1` (Day 9 — Muhammet Topcu entries complete; Emir Karaduman & Abdul Samet Küçük entries pending Day 10) |
| **Work Item** | `RES-16` (Final Packaging, Report Consolidation & Submission Preparation) |
| **Policy Reference** | [`docs/SRS.md`](./SRS.md) §9.1 (`ORG-04`) & Course Guide §15 (*Responsible Use of AI*) |
| **Repository Baseline (`main`)** | `3073238` (post-`v1.0.0` Code Freeze `b988612`) |

---

> **Governance & Academic Honesty Notice (`ORG-04`):**  
> This log transparently records meaningful AI-assisted sessions used during the semester project. Every team member remains fully responsible for all committed code, tests, architecture, and claims in the repository and Final Report. No AI output was accepted blindly: all technical claims, metrics, SHAs, and test behaviors were executed and verified locally (`.\mvnw.cmd clean verify`, `git`, raw byte/link audits, or Docker Compose), and substantial AI errors caught during verification are disclosed honestly below. **Simulated Client** records, external peer review (`Mehmet Balcı`), test logs, and Git history reflect real project artifacts — AI was **never** used to fabricate meetings, failing TDD logs, or CI runs.

---

## 1. Muhammet Topcu (`mantuhotep` / Jira: `MT`) — Verified Entries (Days 1–9)

| # | Date / Day & Jira | Tool / Role | Purpose | Adopted Outputs | Verification Performed | Substantial Corrections Made by Author |
| :---: | :--- | :--- | :--- | :--- | :--- | :--- |
| **1** | Days 1–3 (`2026-12-21`–`23`) · `RES-3`, `RES-4` | AI Assistant *(drafting & consistency review)* | Structure Chapter 4-adapted `SRS.md`, Elicitation #2 (`docs/elicitation-2-document-analysis.md`), `UR-01`–`UR-06`, `SYS-09`–`SYS-12`, `FBS-02`, Cancellation Decision Table, Scenario #3, and 4 Mermaid UML diagrams (`8.1.1`, `8.1.2`, `8.1.3`, `8.1.5`). | Initial Markdown tables, Given–When–Then drafts, and Mermaid diagrams committed via `PR #2`, `#6`, `#8`, and `#13`. | Cross-checked against `pom.xml`, `docs/api-contract.md`, `docs/requirement-review-record.md`, and Emir's PR #6 review comments; inspected rendered diffs on GitHub. | Corrected Spring Boot version drift from template/plan `3.4.x` to actual **`4.2.1`** matching `pom.xml`; realigned `NFR-01`–`NFR-04` numbering and deduplicated `SYS-03` vs. `SYS-07` after Emir's PR #6 review; locked `OQ-05` (`403` missing/blank headers) and `OQ-06` (injectable `Clock` past-time guard). |
| **2** | Day 3 (`2026-12-23`) · `RES-8` / `TDD-5` | AI Assistant *(pair programming & test authoring)* | Draft failing unit/MockMvc tests first (`ReservationCancellationServiceTest`, `ReservationCancellationControllerTest`) and minimal production code for `DELETE /api/reservations/{id}` (`SYS-09`–`SYS-11`, `REV-03`). | Service, controller, response DTO, and 21 TDD tests across commits `ff92f13` (Red) → `4a36916` (Green) → `8e5813c` (Refactor), merged via `PR #10` (`3cffe16`). | Executed `.\mvnw.cmd clean test` locally at every phase; archived raw logs (`tdd5-red.txt`, `tdd5-green.txt`); confirmed `21/21` Red assertion failures (`CONFIRMED` vs. `CANCELLED`, `200` vs. `403`/`409`) and `25/25` Green pass + `100%` coverage on cancellation classes. | Verified strict auth-before-state precedence (Decision Table Rule 4) and removed any mock shortcuts so `403`/`400`/`404`/`409` behaviors match `api-contract.md` and `OQ-05` verbatim. |
| **3** | Day 5 (`2026-12-25`) · `RES-19`, `RES-28` / `DEF-03` | AI Assistant *(concurrency test & docs drafting)* | Author `IT #3` (`ReservationCancellationEndToEndIntegrationTest`) with a 15×2-thread `ExecutorService` + `CountDownLatch` cancel race test, fix `DEF-03` with `PESSIMISTIC_WRITE`, and draft `docs/change-log.md` (`CR-01`/`CR-02`). | Multithreaded test, `ReservationRepository.findByIdForUpdate`, service lock wiring (`2c06018`), `def03-reproduction.txt`, `def03-fix-pass.txt`, and `docs/change-log.md` (`PR #21`, `PR #24`). | Reproduced genuine race failure locally (`expected: 1 but was: 2`), applied lock fix, and re-ran full suite (`102/102` passing, `BUILD SUCCESS`). Inspected raw file bytes and line endings of archived `.txt` logs. | Caught Windows PowerShell `>` redirection writing **UTF-16LE** output in archived terminal logs, which breaks Git text diffs and portability; re-encoded/wrote logs as clean **UTF-8 without BOM** via `.NET WriteAllLines`. |
| **4** | Day 6 (`2026-12-26`) · `RES-14` / `TDD-6`, `RES-30` | AI Assistant *(CR implementation & coverage auditing)* | Implement `CR-01` & `CR-02` test-first (`TDD-6`), author `AT #3` (`CancellationAndChangeRequestAcceptanceTest`), and summarize `jacoco-coverage-report.md` from `target/site/jacoco/jacoco.csv`. | `ChangeRequestTdd6IntegrationTest`, updated 6 MVP test classes, `approve`/`reject` endpoints, `Clock`-based 15-min cutoff (`PR #28` `8d6cea2`), `AT #3` & JaCoCo report (`PR #29` `b80bbdf`). | Executed `.\mvnw.cmd clean verify` locally at Red (`57` run, `13` fail, `1` err), Green (`120/120`), Refactor (`123/123`), and `RES-30` (`127/127`, `All coverage checks have been met.`). Audited CSV column sums with PowerShell. | **Two substantial corrections:** (1) Replaced hardcoded `2026-12-24` dates with `Clock`-relative `LocalDate.now(clock).plusDays(1)` and `Clock.fixed(...)` fixtures so `CR-02` `< 15 min` tests remain `24/7` deterministic; (2) PowerShell CSV sum caught an **arithmetic error** in drafted `com.campus.reservation.service` complexity (`91/93`, `97.85%` corrected to exact **`89/91`, `97.80%`**) before committing. |
| **5** | Days 7–8 (`2026-12-27`–`28`) · `RES-23`, `RES-26`, PR #39 Review | AI Assistant *(documentation synthesis & automated review checks)* | Draft `docs/user-guide.md`, `docs/tdd-evidence.md`, `docs/unresolved-limitations.md`, sync `v1.0.0` SHA across 4 core docs, and assist with systematic peer review of Samet's PR #39 (`RES-25`). | `user-guide.md` (`PR #32`), `tdd-evidence.md` & `unresolved-limitations.md` (`PR #36`), `v1.0.0` SHA sync (`PR #38`), and structured PR #39 review findings. | Verified `22/22` full 40-char commit SHAs via `git cat-file -t`, checked `0` broken relative links via PowerShell, confirmed `v1.0.0` tag object (`8530e10`) & commit (`b988612`), and ran raw byte scans on PR #39 changed `.md` files. | Caught **`7` stray control bytes (`3×0x00` NUL + `4×0x0B` VT)** in `day8-frozen-flow-metrics.md` (causing Git to classify the Markdown file as binary) plus a **Day 5 retroactive-bug count mismatch (`3` vs. `1`)**; requested changes and re-verified Samet's fix commit `e5f2319` (`bad_ctrl_count=0`, `110` UTF-8 lines) before approving and merging PR #39 (`3073238`). |
| **6** | Day 9 (`2026-12-29`) · `RES-16` | AI Assistant *(report drafting & cross-checking)* | Draft `docs/report-sections/muhammet-sections.md` (9-section Team Master Outline, §§1, 3, 5, 6.1–6.3, 8.2–8.3, 9.3–9.4, Course Guide §15 license matrix) and initialize `docs/ai-usage-log.md`. | Structured draft report sections and this initial AI log on branch `feat/RES-16-final-report-muhammet-sections`. | Cross-checked every cited metric, PR merge SHA, release tag object, test class count (`20` classes / `127` tests), `pom.xml`/`Dockerfile`/`docker-compose.yml` license, UTF-8 encoding (no BOM / no control bytes), relative links (`0` broken), and executed `.\mvnw.cmd clean verify`. | Enforced Spring Boot `4.2.1` (overriding stale `3.4.x` plan template), verified `day8-frozen-flow-metrics.md` & `SETUP.md` timings verbatim against files on `main` (`3073238`), and explicitly kept Emir/Samet sections and AI log entries marked as pending Day 10 rather than speculating. |

---

## 2. Emir Karaduman (`karadumanemir` / Jira: `EK`) — Entries (Pending Day 10)

> *Author Action (Day 10): Replace placeholder row(s) below with Emir's verified AI-assisted sessions (e.g., CI/Docker setup, `TDD-1`/`TDD-2`, `RES-5`, `RES-15`, `RES-21`, `RES-24`, Day 9 report sections), including exact checks performed and any corrections caught.*

| # | Date / Day & Jira | Tool / Role | Purpose | Adopted Outputs | Verification Performed | Substantial Corrections Made by Author |
| :---: | :--- | :--- | :--- | :--- | :--- | :--- |
| **1** | *Pending author entry — Day 10* | *[TBD]* | *[TBD]* | *[TBD]* | *[TBD]* | *[TBD]* |

---

## 3. Abdul Samet Küçük (`61XeNoN` / Jira: `AK`) — Entries (Pending Day 10)

> *Author Action (Day 10): Replace placeholder row(s) below with Samet's verified AI-assisted sessions (e.g., Jira/Kanban metrics exports, `TDD-3`/`TDD-4`, `DEF-02`, `AT #1–#2`, Fault Injection `RES-22`, `RES-25` setup/metrics, Day 9 report sections), including exact checks performed and any corrections caught.*

| # | Date / Day & Jira | Tool / Role | Purpose | Adopted Outputs | Verification Performed | Substantial Corrections Made by Author |
| :---: | :--- | :--- | :--- | :--- | :--- | :--- |
| **1** | *Pending author entry — Day 10* | *[TBD]* | *[TBD]* | *[TBD]* | *[TBD]* | *[TBD]* |

---

## 4. Document Change History

| Version | Date | Author | Summary |
| :--- | :--- | :--- | :--- |
| `0.1` | `2026-12-29` | Muhammet Topcu | Initialized `docs/ai-usage-log.md` (`ORG-04`) with 6 verified Muhammet entries (Days 1–9) and clean Day 10 placeholders for Emir Karaduman and Abdul Samet Küçük. |

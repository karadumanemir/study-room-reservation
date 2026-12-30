# Final Report — Emir Karaduman Draft Sections (Day 9)

| Field | Value |
| :--- | :--- |
| **Document Status** | Day 9 Individual Draft — Ready for Day 10 Team Merge into `docs/final-report.md` |
| **Work Item** | `RES-16` (Final Packaging, Report Consolidation & Submission Preparation) |
| **Author** | Emir Karaduman (`Emir Karaduman` / GitHub: `karadumanemir` / Jira: `EK`) |
| **Evaluated Release Tag** | `v1.0.0` (`b98861295ab468c1f53fcd090e2a819d61f8573e`, annotated tag object `8530e10ba048768d9c6bc24ada266a60e1fb96e8`, `2026-12-28`) |
| **Repository Baseline (`main`)** | `3073238` (Day 8 Close — `39` PRs / `67` non-merge commits, `100%` Merge Commit ONLY; `e659a6c` post-PR #40 & #41) |
| **Assigned Master Outline Sections** | **§4** (Architecture, Justified Trade-Offs & Repository / CI Governance) · **§6.4.3** (Controlled CI Failure & Recovery Gate) · **§7.1–§7.3** (Docker Packaging, `/actuator/health` & Sanitized Errors, Rollback Demo) · **§9.1** (Individual Contribution & `TDD-1`/`TDD-2` Narrative) |
| **Technology Stack** | Java 21 (Eclipse Adoptium), **Spring Boot `4.2.1`**, Maven Wrapper, JUnit 5, Mockito, AssertJ, MockMvc, JaCoCo `0.8.12`, H2 (Test/CI), PostgreSQL 16 (Docker Compose) |

---

> **Transparency & Academic Honesty Notice (`ORG-04`):**  
> All release tags, commit SHAs, CI artifact digests, and rollback logs below are verified directly against `origin/main` (`3073238` Day 8 baseline; `v1.0.0` `b988612`) and archived repository evidence. Controlled exercises (CI Failure `#153`/`#154` and `v0.2.0` worktree image build) are explicitly labeled as such. AI assistance is transparently logged in [`docs/ai-usage-log.md`](../ai-usage-log.md).

---

## 4. Architecture, Justified Trade-Offs & Repository / CI Governance

### 4.1 Git Collaboration & Code Review Summary (`ORG-01`)

#### Branching Strategy & 100% Merge Commit ONLY Policy
All development on `study-room-reservation` followed a strict trunk-based feature-branch workflow anchored on a protected `main` branch. Direct commits to `main` were disabled; every code, test, infrastructure, and documentation change was developed on a short-lived, Jira-linked branch (`feat/RES-<id>-*` or `chore/RES-<id>-*`) and integrated exclusively via Pull Requests. Branch protection rules enforced two mandatory merge gates on every PR: (1) a passing GitHub Actions CI run (`build-and-test`, including the JaCoCo `>= 80%` coverage gate) and (2) at least one substantive peer review approval from a teammate who did not author the branch.

Squash merging and rebase merging were intentionally disabled at the repository level so that **100% of Pull Requests (`37/37` up to `v1.0.0` Code Freeze; `39/39` as of the Day 8 post-freeze baseline `3073238`)** were integrated using **Merge Commit ONLY**. Preserving full commit topology on `main` directly supports Test-Driven Development auditability (`ORG-01`, [`docs/tdd-evidence.md`](../tdd-evidence.md)): every individual **Red**, **Green**, and **Refactor** commit across all six TDD cycles (`TDD-1`–`TDD-6`) remains permanently verifiable by its 40-character SHA without synthetic log reconstruction.

#### Substantive Peer Review Highlights & Workflow Evolution
Peer reviews functioned as an active defect-prevention gate rather than superficial sign-offs:
- **Security & Concurrency Hardening (`PR #20` / `RES-18`):** Review and integration testing surfaced `DEF-02` (leaking internal `java.lang.Boolean` Jackson types in `400` responses) and aligned `AdminService.updateRoomStatus` with `PESSIMISTIC_WRITE` (`findByIdForUpdate`) locking.
- **Documentation & Traceability Precision (`PR #36` & `PR #38` / `RES-26`):** Cross-checks verified all 40-character Red/Green/Refactor SHAs across `TDD-1`–`TDD-6`, flagged an exception-handler count discrepancy in `docs/unresolved-limitations.md`, and coordinated keeping `RES-26` open until the final `v1.0.0` tag SHA was synchronized.
- **Independent Setup Verification (`PR #37` / `RES-24` & `PR #39` / `RES-25`):** Executing `docs/SETUP.md` on a clean Windows 11 machine surfaced five concrete platform friction points (`F-01`–`F-05`), all resolved in `PR #37` and independently re-verified on `v1.0.0` (`b988612`).
- **Kanban Workflow Iterations (`docs/kanban-policies.md`):** Process Improvement #1 (`v1.1`, Day 4 → Day 6) introduced the Pre-PR Readiness Checklist (`.\mvnw.cmd clean verify` + `ORG-06`), achieving `0` rework rounds across `PR #20`–`#30` and keeping max active Cycle Time `<= 1.0 day`. Process Improvement #2 (`v1.2`, Day 7 → Day 8) enforced single-PR bundling and a `13:00` review cutover, enabling all Day 8 freeze and evidence PRs (`PR #36`–`#39`) to merge before `13:00`.

#### Table 4.1 — Git Collaboration Metrics, Commit Distribution & Release Milestones (Day 8 Baseline `3073238`)

| Metric / Policy | Verified Result | Evidence / Reference |
| :--- | :--- | :--- |
| **Branching Model** | Protected `main` + short-lived `feat/RES-*` / `chore/RES-*` | GitHub branch protection (`ORG-01`) |
| **Merge Strategy** | **100% Merge Commit ONLY** (Squash/Rebase disabled) | `37/37` PRs at `v1.0.0` (`39/39` as of Day 8 `3073238`) |
| **Peer Review Gate** | `>= 1` substantive approval + green CI required | GitHub PR history (`PR #1`–`PR #39`) |
| **TDD History Integrity** | All `6` Red → Green → Refactor cycles preserved verbatim | [`docs/tdd-evidence.md`](../tdd-evidence.md), `docs/evidence/tdd/` |
| **Workflow Improvements** | `0` rework rounds (`PR #20`–`#30`); pre-`13:00` Day 8 merges | [`docs/kanban-policies.md`](../kanban-policies.md) (`v1.1`, `v1.2`) |

| Contributor | Git Author Name | Non-Merge Commits (`main`, Day 8 `3073238`) | Share |
| :--- | :--- | :---: | :---: |
| **Emir Karaduman** | `Emir Karaduman` | `25` | `37.3%` |
| **Muhammet Topcu** | `mantuhotep` | `23` | `34.3%` |
| **Abdul Samet Küçük** | `61XeNoN` | `19` | `28.4%` |
| **Total** | — | **`67`** | **`100.0%`** |

| Release Tag | Date | Milestone Scope | Target Commit SHA (40-char) |
| :--- | :---: | :--- | :--- |
| **`v0.1.0`** | 2026-12-24 | MVP baseline (`RES-1`–`RES-10`, `TDD-1`–`TDD-5`, `SRS v1.0`) | `214f903ea5de5d41d4aaf26a47b37b19680909d6` |
| **`v0.2.0`** | 2026-12-26 | `IT #1–#3`, `DEF-01`–`DEF-03`, `CR-01`/`CR-02` (`TDD-6`), `NFR-01`–`04`, JaCoCo `>= 80%` | `9790ab6a9223979eb43ce72cd320c11781fb5def` |
| **`v1.0.0`** | 2026-12-28 | **Code Freeze** (Docker/PostgreSQL, refined `SETUP.md`, CI failure & fault-injection proofs, `v0.2.0` Rollback Demo, `tdd-evidence.md`) | `b98861295ab468c1f53fcd090e2a819d61f8573e` *(tag object: `8530e10ba048768d9c6bc24ada266a60e1fb96e8`)* |

---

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

#### Table 4.2 — Package & Layer Responsibilities (`v1.0.0`)

| Layer / Package | Key Components (`v1.0.0`) | Primary Responsibilities |
| :--- | :--- | :--- |
| **API / Controller & DTO** (`controller`, `dto`) | `RoomController`, `ReservationController`, `ReservationCancellationController`, `AdminController`, Request/Response DTOs | HTTP routing, JSON serialization, `@Valid` payload validation, header extraction (`X-User-Id`, `X-User-Role`), and deterministic HTTP status codes (`200`, `201`). |
| **Business / Service** (`service`) | `RoomService`, `ReservationService`, `ReservationCancellationService`, `AdminService`, `ReservationTimeValidator`, `ReservationOverlapValidator` | `@Transactional` boundaries, role/ownership authorization (`OQ-05`), campus hours & duration validation (`SYS-01`, `SYS-02`), concurrency serialization (`SYS-04`), overlap checks (`SYS-06`), `CR-01` lab approval workflow, and `CR-02` 15-minute student cancellation cutoff. |
| **Persistence / Repository** (`repository`) | `RoomRepository`, `ReservationRepository` | Spring Data JPA queries, `JpaSpecificationExecutor` dynamic admin filtering (`SYS-08`), JPQL overlap/availability queries, and row-level `PESSIMISTIC_WRITE` locks (`findByIdForUpdate`). |
| **Domain Model** (`domain`) | `Room`, `Reservation`, `RoomType`, `ReservationStatus`, `UserRole` | Core JPA entities, `VARCHAR(32)` string-mapped enums (`PENDING_APPROVAL`, `CONFIRMED`, `CANCELLED`, `COMPLETED`, `REJECTED`), constraints, and audit timestamps (`createdAt`). |
| **Cross-Cutting** (`exception`, `config`) | `GlobalExceptionHandler`, `ApiError`, custom domain exceptions, `ClockConfig` | Sanitized exception-to-HTTP mapping (`400`/`403`/`404`/`409`) with zero stack-trace or internal class leaks (`NFR-04`, `DEF-02`); injectable `java.time.Clock` (`Europe/Istanbul`) for deterministic testing (`OQ-06`, `CR-02`). |

---

### 4.3 Justified Architectural Trade-Offs

1. **Trade-Off #1 — Layered Monolithic REST API vs. Microservices / Hexagonal Architecture**
   - **Decision:** Deploy a single Spring Boot layered monolith (`Controller → Service → Repository`) with focused validator components (`ReservationTimeValidator`, `ReservationOverlapValidator`).
   - **Alternatives Considered:** Separate `Room` and `Reservation` microservices, or strict Hexagonal (Ports & Adapters) architecture.
   - **Rationale:** The domain is cohesive and delivered by a 3-developer team under an 8-day implementation schedule. A layered monolith keeps cross-entity ACID transactions (`Room` + `Reservation`), local debugging, and CI execution simple while isolating core rules into unit-testable validators (`100.00%` line coverage in `com.campus.reservation.service`).
   - **Accepted Consequences & Mitigation:** All endpoints scale as a single JVM process sharing one schema. Decomposing validation logic into single-responsibility beans prevented "god service" bloat across `CR-01` and `CR-02`.

2. **Trade-Off #2 — Pessimistic Database Locking (`PESSIMISTIC_WRITE`) vs. Optimistic Locking (`@Version`) or JVM `synchronized`**
   - **Decision:** Acquire a row-level `@Lock(LockModeType.PESSIMISTIC_WRITE)` (`SELECT ... FOR UPDATE`) inside `@Transactional` on the target `Room` row before overlap validation (`SYS-04`, `NFR-02`) and on the `Reservation` row during concurrent cancellation (`DEF-03`) and room-status updates (`RES-18`).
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

---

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

#### Table 4.3 — Toolchain Integration Matrix

| Pipeline Stage | Tool | Trigger / Input | Automated / Policy Gate | Outputs & Verifiable Artifacts |
| :--- | :--- | :--- | :--- | :--- |
| **1. Work Planning & Flow** | **Jira Kanban** | Requirements (`SRS.md`) & Change Requests (`CR-01`/`CR-02`) | Explicit WIP limits (`Ready [3]`, `In Progress [3]`, `Review [2]`), Pre-PR Checklist (`v1.1`), single-PR bundling (`v1.2`), DoD | Tracked `RES-1`–`RES-30` cards, Day 4/6/7/8 CSV exports & flow metrics (`docs/evidence/kanban/`) |
| **2. Source Control & Review** | **GitHub (`main` + PRs)** | Short-lived branch (`feat/RES-<id>-*`, `chore/RES-<id>-*`) linked to Jira key | Branch protection on `main`: `>= 1` peer approval, green `build-and-test` check, **100% Merge Commit ONLY** (Squash/Rebase disabled) | `39` auditable Day 8 PR merge commits, `67` non-merge commits, intact `TDD-1`–`TDD-6` SHAs, annotated tags (`v0.1.0`, `v0.2.0`, `v1.0.0`) |
| **3. Continuous Integration** | **GitHub Actions** (`.github/workflows/ci.yml`) | `push` (`main`, `feat/**`, `fix/**`, `chore/**`) & `pull_request` (`main`) | `build-and-test` (`ubuntu-latest`, Temurin JDK 21, `./mvnw -B clean verify`, JaCoCo `>= 80%` line gate); `package-release` gated by `needs: build-and-test` & `if: success()` | `junit-test-reports-<run>` & `jacoco-coverage-<run>` uploaded `if: always()`; `reservation-app-<sha>` JAR uploaded on green runs only; proven via `#153` → `#154` |
| **4. Reproducible Delivery & Operations** | **Docker & Docker Compose** | `Dockerfile` (multi-stage JDK/JRE 21 Alpine), `docker-compose.yml`, `.env` (gitignored) | PostgreSQL 16 `pg_isready` healthcheck before `app` start; `/actuator/health` liveness/readiness probe (`NFR-03`); `APP_IMAGE` override for rollback | One-command startup (`10.31 s` author / `15.14 s` independent reset), `12` idempotently seeded rooms, `v0.2.0` ↔ `v1.0.0-rc` rollback proof (`0` data loss) |

---

## 6.4.3 Controlled CI Failure & Recovery Gate Proof (`RES-21`)
*(Note for Day 10 Merge: Follows Abdul Samet Küçük's §6.4.1 Defect Log and §6.4.2 Controlled Fault Injection inside §6.4.)*

### Automated Quality Gate Design (`.github/workflows/ci.yml`)
Every push to `main`, `feat/**`, `fix/**`, and `chore/**` as well as every Pull Request targeting `main` triggers a two-job GitHub Actions workflow (`CI Pipeline`) on `ubuntu-latest` with Temurin JDK 21 and Maven caching:
1. **`build-and-test`:** Executes `./mvnw -B clean verify`, running all `127` JUnit 5 tests across `20` classes and enforcing the unfiltered JaCoCo `0.8.12` bundle line-coverage check (`>= 80%` per `ORG-03`). Both `junit-test-reports-<run>` and `jacoco-coverage-<run>` upload with `if: always()` so diagnostic evidence is preserved even on failing runs.
2. **`package-release`:** Explicitly gated by `needs: build-and-test` and `if: success()`. Only when compilation, tests, and coverage pass does the pipeline package and upload the versioned JAR artifact (`reservation-app-<sha>`).

### Controlled CI Failure (`#153`) & Green Recovery (`#154`) Evidence
Earlier failed runs in repository history (`#13`, `#47`, `#92`) exited within `12–16 s` before producing test/coverage artifacts. To prove the complete failure-to-recovery quality gate cleanly while keeping `main` green, a **Controlled CI Failure Exercise** (`ORG-04`) was executed on branch `chore/RES-21-ci-failure-evidence` (PR #34, `09a3374`, [`docs/evidence/ci/ci-failure-evidence.md`](../evidence/ci/ci-failure-evidence.md)):
- **Injected Fault (`b9a867e`, Run `#153`):** Reduced `MAX_DURATION` (`SYS-02`) in `ReservationTimeValidator.java` from `120` to `90` minutes. `build-and-test` failed (`exit code 1`, `38 s`), catching two boundary failures in `ReservationTimeValidatorTest` (`shouldAcceptOpeningBoundaryMaxDuration` line `125` and `shouldAcceptClosingBoundaryMaxDuration` line `134`). `package-release` was automatically **skipped**, while `junit-test-reports-153` (`95.8 KB`) still uploaded for diagnostics.
- **Clean Recovery (`89a86b9`, Run `#154`):** Reverted `b9a867e` (`0` net diff to `src/`). Run `#154` passed `127/127` tests, passed the JaCoCo `>= 80%` gate across `32` compiled classes (`92.00%` bundle / `100.00%` `service/`), executed `package-release`, and published all `3` artifacts with verified SHA-256 digests.

#### Table 6.5 — Controlled CI Failure (`#153`) vs. Green Recovery (`#154`) Comparison

| Dimension | Failure Run (`#153` — `b9a867e`) | Green Recovery Run (`#154` — `89a86b9`) |
| :--- | :--- | :--- |
| **Overall Workflow Status** | **Failure** (`46 s` total) | **Success** (`1 m 21 s` total) |
| **`build-and-test` Job** | **Failed** (`38 s`, exit code `1`) | **Succeeded** (`37 s`, Maven `23.846 s`) |
| **`package-release` Job** | **Skipped** (`needs: build-and-test`, `if: success()`) | **Succeeded** (`23 s`) |
| **JUnit Suite Result** | `127` run, **`2` failures**, `0` errors | **`127/127` passed**, `0` failures, `0` errors |
| **JaCoCo Gate (`>= 80%`)** | Halted before check (failed at `surefire:test`) | **Passed** (`32` classes; `92.00%` bundle / `100.00%` `service/`) |
| **Uploaded Artifacts** | `1` (`junit-test-reports-153`, `95.8 KB`) | `3` (`junit-test-reports-154` `95.2 KB`, `jacoco-coverage-154` `314 KB`, `reservation-app-89a86b9...` `50.1 MB`) |

*(Archived screenshots for Day 10 PDF/DOCX embedding: `docs/evidence/ci/ci-failure-summary.png`, `ci-failure-log.png`, `ci-recovery-summary.png`, `ci-recovery-log.png`.)*

---

## 7. Build, Deployment, Operational Health & Rollback (`§7.1–§7.3`)
*(Note for Day 10 Merge: Precedes Abdul Samet Küçük's §7.4 Independent Setup Attempt & Post-Fix Re-Verification.)*

### 7.1 Reproducible Docker Packaging & PostgreSQL 16 Stack (`RES-21`, `RES-24`)
The runtime environment is packaged via a multi-stage `Dockerfile` (`eclipse-temurin:21-jdk-alpine` builder → non-root `eclipse-temurin:21-jre-alpine` runtime) and `docker-compose.yml` orchestrating two services: `study-room-postgres` (`postgres:16-alpine` with `pg_isready` healthcheck and persistent `postgres_data` volume) and `study-room-app` (`docker` Spring profile). Secrets are excluded from Git (`.env` is gitignored; `.env.example` holds placeholder defaults per `ORG-04`). On startup, `src/main/resources/db/seed-postgres.sql` idempotently seeds `12` synthetic rooms (`10` active, `2` inactive).

Author verification (`RES-21`, PR #33) recorded a **`10.31 s`** cold startup (`<= 20 s` `NFR-03` threshold; JVM `5.13 s`, health `17.3 ms`) and resolved a PostgreSQL-only `SQLState 42P18` untyped-`NULL` error on `GET /api/admin/reservations` by migrating dynamic filtering to Spring Data `JpaSpecificationExecutor`. Following Abdul Samet Küçük's clean Windows 11 setup attempt (`RES-25`), all five platform friction points (`F-01`–`F-05`: WSL 2/Docker Desktop prerequisites, PowerShell 5.1 `curl.exe` & `;` reset syntax, `<FUTURE_YYYY-MM-DD>` placeholders, and first-build timing clarity) were resolved in [`docs/SETUP.md`](../SETUP.md) (`RES-24`, PR #37, `b988612`) and independently re-verified on `v1.0.0` (see **§7.4**).

### 7.2 Operational Health (`/actuator/health`) & Sanitized Error Logging (`NFR-03`, `NFR-04`)
- **Actuator Health Probes (`NFR-03`):** Spring Boot Actuator exposes `/actuator/health` with liveness and readiness groups (`{"groups":["liveness","readiness"],"status":"UP"}`) used by both Docker's `HEALTHCHECK` and external smoke scripts. Measured latencies stayed well below the `<= 100 ms` target (`4.82 ms` H2 CI p95; `17.3 ms` author PG16; `63.0 ms` initial / `30.0 ms` post-fix on the independent Windows 11 host), while `/actuator/env` remains unexposed (`404`). Standard Spring Boot and HikariCP startup logs confirm the active `PostgreSQL JDBC Driver`, `PostgreSQLDialect`, and JVM startup time (`7.285 s` on the independent host).
- **Centralized Sanitized Error Responses (`NFR-04`, `DEF-01`, `DEF-02`):** All REST error responses flow through `GlobalExceptionHandler` returning a consistent `ApiError` JSON payload (`timestamp`, `status`, `error`, `message`, `path`) with deterministic HTTP status mapping (`400`, `403`, `404`, `409`). Closing `DEF-01` (`X-User-Id > 64` chars `500` → `400`) and `DEF-02` (eliminating `java.lang.Boolean` Jackson leaks) established permanent regression assertions across integration/acceptance tests, yielding **`15/15` unauthorized `403` rejections** and **`0` stack-trace or internal class leaks**.

### 7.3 Release Rollback & Database Schema Compatibility (`RES-24`)
To verify safe operational recovery without wiping persistent data, `docker-compose.yml` was parameterized with `image: ${APP_IMAGE:-study-room-reservation:latest}`. A three-phase rollback and roll-forward demonstration was executed on `2026-12-28` ([`docs/evidence/rollback-demo-report.md`](../evidence/rollback-demo-report.md)) between **`v1.0.0-rc`** (`0359cd5`, ImageID `99de7d767347`) and **`v0.2.0`** (`9790ab6`, ImageID `064bcd6a92aa`). Because `v0.2.0` (Day 6) predated Day 7 containerization, its image was transparently built from an isolated `git worktree` at tag `v0.2.0` using only the container packaging files—leaving `v0.2.0` Java source code untouched (`ORG-04`).

#### Table 7.1 — Three-Phase Rollback & Roll-Forward Verification (`v1.0.0-rc` ↔ `v0.2.0`)

| Phase | Active Container Image (`ImageID`) | `/actuator/health` | `postgres_data` Volume | Data & Functional Verification |
| :--- | :--- | :---: | :--- | :--- |
| **1. Initial (`v1.0.0-rc`)** | `study-room-reservation:v1.0.0-rc` (`99de7d767347`) | `200 OK` (`UP`) | Freshly seeded (`12` rooms) | Created Reservation `#1` (`10:00–11:00`, `201 Created`); `GET /api/admin/reservations` returned `[#1]`. |
| **2. Rollback (`v0.2.0`)** | `study-room-reservation:v0.2.0` (`064bcd6a92aa`) | `200 OK` (`UP`) | **Preserved** (`postgres` stayed continuously `Up`) | Verified Reservation `#1` intact in PostgreSQL; created adjacent Reservation `#2` (`11:00–12:00`, `201 Created`). |
| **3. Roll-Forward (`v1.0.0-rc`)** | `study-room-reservation:v1.0.0-rc` (`99de7d767347`) | `200 OK` (`UP`) | **Preserved** (`postgres` stayed continuously `Up`) | `GET /api/admin/reservations` returned **both `#1` and `#2`** (`200 OK`); `0` data loss confirmed via SQL. |

**Schema & Migration Compatibility (`UL-05`):** Both `v0.2.0` and `v1.0.0` share identical `rooms` and `reservations` schemas (`VARCHAR(32)` string-mapped `ReservationStatus` enum, identical constraints) managed via Hibernate `ddl-auto=update`, and `seed-postgres.sql` uses `ON CONFLICT DO NOTHING` for idempotent restarts. Rolling back to `v0.2.0` preserves all core booking, availability, cancellation, and persisted data, while rolling forward to `v1.0.0` restores the `RES-21` `JpaSpecificationExecutor` fix (`SQLState 42P18`). As documented in `UL-05`, introducing versioned **Flyway** migrations is the recommended prerequisite before any future schema-breaking release (`v1.1.0`).

---

## 9.1 Individual Contribution & `TDD-1` / `TDD-2` Narrative (Emir Karaduman)

### 9.1.1 Individual Ownership Summary
Across Days 1–8 (`25/67` non-merge commits on `main`, `37.3%`; **`9/9`** assigned top-level Jira cards completed by Day 8 freeze), responsibilities focused on backend foundation, concurrency control, non-functional verification, CI/Docker infrastructure, and release management:

| Jira Key(s) | Scope & Delivered Artifacts | Milestone |
| :--- | :--- | :---: |
| **`RES-1`** | Spring Boot/Maven skeleton, GitHub Actions CI pipeline (`.github/workflows/ci.yml`), initial `docs/api-contract.md`, branch protection setup. | `v0.1.0` |
| **`RES-4` (part)** | Authored `SYS-01`–`SYS-04`, `NFR-01`–`NFR-04` (§9), Sequence Diagram #2 (§8.1.4), and Architecture & 4 Trade-Offs (§8.2, PR #12 `c6dfdf4`). | `v0.1.0` |
| **`RES-5`** | Core domain entities/enums (`Room`, `Reservation`, `RoomType`, `ReservationStatus`, `UserRole`), JPA repositories, custom domain exceptions & `GlobalExceptionHandler`. | `v0.1.0` |
| **`RES-6`** | **`TDD-1`** (`SYS-01`, `SYS-02`, `OQ-06`) and `POST /api/reservations` booking workflow (PR #9 `8adc0e0`, PR #15). | `v0.1.0` |
| **`RES-9`** | **`TDD-2`** (`SYS-03`, `SYS-04`, `NFR-02`) row-level `PESSIMISTIC_WRITE` concurrency control and annotated release tag **`v0.1.0`** (`214f903`, PR #17). | `v0.1.0` |
| **`RES-17`, `RES-29`** | Integration Test #1 (DB persistence + 10-thread concurrency burst: `1×201`, `9×409`), logged & fixed **`DEF-01`** (`X-User-Id > 64` chars `500` → `400`, commit `69a37d2`, PR #25 `6143959`), CR impact review. | `v0.2.0` |
| **`RES-15`** | Objective verification of `NFR-01`–`NFR-04`, JaCoCo `>= 80%` enforcement, and annotated release tag **`v0.2.0`** (`9790ab6`, PR #30). | `v0.2.0` |
| **`RES-21`** | Multi-stage `Dockerfile`, `docker-compose.yml` (PostgreSQL 16 + seed SQL), `.env.example`, `docs/SETUP.md`, PostgreSQL `JpaSpecificationExecutor` fix (PR #33), Controlled CI Failure `#153`/`#154` (PR #34). | `v1.0.0` |
| **`RES-24`** | Resolved `5/5` independent setup friction points (`F-01`–`F-05`) in `docs/SETUP.md`, executed `v0.2.0` ↔ `v1.0.0-rc` Rollback Demo, and pushed **`v1.0.0`** Code Freeze tag (`b988612`, PR #37). | `v1.0.0` |

### 9.1.2 Attributable TDD Narrative — `TDD-1` (`RES-6`) & `TDD-2` (`RES-9`)
Both cycles followed strict test-first discipline with every Red, Green, and Refactor commit preserved verbatim on `main` via Merge Commit ONLY ([`docs/tdd-evidence.md`](../tdd-evidence.md)):

1. **`TDD-1` — Opening Hours (`08:00–20:00`), Past-Time Guard (`OQ-06`) & Duration Bounds (`30–120` min) (`RES-6`, PR #9 `8adc0e0`, `v0.1.0`):**
   - **Red (`59f76e6d97338bacd51730d716e76e9025131f9c`, [`tdd1-red.txt`](../evidence/tdd/tdd1-red.txt)):** Authored `ReservationTimeValidatorTest` with `14` deterministic unit tests backed by an injectable fixed `java.time.Clock` (`Europe/Istanbul`), covering opening/closing boundaries (`07:59`, `08:00`, `20:00`, `20:01`), cross-day spans, duration bounds (`29`/`30`/`120`/`121` min, zero/negative), null timestamps, and past `startTime` rejection. Running `.\mvnw.cmd test` failed as expected before production validation existed.
   - **Green (`da1883242450e0cf7d74d9e0301574ebe4b5205d`, [`tdd1-green.txt`](../evidence/tdd/tdd1-green.txt)):** Implemented minimal `ReservationTimeValidator` rules enforcing campus hours, `Clock`-based future-time checks, and `30–120` minute duration bounds, turning the suite green.
   - **Refactor (`b3568e2ac80b9d72c73697cd8dd1983457f0789f` + `f89d1491fe4c15b2de009c7459b9df392ba479b2`):** Extracted cohesive private validation helpers inside `ReservationTimeValidator` and aligned test comments strictly to English (`ORG-06`) with zero behavioral regression.

2. **`TDD-2` — Concurrency Control for Simultaneous Bookings (`RES-9`, PR #17 `214f903`, `v0.1.0`):**
   - **Red (`d902da214a2eeec255eb74cdd7c06fedb169ab39`, [`tdd2-red.txt`](../evidence/tdd/tdd2-red.txt)):** Wrote `ReservationConcurrencyIntegrationTest` (`@SpringBootTest`, `ExecutorService` + `CountDownLatch`) firing `10` repeated rounds of two synchronized competing threads booking the exact same room and overlapping time slot. Without row locking, the test reproduced the genuine double-booking race condition (`BUILD FAILURE`).
   - **Green (`8fa559b3c75cfe9ed34eb6ca300b76064dbeb7b2`, [`tdd2-green.txt`](../evidence/tdd/tdd2-green.txt)):** Added `@Lock(LockModeType.PESSIMISTIC_WRITE)` (`RoomRepository.findByIdForUpdate`) inside `@Transactional` in `ReservationService`, serializing concurrent bookings per room so exactly one thread succeeds (`201 Created`) and the competing thread receives `409 Conflict` across every round.
   - **Refactor (`0fda38717af6c7a57b88feb4838eb0bbd4f0c1a5`, [`tdd2-refactor.txt`](../evidence/tdd/tdd2-refactor.txt)):** Extracted room-locking logic into a dedicated helper and verified the complete suite remained green, establishing the locking pattern later extended to `NFR-02` 10-thread stress verification (`RES-17`) and `DEF-03` cancellation locking.
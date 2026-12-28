# Unresolved Limitations & Deferred Scope Register

| Field | Value |
| :--- | :--- |
| **Document Version** | `v1.0.1` (Day 8 — Synced with `v1.0.0` Code Freeze) |
| **Work Item** | `RES-26` (`Compile unified docs/tdd-evidence.md (TDD-1..6), Unresolved Limitations, and sync docs to v1.0.0`) |
| **Base Commit SHA (`main`)** | `b98861295ab468c1f53fcd090e2a819d61f8573e` (`v1.0.0` Code Freeze — Merge PR #37) |
| **Maintainer** | Muhammet Topcu |
| **Transparency Policy** | `ORG-04` / Course Guide §11 & §15 — honest disclosure of current constraints, practical effects, and deferred items |

---

> **Transparency Notice (`ORG-04`):**  
> This register records known technical, operational, verification, and scope limitations honestly rather than overstating readiness. Claims about reliability, performance, or security apply strictly within the verified environments documented in [`docs/traceability-matrix.md`](./traceability-matrix.md), [`docs/evidence/nfr/nfr-summary.md`](./evidence/nfr/nfr-summary.md), and [`docs/SETUP.md`](./SETUP.md).

---

## 1. Summary Register (`UL-01`–`UL-08`)

| ID | Category | Limitation Summary | Severity / Risk | Practical Effect | Mitigation / Future Path |
| :---: | :--- | :--- | :---: | :--- | :--- |
| **`UL-01`** | Security / Auth | Simulated HTTP header auth (`X-User-Id` / `X-User-Role`) instead of real SSO/JWT/passwords (`A-02`) | Medium *(Known MVP boundary)* | Any caller can supply `X-User-Role: ADMIN` or another student's `X-User-Id`; unsuitable for public internet exposure | Acceptable for local university course MVP; replace with Spring Security + OAuth2/OIDC or campus SSO/LDAP before any real deployment |
| **`UL-02`** | Product Surface | REST API-only delivery (no browser frontend UI) | Low *(By design)* | End users interact via HTTP clients (`curl`, Postman, Swagger/API consumers) rather than a graphical portal | Documented in [`docs/user-guide.md`](./user-guide.md) & [`docs/SETUP.md`](./SETUP.md); API-level acceptance tests (`AT #1–#3`) satisfy Course Guide §7 |
| **`UL-03`** | Domain Lifecycle | No scheduled background job transitioning past `CONFIRMED` bookings to `COMPLETED` | Low | Historical reservations remain `CONFIRMED` in the database after `endTime` passes unless manually updated | Does not block future bookings (overlap checks compare timestamps); add a `@Scheduled` completion sweep post-`v1.0.0` |
| **`UL-04`** | Verification Scope | Full `NFR-01` (1,000-row 20-thread latency) & `NFR-02` (10-thread race) benchmarks executed on H2 in CI rather than multi-node PostgreSQL | Low–Medium | H2 confirms algorithmic and JPA lock semantics, while PostgreSQL 16 Docker verification covers cold start (`10.31s <= 20s`), `/actuator/health` (`17.3 ms`), CRUD, and nullable filters (`SETUP.md` §6) | Add a repeatable PostgreSQL load/concurrency profile (e.g., Testcontainers or k6/JMeter against Compose) for production capacity sizing |
| **`UL-05`** | Operations / DB | Schema managed by Hibernate `ddl-auto=update` instead of versioned migrations (Flyway/Liquibase) | Medium | Rolling back an application image does **not** automatically revert schema changes if future versions alter columns or enums | Safe between `v0.1.0` and `v0.2.0`/`v1.0.0` (`Reservation.status` is `VARCHAR(32)` string enum); introduce Flyway migrations before incompatible schema changes (`RES-24` rollback note) |
| **`UL-06`** | Functional Scope | Single-day, single-timezone (`Europe/Istanbul`, `A-01`) & deferred features | Low *(Explicitly deferred)* | Overnight bookings crossing midnight, recurring weekly bookings, external calendar sync, email/SMS reminders, room CRUD (`POST`/`DELETE /rooms`), booking quotas, and waitlists are not implemented | Explicitly out of MVP boundary (`docs/proposal.md`, `E2-CAND-01`, `REV-05`); add incrementally after client prioritization |
| **`UL-07`** | Test Coverage | `30` non-business lines remain uncovered in unfiltered `32`-class JaCoCo bundle | Low | Unused JPA setters (`Room`, `Reservation`), defensive `@PrePersist` branches, `ReservationApplication.main`, and secondary error handlers are unexecuted (`92.00%` bundle / `100.00%` core `service/` line coverage) | Core business rules have `100.00%` line and `97.83%` branch coverage; zero exclusions configured (`docs/evidence/jacoco-coverage-report.md`) |
| **`UL-08`** | Schedule / Packaging | Remaining post-`v1.0.0` submission-prep artifacts pending | Informational *(In progress)* | `v1.0.0` Code Freeze (`b988612`), Rollback Demo, and core doc SHA sync are complete; `RES-25` (Independent Setup Attempt, Client Acceptance, frozen Jira export PR), `RES-16`, `docs/ai-usage-log.md`, Final Report, and Evidence Index remain in progress | Tracked under `RES-25`, `RES-16`, and Day 9–12 Final Report / Evidence Index assembly |

---

## 2. Detailed Notes on Key Operational Limitations

### 2.1 Security Boundary (`UL-01`)
Header-based simulated identity (`X-User-Id`, `X-User-Role`) enforces role separation (`403 Forbidden` for missing/blank headers and unauthorized roles/owners), `<= 64`-character user ID bounds (`DEF-01`), and sanitized error payloads (`DEF-02`, `NFR-04`), proving authorization **logic** end-to-end. However, because headers are self-asserted with no cryptographic token or login flow, the API must be run strictly in trusted local or isolated evaluation environments.

### 2.2 Database Compatibility & Rollback (`UL-05`)
In `v0.1.0` → `v0.2.0` → `v1.0.0`, no destructive table alterations occurred (`PENDING_APPROVAL` and `REJECTED` fit inside the existing `VARCHAR(32)` `status` column), so image rollback preserves existing tables safely. However, relying on `spring.jpa.hibernate.ddl-auto=update` without Flyway/Liquibase means future breaking schema changes would require explicit forward/backward migration scripts and database backups prior to rollback.

### 2.3 Verification Environment Parity (`UL-04`)
Automated CI runs `./mvnw -B clean verify` against H2 in-memory (`127/127` passing, `NFR-01` GET p95 `33.65 ms` / POST p95 `20.88 ms`, `NFR-02` `1×201` + `9×409` under 10 threads, `NFR-03` `/actuator/health` p95 `4.82 ms`, `NFR-04` `15/15` `403`). During Day 7 (`RES-21`), running against real **PostgreSQL 16** inside Docker Compose immediately caught a JPQL nullable-parameter typing issue, which was fixed using `JpaSpecificationExecutor` (`ReservationRepository.java`, PR #33 `fc2b5bc`) and achieved `100%` JaCoCo coverage (`12/12` lines, `8/8` branches). Running full concurrency load tests directly against PostgreSQL 16 remains a recommended post-course hardening step.

### 2.4 Coverage & Residual Gaps (`UL-07`)
As of `0359cd5` (`.\mvnw.cmd clean verify`, `32` compiled production classes, zero `<excludes>`):
- **Overall `BUNDLE`:** **`92.00%` lines** (`345 / 375`, `30` missed), **`92.73%` branches** (`102 / 110`, `8` missed), **`92.77%` instructions** (`1,501 / 1,618`), **`88.37%` methods** (`114 / 129`).
- **Core `com.campus.reservation.service` (`8` classes):** **`100.00%` lines** (`184 / 184`), **`97.83%` branches** (`90 / 92`, `2` missed defensive null/blank header sub-branches).
- **Repository (`ReservationRepository`, `1` default method class):** **`100.00%` lines** (`12 / 12`), **`100.00%` branches** (`8 / 8`).

No assertion-free tests were added to chase `100%` on `ReservationApplication.main` or unused entity setters (`Room`, `Reservation`). Two secondary handlers in `GlobalExceptionHandler` (`MethodArgumentNotValidException`, `MissingServletRequestParameterException`, `IllegalArgumentException`, and the unexpected `500` catch-all) remain untested because normal endpoints use custom domain exceptions and `@RequestBody`/`@RequestParam` validation mappings.

### 2.5 Minor Document Synchronization Note (`UL-08`)
- `docs/SRS.md` (`v1.1.1`), `docs/traceability-matrix.md` (`v1.4`), `docs/tdd-evidence.md` (`v1.0.1`), and `docs/unresolved-limitations.md` (`v1.0.1`) are synchronized to annotated Code Freeze release tag **`v1.0.0`** (`b98861295ab468c1f53fcd090e2a819d61f8573e`, tag object `8530e10ba048768d9c6bc24ada266a60e1fb96e8`).
- `docs/ai-usage-log.md` (`ORG-04`) is not yet present in `docs/` and is tracked for creation prior to Day 10 Final Report packaging.
- Default H2 `spring-boot:run` starts with an empty `rooms` table; synthetic room seed data (`12` rooms) is loaded automatically only under the `docker` profile (`src/main/resources/db/seed-postgres.sql`).

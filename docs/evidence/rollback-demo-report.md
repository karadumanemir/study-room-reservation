# Release Rollback & Roll-Forward Verification Report (`RES-24`)

| Field | Value |
| :--- | :--- |
| **Work Item** | `RES-24` — Refine `SETUP.md`, execute Rollback Demo (`v0.2.0`), and push `v1.0.0` Code Freeze tag |
| **Execution Timestamp** | `2026-12-28 10:51:44 +03:00` (Day 8) |
| **Owner** | Emir Karaduman |
| **Releases Tested** | `v0.2.0` (`9790ab6`) ↔ `v1.0.0-rc` (`0359cd5`, pre-freeze `main`) |
| **Docker Images** | `study-room-reservation:v0.2.0` (`sha256:064bcd6a92aa...6eb4`) · `study-room-reservation:v1.0.0-rc` (`sha256:99de7d767347...3d4d`) |
| **Raw Execution Log** | [`docs/evidence/rollback-demo-log.txt`](./rollback-demo-log.txt) |

---

## 1. Image Preparation & Transparency Note (`ORG-04`)

Release tag `v0.2.0` (`9790ab6`, Day 6) predated the Day 7 containerization deliverable (`RES-21`: `Dockerfile`, `.dockerignore`, `application-docker.properties`, and `db/seed-postgres.sql`). To test genuine `v0.2.0` application bytecode inside the same PostgreSQL Docker Compose stack without mutating `v0.2.0` Java source code:

1. `study-room-reservation:v1.0.0-rc` was built directly from `main` (`0359cd5`).
2. `study-room-reservation:v0.2.0` was built from an isolated `git worktree` checked out at tag `v0.2.0` (`9790ab6`), copying only the container packaging/profile files (`Dockerfile`, `.dockerignore`, `application-docker.properties`, `src/main/resources/db/`) for build execution and removing the temporary worktree immediately afterward.
3. `docker-compose.yml` was parameterized with `image: ${APP_IMAGE:-study-room-reservation:latest}` so switching versions requires zero edits to compose definitions and preserves the `postgres_data` volume.

---

## 2. Rollback & Roll-Forward Execution Summary

| Phase | Target Image (`ImageID`) | Container Switch | `/actuator/health` | PostgreSQL Volume (`postgres_data`) | Functional & Data Verification |
| :--- | :--- | :--- | :---: | :---: | :--- |
| **Phase 1: Start (`v1.0.0-rc`)** | `study-room-reservation:v1.0.0-rc` (`99de7d767347`) | Clean start (`down -v` + `up -d --no-build`) | **`200 OK` (`UP`)** (attempt 4, `healthy`) | Created fresh & seeded (`12` rooms) | Created Reservation `#1` (`student-rollback-1`, `10:00–11:00`, **`201 Created`**); `GET /api/admin/reservations` returned `[#1]` (**`200 OK`**) |
| **Phase 2: Rollback (`v0.2.0`)** | `study-room-reservation:v0.2.0` (`064bcd6a92aa`) | `APP_IMAGE=...v0.2.0 docker compose up -d --no-build --force-recreate app` | **`200 OK` (`UP`)** (attempt 4, `healthy`) | **Preserved** (`study-room-postgres` stayed continuously `Up` / `healthy`) | SQL verified Reservation `#1` intact; created adjacent Reservation `#2` (`student-rollback-2`, `11:00–12:00`, **`201 Created`**) proving bidirectional DB write compatibility |
| **Phase 3: Roll-Forward (`v1.0.0-rc`)** | `study-room-reservation:v1.0.0-rc` (`99de7d767347`) | `APP_IMAGE=...v1.0.0-rc docker compose up -d --no-build --force-recreate app` | **`200 OK` (`UP`)** (attempt 4, `healthy`) | **Preserved** (`study-room-postgres` stayed continuously `Up` / `healthy`) | `GET /api/admin/reservations` returned **both** `#1` and `#2` (**`200 OK`**); final PostgreSQL query confirmed `2` intact `CONFIRMED` rows (`0` data loss) |

---

## 3. Database Schema & Migration Compatibility Note

- **Schema Parity:** Both `v0.2.0` (`9790ab6`) and `v1.0.0-rc` (`0359cd5`) share the exact same JPA entity model (`rooms` and `reservations` tables, columns, enums, and constraints) managed via `spring.jpa.hibernate.ddl-auto=update`. No destructive DDL changes or breaking schema migrations were introduced between `v0.2.0` and `v1.0.0`.
- **Seed Script Idempotency:** `classpath:db/seed-postgres.sql` runs on startup under the `docker` profile using idempotent inserts (`ON CONFLICT DO NOTHING`), ensuring repeated container recreations across rollbacks never duplicate rooms or alter existing reservations.
- **Known Runtime Difference (`v0.2.0` vs. `v1.0.0-rc`):** `v1.0.0-rc` includes the `RES-21` JPA `Specification` fix in `ReservationRepository` resolving PostgreSQL's untyped null parameter error (`SQLState 42P18`) when calling `GET /api/admin/reservations` with omitted optional filters. Rolling back to `v0.2.0` preserves all core booking, availability, and cancellation flows and all stored data, while rolling forward restores full PostgreSQL nullable-filter support on the admin listing endpoint.

---

## 4. Repeatable Rollback Command Reference

```powershell
# Roll back application container without wiping PostgreSQL volume
$env:APP_IMAGE = "study-room-reservation:v0.2.0"
docker compose up -d --no-build --force-recreate app
curl.exe -i http://localhost:8080/actuator/health

# Roll forward to the newer release image
$env:APP_IMAGE = "study-room-reservation:v1.0.0-rc"
docker compose up -d --no-build --force-recreate app
curl.exe -i http://localhost:8080/actuator/health
```
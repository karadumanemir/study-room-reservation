# Setup & Local Deployment Guide (`RES-21` / `RES-24`)

This guide explains how to run the **Study Room & Laboratory Reservation API** locally with **Docker Compose + PostgreSQL 16** (recommended) or directly with **Maven + H2** for development and automated testing.

---

## 1. Prerequisites

| Mode | Required Tools |
| :--- | :--- |
| **Docker Compose (PostgreSQL 16)** | Docker Desktop (Windows: WSL 2 backend enabled) with Docker Compose v2+ |
| **Local Dev & Test (H2)** | JDK 21 (`eclipse-temurin` or equivalent); Maven Wrapper (`./mvnw` / `.\mvnw.cmd`) is bundled |

### First-Time Windows Setup (WSL 2 & Docker Desktop)

If `docker --version` fails on a fresh Windows 10/11 machine without WSL 2 or Docker Desktop installed:

1. Open **PowerShell as Administrator** and install WSL 2:
   ```powershell
   wsl --install --no-distribution
   ```
2. **Reboot** Windows to finalize the WSL 2 kernel installation.
3. Install **Docker Desktop** via the official installer or `winget`:
   ```powershell
   winget install -e --id Docker.DockerDesktop
   ```
4. Launch **Docker Desktop** and wait until the bottom-left status indicator turns green (**Engine running**).

Verify Docker is running:

```bash
docker --version
docker compose version
docker info --format "{{.ServerVersion}}"
```

---

## 2. Environment Configuration

Copy the template environment file before starting the stack:

- **PowerShell (Windows):**
```powershell
Copy-Item .env.example .env
```

- **Bash (Linux / macOS):**
```bash
cp .env.example .env
```

> **Security Note (`ORG-04`):** `.env` is excluded in `.gitignore` and must never be committed. `.env.example` contains local placeholder defaults only.

| Variable | Default (`.env.example`) | Description |
| :--- | :--- | :--- |
| `POSTGRES_DB` | `reservation_db` | PostgreSQL database name |
| `POSTGRES_USER` | `reservation_user` | PostgreSQL user |
| `POSTGRES_PASSWORD` | `change_me_local_only` | Local-only database password |
| `POSTGRES_PORT` | `5432` | Host port mapped to PostgreSQL |
| `APP_PORT` | `8080` | Host port mapped to Spring Boot API |
| `APP_IMAGE` | `study-room-reservation:latest` | Optional image override for version rollback (`§9`) |
| `SPRING_PROFILES_ACTIVE` | `docker` | Activates `application-docker.properties` |
| `TZ` | `Europe/Istanbul` | Campus timezone for container & JVM |

---

## 3. One-Command Startup (Docker Compose + PostgreSQL)

Build and start both `postgres` (`postgres:16-alpine`) and `app` (`eclipse-temurin:21-jre-alpine`):

```bash
docker compose up --build -d
```

> **First-Build Timing Note:** The very first `docker compose up --build -d` downloads Maven dependencies inside the multi-stage builder image and typically takes **~1.5-2 minutes** depending on network speed. Subsequent restarts (`docker compose up -d`) reuse cached layers and start in **~7-12 seconds**.

Check container health (wait until both services show `(healthy)`):

```bash
docker compose ps
```

Verify the operational health endpoint (`NFR-03`):

- **Bash (Linux / macOS / Git Bash):**
```bash
curl -s http://localhost:8080/actuator/health
# Expected: {"groups":["liveness","readiness"],"status":"UP"}
```

- **Windows PowerShell 5.1:** Use `curl.exe` (not `curl`, which is aliased to `Invoke-WebRequest` in PowerShell 5.1):
```powershell
curl.exe -s http://localhost:8080/actuator/health
```

Inspect application logs if needed:

```bash
docker compose logs -f app
```

---

## 4. Synthetic Seed Data

When the `docker` profile starts, Hibernate creates/updates the schema and Spring SQL initialization runs `src/main/resources/db/seed-postgres.sql` idempotently (`ON CONFLICT (code) DO NOTHING`). No real student or staff data is stored (`ORG-04`).

| Code | Type | Capacity | Active |
| :--- | :--- | :---: | :---: |
| `SR-101` - `SR-102` | `STUDY_ROOM` | 4 | `true` |
| `SR-103` - `SR-104` | `STUDY_ROOM` | 6 | `true` |
| `SR-105` - `SR-106` | `STUDY_ROOM` | 8 | `true` |
| `SR-107` | `STUDY_ROOM` | 10 | `true` |
| `SR-108` | `STUDY_ROOM` | 6 | `false` (Maintenance) |
| `LAB-201` | `LABORATORY` | 20 | `true` |
| `LAB-202` | `LABORATORY` | 18 | `true` |
| `LAB-203` | `LABORATORY` | 24 | `true` |
| `LAB-204` | `LABORATORY` | 16 | `false` (Maintenance) |

---

## 5. API Smoke Test (`curl`)

All protected endpoints use simulated authentication headers (`X-User-Id` and `X-User-Role`: `STUDENT` or `ADMIN`).

> **Future Date Requirement (`OQ-06`):** Replace `<FUTURE_YYYY-MM-DD>` below with a **future date** (e.g., tomorrow's date) inside campus hours (`08:00`-`20:00`, duration `30`-`120` minutes). Submitting a date/time already in the past returns `400 Bad Request` (`"Reservation start time must not be in the past."`).

> **Windows PowerShell 5.1 Tip:** The examples below use Bash syntax (`curl`, `\` line continuations, and single-quoted JSON). On **Windows PowerShell 5.1**, either run them in **Git Bash**, or use **`curl.exe`** on a single line with piped JSON (`--data-binary "@-"`), for example:
> ```powershell
> '{"roomId":1,"startTime":"<FUTURE_YYYY-MM-DD>T10:00:00","endTime":"<FUTURE_YYYY-MM-DD>T11:00:00"}' | curl.exe -s -X POST "http://localhost:8080/api/reservations" -H "Content-Type: application/json" -H "X-User-Id: student-101" -H "X-User-Role: STUDENT" --data-binary "@-"
> ```
> See [`docs/user-guide.md`](./user-guide.md) for additional PowerShell examples.

1. **List all seeded rooms (12 total, 10 active):**
```bash
curl -s http://localhost:8080/api/rooms
```

2. **Check room availability for a future time slot:**
```bash
curl -s "http://localhost:8080/api/rooms/available?date=<FUTURE_YYYY-MM-DD>&start=10:00&end=11:00"
```

3. **Create a study room reservation (`201 Created`, status `CONFIRMED`):**
```bash
curl -s -X POST http://localhost:8080/api/reservations \
  -H "Content-Type: application/json" \
  -H "X-User-Id: student-101" \
  -H "X-User-Role: STUDENT" \
  -d '{"roomId":1,"startTime":"<FUTURE_YYYY-MM-DD>T10:00:00","endTime":"<FUTURE_YYYY-MM-DD>T11:00:00"}'
```

4. **Create a student laboratory reservation (`CR-01`: `201 Created`, status `PENDING_APPROVAL`):**
```bash
curl -s -X POST http://localhost:8080/api/reservations \
  -H "Content-Type: application/json" \
  -H "X-User-Id: student-101" \
  -H "X-User-Role: STUDENT" \
  -d '{"roomId":9,"startTime":"<FUTURE_YYYY-MM-DD>T11:00:00","endTime":"<FUTURE_YYYY-MM-DD>T12:00:00"}'
```

5. **Query reservations as admin (nullable filters verified on PostgreSQL via JPA Specifications):**
```bash
curl -s -H "X-User-Id: admin-01" -H "X-User-Role: ADMIN" \
  "http://localhost:8080/api/admin/reservations"

curl -s -H "X-User-Id: admin-01" -H "X-User-Role: ADMIN" \
  "http://localhost:8080/api/admin/reservations?roomId=9&status=PENDING_APPROVAL&date=<FUTURE_YYYY-MM-DD>"
```

6. **Approve or reject a pending laboratory reservation (`CR-01`):**
```bash
curl -s -X PATCH -H "X-User-Id: admin-01" -H "X-User-Role: ADMIN" \
  "http://localhost:8080/api/admin/reservations/2/approve"
```

7. **Cancel a reservation (student must be >= 15 min before `startTime` per `CR-02`):**
```bash
curl -s -X DELETE -H "X-User-Id: student-101" -H "X-User-Role: STUDENT" \
  "http://localhost:8080/api/reservations/1"
```

8. **Toggle room active status (`REV-01`):**
```bash
curl -s -X PATCH -H "Content-Type: application/json" \
  -H "X-User-Id: admin-01" -H "X-User-Role: ADMIN" \
  -d '{"active":false}' \
  "http://localhost:8080/api/admin/rooms/1/status"
```

---

## 6. Repeatable Database Reset & Shutdown

- **Stop containers (preserve PostgreSQL volume):**
```bash
docker compose down
```

- **Full clean reset (wipe volume, recreate schema, re-seed 12 rooms):**
  - **Bash (Linux / macOS / Git Bash):**
  ```bash
  docker compose down -v && docker compose up -d
  ```
  - **Windows PowerShell 5.1** (`&&` is not supported in PowerShell 5.1; use `;` or two separate commands):
  ```powershell
  docker compose down -v; docker compose up -d
  ```

### Verified Local Benchmarks (`NFR-03`)

> **Measurement Note:** `NFR-03` (`<= 20s` cold startup) measures container startup from `docker compose up -d` until `/actuator/health` returns `200 UP` (excluding `docker compose down -v` teardown time, which varies with host disk I/O).

- **Author benchmark (2026-12-27):** Cold reset (`down -v` + `up -d`) to `HEALTH UP` in `10.31s` (`app` startup `5.13s`, `/actuator/health` `HTTP 200` in `17.3 ms`).
- **Independent setup verification (`RES-25`, 2026-12-28, fresh Windows 11 / PowerShell 5.1):** `app` startup `7.285s`, `/actuator/health` `HTTP 200` in `63.0 ms` (combined `down -v; up -d` teardown + startup `20.25s`), `8/8` API smoke flows passed, clean reset restored `12` rooms (`SR-101` `active=true`) and `0` reservations.
- **Automated suite:** `127/127` tests passing, JaCoCo >= 80% line coverage gate met.

---

## 7. Local Development & Automated Tests (H2 Default Profile)

The default Spring profile uses in-memory H2 so unit, integration, NFR, and acceptance tests run without requiring Docker:

- **Run full test suite + JaCoCo >= 80% line coverage gate:**
```powershell
.\mvnw.cmd clean verify
```
*(Linux/macOS: `./mvnw clean verify`)*

- **Run the API locally on H2:**
```powershell
.\mvnw.cmd spring-boot:run
```

---

## 8. Troubleshooting

- **Port `5432` or `8080` already in use:** Change `POSTGRES_PORT` or `APP_PORT` inside `.env` (for example, `POSTGRES_PORT=5433` or `APP_PORT=8081`) and run `docker compose up -d`.
- **Docker daemon not reachable on Windows:** Ensure WSL 2 is updated (`wsl --status` shows `Default Version: 2`) and Docker Desktop is running with the green **Engine running** indicator.
- **PostgreSQL authentication failure after changing `.env`:** Existing credentials are persisted in the `postgres_data` volume; reinitialize with the new `.env` values:
  - Bash: `docker compose down -v && docker compose up -d`
  - PowerShell 5.1: `docker compose down -v; docker compose up -d`
- **H2 console inaccessible in Docker mode:** Expected by design (`spring.h2.console.enabled=false` in `application-docker.properties`); inspect data via:
```bash
docker compose exec postgres psql -U reservation_user -d reservation_db -c "SELECT id, code, type, capacity, active FROM rooms ORDER BY id;"
```

---

## 9. Release Rollback & Roll-Forward (`RES-24`)

`docker-compose.yml` supports switching the application image via `APP_IMAGE` without touching the `postgres_data` volume. Full verification logs and the DB schema compatibility note are archived in [`docs/evidence/rollback-demo-report.md`](./evidence/rollback-demo-report.md) and [`docs/evidence/rollback-demo-log.txt`](./evidence/rollback-demo-log.txt).

- **Windows PowerShell:**
```powershell
# Roll back to v0.2.0 while preserving PostgreSQL data
$env:APP_IMAGE = "study-room-reservation:v0.2.0"
docker compose up -d --no-build --force-recreate app
curl.exe -s http://localhost:8080/actuator/health

# Roll forward to the newer release image
$env:APP_IMAGE = "study-room-reservation:v1.0.0-rc"
docker compose up -d --no-build --force-recreate app
curl.exe -s http://localhost:8080/actuator/health
Remove-Item Env:APP_IMAGE -ErrorAction SilentlyContinue
```

- **Bash (Linux / macOS / Git Bash):**
```bash
APP_IMAGE=study-room-reservation:v0.2.0 docker compose up -d --no-build --force-recreate app
curl -s http://localhost:8080/actuator/health
```
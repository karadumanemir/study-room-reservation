# Independent Setup Attempt & Rollback Verification Report (`RES-25`)

| Field | Value |
| :--- | :--- |
| **Work Item** | `RES-25` (Execute Independent Setup Attempt, record client acceptance, and export frozen Jira Kanban metrics) |
| **Verifier** | Abdul Samet Küçük (independent clean-machine run — did not author `Dockerfile`, `docker-compose.yml`, or `docs/SETUP.md`) |
| **Author / Responder** | Emir Karaduman (`RES-21` initial guide, `RES-24` refinement & Rollback Demo) |
| **Test Machine** | Windows 11 Home Single Language, Windows PowerShell `5.1.26100.9818`, Docker `29.10.2`, Docker Compose `v5.8.1` (Linux/WSL 2 backend) |
| **Initial Run (SETUP.md v1)** | `2026-12-28 11:02:04 +03:00` on `origin/main` `0359cd5` (raw log: [`independent-setup-attempt.txt`](./independent-setup-attempt.txt)) |
| **Post-Fix Re-Verification (SETUP.md v2)** | `2026-12-28 11:21:14 +03:00` on `v1.0.0` `b988612` / `b98861295ab468c1f53fcd090e2a819d61f8573e` (PR #37 merged; raw log: [`independent-setup-reverify.txt`](./independent-setup-reverify.txt)) |

---

## 1. Objective & Protocol

To satisfy the **Independent Setup Attempt** quality gate, `docs/SETUP.md` was executed from scratch on a clean Windows 11 machine that initially had neither WSL 2 nor Docker Desktop installed. Every friction point, platform-specific failure, and missing prerequisite encountered while following **only** `docs/SETUP.md` was captured verbatim, reported to Emir for `RES-24`, and re-verified once PR #37 merged to `main`.

---

## 2. Initial Setup Attempt Summary (`0359cd5`, `SETUP.md` v1)

- **Environment & Startup:** After installing WSL 2 and Docker Desktop (`29.10.2` / Compose `v5.8.1`), `Copy-Item .env.example .env` succeeded (`.env` confirmed ignored by `.gitignore`) and `docker compose up --build -d` built cleanly (Maven `dependency:go-offline` `82.7s`, `package` `9.0s`) and started both `study-room-postgres` and `study-room-app` to `(healthy)` (`Started ReservationApplication in 7.285 seconds`).
- **Operational Health (`NFR-03`):** `curl.exe -s -i http://localhost:8080/actuator/health` returned `HTTP 200` in **`63.0 ms`** (`<= 100 ms` threshold) with `{"groups":["liveness","readiness"],"status":"UP"}`.
- **Core API Smoke Suite (`8 / 8` Flows Passed on PostgreSQL 16):**
  1. `GET /api/rooms` → `200 OK` (`12` seeded rooms, `10` active, `2` inactive).
  2. `GET /api/rooms/available?date=2026-12-29&start=10:00&end=11:00` → `200 OK` (`10` available rooms).
  3. `POST /api/reservations` (`SR-101`, `STUDENT`) → `201 Created`, `status: CONFIRMED`.
  4. `POST /api/reservations` (`LAB-201` id `9`, `STUDENT`, `CR-01`) → `201 Created`, `status: PENDING_APPROVAL`.
  5. `GET /api/admin/reservations` (unfiltered & filtered `roomId=9&status=PENDING_APPROVAL&date=2026-12-29`) → `200 OK` on PostgreSQL 16 via JPA `Specification`.
  6. `PATCH /api/admin/reservations/2/approve` (`ADMIN`, `CR-01`) → `200 OK`, `status: CONFIRMED`.
  7. `DELETE /api/reservations/1` (`STUDENT`, `>= 15 min` per `CR-02`) → `200 OK`, `status: CANCELLED`.
  8. `PATCH /api/admin/rooms/1/status` (`active: false`, `REV-01`) → `200 OK`, `active: false`.
- **Repeatable Reset:** Teardown + cold start restored `12` seeded rooms (`SR-101` back to `active=true`) and `0` reservations (combined `down -v` + `up -d` took `20.25 s`).

---

## 3. Friction Points Logged & Post-Fix Verification Matrix (`RES-24` PR #37)

| # | Section | Friction Point Observed in Initial Run (`0359cd5`) | Fix Applied by Emir in PR #37 (`b988612`) | Post-Fix Re-Verification Result (`11:21`) |
| :---: | :--- | :--- | :--- | :---: |
| **F-01** | §1 Prerequisites | Clean Windows 11 machine lacked WSL 2 & Docker Desktop; `docker --version` failed with `CommandNotFoundException` and no install steps were provided. | Added *First-Time Windows Setup (WSL 2 & Docker Desktop)* subsection (`wsl --install --no-distribution`, reboot, `winget install -e --id Docker.DockerDesktop`, green *Engine running*). | **VERIFIED** (`WinInstall=True`) |
| **F-02** | §3 & §5 `curl` | Literal `curl -s` in Windows PowerShell 5.1 resolves to `Invoke-WebRequest` and blocks/fails on missing `Uri`; Bash `\` continuations and single-quoted JSON also fail. | Added explicit PowerShell 5.1 `curl.exe -s` example in §3 and a PowerShell 5.1 single-line `--data-binary "@-"` / Git Bash callout in §5. | **VERIFIED** (`curl.exe -s /actuator/health` `30.0 ms`; `POST` one-liner `201 Created`) |
| **F-03** | §5.2–§5.5 Dates | Hardcoded `2026-12-28T10:00:00` executed at `11:02` triggered `OQ-06` and returned `HTTP 400` (`"Reservation start time must not be in the past."`). | Replaced all hardcoded dates with `<FUTURE_YYYY-MM-DD>` and added an explicit `OQ-06` future-date callout. | **VERIFIED** (`FutureDatePlaceholder=True`; future-date `POST` `201 Created`) |
| **F-04** | §6 & §8 Reset | `docker compose down -v && docker compose up -d` threw `ParserError: The token '&&' is not a valid statement separator` in PowerShell 5.1. | Added Windows PowerShell 5.1 semicolon alternative (`docker compose down -v; docker compose up -d`) in both §6 and §8. | **VERIFIED** (`PsSemicolon=True`; executed cleanly with zero parser error) |
| **F-05** | §3, §4, §6 Polish | First-build Maven download duration (~1.5–2 min) was undocumented; `NFR-03 <= 20s` vs. combined `down -v` teardown timing was ambiguous; UTF-8 en-dashes rendered as `â€“` in PowerShell 5.1. | Added first-build timing note in §3, clarified `NFR-03` measures cold startup (`up -d` → `200 UP`) with independent benchmark in §6, and normalized en-dashes to ASCII `-`. | **VERIFIED** (`EnDashPresent=False`; pure cold-start `up -d` → `200` = **`15.14 s <= 20.00 s`**, teardown `1.71 s`) |

---

## 4. Rollback & Roll-Forward Verification (`RES-24` PR #37)

Reviewed and approved Emir's repeatable rollback evidence ([`docs/evidence/rollback-demo-report.md`](./rollback-demo-report.md), [`docs/evidence/rollback-demo-log.txt`](./rollback-demo-log.txt), and `docker-compose.yml` `APP_IMAGE` parameterization):
- **Image Switching:** Confirmed distinct container digests across `v1.0.0-rc` (`99de7d767347`) → `v0.2.0` (`064bcd6a92aa`) → `v1.0.0-rc` (`99de7d767347`) with `/actuator/health` returning `200 OK` (`UP`) in every phase.
- **Data Preservation & Schema Compatibility:** `study-room-postgres` remained continuously `Up (healthy)` (`postgres_data` volume preserved); Reservation `#1` (written on `v1.0.0-rc`) survived rollback, Reservation `#2` was written cleanly on `v0.2.0` (`201 Created`), and both rows were returned after roll-forward (`0` data loss). Transparently documents the `git worktree` packaging method for `v0.2.0` and the PostgreSQL `SQLState 42P18` nullable-filter difference resolved in `v1.0.0`.

**Conclusion:** All `5 / 5` independent setup friction points are resolved and verified on `v1.0.0` (`b988612`). The repository builds, launches, passes `NFR-03` cold startup (`15.14 s <= 20 s`) and health latency (`30.0 ms <= 100 ms`), and resets cleanly on a fresh Windows 11 environment following only `docs/SETUP.md`.
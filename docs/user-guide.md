# Quick-Start User Guide — Study Room & Laboratory Reservation API

| Field | Value |
| :--- | :--- |
| **Document Version** | `v1.0.1` (Synced with `v1.0.0` Code Freeze — `b98861295ab468c1f53fcd090e2a819d61f8573e`) |
| **Work Item** | `RES-23` (`Write Quick-Start User Guide (docs/user-guide.md) and update Traceability Matrix for v0.2.0 and CR-01/02`) |
| **Maintainer** | Muhammet Topcu |
| **Technology Stack** | Java 21, Spring Boot `4.2.1`, Maven Wrapper, REST JSON API, Campus Timezone `Europe/Istanbul` |
| **Default Base URL** | `http://localhost:8080` |

---

> **Transparency Notice (`ORG-04` — Simulated Auth & Synthetic Data):**  
> This application uses **simulated HTTP header authentication** (`X-User-Id` and `X-User-Role`) instead of a live university SSO/LDAP server, and exclusively **synthetic** room codes (`SR-101`, `LAB-201`), user IDs (`student-01`, `admin-01`), and reservations. Zero real personal data is stored or processed. For containerized **PostgreSQL + synthetic seed data** startup, see [`docs/SETUP.md`](./SETUP.md).

---

## 1. Quick Local Start & Health Check

### 1.1 Start the Backend Locally (Default H2 Profile)

```powershell
# Windows (PowerShell 5.1+)
.\mvnw.cmd spring-boot:run
```

```bash
# Linux / macOS
./mvnw spring-boot:run
```

- **Default database:** In-memory H2 (`jdbc:h2:mem:reservationdb;DB_CLOSE_DELAY=-1`) with `spring.jpa.hibernate.ddl-auto=update` and `spring.jpa.open-in-view=false`.
- **Important note on initial rooms:** Starting with the default H2 profile launches with an **empty database** (automated tests seed rooms automatically inside each test fixture). To work against pre-seeded rooms (`SR-*`, `LAB-*`) backed by PostgreSQL, follow the Docker Compose guide in [`docs/SETUP.md`](./SETUP.md).

### 1.2 Operational Health Check (`NFR-03`)

```bash
curl -i http://localhost:8080/actuator/health
```

Expected response (`200 OK`, internal details hidden via `management.endpoint.health.show-details=never`):

```json
{
  "status": "UP"
}
```

Unexposed Actuator endpoints (for example `GET /actuator/env`) return `404 Not Found`.

---

## 2. Authentication Headers & Access Rules

Protected endpoints rely on two simulated HTTP headers (`required = false` binding per `OQ-05`):

| Header | Accepted Values & Rules | Error Behavior |
| :--- | :--- | :--- |
| **`X-User-Id`** | Non-blank string, trimmed, **max `64` characters** (`DEF-01`). `POST /api/reservations` derives `userId` strictly from this header—never from the JSON body. | Missing/blank → `403 Forbidden`; `> 64` chars on `POST` → `400 Bad Request` |
| **`X-User-Role`** | `STUDENT` or `ADMIN` (trimmed, case-insensitive). | Missing/blank → `403 Forbidden`; unrecognized value (e.g., `GUEST`) → `400 Bad Request` |

### Endpoint Access Matrix

| Endpoint | Public | `STUDENT` | `ADMIN` |
| :--- | :---: | :---: | :---: |
| `GET /actuator/health` | Allowed | Allowed | Allowed |
| `GET /api/rooms` | Allowed | Allowed | Allowed |
| `GET /api/rooms/available` | Allowed | Allowed | Allowed |
| `POST /api/reservations` | `403` | Allowed *(lab → `PENDING_APPROVAL`)* | Allowed *(`CONFIRMED`)* |
| `DELETE /api/reservations/{id}` | `403` | Own active & `>= 15 min` prior | Any active *(override)* |
| `GET /api/admin/reservations` | `403` | `403` | Allowed |
| `PATCH /api/admin/reservations/{id}/approve` | `403` | `403` | Allowed |
| `PATCH /api/admin/reservations/{id}/reject` | `403` | `403` | Allowed |
| `PATCH /api/admin/rooms/{id}/status` | `403` | `403` | Allowed |

---

## 3. Core Rules Summary (`v1.0.0`)

- **Opening Hours & Same-Day Rule (`SYS-01`, `OQ-06`):** Reservations must start and end on the **same calendar day** (`Europe/Istanbul`) within **`08:00–20:00`**. On `POST /api/reservations`, `startTime` must not be in the past (`startTime >= now(clock)`).
- **Duration (`SYS-02`):** Between **`30` and `120` minutes** inclusive (`endTime > startTime`).
- **Overlap & Adjacent Slots (`SYS-06`):** Two active reservations conflict strictly when `start1 < end2 && start2 < end1`. Back-to-back adjacent slots (e.g., `10:00–11:00` followed by `11:00–12:00`) are **allowed**.
- **Laboratory Approval Workflow (`CR-01`):**
  - `STUDY_ROOM` (any role) and `ADMIN` `LABORATORY` bookings start immediately as **`CONFIRMED`**.
  - `STUDENT` `LABORATORY` bookings start as **`PENDING_APPROVAL`** (`201 Created`). Both `CONFIRMED` and `PENDING_APPROVAL` hold the slot against availability queries and overlapping bookings until an `ADMIN` approves (`→ CONFIRMED`) or rejects (`→ REJECTED`, immediately releasing the slot while keeping the audit row).
- **Student Cancellation Cutoff (`CR-02`):**
  - A `STUDENT` may cancel their own active (`CONFIRMED` or `PENDING_APPROVAL`) reservation only when **`now(clock) <= startTime - 15 minutes`** (inclusive boundary). Inside `< 15 min` or after `startTime`, cancellation returns **`409 Conflict`**.
  - An `ADMIN` retains unconditional override regardless of ownership or the 15-minute cutoff.
- **Room Deactivation (`REV-01` / `SYS-07` / `SYS-12`):** Setting `active = false` removes the room from `GET /api/rooms/available` and blocks new bookings (`409 Conflict`), while **preserving existing reservations** for administrative review or manual cancellation.
- **Concurrency Safety (`SYS-04`, `DEF-03`):** Competing booking, cancellation, approve, and reject requests serialize via database row locking (`PESSIMISTIC_WRITE`), allowing at most one winning transition and returning `409 Conflict` to losing requests.

> **Windows PowerShell 5.1 Tip:** PowerShell aliases `curl` to `Invoke-WebRequest`. Run **`curl.exe`** (instead of `curl`) when pasting the commands below in Windows PowerShell, or run them directly in Git Bash / Linux / macOS. Replace sample dates (e.g., `2026-12-28`) with a future date relative to the running server clock (`Europe/Istanbul`).

---

## 4. Student Workflows (`curl` Examples)

### S1 — Browse Room Catalog (`GET /api/rooms`)

Lists all rooms (both `active: true` and `active: false`).

```bash
curl -i http://localhost:8080/api/rooms
```

Expected response (`200 OK`):

```json
[
  {
    "id": 1,
    "code": "SR-101",
    "name": "Library Study Room 101",
    "type": "STUDY_ROOM",
    "capacity": 6,
    "active": true
  },
  {
    "id": 3,
    "code": "LAB-201",
    "name": "Systems Lab 201",
    "type": "LABORATORY",
    "capacity": 20,
    "active": true
  }
]
```

### S2 — Check Available Rooms (`GET /api/rooms/available`)

Returns only **active** rooms with no overlapping `CONFIRMED` or `PENDING_APPROVAL` reservation in `[start, end)`.

```bash
curl -i "http://localhost:8080/api/rooms/available?date=2026-12-28&start=10:00&end=11:00"
```

Expected response (`200 OK`): JSON array of matching `RoomResponse` objects (same schema as S1). Note that `GET /api/rooms/available` validates only ISO date/time syntax and `end > start` (`OQ-06`).

### S3 — Reserve a Study Room (`POST /api/reservations` — Instant `CONFIRMED`)

`userId` is taken automatically from `X-User-Id`.

```bash
curl -i -X POST http://localhost:8080/api/reservations \
  -H "Content-Type: application/json" \
  -H "X-User-Id: student-01" \
  -H "X-User-Role: STUDENT" \
  -d '{"roomId": 1, "startTime": "2026-12-28T10:00:00", "endTime": "2026-12-28T11:00:00"}'
```

Expected response (`201 Created`):

```json
{
  "id": 1,
  "roomId": 1,
  "userId": "student-01",
  "startTime": "2026-12-28T10:00:00",
  "endTime": "2026-12-28T11:00:00",
  "status": "CONFIRMED",
  "createdAt": "2026-12-27T12:45:00"
}
```

### S4 — Request a Laboratory Reservation (`CR-01` — Starts `PENDING_APPROVAL`)

```bash
curl -i -X POST http://localhost:8080/api/reservations \
  -H "Content-Type: application/json" \
  -H "X-User-Id: student-01" \
  -H "X-User-Role: STUDENT" \
  -d '{"roomId": 3, "startTime": "2026-12-28T14:00:00", "endTime": "2026-12-28T15:00:00"}'
```

Expected response (`201 Created`): identical JSON structure to S3, with **`"status": "PENDING_APPROVAL"`**. The slot is immediately reserved against competing requests while awaiting admin review.

### S5 — Cancel Own Reservation (`DELETE /api/reservations/{id}`, `CR-02`)

Allowed for the owning `STUDENT` on `CONFIRMED` or `PENDING_APPROVAL` reservations when `>= 15` minutes remain before `startTime`.

```bash
curl -i -X DELETE http://localhost:8080/api/reservations/1 \
  -H "X-User-Id: student-01" \
  -H "X-User-Role: STUDENT"
```

Expected response (`200 OK`):

```json
{
  "id": 1,
  "roomId": 1,
  "userId": "student-01",
  "startTime": "2026-12-28T10:00:00",
  "endTime": "2026-12-28T11:00:00",
  "status": "CANCELLED",
  "createdAt": "2026-12-27T12:45:00"
}
```

The row is soft-cancelled (preserved for admin auditing), and the time slot immediately reappears in `GET /api/rooms/available`.

---

## 5. Administrator Workflows (`curl` Examples)

All `/api/admin/**` endpoints require `X-User-Id` and `X-User-Role: ADMIN`.

### A1 — View & Filter All Reservations (`GET /api/admin/reservations`)

Optional filters: `roomId`, `status` (`PENDING_APPROVAL`, `CONFIRMED`, `CANCELLED`, `COMPLETED`, `REJECTED`), and `date` (`YYYY-MM-DD`).

> **Query Filter Tip (`WF-09`):** Omit unselected parameters completely rather than sending empty values (use `?status=CONFIRMED`, **not** `?roomId=&status=CONFIRMED&date=`).

```bash
curl -i "http://localhost:8080/api/admin/reservations?roomId=1&status=CONFIRMED&date=2026-12-28" \
  -H "X-User-Id: admin-01" \
  -H "X-User-Role: ADMIN"
```

Expected response (`200 OK`): JSON array of `AdminReservationResponse` records ordered by `startTime` ascending (`id`, `roomId`, `userId`, `startTime`, `endTime`, `status`, `createdAt`).

### A2 — Approve or Reject a Pending Laboratory Request (`CR-01`)

**Approve** (`PENDING_APPROVAL` → `CONFIRMED`):

```bash
curl -i -X PATCH http://localhost:8080/api/admin/reservations/2/approve \
  -H "X-User-Id: admin-01" \
  -H "X-User-Role: ADMIN"
```

Expected response (`200 OK`): `AdminReservationResponse` with `"status": "CONFIRMED"`.

**Reject** (`PENDING_APPROVAL` → `REJECTED`, releases slot immediately while retaining audit row):

```bash
curl -i -X PATCH http://localhost:8080/api/admin/reservations/2/reject \
  -H "X-User-Id: admin-01" \
  -H "X-User-Role: ADMIN"
```

Expected response (`200 OK`): `AdminReservationResponse` with `"status": "REJECTED"`.

### A3 — Deactivate or Reactivate a Room (`PATCH /api/admin/rooms/{id}/status`, `REV-01`)

```bash
# Deactivate for maintenance (preserves existing reservations)
curl -i -X PATCH http://localhost:8080/api/admin/rooms/1/status \
  -H "Content-Type: application/json" \
  -H "X-User-Id: admin-01" \
  -H "X-User-Role: ADMIN" \
  -d '{"active": false}'

# Reactivate when maintenance completes
curl -i -X PATCH http://localhost:8080/api/admin/rooms/1/status \
  -H "Content-Type: application/json" \
  -H "X-User-Id: admin-01" \
  -H "X-User-Role: ADMIN" \
  -d '{"active": true}'
```

Expected response (`200 OK`): updated `RoomResponse` (`id`, `code`, `name`, `type`, `capacity`, `active`).

### A4 — Emergency Admin Cancellation Override (`CR-02`)

```bash
curl -i -X DELETE http://localhost:8080/api/reservations/1 \
  -H "X-User-Id: admin-01" \
  -H "X-User-Role: ADMIN"
```

Expected response (`200 OK`): `ReservationCancellationResponse` with `"status": "CANCELLED"`, overriding both ownership and the 15-minute student cutoff.

---

## 6. Troubleshooting Common Errors (`ApiError`)

All `4xx` / `5xx` errors return a sanitized JSON `ApiError` payload without internal stack traces or Java class names (`NFR-04`, `DEF-02`):

```json
{
  "timestamp": "2026-12-27T09:45:00.123Z",
  "status": 409,
  "error": "Conflict",
  "message": "Time slot overlaps with an existing active reservation.",
  "path": "/api/reservations"
}
```

| HTTP Status | Typical Cause | Resolution |
| :---: | :--- | :--- |
| **`400 Bad Request`** | Unrecognized `X-User-Role` (e.g., `GUEST`) | Pass `STUDENT` or `ADMIN`. |
| **`400 Bad Request`** | `X-User-Id` exceeds `64` characters (`DEF-01`) | Use a trimmed identifier `<= 64` characters. |
| **`400 Bad Request`** | `startTime` before `08:00`, `endTime` after `20:00`, cross-day span, `end <= start`, or duration `< 30` / `> 120` min | Submit a same-day interval inside `08:00–20:00` lasting `30–120` min. |
| **`400 Bad Request`** | `startTime` is in the past (`OQ-06`) | Pick a future `startTime` in campus timezone `Europe/Istanbul`. |
| **`400 Bad Request`** | Malformed JSON body (e.g., `{"active": "not-a-boolean"}`, missing `active` field, bad date/time format, non-numeric `{id}`, or blank `roomId=` query param per `WF-09`) | Send valid JSON types (`true`/`false` boolean), ISO-8601 dates/times (`YYYY-MM-DD`, `HH:mm`, `YYYY-MM-DDTHH:mm:ss`), and omit unused query filters. |
| **`403 Forbidden`** | Missing or blank `X-User-Id` / `X-User-Role` header (`OQ-05`) | Supply both non-blank headers on every protected endpoint. |
| **`403 Forbidden`** | `STUDENT` trying to cancel another student's booking | Only the booking owner or an `ADMIN` may cancel. |
| **`403 Forbidden`** | `STUDENT` calling any `/api/admin/**` endpoint | Use `X-User-Role: ADMIN`. |
| **`404 Not Found`** | Unknown room `{id}` or reservation `{id}` | Verify the ID returned by `GET /api/rooms` or `POST /api/reservations`. |
| **`404 Not Found`** | Unexposed endpoint (e.g., `/actuator/env`) | Only `/actuator/health`, `/actuator/info`, and `/api/**` routes are exposed. |
| **`409 Conflict`** | Time interval overlaps an existing `CONFIRMED` or `PENDING_APPROVAL` booking (including losing a concurrent booking race) | Query `GET /api/rooms/available` and pick a free or adjacent interval (`10:00–11:00` followed by `11:00–12:00` is allowed). |
| **`409 Conflict`** | Room is deactivated (`active = false`, `REV-01`) | Choose an active room or ask an `ADMIN` to reactivate it via `PATCH /api/admin/rooms/{id}/status`. |
| **`409 Conflict`** | Repeating `DELETE` on `CANCELLED`, `COMPLETED`, or `REJECTED` (`REV-03`), or calling `approve`/`reject` on a non-`PENDING_APPROVAL` row (`CR-01`) | Check current status via `GET /api/admin/reservations`; terminal states cannot be re-transitioned. |
| **`409 Conflict`** | `STUDENT` attempting to cancel within `< 15 min` of `startTime` or after start (`CR-02`) | Cancel at least `15` minutes before `startTime`, or ask an `ADMIN` to override. |

---

## 7. Related Documentation

- API & Naming Contract: [`docs/api-contract.md`](./api-contract.md)
- Software Requirements Specification (`v1.1.2`, UML & Decision Table): [`docs/SRS.md`](./SRS.md)
- Change Log (`CR-01` & `CR-02`): [`docs/change-log.md`](./change-log.md)
- Requirement Traceability Matrix (`v1.4`): [`docs/traceability-matrix.md`](./traceability-matrix.md)
- Defect Log (`DEF-01`–`DEF-03`): [`docs/defect-log.md`](./defect-log.md)
- Unified TDD Evidence (`TDD-1`–`TDD-6`): [`docs/tdd-evidence.md`](./tdd-evidence.md)
- Unresolved Limitations (`UL-01`–`UL-08`): [`docs/unresolved-limitations.md`](./unresolved-limitations.md)
- Docker Compose & PostgreSQL Setup Guide: [`docs/SETUP.md`](./SETUP.md)

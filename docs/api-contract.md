# Shared Naming, Domain & API Contract

All team members must follow these fixed names across code, tests, SRS, and UML diagrams.

## 1. Package & ID Conventions
- **Base Package:** `com.campus.reservation`
  - `config/` — Spring configuration (e.g., `ClockConfig` providing injectable `java.time.Clock` in `Europe/Istanbul`)
  - `domain/` — Entities & enums (`Room`, `RoomType`, `Reservation`, `ReservationStatus`, `UserRole`)
  - `dto/` — Shared request/response DTO records (e.g., `RoomResponse`)
  - `repository/` — Spring Data JPA repositories
  - `service/` — Core business rules (TDD & >=80% JaCoCo line coverage scope)
  - `controller/` — REST controllers & endpoint-specific DTOs
  - `exception/` — Custom domain exceptions & global error handler
- **IDs:**
  - User Requirements: `UR-01` .. `UR-06`
  - System Requirements: `SYS-01` .. `SYS-12`
  - Non-Functional Requirements: `NFR-01` .. `NFR-04`
  - Organizational & Process Requirements: `ORG-01` .. `ORG-06`
  - Jira Tasks: `RES-1`, `RES-2`, ...
  - Change Requests: `CR-01`, `CR-02`
  - Defects: `DEF-01`, `DEF-02`, `DEF-03`

## 2. Core Domain Entities & Enums
- `Room`: `id (Long)`, `code (String, e.g. "SR-101", "LAB-201")`, `name (String)`, `type (RoomType)`, `capacity (int)`, `active (boolean)`
- `RoomType`: `STUDY_ROOM`, `LABORATORY`
- `Reservation`: `id (Long)`, `roomId (Long)`, `userId (String)`, `startTime (LocalDateTime)`, `endTime (LocalDateTime)`, `status (ReservationStatus)`, `createdAt (LocalDateTime)`
- `ReservationStatus`: `PENDING_APPROVAL`, `CONFIRMED`, `CANCELLED`, `COMPLETED`, `REJECTED` *(Note: `PENDING_APPROVAL` & `REJECTED` activated under `CR-01` / `TDD-6`)*
- `UserRole`: `STUDENT`, `ADMIN`

## 3. Core Business Rules (MVP Baseline)
- **Opening Hours:** `08:00` to `20:00` (same day: `startTime.toLocalDate() == endTime.toLocalDate()`, campus timezone `Europe/Istanbul`; `startTime >= 08:00` and `endTime <= 20:00`). **Past-Time Guard (`OQ-06`):** `POST /api/reservations` rejects `startTime < LocalDateTime.now(clock)` with `400 Bad Request` using an injectable `Clock` (`GET /api/rooms/available` validates only date/time format and `end > start`).
- **Duration:** Minimum `30` minutes, Maximum `120` minutes (`endTime > startTime`)
- **Overlap Rule:** Two active reservations overlap iff `start1 < end2 && start2 < end1`. Adjacent slots (e.g., `10:00-11:00` and `11:00-12:00`) are ALLOWED.
- **Simulated Auth Headers:** `X-User-Id` and `X-User-Role` (`STUDENT` or `ADMIN`). Per **`OQ-05` / `NFR-04`**, protected endpoints (`POST /api/reservations`, `DELETE /api/reservations/{id}`, `GET /api/admin/reservations`, `PATCH /api/admin/rooms/{id}/status`) accept `X-User-Id` and `X-User-Role` with `required = false`; missing or blank headers return `403 Forbidden`, while unrecognized `X-User-Role` values return `400 Bad Request`. `userId` is derived strictly from `X-User-Id` (never from request body).
- **Room Deactivation Rule (`REV-01` / `OQ-03`):** Setting `Room.active = false` excludes the room from `GET /api/rooms/available` and rejects new bookings (`409 Conflict`) while preserving pre-existing `CONFIRMED` and `PENDING_APPROVAL` reservations for administrative review.
- **Laboratory Approval Workflow (`CR-01`):** `STUDY_ROOM` bookings (any role) and `ADMIN` `LABORATORY` bookings start as `CONFIRMED`; `STUDENT` `LABORATORY` bookings start as `PENDING_APPROVAL` (`201 Created`). Both `CONFIRMED` and `PENDING_APPROVAL` are active blocking statuses for availability and overlap checks. `ADMIN` transitions `PENDING_APPROVAL` → `CONFIRMED` (`approve`) or `REJECTED` (`reject`, releasing the slot immediately while retaining the audit row).
- **Student Cancellation Cutoff (`CR-02`):** `STUDENT` callers may cancel their own active (`CONFIRMED` or `PENDING_APPROVAL`) reservation only when `LocalDateTime.now(clock) <= startTime.minusMinutes(15)` (inclusive boundary; `< 15 min` or past `startTime` returns `409 Conflict`). `ADMIN` retains unconditional override regardless of cutoff.

## 4. REST Endpoints & HTTP Status Codes
- `GET /actuator/health` -> `200 OK`
- `GET /api/rooms` -> `200 OK` (catalog including `id`, `code`, `name`, `type`, `capacity`, `active`)
- `GET /api/rooms/available?date=YYYY-MM-DD&start=HH:mm&end=HH:mm` -> `200 OK` | `400 Bad Request` (invalid date/time format or `end <= start`)
- `POST /api/reservations` -> `201 Created` | `400 Bad Request` (invalid/malformed payload, unrecognized `X-User-Role`, cross-day or past `startTime` per `OQ-06`, outside `08:00–20:00`, or duration outside `30–120` min) | `403 Forbidden` (missing/blank `X-User-Id` or `X-User-Role` per `OQ-05`) | `404 Not Found` (non-existent room ID) | `409 Conflict` (overlapping active reservation or inactive room)
- `DELETE /api/reservations/{id}` -> `200 OK` | `400 Bad Request` (unrecognized `X-User-Role` or non-numeric ID) | `403 Forbidden` (missing/blank auth headers or non-owner `STUDENT`) | `404 Not Found` | `409 Conflict` (already `CANCELLED`, `COMPLETED`, or `REJECTED` per `REV-03`/`CR-01`; or `STUDENT` within `< 15 min` of `startTime` per `CR-02`)
- `GET /api/admin/reservations` (optional query filters: `?roomId=&status=&date=`; omit unselected parameters or normalize blank values to `null` per `WF-09`) -> `200 OK` | `400 Bad Request` (malformed `status`, `date`, or `X-User-Role`) | `403 Forbidden` (`STUDENT` or missing/blank auth headers)
- `PATCH /api/admin/reservations/{id}/approve` (`CR-01`) -> `200 OK` (`AdminReservationResponse`, `status = CONFIRMED`) | `400 Bad Request` (unrecognized `X-User-Role` or non-numeric ID) | `403 Forbidden` (`STUDENT` or missing/blank auth headers) | `404 Not Found` (non-existent reservation ID) | `409 Conflict` (not in `PENDING_APPROVAL`)
- `PATCH /api/admin/reservations/{id}/reject` (`CR-01`) -> `200 OK` (`AdminReservationResponse`, `status = REJECTED`, slot released) | `400 Bad Request` (unrecognized `X-User-Role` or non-numeric ID) | `403 Forbidden` (`STUDENT` or missing/blank auth headers) | `404 Not Found` (non-existent reservation ID) | `409 Conflict` (not in `PENDING_APPROVAL`)
- `PATCH /api/admin/rooms/{id}/status` (request body: `{"active": true | false}`) -> `200 OK` | `400 Bad Request` (missing/invalid payload or unrecognized `X-User-Role`) | `403 Forbidden` (`STUDENT` or missing/blank auth headers) | `404 Not Found` (non-existent room ID)
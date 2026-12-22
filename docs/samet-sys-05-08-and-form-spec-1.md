# System Requirements (`SYS-05`–`SYS-08`) & Form-Based Spec #1 (`Create Reservation`)

- **Work Item:** `RES-4` (Day 2 — Step 3)
- **Author:** Samet (Requirements & Process Coordinator)
- **Date:** 2026-12-22
- **Target Consolidated Document:** `docs/SRS.md` (consolidated by Muhammet)
- **Aligned Contracts & Baselines:**
  - `docs/api-contract.md` (endpoints, entities, enums, status codes, headers)
  - `docs/elicitation-1-interview.md` (`CAND-01`–`CAND-13`, `A-01`–`A-03`)
  - `docs/requirement-review-record.md` (`REV-01`–`REV-06`, `E2-CAND-01`, `E2-CAND-02`)
  - `RES-5` Domain Skeleton (`Room`, `Reservation`, `ApiError`, `RoomRepository`, `ReservationRepository`)

---

## 1. System Requirements Specification (`SYS-05`–`SYS-08`)

> **Scope Boundary:** `SYS-01`–`SYS-04` and `NFR-01`–`NFR-04` are authored by Emir. `UR-01`–`UR-06`, `SYS-09`–`SYS-12`, and Form-Based Spec #2 (`Cancel Reservation`) are authored by Muhammet.

### `SYS-05` — Room Catalog & Active Room Availability Query
- **Requirement Statement:** The system **shall** expose a room catalog endpoint (`GET /api/rooms`) returning each room's `id`, `code` (e.g., `SR-101`, `LAB-201`), `name`, `type` (`STUDY_ROOM` or `LABORATORY`), `capacity`, and `active` flag. The system **shall** also expose an availability endpoint (`GET /api/rooms/available?date=YYYY-MM-DD&start=HH:mm&end=HH:mm`) that returns only **active** rooms (`active = true`) having no overlapping **active** reservations (e.g., `CONFIRMED`) in the requested interval. Reservations with status `CANCELLED` **shall** be ignored when determining availability. Missing, malformed, or inverted date/time query parameters (`end <= start`) **shall** be rejected with `400 Bad Request`.
- **Traceability:** `UR-01` ← `CAND-01`, `E2-CAND-02`, `REV-02`, `REV-03` → `RES-7` (`TDD-3`)
- **Priority / Verification:** High (MVP Core) / Unit & MockMvc tests (`RoomRepository.findByActiveTrue`, `ReservationRepository.findBusyRoomIds`)
- **Acceptance Criteria (Given–When–Then):**
  1. **Given** `SR-101` (`active = true`) has a `CONFIRMED` reservation for `2026-12-24 10:00–11:00`, `SR-102` (`active = true`) is free, and `LAB-201` (`active = false`) has no bookings, **When** a client calls `GET /api/rooms/available?date=2026-12-24&start=10:30&end=11:30`, **Then** the system returns `200 OK` containing only `SR-102`.
  2. **Given** `SR-101` (`active = true`) has a `CANCELLED` reservation for `2026-12-24 14:00–15:00`, **When** a client queries `date=2026-12-24&start=14:00&end=15:00`, **Then** the system returns `200 OK` including `SR-101`.
  3. **Given** `SR-101` (`active = true`) has a `CONFIRMED` reservation for `2026-12-24 10:00–11:00`, **When** a client queries `date=2026-12-24&start=11:00&end=12:00`, **Then** the system returns `200 OK` including `SR-101` (adjacent slot allowed).
  4. **Given** a client passes an invalid format (e.g., `date=24-12-2026`) or `end <= start` (e.g., `start=11:00&end=10:00` or `start=10:00&end=10:00`), **When** calling `GET /api/rooms/available`, **Then** the system returns `400 Bad Request` with an `ApiError` JSON body.

### `SYS-06` — Strict Half-Open Interval Overlap Rejection
- **Requirement Statement:** When processing `POST /api/reservations`, the system **shall** reject the request with `409 Conflict` if any existing active reservation (e.g., `CONFIRMED`) for the same `roomId` overlaps the requested interval under the strict half-open formula `existing.startTime < requested.endTime && existing.endTime > requested.startTime`. Adjacent back-to-back intervals (where `existing.endTime == requested.startTime` or `existing.startTime == requested.endTime`) **shall** be permitted, and `CANCELLED` reservations **shall** be ignored in overlap detection.
- **Traceability:** `UR-02` ← `CAND-04`, `Res-1` (Elicitation #1), `REV-03`, `REV-06` → `RES-7` (`TDD-3`)
- **Priority / Verification:** High (MVP Core) / Parameterized unit & repository tests (`ReservationRepository.existsOverlappingReservation`)
- **Acceptance Criteria (Given–When–Then):**
  1. **Given** `SR-101` has a `CONFIRMED` reservation `10:00–11:00`, **When** a student requests `10:30–11:30`, `09:30–10:30`, `10:00–11:00`, or `09:30–11:30` for `SR-101` on the same date, **Then** the system rejects each with `409 Conflict` and creates no new row.
  2. **Given** `SR-101` has a `CONFIRMED` reservation `10:00–11:00`, **When** a student requests `11:00–12:00` or `09:00–10:00` for `SR-101` on the same date, **Then** the system returns `201 Created`.
  3. **Given** `SR-101` has a `CANCELLED` reservation `10:00–11:00`, **When** a student requests `10:00–11:00` for `SR-101` on the same date, **Then** the system returns `201 Created`.
  4. **Given** `SR-101` has a `CONFIRMED` reservation `10:00–11:00`, **When** a student requests `10:00–11:00` for a different active room `SR-102`, **Then** the system returns `201 Created`.

### `SYS-07` — Room Existence & Active-State Validation on Reservation Creation
- **Requirement Statement:** Before creating a reservation via `POST /api/reservations`, the system **shall** verify that the requested `roomId` exists and is active. If no room matches `roomId`, the system **shall** return `404 Not Found`. If the room exists with `active = false`, the system **shall** return `409 Conflict` and persist no reservation. Deactivating a room **shall not** automatically delete or cancel existing future reservations (`REV-01`).
- **Traceability:** `UR-02`, `UR-05` ← `CAND-06`, `OQ-03` (Closed), `REV-01`, `REV-02` → `RES-7` (`TDD-3`), `RES-10` (`TDD-4`)
- **Priority / Verification:** High (MVP Core) / Service & MockMvc tests (`RoomRepository.findByIdForUpdate`)
- **Acceptance Criteria (Given–When–Then):**
  1. **Given** no room exists with `id = 999`, **When** a student submits `POST /api/reservations` with `roomId = 999` and a valid time range, **Then** the system returns `404 Not Found`.
  2. **Given** room `LAB-201` exists with `active = false`, **When** a student submits `POST /api/reservations` for `LAB-201` with a valid time range, **Then** the system returns `409 Conflict`.
  3. **Given** room `SR-101` (`active = true`) already has a `CONFIRMED` future reservation, **When** an Admin sets `SR-101` to `active = false`, **Then** new bookings for `SR-101` return `409 Conflict` while the pre-existing `CONFIRMED` reservation remains visible in `GET /api/admin/reservations`.

### `SYS-08` — Administrative Reservation Listing & Optional Filtering
- **Requirement Statement:** The system **shall** expose `GET /api/admin/reservations` to allow users with header `X-User-Role: ADMIN` to list all reservations across all rooms (including reservations belonging to deactivated rooms) and optionally filter results by any combination of `roomId` (`Long`), `status` (`ReservationStatus`), and `date` (`YYYY-MM-DD`, mapped to `[date 00:00:00, date+1 00:00:00)`). Results **shall** be ordered chronologically by `startTime` ascending. Requests from non-admin roles (e.g., `X-User-Role: STUDENT`) **shall** be rejected with `403 Forbidden`.
- **Traceability:** `UR-04` ← `CAND-08`, `REV-01` → `RES-10` (`TDD-4`)
- **Priority / Verification:** Medium-High (MVP Admin) / Service & MockMvc tests (`ReservationRepository.findByAdminFilters`, including all-null and partial-null filter combinations on both H2 and PostgreSQL)
- **Acceptance Criteria (Given–When–Then):**
  1. **Given** reservations exist across multiple rooms, dates, and statuses (`CONFIRMED`, `CANCELLED`), **When** an `ADMIN` calls `GET /api/admin/reservations` with no query parameters, **Then** the system returns `200 OK` with all reservations ordered by `startTime` ascending.
  2. **Given** matching reservations exist, **When** an `ADMIN` calls `GET /api/admin/reservations?roomId=1&status=CONFIRMED&date=2026-12-24` (or passes only one filter such as `?status=CANCELLED`), **Then** the system returns `200 OK` with only reservations matching all supplied filters.
  3. **Given** a request arrives with `X-User-Role: STUDENT`, **When** calling `GET /api/admin/reservations`, **Then** the system returns `403 Forbidden`.
  4. **Given** a request supplies an invalid enum value for `status` or malformed `date`, **When** calling `GET /api/admin/reservations`, **Then** the system returns `400 Bad Request`.

---

## 2. Form-Based Specification #1 — `Create Reservation`

| Field | Specification |
| :--- | :--- |
| **Function ID & Name** | `FBS-01` — Create Reservation (`POST /api/reservations`) |
| **Description** | Allows a campus user (`STUDENT` or `ADMIN`) to reserve an active study room or laboratory for a single same-day time interval while enforcing operating hours, duration limits, room availability, overlap rules, and atomic concurrency control. |
| **Related Requirements** | `UR-02`, `UR-06`, `SYS-01`, `SYS-02`, `SYS-03`, `SYS-04`, `SYS-06`, `SYS-07` (`RES-6`, `RES-7`, `RES-9`) |
| **Actor / Source** | Authenticated client supplying `X-User-Id` and `X-User-Role` (`STUDENT` or `ADMIN`) HTTP headers; JSON payload containing `roomId` (`Long`), `startTime` (`LocalDateTime`, ISO-8601), and `endTime` (`LocalDateTime`, ISO-8601). *(Note: `userId` is always taken from `X-User-Id`, never trusted from request body.)* |
| **Inputs & Constraints** | **Headers:** `X-User-Id` (non-blank string, max 64 chars); `X-User-Role` (`STUDENT` or `ADMIN`).<br>**Body (JSON):** `roomId` (required, positive `Long`); `startTime` (required, ISO-8601 `YYYY-MM-DDTHH:mm`); `endTime` (required, ISO-8601 `YYYY-MM-DDTHH:mm`).<br>**Domain Constraints:** Same calendar date (`startTime.toLocalDate().equals(endTime.toLocalDate())`); `startTime >= 08:00` and `endTime <= 20:00` (`A-01`, Europe/Istanbul); `endTime > startTime`; duration `>= 30` min and `<= 120` min. |
| **Preconditions** | 1. Service and persistence layer (H2 in tests / PostgreSQL in Docker) are running.<br>2. Client provides valid `X-User-Id` and `X-User-Role` headers.<br>3. For success, the target `Room` exists with `active = true` and has no overlapping active reservation. |
| **Outputs (Success)** | **HTTP `201 Created`** returning the persisted reservation DTO: `id`, `roomId`, `userId`, `startTime`, `endTime`, `status` (`CONFIRMED` in MVP baseline), and `createdAt`. *(Note: `PENDING_APPROVAL` is dormant in MVP baseline and reserved for potential `CR-01`.)* |
| **Outputs (Errors)** | All errors use the frozen `ApiError` structure (`timestamp`, `status`, `error`, `message`, `path`):<br>- **`400 Bad Request`:** Missing/malformed JSON, missing/invalid required headers (pending `MissingRequestHeaderException` addition noted in `RES-5` review), `endTime <= startTime`, cross-day booking, outside `08:00–20:00`, or duration `< 30` min or `> 120` min.<br>- **`404 Not Found`:** No `Room` exists with the given `roomId`.<br>- **`409 Conflict`:** Room exists with `active = false`, OR an overlapping active reservation exists (including when lost in a concurrent race). |
| **Postconditions** | **On `201 Created`:** Exactly one new row is committed to `reservations` with `status = CONFIRMED` and `created_at` set.<br>**On `4xx` Failure:** Zero rows are inserted; database state remains unchanged (transaction rolled back). |
| **Side Effects** | The booked room no longer appears in `GET /api/rooms/available` for any interval overlapping `[startTime, endTime)`. Under simultaneous requests targeting the same `roomId`, the row-level pessimistic lock (`RoomRepository.findByIdForUpdate`, `PESSIMISTIC_WRITE`) serializes access inside a single `@Transactional` boundary so exactly one request commits and competing requests receive `409 Conflict`. |

### Normal Flow (`201 Created`)
1. Client sends `POST /api/reservations` with valid `X-User-Id`, `X-User-Role`, and JSON body (`roomId`, `startTime`, `endTime`).
2. System validates required headers, payload syntax, and non-null fields.
3. System validates temporal rules (`SYS-01`, `SYS-02`): same calendar day, `startTime >= 08:00`, `endTime <= 20:00`, `endTime > startTime`, and `30 <= duration <= 120` minutes.
4. Within a database transaction, system acquires a pessimistic write lock on the target room via `RoomRepository.findByIdForUpdate(roomId)`.
5. System verifies the room exists (`404` otherwise) and is `active = true` (`409` otherwise) (`SYS-07`).
6. System checks for overlapping active reservations via `ReservationRepository.existsOverlappingReservation(roomId, startTime, endTime, activeStatuses)` using strict `<` / `>` boundaries (`SYS-06`).
7. Finding no overlap, system persists a new `Reservation` with `userId = X-User-Id`, `status = CONFIRMED`, and commits the transaction.
8. System returns `201 Created` with the created reservation payload.

### Alternative & Error Flows
- **A1 — Invalid Time Window / Duration (`400 Bad Request`):** Step 3 fails for `07:59–09:00`, `19:00–20:01`, `23:30–00:30` (cross-day), `10:00–10:29` (29 min), `10:00–12:01` (121 min), or `11:00–10:00` (`end <= start`). No lock is acquired and no record is saved.
- **A2 — Non-Existent Room (`404 Not Found`):** Step 5 finds no row for `roomId`. Transaction ends cleanly with `ResourceNotFoundException` mapped to `404`.
- **A3 — Inactive Room (`409 Conflict`):** Step 5 finds `room.isActive() == false`. Transaction rolls back with `ConflictException` mapped to `409`.
- **A4 — Overlapping Reservation (`409 Conflict`):** Step 6 returns `true`. Transaction rolls back with `ConflictException` mapped to `409`.
- **A5 — Concurrent Race Condition (`1 x 201`, `N-1 x 409`):** Two or more threads call Step 4 simultaneously for the same `roomId` and overlapping slot. Thread 1 acquires `PESSIMISTIC_WRITE`, passes Step 6, inserts, and commits (`201`). Thread 2 waits until Thread 1 releases the lock, re-runs Step 6, observes Thread 1's committed row, and returns `409 Conflict`. *(Note: Exact lock implementation and multi-thread test coverage belong to Emir's `RES-9` / `TDD-2`.)*

### Quick Boundary Reference Table (for Day 3 TDD)

| Case | Interval / Input | Expected Status | Rule Verified |
| :--- | :--- | :---: | :--- |
| Opening lower bound | `08:00–08:30` (30 min) | `201 Created` | `SYS-01`, `SYS-02` |
| Closing upper bound | `18:00–20:00` (120 min) | `201 Created` | `SYS-01`, `SYS-02` |
| Just before open | `07:59–08:30` | `400 Bad Request` | `SYS-01` |
| Just after close | `19:30–20:01` | `400 Bad Request` | `SYS-01` |
| Just under min duration | `10:00–10:29` (29 min) | `400 Bad Request` | `SYS-02` |
| Just over max duration | `10:00–12:01` (121 min) | `400 Bad Request` | `SYS-02` |
| Adjacent after existing `10:00–11:00` | `11:00–12:00` | `201 Created` | `SYS-06` (`REV-06`) |
| Overlapping existing `10:00–11:00` | `10:30–11:30` | `409 Conflict` | `SYS-06` (`REV-06`) |
| Inactive room (`active = false`) | Valid `10:00–11:00` | `409 Conflict` | `SYS-07` (`REV-01`) |
| Missing room (`id = 999`) | Valid `10:00–11:00` | `404 Not Found` | `SYS-07` (`REV-02`) |
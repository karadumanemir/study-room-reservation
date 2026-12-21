# Shared Naming, Domain & API Contract

All team members must follow these fixed names across code, tests, SRS, and UML diagrams.

## 1. Package & ID Conventions
- **Base Package:** `com.campus.reservation`
  - `domain/` — Entities & enums (`Room`, `RoomType`, `Reservation`, `ReservationStatus`, `UserRole`)
  - `repository/` — Spring Data JPA repositories
  - `service/` — Core business rules (TDD & >=80% JaCoCo line coverage scope)
  - `controller/` — REST controllers & DTOs
  - `exception/` — Custom domain exceptions & global error handler
- **IDs:**
  - User Requirements: `UR-01` .. `UR-06`
  - System Requirements: `SYS-01` .. `SYS-12`
  - Non-Functional Requirements: `NFR-01` .. `NFR-04`
  - Jira Tasks: `RES-1`, `RES-2`, ...
  - Change Requests: `CR-01`, `CR-02`
  - Defects: `DEF-01`, `DEF-02`, `DEF-03`

## 2. Core Domain Entities & Enums
- `Room`: `id (Long)`, `code (String, e.g. "SR-101", "LAB-201")`, `name (String)`, `type (RoomType)`, `capacity (int)`, `active (boolean)`
- `RoomType`: `STUDY_ROOM`, `LABORATORY`
- `Reservation`: `id (Long)`, `roomId (Long)`, `userId (String)`, `startTime (LocalDateTime)`, `endTime (LocalDateTime)`, `status (ReservationStatus)`, `createdAt (LocalDateTime)`
- `ReservationStatus`: `PENDING_APPROVAL`, `CONFIRMED`, `CANCELLED`, `COMPLETED` *(Note: `PENDING_APPROVAL` will be activated in CR-01)*
- `UserRole`: `STUDENT`, `ADMIN`

## 3. Core Business Rules (MVP Baseline)
- **Opening Hours:** `08:00` to `20:00` (same day; `startTime >= 08:00` and `endTime <= 20:00`)
- **Duration:** Minimum `30` minutes, Maximum `120` minutes (`endTime > startTime`)
- **Overlap Rule:** Two active reservations overlap iff `start1 < end2 && start2 < end1`. Adjacent slots (e.g., `10:00-11:00` and `11:00-12:00`) are ALLOWED.
- **Simulated Auth Headers:** `X-User-Id` and `X-User-Role` (`STUDENT` or `ADMIN`)

## 4. REST Endpoints & HTTP Status Codes
- `GET /actuator/health` -> `200 OK`
- `GET /api/rooms` -> `200 OK`
- `GET /api/rooms/available?date=YYYY-MM-DD&start=HH:mm&end=HH:mm` -> `200 OK`
- `POST /api/reservations` -> `201 Created` | `400 Bad Request` | `409 Conflict`
- `DELETE /api/reservations/{id}` -> `200 OK` | `403 Forbidden` | `404 Not Found`
- `GET /api/admin/reservations` -> `200 OK` | `403 Forbidden`
- `PATCH /api/admin/rooms/{id}/status` -> `200 OK` | `403 Forbidden`
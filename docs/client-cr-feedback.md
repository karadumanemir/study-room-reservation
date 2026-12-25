# Simulated Client Checkpoint #2 — Change Request Approval (`CR-01` & `CR-02`)

> **Transparency Notice (`ORG-04`):** This record documents a **simulated client** feedback session conducted after the `v0.1.0` MVP baseline (`214f903`), following the same simulated-client persona established in `docs/elicitation-1-interview.md`.
> **Date:** 2026-12-25 (Day 5)
> **Facilitator:** Abdul Samet Küçük (`RES-18`)
> **Simulated Client Role:** Campus Library & Laboratory Operations Coordinator
> **Handoff Recipients:** Muhammet Topcu (`RES-19` `docs/change-log.md` & `RES-14` `TDD-6`), Emir Karaduman (`RES-17` technical DB/API impact verification)

---

## 1. Checkpoint Context
Following the `v0.1.0` MVP walkthrough (availability query, booking with concurrency protection, owner/admin cancellation, and administrator filtering/room status management), the simulated client confirmed that core MVP workflows meet initial expectations and requested **two targeted policy changes** prior to `v0.2.0` to address real campus operational risks:
1. Unsupervised student self-booking of high-value laboratory rooms (`CR-01`).
2. Last-minute student cancellations leaving study rooms and labs unusable right before a slot starts (`CR-02`).

---

## 2. Approved Change Requests

### CR-01 — Laboratory Reservation Approval Workflow (`PENDING_APPROVAL`)
* **Decision:** **APPROVED** for `v0.2.0` (`RES-14` / `TDD-6`)
* **Change Type:** Functional rule change modifying existing implemented `v0.1.0` behavior (`SYS-03`, `SYS-04`, `SYS-08`, `SYS-12`, `ReservationStatus`, Reservation State Machine).
* **Previous MVP Behavior (`v0.1.0`):** Both `STUDY_ROOM` and `LABORATORY` bookings created by a `STUDENT` immediately entered `CONFIRMED` status.
* **Approved Post-CR Behavior (`v0.2.0`):**
  1. `STUDY_ROOM` bookings continue to be created immediately as `CONFIRMED` (self-service speed preserved).
  2. `LABORATORY` bookings created by a `STUDENT` are created with status **`PENDING_APPROVAL`** instead of `CONFIRMED` (HTTP `201 Created`).
  3. While in `PENDING_APPROVAL`, the requested slot is **reserved/held** against overlapping bookings (`409 Conflict`) and excluded from available rooms to prevent double-booking races.
  4. An `ADMIN` can **approve** a `PENDING_APPROVAL` reservation (`PENDING_APPROVAL -> CONFIRMED`) or **reject** it (`PENDING_APPROVAL -> REJECTED`), with `REJECTED` immediately releasing the time slot for other users while retaining the record in admin queries.
  5. Only `ADMIN` users may invoke approval/rejection transitions; `STUDENT` attempts return `403 Forbidden`. Attempting to approve/reject a non-pending reservation returns `409 Conflict`.
* **Client Rationale:** Laboratories contain specialized equipment requiring staff oversight before access is confirmed, whereas standard study rooms do not require manual approval.

---

### CR-02 — Student 15-Minute Cancellation Cutoff Policy
* **Decision:** **APPROVED** for `v0.2.0` (`RES-14` / `TDD-6`)
* **Change Type:** Policy rule change modifying existing implemented cancellation behavior (`SYS-09`, `SYS-10`, Decision Table, and replacing/updating affected `TDD-5` test assertions).
* **Previous MVP Behavior (`v0.1.0`):** A `STUDENT` could cancel their own `CONFIRMED` reservation at any time before cancellation was attempted, regardless of proximity to `startTime`.
* **Approved Post-CR Behavior (`v0.2.0`):**
  1. A `STUDENT` may cancel their own active (`CONFIRMED` or `PENDING_APPROVAL`) reservation **only when at least 15 minutes remain before `startTime`** (evaluated against the injected `Europe/Istanbul` `Clock` bean: `now <= startTime - 15 minutes`, i.e., `15 minutes` before start is allowed, `14 minutes 59 seconds` is rejected).
  2. If a `STUDENT` attempts to cancel fewer than 15 minutes before `startTime` (or after `startTime` has passed), the system rejects the request with **`409 Conflict`** and a sanitized `ApiError` message.
  3. An **`ADMIN`** retains unconditional override authority to cancel any active reservation regardless of the 15-minute window (supporting emergency maintenance or no-show releases).
* **Client Rationale:** Prevents last-minute "phantom bookings" where a student holds a room all day and cancels minutes before the slot begins, leaving no time for other students to re-book.

---

## 3. Initial Technical & Documentation Impact Notes (for Emir & Muhammet)

| Area | Affected Artifacts |
| :--- | :--- |
| **Domain & DB** | `ReservationStatus` enum (`+ PENDING_APPROVAL`, `+ REJECTED`); overlap query must treat both `CONFIRMED` and `PENDING_APPROVAL` as blocking statuses. |
| **API Contract** | Admin decision endpoint(s) for `CR-01` (e.g., `PATCH /api/admin/reservations/{id}/approve` & `/reject`, or unified status action — to be finalized in `docs/change-log.md` and `docs/api-contract.md` by Muhammet & Emir). |
| **Existing Tests Impacted** | Existing `LABORATORY` booking tests expecting `CONFIRMED` and student cancellation tests within `< 15 min` of `startTime` must be explicitly documented as obsolete/updated in **`TDD-6`** (*Requirement Change Through Tests*). |
| **SRS & UML** | `docs/SRS.md` (`v1.1` Change History), Reservation State Diagram (`PENDING_APPROVAL`, `REJECTED`), Decision Table (cancellation authority + 15-min cutoff), and `docs/traceability-matrix.md`. |

---

## 4. Handoff Status
* **To Emir (`RES-17`):** Review DB/API impact notes in §3 and confirm endpoint signature & overlap query impact before Day 6 `TDD-6`.
* **To Muhammet (`RES-19` & `RES-14`):** Record formal impact analysis in `docs/change-log.md` (Day 5) and implement via `TDD-6` Red -> Green -> Refactor on Day 6.
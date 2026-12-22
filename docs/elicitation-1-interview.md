# Elicitation Technique #1 — Simulated Client Interview

> **Transparency Notice:** This session was conducted with a clearly identified **Simulated Client** in accordance with Section 2 and Section 3 of the course project guide. No statements below are presented as evidence from a real university office.

## 1. Session Metadata
- **Technique:** Structured Stakeholder Interview (Direct Interaction — Elicitation #1)
- **Date:** 2026-12-22
- **Interviewer:** Samet (Requirements & Process Coordinator)
- **Simulated Client Role:** University Library & Academic Laboratory Operations Coordinator (role-played by `Muhammet Topcu(Role-playing Simulated Client)`)
- **Context:** Initial requirements elicitation for the Study Room and Laboratory Reservation MVP (`RES-4`), focusing on room availability, booking rules, conflict/concurrency handling, cancellation authority, and administrative controls.

---

## 2. Interview Questions, Responses & Analysis Findings

| # | Question Focus & Prompt | Simulated Client Response | Key Finding / Implication |
| :---: | :--- | :--- | :--- |
| **Q1** | **Operating Window & Session Length:** What hours are study rooms and labs open, and how long can a student reserve a room? | "Rooms operate from **08:00 to 20:00** on the same day. Sessions shorter than **30 minutes** are impractical, and sessions longer than **2 hours (120 minutes)** let one group block a room unfairly." | Hard validation boundaries required: `08:00–20:00` same-day window and `30–120` minute duration (`endTime > startTime`). |
| **Q2** | **Availability Discovery:** What information do students need before choosing a room? | "Students need to see the room catalog (code like `SR-101` or `LAB-201`, type, capacity) and check which **active** rooms are free for a specific date and time interval." | System must expose room listing and an availability query filtered by `date`, `start`, and `end`, excluding inactive rooms and occupied slots. |
| **Q3** | **Overlap & Back-to-Back Transitions:** If Room A is booked from 10:00–11:00, what happens if someone requests 10:30–11:30 or 11:00–12:00? | "Overlapping bookings like 10:30–11:30 must be strictly rejected. At first I wondered if we needed a gap between groups, but during exam weeks we cannot waste 15 minutes per hour—so **11:00–12:00 right after 10:00–11:00 should be allowed**." | Strict half-open interval overlap check (`start1 < end2 && start2 < end1`); adjacent intervals are valid. *(See Ambiguity #1 below.)* |
| **Q4** | **Simultaneous Competing Requests:** During peak hours, two students often click "Book" for the same room at the exact same second. How should that behave? | "Never allow double booking. Exactly **one** student gets the reservation, and the second student must receive a clear conflict error so they can pick another room." | Concurrency control at the persistence/transaction layer is mandatory; second request returns a conflict error (`409`). |
| **Q5** | **Cancellation Authority & Slot Reuse:** Who is allowed to cancel a reservation, and what happens to the time slot afterward? | "A student may cancel **only their own** reservation. An **Administrator** must be able to cancel **any** reservation for policy or emergency reasons. Another student must never cancel someone else's booking. Once cancelled, the slot must become immediately bookable again." | Role- and ownership-based authorization (`403 Forbidden` for unauthorized attempts, `404 Not Found` for missing IDs) plus immediate slot release. |
| **Q6** | **Administrator Oversight & Maintenance:** What does the Library/Lab Admin need to manage daily operations and departmental maintenance requests? | "Admins need to view and filter all reservations (by room, status, or date), cancel bookings if needed, and temporarily **deactivate** a room when the Academic Department Coordinator schedules lab prep or maintenance—preventing any new bookings while inactive." | Admin-only endpoints (`403` for `STUDENT`) for filtered listing and room active/inactive toggling; inactive rooms reject new reservations (`409`). |
| **Q7** | **Lab Approval vs. Instant Booking & Integrations:** Do labs need manual approval right away, and do you need Google Calendar sync or recurring weekly bookings? | "The Academic Department Coordinator would eventually like manual approval or quotas for labs, and some students asked for recurring bookings and calendar sync. However, for our first working release, keep bookings simple and instant, and **defer calendar sync and recurring bookings** so we get a reliable core first." | Instant confirmation (`CONFIRMED`) for MVP baseline; external calendar sync and recurring bookings explicitly deferred. Lab approval/quota logged as an open policy candidate for post-MVP review. *(See Conflict #1 below.)* |

---

## 3. Resolved Ambiguities & Stakeholder Conflicts

### Resolution 1 — Ambiguity: "No Collisions at Room Transitions" (Adjacent Slots vs. Buffer Gap)
- **Initial Ambiguous Statement:** The simulated client initially requested that *"groups should not collide or interfere during transitions,"* which could mean either (a) rejecting touching intervals via a mandatory 15-minute cleaning buffer, or (b) allowing exact back-to-back bookings (`10:00–11:00` and `11:00–12:00`).
- **Analysis & Clarification:** Requiring an automatic buffer reduces effective capacity by up to 20% during exam weeks and complicates fixed hourly slots.
- **Decision & Rationale:** **Adjacent slots are explicitly allowed** (`start1 < end2 && start2 < end1`). When cleaning or lab preparation actually requires a blocked window, the Administrator temporarily sets the room to `inactive` (`PATCH /api/admin/rooms/{id}/status`).
- **Impact:** Directly anchors overlap boundary tests (`10:00–11:00` vs. `10:30–11:30` rejected; `10:00–11:00` vs. `11:00–12:00` allowed).

### Resolution 2 — Stakeholder Conflict: Student Flexibility vs. Fair Access & Department Lab Governance
- **Conflicting Expectations:**
  - **University Students** want long, unrestricted study sessions (3–4 hours) and instant self-service booking for both study rooms and laboratories.
  - **Academic Department Coordinator** (indirectly affected stakeholder) wants tighter control over laboratories (shorter caps and potentially manual approval) so coursework labs are not monopolized.
  - **Library / Lab Administrator** (system operator) wants fair access without heavy manual approval overhead in the first release.
- **Negotiated Resolution:**
  1. Cap every single reservation at **30–120 minutes** within **08:00–20:00** to balance student study needs with fair turnover.
  2. Use **instant confirmation (`CONFIRMED`)** across both `STUDY_ROOM` and `LABORATORY` in the initial MVP to avoid operational bottlenecks.
  3. Preserve the `RoomType` distinction (`STUDY_ROOM` vs. `LABORATORY`) and room deactivation control in the domain model so stricter lab rules (such as an approval step or booking quota) can be introduced cleanly if client feedback later demands it.

---

## 4. Assumptions & Open Questions

### Explicit Assumptions
- **A-01 (Single Timezone & Same-Day Booking):** All reservations occur on a single calendar day in campus local time (`Europe/Istanbul`); overnight reservations crossing midnight are not supported.
- **A-02 (Simulated Authentication):** Real university SSO/LDAP is out of scope; user identity and role are supplied via simulated HTTP headers (`X-User-Id` and `X-User-Role` with values `STUDENT` or `ADMIN`) as frozen in `docs/api-contract.md`.
- **A-03 (Synthetic Data):** All rooms (`SR-101`, `LAB-201`, etc.) and student IDs are synthetic; no real personal data is stored.

### Open Questions (Logged for Independent Review / Future Client Checkpoint)
- **OQ-01:** After evaluating the initial MVP, will the Academic Department Coordinator require a `PENDING_APPROVAL` step or daily booking quota specifically for `LABORATORY` rooms? *(Deferred to Day 5 client feedback checkpoint.)*
- **OQ-02:** Should students be restricted from cancelling a reservation within the last few minutes before its start time? *(Deferred to Day 5 client feedback checkpoint.)*
- **OQ-03:** When an Admin deactivates a room (`active = false`), should existing future reservations be automatically cancelled or kept for manual admin review? *(To be clarified during Day 2 Independent Requirement Review.)*

---

## 5. Requirement Candidates Derived from Interview
> **Note:** Listing a candidate here does **not** mean it is approved. All candidates below enter **Day 2 Step 2 (Independent Requirement Review)** for validity, consistency, completeness, and verifiability checks before promotion into `docs/SRS.md`.

| Candidate ID | Candidate Statement | Source | Proposed Classification | Initial Status | Target Allocation |
| :---: | :--- | :---: | :--- | :---: | :---: |
| **CAND-01** | Users can list rooms and query active available rooms for a given date and time interval (`end > start`). | Q2 | Functional (User/System) | Candidate — Pending Review | `UR-01`, `SYS-05` |
| **CAND-02** | Booking requests outside `08:00–20:00` or spanning multiple days must be rejected (`400`). | Q1, A-01 | Functional (System / Domain Rule) | Candidate — Pending Review | `SYS-01` |
| **CAND-03** | Booking requests with duration `< 30` min, `> 120` min, or `end <= start` must be rejected (`400`). | Q1 | Functional (System / Domain Rule) | Candidate — Pending Review | `SYS-02` |
| **CAND-04** | Active overlapping reservations for the same room must be rejected (`409`), while adjacent slots (`10:00–11:00` & `11:00–12:00`) must be allowed. | Q3, Res-1 | Functional (System / Domain Rule) | Candidate — Pending Review | `UR-02`, `SYS-06` |
| **CAND-05** | Under simultaneous competing requests for the same room and overlapping slot, exactly one succeeds (`201`) and the other receives `409 Conflict`. | Q4 | Functional & Reliability (System) | Candidate — Pending Review | `SYS-03`, `SYS-04` |
| **CAND-06** | Booking a non-existent room returns `404`; booking an inactive room returns `409`. | Q2, Q6 | Functional (System) | Candidate — Pending Review | `SYS-07` |
| **CAND-07** | Reservation owners and Admins can cancel an active reservation (`CANCELLED`), immediately releasing the slot; other students receive `403`, missing IDs return `404`. | Q5 | Functional (User/System) | Candidate — Pending Review | `UR-03`, `SYS-09`, `SYS-10`, `SYS-11` |
| **CAND-08** | Admins can list and filter reservations (`roomId`, `status`, `date`) and toggle room `active` status; non-admins receive `403`. | Q6 | Functional (User/System) | Candidate — Pending Review | `UR-04`, `UR-05`, `SYS-08`, `SYS-12` |
| **CAND-09** | Non-functional targets for availability/booking response time, concurrency correctness, health endpoint responsiveness, and coverage/maintainability must be quantified. | Q4, Q6 | Non-Functional (`NFR-01..04`) | Candidate — Pending Review | Emir (`NFR-01..04`) |
| **CAND-10** | Organizational development requirement: all core rules must be verified via TDD Red–Green–Refactor cycles, peer review, and automated CI checks. | Course Guide | Organizational (Non-Product) | Candidate — Pending Review | `SRS.md` Process Constraints |
| **CAND-11** | External calendar synchronization (Google Calendar / Outlook). | Q7 | Functional | **Deferred (Out of Scope)** | Deferred list |
| **CAND-12** | Complex recurring weekly reservations for the entire semester. | Q7 | Functional | **Deferred (Out of Scope)** | Deferred list |
| **CAND-13** | Mandatory approval workflow (`PENDING_APPROVAL`) or daily quota for laboratories. | Q7, OQ-01 | Functional | **Deferred / Watchlist** | Potential `CR-01` |
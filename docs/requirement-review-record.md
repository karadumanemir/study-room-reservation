# Independent Requirement Review Record

> **Transparency Notice:** This independent review was conducted with an external peer / agreed role-player in accordance with Section 2 and Section 3 of the course project guide. All issues, revisions, and rejections below reflect actual review decisions used to establish the `SRS.md` v1.0 baseline.

## 1. Review Metadata
- **Work Item:** `RES-4` (Day 2 — Step 2)
- **Date:** 2026-12-22
- **Facilitator:** Samet (Requirements & Process Coordinator)
- **Team Participant(s):** Muhammet (SRS & Modeling Lead — contributed Elicitation #2 findings)
- **Independent Reviewer:** `Mehmet Balcı` — `Peer Student from Another SWE Project Team`
- **Artifacts Reviewed:**
  - `docs/elicitation-1-interview.md` (`CAND-01`–`CAND-13`, `OQ-01`–`OQ-03`)
  - Elicitation #2 findings (`docs/elicitation-2-document-analysis.md` — Muhammet)
  - `docs/api-contract.md` (fixed endpoints, enums, status codes)
  - Draft `SYS-01`–`SYS-04` and `NFR-01`–`NFR-04` (Emir)

---

## 2. Quality Criteria Checklist (Course Guide Section 3)

| Criterion | Check Performed | Result | Related Issue(s) Logged |
| :--- | :--- | :---: | :--- |
| **Validity** | Do requirements reflect actual client/stakeholder needs (`Library/Lab Admin`, `Student`, `Academic Dept. Coordinator`) without gold-plating? | Passed with revisions | `REV-05` |
| **Consistency** | Do all candidates align with `docs/api-contract.md` (HTTP status codes, `08:00–20:00`, `30–120` min, headers) with zero internal contradictions? | Passed with revisions | `REV-02`, `REV-03` |
| **Completeness** | Are boundary values, error outcomes, inactive rooms, and open questions (`OQ-03`) explicitly specified? | Passed with revisions | `REV-01`, `REV-02` |
| **Realism** | Can all approved requirements be built, TDD-tested, and Dockerized by 3 students before Code Freeze (`2026-12-28`)? | Passed | `CAND-11`, `CAND-12`, `CAND-13` deferred |
| **Verifiability** | Can every functional requirement be tested with concrete Given–When–Then cases and every NFR with observable metrics/thresholds? | Passed with revisions | `REV-04` |
| **Comprehensibility** | Is mandatory language (`shall` / `must`) clear and free of ambiguous words like "fast", "flexible", or "secure"? | Passed with revisions | `REV-04`, `REV-06` |
| **Traceability** | Does every candidate trace back to an elicitation source and forward to a unique `UR`/`SYS`/`NFR` ID and Jira work item? | Passed | Section 4 Disposition Table |

---

## 3. Issues Identified & Decisions Taken (Including Early Test-Case Analysis)

| Issue ID | Source / Target | Quality Dimension | Issue Found During Review | Resolution / Decision | Impacted Artifact(s) |
| :---: | :--- | :--- | :--- | :--- | :--- |
| **REV-01** | `OQ-03` / `CAND-08` (`SYS-08`, `SYS-12`) | Completeness | Room deactivation behavior was undefined: if an Admin sets `active = false`, it was unclear whether existing `CONFIRMED` future reservations should auto-cancel or remain for admin review. | **Decided:** Deactivating a room (`active = false`) blocks all **new** reservations (`409 Conflict`) and excludes the room from `GET /api/rooms/available`, while **preserving existing reservations** so the Admin can inspect and selectively cancel them via the Admin View. Prevents unintended mass data loss. | `SYS-07`, `SYS-08`, `SYS-12`, `RES-10` |
| **REV-02** | `CAND-01`, `CAND-06` (`SYS-05`, `SYS-07`) | Consistency & Completeness | Initial wording did not separate missing room IDs from inactive rooms or invalid query parameters (`end <= start` on availability search), creating test-case ambiguity. | **Revised:** Explicitly aligned error outcomes with `docs/api-contract.md`: invalid date/time format or `end <= start` -> `400 Bad Request`; non-existent room ID -> `404 Not Found`; inactive room or overlapping active booking -> `409 Conflict`. | `SYS-05`, `SYS-06`, `SYS-07`, Form Spec #1 |
| **REV-03** | `CAND-07` (`SYS-09`, `SYS-11`) | Completeness (Boundary / State) | Early test-case walk-through revealed an unaddressed edge case: what happens if a user tries to cancel an already `CANCELLED` reservation, or if a student books a slot whose previous reservation was `CANCELLED`? | **Revised:** Clarified that overlap checks and availability queries ignore `CANCELLED` reservations (immediate slot release), and attempting to cancel an already `CANCELLED` or `COMPLETED` reservation must be explicitly handled as an invalid state transition (`400` or `409`) documented in the State diagram and Form Spec #2. | `SYS-09`, `SYS-11`, Form Spec #2, State Diagram |
| **REV-04** | `CAND-09` (`NFR-01`–`NFR-04`) | Verifiability & Comprehensibility | Early NFR candidate wording ("fast response", "reliable concurrency") lacked measurable workload, dataset size, and environment conditions. | **Revised:** Required all 4 NFRs (owned by Emir) to specify exact metric, threshold (e.g., p95 latency in ms, 0 double-bookings under N concurrent threads, `/actuator/health` `200 OK` response, ≥80% JaCoCo line coverage on `service/`), synthetic dataset size, and execution environment. | `NFR-01`–`NFR-04` in `docs/SRS.md` |
| **REV-05** | `CAND-10` & Elicitation #2 UI wishes | Validity & Classification | Reviewer flagged two risks: (a) mixing organizational process requirements (TDD/CI/review) into functional product requirements, and (b) subtle UI polish ideas from wireframe analysis (e.g., color-coded calendar grid, email reminders) creeping into MVP scope. | **Decided:** (a) Separate `CAND-10` into an explicit **Organizational / Process Constraints** section in `SRS.md` rather than counting it toward product functional requirements. (b) **Reject** email notifications and rich calendar UI from MVP; keep API-first core scope focused on the 5 core capabilities. | `docs/SRS.md` (Section: Organizational Constraints & Out of Scope) |
| **REV-06** | `CAND-04` (`SYS-06`) | Comprehensibility & Verifiability | Phrase "non-overlapping slots" could still be misread as `start1 <= end2 && start2 <= end1`, which would wrongly reject adjacent slots (`10:00–11:00` and `11:00–12:00`). | **Revised:** Mandated explicit strict inequality `start1 < end2 && start2 < end1` and paired boundary acceptance criteria (`10:30–11:30` rejected; `11:00–12:00` allowed) in `SYS-06` and Form Spec #1. | `SYS-06`, Form Spec #1, `RES-7` (`TDD-3`) |

---

## 4. Requirement Candidate Disposition & Validated Baseline Allocation

> **Traceability Rule:** Every approved or revised candidate below maps to fixed requirement IDs (`UR-01`–`UR-06`, `SYS-01`–`SYS-12`, `NFR-01`–`NFR-04`) to prevent overlap across team members in Day 2 Step 3.

| Candidate ID | Source | Decision | Rationale | Assigned SRS ID(s) | Author (Day 2 Step 3) | Linked Jira / TDD |
| :---: | :---: | :---: | :--- | :--- | :---: | :---: |
| **CAND-01** | Elicitation #1 (Q2) | **Revised** | Added `400` invalid range handling and inactive-room exclusion (`REV-02`). | `UR-01`, `SYS-05` | Muhammet (`UR`), Samet (`SYS`) | `RES-7` (`TDD-3`) |
| **CAND-02** | Elicitation #1 (Q1) | **Approved** | Clear hard boundary (`08:00–20:00`, same calendar day). | `UR-02`, `SYS-01` | Muhammet (`UR`), Emir (`SYS`) | `RES-6` (`TDD-1`) |
| **CAND-03** | Elicitation #1 (Q1) | **Approved** | Clear duration boundary (`30–120` min, `endTime > startTime`). | `UR-02`, `SYS-02` | Muhammet (`UR`), Emir (`SYS`) | `RES-6` (`TDD-1`) |
| **CAND-04** | Elicitation #1 (Q3) | **Revised** | Locked strict `<` formula & adjacent slot boundary cases (`REV-06`). | `UR-02`, `SYS-06` | Muhammet (`UR`), Samet (`SYS`) | `RES-7` (`TDD-3`) |
| **CAND-05** | Elicitation #1 (Q4) | **Approved** | Core concurrency & atomic persistence rule (`201` vs. `409`). | `UR-06`, `SYS-03`, `SYS-04` | Muhammet (`UR`), Emir (`SYS`) | `RES-9` (`TDD-2`) |
| **CAND-06** | Elicitation #1 (Q2, Q6) | **Revised** | Split missing room (`404`) vs. inactive room (`409`) (`REV-01`, `REV-02`). | `SYS-07` | Samet | `RES-7`, `RES-10` |
| **CAND-07** | Elicitation #1 (Q5) | **Revised** | Added already-cancelled state transition check (`REV-03`). | `UR-03`, `SYS-09`, `SYS-10`, `SYS-11` | Muhammet | `RES-8` (`TDD-5`) |
| **CAND-08** | Elicitation #1 (Q6) | **Revised** | Clarified room deactivation preserves existing bookings (`REV-01`) + query filters (`roomId`, `status`, `date`). | `UR-04`, `UR-05`, `SYS-08`, `SYS-12` | Samet (`SYS-08`), Muhammet (`UR`, `SYS-12`) | `RES-10` (`TDD-4`) |
| **CAND-09** | Elicitation #1 (Q4, Q6) | **Revised** | Quantified into 4 measurable NFRs with test conditions (`REV-04`). | `NFR-01`–`NFR-04` | Emir | Day 6 NFR checks |
| **CAND-10** | Course Guide | **Revised** | Moved to Organizational / Process Constraints (`REV-05`). | Process Constraints | Muhammet (`SRS.md`) | `RES-1`, `RES-2` |
| **CAND-11** | Elicitation #1 (Q7) | **Rejected / Deferred** | External calendar sync exceeds 6-week/12-day MVP boundary. | Deferred Features | Muhammet (`SRS.md`) | Out of Scope |
| **CAND-12** | Elicitation #1 (Q7) | **Rejected / Deferred** | Recurring weekly reservations add excessive edge-case complexity for MVP. | Deferred Features | Muhammet (`SRS.md`) | Out of Scope |
| **CAND-13** | Elicitation #1 (Q7, OQ-01) | **Deferred (Watchlist)** | Keep `RoomType.LABORATORY` and `PENDING_APPROVAL` enum ready; activate only if approved on Day 5 client checkpoint. | Potential `CR-01` | Muhammet (`change-log.md`) | Day 5–6 (`TDD-6`) |
| **E2-CAND-01** | Elicitation #2 (Muhammet) | **Rejected** | Email reminders and color-coded calendar grid from wireframe analysis exceed MVP boundary (`REV-05`). | Out of Scope | Muhammet | N/A |
| **E2-CAND-02** | Elicitation #2 (Muhammet) | **Approved** | Standardized room code (`SR-101`, `LAB-201`), room type (`STUDY_ROOM`/`LABORATORY`), and capacity visibility from facility policy and wireframe walkthrough. | `UR-01`, `SYS-05` | Muhammet (`UR`), Samet (`SYS`) | `RES-4`, `RES-7` |

---

## 5. Sign-Off & Next Step
- **Baseline Status:** Validated for Day 2 Step 3 specification writing (`UR-01..06`, `SYS-01..12`, `NFR-01..04`, Form-Based Specs #1–2, Decision Table).
- **Remaining Open Questions Carried to Day 5 Client Checkpoint:** `OQ-01` (lab approval/quota — potential `CR-01`) and `OQ-02` (cancellation cutoff window — potential `CR-02`).
- **Closed Open Question:** `OQ-03` closed via `REV-01`.
# JaCoCo Code Coverage Report (Day 6 — Post-`CR-01`/`CR-02` & AT #1–#3)

| Field | Value |
| :--- | :--- |
| **Work Item** | `RES-30` (`Implement Acceptance Test #3 (cancellation & CR-01/CR-02 journey) and archive >=80% JaCoCo coverage report`) |
| **Report Date** | `2026-12-26` (Day 6) |
| **Base Commit SHA (`main`)** | `ab9ec7f` (Merge PR #27 & PR #28; pre-`v0.2.0` candidate) |
| **Coverage Tool** | JaCoCo Maven Plugin `0.8.12` (`prepare-agent`, `report`, `check`) |
| **Build & Verify Command** | `.\mvnw.cmd clean verify` (Windows 11, JDK 21.0.13.1, Spring Boot `4.2.1`) |
| **Automated CI Gate** | `pom.xml` (`jacoco-check`, `verify` phase): `BUNDLE` `LINE COVEREDRATIO >= 0.80` (enforced by `.github/workflows/ci.yml` `./mvnw -B clean verify`) |
| **Test Suite Result** | **`127 / 127` passing** (`0` failures, `0` errors, `0` skipped) — `All coverage checks have been met.` (`BUILD SUCCESS`) |
| **Raw Artifacts** | [`docs/evidence/jacoco-summary.csv`](./jacoco-summary.csv), [`docs/evidence/at3-pass.txt`](./at3-pass.txt) |

---

> **Transparency & Integrity Notice (`ORG-03`, `ORG-04`, Course Guide §7):**  
> **Zero exclusions** are configured in `pom.xml`. The automated `>= 80%` line-coverage gate evaluates the **entire unfiltered production bundle** (`31` compiled classes across `7` packages), including the JVM entry point (`ReservationApplication.main`), JPA entity boilerplate, and fallback error handlers. Coverage figures below are computed directly from the machine-generated `target/site/jacoco/jacoco.csv` artifact archived verbatim at `docs/evidence/jacoco-summary.csv` without manipulation or assertion-free tests. As noted in the course guide, coverage is a baseline signal rather than proof of correctness; business rules are additionally verified by boundary, concurrency, authorization, and acceptance tests (`TDD-1`–`TDD-6`, `IT #1`–`#3`, `AT #1`–`#3`).

---

## 1. Scope, Methodology & Exclusions

1. **Automated CI Gate Scope (`BUNDLE`, Unfiltered):**
   - Evaluates all `31` compiled classes under `src/main/java/com/campus/reservation/**` (including nested `CallerIdentity` record types) against `LINE COVEREDRATIO >= 0.80` during the Maven `verify` phase.
   - Configured in `pom.xml` under `jacoco-maven-plugin:0.8.12` (`<id>jacoco-check</id>`) and executed on every Pull Request and push via `.github/workflows/ci.yml`.
2. **Primary Course Target Scope (Core Business Logic — `com.campus.reservation.service`):**
   - Covers all `8` classes/nested records enforcing opening hours (`08:00–20:00`), booking duration (`30–120` min), interval overlap & adjacent-slot rules, `PESSIMISTIC_WRITE` locking, `CR-01` laboratory approval workflow (`PENDING_APPROVAL`/`REJECTED`), cancellation authorization & `CR-02` 15-minute student cutoff, room availability filtering, and administrative reservation querying/room status management.
3. **Exclusions:**
   - **None** (`<excludes>` is not used in `pom.xml`).
   - Spring Data JPA repository interfaces (`RoomRepository`, `ReservationRepository`) produce no concrete bytecode in `target/classes` and are therefore naturally absent from JaCoCo instrumentation; their JPQL queries and `PESSIMISTIC_WRITE` locks are exercised against H2 in `DomainRepositorySmokeTest`, `ReservationConcurrencyIntegrationTest`, `ReservationBookingConcurrencyIntegrationTest`, `ChangeRequestTdd6IntegrationTest`, and `CoreUserJourneysAcceptanceTest` / `CancellationAndChangeRequestAcceptanceTest`.
4. **Measurement Method:**
   - Executed clean build, full JUnit 5 + Spring Boot + MockMvc + H2 test suite (`127` tests), JaCoCo CSV/HTML/XML report generation, packaging, and automated `jacoco-check` gate in a single `.\mvnw.cmd clean verify` run.
   - Exact stdout/stderr log archived in `docs/evidence/at3-pass.txt` (UTF-8 without BOM); CSV copied verbatim to `docs/evidence/jacoco-summary.csv`.
   - Percentages rounded to 2 decimal places as `covered / (covered + missed) × 100`.

---

## 2. Executive Summary (Overall Bundle vs. Core `service/` Scope)

| Scope | Classes | Line Coverage | Branch Coverage | Instruction Coverage | Method Coverage | Complexity Coverage | Target (`>= 80%` Line) |
| :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| **Overall Bundle (Unfiltered CI Gate)** | `31` | **`91.74%`** (`333 / 363`, `30` missed) | **`92.16%`** (`94 / 102`, `8` missed) | **`92.41%`** (`1,425 / 1,542`, `117` missed) | **`88.10%`** (`111 / 126`, `15` missed) | **`87.57%`** (`155 / 177`, `22` missed) | **PASS** (`+11.74 pp`) |
| **Core Business Logic (`com.campus.reservation.service`)** | `8` | **`100.00%`** (`184 / 184`, `0` missed) | **`97.83%`** (`90 / 92`, `2` missed) | **`100.00%`** (`821 / 821`, `0` missed) | **`100.00%`** (`45 / 45`, `0` missed) | **`97.80%`** (`89 / 91`, `2` missed) | **PASS** (`+20.00 pp`) |

---

## 3. Per-Package Coverage Breakdown

| Package | Classes | Lines (`Covered / Total`, `%`) | Branches (`Covered / Total`, `%`) | Instructions (`Covered / Total`, `%`) | Methods (`Covered / Total`, `%`) |
| :--- | :---: | :---: | :---: | :---: | :---: |
| `com.campus.reservation.service` | `8` | `184 / 184` (`100.00%`) | `90 / 92` (`97.83%`) | `821 / 821` (`100.00%`) | `45 / 45` (`100.00%`) |
| `com.campus.reservation.controller` | `7` | `45 / 45` (`100.00%`) | `1 / 2` (`50.00%`) | `200 / 201` (`99.50%`) | `17 / 17` (`100.00%`) |
| `com.campus.reservation.dto` | `3` | `18 / 18` (`100.00%`) | `0 / 0` (`N/A`) | `85 / 85` (`100.00%`) | `5 / 5` (`100.00%`) |
| `com.campus.reservation.config` | `1` | `3 / 3` (`100.00%`) | `0 / 0` (`N/A`) | `10 / 10` (`100.00%`) | `3 / 3` (`100.00%`) |
| `com.campus.reservation.exception` | `6` | `26 / 34` (`76.47%`) | `1 / 4` (`25.00%`) | `130 / 199` (`65.33%`) | `15 / 20` (`75.00%`) |
| `com.campus.reservation.domain` | `5` | `56 / 76` (`73.68%`) | `2 / 4` (`50.00%`) | `176 / 218` (`80.73%`) | `25 / 34` (`73.53%`) |
| `com.campus.reservation` (root) | `1` | `1 / 3` (`33.33%`) | `0 / 0` (`N/A`) | `3 / 8` (`37.50%`) | `1 / 2` (`50.00%`) |
| **Total (`BUNDLE`)** | **`31`** | **`333 / 363` (`91.74%`)** | **`94 / 102` (`92.16%`)** | **`1,425 / 1,542` (`92.41%`)** | **`111 / 126` (`88.10%`)** |

---

## 4. Core Business Logic (`com.campus.reservation.service`) — Per-Class Breakdown

| Class | Lines (`Covered / Total`, `%`) | Branches (`Covered / Total`, `%`) | Instructions (`Covered / Total`, `%`) | Methods (`Covered / Total`, `%`) |
| :--- | :---: | :---: | :---: | :---: |
| `AdminService` | `43 / 43` (`100.00%`) | `21 / 22` (`95.45%`) | `203 / 203` (`100.00%`) | `10 / 10` (`100.00%`) |
| `ReservationCancellationService` | `33 / 33` (`100.00%`) | `18 / 18` (`100.00%`) | `147 / 147` (`100.00%`) | `8 / 8` (`100.00%`) |
| `ReservationCancellationService.CallerIdentity` | `1 / 1` (`100.00%`) | `0 / 0` (`N/A`) | `9 / 9` (`100.00%`) | `1 / 1` (`100.00%`) |
| `ReservationOverlapValidator` | `17 / 17` (`100.00%`) | `6 / 6` (`100.00%`) | `70 / 70` (`100.00%`) | `4 / 4` (`100.00%`) |
| `ReservationService` | `35 / 35` (`100.00%`) | `17 / 18` (`94.44%`) | `163 / 163` (`100.00%`) | `6 / 6` (`100.00%`) |
| `ReservationService.CallerIdentity` | `1 / 1` (`100.00%`) | `0 / 0` (`N/A`) | `9 / 9` (`100.00%`) | `1 / 1` (`100.00%`) |
| `ReservationTimeValidator` | `31 / 31` (`100.00%`) | `18 / 18` (`100.00%`) | `121 / 121` (`100.00%`) | `8 / 8` (`100.00%`) |
| `RoomService` | `23 / 23` (`100.00%`) | `10 / 10` (`100.00%`) | `99 / 99` (`100.00%`) | `7 / 7` (`100.00%`) |
| **Core Package Total** | **`184 / 184` (`100.00%`)** | **`90 / 92` (`97.83%`)** | **`821 / 821` (`100.00%`)** | **`45 / 45` (`100.00%`)** |

---

## 5. Honest Analysis of Uncovered Lines & Branches

All `30` missed lines, `8` missed branches, and `15` missed methods across the unfiltered `31`-class bundle are accounted for below (sourced from `target/site/jacoco/jacoco.xml`):

| Location | Missed Lines | Missed Branches | Missed Methods | Explanation & Impact |
| :--- | :---: | :---: | :---: | :--- |
| `com.campus.reservation.domain.Room` (lines 60–85) | `8` | `0` | `4` | Unused JPA mutators (`setCode`, `setName`, `setType`, `setCapacity`); only `setActive` is mutated in production (`SYS-12`). |
| `com.campus.reservation.domain.Reservation` (lines 62–66, 83–124) | `12` | `2` | `5` | `5` unused JPA setters (`setRoomId`, `setUserId`, `setStartTime`, `setEndTime`, `setCreatedAt`) plus `2` defensive null-check fallback branches in `@PrePersist onCreate()` because the parameterized constructor always populates `createdAt` and `status`. |
| `com.campus.reservation.exception.GlobalExceptionHandler` (lines 50–53, 77, 85, 91–92, 96) | `8` | `3` | `5` | Secondary/defensive error handlers not triggered during normal API flows: `handleValidation` (`MethodArgumentNotValidException`, `4` lines, `2` branches), `handleMissingParam` (`1` line), `handleIllegalArgument` (`1` line), `handleUnexpected` HTTP `500` fallback (`2` lines), and the non-`4xx` false branch of `if (status.is4xxClientError())` at line 96 (`1` branch). |
| `com.campus.reservation.ReservationApplication` (`main`) | `2` | `0` | `1` | Spring Boot JVM entry point (`SpringApplication.run(...)`); `@SpringBootTest` loads the application context directly without invoking `main(String[])`. |
| `com.campus.reservation.controller.AdminController` (line 51) | `0` | `1` | `0` | Null-body branch of `(request != null) ? request.active() : null` in `updateRoomStatus`; empty-string/invalid-JSON bodies hit `HttpMessageNotReadableException` (`400`) instead, while `{}` produces a non-null record with `active == null`. |
| `com.campus.reservation.service.AdminService` (line 119) | `0` | `1` | `0` | `1` of `8` boolean sub-branches in `requireAdmin`'s 4-way null/blank guard (`rawUserId == null \|\| rawUserId.isBlank() \|\| rawUserRole == null \|\| rawUserRole.isBlank()`); all functional authorization paths are covered. |
| `com.campus.reservation.service.ReservationService` (line 99) | `0` | `1` | `0` | `1` of `8` boolean sub-branches in `authenticateCaller`'s identical 4-way null/blank guard; all functional authentication paths are covered. |
| **Total Missed** | **`30`** | **`8`** | **`15`** | Matches `BUNDLE` totals exactly (`363 - 333 = 30`, `102 - 94 = 8`, `126 - 111 = 15`). |

No artificial tests were added solely to cover unused JPA setters or `ReservationApplication.main`. Adding a unit check for the remaining blank/null header permutations and `MethodArgumentNotValidException` / `MissingServletRequestParameterException` handlers would be optional hardening without affecting core business correctness.

---

## 6. Verification & Reproducibility

Reproduce both the full test suite (including `AT #1`–`AT #3` and `NFR-01`–`NFR-04`) and this exact coverage check locally or in CI:

```powershell
# Windows (PowerShell)
.\mvnw.cmd clean verify
```

```bash
# Linux / macOS / GitHub Actions CI
./mvnw -B clean verify
```

Generated local HTML report path: `target/site/jacoco/index.html` (gitignored build output).  
Archived repository evidence:
- [`docs/evidence/at3-pass.txt`](./at3-pass.txt) — full Maven `clean verify` log (`127/127` passing, `All coverage checks have been met.`, `BUILD SUCCESS`).
- [`docs/evidence/jacoco-summary.csv`](./jacoco-summary.csv) — raw per-class JaCoCo `0.8.12` counters copied verbatim from `target/site/jacoco/jacoco.csv`.

*(During the same verification run, `NfrVerificationIntegrationTest` also recorded `[NFR-01]` GET p95 = `34.27 ms` / POST p95 = `19.91 ms` / `0` `5xx`, `[NFR-02]` `1×201` + `9×409` under `10` threads, `[NFR-03]` `/actuator/health` p95 = `7.83 ms`, and `[NFR-04]` `15/15` unauthorized calls rejected with `403` and `0` stack-trace leaks.)*

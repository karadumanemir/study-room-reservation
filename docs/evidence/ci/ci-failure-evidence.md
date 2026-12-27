# CI Pipeline Failure & Recovery Evidence (`RES-21`)

| Field | Value |
| :--- | :--- |
| **Work Item** | `RES-21` — Docker Compose Setup, `SETUP.md`, and Failed CI Pipeline Recovery Evidence |
| **Exercise Type** | **Controlled CI Failure Exercise** *(executed on a dedicated branch to keep `main` green)* |
| **Workflow** | `.github/workflows/ci.yml` (`CI Pipeline`) |
| **Branch** | `chore/RES-21-ci-failure-evidence` |
| **Date (UTC)** | `2026-12-27` |
| **Author** | Emir Karaduman |

---

## 1. Why a Controlled CI Failure Exercise Was Run

Earlier repository history contained three failed CI runs (`#13` on `a3a83dd`, `#47` on `fd54d1d`, and `#92` on `31272ca`) where `build-and-test` exited within 12–16 seconds before generating JUnit/JaCoCo artifacts (`Artifacts: —`). To provide complete, auditable evidence of the full CI quality gate — **test failure → `package-release` skipped → JUnit artifact uploaded on failure → green recovery with JaCoCo & JAR artifacts** — this controlled exercise was executed on an isolated branch (`chore/RES-21-ci-failure-evidence`) while keeping `main` continuously green.

---

## 2. Controlled Failure vs. Green Recovery Comparison

| Dimension | Failure Run (`#153`) | Green Recovery Run (`#154`) |
| :--- | :--- | :--- |
| **Commit** | `b9a867e` | `89a86b9` (`89a86b96ee7c4749945a77e02a87a6785a8e7991`) |
| **Commit Message** | `chore(RES-21): [CONTROLLED CI FAILURE EXERCISE] break SYS-02 MAX_DURATION to verify CI gate` | `Revert "chore(RES-21): [CONTROLLED CI FAILURE EXERCISE] break SYS-02 MAX_DURATION to verify CI gate"` |
| **Overall Status** | **Failure** (`46s` total) | **Success** (`1m 21s` total) |
| **`build-and-test` Job** | **Failed** (`38s`, exit code `1`) | **Succeeded** (`37s`) |
| **`package-release` Job** | **Skipped** (`needs: build-and-test`, `if: success()`) | **Succeeded** (`23s`) |
| **Maven Build Time** | `25.638 s` (`2026-12-27T12:21:50Z`) | `23.846 s` (`2026-12-27T12:32:48Z`) |
| **JUnit Test Results** | `Tests run: 127, Failures: 2, Errors: 0, Skipped: 0` | `Tests run: 127, Failures: 0, Errors: 0, Skipped: 0` |
| **JaCoCo Gate (`>= 80%`)** | Not reached (halted at `surefire:test`) | **Passed** (`32 classes`, `All coverage checks have been met.`) |
| **Uploaded Artifacts** | `1` (`junit-test-reports-153`) | `3` (`junit-test-reports-154`, `jacoco-coverage-154`, `reservation-app-89a86b9...`) |

---

## 3. Root Cause & Fix Summary

- **Injected Regression (`b9a867e`):** In `src/main/java/com/campus/reservation/service/ReservationTimeValidator.java`, `MAX_DURATION` (`SYS-02`) was intentionally reduced from `Duration.ofMinutes(120)` to `Duration.ofMinutes(90)`.
- **Detected Failures (`#153`):**
  1. `ReservationTimeValidatorTest.shouldAcceptOpeningBoundaryMaxDuration` (line `125`) — threw `BadRequestException: Reservation duration must be between 30 and 120 minutes.`
  2. `ReservationTimeValidatorTest.shouldAcceptClosingBoundaryMaxDuration` (line `134`) — threw `BadRequestException: Reservation duration must be between 30 and 120 minutes.`
- **Gate Enforcement Verified:**
  - `build-and-test` failed with exit code `1`.
  - `package-release` was automatically **skipped**, preventing a broken JAR from being packaged or published.
  - `Publish JUnit test results (even on failure)` (`if: always()`) uploaded `junit-test-reports-153` (`95.8 KB`) for post-failure diagnostics.
- **Recovery (`89a86b9`):** Reverted `b9a867e` (`git revert --no-edit b9a867e`), restoring `MAX_DURATION = Duration.ofMinutes(120)`. Run `#154` passed all `127/127` tests, satisfied the JaCoCo `>= 80%` line-coverage gate across `32` classes, executed `package-release`, and uploaded all `3` artifacts. Net diff to `src/` on this branch is zero.

---

## 4. Published CI Artifacts & Integrity Digests

| Run | Artifact Name | Size | SHA-256 Digest |
| :---: | :--- | :---: | :--- |
| `#153` | `junit-test-reports-153` | `95.8 KB` | `sha256:762583963e79622c4318cd48c2046b27ba0f16eda31464903ce751e51055bfb8` |
| `#154` | `junit-test-reports-154` | `95.2 KB` | `sha256:35370a334b8e23364336eb7e3c1e3b37235919336f2971647957f2d1dc0b7793` |
| `#154` | `jacoco-coverage-154` | `314 KB` | `sha256:f4b85b1469347e58edc9db616f088d199ee78969cca12b56630f29bb759dfc88` |
| `#154` | `reservation-app-89a86b96ee7c4749945a77e02a87a6785a8e7991` | `50.1 MB` | `sha256:b8473dcb57ed703db24c258dbe7bae9b4c6770ee1a14bf07a475eb41b3f8011c` |

---

## 5. Archived Evidence Files

### Failure Run (`#153`)
- Workflow summary (`build-and-test` failed, `package-release` skipped, JUnit artifact uploaded): [`ci-failure-summary.png`](./ci-failure-summary.png)
- Maven test failure output screenshot: [`ci-failure-log.png`](./ci-failure-log.png)
- Full raw `build-and-test` log: [`ci-failure-153-log.txt`](./ci-failure-153-log.txt)

![CI Failure Summary (#153)](./ci-failure-summary.png)
![CI Failure Log (#153)](./ci-failure-log.png)

### Green Recovery Run (`#154`)
- Workflow summary (`build-and-test` & `package-release` green, all 3 artifacts uploaded): [`ci-recovery-summary.png`](./ci-recovery-summary.png)
- Maven `127/127` pass, JaCoCo check & `BUILD SUCCESS` screenshot: [`ci-recovery-log.png`](./ci-recovery-log.png)
- Full raw `build-and-test` log: [`ci-recovery-154-log.txt`](./ci-recovery-154-log.txt)

![CI Recovery Summary (#154)](./ci-recovery-summary.png)
![CI Recovery Log (#154)](./ci-recovery-log.png)
# NFR-01..04 & JaCoCo Verification Summary
- Generated: 2026-12-26 14:47:23 +03:00
- Git Commit: ab9ec7f
- JaCoCo Line Coverage: 91.74% (333 covered / 363 total) [Threshold >= 80%]
- JaCoCo Branch Coverage: 92.16% (94 covered / 102 total)

## Measured NFR Metrics
- [NFR-02] Threads=10 | 201_Created=1 | 409_Conflict=9 | Persisted_Rows=1 (Threshold: 1x201, 9x409, 0 overlaps)
- [NFR-04] Unauthorized_Matrix=15/15 rejected with 403 | Unauthorized_DB_Mutations=0 | StackTrace_Leaks=0 (Threshold: 100% 403, 0 mutations, 0 leaks)
- [NFR-03] /actuator/health (10 probes) p95=4.82 ms | status=UP | details_hidden=true | /actuator/env=404 (Threshold: p95<=100 ms)
- [NFR-01] Dataset=50 rooms / 1000 reservations | GET(20 concurrent) p95=33.65 ms | POST(20 concurrent) p95=20.88 ms | 5xx=0 (Threshold: p95<=250 ms, 5xx=0)

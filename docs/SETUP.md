# Setup & Local Deployment Guide (RES-21)

Run the Study Room & Laboratory Reservation API with Docker Compose + PostgreSQL 16 (postgres:16-alpine, eclipse-temurin:21-jre-alpine) or Maven + H2.

## Quick Start
1. Copy-Item .env.example .env
2. docker compose up --build -d
3. docker compose ps
4. curl -s http://localhost:8080/actuator/health

## Seed Data & Reset
- 12 rooms seeded via src/main/resources/db/seed-postgres.sql (SR-101..SR-108, LAB-201..LAB-204).
- Clean reset: docker compose down -v && docker compose up -d (verified ~10.3s cold boot, 5.13s app start).
- Nullable admin filters (GET /api/admin/reservations) use JPA Specifications for PostgreSQL compatibility.

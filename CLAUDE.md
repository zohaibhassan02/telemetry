# Quantifeel-Lite

Sensor telemetry SaaS dashboard — a portfolio project mirroring SmartSkin
Technologies' Quantifeel product. Operators monitor industrial sensors across
production lines; readings (shock, tilt, temperature, pressure) stream in and
surface on a dashboard with time-series charts and anomaly flagging.

This is a monorepo: `backend/` (Spring Boot API), `frontend/` (React SPA),
`docker/` (infra assets), `.github/` (CI).

## Tech Stack

**Backend**
- Java 21, Spring Boot 3.x, Maven
- PostgreSQL 16, Flyway for schema migrations
- Spring Security with JWT (stateless, no sessions). Single access token,
  ~24h expiry, no refresh flow (can be added later if needed).
- springdoc-openapi for Swagger UI

**Frontend**
- React 18 + TypeScript, built with Vite
- Tailwind CSS for styling
- Recharts for time-series visualizations
- React Router for routing, Axios for HTTP

**Infra**
- Docker Compose for local dev (Postgres + backend + frontend)
- GitHub Actions CI (build + test on push)
- Deploy target: AWS EC2 via Docker

## Domain Model

- **User** — `id, email, password_hash, role`. Roles: `OPERATOR`, `ADMIN`.
- **ProductionLine** — `id, name, facility`.
- **Sensor** — `id, name, line_id (FK ProductionLine), status`.
  Status: `ACTIVE`, `INACTIVE`, `FAULT`. Stored explicitly as a column and
  set via CRUD (not derived from readings).
- **SensorReading** — `id, sensor_id (FK), timestamp, shock_g_force,
  tilt_degrees, temperature_c, pressure_psi`. High-volume, append-only,
  queried by time window.

## Repository Layout

```
backend/   Spring Boot API. Packages by feature (user/ sensor/ reading/
           anomaly/ seed/), not by layer. Flyway migrations in
           src/main/resources/db/migration.
frontend/  React SPA. src/ split into api/ auth/ components/ pages/ hooks/
           types/ lib/.
docker/    Postgres init scripts and infra docs.
.github/   Path-filtered CI workflows (backend-ci, frontend-ci).
```

## Commands

**Local dev (full stack via Docker Compose)**
```bash
docker compose up --build        # start postgres + backend + frontend
docker compose down              # stop
docker compose down -v           # stop + wipe the postgres volume (reset DB)
docker compose logs -f backend   # tail one service
```

**Backend (from backend/)**
```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev   # run against local Postgres
./mvnw test                                             # unit + slice tests
./mvnw verify                                           # full build + tests (CI runs this)
./mvnw flyway:info                                      # migration status
```

**Frontend (from frontend/)**
```bash
npm install
npm run dev          # Vite dev server with HMR
npm run build        # production build
npm run test         # Vitest
npm run lint         # ESLint
```

## Conventions

**Backend**
- Package by feature. Each feature owns its controller, service, repository,
  and DTOs. Cross-cutting code lives in `common/` and `config/`.
- Controllers expose DTOs only — never leak JPA entities across the HTTP
  boundary. Map entity <-> DTO in the service layer.
- All schema changes go through Flyway. Migrations are immutable once merged:
  never edit an applied `V*.sql` — add a new one. `ddl-auto: validate` in all
  profiles so the schema and entities can't silently drift.
- REST: plural nouns (`/api/sensors`), standard verbs, `/api` prefix on
  everything. JWT in `Authorization: Bearer <token>`.
- Errors return a consistent `ApiError` JSON shape via a
  `@RestControllerAdvice` handler. No raw stack traces over the wire.
- Validate request DTOs with Bean Validation (`@Valid`, `@NotNull`, etc.).
- Tests: use slice tests (`@WebMvcTest`, `@DataJpaTest`) where possible;
  reserve `@SpringBootTest` for genuine end-to-end paths. Integration tests
  use Testcontainers Postgres, not H2, so behavior matches prod.

**Frontend**
- TypeScript strict mode. No `any` in committed code.
- Domain types in `types/` mirror backend DTOs — keep them in sync by hand
  (one source of truth is the OpenAPI spec; regenerate if drift appears).
- All HTTP goes through the typed Axios clients in `api/`. Components never
  call `axios` directly. The shared instance attaches the JWT and handles 401
  -> redirect-to-login in an interceptor.
- Auth state lives in `AuthContext`; token persisted to `localStorage`.
  Protected routes go through a route guard.
- Tailwind utility classes for styling. Extract a component only when markup
  repeats; avoid premature abstraction.
- Recharts for all time-series. Threshold constants (anomaly limits) live in
  `lib/`, shared across charts.

**Security**
- Passwords hashed with BCrypt. Never logged, never returned in any DTO.
- JWT secret and DB credentials come from env vars / `.env` (gitignored),
  never hardcoded. `.env.example` documents the required keys.
- Stateless auth: no server-side sessions. JWT carries role; method-level
  `@PreAuthorize` guards admin-only endpoints.

**Git / CI**
- Conventional Commits (`feat:`, `fix:`, `chore:`, `docs:`).
- CI is path-filtered: backend changes run `mvn verify`, frontend changes run
  `npm ci && npm run build && npm test`. Both must pass before merge.
- One feature per branch/PR, matching the build-plan steps.

## Build Plan Status

Features are built one at a time (see the build plan). Update this checklist as
each lands.

- [x] 0. Scaffolding: monorepo, Compose, CI skeleton, health check
- [x] 1. JWT auth + user registration/login
- [x] 2. CRUD for sensors and production lines
- [ ] 3. Batch ingest endpoint for sensor readings (write-side still pending)
- [x] 4. Dashboard: sensor card grid with status + latest shock
- [x] 5. Sensor detail page with time-series charts (24h / 7d / 30d)
- [x] 6. Anomaly endpoint flagging readings above shock thresholds (read-side)
- [x] 7. Seed data generator simulating realistic readings (dev-only
      `POST /api/admin/seed`)

## Notes

- Local JDK must be 21. If `java -version` shows older, install Temurin 21
  (e.g. `sdk install java 21-tem`) before building the backend.

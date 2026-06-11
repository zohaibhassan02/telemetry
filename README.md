# Quantifeel-Lite

A sensor-telemetry SaaS dashboard — a portfolio project modeled on [SmartSkin
Technologies'](https://smartskintech.com/) **Quantifeel** product. Operators
monitor industrial sensors across production lines; readings (shock, tilt,
temperature, pressure) stream in and surface on a dashboard with time-series
charts and anomaly flagging.

> **Stack at a glance:** Java 21 · Spring Boot 3 · PostgreSQL 16 · Flyway ·
> React 18 · TypeScript · Vite · Tailwind · Recharts · Docker · GitHub Actions

---

## Architecture

```mermaid
flowchart LR
    user([Operator])

    subgraph browser [Browser]
        spa[React SPA<br/>Vite build]
    end

    subgraph edge [frontend container · nginx]
        nginx[nginx<br/>static assets + /api proxy]
    end

    subgraph api [backend container · Spring Boot]
        rest[REST API<br/>JWT auth · /api/*]
        flyway[Flyway migrations]
    end

    db[(PostgreSQL 16)]

    user --> spa
    spa -->|HTTPS| nginx
    nginx -->|/ → static SPA| spa
    nginx -->|/api/* reverse proxy| rest
    rest --> db
    flyway -->|schema on boot| db
```

The browser only ever talks to **one origin**. nginx serves the static React
bundle and reverse-proxies `/api/*` to Spring Boot, so the SPA's hardcoded
`/api` base URL works identically in dev (Vite proxy) and prod (nginx) — no
CORS, no per-environment config.

### Request flow

```mermaid
sequenceDiagram
    participant B as Browser (SPA)
    participant N as nginx
    participant S as Spring Boot
    participant P as Postgres

    B->>N: POST /api/auth/login
    N->>S: proxy /api/auth/login
    S->>P: verify credentials (BCrypt)
    S-->>B: 200 { token } (JWT, ~24h)
    B->>N: GET /api/sensors  (Authorization: Bearer …)
    N->>S: proxy + forward header
    S->>S: validate JWT, check role
    S->>P: query
    S-->>B: 200 [ sensors ]
```

### Repository layout

```
.
├── backend/                Spring Boot API (Java 21, Maven)
│   ├── src/main/java/com/quantifeel/   feature packages: user/ sensor/
│   │                                    reading/ anomaly/ seed/ health/
│   ├── src/main/resources/db/migration Flyway V*.sql migrations
│   ├── Dockerfile          multi-stage: maven build → JRE-alpine runtime
│   └── pom.xml
├── frontend/               React SPA (TypeScript, Vite)
│   ├── src/                api/ auth/ components/ pages/ hooks/ types/ lib/
│   ├── Dockerfile          multi-stage: vite build → nginx
│   └── nginx.conf          SPA fallback + /api reverse proxy
├── docker/                 infra docs
├── docker-compose.yml      local full stack (builds from source)
├── docker-compose.prod.yml production stack (pulls GHCR images)
├── .github/workflows/
│   ├── ci.yml              build + test on push/PR to main
│   └── deploy.yml          build → push GHCR → SSH deploy to EC2 on tags
└── .env.example            documents required env vars
```

---

## Quick start (Docker Compose)

The fastest way to run the whole thing. The **only prerequisite is Docker**
(Docker Desktop, or Docker Engine + the Compose plugin) — no local JDK or Node
needed; everything builds inside containers.

```bash
git clone https://github.com/zohaibhassan02/quantifeel-lite.git
cd quantifeel-lite
cp .env.example .env          # optional — sensible dev defaults work as-is
docker compose up --build     # builds + starts Postgres, backend, and frontend
```

Then open **http://localhost:3000**. First boot builds the images, so give it a
minute; once all three containers report healthy you're good.

| Service   | URL                                   |
|-----------|---------------------------------------|
| Frontend  | http://localhost:3000                 |
| Backend   | http://localhost:8080/api             |
| Health    | http://localhost:8080/health          |
| Swagger   | http://localhost:8080/swagger-ui.html |

```bash
docker compose down            # stop
docker compose down -v         # stop + wipe the DB volume (reset)
docker compose logs -f backend # tail one service
```

> **Populating the dashboard.** A fresh database is empty. Register a user at
> the sign-in screen, then create a production line and a few sensors via the
> API (`POST /api/production-lines`, `POST /api/sensors` — Swagger UI is at
> `/swagger-ui.html`). To backfill 30 days of realistic readings, run the
> backend under the `dev` profile, promote your user to `ADMIN`, and call
> `POST /api/admin/seed`. (A read-ingest endpoint is a planned feature; for now
> the seed generator is the data source.)

---

## Local development (without Docker)

Run the database in a container and the apps natively for fast HMR / hot reload.

**Prerequisites:** JDK 21 (Temurin), Node 20+, Docker.

```bash
# 1. Database only
docker compose up -d postgres

# 2. Backend  (from backend/)
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev   # http://localhost:8080

# 3. Frontend (from frontend/)
npm install
npm run dev                                             # http://localhost:5173
```

The Vite dev server proxies `/api` to `localhost:8080`, so the frontend behaves
exactly as it does behind nginx in production.

### Useful commands

| Backend (`backend/`)        | What it does                          |
|-----------------------------|---------------------------------------|
| `./mvnw test`               | unit + slice tests                    |
| `./mvnw verify`             | full build + Testcontainers ITs (CI)  |
| `./mvnw flyway:info`        | migration status                      |

| Frontend (`frontend/`)      | What it does                          |
|-----------------------------|---------------------------------------|
| `npm run dev`               | Vite dev server (HMR)                 |
| `npm run build`             | production build                      |
| `npm test`                  | Vitest                                |
| `npm run lint`              | ESLint (zero-warning gate)            |

---

## Environment variables

Copy `.env.example` → `.env` and adjust. `.env` is gitignored — never commit
real secrets.

| Variable               | Used by            | Default (dev)                     | Notes                                                        |
|------------------------|--------------------|-----------------------------------|-------------------------------------------------------------|
| `DB_NAME`              | Postgres, backend  | `quantifeel`                      | Database name.                                              |
| `DB_USERNAME`          | Postgres, backend  | `quantifeel`                      | DB user.                                                   |
| `DB_PASSWORD`          | Postgres, backend  | `quantifeel`                      | **Change for any internet-facing deploy.**                 |
| `DB_URL`              | backend            | `jdbc:postgresql://localhost:5432/quantifeel` | Compose overrides host to `postgres`.          |
| `JWT_SECRET`           | backend            | dev fallback key                  | Base64 HMAC key, ≥256-bit. **Must override in prod.**       |
| `JWT_EXPIRATION_MS`    | backend            | `86400000` (24h)                  | Access-token lifetime.                                     |
| `SERVER_PORT`          | backend            | `8080`                            | API port.                                                 |
| `SPRING_PROFILES_ACTIVE` | backend          | _(empty → default)_               | Set `prod` to disable Swagger and require all secrets.     |

In the **production** profile there are no fallback defaults: a missing
`JWT_SECRET` or `DB_*` fails the boot rather than silently using a dev value.

---

## CI / CD

### CI — [`.github/workflows/ci.yml`](.github/workflows/ci.yml)

Runs on every push and PR to `main`:

- **backend** — `./mvnw -B verify` (unit + slice tests, plus failsafe
  integration tests on a real Postgres via Testcontainers).
- **frontend** — `npm ci` → `lint` → `build` → `test` (Vitest).
- **docker** — builds both images (no push) to prove the Dockerfiles are
  valid. Gated behind the two test jobs.

### Deploy — [`.github/workflows/deploy.yml`](.github/workflows/deploy.yml)

Triggered by pushing a version tag:

```bash
git tag v1.0.0 && git push origin v1.0.0
```

1. Builds and pushes `backend` + `frontend` images to **GHCR**
   (`ghcr.io/<owner>/<repo>/{backend,frontend}`), tagged with the version and
   `:latest`.
2. SCPs `docker-compose.prod.yml` to the EC2 host, writes a server-side `.env`,
   logs the host into GHCR, then `docker compose pull && up -d`.

**Required GitHub Actions secrets** (Settings → Secrets and variables → Actions):

| Secret           | Purpose                                              |
|------------------|------------------------------------------------------|
| `EC2_HOST`       | EC2 public DNS / IP                                  |
| `EC2_USER`       | SSH user (e.g. `ubuntu`)                             |
| `EC2_SSH_KEY`    | Private key for that user                            |
| `GHCR_USERNAME`  | GitHub username (host pulls images)                  |
| `GHCR_TOKEN`     | PAT with `read:packages`                             |
| `DB_NAME`        | Production database name                             |
| `DB_USERNAME`    | Production DB user                                   |
| `DB_PASSWORD`    | Production DB password                               |
| `JWT_SECRET`     | Production JWT signing key                           |

> One-time EC2 prep: install Docker + the Compose plugin, create
> `/opt/quantifeel`, and ensure the SSH user can run Docker. The deploy
> workflow handles everything else on each release.

---

## Screenshots

**Sensor dashboard** — status grid across production lines, with live status
badges (ACTIVE / FAULT / INACTIVE) and each sensor's latest shock reading.

![Dashboard](docs/screenshots/dashboard.png)

**Sensor detail** — 24h / 7d / 30d time-series for shock, tilt, temperature and
pressure (shock charted against the 5 g anomaly threshold), plus a table of
flagged anomalies.

![Sensor detail](docs/screenshots/sensor-detail.png)

**Sign in** — JWT-backed auth.

<p align="center">
  <img src="docs/screenshots/login.png" alt="Login" width="600">
</p>

---

## Security notes

- Passwords are BCrypt-hashed; never logged, never returned in any DTO.
- Stateless JWT auth (no server sessions); the token carries the role and
  admin-only endpoints are guarded with method-level `@PreAuthorize`.
- Secrets come from env vars / `.env` (gitignored) — never hardcoded.
- Controllers expose DTOs only; JPA entities never cross the HTTP boundary.



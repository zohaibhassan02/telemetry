# Docker / Infra

Local development uses `docker-compose.yml` at the repo root.

## Postgres

```bash
docker compose up postgres        # start the database (foreground)
docker compose up -d postgres     # start detached
docker compose down               # stop
docker compose down -v            # stop + wipe the data volume (reset DB)
```

The database schema is owned entirely by **Flyway** (migrations in
`backend/src/main/resources/db/migration`), not by Postgres init scripts —
the backend applies migrations on startup.

Connection (defaults, overridable via `.env`):

| Setting  | Value                                        |
|----------|----------------------------------------------|
| Host     | `localhost:5432`                             |
| Database | `quantifeel`                                 |
| User     | `quantifeel`                                 |
| Password | `quantifeel`                                 |
| JDBC URL | `jdbc:postgresql://localhost:5432/quantifeel`|

## Full stack

`docker compose up --build` runs the whole stack — Postgres, the Spring Boot
backend, and the nginx-served frontend — with health-gated startup ordering.
See the root `README.md` for ports, the production compose
(`docker-compose.prod.yml`), and the CI/CD + EC2 deploy pipeline.

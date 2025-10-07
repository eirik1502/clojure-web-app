# Clojure Web App

A minimal web backend using Ring + reitit, http-kit, Integrant, next.jdbc + HoneySQL, and Migratus.

## Requirements
- Java 17+
- Clojure CLI (tools.deps)
- PostgreSQL

## Configuration (env)
- `PORT` (default `3000`)
- `DB_HOST` (default `127.0.0.1`)
- `DB_PORT` (default `5432`)
- `DB_NAME` (default `app`)
- `DB_USER` (default `postgres`)
- `DB_PASSWORD` (default `postgres`)

## Install deps
```bash
clj -P
```

## Run server
```bash
clj -M:run
```

- `GET /ping`
- `GET /time`
- `GET /examples`
- `POST /examples` with `name` param

## REPL (with Integrant helpers)
```bash
clj -M:repl
```
Then in the REPL:
```clj
(require 'user)
(user/start)  ;; start system
(user/stop)   ;; stop
(user/reset)  ;; reload and restart
```

## Database & Migrations
Set env variables for your PostgreSQL connection.

Run migrations:
```bash
clj -X:migrate
```

Rollback last migration:
```bash
clj -X:rollback
```

## Testing
Run all tests:
```bash
clj -M:test
```

Run only unit tests:
```bash
clj -M:test/unit
```

Run only integration tests:
```bash
clj -M:test/integration
```

Watch mode (re-runs tests on file changes):
```bash
clj -M:test/watch
```

### Test Structure
- `test/app/unit/` - Pure function tests (config, migrations)
- `test/app/integration/` - DB + API integration tests
- `tests.edn` - Kaocha configuration

### Test Database
Integration tests use a separate test database (`app_test`). Ensure PostgreSQL is running and create the test database:
```sql
CREATE DATABASE app_test;
```

## Project Layout
- `src/app/config.clj` env/config loader
- `src/app/db.clj` HikariCP datasource
- `src/app/http/routes.clj` router and middleware
- `src/app/http/handlers.clj` handlers using next.jdbc + HoneySQL
- `src/app/system.clj` Integrant system wiring
- `src/app/main.clj` entry point
- `resources/migrations` SQL migrations
- `dev/user.clj` REPL helpers
- `test/` test suites with kaocha

# Development Guide

## Prerequisites

- Java 21
- Maven via `./mvnw` (Maven 3.10.1)
- PostgreSQL 18, either locally or through Docker Compose
- Docker and Docker Compose for the containerized API, database, and web frontend
- Node.js 24 and npm for the React frontend

## Initial setup

Use Java 21 and make the Maven Wrapper executable if needed:

```bash
chmod +x mvnw
```

The Spring configuration expects PostgreSQL at
`localhost:5432/finance` with the username and password `finance`. These are
development placeholders and should be replaced by environment-specific
secrets outside the repository.

## Run locally

Start PostgreSQL with Docker Compose:

```bash
docker compose up -d database
```

Run the Spring application:

```bash
./mvnw spring-boot:run
```

On startup, Flyway applies migrations from
`src/main/resources/db/migration`. The initial migration,
`V1__create_transactions.sql`, creates the `transactions` table. Hibernate
is configured to validate rather than generate the database schema.

The API listens on Spring Boot's default port, `8080`, and is available at
`http://localhost:8080/`.

Transaction endpoints are available under `http://localhost:8080/api/transactions`.
Create a transaction with:

```bash
curl -X POST http://localhost:8080/api/transactions \
  -H "Content-Type: application/json" \
  -d '{"type":"INCOME","amount":1250.50,"transactionDate":"2026-11-19","description":"Salary"}'
```

List transactions with:

```bash
curl http://localhost:8080/api/transactions
```

Filter the list by an inclusive transaction-date range with ISO `YYYY-MM-DD`
values:

```bash
curl "http://localhost:8080/api/transactions?from=2026-11-01&to=2026-11-20"
```

Either `from` or `to` can be used alone. Results are ordered by transaction date
descending, with transaction identifier descending as a tie-breaker. When both
parameters are present, `from` must be on or before `to`; otherwise the API
returns HTTP `400 Bad Request`.

Request a monthly summary with a valid `YYYY-MM` month:

```bash
curl "http://localhost:8080/api/transactions/summary?month=2026-11"
```

The month parameter must contain a valid calendar month. Malformed or invalid
values return HTTP `400 Bad Request`.

Update a transaction with:

```bash
curl -X PUT http://localhost:8080/api/transactions/1 \
  -H "Content-Type: application/json" \
  -d '{"type":"EXPENSE","amount":42.50,"transactionDate":"2026-11-20","description":"Office supplies"}'
```

Delete a transaction with:

```bash
curl -X DELETE http://localhost:8080/api/transactions/1
```

Unknown transaction identifiers return HTTP `404 Not Found`. Successful
deletes return HTTP `204 No Content`.

The complete container setup is also available:

```bash
docker compose up --build
```

Docker Compose maps the API to port `8080`, the web frontend to port `3000`,
PostgreSQL to port `5432`, and uses a persistent volume for database data.
The web interface is available at `http://localhost:3000`; Nginx proxies API
requests to the Spring Boot service.

## Frontend development

Install and start the React frontend locally:

```bash
cd frontend
npm ci
npm run dev
```

Vite serves the frontend in development mode and proxies `/api` requests to
`http://localhost:8080`, so the Spring application must be running.

Build or lint the frontend with:

```bash
cd frontend
npm run build
npm run lint
```

The frontend Docker build uses Node.js 24 to run `npm ci` and `npm run build`,
then copies the Vite output into Nginx.

The React dashboard initially loads the current month. The period controls can
switch to a custom inclusive date range or to all transaction dates through
today. The browser sends `from` and `to` query parameters to
`GET /api/transactions`, then calculates the displayed income, expense, balance,
and daily chart data from the returned records. The application does not call
the monthly summary endpoint for dashboard cards; that endpoint remains a
database-backed API available to external clients.

## Build and test

The Maven build pins Maven Surefire 3.5.5 to run the JUnit 5 test suite.

Run the test suite:

```bash
./mvnw test
```

The checked-in JUnit tests cover transaction request validation, service
creation and response mapping, date filtering, monthly summaries, updates,
deletes, not-found behavior, and controller delegation. The automated
test-generation workflow may add separate `*Test.java` classes rather than
modifying existing tests.

Build a package:

```bash
./mvnw -B package
```

The API Docker image uses a two-stage build: Maven packages the JAR, then
Eclipse Temurin Java 21 JRE runs `app.jar`.

## CI/CD

The Continuous Integration workflow runs on pushes and pull requests to
`main`. It sets up Java 21, runs `mvn -B test` against PostgreSQL 18, and
then packages the application with `mvn -B package -DskipTests`.

The Tests Generation workflow runs after pushes to `main` or manually. It
checks out the exact workflow revision, starts PostgreSQL 18, runs a clean
Maven baseline, sets up Java 21 and Node.js 24, and uses GitHub Copilot CLI
to inspect the Java backend and existing tests. Application code, migrations,
build configuration, and existing tests are read-only.

Only untracked regular `*Test.java` files under `src/test/java/` are
authorized. The workflow verifies that the Git worktree and index contain no
existing-file modifications, runs Maven tests when validated tests exist, and
uploads generated source and Surefire reports.

Generated tests and Surefire reports are uploaded with
`actions/upload-artifact@v4`. Dedicated pull-request jobs download the
validated tests and metadata, copy the tests into `main`, and create a
generated-tests pull request. The workflow rejects a test path that already
exists on `main`.

The Pull Request Review workflow runs for pull request events targeting `main`
and for `/pr-agent review` issue comments. It checks out the AI-Agents
repository, sets up Python and Node.js 24, installs GitHub Copilot CLI, and
invokes `ai-agents/scripts/pr-review/pr_review.py` with pull request access.

The Update project documentation workflow runs on pushes to `main` and by
manual dispatch. It compares the push with its base commit, summarizes the
changes with GitHub Copilot CLI, and produces a documentation patch for the
four maintained documentation files only when the resulting repository state
warrants a meaningful update. The project-documentation skill requires the
agent to update only affected sections and leave documentation unchanged for
formatting, whitespace, internal refactoring, routine test changes, and
changes whose behavior is not supported by the diff. A follow-up publishing
job downloads that patch, applies it to `main`, and creates a documentation
pull request only when the patch contains changes.

The Build and Deploy workflow runs on pushes to `main` or manually. It invokes
the external Raspberry-Server reusable deployment workflow for the
`finance-system` target and supplies the API and web Dockerfile build contexts.
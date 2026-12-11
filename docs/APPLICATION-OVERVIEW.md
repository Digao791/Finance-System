# Application Overview

## Purpose

Finance System is an early-stage financial management application. It combines
a Spring Boot REST API with a React web interface for recording and reviewing
BRL income and expense transactions.

## Users

The application is designed for users who need to manage financial records
through a browser or API. No authentication, authorization, user roles, or
account-specific workflows are implemented yet.

## Main workflow

The web interface starts on port `3000` in the Docker environment and serves
the React application through Nginx. The API starts on port `8080`, and Nginx
proxies `/api/` requests to the API container. The local PostgreSQL database
supplies the configured datasource.

In the browser, users can switch between transaction and chart views, filter
records by month, date range, or all dates through today, review income,
expense, and balance totals, and create, edit, or delete transactions. Settings
and profile navigation remain placeholders.

Clients can also verify API availability with:

```text
GET /
Response: Ok
```

The API exposes transaction operations at `/api/transactions`:

- `POST /api/transactions` accepts a validated transaction and returns the
  persisted response with HTTP `201 Created`.
- `GET /api/transactions` lists persisted transactions, ordered by transaction
  date descending and then by identifier descending. The optional `from` and
  `to` query parameters accept ISO dates and restrict results to the inclusive
  date range. Supplying only `from` or only `to` is supported; when both are
  supplied, `from` must not be later than `to`.
- `GET /api/transactions/summary?month=YYYY-MM` returns a monthly summary.
  The month must use a valid `yyyy-MM` calendar value; malformed or invalid
  values return HTTP `400 Bad Request`. The response includes the month,
  income, expense, balance, and fixed `BRL` currency. The response record
  currently serializes the month field under the misspelled JSON property
  `mounth`; the request parameter remains `month`.
- `PUT /api/transactions/{id}` validates and replaces the transaction fields
  and returns the updated response.
- `DELETE /api/transactions/{id}` removes the transaction and returns
  HTTP `204 No Content`.

Update and delete requests for an unknown transaction identifier return HTTP
`404 Not Found`.

A create request contains the transaction type, amount, date, and optional
description:

```json
{
  "type": "INCOME",
  "amount": 1250.50,
  "transactionDate": "2026-11-19",
  "description": "Salary"
}
```

The amount must be positive and has up to 17 integer digits and two fraction
digits. Type and transaction date are required, and descriptions are limited
to 255 characters. Responses include the generated identifier and the currency,
which is fixed to `BRL`.

The application validates the JPA schema on startup because
`spring.jpa.hibernate.ddl-auto` is set to `validate`. Flyway is included for
database migrations. Flyway migration `V1__create_transactions.sql` creates
the `transactions` table with:

- An identity primary key and the required transaction date and positive
  amount.
- An optional text description.
- A `type` restricted to `INCOME` or `EXPENSE`.
- A currency limited to `BRL`, with `BRL` as the database default.

## Key components

- `FinanceSystemApplication` bootstraps Spring Boot.
- `health` is a REST controller mapped to `/` and handles health checks.
- `TransactionController` exposes create, list, monthly-summary, update, and
  delete operations at `/api/transactions`.
- `TransactionService` creates, updates, and deletes transactions, converts
  entities to response DTOs, rejects unknown identifiers with HTTP `404`,
  filters and sorts transaction listings, and builds monthly summaries.
- `TransactionRepository` provides Spring Data JPA persistence operations,
  including inclusive date-from, date-to, and date-range queries, plus a
  start-inclusive and end-exclusive month query.
- `Transaction` and `TransactionType` map financial records and their
  `INCOME`/`EXPENSE` values to the database.
- `CreateTransactionRequest`, `TransactionResponse`, and
  `MonthlySummaryResponse` define the API input and output shapes.
- `application.yml` defines the Spring application name and local PostgreSQL
  datasource.
- `V1__create_transactions.sql` establishes the initial transactions table,
  including type, amount, currency, date, and description constraints.
- `compose.yml` runs PostgreSQL and the API together, with database health
  checking before the API starts, and adds the web service on port `3000`.
- `frontend/` contains the React 19, TypeScript, and Vite web application. It
  calls `/api/transactions`, supports month and date-range filtering, shows
  period totals and a daily chart, and provides transaction create, update,
  and delete controls.
- `vite.config.ts` proxies `/api` requests to `http://localhost:8080` during
  frontend development.
- `infra/Dockerfile.web` builds the frontend with Node.js 24 and Vite, then
  serves the static output through Nginx.
- `infra/nginx.conf` serves the SPA, provides SPA fallback routing, and proxies
  `/api/` requests to the API container.
- `pom.xml` declares Java 21, Spring Web MVC, Spring Data JPA, validation,
  PostgreSQL, Flyway, Lombok, test dependencies, and Maven Surefire 3.5.5.
- `infra/Dockerfile.api` builds the application with Maven and runs the
  resulting JAR in an Eclipse Temurin Java 21 runtime.
- `.github/workflows/update-documentation.yml` reviews push diffs for meaningful
  documentation changes, generates patches for only affected sections, and can
  publish those patches through a dedicated commit-and-push job.
- `.github/workflows/deploy.yml` builds the API and web Dockerfiles and invokes
  the external Raspberry Server deployment workflow for the `finance-system`
  deployment target.
- `.github/workflows/pr-summary.yml` runs pull request review automation for
  pull requests targeting `main` and for `/pr-agent review` issue comments. It
  uses GitHub Copilot CLI and the pull-request-token credentials to invoke the
  repository's external PR review script.
- `.github/workflows/tests-generation.yml` verifies the clean baseline, asks
  GitHub Copilot CLI to analyze the entire Java backend and existing tests,
  and allows it to create only new `*Test.java` files under `src/test/java/`.
  The workflow rejects existing-file edits and unauthorized outputs, runs Maven
  tests when validated tests exist, and uploads the generated source and
  Surefire evidence.
- Validated generated tests are downloaded by a dedicated pull-request job,
  copied into a checkout of `main`, and submitted by
  `peter-evans/create-pull-request@v8` without overwriting existing tests.
- The checked-in test suite currently contains no Spring Boot context-load test;
  automated test generation can add focused JUnit test classes without changing
  existing source or test files.
- `CreateTransactionRequestValidationTest` verifies the maximum supported
  amount precision, required fields, positive amount constraints, fraction
  precision, and 255-character description limit.
- `TransactionServiceTest` verifies transaction persistence and response mapping
  for creation, maps multiple repository records to API responses, and verifies
  empty-list behavior.
- `TransactionServiceDateFilterTest` verifies inclusive lower-bound,
  upper-bound, combined-range, and no-filter repository queries, descending
  sort selection, and rejection of reversed ranges.
- `TransactionServiceUpdateDeleteTest` verifies field replacement, deletion,
  and `404 Not Found` behavior for missing identifiers.
- `TransactionServiceMonthlySummaryTest` verifies month-range aggregation,
  income and expense totals, balance calculation, and zero totals.
- `TransactionControllerTest` and
  `TransactionControllerMonthlySummaryTest` verify controller delegation,
  response values, and validation of malformed or invalid monthly-summary
  requests.

## Current limitations

No reporting, authentication, or user account-specific data isolation are
implemented.
# Project History

## 2026-11-20

- Added a React 19 transaction dashboard and containerized web service. The
  frontend supports period filtering, BRL income and expense summaries, daily
  charts, and transaction creation, editing, and deletion through the API.
  Docker Compose exposes it on port `3000`, and Nginx proxies `/api/` requests
  to the Spring Boot service.
- Pinned Maven Surefire 3.5.5 in `pom.xml` for Maven test execution.
- Added monthly transaction summaries at
  `GET /api/transactions/summary?month=YYYY-MM`. The endpoint validates the
  month format and calendar value, and returns a monthly response containing
  the month, income, expense, balance, and BRL currency.
- Added optional `from` and `to` date filters to transaction listing. The API
  now supports inclusive lower-bound, upper-bound, and combined ranges and
  rejects ranges where `from` is later than `to`, while ordering results by
  transaction date and identifier descending.
- Added `.github/workflows/pr-summary.yml` for pull request review. It runs on
  pull requests targeting `main` and when `/pr-agent review` is posted in an
  issue comment, and delegates review to the external AI-Agents pull-review
  script.
- Added transaction update and delete operations with `PUT /api/transactions/{id}`
  and `DELETE /api/transactions/{id}`. Missing transaction identifiers return
  HTTP `404 Not Found`, and successful deletes return HTTP `204 No Content`.
- Restricted the automated documentation workflow to meaningful repository
  changes. It now reviews the push diff and updates only affected documentation
  sections, leaving documentation unchanged when no update is warranted.
- Added JUnit coverage for transaction request validation, including required
  fields, amount precision and positivity, and the 255-character description
  limit.
- Added transaction controller and service tests for creation, listing,
  date filtering, monthly summaries, update, and delete behavior.

## 2026-11-19

- Removed the unused Spring Boot application context-load test. This keeps the
  repository free of a redundant test that did not add coverage.
- Added a test-generation workflow that uses GitHub Copilot CLI, restricts
  generated output to new `src/test/java/**/*Test.java` files, runs the Maven
  suite, collects Surefire evidence, and opens a pull request for validated tests.
- Fixed the test-generation workflow's generated-test artifact upload by
  replacing the invalid `actions/upload-artifacts@v4` action reference with
  the supported `actions/upload-artifact@v4` action.
- Added the transaction application model and REST API. Transactions use
  `INCOME` or `EXPENSE` types, positive BRL amounts, a required date, and an
  optional 255-character description.
- Added transaction request and response DTOs with validation for required
  fields, positive amounts, numeric precision, and description length.
- Added a Spring Data JPA transaction repository and service that persist
  transactions and map them to API responses.
- Added `POST /api/transactions` to create a transaction and
  `GET /api/transactions` to list all transactions.
- Added the initial Flyway migration for financial transactions. The
  `transactions` table stores positive BRL amounts, transaction dates,
  descriptions, and either `INCOME` or `EXPENSE` types.
- Added a publishing job to the documentation automation workflow. When
  documentation changes are generated, the workflow applies the patch and
  pushes a documentation commit to `main`.
- Added a GitHub Actions job for automated project-documentation updates.
  It runs Copilot CLI against the push diff and publishes only a validated
  documentation patch.
- Established the initial Spring Boot foundation with Java 21, Maven,
  PostgreSQL, JPA, Flyway, validation, Lombok, and REST dependencies.
- Added a root health endpoint that returns
  `Ok - Finance System is running`.
- Added Docker Compose services for PostgreSQL 18 and the API, including
  database health checks and persistent database storage.
- Added CI and automated test-generation workflows for Java 21 Maven
  projects.
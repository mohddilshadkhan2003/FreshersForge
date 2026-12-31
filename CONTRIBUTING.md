# Contributing to FreshersForge

Thanks for helping make FreshersForge easier to learn from and build on. Keep changes small, explain the user-facing behavior, and add focused tests for behavior that changes.

## Prerequisites

- Java 17 or newer
- Maven 3.9 or newer

## Build and test

Run the full verification lifecycle before opening a pull request:

```bash
mvn --batch-mode verify
```

For a faster feedback loop while working on a specific behavior:

```bash
mvn --batch-mode -Dtest=GoalServiceTest,GoalApiTest test
```

Start the app locally with its file-backed H2 database:

```bash
mvn spring-boot:run
```

The app is served at `http://localhost:8080`. Runtime configuration and the optional MySQL and Ollama setups are documented in the README.

## Project boundaries

- `GoalController` and `HealthController` define the HTTP API; keep HTTP concerns at this boundary.
- `GoalService` owns roadmap use cases and validation; `CoachService` creates starter or local-AI plans.
- `GoalRepository` owns parameterized SQL and persistence mapping.
- `src/main/resources/static` contains the dependency-free browser UI.
- `GoalApiTest` covers API-to-database behavior; `GoalServiceTest` covers business rules without starting the application.

When adding an API behavior, preserve existing response shapes unless the change explicitly requires a contract change. Keep SQL parameterized and preserve the local-first defaults.

## Pull requests

Include a concise description, the reason for the change, and the verification command and result. Do not include real credentials, local database files, or generated build output.

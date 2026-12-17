# Elite Coders

Elite Coders is currently a Spring Boot 4 + Thymeleaf server-rendered developer community application with registration/login, developer discovery, public profiles, profile editing, project portfolio and education entries.

## Architecture

The project is being incrementally transformed into a decoupled modular monolith:

- Backend: one Spring Boot application with clearly separated logical modules.
- Frontend: planned React + TypeScript + Vite application in a separate directory.
- Persistence: PostgreSQL via Spring Data JPA and Hibernate.
- Cache/session infrastructure: Redis is configured but not yet used by application code.
- Local infrastructure: Docker Compose currently starts PostgreSQL and Redis.

See `ARCHITECTURE.md` for the current-state technical reference and proposed future architecture.
See `DEVELOPMENT_PROGRESS.md` for task-by-task progress and commit/push status.
See `CHANGELOG.md` for notable changes.

## Prerequisites

- Java 17
- Docker Desktop or Docker Engine for local PostgreSQL and Redis
- Maven wrapper included in the repository

## Run Locally

Start infrastructure:

```bash
docker compose up -d
```

Run the application:

```powershell
.\mvnw.cmd spring-boot:run
```

Open:

```text
http://localhost:8080
```

## Build and Test

Run tests:

```powershell
.\mvnw.cmd test
```

Build package:

```powershell
.\mvnw.cmd -DskipTests package
```

## Development Branch

Active development branch:

```text
feature/decoupled-modular-monolith
```

Do not force-push or commit secrets, credentials, API keys, build artifacts or unrelated local changes.

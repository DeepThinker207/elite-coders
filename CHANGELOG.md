# Changelog

All notable changes to Elite Coders are documented here.

## [Unreleased]

### Added

- `ARCHITECTURE.md` describing the current Spring Boot 4 + Thymeleaf implementation, verified routes, entities, services, configuration, Redis status, Docker status, tests and proposed future architecture.
- `DEVELOPMENT_PROGRESS.md` tracking incremental tasks, test status, commits, push status and blockers.
- `README.md` with baseline repository overview and development commands.
- `ApiResponse<T>` and `ErrorResponse` common DTOs for consistent JSON response contracts.
- Unit tests for common response DTO factories, immutable field errors and error metadata.

### Changed

- Created development branch `feature/decoupled-modular-monolith` from baseline commit `4e8a88f` while preserving pre-existing local changes.

### Verified

- Baseline `./mvnw test`: 22 tests passed.
- Common DTO `./mvnw test`: 27 tests passed.
- `./mvnw -DskipTests package`: Spring Boot jar built successfully.

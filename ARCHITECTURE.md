# ARCHITECTURE.md — Elite Coders (Technical Reference Manual)

> **Document purpose:** Comprehensive, code-accurate architecture and implementation reference for the Elite Coders repository.
> **Scope:** Current repository state only. Proposed/future items are explicitly labeled.
> **Last inspected:** 2026-12-18 (local workspace)
> **Inspected commit (HEAD):** `4e8a88f Fixed UI dropdowns, hardened SecurityConfig, added Docker setup, initial Entities/Repositories, and local Bootstrap JS`
> **Working tree note:** The workspace contains uncommitted modifications and untracked files at inspection time; this document describes the files present in the workspace (including those uncommitted changes), not only the last committed snapshot.

---

## Table of Contents

- [1. Project Overview](#1-project-overview)
  - [1.1 What is Elite Coders?](#11-what-is-elite-coders)
  - [1.2 Problem It Solves](#12-problem-it-solves)
  - [1.3 Intended Users](#13-intended-users)
  - [1.4 Primary Purpose](#14-primary-purpose)
  - [1.5 Current Implemented Capabilities](#15-current-implemented-capabilities)
  - [1.6 Incomplete Capabilities](#16-incomplete-capabilities)
  - [1.7 Future Direction (from codebase signals)](#17-future-direction-from-codebase-signals)
  - [1.8 Application Type](#18-application-type)
  - [1.9 Architectural Approach](#19-architectural-approach)
  - [1.10 Current Technical Limitations](#110-current-technical-limitations)
- [2. Technology Stack and Dependencies](#2-technology-stack-and-dependencies)
  - [2.1 Stack Summary](#21-stack-summary)
  - [2.2 `pom.xml` Dependency Reference](#22-pomxml-dependency-reference)
- [3. Project Directory Structure](#3-project-directory-structure)
  - [3.1 Actual Repository Tree (relevant files)](#31-actual-repository-tree-relevant-files)
  - [3.2 Directory/File Responsibilities](#32-directoryfile-responsibilities)
- [4. High-Level System Architecture](#4-high-level-system-architecture)
  - [4.1 Current Architecture (Actual)](#41-current-architecture-actual)
  - [4.2 Component Responsibilities](#42-component-responsibilities)
  - [4.3 Frontend-to-Backend Communication Model](#43-frontend-to-backend-communication-model)
  - [4.4 Missing/Not-Present Layers](#44-missingnot-present-layers)
- [5. Application Startup and Lifecycle](#5-application-startup-and-lifecycle)
  - [5.1 Build and Startup Sequence](#51-build-and-startup-sequence)
  - [5.2 Startup vs HTTP Request](#52-startup-vs-http-request)
- [6. Detailed Java Package and Class Documentation](#6-detailed-java-package-and-class-documentation)
  - [6.1 Main Application Package](#61-main-application-package)
  - [6.2 Configuration Package](#62-configuration-package)
  - [6.3 Web Package (Cross-cutting MVC/Security Support)](#63-web-package-cross-cutting-mvcsecurity-support)
  - [6.4 Controller Package](#64-controller-package)
  - [6.5 DTO Package](#65-dto-package)
  - [6.6 Model / Entity Package](#66-model--entity-package)
  - [6.7 Repository Package](#67-repository-package)
  - [6.8 Service Package](#68-service-package)
- [7. Complete Request Mapping and Route Reference](#7-complete-request-mapping-and-route-reference)
  - [7.1 Route Inventory](#71-route-inventory)
  - [7.2 Form Submission Inventory](#72-form-submission-inventory)
  - [7.3 Route Type Notes](#73-route-type-notes)
- [8. Complete Authentication and Authorization Architecture](#8-complete-authentication-and-authorization-architecture)
  - [8.1 Security Configuration (Actual)](#81-security-configuration-actual)
  - [8.2 Registration Flow](#82-registration-flow)
  - [8.3 Login Flow](#83-login-flow)
  - [8.4 Protected Page Access Flow](#84-protected-page-access-flow)
  - [8.5 Logout Flow](#85-logout-flow)
  - [8.6 Session / CSRF / Roles (Actual State)](#86-session--csrf--roles-actual-state)
- [9. Database Architecture and Data Model](#9-database-architecture-and-data-model)
  - [9.1 Database Configuration](#91-database-configuration)
  - [9.2 Entity Relationship Diagram](#92-entity-relationship-diagram)
  - [9.3 Data Dictionary](#93-data-dictionary)
  - [9.4 Schema/ORM Notes](#94-schemaorm-notes)
- [10. Detailed Data Flow and End-to-End Feature Flows](#10-detailed-data-flow-and-end-to-end-feature-flows)
  - [10.1 Homepage / Developer Discovery](#101-homepage--developer-discovery)
  - [10.2 User Registration](#102-user-registration)
  - [10.3 User Login](#103-user-login)
  - [10.4 Dashboard](#104-dashboard)
  - [10.5 Profile Editing (Settings)](#105-profile-editing-settings)
  - [10.6 Project Creation](#106-project-creation)
  - [10.7 Education Creation](#107-education-creation)
  - [10.8 Developer Public Profile](#108-developer-public-profile)
- [11. Thymeleaf Frontend Architecture](#11-thymeleaf-frontend-architecture)
  - [11.1 Template Inventory and Responsibilities](#111-template-inventory-and-responsibilities)
  - [11.2 Thymeleaf Syntax Used](#112-thymeleaf-syntax-used)
  - [11.3 Template-to-Controller Mapping](#113-template-to-controller-mapping)
- [12. Frontend-Backend Communication](#12-frontend-backend-communication)
  - [12.1 Communication Patterns](#121-communication-patterns)
  - [12.2 Concrete Examples](#122-concrete-examples)
- [13. Redis Architecture](#13-redis-architecture)
  - [13.1 Current Implementation](#131-current-implementation)
  - [13.2 Missing Implementation](#132-missing-implementation)
- [14. Docker and Containerization Architecture](#14-docker-and-containerization-architecture)
  - [14.1 Docker Compose (Actual)](#141-docker-compose-actual)
  - [14.2 Runtime Topology](#142-runtime-topology)
  - [14.3 Verified/Practical Startup Commands](#143-verifiedpractical-startup-commands)
- [15. Configuration Reference](#15-configuration-reference)
  - [15.1 `application.properties` (Main)](#151-applicationproperties-main)
  - [15.2 `src/test/resources/application.properties` (Tests)](#152-srctestresourcesapplicationproperties-tests)
  - [15.3 Maven / Wrapper / Compose / VS Code](#153-maven--wrapper--compose--vs-code)
- [16. Error Handling and Validation](#16-error-handling-and-validation)
- [17. Testing Architecture](#17-testing-architecture)
- [18. Current Feature Implementation Matrix](#18-current-feature-implementation-matrix)
- [19. Known Limitations and Technical Debt](#19-known-limitations-and-technical-debt)
- [20. Planned Future Architecture (PROPOSED / NOT IMPLEMENTED)](#20-planned-future-architecture-proposed--not-implemented)
- [21. API, Class and File Cross-Reference Index](#21-api-class-and-file-cross-reference-index)
- [22. Local Development and Execution Guide](#22-local-development-and-execution-guide)
- [23. Security Considerations](#23-security-considerations)
- [24. Glossary and Technical Terminology](#24-glossary-and-technical-terminology)
- [25. Development and Maintenance Guidelines](#25-development-and-maintenance-guidelines)
- [26. Documentation Changelog](#26-documentation-changelog)

---

## 1. Project Overview

### 1.1 What is Elite Coders?
Elite Coders is a Spring Boot + Thymeleaf server-rendered web application for a developer directory/community profile platform. The codebase implements a public developer discovery directory, public profile pages, account registration/login, and an authenticated profile hub where a signed-in user can manage their profile, skills, projects, and education entries.

**Evidence (primary files):**
- `pom.xml` (`artifactId`: `elite-coders`, description: "Elite Coders Community Application")
- `src/main/java/com/elite/EliteCodersApplication.java` (Spring Boot entry point)
- `src/main/java/com/elite/controller/DirectoryController.java` (directory, skills, projects board)
- `src/main/java/com/elite/controller/ProfileController.java` (dashboard/profile/settings)
- `src/main/resources/templates/index.html`, `profile.html`, `dashboard.html`

### 1.2 Problem It Solves
It provides a place for developers to publish a profile that shows real skills and shipped projects, and for visitors to discover developers by skill/name/headline/location and "open to work" status.

**Evidence:** `DirectoryController.discover()` builds `DeveloperQuery` filters; `index.html` search console and filters; `UserSpecifications.matching()` implements filtering.

### 1.3 Intended Users
- **Anonymous visitors:** browse directory, skills catalogue, project board, public profiles; register/login.
- **Registered developers (authenticated users):** manage own profile, skills, projects, education.
- **Admins:** `Role.ADMIN` exists in `com.elite.model.Role`, but no admin-only routes/authorization rules are implemented.

### 1.4 Primary Purpose
A professional developer network/directory focused on discoverable profiles and project evidence (not a blog/forum/chat platform in current code).

### 1.5 Current Implemented Capabilities
**IMPLEMENTED (end-to-end in code):**
- Developer directory with search/filter/sort/pagination (`/`, `DirectoryController`, `DirectoryService`, `UserSpecifications`, `UserRepository`).
- Public profile view (`/u/{id}`) and legacy redirect (`/developer/{id}`).
- User registration with validation, duplicate email check, BCrypt password hashing, immediate auto-login (`/register`, `AuthController`, `AccountService`).
- Form login/logout via Spring Security (`SecurityConfig`, `login.html`).
- Authenticated dashboard/profile hub (`/dashboard`).
- Profile settings edit (name/headline/bio/location/links/openToWork/skills) (`/settings`, `ProfileController`, `AccountService`, `SkillService`).
- Project CRUD for owner (`POST /projects`, `/projects/{id}/edit`, `POST /projects/{id}`, `POST /projects/{id}/delete`).
- Education CRUD for owner (same pattern under `/education`).
- Skills catalogue page with usage counts (`/skills`).
- Projects board page (`/projects`).
- JSON endpoints for skill suggestions and AI bio draft (`/api/skills`, `/api/bio`) with auth/CSRF protections in place.
- Global MVC exception handling to branded error page (`GlobalExceptionHandler`, `error/generic.html`) and explicit error routes (`ErrorPageController`).
- Thymeleaf layout fragments, custom JS behaviors (theme, modals, toasts, tag input, AI bio fetch), custom CSS.
- Docker Compose for PostgreSQL + Redis infrastructure only.
- One integration/web-layer smoke test class (`PageRenderingTests`) using H2 + MockMvc.

### 1.6 Incomplete Capabilities
- **PARTIALLY IMPLEMENTED:** Redis integration (dependency/config/container present; no app-level cache/session usage in code).
- **PARTIALLY IMPLEMENTED:** AI bio generation (service + endpoint + UI hooks exist; requires external API key; no persistence of generated content beyond form field).
- **PARTIALLY IMPLEMENTED:** Admin role model exists, but no admin authorization/features.
- **PARTIALLY IMPLEMENTED:** Validation exists for DTO forms, but not all inputs/flows have comprehensive domain validation or custom validators.
- **PARTIALLY IMPLEMENTED:** "Open to work" filter/display exists, but no hiring workflow/messaging.

### 1.7 Future Direction (from codebase signals)
No explicit roadmap files found (no README roadmap inspected in repo root; README absent). Future direction can only be inferred cautiously from naming/domain:
- **POSSIBLE / NOT CONFIRMED:** broader "community" features (blogs/discussions/resources) implied by project name/description; **NOT IMPLEMENTED** in code.
- **POSSIBLE / NOT CONFIRMED:** richer social/network features.
This document keeps speculative features in [Section 20](#20-planned-future-architecture-proposed--not-implemented) and marks them **PROPOSED / NOT IMPLEMENTED**.

### 1.8 Application Type
Server-rendered monolithic web application (Spring MVC + Thymeleaf) with a small authenticated JSON API for UI enhancements.

### 1.9 Architectural Approach
- Layered/package-based monolith: `controller -> service -> repository -> JPA entity -> PostgreSQL`.
- Server-side rendering via Thymeleaf templates and fragments.
- Spring Security session-based authentication (form login).
- Constructor injection throughout (no `@Autowired` field injection found).
- No separate frontend SPA build; static CSS/JS served from `src/main/resources/static`.

### 1.10 Current Technical Limitations
- No service interface layer / no domain modules beyond packages.
- Some business logic/flow orchestration remains in controllers (acceptable but concentrated).
- No migration tool (Flyway/Liquibase) detected; schema relies on Hibernate `ddl-auto`.
- Redis is configured but not actually used by application code.
- Docker runs infra only; Spring Boot app is not containerized.
- Limited automated tests (1 test class) and no repository/service unit tests.
- CSRF is enabled by default (good) but API consumers must include token; no explicit API auth scheme beyond session.
- No pagination/sorting UI for all collections; project board pagination is simple.
- No file upload/media support; profile images use initials/avatar variants.


## 2. Technology Stack and Dependencies

### 2.1 Stack Summary

| Technology | Version (verified) | Purpose | Where used | Relevant files | Status |
|---|---|---|---|---|---|
| Java | 17 (`<java.version>17</java.version>`) | Application language/runtime target | All `src/main/java` code | `pom.xml` | **IMPLEMENTED** |
| Spring Boot | 4.0.4 (parent) | App bootstrap, auto-config, dependency management | Entire app | `pom.xml`, `EliteCodersApplication.java` | **IMPLEMENTED** |
| Spring Web (MVC) | Managed by Boot 4.0.4 | Controllers, routing, MockMvc/web stack | Controllers, web config, exception handler | `pom.xml`, `controller/*`, `web/*` | **IMPLEMENTED** |
| Spring MVC | Included via web starter | Request mapping, model binding, Thymeleaf integration | All MVC controllers/templates | `controller/*`, `templates/*` | **IMPLEMENTED** |
| Spring Security | Managed by Boot 4.0.4 | AuthN/AuthZ, form login, CSRF, password encoding | Security config, login, protected routes | `config/SecurityConfig.java`, `CustomUserDetails*.java` | **IMPLEMENTED** |
| Spring Data JPA | Managed by Boot 4.0.4 | Repository abstraction, ORM integration | Repository interfaces/services | `repository/*`, `service/*` | **IMPLEMENTED** |
| Hibernate (JPA provider) | Managed by Boot (not pinned explicitly) | ORM/entity mapping/DDL | Entities and JPA config | `model/*`, `application.properties` | **IMPLEMENTED** (provider via JPA starter) |
| PostgreSQL | Driver managed by Boot; Docker image `postgres:15-alpine` | Primary relational DB | Runtime datasource; Docker service | `application.properties`, `docker-compose.yml` | **IMPLEMENTED** (runtime dependency/configured) |
| JDBC Driver (PostgreSQL) | Managed by Boot | DB connectivity | Datasource | `pom.xml`, `application.properties` | **IMPLEMENTED** |
| Redis | Docker image `redis:7-alpine`; Spring Data Redis starter managed by Boot | Declared cache/data-redis support / infra | Config + compose + dependency only | `pom.xml`, `application.properties`, `docker-compose.yml` | **PARTIALLY IMPLEMENTED / CONFIGURED ONLY** |
| Spring Cache abstraction | Managed by Boot (via starters) | Cache annotations/config support | `spring.cache.type=redis` only; no `@EnableCaching`/`@Cacheable` found | `application.properties` | **CONFIGURED ONLY** |
| Thymeleaf | Managed by Boot | Server-side HTML templating | All templates | `templates/*`, controllers return view names | **IMPLEMENTED** |
| Bootstrap | Local bundled JS only (`bootstrap.bundle.min.js`) | JS bundle present (no Bootstrap CSS file in repo) | `static/js/bootstrap.bundle.min.js` | `src/main/resources/static/js/bootstrap.bundle.min.js` | **PARTIALLY IMPLEMENTED** (JS asset present; no evidence of Bootstrap CSS usage) |
| JavaScript (custom) | N/A (vanilla JS) | UI behavior (theme, modals, toasts, tag input, AI fetch) | All pages include `app.js` | `static/js/app.js` | **IMPLEMENTED** |
| CSS (custom) | N/A | Design system/styles | `static/css/app.css` | `templates/fragments/layout.html` references it | **IMPLEMENTED** |
| Font Awesome | **Not found** | N/A | No dependency/CDN/reference found | searched templates/pom | **NOT IMPLEMENTED** |
| Lombok | Managed by Boot (optional) | Boilerplate reduction for getters/setters | Entities/DTO-like models use `@Getter/@Setter` | `model/*`, `pom.xml` | **IMPLEMENTED** |
| Maven | Wrapper uses Apache Maven 3.9.14 | Build/tooling | `mvnw`, `mvnw.cmd`, `.mvn/wrapper/*` | `.mvn/wrapper/maven-wrapper.properties` | **IMPLEMENTED** |
| JUnit / Spring Boot Test | Managed by Boot (JUnit Jupiter via starter) | Web-layer smoke tests | `PageRenderingTests.java` | `pom.xml`, `src/test/java/...` | **IMPLEMENTED** (minimal) |
| Docker | N/A (Docker Desktop/Engine runtime) | Runs infra containers | Postgres/Redis services | `docker-compose.yml` | **PARTIALLY IMPLEMENTED** (infra only) |
| Docker Compose | Compose file v3.8 | Declares infra services | Postgres/Redis | `docker-compose.yml` | **IMPLEMENTED** (infra compose) |

### 2.2 `pom.xml` Dependency Reference

| Dependency (artifact) | Declared purpose/comment in pom | Actual usage in codebase | Status |
|---|---|---|---|
| `spring-boot-starter-web` | "Spring Boot Web (Fixed)" | MVC controllers, `RestController`, exception handling, web config | **IMPLEMENTED** |
| `spring-boot-starter-data-jpa` | "Spring Data JPA" | Entities, repositories, `JpaSpecificationExecutor`, transactions | **IMPLEMENTED** |
| `postgresql` (runtime) | "PostgreSQL Driver" | Runtime datasource driver; configured in `application.properties` | **IMPLEMENTED** (runtime) |
| `spring-boot-starter-data-redis` | "Spring Boot Redis" | No Redis classes/annotations used; only properties present | **CONFIGURED ONLY / PARTIALLY IMPLEMENTED** |
| `spring-boot-starter-thymeleaf` | "Thymeleaf" | Server-rendered templates in `src/main/resources/templates` | **IMPLEMENTED** |
| `lombok` (optional) | "Lombok" | `@Getter/@Setter` on entities | **IMPLEMENTED** |
| `spring-boot-starter-validation` | "Bean Validation (jakarta.validation)" | `@Valid`, Jakarta validation annotations on DTOs and entity fields | **IMPLEMENTED** |
| `spring-boot-starter-test` (test) | "Spring Boot Test (Fixed)" | `@SpringBootTest`, MockMvc setup, JUnit Jupiter | **IMPLEMENTED** |
| `com.h2database:h2` (test) | In-memory DB for smoke tests | Test datasource override in test `application.properties` | **IMPLEMENTED** |
| `spring-security-test` (test) | Security test support | `csrf()`, `user()` post-processors, security MockMvc configurer | **IMPLEMENTED** |
| `spring-boot-starter-security` | "Spring Boot Security" | `SecurityConfig`, `UserDetails`, auth endpoints, CSRF | **IMPLEMENTED** |
| `jackson-databind` | "JSON Parsing..." (comment) | Used indirectly by Spring/Jackson; `GeminiService` uses `ObjectMapper`/`JsonNode` | **IMPLEMENTED** |

**Build plugins:**
- `maven-compiler-plugin` with Lombok annotation processor path (needed for Lombok compilation).
- `spring-boot-maven-plugin` excludes Lombok from repackaged artifact.


## 3. Project Directory Structure

### 3.1 Actual Repository Tree (relevant files)

```text
elite-coders/
├── .gitattributes
├── .gitignore
├── .mvn/
│   └── wrapper/
│       └── maven-wrapper.properties
├── .vscode/
│   └── settings.json
├── docker-compose.yml
├── mvnw
├── mvnw.cmd
├── pom.xml
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/
│   │   │       └── elite/
│   │   │           ├── EliteCodersApplication.java
│   │   │           ├── config/
│   │   │           │   ├── CustomUserDetails.java
│   │   │           │   ├── CustomUserDetailsService.java
│   │   │           │   ├── SecurityConfig.java
│   │   │           │   └── WebMvcConfig.java
│   │   │           ├── controller/
│   │   │           │   ├── ApiController.java
│   │   │           │   ├── AuthController.java
│   │   │           │   ├── DirectoryController.java
│   │   │           │   ├── EducationController.java
│   │   │           │   ├── ErrorPageController.java
│   │   │           │   ├── ProfileController.java
│   │   │           │   └── ProjectController.java
│   │   │           ├── dto/
│   │   │           │   ├── EducationForm.java
│   │   │           │   ├── ProfileForm.java
│   │   │           │   ├── ProjectForm.java
│   │   │           │   └── RegisterForm.java
│   │   │           ├── model/
│   │   │           │   ├── Education.java
│   │   │           │   ├── Project.java
│   │   │           │   ├── Role.java
│   │   │           │   ├── Skill.java
│   │   │           │   └── User.java
│   │   │           ├── repository/
│   │   │           │   ├── DeveloperQuery.java
│   │   │           │   ├── EducationRepository.java
│   │   │           │   ├── ProjectRepository.java
│   │   │           │   ├── SkillRepository.java
│   │   │           │   ├── UserRepository.java
│   │   │           │   └── UserSpecifications.java
│   │   │           ├── service/
│   │   │           │   ├── AccountService.java
│   │   │           │   ├── DirectoryService.java
│   │   │           │   ├── EducationService.java
│   │   │           │   ├── GeminiService.java
│   │   │           │   ├── PlatformStatsService.java
│   │   │           │   ├── ProjectService.java
│   │   │           │   └── SkillService.java
│   │   │           └── web/
│   │   │               ├── CurrentUserArg.java
│   │   │               ├── CurrentUserResolver.java
│   │   │               ├── GlobalExceptionHandler.java
│   │   │               ├── IconLibrary.java
│   │   │               ├── PageUrlBuilder.java
│   │   │               ├── TemplateModelAdvice.java
│   │   │               └── Toast.java
│   │   ├── resources/
│   │   │   ├── application.properties
│   │   │   ├── static/
│   │   │   │   ├── css/
│   │   │   │   │   └── app.css
│   │   │   │   └── js/
│   │   │   │       ├── app.js
│   │   │   │       └── bootstrap.bundle.min.js
│   │   │   └── templates/
│   │   │       ├── dashboard.html
│   │   │       ├── education-edit.html
│   │   │       ├── error.html
│   │   │       ├── error/
│   │   │       │   └── generic.html
│   │   │       ├── fragments/
│   │   │       │   └── layout.html
│   │   │       ├── index.html
│   │   │       ├── login.html
│   │   │       ├── profile.html
│   │   │       ├── project-edit.html
│   │   │       ├── projects.html
│   │   │       ├── register.html
│   │   │       ├── settings.html
│   │   │       └── skills.html
│   │   ├── java.zip                 (untracked archive; not used by Maven build)
│   │   └── resources.zip            (untracked archive; not used by Maven build)
│   └── test/
│       ├── java/
│       │   └── com/
│       │       └── elite/
│       │           └── PageRenderingTests.java
│       └── resources/
│           └── application.properties
├── target/                          (build output; generated)
└── (no README.md / no Dockerfile / no migration folders found)
```

### 3.2 Directory/File Responsibilities

| Path | What it contains | Why it exists | Key dependents |
|---|---|---|---|
| `pom.xml` | Maven coordinates, Boot parent, dependencies, plugins | Build configuration and dependency management | Maven wrapper, Spring Boot plugin |
| `docker-compose.yml` | Postgres + Redis services | Local infra bootstrap | `application.properties` defaults point to these ports/creds |
| `.mvn/wrapper/*`, `mvnw*` | Maven wrapper | Reproducible Maven version/build entrypoint | Developers/CI |
| `src/main/java/com/elite/EliteCodersApplication.java` | `@SpringBootApplication` main class | Bootstraps Spring context | All components |
| `config/` | Security + MVC argument resolver wiring | Cross-cutting app configuration | Controllers, services, templates |
| `controller/` | MVC and REST-style JSON endpoints | HTTP entry points / request orchestration | Services, DTOs, templates |
| `dto/` | Form backing objects + validation rules | Bind/validate user input | Controllers/templates/services |
| `model/` | JPA entities + enum | Persistence/domain data model | Repositories/services/templates |
| `repository/` | Spring Data repositories + query/spec support | DB access layer | Services |
| `service/` | Business/application services | Transactional operations and domain logic | Controllers |
| `web/` | View-model advice, resolver, URL builder, icons, toasts, exception handling | Shared web concerns and UI helpers | Controllers/templates/error rendering |
| `resources/application.properties` | Runtime config | DB/security/cache/thymeleaf/gemini/logging settings | Spring Boot auto-config |
| `resources/templates/` | Thymeleaf views/fragments | Server-side UI | Controllers + `TemplateModelAdvice` |
| `resources/static/` | CSS/JS assets | Client-side styling/behavior | Templates |
| `src/test/.../PageRenderingTests.java` | MockMvc web smoke tests | Regression checks for routing/templates/model wiring | Maven test phase |
| `src/test/resources/application.properties` | Test overrides (H2, no cache) | Run tests without PostgreSQL/Redis | Test context |
| `target/` | Compiled classes/test reports | Build output | Local/dev tooling only |

**Package/layer observations (important):**
- **Present:** `config`, `controller`, `dto`, `model`, `repository`, `service`, `web`.
- **Not present:** dedicated `security` package (security classes are in `config`), `mapper` package, `exception` package (exception handler is in `web`), API versioned package, migration package (`db/migration`), Dockerfile.


## 4. High-Level System Architecture

### 4.1 Current Architecture (Actual)

```mermaid
flowchart LR
    B[Browser] -->|HTTP GET/POST + form data + cookies| SS[Spring Security Filter Chain]
    SS --> MVC[Spring MVC DispatcherServlet]
    MVC --> C[Controllers\nAuth/Directory/Profile/Project/Education/Api/ErrorPage]
    C -->|@CurrentUserArg / model attrs| W[Web Support\nCurrentUserResolver\nTemplateModelAdvice\nPageUrlBuilder/IconLibrary/Toast]
    C --> S[Services\nAccount/Directory/Project/Education/Skill/PlatformStats/Gemini]
    W --> S
    S --> R[Spring Data Repositories\nUser/Project/Education/Skill + Specifications]
    R --> JPA[Hibernate / JPA]
    JPA --> PG[(PostgreSQL\nelite_coders_db)]
    C -->|view name + model| T[Thymeleaf Templates\nlayout + pages]
    T -->|HTML response| B

    subgraph Infra[Docker Compose infra (separate processes)]
      PG
      REDIS[(Redis\nconfigured only)]
    end

    S -. no direct Redis calls found .-> REDIS
    CFG[application.properties\nspring.cache.type=redis\nspring.data.redis.*] -. config only .-> REDIS
```

### 4.2 Component Responsibilities
- **Browser:** renders HTML, submits forms, runs `static/js/app.js` for theme/modal/toast/tag-input/AI fetch.
- **Spring Security filter chain (`SecurityConfig`):** enforces public/protected routes, form login, logout, CSRF, access denied handling.
- **Spring MVC:** maps URLs to controller methods, binds forms to DTOs/entities, validates `@Valid` inputs, resolves `@CurrentUserArg`.
- **Controllers:** orchestrate page/API requests, call services, populate model, return Thymeleaf view names or redirects/JSON.
- **Web support (`web` package):** resolves current user once per request, injects common model attributes, builds filter URLs, renders icons/toasts, maps exceptions to branded errors.
- **Services:** transactional business logic (registration/profile update/CRUD/queries/AI call).
- **Repositories:** JPA CRUD + custom queries/specifications for search and eager-loading.
- **PostgreSQL:** persistent storage for users/skills/projects/education and join table.
- **Redis:** declared infra/config only; **no application read/write/cache/session usage found**.
- **Thymeleaf:** renders server-side HTML using model attributes and fragments.

### 4.3 Frontend-to-Backend Communication Model
- Primary: HTML form submissions (`GET`/`POST`) and full-page navigation.
- Secondary: small authenticated JSON calls from JS (`fetch`) to `/api/skills` and `/api/bio`.
- Rendering: server-side Thymeleaf; no SPA router, no React/Vue/Angular code.

### 4.4 Missing/Not-Present Layers
- **No dedicated REST API layer for core domain CRUD** (only 2 utility JSON endpoints under `/api`).
- **No separate frontend app** (no `package.json`, no bundler).
- **No repository/service interfaces split by domain module** beyond simple classes.
- **No persistence migration layer** (no Flyway/Liquibase).
- **No app Dockerfile / app container service** in Compose.


## 5. Application Startup and Lifecycle

### 5.1 Build and Startup Sequence

1. **Maven resolves build** using `pom.xml` (Spring Boot parent `4.0.4`, Java 17). Wrapper (`mvnw` / `mvnw.cmd`, Maven 3.9.14) can be used.
2. **Spring Boot entry point**: `com.elite.EliteCodersApplication#main` calls `SpringApplication.run(EliteCodersApplication.class, args)`.
3. **Component scanning / auto-config** (`@SpringBootApplication`): discovers `config`, `controller`, `service`, `repository`, `web` components.
4. **Bean creation / DI** (constructor injection everywhere observed):
   - `SecurityConfig` creates `PasswordEncoder` and `SecurityFilterChain`.
   - `WebMvcConfig` registers `CurrentUserResolver` as MVC argument resolver.
   - `TemplateModelAdvice` wires `IconLibrary`, `PageUrlBuilder`, `CurrentUserResolver`.
   - Services/controllers wire repositories/services.
5. **Datasource auto-config**: reads `spring.datasource.*` (PostgreSQL by default). Hikari pool configured (`maximum-pool-size`, timeout).
6. **JPA/Hibernate init**: entities scanned (`User`, `Project`, `Education`, `Skill`), dialect PostgreSQL, `ddl-auto=${DDL_AUTO:update}` by default, `open-in-view=false`.
7. **Repository initialization**: Spring Data creates proxy implementations for `UserRepository`, `ProjectRepository`, `EducationRepository`, `SkillRepository`.
8. **Redis config**: properties `spring.cache.type=redis` and `spring.data.redis.*` are present; Redis starter is on classpath. **No `@EnableCaching` or cache manager usage in code was found.** Actual caching behavior is therefore not implemented in application code.
9. **Spring Security initialization**: builds filter chain with public matchers, form login, logout, CSRF enabled by default, access denied page.
10. **Embedded web server startup** (Tomcat via web starter; default Spring Boot behavior) on `${PORT:8080}`.
11. **Thymeleaf setup**: template resolver serves `.html` from `classpath:/templates/`; cache controlled by `spring.thymeleaf.cache`.

```mermaid
flowchart TD
    A[Maven build / mvnw spring-boot:run] --> B[EliteCodersApplication.main]
    B --> C[SpringApplication.run]
    C --> D[Auto-config + component scan]
    D --> E[Create beans / constructor DI]
    E --> F[Configure datasource Hikari + PostgreSQL]
    F --> G[Init JPA/Hibernate entities & repositories]
    G --> H[Read Redis/cache properties\n(no app cache usage found)]
    H --> I[Build Spring Security filter chain]
    I --> J[Start embedded web server :8080]
    J --> K[Thymeleaf ready to render templates]
    K --> L[Application accepts HTTP requests]
```

### 5.2 Startup vs HTTP Request
- **Startup:** happens once per process; creates beans, connects pools, prepares security/MVC.
- **HTTP request:** happens per user action; passes through security filter chain, MVC routing, controller/service/repository logic, DB access, template rendering, response.


## 6. Detailed Java Package and Class Documentation

### 6.1 Main Application Package

#### `com.elite.EliteCodersApplication`
- **File:** `src/main/java/com/elite/EliteCodersApplication.java`
- **Purpose:** Spring Boot bootstrap class.
- **Annotations:** `@SpringBootApplication` (enables configuration, component scan, auto-configuration).
- **Fields/constructors:** none.
- **Methods:**
  - `public static void main(String[] args)` — calls `SpringApplication.run(EliteCodersApplication.class, args)`.
- **Used by:** JVM/Maven/Spring Boot plugin as application entry point.
- **Execution flow:** process start -> `main()` -> Spring context initialization -> embedded server starts.

### 6.2 Configuration Package (`com.elite.config`)

#### `com.elite.config.SecurityConfig`
- **File:** `src/main/java/com/elite/config/SecurityConfig.java`
- **Purpose:** Central Spring Security configuration.
- **Annotations:** `@Configuration`, `@EnableWebSecurity`.
- **Dependencies/beans used by framework:** provides `PasswordEncoder` and `SecurityFilterChain` beans.
- **Constants:**
  - `PUBLIC_RESOURCES` = `/css/**`, `/js/**`, `/fonts/**`, `/images/**`, `/webjars/**`, `/favicon.ico`, `/error/**`.
- **Methods:**
  - `passwordEncoder(): PasswordEncoder` (`@Bean`) — returns `new BCryptPasswordEncoder()`. Used by `AccountService` for registration and by Spring Security auth for password verification.
  - `securityFilterChain(HttpSecurity http): SecurityFilterChain` (`@Bean`) — configures:
    - `authorizeHttpRequests`: permits `PUBLIC_RESOURCES`; permits `/`, `/login`, `/register`, `/skills`, `/projects`; permits `/u/**`, `/developer/**`; requires authentication for `anyRequest()` (including `/dashboard`, `/settings`, `/api/**`, `/projects/*` mutations, `/education/*`).
    - `formLogin`: custom login page `/login`; processing URL `/login`; username param `email`; password param `password`; default success `/dashboard` with `alwaysUse=true`; failure `/login?error`; permitAll.
    - `logout`: POST `/logout` (CSRF enabled means logout is POST-safe by default), success `/ ?signedOut=true`, invalidates HTTP session, clears authentication, deletes `JSESSIONID` cookie.
    - `exceptionHandling`: access denied page `/error/forbidden`.
    - `headers.frameOptions().sameOrigin()` (allows same-origin framing).
    - CSRF is **not disabled** (Spring Security default remains active). This is important for forms and `/api` fetch calls.
- **Communicates with:** browser login/logout forms, `CustomUserDetailsService` (indirect via security), `ErrorPageController`/error templates, all protected controllers.
- **Notes:** No role-based `hasRole(...)` rules; only authenticated-vs-public.

#### `com.elite.config.CustomUserDetails`
- **File:** `src/main/java/com/elite/config/CustomUserDetails.java`
- **Purpose:** Adapter from domain `User` entity to Spring Security `UserDetails`.
- **Implements:** `org.springframework.security.core.userdetails.UserDetails`.
- **Fields:** `private final User user`.
- **Constructor:** `CustomUserDetails(User user)`.
- **Methods:**
  - `getAuthorities()` — returns singleton `SimpleGrantedAuthority("ROLE_" + user.getRole().name())`.
  - `getPassword()` — returns `user.getPassword()` (BCrypt hash stored in DB).
  - `getUsername()` — returns `user.getEmail()` (email is login identifier).
  - `isAccountNonExpired()/isAccountNonLocked()/isCredentialsNonExpired()/isEnabled()` — all return `true` (no account state management).
  - `getUser()` — exposes wrapped domain `User`.
- **Used by:** `CustomUserDetailsService.loadUserByUsername()`; `AuthController.register()` creates one for auto-login.

#### `com.elite.config.CustomUserDetailsService`
- **File:** `src/main/java/com/elite/config/CustomUserDetailsService.java`
- **Purpose:** Loads user credentials for Spring Security form login.
- **Annotations:** `@Service`.
- **Implements:** `UserDetailsService`.
- **Dependencies:** `UserRepository userRepository` (constructor-injected).
- **Methods:**
  - `loadUserByUsername(String email)` — trims email, calls `userRepository.findByEmailIgnoreCase(...)`; throws `UsernameNotFoundException` if missing; returns `new CustomUserDetails(user)`.
- **Used by:** Spring Security authentication during `/login` form processing.

#### `com.elite.config.WebMvcConfig`
- **File:** `src/main/java/com/elite/config/WebMvcConfig.java`
- **Purpose:** Registers custom MVC argument resolver.
- **Annotations:** `@Configuration`.
- **Implements:** `WebMvcConfigurer`.
- **Dependencies:** `CurrentUserResolver currentUserResolver`.
- **Methods:**
  - `addArgumentResolvers(List<HandlerMethodArgumentResolver> resolvers)` — adds `currentUserResolver`.
- **Effect:** enables controller parameters annotated with `@CurrentUserArg User` to be resolved by `CurrentUserResolver`.

### 6.3 Web Package (Cross-cutting MVC/Security Support) (`com.elite.web`)

#### `com.elite.web.CurrentUserArg`
- **File:** `src/main/java/com/elite/web/CurrentUserArg.java`
- **Purpose:** Marker annotation for controller method parameters to inject the signed-in domain `User` (or `null`).
- **Annotations/meta:** `@Documented`, `@Target(ElementType.PARAMETER)`, `@Retention(RUNTIME)`.

#### `com.elite.web.CurrentUserResolver`
- **File:** `src/main/java/com/elite/web/CurrentUserResolver.java`
- **Purpose:** Resolves currently authenticated domain `User` from Spring Security context; memoizes per request.
- **Annotations:** `@Component("currentUser")`.
- **Implements:** `HandlerMethodArgumentResolver`.
- **Dependencies:** `AccountService accountService`.
- **Key constant:** `REQUEST_CACHE` attribute name.
- **Methods:**
  - `get()` — returns cached request user; else resolves from security context and caches `User` or `Boolean.TRUE` sentinel for anonymous.
  - `isAuthenticated()` — `get() != null`.
  - `require()` — `Optional.ofNullable(get())`.
  - `resolveFromSecurityContext()` — reads `SecurityContextHolder`; ignores null/unauthenticated/`anonymousUser`; loads by email via `accountService.findByEmail`.
  - `currentRequest()` — obtains current `HttpServletRequest` from `RequestContextHolder`.
  - `supportsParameter(MethodParameter)` — true only for `@CurrentUserArg` params of type `User`.
  - `resolveArgument(...)` — returns `get()`.
- **Used by:** `WebMvcConfig` registration; `TemplateModelAdvice`; controllers via `@CurrentUserArg`.

#### `com.elite.web.TemplateModelAdvice`
- **File:** `src/main/java/com/elite/web/TemplateModelAdvice.java`
- **Purpose:** Exposes shared model attributes to all controller-rendered views.
- **Annotations:** `@ControllerAdvice(annotations = Controller.class)`.
- **Dependencies:** `IconLibrary icon`, `PageUrlBuilder pageUrl`, `CurrentUserResolver currentUser`.
- **Methods:**
  - `applyTo(Model model, CsrfToken token)` — manually populates model for handlers not going through normal `@ModelAttribute` flow (used by exception/error handlers).
  - `icon()` (`@ModelAttribute("icon")`) returns `IconLibrary`.
  - `pageUrl()` (`@ModelAttribute("pageUrl")`) returns `PageUrlBuilder`.
  - `currentUser()` (`@ModelAttribute("currentUser")`) returns resolved signed-in `User` or null.
  - `csrfToken(CsrfToken token)` (`@ModelAttribute("csrfToken")`) exposes CSRF token for templates/JS meta tags.
- **Used by:** all Thymeleaf pages; `GlobalExceptionHandler`; `ErrorPageController`.

#### `com.elite.web.Toast`
- **File:** `src/main/java/com/elite/web/Toast.java`
- **Purpose:** Simple flash-message record carried via redirect attributes.
- **Type:** Java `record Toast(String variant, String message)`.
- **Factory methods:** `success(...)`, `error(...)`, `info(...)`.
- **Used by:** controllers adding `redirect.addFlashAttribute("toast", ...)`; `layout.html` renders it; `app.js` consumes `data-toast` attributes.

#### `com.elite.web.PageUrlBuilder`
- **File:** `src/main/java/com/elite/web/PageUrlBuilder.java`
- **Purpose:** Builds directory URLs preserving active filters (especially repeated `skills` params).
- **Annotations:** `@Component("pageUrl")`.
- **Methods:**
  - `build(DeveloperQuery criteria, int page)` — builds `/` URL with query params (`q`, repeated `skills`, `location`, `openToWork=true`, non-default `sort`, page>0).
  - `withoutSkills(criteria)` — same filters but clears skills and resets page.
  - `withoutTerm(criteria)`, `withoutLocation(criteria)`, `withoutOpenToWork(criteria)`.
  - `forSkill(String skillName)` — `/ ?skills=<name>`.
- **Used by:** `index.html` filter chips/pagination; profile/skill/dashboard links via `pageUrl.forSkill(...)`.

#### `com.elite.web.IconLibrary`
- **File:** `src/main/java/com/elite/web/IconLibrary.java`
- **Purpose:** Inline SVG icon provider exposed to Thymeleaf as `icon`.
- **Annotations:** `@Component("icon")`.
- **Implementation:** static map of named SVG strings (`stroke(...)` / `solid(...)` helpers), plus convenience methods (`search()`, `github()`, etc.).
- **Security/UI note:** icons are inline SVG fragments (trusted static code). Templates render via `th:utext="${icon...}"`.
- **Used by:** all templates/fragments.

#### `com.elite.web.GlobalExceptionHandler`
- **File:** `src/main/java/com/elite/web/GlobalExceptionHandler.java`
- **Purpose:** Maps exceptions to branded error page (`error/generic`) with proper HTTP status.
- **Annotations:** `@ControllerAdvice`.
- **Dependencies:** `TemplateModelAdvice viewModel` (to populate shared model attrs when normal advice pass is bypassed).
- **Handlers:**
  - `NoSuchElementException` -> 404, "We could not find that" (logs debug).
  - `NoHandlerFoundException` -> 404, "Page not found".
  - `AccessDeniedException` -> 403, "Not your profile".
  - `Exception` -> 500, logs error, generic message.
- **Helper:** `errorPage(...)` sets `status`, `errorTitle`, `errorMessage` and returns `error/generic`.


### 6.4 Controller Package (`com.elite.controller`)

#### `com.elite.controller.AuthController`
- **File:** `src/main/java/com/elite/controller/AuthController.java`
- **Purpose:** Login/register pages and registration submission.
- **Annotations:** `@Controller`.
- **Dependencies:** `AccountService accountService`, `GeminiService geminiService` (constructor-injected).
- **Methods:**
  - `loginPage(@CurrentUserArg User viewer, @ModelAttribute("form") RegisterForm form, Model model)` — `@GetMapping("/login")`. If already signed in (`viewer != null`) redirects to `/dashboard`; otherwise adds `aiEnabled` (Gemini configured flag) and returns `login` view. (Note: `form` model attribute is present but login template uses Spring Security form-login params, not this bound object.)
  - `registerPage(@CurrentUserArg User viewer, Model model)` — `@GetMapping("/register")`. Redirects authenticated users to `/dashboard`; else puts empty `RegisterForm` as `form` and returns `register`.
  - `register(@Valid @ModelAttribute("form") RegisterForm form, BindingResult binding, Model model, RedirectAttributes redirect)` — `@PostMapping("/register")`. Flow: if bean validation errors -> return `register`; if password != confirmPassword -> reject `confirmPassword` (`mismatch`) and return; if email taken (`accountService.emailTaken`) -> reject `email` (`duplicate`) and return; calls `accountService.register(form)`; catches `IllegalStateException` to reject duplicate email; builds `CustomUserDetails` principal and sets `UsernamePasswordAuthenticationToken` in `SecurityContextHolder` (auto-login); adds success toast flash attribute; redirects to `/dashboard`.
- **Views/routes used:** `login.html`, `register.html`, redirect `/dashboard`.
- **Security:** `/login` and `/register` permitted by `SecurityConfig`.

#### `com.elite.controller.DirectoryController`
- **File:** `src/main/java/com/elite/controller/DirectoryController.java`
- **Purpose:** Public discovery/directory, skills catalogue, project board.
- **Annotations:** `@Controller`.
- **Constants:** `PAGE_SIZE=9`, `SPOTLIGHT_SIZE=3`, `TRENDING_SKILLS=14`, `PROJECTS_PAGE_SIZE=12`; `SORT_OPTIONS` list (`recent`, `name`, `name-desc`).
- **Dependencies:** `DirectoryService directoryService`, `PlatformStatsService statsService`, `SkillService skillService`.
- **Methods:**
  - `discover(...)` — `@GetMapping("/")`. Params: `q`, legacy `search`, `skills` list, `location`, `openToWork` (default false), `sort` (default `recent`), `page` (default 0), `signedOut` (default false), `@CurrentUserArg User viewer`. Handles legacy `?search=` by redirecting to encoded `?q=`. Builds `DeveloperQuery` (viewer id excluded when signed in). Adds model attrs: `criteria`, `results` (`DirectoryService.search`), `stats`, `spotlight`, `trendingSkills`, `sortOptions`; adds signed-out toast when `signedOut=true`. Returns `index`.
  - `skills(@RequestParam q, @CurrentUserArg viewer, Model)` — `@GetMapping("/skills")`. Filters top skills and all skill names by query (case-insensitive contains), computes `busiest` count, adds `topSkills`, `busiest`, `allSkillNames`, `term`, `stats`, `viewerId`. Returns `skills`.
  - `projects(@RequestParam page, @CurrentUserArg viewer, Model)` — `@GetMapping("/projects")`. Adds `board` (`directoryService.projectBoard`) and `stats`. Returns `projects`.
  - `viewerId(User)` helper.
- **Record:** `SortOption(String value, String label)`.

#### `com.elite.controller.ProfileController`
- **File:** `src/main/java/com/elite/controller/ProfileController.java`
- **Purpose:** Dashboard, public profile, settings.
- **Dependencies:** `AccountService`, `SkillService`, `GeminiService`.
- **Methods:**
  - `dashboard(@CurrentUserArg User viewer, Model)` — `@GetMapping("/dashboard")`. Loads full profile via `accountService.loadProfile(viewer.getId())`; adds `profile`, `profileForm` (mapped from profile), empty `projectForm`, empty `educationForm`, `aiEnabled`; returns `dashboard`.
  - `publicProfile(@PathVariable Long id, @CurrentUserArg viewer, Model)` — `@GetMapping("/u/{id}")`. Loads profile; if viewer is owner redirects to `/dashboard`; else adds `profile`, `profileForm`, `isOwnProfile=false`; returns `profile`.
  - `legacyProfilePath(@PathVariable id)` — `@GetMapping("/developer/{id}")` redirects to `/u/{id}`.
  - `settingsPage(@CurrentUserArg viewer, Model)` — `@GetMapping("/settings")`. Loads profile, adds `profile`, `profileForm`, `aiEnabled`, `skillSuggestions` (top 40 names). Returns `settings`.
  - `legacySettingsPath()` — `@GetMapping("/edit-profile")` redirects to `/settings`.
  - `updateSettings(@Valid @ModelAttribute("profileForm") ProfileForm form, BindingResult binding, @CurrentUserArg viewer, Model model, RedirectAttributes redirect)` — `@PostMapping("/settings")`. On validation errors re-renders `settings` with profile/aiEnabled/skillSuggestions. On success calls `accountService.updateProfile(viewer.getId(), form)`, adds toast, redirects `/dashboard`.
  - `toForm(User profile)` helper maps entity to `ProfileForm` (includes skills as comma-separated string via `SkillService.toInputValue`).

#### `com.elite.controller.ProjectController`
- **File:** `src/main/java/com/elite/controller/ProjectController.java`
- **Purpose:** Project CRUD (owner-only enforcement in service).
- **Annotations:** `@Controller`, `@RequestMapping("/projects")`.
- **Dependencies:** `ProjectService`, `AccountService`.
- **Methods:**
  - `create(...)` — `@PostMapping` (path `/projects`). Validates `ProjectForm`; on errors returns dashboard with modal reopened (`dashboardWithModal` sets `openModal=project` and needed model attrs). On success `projectService.create(viewer, form)`, toast, redirect `/dashboard`.
  - `editPage(@PathVariable id, @CurrentUserArg viewer, Model)` — `@GetMapping("/{id}/edit")`. Loads owned project, adds `projectId`, `projectForm`; returns `project-edit`.
  - `update(...)` — `@PostMapping("/{id}")`. Validates; on error returns `project-edit`; on success updates and redirects `/dashboard`.
  - `delete(@PathVariable id, @CurrentUserArg viewer, RedirectAttributes redirect)` — `@PostMapping("/{id}/delete")`. Deletes owned project, toast, redirect `/dashboard`.
  - `dashboardWithModal(Model, User, String modal)` helper.

#### `com.elite.controller.EducationController`
- **File:** `src/main/java/com/elite/controller/EducationController.java`
- **Purpose:** Education CRUD (owner-only enforcement in service).
- **Annotations:** `@Controller`, `@RequestMapping("/education")`.
- **Dependencies:** `EducationService`, `AccountService`.
- **Methods:** `create` (`POST /education`), `editPage` (`GET /education/{id}/edit`), `update` (`POST /education/{id}`), `delete` (`POST /education/{id}/delete`) with same pattern as projects; validation failure on create re-renders dashboard with `openModal=education`.

#### `com.elite.controller.ApiController`
- **File:** `src/main/java/com/elite/controller/ApiController.java`
- **Purpose:** Small authenticated JSON endpoints for settings UI.
- **Annotations:** `@RestController`, `@RequestMapping("/api")`.
- **Dependencies:** `GeminiService`, `SkillService`.
- **Methods:**
  - `generateBio(@RequestParam skills, @CurrentUserArg User viewer)` — `@PostMapping("/bio")`. Calls `geminiService.generateBio(skills)` and returns `Map` with `success`, `bio`, `message`.
  - `suggestSkills(@RequestParam q)` — `@GetMapping("/skills")`. Returns `{"skills": [...]}` from `skillService.suggestions(fragment, 8)`.
- **Security note:** endpoints fall under `anyRequest().authenticated()`; CSRF applies to POST `/api/bio` (JS sends CSRF header).

#### `com.elite.controller.ErrorPageController`
- **File:** `src/main/java/com/elite/controller/ErrorPageController.java`
- **Purpose:** Explicit branded error pages for selected status routes.
- **Dependencies:** `TemplateModelAdvice viewModel`.
- **Methods:**
  - `forbidden(Model, CsrfToken)` — `@GetMapping("/error/forbidden")`, returns `error/generic` with 403 model.
  - `unavailable(Model, CsrfToken)` — `@GetMapping("/error/unavailable")`, returns 503 page.
  - `error(...)` helper populates shared model attrs and status/title/message.


### 6.5 DTO Package (`com.elite.dto`)

DTOs are form-backing objects used by Thymeleaf `th:object` binding and Jakarta Bean Validation (`@Valid` in controllers).

| DTO | File | Fields / constraints | Used by |
|---|---|---|---|
| `RegisterForm` | `dto/RegisterForm.java` | `name` @NotBlank @Size(2..120); `email` @NotBlank @Email @Size<=190 @Pattern requires `@` and `.`; `password` @NotBlank @Size(8..72) @Pattern letter @Pattern digit; `confirmPassword` @NotBlank; `headline` @Size<=140 | `AuthController` register pages/submit, `login.html` model attr |
| `ProfileForm` | `dto/ProfileForm.java` | `name` @Size(2..120); `headline` @Size<=140; `bio` @Size<=600; `location` @Size<=80; `githubLink/linkedinLink/websiteLink` @Size<=255 and URL pattern `http(s)://...` or empty; `openToWork` boolean; `skills` @Size<=400 | `ProfileController` settings/dashboard; `ProjectController`/`EducationController` fallback dashboard model |
| `ProjectForm` | `dto/ProjectForm.java` | `title` @NotBlank @Size<=140; `description` @NotBlank @Size<=2000; `techStack` @Size<=255; `projectUrl`/`repoUrl` URL pattern/size; `featured` boolean | `ProjectController`, `dashboard.html`, `project-edit.html` |
| `EducationForm` | `dto/EducationForm.java` | `degree` @NotBlank @Size<=140; `institution` <=140; `startYear`/`endYear` <=20 and 4-digit regex or empty; `grade` <=60; `description` <=600 | `EducationController`, `dashboard.html`, `education-edit.html` |

### 6.6 Model / Entity Package (`com.elite.model`)

#### `User` (`model/User.java`)
- **Table:** `users` (`@Entity`, `@Table(name="users")`)
- **Purpose:** Core account/profile aggregate; owns projects, education entries, and skill associations.
- **Key annotations/choices:** Lombok `@Getter/@Setter`; `@OneToMany` sets with `cascade=ALL`, `orphanRemoval=true`, `@OrderBy("id desc")`; `@ManyToMany` for skills via `@JoinTable(name="user_skills")` with `@OrderBy("name asc")`; `FetchType.LAZY` on associations.
- **Important methods:** `addSkill/replaceSkills/addProject/addEducation`, `topSkillNames`, `primarySkill`, `initials`, `avatarVariant`, `profileCompletion`, `completionGaps`, `hasPublicProfile`, `githubUsername`.
- **Relationships:** one user -> many projects; one user -> many educations; many users <-> many skills.

| Field | Java type | DB mapping / constraints | Notes |
|---|---|---|---|
| `id` | `Long` | `@Id @GeneratedValue(IDENTITY)` | PK |
| `name` | `String` | `@Column(nullable=false,length=120)` | Required |
| `email` | `String` | `@Column(nullable=false,unique=true,length=190)` | Login identifier |
| `password` | `String` | `@Column(nullable=false,length=100)` | BCrypt hash |
| `headline` | `String` | `length=140` | Optional |
| `bio` | `String` | `length=600` | Optional |
| `githubLink` | `String` | `name=github_link,length=255` | Optional URL |
| `linkedinLink` | `String` | `length=255` | Optional URL |
| `location` | `String` | `length=80` | Optional |
| `websiteLink` | `String` | `name=website_link,length=255` | Optional URL |
| `openToWork` | `boolean` | `name=open_to_work,nullable=false` default false | Directory filter badge |
| `role` | `Role` | `@Enumerated(STRING), nullable=false,length=20`, default `USER` | Auth authority source |
| `createdAt` | `Instant` | `name=created_at, nullable=false` default now | Not displayed widely |
| `projects` | `Set<Project>` | `@OneToMany(mappedBy="user", cascade ALL, orphanRemoval)` | Owned children |
| `educations` | `Set<Education>` | same | Owned children |
| `skills` | `Set<Skill>` | `@ManyToMany` + join table `user_skills` | Skill catalog links |

#### `Project` (`model/Project.java`)
- **Table:** `projects`
- **Purpose:** A user's published project/showcase item.
- **Relationships:** `@ManyToOne(fetch=LAZY, optional=false) @JoinColumn(name="user_id", nullable=false)` to `User`.
- **Helper methods:** `createdOn()`, `techTags()` (splits comma-separated stack), `summary(maxLength)`.

| Field | Java type | DB mapping / constraints | Notes |
|---|---|---|---|
| `id` | `Long` | PK IDENTITY | |
| `title` | `String` | `nullable=false,length=140` | Required |
| `description` | `String` | `TEXT` | Long description |
| `techStack` | `String` | `name=tech_stack,length=255` | Comma-separated |
| `projectUrl` | `String` | `name=project_url,length=255` | Optional |
| `repoUrl` | `String` | `name=repo_url,length=255` | Optional |
| `featured` | `boolean` | `name=is_featured,nullable=false` default false | UI badge/order hint |
| `createdAt` | `Instant` | `name=created_at` | default now; nullable in mapping |
| `user` | `User` | FK `user_id` not null | Owner |

#### `Education` (`model/Education.java`)
- **Table:** `education`
- **Purpose:** Education/certification entry for a user.
- **Relationships:** `@ManyToOne(fetch=LAZY, optional=false)` to `User`.
- **Helpers:** `isOngoing()`, `period()`.

| Field | Java type | DB mapping / constraints | Notes |
|---|---|---|---|
| `id` | `Long` | PK IDENTITY | |
| `degree` | `String` | `nullable=false,length=140` | Required |
| `institution` | `String` | `length=140` | Optional |
| `startYear` | `String` | `name=start_year,length=20` | String year |
| `endYear` | `String` | `name=end_year,length=20` | Blank/null => ongoing |
| `grade` | `String` | `name=grade,length=60` | Optional |
| `description` | `String` | `TEXT` | Optional |
| `createdAt` | `Instant` | `name=created_at` | default now |
| `user` | `User` | FK `user_id` not null | Owner |

#### `Skill` (`model/Skill.java`)
- **Table:** `skills`
- **Purpose:** Canonical skill name used for profile tagging and directory filtering.

| Field | Java type | DB mapping / constraints | Notes |
|---|---|---|---|
| `id` | `Long` | PK IDENTITY | |
| `name` | `String` | `nullable=false,unique=true,length=60` | Canonical display name |

#### `Role` (`model/Role.java`)
- **Type:** enum (`USER`, `ADMIN`)
- **Purpose:** persisted on `User.role`; converted to Spring Security authority `ROLE_USER`/`ROLE_ADMIN`.
- **Actual authorization effect:** no role-restricted routes; only authentication-required routes.


### 6.7 Repository Package (`com.elite.repository`)

#### `UserRepository` (`repository/UserRepository.java`)
- **Extends:** `JpaRepository<User, Long>`, `JpaSpecificationExecutor<User>`.
- **Purpose:** User persistence, profile graph loads, directory lookups/stats.
- **Custom methods:**
  - `findByEmailIgnoreCase(String email)` — login/lookup.
  - `existsByEmailIgnoreCase(String email)` — registration uniqueness check.
  - `findProfileById(Long id)` (`@EntityGraph` skills/projects/educations; JPQL distinct) — profile/dashboard/settings load.
  - `findAllWithPreviewByIdIn(List<Long> ids)` (`@EntityGraph`) — batch-load card preview data for directory page.
  - `countByOpenToWorkTrue()` — platform stats.
  - `findRecent(Pageable, viewerId)` (`@EntityGraph` skills, JPQL excludes viewer when provided) — fallback recent members.
  - `findMostActive(Pageable, viewerId)` (JPQL ordered by project count) — spotlight.

#### `ProjectRepository` (`repository/ProjectRepository.java`)
- **Extends:** `JpaRepository<Project, Long>`.
- **Methods:** `findByIdWithOwner(id)` join fetch user; `existsByIdAndUserId`; `findByIdAndUserId` (ownership); `findByUserIdOrderByIdDesc`; `findAllWithOwners(Pageable)` join fetch user ordered featured desc then id desc.
- **Used by:** `ProjectService`, `DirectoryService`, `PlatformStatsService`, tests.

#### `EducationRepository` (`repository/EducationRepository.java`)
- **Extends:** `JpaRepository<Education, Long>`.
- **Methods:** `findByIdWithOwner`, `existsByIdAndUserId`, `findByIdAndUserId`.
- **Used by:** `EducationService`, tests.

#### `SkillRepository` (`repository/SkillRepository.java`)
- **Extends:** `JpaRepository<Skill, Long>`.
- **Methods:** `findByNameIgnoreCase`, `existsByNameIgnoreCase`, `findByNameInIgnoreCase`, `findByNameContainingIgnoreCaseOrderByNameAsc`, `findAllSkillNames()` (JPQL distinct names from users join skills), `countSkillUsage(Pageable)` returns `Object[]` rows `[name,count]`.
- **Used by:** `SkillService`, `PlatformStatsService`.

#### `DeveloperQuery` (`repository/DeveloperQuery.java`)
- **Type:** record (immutable filter value).
- **Fields:** `term`, `skills`, `location`, `openToWorkOnly`, `viewerId`, `sort`.
- **Behavior:** normalizes nulls/blanks; trims/deduplicates skills; default sort `recent`.
- **Helpers:** `browse(viewerId, sort)`, `hasTerm/hasSkills/hasLocation/isFiltered`.
- **Used by:** `DirectoryController`, `DirectoryService`, `UserSpecifications`, `PageUrlBuilder`.

#### `UserSpecifications` (`repository/UserSpecifications.java`)
- **Purpose:** Builds dynamic JPA `Specification<User>` for directory search.
- **Sorts:** `recent` (id desc), `name` asc, `name-desc` desc.
- **`matching(DeveloperQuery)` logic:**
  - exclude viewer if present (`id <> viewerId`)
  - optional `openToWork=true`
  - optional location case-insensitive LIKE
  - optional "has all skills" via correlated subquery (`group by/having count = selected skills count`)
  - optional free-text term: splits words and ANDs them; each word matches name OR headline OR bio OR skill name (left join skills, `distinct`)
  - escapes `%`, `_`, `\` in LIKE patterns.
- **Used by:** `DirectoryService.search()`.

### 6.8 Service Package (`com.elite.service`)

#### `AccountService` (`service/AccountService.java`)
- **Purpose:** account lookup/registration/profile update.
- **Deps:** `UserRepository`, `SkillService`, `PasswordEncoder`.
- **Methods:** `findByEmail` (trim + ignore case), `emailTaken`, `loadProfile` (graph load or `NoSuchElementException`), `register(RegisterForm)` (normalizes email, checks duplicate, encodes password with BCrypt, saves), `updateProfile(id, ProfileForm)` (loads managed profile, updates fields, resolves/replaces skills when provided), `trimToNull`.

#### `DirectoryService` (`service/DirectoryService.java`)
- **Purpose:** directory/search/spotlight/project board queries and page shaping.
- **Deps:** `UserRepository`, `ProjectRepository`.
- **Methods:** `search(criteria,page,size)` (spec + sort, fallback to last page when out of range, batch preview load), `recent(...)` (recent spec query), `spotlight(viewerId,limit)` (most active then fallback to recent), `withPreviews(users)` (batch `findAllWithPreviewByIdIn` to avoid N+1/lazy issues), `projectBoard(page,size)` (owners fetched; fallback last page).
- **Records:** `ProjectPage(...)`, `DirectoryResult(...)` with pagination helpers.

#### `ProjectService` (`service/ProjectService.java`)
- **Purpose:** project CRUD with owner checks.
- **Deps:** `ProjectRepository`, `UserRepository` (injected; currently not directly used).
- **Methods:** `toForm`, `loadOwned`, `create` (bind form to new `Project`, `owner.addProject`, save), `update` (owned only), `delete` (owned only), `ownedProject` (throws `AccessDeniedException` when actor null, `NoSuchElementException` when not owned/found), `apply` trims fields.

#### `EducationService` (`service/EducationService.java`)
- **Purpose:** education CRUD with owner checks.
- **Deps:** `EducationRepository`.
- **Methods:** `toForm`, `loadOwned`, `create`, `update`, `delete`, `ownedEducation`, `apply`.

#### `SkillService` (`service/SkillService.java`)
- **Purpose:** parse/normalize skills and maintain skill catalog.
- **Constants:** `MAX_SKILLS_PER_PROFILE=15`, `MAX_SKILL_LENGTH=40`.
- **Methods:** `resolveAll(rawInput)` (parse, dedupe case-insensitively, load existing by name, create missing), `parseNames` (split by comma/semicolon/newline, trim/collapse spaces, cap length/count), `allSkillNames`, `topSkills(limit)` maps count query rows to `SkillCount`, `suggestions(fragment,limit)`, `findByName`, `toInputValue`.
- **Record:** `SkillCount(name, developers)` with `barPercent(max)`.

#### `PlatformStatsService` (`service/PlatformStatsService.java`)
- **Purpose:** live landing-page stats from DB.
- **Methods:** `current()` returns counts (`users`, `projects`, `skills`, `openToWork`).
- **Record:** `PlatformStats(...)` with `isEmpty()` and `safeDevelopers()`.

#### `GeminiService` (`service/GeminiService.java`)
- **Purpose:** optional Gemini API bio draft generation.
- **Config:** `gemini.api.url`, `gemini.api.key` (blank by default).
- **Behavior:** checks config; sanitizes skill input; POSTs prompt to Gemini generateContent endpoint using `RestTemplate` + timeout (12s); parses candidate text via Jackson; returns `BioResult`.
- **Status:** **IMPLEMENTED as optional integration** (network call) but depends on external key/service; no caching/retry/circuit breaker.


## 7. Complete Request Mapping and Route Reference

### 7.1 Route Inventory

| HTTP Method | Route | Controller Method | Auth? | Purpose | Template / Result |
|---|---|---|---|---|---|
| GET | `/` | `DirectoryController.discover(...)` | Public | Developer directory with search/filter/sort/pagination | `index.html` |
| GET | `/skills` | `DirectoryController.skills(...)` | Public | Skills catalogue with usage counts/filter | `skills.html` |
| GET | `/projects` | `DirectoryController.projects(...)` | Public | Project board (paginated) | `projects.html` |
| GET | `/login` | `AuthController.loginPage(...)` | Public (redirects to dashboard if already logged in) | Login page | `login.html` or redirect `/dashboard` |
| GET | `/register` | `AuthController.registerPage(...)` | Public (redirects if logged in) | Registration page | `register.html` or redirect `/dashboard` |
| POST | `/register` | `AuthController.register(...)` | Public | Validate/register user, auto-login | redirect `/dashboard` or `register.html` on errors |
| GET | `/dashboard` | `ProfileController.dashboard(...)` | Authenticated | Signed-in user's profile hub | `dashboard.html` |
| GET | `/u/{id}` | `ProfileController.publicProfile(...)` | Public | Public developer profile | `profile.html` or redirect `/dashboard` if own id |
| GET | `/developer/{id}` | `ProfileController.legacyProfilePath(...)` | Public | Legacy profile URL | redirect `/u/{id}` |
| GET | `/settings` | `ProfileController.settingsPage(...)` | Authenticated | Profile settings editor | `settings.html` |
| POST | `/settings` | `ProfileController.updateSettings(...)` | Authenticated | Save profile settings | redirect `/dashboard` or `settings.html` |
| GET | `/edit-profile` | `ProfileController.legacySettingsPath()` | Authenticated (matched by anyRequest) | Legacy settings URL | redirect `/settings` |
| POST | `/projects` | `ProjectController.create(...)` | Authenticated | Create project for current user | redirect `/dashboard` or `dashboard.html` (modal open) |
| GET | `/projects/{id}/edit` | `ProjectController.editPage(...)` | Authenticated | Edit owned project form | `project-edit.html` |
| POST | `/projects/{id}` | `ProjectController.update(...)` | Authenticated | Update owned project | redirect `/dashboard` or `project-edit.html` |
| POST | `/projects/{id}/delete` | `ProjectController.delete(...)` | Authenticated | Delete owned project | redirect `/dashboard` |
| POST | `/education` | `EducationController.create(...)` | Authenticated | Create education entry | redirect `/dashboard` or `dashboard.html` |
| GET | `/education/{id}/edit` | `EducationController.editPage(...)` | Authenticated | Edit owned education entry | `education-edit.html` |
| POST | `/education/{id}` | `EducationController.update(...)` | Authenticated | Update owned education | redirect `/dashboard` or `education-edit.html` |
| POST | `/education/{id}/delete` | `EducationController.delete(...)` | Authenticated | Delete owned education | redirect `/dashboard` |
| POST | `/api/bio` | `ApiController.generateBio(...)` | Authenticated + CSRF | Generate AI bio draft (JSON) | JSON `{success,bio,message}` |
| GET | `/api/skills` | `ApiController.suggestSkills(...)` | Authenticated | Skill autocomplete suggestions (JSON) | JSON `{skills:[...]}` |
| GET | `/error/forbidden` | `ErrorPageController.forbidden(...)` | Public (error path permitted) | Branded 403 page | `error/generic.html` (403) |
| GET | `/error/unavailable` | `ErrorPageController.unavailable(...)` | Public (error path permitted) | Branded 503 page | `error/generic.html` (503) |
| POST | `/login` | Spring Security formLogin processing (not a controller method) | Public | Authenticate credentials | redirect `/dashboard` or `/login?error` |
| POST | `/logout` | Spring Security logout (not a controller method) | Public endpoint but CSRF-protected POST expected | Invalidate session/logout | redirect `/?signedOut=true` |

**Controller mappings discovered:** 24 method-level mappings in `controller/*` (`rg` count = 27 lines including 3 class-level `@RequestMapping` annotations).

### 7.2 Form Submission Inventory

| Form (template) | Method | Action | Bound object / params | Controller handler | Notes |
|---|---|---|---|---|---|
| `login.html` | POST | `@{/login}` | `email`, `password` | Spring Security form login | CSRF token auto-included by Thymeleaf |
| `register.html` | POST | `@{/register}` | `RegisterForm` (`th:object=${form}`) | `AuthController.register` | Field validation + duplicate checks |
| `settings.html` | POST | `@{/settings}` | `ProfileForm` | `ProfileController.updateSettings` | Includes skills hidden field managed by JS |
| `dashboard.html` (project modal) | POST | `@{/projects}` | `ProjectForm` | `ProjectController.create` | Reopens modal on validation failure |
| `dashboard.html` (education modal) | POST | `@{/education}` | `EducationForm` | `EducationController.create` | Reopens modal on validation failure |
| `dashboard.html` project delete | POST | `/projects/{id}/delete` | path id only | `ProjectController.delete` | JS confirm prompt |
| `dashboard.html` education delete | POST | `/education/{id}/delete` | path id only | `EducationController.delete` | JS confirm prompt |
| `project-edit.html` | POST | `/projects/{id}` | `ProjectForm` | `ProjectController.update` | |
| `project-edit.html` delete | POST | `/projects/{id}/delete` | path id only | `ProjectController.delete` | |
| `education-edit.html` | POST | `/education/{id}` | `EducationForm` | `EducationController.update` | |
| `education-edit.html` delete | POST | `/education/{id}/delete` | path id only | `EducationController.delete` | |
| `layout.html` nav logout (desktop/mobile) | POST | `@{/logout}` | none | Spring Security logout | POST required |
| `index.html` search console | GET | `@{/}` | `q, skills, sort, page, location, openToWork` | `DirectoryController.discover` | Live search JS may auto-submit |
| `skills.html` filter | GET | `@{/skills}` | `q` | `DirectoryController.skills` | |

### 7.3 Route Type Notes
- This is a **server-rendered MVC app**. Most routes return Thymeleaf views or redirects.
- **JSON endpoints (actual):** `POST /api/bio`, `GET /api/skills` (`ApiController`, `@RestController`).
- **Not present:** versioned REST CRUD API (`/api/v1/...`) for users/projects/education; no public JSON API.
- **Security filter endpoints (not controller code):** `POST /login`, `POST /logout`.


## 8. Complete Authentication and Authorization Architecture

### 8.1 Security Configuration (Actual)
- **Source:** `src/main/java/com/elite/config/SecurityConfig.java`
- **Annotations:** `@Configuration`, `@EnableWebSecurity`.
- **Password encoding bean:** `PasswordEncoder passwordEncoder()` returns `BCryptPasswordEncoder()`. Used by `AccountService.register()` and Spring Security authentication.
- **SecurityFilterChain (`HttpSecurity http`):**
  - `authorizeHttpRequests`:
    - `permitAll`: `PUBLIC_RESOURCES` (`/css/**`, `/js/**`, `/fonts/**`, `/images/**`, `/webjars/**`, `/favicon.ico`, `/error/**`)
    - `permitAll`: `/`, `/login`, `/register`, `/skills`, `/projects`
    - `permitAll`: `/u/**`, `/developer/**`
    - `anyRequest().authenticated()` (protects `/dashboard`, `/settings`, `/edit-profile`, `/projects/**` mutations, `/education/**`, `/api/**`, etc.)
  - `formLogin`: page `/login`, processing `/login`, username param `email`, password param `password`, `defaultSuccessUrl("/dashboard", true)`, failure `/login?error`.
  - `logout`: POST `/logout` (CSRF enabled), success `/?signedOut=true`, invalidate session, clear auth, delete `JSESSIONID`.
  - `exceptionHandling().accessDeniedPage("/error/forbidden")`.
  - `headers().frameOptions().sameOrigin()`.
  - **CSRF:** not disabled (default enabled). Thymeleaf forms include CSRF tokens; JS fetch uses meta token/header.

**Actual role behavior:** `CustomUserDetails.getAuthorities()` maps `User.role` to `ROLE_USER`/`ROLE_ADMIN`. No route uses role checks. **Role-specific authorization: NOT IMPLEMENTED**.

### 8.2 Registration Flow
1. Browser GET `/register` -> `AuthController.registerPage` (redirects if already authenticated) puts `RegisterForm` in model -> `register.html`.
2. User submits POST `/register` (CSRF token included).
3. `AuthController.register` validates `@Valid RegisterForm` (name/email/password rules). Checks password confirmation and duplicate email (`AccountService.emailTaken`).
4. `AccountService.register` normalizes email, rechecks uniqueness, encodes password via `PasswordEncoder` (BCrypt), creates `User` (role defaults to USER, createdAt now), saves via `UserRepository.save`.
5. Controller wraps saved user in `CustomUserDetails` and sets `UsernamePasswordAuthenticationToken` in `SecurityContextHolder` (auto-login, no re-authentication against password).
6. Redirect `/dashboard` with success toast.

```mermaid
sequenceDiagram
    autonumber
    participant B as Browser
    participant SS as Spring Security
    participant AC as AuthController
    participant AS as AccountService
    participant UR as UserRepository
    participant PE as PasswordEncoder(BCrypt)
    participant SC as SecurityContext
    participant DB as PostgreSQL

    B->>SS: GET /register
    SS->>AC: permitAll
    AC-->>B: register.html (RegisterForm)

    B->>SS: POST /register (form + CSRF)
    SS->>AC: CSRF validated, permitAll
    AC->>AC: @Valid binding + password match
    AC->>AS: emailTaken(email)?
    AS->>UR: existsByEmailIgnoreCase
    UR->>DB: SELECT exists
    DB-->>UR: false
    AC->>AS: register(form)
    AS->>PE: encode(raw password)
    PE-->>AS: bcrypt hash
    AS->>UR: save(User)
    UR->>DB: INSERT users
    DB-->>UR: saved user
    AC->>SC: setAuthentication(UsernamePasswordAuthenticationToken)
    AC-->>B: 302 /dashboard + flash toast
```

### 8.3 Login Flow
1. Browser GET `/login` -> `AuthController.loginPage` renders `login.html`.
2. Browser POST `/login` with `email` and `password` (and CSRF).
3. Spring Security form-login filter intercepts `/login` (not controller): uses `CustomUserDetailsService.loadUserByUsername(email)`.
4. `CustomUserDetailsService` calls `UserRepository.findByEmailIgnoreCase(trimmed email)`; throws `UsernameNotFoundException` if absent.
5. Returns `CustomUserDetails` wrapping `User`. Spring Security compares submitted password with stored BCrypt hash using `PasswordEncoder`.
6. On success: security context stored in HTTP session (default Spring Security session strategy), redirect to `/dashboard`.
7. On failure: redirect `/login?error`; `login.html` shows error block.

```mermaid
sequenceDiagram
    autonumber
    participant B as Browser
    participant SS as Spring Security Filter
    participant UDS as CustomUserDetailsService
    participant UR as UserRepository
    participant DB as PostgreSQL
    participant PE as PasswordEncoder

    B->>SS: POST /login (email,password,CSRF)
    SS->>UDS: loadUserByUsername(email)
    UDS->>UR: findByEmailIgnoreCase(email)
    UR->>DB: SELECT user
    DB-->>UR: User row
    UR-->>UDS: Optional<User>
    UDS-->>SS: CustomUserDetails
    SS->>PE: matches(raw, bcryptHash)
    PE-->>SS: true
    SS->>SS: create authenticated SecurityContext + HTTP session
    SS-->>B: 302 /dashboard
```

### 8.4 Protected Page Access Flow
1. Anonymous browser requests `/dashboard`.
2. Spring Security filter chain sees `anyRequest().authenticated()` and no authentication -> redirects to `/login`.
3. After login, request to protected page passes filter; `CurrentUserResolver` reads `SecurityContextHolder` and loads domain `User` by email (cached per request).
4. Controller uses `@CurrentUserArg User viewer` and renders template.

```mermaid
sequenceDiagram
    autonumber
    participant B as Browser
    participant SS as SecurityFilterChain
    participant CUR as CurrentUserResolver
    participant AS as AccountService
    participant PC as ProfileController
    participant DB as PostgreSQL

    B->>SS: GET /dashboard (no session)
    SS-->>B: 302 /login

    B->>SS: GET /dashboard (authenticated session)
    SS->>CUR: resolve @CurrentUserArg
    CUR->>AS: findByEmail(securityContext name)
    AS->>DB: SELECT user by email
    DB-->>AS: User
    CUR-->>PC: viewer User
    PC->>AS: loadProfile(viewer.id)
    AS->>DB: SELECT profile graph
    DB-->>PC: User + collections
    PC-->>B: dashboard.html
```

### 8.5 Logout Flow
1. User submits POST `/logout` form (CSRF token). (JS/nav uses form button.)
2. Spring Security logout handler matches `/logout`, invalidates HTTP session, clears authentication, deletes `JSESSIONID` cookie.
3. Redirect to `/?signedOut=true`.
4. `DirectoryController.discover` sees `signedOut=true` and adds success toast.

```mermaid
sequenceDiagram
    autonumber
    participant B as Browser
    participant SS as Spring Security Logout
    participant DC as DirectoryController

    B->>SS: POST /logout (CSRF)
    SS->>SS: invalidate session + clear auth + delete JSESSIONID
    SS-->>B: 302 /?signedOut=true
    B->>SS: GET /?signedOut=true
    SS->>DC: permitAll
    DC-->>B: index.html + "Signed out" toast
```

### 8.6 Session / CSRF / Roles (Actual State)
- **Session-based auth:** YES (Spring Security default HTTP session). No JWT configuration found.
- **JSESSIONID cookie:** deleted on logout by config; creation/management handled by servlet container/Spring Security defaults.
- **CSRF:** enabled by default. State-changing routes use POST forms; `/api/bio` POST expects CSRF header from JS (`app.js` reads meta tags exposed by `TemplateModelAdvice`).
- **Role model:** `Role.USER/ADMIN` exists. Authority string is `ROLE_` + enum name.
- **Role enforcement:** **NOT IMPLEMENTED** (no `hasRole`, no admin routes).
- **Ownership enforcement:** implemented in services (`ProjectService.ownedProject`, `EducationService.ownedEducation`) by checking actor and `findByIdAndUserId`.


## 9. Database Architecture and Data Model

### 9.1 Database Configuration
- **DB:** PostgreSQL (`spring.datasource.url` default `jdbc:postgresql://localhost:5432/elite_coders_db`).
- **Credentials (default dev):** `elite_user` / `elite_password` (from properties and docker-compose). Should be overridden by env vars in real deployments.
- **Driver:** `org.postgresql.Driver`.
- **Hibernate dialect:** `org.hibernate.dialect.PostgreSQLDialect`.
- **Schema strategy:** `spring.jpa.hibernate.ddl-auto=${DDL_AUTO:update}` (default update).
- **SQL logging:** `spring.jpa.show-sql=${SHOW_SQL:false}` and `format_sql=true`.
- **Open Session in View:** disabled (`spring.jpa.open-in-view=false`) — important; code uses entity graphs/fetch joins/service transactions.
- **Migrations:** no Flyway/Liquibase dependencies or migration scripts found. **NOT IMPLEMENTED**.

### 9.2 Entity Relationship Diagram

```mermaid
erDiagram
    USERS ||--o{ PROJECTS : owns
    USERS ||--o{ EDUCATION : owns
    USERS ||--o{ USER_SKILLS : has
    SKILLS ||--o{ USER_SKILLS : tagged

    USERS {
        bigint id PK
        varchar name
        varchar email UK
        varchar password
        varchar headline
        varchar bio
        varchar github_link
        varchar linkedin_link
        varchar location
        varchar website_link
        boolean open_to_work
        varchar role
        timestamp created_at
    }

    PROJECTS {
        bigint id PK
        varchar title
        text description
        varchar tech_stack
        varchar project_url
        varchar repo_url
        boolean is_featured
        timestamp created_at
        bigint user_id FK
    }

    EDUCATION {
        bigint id PK
        varchar degree
        varchar institution
        varchar start_year
        varchar end_year
        varchar grade
        text description
        timestamp created_at
        bigint user_id FK
    }

    SKILLS {
        bigint id PK
        varchar name UK
    }

    USER_SKILLS {
        bigint user_id FK
        bigint skill_id FK
    }
```

**Relationship ownership:**
- `Project.user` is owning side (`@ManyToOne` + `@JoinColumn user_id`); `User.projects` is inverse (`mappedBy="user"`).
- `Education.user` is owning side; `User.educations` inverse.
- `User.skills` declares `@JoinTable user_skills` (owning side of many-to-many).

### 9.3 Data Dictionary

#### `users`
| Column | Type (JPA intent) | Null | Unique | Notes |
|---|---|---:|---:|---|
| `id` | BIGINT identity | No | PK | generated |
| `name` | VARCHAR(120) | No | No | |
| `email` | VARCHAR(190) | No | Yes | login key |
| `password` | VARCHAR(100) | No | No | BCrypt hash |
| `headline` | VARCHAR(140) | Yes | No | |
| `bio` | VARCHAR(600) | Yes | No | |
| `github_link` | VARCHAR(255) | Yes | No | |
| `linkedin_link` | VARCHAR(255) | Yes | No | |
| `location` | VARCHAR(80) | Yes | No | |
| `website_link` | VARCHAR(255) | Yes | No | |
| `open_to_work` | BOOLEAN | No | No | default false |
| `role` | VARCHAR(20) | No | No | enum string |
| `created_at` | TIMESTAMP | No | No | Instant |

#### `projects`
| Column | Type (JPA intent) | Null | Unique | Notes |
|---|---|---:|---:|---|
| `id` | BIGINT identity | No | PK | |
| `title` | VARCHAR(140) | No | No | |
| `description` | TEXT | Yes | No | |
| `tech_stack` | VARCHAR(255) | Yes | No | CSV string |
| `project_url` | VARCHAR(255) | Yes | No | |
| `repo_url` | VARCHAR(255) | Yes | No | |
| `is_featured` | BOOLEAN | No | No | default false |
| `created_at` | TIMESTAMP | Yes (annotation) | No | field default set |
| `user_id` | BIGINT FK | No | No | references users.id |

#### `education`
| Column | Type (JPA intent) | Null | Unique | Notes |
|---|---|---:|---:|---|
| `id` | BIGINT identity | No | PK | |
| `degree` | VARCHAR(140) | No | No | |
| `institution` | VARCHAR(140) | Yes | No | |
| `start_year` | VARCHAR(20) | Yes | No | |
| `end_year` | VARCHAR(20) | Yes | No | |
| `grade` | VARCHAR(60) | Yes | No | |
| `description` | TEXT | Yes | No | |
| `created_at` | TIMESTAMP | Yes (annotation) | No | |
| `user_id` | BIGINT FK | No | No | references users.id |

#### `skills` / `user_skills`
| Table/Column | Type | Null | Unique | Notes |
|---|---|---:|---:|---|
| `skills.id` | BIGINT identity | No | PK | |
| `skills.name` | VARCHAR(60) | No | Yes | canonical name |
| `user_skills.user_id` | BIGINT FK | No | part of join | join table |
| `user_skills.skill_id` | BIGINT FK | No | part of join | join table |

### 9.4 Schema/ORM Notes
- **JPA annotations are verified in code.** Actual physical DB schema may differ if DB was created earlier or `ddl-auto` behavior changed.
- **Cascade/orphanRemoval:** deleting a `User` entity via JPA would cascade to projects/educations and remove orphans. `Skill` rows are shared (many-to-many) and are not deleted by user removal.
- **No explicit indexes** declared beyond PK/unique constraints from annotations.
- **No migration scripts** (Flyway/Liquibase) found.
- **Open-in-view disabled:** templates must not trigger lazy loads unexpectedly; services/repositories use `@EntityGraph`/join fetches.


## 10. Detailed Data Flow and End-to-End Feature Flows

### 10.0 Actual Package/Component Dependency Diagram (Current)

```mermaid
flowchart TB
    App[com.elite.EliteCodersApplication]
    Cfg[config\nSecurityConfig\nCustomUserDetailsService\nCustomUserDetails\nWebMvcConfig]
    Web[web\nCurrentUserResolver\nCurrentUserArg\nTemplateModelAdvice\nGlobalExceptionHandler\nPageUrlBuilder\nIconLibrary\nToast]
    Ctrl[controller\nAuth/Directory/Profile/Project/Education/Api/ErrorPage]
    Dto[dto\nRegister/Profile/Project/Education Form]
    Svc[service\nAccount/Directory/Project/Education/Skill/PlatformStats/Gemini]
    Repo[repository\nUser/Project/Education/Skill\nUserSpecifications\nDeveloperQuery]
    Model[model\nUser/Project/Education/Skill/Role]
    Tpl[templates + static css/js]

    App --> Cfg
    App --> Web
    App --> Ctrl
    App --> Svc
    App --> Repo
    Ctrl --> Dto
    Ctrl --> Svc
    Ctrl --> Web
    Ctrl --> Tpl
    Web --> Svc
    Cfg --> Repo
    Cfg --> Model
    Svc --> Repo
    Svc --> Model
    Svc --> Dto
    Repo --> Model
```

### 10.1 Homepage / Developer Discovery

**Route:** `GET /` (`DirectoryController.discover`)
**Template:** `templates/index.html`

**Flow:** Browser -> Security permitAll -> `DirectoryController.discover(...)` -> builds `DeveloperQuery` (normalizes term/skills/location/openToWork/sort, excludes viewer) -> `DirectoryService.search()` uses `UserSpecifications.matching()` + `UserRepository.findAll(spec,pageable)` -> fallback to last page if out-of-range -> `UserRepository.findAllWithPreviewByIdIn()` batch-loads skills/projects/educations for cards -> `PlatformStatsService.current()` counts users/projects/skills/open-to-work -> `SkillService.topSkills()` -> `DirectoryService.spotlight()` (most active or recent) -> model attrs (`criteria`, `results`, `stats`, `spotlight`, `trendingSkills`, `sortOptions`) -> Thymeleaf renders cards/filters/pagination.

```mermaid
flowchart LR
    B[Browser] -->|GET /?q&skills&location&openToWork&sort&page| SEC[Security: permitAll]
    SEC --> DC[DirectoryController.discover]
    DC --> DQ[DeveloperQuery]
    DC --> DS[DirectoryService.search]
    DS --> USpec[UserSpecifications.matching]
    DS --> UR[UserRepository.findAll + findAllWithPreviewByIdIn]
    UR --> DB[(PostgreSQL)]
    DC --> PSS[PlatformStatsService.current]
    PSS --> DB
    DC --> SSvc[SkillService.topSkills]
    SSvc --> DB
    DC --> M[Model: criteria/results/stats/spotlight/trendingSkills]
    M --> T[index.html Thymeleaf]
    T --> B
```

### 10.2 User Registration
See [8.2](#82-registration-flow). End-to-end: form -> DTO validation -> `AccountService.register()` -> BCrypt -> `UserRepository.save()` -> SecurityContext auto-login -> redirect dashboard.

### 10.3 User Login
See [8.3](#83-login-flow). Spring Security handles POST `/login`; `CustomUserDetailsService` + `UserRepository.findByEmailIgnoreCase()` + BCrypt verification.

### 10.4 Dashboard

**Route:** `GET /dashboard` (`ProfileController.dashboard`)
**Template:** `templates/dashboard.html`

```mermaid
sequenceDiagram
    autonumber
    participant B as Browser
    participant SS as Security
    participant PC as ProfileController
    participant AS as AccountService
    participant UR as UserRepository
    participant GS as GeminiService
    participant T as dashboard.html

    B->>SS: GET /dashboard (session cookie)
    SS->>PC: authenticated
    PC->>AS: loadProfile(viewer.id)
    AS->>UR: findProfileById(id) (@EntityGraph skills/projects/educations)
    UR-->>AS: User graph
    AS-->>PC: profile
    PC->>GS: isConfigured()
    PC->>T: model(profile, profileForm, projectForm, educationForm, aiEnabled)
    T-->>B: HTML
```

### 10.5 Profile Editing (Settings)

**GET `/settings`** loads profile + form + skill suggestions. **POST `/settings`** validates `ProfileForm`, updates user and resolves skills.

```mermaid
sequenceDiagram
    autonumber
    participant B as Browser
    participant PC as ProfileController
    participant AS as AccountService
    participant SSvc as SkillService
    participant UR as UserRepository
    participant SR as SkillRepository
    participant DB as PostgreSQL

    B->>PC: GET /settings
    PC->>AS: loadProfile(viewer.id)
    AS->>UR: findProfileById
    UR->>DB: SELECT user+collections
    PC-->>B: settings.html (profileForm prefilled)

    B->>PC: POST /settings (ProfileForm + CSRF)
    PC->>PC: @Valid ProfileForm
    alt validation errors
        PC-->>B: settings.html with field errors
    else valid
        PC->>AS: updateProfile(viewer.id, form)
        AS->>UR: findProfileById
        AS->>SSvc: resolveAll(form.skills)
        SSvc->>SR: findByNameInIgnoreCase / save missing skills
        SR->>DB: SELECT/INSERT skills
        AS->>UR: save(user)
        UR->>DB: UPDATE user + user_skills
        PC-->>B: 302 /dashboard + toast
    end
```

### 10.6 Project Creation

```mermaid
sequenceDiagram
    autonumber
    participant B as Browser
    participant PrC as ProjectController
    participant PS as ProjectService
    participant PR as ProjectRepository
    participant UR as UserRepository
    participant DB as PostgreSQL

    B->>PrC: POST /projects (ProjectForm + CSRF)
    PrC->>PrC: @Valid ProjectForm
    alt validation errors
        PrC->>UR: loadProfile for dashboard re-render
        PrC-->>B: dashboard.html (openModal=project, errors)
    else valid
        PrC->>PS: create(viewer, form)
        PS->>PS: new Project + apply(form)
        PS->>PS: owner.addProject(project)
        PS->>PR: save(project)
        PR->>DB: INSERT project (user_id FK)
        PrC-->>B: 302 /dashboard + toast
    end
```

### 10.7 Education Creation

```mermaid
sequenceDiagram
    autonumber
    participant B as Browser
    participant EC as EducationController
    participant ES as EducationService
    participant ER as EducationRepository
    participant DB as PostgreSQL

    B->>EC: POST /education (EducationForm + CSRF)
    EC->>EC: @Valid EducationForm
    alt validation errors
        EC-->>B: dashboard.html (openModal=education, errors)
    else valid
        EC->>ES: create(viewer, form)
        ES->>ER: save(education with owner)
        ER->>DB: INSERT education
        EC-->>B: 302 /dashboard + toast
    end
```

### 10.8 Developer Public Profile

**Route:** `GET /u/{id}` (`ProfileController.publicProfile`).

```mermaid
sequenceDiagram
    autonumber
    participant B as Browser
    participant PC as ProfileController
    participant AS as AccountService
    participant UR as UserRepository
    participant DB as PostgreSQL
    participant T as profile.html

    B->>PC: GET /u/{id}
    PC->>AS: loadProfile(id)
    AS->>UR: findProfileById(id)
    UR->>DB: SELECT user + skills/projects/educations
    alt not found
        AS-->>PC: NoSuchElementException
        PC-->>B: 404 error/generic (GlobalExceptionHandler)
    else found
        alt viewer is owner
            PC-->>B: 302 /dashboard
        else other/anonymous
            PC->>T: model(profile, profileForm, isOwnProfile=false)
            T-->>B: profile.html
        end
    end
```


## 11. Thymeleaf Frontend Architecture

### 11.1 Template Inventory and Responsibilities

| Template | File | Purpose | Main model attrs used | Forms/actions | Controller(s) |
|---|---|---|---|---|---|
| Layout fragments | `templates/fragments/layout.html` | Shared head/nav/footer/toasts/dev-card/project & education field fragments | `icon`, `pageUrl`, `currentUser`, `csrfToken`, `toast` | logout POST `/logout`; links to routes | `TemplateModelAdvice` provides globals |
| Home / directory | `templates/index.html` | Hero, search/filter console, trending skills, spotlight, directory grid, pagination | `criteria`, `results`, `stats`, `spotlight`, `trendingSkills`, `sortOptions`, `viewer/currentUser` | GET `/` search form; pagination links via `pageUrl` | `DirectoryController.discover` |
| Login | `templates/login.html` | Sign-in form | Spring Security params (`param.error`, `param.logout`, `param.signedOut`) | POST `/login` | `AuthController.loginPage` + Security |
| Register | `templates/register.html` | Account creation | `form` (`RegisterForm`) | POST `/register` | `AuthController.registerPage/register` |
| Dashboard | `templates/dashboard.html` | Authenticated profile hub; projects/education management | `profile`, `profileForm`, `projectForm`, `educationForm`, `aiEnabled`, `openModal` | POST `/projects`, POST `/education`, POST delete endpoints; links to edit/settings | `ProfileController.dashboard`, `ProjectController.create`, `EducationController.create` |
| Public profile | `templates/profile.html` | Public developer profile view | `profile`, `isOwnProfile`, `currentUser` | links only | `ProfileController.publicProfile` |
| Settings | `templates/settings.html` | Profile editor | `profile`, `profileForm`, `aiEnabled`, `skillSuggestions` | POST `/settings` | `ProfileController.settingsPage/updateSettings` |
| Projects board | `templates/projects.html` | Public project listing | `board`, `stats`, `currentUser` | pagination links | `DirectoryController.projects` |
| Skills catalogue | `templates/skills.html` | Skill usage listing/filter | `topSkills`, `busiest`, `allSkillNames`, `term`, `stats` | GET `/skills` filter form | `DirectoryController.skills` |
| Project edit | `templates/project-edit.html` | Edit/delete one owned project | `projectId`, `projectForm` | POST `/projects/{id}`, POST `/projects/{id}/delete` | `ProjectController.editPage/update/delete` |
| Education edit | `templates/education-edit.html` | Edit/delete one owned education entry | `educationId`, `educationForm` | POST `/education/{id}`, POST `/education/{id}/delete` | `EducationController.editPage/update/delete` |
| Error (container) | `templates/error.html` | Generic container error fallback | `error` (Spring Boot error attrs), `currentUser` | links only | Spring Boot error handling |
| Error (generic branded) | `templates/error/generic.html` | Branded app exception/custom error page | `status`, `errorTitle`, `errorMessage` | links only | `GlobalExceptionHandler`, `ErrorPageController` |

### 11.2 Thymeleaf Syntax Used
- `th:replace="~{fragments/layout :: head(...)}"` / fragment includes — composes pages from shared layout.
- `th:text="${...}"` — escaped text rendering (names, headlines, counts).
- `th:utext="${icon...}"` — unescaped inline SVG from trusted `IconLibrary` (not user input).
- `th:if` / `th:unless` — conditional rendering (auth state, empty states, errors, badges).
- `th:each` — loops over developers, projects, skills, education, page numbers.
- `th:href="@{...}"` — URL building (static routes, path vars, query params).
- `th:action="@{...}"` — form action URLs.
- `th:object` / `th:field` / `*{...}` — form binding for DTO fields and validation state.
- `th:attr` — dynamic attributes (e.g. `aria-invalid`, `data-confirm`, `data-modal-open-on-load`).
- `th:classappend` — conditional CSS classes.
- `${#fields.hasErrors(...)}`, `${#fields.errors(...)}` — Bean Validation error rendering.
- `${param.error}` / `${param.logout}` — request param checks (login page).

### 11.3 Template-to-Controller Mapping
- `index.html` <- `DirectoryController.discover()` (`/`).
- `skills.html` <- `DirectoryController.skills()` (`/skills`).
- `projects.html` <- `DirectoryController.projects()` (`/projects`).
- `login.html` <- `AuthController.loginPage()` (`/login`).
- `register.html` <- `AuthController.registerPage()` and validation-failure returns from `register()`.
- `dashboard.html` <- `ProfileController.dashboard()`, and validation-failure returns from `ProjectController.create()` / `EducationController.create()`.
- `profile.html` <- `ProfileController.publicProfile()` (`/u/{id}`).
- `settings.html` <- `ProfileController.settingsPage()` and validation-failure return from `updateSettings()`.
- `project-edit.html` <- `ProjectController.editPage()` / update validation failure.
- `education-edit.html` <- `EducationController.editPage()` / update validation failure.
- `error/generic.html` <- `GlobalExceptionHandler`, `ErrorPageController`.
- `error.html` <- Spring Boot default error view resolution (container-level).

### 11.4 Static Assets / JS Behavior
- `static/css/app.css`: custom design system styles (dark/light theme variables, layout, cards, forms, modal, toasts, etc.). Referenced by layout head.
- `static/js/app.js`: vanilla JS runtime (`EliteUI` global) with behaviors: theme toggle/persistence (`localStorage`), mobile nav, dropdowns, modal open/close/focus trap, toast rendering, tabs, password visibility toggle, confirm dialogs (`data-confirm`), tag input for skills + suggestion fetch (`GET /api/skills`), AI bio generation (`POST /api/bio` with CSRF headers), nav shadow, live search debounce submit, char counters, count-up animation.
- `static/js/bootstrap.bundle.min.js`: **PRESENT as static asset**. No template references `bootstrap.bundle.min.js` or Bootstrap CSS were found; current UI appears to use custom CSS/JS. **Status: CONFIGURED/ASSET ONLY (not wired into templates).**


## 12. Frontend-Backend Communication

### 12.1 Communication Patterns

| Pattern | Used? | How | Evidence |
|---|---:|---|---|
| Server-rendered HTML (Thymeleaf) | Yes | Controllers return view names + model; Thymeleaf renders templates | All MVC controllers, `templates/*` |
| HTML form GET | Yes | Search/filter forms submit query params | `index.html` (`GET /`), `skills.html` (`GET /skills`) |
| HTML form POST | Yes | Create/update/delete/register/login/logout actions | `register.html`, `login.html`, `settings.html`, `dashboard.html`, edit templates |
| Redirect after POST (PRG-style) | Yes | Successful mutations redirect with flash toast | `AuthController`, `ProfileController`, `ProjectController`, `EducationController` |
| JSON `fetch()` API calls | Yes (limited) | JS calls `/api/skills` (GET) and `/api/bio` (POST) | `static/js/app.js`, `ApiController` |
| WebSocket/SSE | No | Not found | no dependencies/code |
| SPA router / client-side rendering framework | No | Not found | no React/Vue/Angular assets |

### 12.2 Concrete Examples

#### Example A — Registration (form POST + model binding)
- Template: `register.html` uses `th:object="${form}"`, `th:field="*{name}"` etc., posts to `@{/register}`.
- Controller: `AuthController.register(@Valid @ModelAttribute("form") RegisterForm form, BindingResult binding, ...)`.
- Binding/validation: Spring MVC binds request params to `RegisterForm`; Jakarta Validation annotations enforce constraints; `BindingResult` carries field errors.
- On success: service persists and controller redirects.

#### Example B — Login (Spring Security form login)
- Template: `login.html` posts plain fields `email` and `password` to `/login`.
- Security: `SecurityConfig.formLogin().usernameParameter("email").passwordParameter("password").loginProcessingUrl("/login")`.
- No controller POST method handles login; Spring Security filter does.

#### Example C — Profile settings (POST + DTO + service transaction)
- `settings.html` posts `ProfileForm` to `/settings`.
- `ProfileController.updateSettings()` validates and calls `AccountService.updateProfile(...)`.
- `AccountService` loads managed entity, updates fields, resolves skills via `SkillService`, saves.

#### Example D — Skill suggestions (JSON GET fetch)
- JS: `fetch("/api/skills?q=...")` in `initTagInput()`.
- Endpoint: `ApiController.suggestSkills()` returns `Map<String,List<String>>`.
- Auth: protected by `anyRequest().authenticated()`.

#### Example E — AI bio draft (JSON POST fetch + CSRF)
- JS: `post("/api/bio", "skills=...")` sends `Content-Type: application/x-www-form-urlencoded` and CSRF header from meta tags (`csrf-token`, `csrf-header`).
- Endpoint: `ApiController.generateBio()` returns success/bio/message.
- Security: authenticated + CSRF protected.

### 12.3 Why this is not a React/SPA architecture
- Navigation and core CRUD are full-page server-rendered flows.
- No client-side routing/state store.
- Thymeleaf generates HTML on server; JS only enhances UX.
- Business actions (register/update/create/delete) primarily use standard HTML forms and redirects.


## 13. Redis Architecture

### 13.1 Current Implementation
**Status summary:** Redis is **PARTIALLY IMPLEMENTED / CONFIGURED ONLY**.

| Area | Evidence | Actual state |
|---|---|---|
| Maven dependency | `pom.xml` includes `spring-boot-starter-data-redis` | Dependency present |
| App properties | `spring.cache.type=redis`, `spring.data.redis.host=${REDIS_HOST:localhost}`, `spring.data.redis.port=${REDIS_PORT:6379}`, timeouts set | Config present |
| Docker infra | `docker-compose.yml` defines `redis-cache` (`redis:7-alpine`, port 6379) | Container config present |
| Java usage | No `@EnableCaching`, no `@Cacheable/@CacheEvict`, no `RedisTemplate`, no `CacheManager`, no session Redis config/classes found | **No application-level Redis feature implemented** |
| Tests | Test profile sets `spring.cache.type=none` | Confirms cache not required for tests |

**What this means now:** The project is prepared for Redis connectivity/caching configuration, and local Redis can be started via Docker Compose, but the running Spring Boot code does not read/write cache entries and does not store HTTP sessions in Redis.

### 13.2 Missing Implementation (for real Redis features)
- **Real caching:** add `@EnableCaching`, choose cache manager/TTL strategy, annotate read paths (`@Cacheable`) such as stats/skills/directory, and define keys/serialization.
- **Cache invalidation:** add `@CacheEvict`/`@Caching` on profile/project/education/skill mutations to prevent stale directory/profile data.
- **Redis-backed HTTP sessions:** add Spring Session dependency/config (`spring.session.store-type=redis` or equivalent for chosen Boot version), verify cookie/session serialization, and configure namespace/timeout.
- **Session expiration/security:** align servlet session timeout, Redis TTL, cookie flags (`Secure`, `SameSite`, `HttpOnly`), and logout invalidation behavior.
- **Failure handling/observability:** decide fallback behavior when Redis is unavailable (fail fast vs. no-cache fallback), add health checks/metrics/logging.
- **Docker/app wiring:** ensure app container/network uses `redis-cache` host, not `localhost`, when fully containerized.


## 14. Docker and Containerization Architecture

### 14.1 Docker Compose (Actual)
- **File:** `docker-compose.yml` (version `3.8`)
- **Scope:** infrastructure only (PostgreSQL + Redis). No Spring Boot app service. No Dockerfile found.

| Service | Image | Container name | Ports | Env/Config | Volumes | Restart |
|---|---|---|---|---|---|---|
| `postgres-db` | `postgres:15-alpine` | `elite_postgres` | `5432:5432` | `POSTGRES_DB=elite_coders_db`, `POSTGRES_USER` via env, `POSTGRES_PASSWORD` via env (value intentionally omitted) | `postgres_data:/var/lib/postgresql/data` | `unless-stopped` |
| `redis-cache` | `redis:7-alpine` | `elite_redis` | `6379:6379` | none | none | `unless-stopped` |

Named volume: `postgres_data`.

### 14.2 Runtime Topology

```mermaid
flowchart LR
    subgraph Host[Developer Machine (host)]
        Browser[Browser]
        App[Spring Boot app (local JVM)\nEliteCodersApplication :8080]
    end

    subgraph Docker[Docker Compose network]
        PG[(postgres-db\npostgres:15-alpine\n5432)]
        R[(redis-cache\nredis:7-alpine\n6379)]
        V[(Volume: postgres_data)]
    end

    Browser -->|http://localhost:8080| App
    App -->|JDBC localhost:5432\n(spring.datasource.url)| PG
    App -. configured localhost:6379\nno app Redis usage found .-> R
    PG --- V
```

### 14.3 Verified/Practical Startup Commands
- Infra: `docker compose up -d` (or `docker-compose up -d` depending on Docker version).
- App (Windows): `.\mvnw.cmd spring-boot:run`
- App (Unix): `./mvnw spring-boot:run`
- Stop infra: `docker compose down`

**Containerization gap:** to run the whole app in Docker, a Dockerfile/build image, app service in compose, and container-network datasource/redis host overrides would be required. **NOT IMPLEMENTED**.


## 15. Configuration Reference

### 15.1 `application.properties` (Main) — `src/main/resources/application.properties`

| Property | Configured value / placeholder | Purpose | Effect | Related component |
|---|---|---|---|---|
| `spring.application.name` | `elite-coders` | App name | Used by Spring/actuator/logging contexts | Spring Boot |
| `server.port` | `${PORT:8080}` | HTTP port | Embedded server listens on 8080 unless overridden | Web server |
| `server.error.include-message` | `never` | Error response hardening | Hides exception messages from default error responses | Error handling |
| `server.error.include-stacktrace` | `never` | Error response hardening | Hides stack traces | Error handling |
| `spring.datasource.url` | `${DB_URL:jdbc:postgresql://localhost:5432/elite_coders_db}` | JDBC URL | PostgreSQL connection target | Hikari/JPA |
| `spring.datasource.username` | `${DB_USERNAME:elite_user}` | DB user | DB auth | Hikari |
| `spring.datasource.password` | `${DB_PASSWORD}` | DB password | Must be supplied via environment/secret | Hikari |
| `spring.datasource.driver-class-name` | `org.postgresql.Driver` | JDBC driver | Forces PostgreSQL driver | Datasource |
| `spring.datasource.hikari.maximum-pool-size` | `${DB_POOL_SIZE:10}` | Pool size | Max concurrent DB connections | HikariCP |
| `spring.datasource.hikari.connection-timeout` | `10000` | Pool timeout ms | Fail if no connection in 10s | HikariCP |
| `spring.jpa.properties.hibernate.dialect` | `org.hibernate.dialect.PostgreSQLDialect` | Hibernate dialect | PostgreSQL SQL generation | Hibernate |
| `spring.jpa.hibernate.ddl-auto` | `${DDL_AUTO:update}` | Schema management | Auto-updates schema (dev convenience) | Hibernate |
| `spring.jpa.open-in-view` | `false` | OSIV toggle | Prevents lazy loading during view rendering; requires explicit fetches | JPA/web |
| `spring.jpa.properties.hibernate.jdbc.time_zone` | `UTC` | JDBC timezone | Consistent timestamp handling | Hibernate |
| `spring.jpa.show-sql` | `${SHOW_SQL:false}` | SQL logging | Prints SQL when enabled | Hibernate |
| `spring.jpa.properties.hibernate.format_sql` | `true` | SQL formatting | Readable SQL logs | Hibernate |
| `spring.cache.type` | `redis` | Cache backend selection | Selects Redis cache auto-config (but app has no cache usage) | Spring Cache/Redis |
| `spring.data.redis.host` | `${REDIS_HOST:localhost}` | Redis host | Redis connection target | Redis auto-config |
| `spring.data.redis.port` | `${REDIS_PORT:6379}` | Redis port | Redis connection target | Redis auto-config |
| `spring.data.redis.timeout` | `2s` | Command timeout | Redis client timeout | Redis |
| `spring.data.redis.connect-timeout` | `2s` | Connect timeout | Redis connect timeout | Redis |
| `spring.thymeleaf.cache` | `${THYMELEAF_CACHE:true}` | Template caching | Production-friendly default; disable in dev | Thymeleaf |
| `spring.thymeleaf.encoding` | `UTF-8` | Template encoding | Character encoding | Thymeleaf |
| `gemini.api.url` | `${GEMINI_API_URL:https://generativelanguage.googleapis.com/v1beta/models/gemini-1.5-flash:generateContent}` | Gemini endpoint | AI bio API target | `GeminiService` |
| `gemini.api.key` | `${GEMINI_API_KEY}` | Provider key | Set via environment/secret when AI feature is enabled | `GeminiService` |
| `logging.level.root` | `INFO` | Root log level | Default logging verbosity | Logging |
| `logging.level.com.elite` | `INFO` | App log level | App package logs | Logging |
| `logging.level.org.springframework.web` | `INFO` | Web log level | Spring web logs | Logging |

**Security/config notes:** DB password and Gemini key are env-overridable; defaults are for local dev only. Move secrets to environment/secret manager in deployed environments.

### 15.2 `src/test/resources/application.properties` (Tests)

| Property | Value | Purpose |
|---|---|---|
| `spring.datasource.url` | `jdbc:h2:mem:elite;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE` | In-memory H2 DB for tests |
| `spring.datasource.driver-class-name` | `org.h2.Driver` | H2 driver |
| `spring.jpa.database-platform` | `org.hibernate.dialect.H2Dialect` | H2 dialect |
| `spring.jpa.hibernate.ddl-auto` | `create-drop` | Fresh schema per test context |
| `spring.cache.type` | `none` | Disable Redis/cache dependency |
| `spring.thymeleaf.cache` | `false` | Easier template testing/dev |
| `gemini.api.key` | empty | Ensures AI button/endpoint disabled |
| `server.port` | `0` | Random port (test context) |

### 15.3 Maven / Wrapper / Compose / VS Code

| File | Key settings | Purpose |
|---|---|---|
| `pom.xml` | Boot parent 4.0.4, Java 17, starters (web/jpa/security/thymeleaf/validation/redis/test), H2 test, lombok | Build & dependencies |
| `.mvn/wrapper/maven-wrapper.properties` | Maven 3.9.14 distribution URL | Reproducible Maven build |
| `mvnw` / `mvnw.cmd` | Wrapper scripts | Build entry points |
| `docker-compose.yml` | Postgres 15 + Redis 7 services, ports, volume | Local infra |
| `.vscode/settings.json` | `java.compile.nullAnalysis.mode=automatic` | Editor-only Java setting |
| `.gitignore` | ignores `target/`, IDE files, build outputs | Source control hygiene |


## 16. Error Handling and Validation

### 16.1 Existing Error Handling
- **Global MVC handling:** `web/GlobalExceptionHandler.java` (`@ControllerAdvice`) maps:
  - `NoSuchElementException` -> 404 branded page (`error/generic`)
  - `NoHandlerFoundException` -> 404
  - `AccessDeniedException` -> 403
  - Generic `Exception` -> 500 (logs error)
- **Custom error controller routes:** `ErrorPageController` provides `/error/forbidden` (403) and `/error/unavailable` (503) using `error/generic`.
- **Container error template:** `templates/error.html` reads Spring Boot's `error` map for generic status pages.
- **Duplicate email:** `AuthController.register` rejects `email` via `BindingResult` if `AccountService.emailTaken` true; `AccountService.register` also throws `IllegalStateException` as a second guard.
- **Password mismatch:** controller rejects `confirmPassword`.
- **Invalid IDs:** `AccountService.loadProfile`, `ProjectService.ownedProject`, `EducationService.ownedEducation` throw `NoSuchElementException` -> 404 branded.
- **Ownership violations:** services throw `AccessDeniedException` for null actor, `NoSuchElementException` for not-owned resource -> 403/404 via handler.
- **Bean Validation:** DTO annotations plus `@Valid` in controllers; templates show field-level errors (`#fields.hasErrors`, `#fields.errors`).
- **Authentication failures:** Spring Security failure URL `/login?error`; login template shows alert.
- **Redirect-based feedback:** flash `Toast` attributes shown by `layout.html` + `app.js`.

### 16.2 Validation Coverage
- **Implemented in DTOs:** registration rules, profile URL/length rules, project title/description/URL rules, education degree/year/grade/length rules.
- **Not fully covered:** no passwords on profile update; no custom cross-field validators (beyond manual password confirm in controller); no DB-level check constraints specified in JPA aside from column lengths/nullability; no dedicated validation for `DeveloperQuery.page` upper bound (negative pages clamped to 0 in service), no sanitization of external links beyond regex (allows any http/https URL).

### 16.3 Existing vs Recommended (not implemented)
**Existing:** branded exception handling, DTO validation, duplicate email, auth failure alerts, ownership checks.
**Recommended future improvements:** typed domain exceptions, `@Validated` path variables, global `MethodArgumentNotValidException` handler with consistent response, database constraint/uniqueness error mapping (e.g., `DataIntegrityViolationException`), rate limiting on registration/API, richer error page context.


## 17. Testing Architecture

### 17.1 Test Setup
- **Dependencies:** `spring-boot-starter-test`, `spring-security-test`, H2 (`pom.xml`).
- **Test class:** `src/test/java/com/elite/PageRenderingTests.java`.
- **Annotations/Mechanics:** `@SpringBootTest`, `@Transactional`, MockMvc built via `MockMvcBuilders.webAppContextSetup(context)` with Spring Security applied.
- **Test datasource:** H2 in-memory + `create-drop` via `src/test/resources/application.properties`.
- **Fixtures:** `@BeforeEach` creates and persists `User` (with BCrypt hash, skills), `Project`, `Education`, then flushes/clears `EntityManager`.

### 17.2 Existing Test Methods

| Test method | Display name | Validates | Does not validate |
|---|---|---|---|
| `discoverPage()` | discover page renders with members, spotlight and stats | `/` returns `index`, content includes developer/location/project/education/skill (eager preview) | search correctness semantics beyond rendering |
| `discoverPageWithFilters()` | discover page survives every filter combination | `/` with `q,location,openToWork,sort,skills,page` renders; out-of-range page renders | exact result set assertions |
| `legacySearchParameter()` | legacy `?search=` redirects | `?search=spring boot` -> `/?q=spring+boot` | browser behavior |
| `skillsPage()` | skills catalogue renders | `/skills` view/content, filtered query renders | usage count correctness |
| `projectsBoard()` | project board lists projects with owners | `/projects` shows owner name | pagination assertions |
| `publicProfile()` | public profile + legacy + own redirect | `/u/{id}` renders; `/developer/{id}` redirects; own profile -> `/dashboard` | arbitrary viewer access edge cases |
| `missingProfile()` | unknown id is branded 404 | `/u/999999` -> 404 `error/generic` | other missing-resource routes |
| `authPages()` | sign-in/join render | `/login`, `/register` render and redirect authenticated users | actual browser login flow |
| `errorPages()` | error pages render | `/error/forbidden` 403 and `/error/unavailable` 503 | exception handler all branches |
| `dashboard()` | dashboard renders | `/dashboard` with user shows project/education content | all model attrs |
| `settings()` | settings renders | `/settings` shows skills field; `/edit-profile` redirects | validation UI details |
| `editScreens()` | edit screens prefill | project/education edit views show stored values | cross-user hidden data leakage in all cases |
| `ownershipIsEnforced()` | one member cannot open another member's edit screens | stranger edit -> 404; delete -> 404; project remains | delete/update for all resources |
| `projectCrud()` | project create/edit/delete through forms | POST create/update/delete redirect; DB state changes | field validation error text |
| `projectValidationFailure()` | invalid project re-renders hub | blank inputs -> `dashboard` with modal flag | each field error detail |
| `educationCrud()` | education create/delete | POST create/delete with DB state changes | update flow in test (controller exists) |
| `settingsUpdate()` | settings persists profile + skills | name/headline/bio/skills replace persisted | link validation variants |
| `settingsValidation()` | malformed link rejected | `javascript:` -> settings view with error | full error list |
| `registration()` | registration create/login/duplicates | create account, duplicate email error, password mismatch error | actual BCrypt hash contents/SecurityContext assert |
| `skillSuggestions()` | skill suggestions need session | anonymous `/api/skills` redirects; authenticated returns JSON | response JSON structure deeply |
| `aiEndpointWithoutKey()` | AI endpoint hidden when no key | POST `/api/bio` returns `success:false` with blank key | real Gemini API integration |
| `anonymousIsRedirectedToLogin()` | protected pages redirect | `/dashboard` anonymous -> `/login` | all protected routes |

### 17.3 Coverage Limitations
- One test class only; no dedicated service unit tests/repository slice tests.
- No tests for real PostgreSQL behavior (tests use H2 dialect).
- No tests for Redis (disabled in tests; no feature).
- No tests for full Spring Security login success with real credentials (uses `.with(user(...))` stubs).
- No tests for logout behavior/JSESSIONID deletion.
- No tests for advanced directory search correctness (AND skills, escaped LIKE, sorting).
- No tests for admin/role restrictions (none exist).
- No performance/N+1 query assertion beyond content rendering.

### 17.4 Recommended Future Tests (not present)
- Registration: BCrypt hash check, email normalization/case-insensitive uniqueness at DB, duplicate race behavior.
- Login/logout: real form login with seeded credentials, CSRF failure, logout session invalidation.
- Security: every protected route rejects anonymous; ownership checks for update/delete on all resources.
- Profile update: all link patterns, skill caps/truncation, blank-to-null normalization.
- Project/education: update validation failures, delete non-owned resources.
- Developer profile: all invalid/sort/page edge cases.
- Repository: Specification behavior with multiple skills/term escaping, entity graph fetch semantics.
- Database integration: PostgreSQL Testcontainers and migration/schema validation.
- API: JSON schema, CSRF enforcement, auth enforcement.

**Note:** Test counts/class names above are based on source inspection. No test execution was performed for this document.


## 18. Current Feature Implementation Matrix

| Feature | Status | Relevant files | What's implemented | What's missing |
|---|---|---|---|---|
| User registration | **IMPLEMENTED** | `AuthController`, `AccountService`, `RegisterForm`, `register.html` | validation, duplicate email check, BCrypt, save, auto-login | email verification, rate limiting |
| Login/logout | **IMPLEMENTED** | `SecurityConfig`, `CustomUserDetailsService`, `login.html`, `layout.html` | form login, session, logout + JSESSIONID deletion, redirects | remember-me, password reset |
| Developer discovery | **IMPLEMENTED** | `DirectoryController`, `DirectoryService`, `UserSpecifications`, `index.html` | filters/sort/pagination/cards/spotlight | saved searches |
| Search | **IMPLEMENTED** | `UserSpecifications.matching`, index search form | term match across name/headline/bio/skills; skill filters; location; openToWork | fuzzy/full-text search, relevance ranking |
| Developer profiles | **IMPLEMENTED** | `ProfileController.publicProfile`, `profile.html` | public profile with skills/projects/education | endorsements, messaging |
| Profile editing | **IMPLEMENTED** | `ProfileController`, `AccountService`, `settings.html` | name/headline/bio/location/links/openToWork/skills | email/password change UI, avatar upload |
| Project creation | **IMPLEMENTED** | `ProjectController.create`, `ProjectService.create` | form bind + owner association + persist | attachments, rich media |
| Project listing | **IMPLEMENTED** | `projects.html`, `DirectoryService.projectBoard`, `ProjectRepository.findAllWithOwners` | public paginated board with owners | filtering by tech/owner in UI |
| Project edit/delete | **IMPLEMENTED** | `ProjectController`, `ProjectService` | owner-only CRUD | soft delete/audit |
| Education creation | **IMPLEMENTED** | `EducationController.create`, `EducationService.create` | form bind + owner association + persist | institution autocomplete |
| Education listing | **IMPLEMENTED** | `profile.html`, `dashboard.html` | displayed from user graph | standalone public education board |
| Education edit/delete | **IMPLEMENTED** | `EducationController`, `EducationService` | owner-only CRUD | soft delete/audit |
| Blogs | **NOT IMPLEMENTED** | none | — | all |
| Discussions | **NOT IMPLEMENTED** | none | — | all |
| Comments | **NOT IMPLEMENTED** | none | — | all |
| Resource sharing | **NOT IMPLEMENTED** | none | — | all |
| AI bio generation | **PARTIALLY IMPLEMENTED** | `GeminiService`, `ApiController`, `app.js`, `settings.html` | service, endpoint, UI button/fetch, config flag | API key by default absent, no rate limits/retries/persistence audit |
| Redis caching | **CONFIGURED ONLY** | `pom.xml`, `application.properties`, `docker-compose.yml` | dependency/config/container | annotations/cache manager/eviction/serialization |
| Redis sessions | **NOT IMPLEMENTED** | none | — | Spring Session dependency/config |
| Admin authorization | **CONFIGURED ONLY (MODEL)** | `Role`, `CustomUserDetails` | role enum + authority mapping | admin routes/hasRole guards/admin dashboard |
| Dockerized application | **NOT IMPLEMENTED** | `docker-compose.yml` (infra only) | Postgres/Redis containers | Dockerfile/app service/deployment config |
| Automated testing | **PARTIALLY IMPLEMENTED** | `PageRenderingTests.java` | web-layer smoke tests with H2/MockMvc | unit/integration/security/DB tests beyond smoke |


## 19. Known Limitations and Technical Debt

| # | Issue / limitation | Status | Current situation | Why it matters / consequences | Recommended improvement | Files |
|---:|---|---|---|---|---|---|
| 1 | No move to full modular service interfaces | Confirmed issue | Concrete service classes with business logic and constructor wiring | Fine for monolith, but harder to swap implementations/mock domain boundaries | Introduce interfaces only if needed; keep current simple style otherwise | `service/*` |
| 2 | Controller-level orchestration remains | Confirmed issue | Validation-failure branches build model attrs and view names (e.g., project modal re-render) | Controllers know about UI modal state | Extract view-model assembler helper/facade if complexity grows | `ProjectController`, `EducationController`, `ProfileController` |
| 3 | Incomplete CRUD surface | Confirmed issue | Projects/education have CRUD; skills/profile have no delete account; blog/etc none | Feature gaps vs. "community" vision | Decide scope and implement planned modules separately | see [18](#18-current-feature-implementation-matrix) |
| 4 | CSRF implications for API clients | Confirmed issue | CSRF default enabled; `/api/bio` POST requires token header from JS | External clients need CSRF/session flow; not stateless API friendly | Either document session+CSRF usage or add separate token-based API with explicit design | `SecurityConfig`, `ApiController`, `app.js` |
| 5 | No role-based authorization | Confirmed issue | Roles exist but no `hasRole` rules | `ADMIN` role has no behavior | Add `hasRole("ADMIN")` rules and admin-only pages when admin features exist | `SecurityConfig`, `CustomUserDetails`, `Role` |
| 6 | Validation gaps | Confirmed issue | Manual password confirm; no strict page bounds; URL regex permissive; no `@Validated` path checks | Edge cases and inconsistent error messages | Add custom validators, global `MethodArgumentNotValidException` handling, constraints | DTOs, controllers, `GlobalExceptionHandler` |
| 7 | Hardcoded dev credentials/config defaults | Confirmed issue | `elite_user/elite_password` in compose + properties | Unsafe if deployed unchanged | Environment variables/secrets, profile-specific configs | `application.properties`, `docker-compose.yml` |
| 8 | No schema migrations | Confirmed issue | Hibernate `ddl-auto=update`; no migration files | Schema drift; risky production updates | Flyway/Liquibase migrations | `pom.xml`, `resources/db/*` (to be added) |
| 9 | Redis not implemented | Confirmed issue | Dependency/config/container only | Unused infra; possible confusion in docs/deployment | Implement features or remove unused config | `pom.xml`, `application.properties`, `docker-compose.yml` |
| 10 | No Dockerized application | Confirmed issue | Compose infra only | Local parity/deployment friction | Add Dockerfile + app service + env overrides | `docker-compose.yml` |
| 11 | Limited automated testing | Confirmed issue | One smoke-test class | Regressions in business logic/security not caught | Add layered tests per [17.4](#174-recommended-future-tests-not-present) | `src/test/*` |
| 12 | Error handling okay but not centralized for all cases | Confirmed issue | Generic handler exists, but DTO/DB errors use ad hoc controller branches | Inconsistent UX/error mapping | Centralize more exception-to-view policies | `GlobalExceptionHandler`, controllers |
| 13 | Fetching/perf reliance on entity graphs | Confirmed issue | Directory uses `@EntityGraph` + batch `findAllWithPreviewByIdIn` | Works for N+1 avoidance, but query can be large; needs monitoring | Add query metrics/pagination caps; verify with PostgreSQL EXPLAIN | `UserRepository`, `DirectoryService` |
| 14 | Template organization | Confirmed issue | Most pages reuse `fragments/layout.html`; some standalone edit pages duplicate structure | Maintainability okay but edit templates diverge | Continue fragment extraction | `templates/*` |
| 15 | Static asset confusion | Confirmed issue | Bootstrap JS bundled but no template usage; custom CSS/JS are the real UI system | Dead asset increases bundle size/confusion | Remove Bootstrap bundle or intentionally integrate it | `static/js/bootstrap.bundle.min.js`, `templates/*` |
| 16 | Test environment differs from production DB | Confirmed issue | H2 tests vs PostgreSQL runtime | Dialect-specific issues may be missed | Testcontainers PostgreSQL integration tests | `src/test/resources/application.properties` |

**Recommendations vs. confirmed issues:** Items 1–16 are confirmed from source. Proposed architectural changes (e.g., Spring Session, caching) are recommendations, not present features.


## 20. Planned Future Architecture (PROPOSED / NOT IMPLEMENTED)

> **IMPORTANT:** Everything in this section is **PROPOSED / NOT IMPLEMENTED**. No files/entities/controllers below exist in the repository unless they were already described in earlier sections. Do not read this as current architecture.

### 20.1 Proposed Future System Diagram

```mermaid
flowchart LR
    B[Browser] --> SS[Spring Security]
    SS --> MVC[Spring MVC]
    MVC --> CORE[Current modules\nusers/profiles/projects/education/skills]
    MVC --> BLOG[Blog module PROPOSED]
    MVC --> FORUM[Discussion module PROPOSED]
    MVC --> RES[Resource sharing PROPOSED]
    MVC --> AI[AI services PROPOSED expand]
    CORE --> SVC[Services PROPOSED extend]
    BLOG --> SVC
    FORUM --> SVC
    RES --> SVC
    AI --> SVC
    SVC --> CACHE[(Redis cache PROPOSED)]
    SVC --> SESS[(Redis sessions PROPOSED)]
    SVC --> REPOS[Repositories PROPOSED extend]
    REPOS --> PG[(PostgreSQL)]
```

### 20.2 Blog System (PROPOSED / NOT IMPLEMENTED)
- **Purpose:** developer-authored technical posts.
- **Proposed entities:** `Post`, `PostTag`, maybe `PostComment`.
- **Proposed repositories:** `PostRepository`, `PostTagRepository`.
- **Proposed services/controllers/templates:** `BlogService`, `BlogController`, `blog-list.html`, `blog-post.html`, `blog-edit.html`.
- **Relationships:** `User 1..N Post`; many-to-many `Post <-> Tag`.
- **Workflow:** author writes post -> save -> public list/detail; owner edits/deletes.

### 20.3 Discussion Forum (PROPOSED / NOT IMPLEMENTED)
- **Purpose:** topic-based community Q&A/discussion.
- **Proposed entities:** `Topic`, `Thread`, `Reply`.
- **Repositories/services/controllers:** `ThreadRepository`, `ReplyRepository`, `ForumService`, `ForumController`.
- **Templates:** `forum.html`, `thread.html`.
- **Relationships:** `User 1..N Thread/Reply`; `Thread 1..N Reply`.

### 20.4 Comments and Replies (PROPOSED / NOT IMPLEMENTED)
- **Purpose:** comments on posts/projects/threads.
- **Proposed entities:** `Comment` with polymorphic or separate target tables.
- **Repositories/services:** `CommentRepository`, `CommentService`.
- **Relationships:** `User 1..N Comment`, self-referencing `Comment.parent` for replies.
- **Workflow:** authenticated comment form -> persist -> render timeline.

### 20.5 Developer Resource Sharing (PROPOSED / NOT IMPLEMENTED)
- **Purpose:** share links/articles/tools.
- **Proposed entities:** `Resource`, `ResourceCategory`.
- **Repositories/services/controllers/templates:** `ResourceRepository`, `ResourceService`, `ResourceController`, `resources.html`.
- **Relationships:** `User 1..N Resource`; `Resource N..1 Category`.

### 20.6 AI-Powered Bio/Tool Expansion (PARTIAL TODAY, EXPANSION PROPOSED / NOT IMPLEMENTED)
- **Current partial implementation:** `GeminiService`, `/api/bio`.
- **Proposed expansion:** better prompts, per-user rate limits, usage logging entity, safer moderation/review.
- **Dependencies:** external Gemini API key; resilience (timeouts already exist).

### 20.7 Redis Caching and Redis Sessions (PROPOSED / NOT IMPLEMENTED)
- **Caching:** add cache manager, `@Cacheable` for stats/skills, eviction on updates.
- **Sessions:** add Spring Session Redis config; session TTL; logout invalidation; cookie flags.
- **Risk:** stale data and serialization issues need explicit design.

### 20.8 Admin Dashboard and Role-Based Access (PROPOSED / NOT IMPLEMENTED)
- **Purpose:** moderation/admin actions.
- **Proposed:** `hasRole("ADMIN")` matchers, `/admin/**` controllers/templates, user moderation flags.
- **Current:** only role enum + authority mapping.

### 20.9 Complete Docker Deployment (PROPOSED / NOT IMPLEMENTED)
- **Proposed:** Dockerfile for Spring Boot jar, app service in compose, env-based DB/Redis hosts, health checks, volume for uploads (if added).

### 20.10 Improved Testing (PROPOSED / NOT IMPLEMENTED)
- **Proposed:** Testcontainers PostgreSQL/Redis, service unit tests, security integration tests, mutation tests, CI pipeline.


## 21. API, Class and File Cross-Reference Index

### 21.1 Route Index

| URL | HTTP | Handler / file | Notes |
|---|---|---|---|
| `/` | GET | `DirectoryController.discover()` — `controller/DirectoryController.java` | Public directory/home |
| `/skills` | GET | `DirectoryController.skills()` | Public skills catalogue |
| `/projects` | GET | `DirectoryController.projects()` | Public project board |
| `/login` | GET | `AuthController.loginPage()` | Public login page |
| `/login` | POST | Spring Security `formLogin` (`SecurityConfig`) | Auth processing |
| `/register` | GET | `AuthController.registerPage()` | Public registration page |
| `/register` | POST | `AuthController.register()` | Create account + auto-login |
| `/logout` | POST | Spring Security logout (`SecurityConfig`) | Session invalidation |
| `/dashboard` | GET | `ProfileController.dashboard()` | Auth required |
| `/settings` | GET | `ProfileController.settingsPage()` | Auth required |
| `/settings` | POST | `ProfileController.updateSettings()` | Auth required |
| `/edit-profile` | GET | `ProfileController.legacySettingsPath()` | Redirect `/settings` |
| `/u/{id}` | GET | `ProfileController.publicProfile()` | Public profile |
| `/developer/{id}` | GET | `ProfileController.legacyProfilePath()` | Redirect `/u/{id}` |
| `/projects` | POST | `ProjectController.create()` | Auth required |
| `/projects/{id}/edit` | GET | `ProjectController.editPage()` | Auth + owner |
| `/projects/{id}` | POST | `ProjectController.update()` | Auth + owner |
| `/projects/{id}/delete` | POST | `ProjectController.delete()` | Auth + owner |
| `/education` | POST | `EducationController.create()` | Auth required |
| `/education/{id}/edit` | GET | `EducationController.editPage()` | Auth + owner |
| `/education/{id}` | POST | `EducationController.update()` | Auth + owner |
| `/education/{id}/delete` | POST | `EducationController.delete()` | Auth + owner |
| `/api/bio` | POST | `ApiController.generateBio()` | Auth + CSRF JSON |
| `/api/skills` | GET | `ApiController.suggestSkills()` | Auth JSON |
| `/error/forbidden` | GET | `ErrorPageController.forbidden()` | 403 |
| `/error/unavailable` | GET | `ErrorPageController.unavailable()` | 503 |

### 21.2 Class Index

| Class / type | Package | File | Responsibility |
|---|---|---|---|
| `EliteCodersApplication` | `com.elite` | `EliteCodersApplication.java` | Spring Boot entry point |
| `SecurityConfig` | `config` | `config/SecurityConfig.java` | Security rules, BCrypt, login/logout |
| `CustomUserDetails` | `config` | `config/CustomUserDetails.java` | `UserDetails` adapter |
| `CustomUserDetailsService` | `config` | `config/CustomUserDetailsService.java` | Login user lookup |
| `WebMvcConfig` | `config` | `config/WebMvcConfig.java` | MVC arg resolver registration |
| `CurrentUserArg` | `web` | `web/CurrentUserArg.java` | Current user param annotation |
| `CurrentUserResolver` | `web` | `web/CurrentUserResolver.java` | Resolve current `User` |
| `TemplateModelAdvice` | `web` | `web/TemplateModelAdvice.java` | Shared view model attrs |
| `Toast` | `web` | `web/Toast.java` | Flash message value |
| `PageUrlBuilder` | `web` | `web/PageUrlBuilder.java` | Filter-preserving URLs |
| `IconLibrary` | `web` | `web/IconLibrary.java` | Inline SVG icons |
| `GlobalExceptionHandler` | `web` | `web/GlobalExceptionHandler.java` | Exception -> branded errors |
| `AuthController` | `controller` | `controller/AuthController.java` | Login/register pages + registration |
| `DirectoryController` | `controller` | `controller/DirectoryController.java` | Home/skills/projects pages |
| `ProfileController` | `controller` | `controller/ProfileController.java` | Dashboard/profile/settings |
| `ProjectController` | `controller` | `controller/ProjectController.java` | Project CRUD |
| `EducationController` | `controller` | `controller/EducationController.java` | Education CRUD |
| `ApiController` | `controller` | `controller/ApiController.java` | JSON bio/skills endpoints |
| `ErrorPageController` | `controller` | `controller/ErrorPageController.java` | Explicit error routes |
| `RegisterForm` | `dto` | `dto/RegisterForm.java` | Registration form binding/validation |
| `ProfileForm` | `dto` | `dto/ProfileForm.java` | Settings form binding/validation |
| `ProjectForm` | `dto` | `dto/ProjectForm.java` | Project form binding/validation |
| `EducationForm` | `dto` | `dto/EducationForm.java` | Education form binding/validation |
| `User` | `model` | `model/User.java` | Account/profile entity |
| `Project` | `model` | `model/Project.java` | Project entity |
| `Education` | `model` | `model/Education.java` | Education entity |
| `Skill` | `model` | `model/Skill.java` | Skill catalog entity |
| `Role` | `model` | `model/Role.java` | USER/ADMIN enum |
| `UserRepository` | `repository` | `repository/UserRepository.java` | User queries |
| `ProjectRepository` | `repository` | `repository/ProjectRepository.java` | Project queries |
| `EducationRepository` | `repository` | `repository/EducationRepository.java` | Education queries |
| `SkillRepository` | `repository` | `repository/SkillRepository.java` | Skill queries |
| `UserSpecifications` | `repository` | `repository/UserSpecifications.java` | Dynamic directory filters |
| `DeveloperQuery` | `repository` | `repository/DeveloperQuery.java` | Filter value object |
| `AccountService` | `service` | `service/AccountService.java` | Registration/profile logic |
| `DirectoryService` | `service` | `service/DirectoryService.java` | Directory queries/pagination |
| `ProjectService` | `service` | `service/ProjectService.java` | Project CRUD logic |
| `EducationService` | `service` | `service/EducationService.java` | Education CRUD logic |
| `SkillService` | `service` | `service/SkillService.java` | Skill normalization/catalog |
| `PlatformStatsService` | `service` | `service/PlatformStatsService.java` | Live stats |
| `GeminiService` | `service` | `service/GeminiService.java` | AI bio generation |
| `PageRenderingTests` | test | `src/test/java/com/elite/PageRenderingTests.java` | Web-layer smoke tests |

### 21.3 Method Index (Important)

| Method | File | Purpose |
|---|---|---|
| `SecurityConfig.passwordEncoder()` | `config/SecurityConfig.java` | Provides BCrypt encoder |
| `SecurityConfig.securityFilterChain(HttpSecurity)` | `config/SecurityConfig.java` | Security rules |
| `CustomUserDetailsService.loadUserByUsername(String)` | `config/CustomUserDetailsService.java` | Login user lookup |
| `AuthController.register(...)` | `controller/AuthController.java` | Register + auto-login |
| `DirectoryController.discover(...)` | `controller/DirectoryController.java` | Homepage directory |
| `ProfileController.dashboard(...)` | `controller/ProfileController.java` | Profile hub |
| `ProfileController.updateSettings(...)` | `controller/ProfileController.java` | Save settings |
| `ProjectController.create/update/delete(...)` | `controller/ProjectController.java` | Project CRUD handlers |
| `EducationController.create/update/delete(...)` | `controller/EducationController.java` | Education CRUD handlers |
| `ApiController.generateBio(...)` | `controller/ApiController.java` | JSON AI bio endpoint |
| `UserRepository.findProfileById(Long)` | `repository/UserRepository.java` | Eager profile graph load |
| `UserRepository.findAllWithPreviewByIdIn(List<Long>)` | `repository/UserRepository.java` | Batch directory card previews |
| `UserSpecifications.matching(DeveloperQuery)` | `repository/UserSpecifications.java` | Directory filter spec |
| `AccountService.register(RegisterForm)` | `service/AccountService.java` | Persist new user |
| `AccountService.updateProfile(Long, ProfileForm)` | `service/AccountService.java` | Update profile/skills |
| `ProjectService.ownedProject(User, Long)` | `service/ProjectService.java` | Ownership guard |
| `EducationService.ownedEducation(User, Long)` | `service/EducationService.java` | Ownership guard |
| `SkillService.resolveAll(String)` | `service/SkillService.java` | Parse/create skills |
| `GeminiService.generateBio(String)` | `service/GeminiService.java` | Call Gemini API |
| `CurrentUserResolver.get()` | `web/CurrentUserResolver.java` | Resolve current user |
| `GlobalExceptionHandler.*` | `web/GlobalExceptionHandler.java` | Error mapping |

### 21.4 Entity Index

| Entity | Table | Responsibility | Owner relationships |
|---|---|---|---|
| `User` | `users` | Account/profile/auth identity | owns `projects`, `educations`, `skills` |
| `Project` | `projects` | Showcase project | belongs to `User` |
| `Education` | `education` | Education entry | belongs to `User` |
| `Skill` | `skills` | Skill catalog | shared with users |
| `Role` | enum column value | auth role source | used by `CustomUserDetails` |

### 21.5 Template Index

| Template | Model attributes | Associated handler(s) |
|---|---|---|
| `index.html` | `criteria`, `results`, `stats`, `spotlight`, `trendingSkills`, `sortOptions` | `DirectoryController.discover` |
| `login.html` | auth request params, `aiEnabled` | `AuthController.loginPage` |
| `register.html` | `form` | `AuthController.registerPage/register` |
| `dashboard.html` | `profile`, `profileForm`, `projectForm`, `educationForm`, `aiEnabled`, `openModal` | `ProfileController.dashboard`, create-failure branches |
| `profile.html` | `profile`, `isOwnProfile` | `ProfileController.publicProfile` |
| `settings.html` | `profile`, `profileForm`, `aiEnabled`, `skillSuggestions` | `ProfileController.settingsPage/updateSettings` |
| `projects.html` | `board`, `stats` | `DirectoryController.projects` |
| `skills.html` | `topSkills`, `busiest`, `allSkillNames`, `term`, `stats` | `DirectoryController.skills` |
| `project-edit.html` | `projectId`, `projectForm` | `ProjectController.editPage/update` |
| `education-edit.html` | `educationId`, `educationForm` | `EducationController.editPage/update` |
| `error/generic.html` | `status`, `errorTitle`, `errorMessage` | `GlobalExceptionHandler`, `ErrorPageController` |
| `error.html` | `error` | Spring Boot error mapping |

### 21.6 Configuration Index

| File | Purpose |
|---|---|
| `pom.xml` | Maven deps/plugins |
| `.mvn/wrapper/maven-wrapper.properties` | Maven wrapper version/distribution |
| `src/main/resources/application.properties` | Runtime config |
| `src/test/resources/application.properties` | Test config |
| `docker-compose.yml` | Postgres/Redis infra |
| `.gitignore` | Build/IDE ignore rules |
| `.vscode/settings.json` | Editor config |

### 21.7 Feature-to-File Index

| Want to understand... | Start here | Related files |
|---|---|---|
| User login | Section 8.3 | `SecurityConfig`, `CustomUserDetailsService`, `login.html` |
| User registration | Section 10.2 | `AuthController`, `AccountService`, `RegisterForm`, `register.html` |
| Password encoding | Section 8.1 | `SecurityConfig`, `AccountService` |
| Developer discovery | Section 10.1 | `DirectoryController`, `DirectoryService`, `UserSpecifications`, `index.html` |
| Project creation | Section 10.6 | `ProjectController`, `ProjectService`, `dashboard.html` |
| Education creation | Section 10.7 | `EducationController`, `EducationService` |
| Database relationships | Section 9 | `model/*`, `application.properties` |
| Redis | Section 13 | `pom.xml`, `application.properties`, `docker-compose.yml` |
| Docker | Section 14 | `docker-compose.yml` |
| Tests | Section 17 | `PageRenderingTests.java`, test properties |
| AI bio | Sections 2/10/13/20 | `GeminiService`, `ApiController`, `app.js`, `settings.html` |


## 22. Local Development and Execution Guide

### 22.1 Prerequisites
- Java 17 JDK (required by `pom.xml`).
- Maven wrapper included; no system Maven required for wrapper commands.
- Docker Desktop / Docker Engine (for Postgres/Redis infra via Compose; optional if local services already exist).
- Optional: IDE with Lombok annotation processing support (VS Code setting present but Lombok processor configured in Maven).

### 22.2 Start Infrastructure
```bash
docker compose up -d
```
This starts:
- `elite_postgres` on `localhost:5432` (DB `elite_coders_db`, user/password dev defaults).
- `elite_redis` on `localhost:6379` (no app feature currently uses it).

### 22.3 Run the Application
Windows:
```powershell
.\mvnw.cmd spring-boot:run
```
Unix/macOS:
```bash
./mvnw spring-boot:run
```
App listens on `http://localhost:8080` by default (`PORT` env override available).

### 22.4 First Use
1. Open `http://localhost:8080/`.
2. Click "Join free" -> `/register`.
3. Fill name/email/password (8+, letter + number)/confirm/optional headline.
4. Submit -> auto-login -> `/dashboard`.
5. Test profile settings, add project/education, browse `/skills`, `/projects`, and public profile links.

### 22.5 Tests / Build
```powershell
.\mvnw.cmd test
.\mvnw.cmd clean package
java -jar target/elite-coders-0.0.1-SNAPSHOT.jar
```
Tests use H2 and require no running PostgreSQL/Redis.

### 22.6 Stop / Clean
```bash
docker compose down
```
Volumes persist unless removed (`docker compose down -v` removes `postgres_data`).

### 22.7 Verification Notes
- Commands derived from project wrapper/compose/pom; they are standard and expected to work with Java 17 + Docker.
- Actual runtime success depends on local environment (ports free, Docker running, dependency availability).
- No production URL is documented because none exists in repo/config.


## 23. Security Considerations

### 23.1 Current Implementation (facts)
- Passwords stored as BCrypt hashes via `BCryptPasswordEncoder` (`SecurityConfig.passwordEncoder`, `AccountService.register`).
- Login via Spring Security form login using email as username (`CustomUserDetailsService`).
- Roles mapped to authorities `ROLE_USER`/`ROLE_ADMIN`, but no role checks.
- HTTP session-based auth; logout invalidates session, clears auth, deletes JSESSIONID.
- CSRF enabled by default; forms include tokens; JS uses meta token/header.
- Public routes: `/`, `/login`, `/register`, `/skills`, `/projects`, `/u/**`, `/developer/**`, static resources, error paths.
- Protected routes: everything else including dashboard/settings/mutations/API.
- Ownership checks prevent cross-user project/education mutation.
- DB credentials and Gemini key are env-overridable but have dev defaults.

### 23.2 Present Weaknesses (confirmed, not theoretical features)
- No role enforcement/admin controls despite role enum.
- No rate limiting/lockout for registration/login/API.
- No email verification/password reset.
- Profile URLs (github/linkedin/website/project links) validated only by `^https?://\S+$` or empty.
- No explicit `@Size`/allowed-scheme restrictions beyond DTO rules for `/api/bio` skills; sanitized/truncated in `GeminiService`.
- CSRF-protected session API is not suitable for non-browser REST clients.
- Dev DB credentials committed in config/compose defaults.
- No explicit session timeout/cookie `Secure`/`SameSite` configuration found.
- Global exception handler hides messages from users (good), but logs generic exception details server-side.

### 23.3 Recommendations (not implemented)
- Add `hasRole("ADMIN")` rules + admin features if needed.
- Configure session timeout and cookie flags (`HttpOnly` already typical; add Secure/SameSite via server config or Spring).
- Move secrets entirely to env/secrets; use separate prod profiles.
- Add rate limiting, account lockout, email verification, password reset.
- Add Content Security Policy/frame policy review (current `sameOrigin` frame options).
- Strengthen URL validation (allowlist known hosts where appropriate) and sanitize output (Thymeleaf escaping already used for text).


## 24. Glossary and Technical Terminology

| Term | Meaning in Elite Coders context |
|---|---|
| MVC (Model-View-Controller) | Spring MVC controllers process requests, populate a Model, and select Thymeleaf Views. |
| IoC (Inversion of Control) | Spring container owns object creation/lifecycle. |
| Dependency Injection | Constructor injection used in classes like `AccountService(UserRepository, SkillService, PasswordEncoder)`. |
| Bean | Spring-managed object (e.g., `PasswordEncoder`, `SecurityFilterChain`, services). |
| Entity | JPA class mapped to a DB table (`User` -> `users`). |
| Repository | Spring Data interface (`UserRepository`) providing CRUD/query methods. |
| ORM | Object-relational mapping between Java entities and PostgreSQL tables. |
| Hibernate | JPA implementation issuing SQL and mapping result sets to entities. |
| JPA | Jakarta Persistence API used via `spring-boot-starter-data-jpa`. |
| Lazy Loading | Fetch strategy where relations load on access; disabled OSIV means code must avoid unexpected lazy loads. |
| Cascade | JPA behavior (`CascadeType.ALL`) propagating persist/remove from `User` to children. |
| Orphan Removal | Removing a child from `User.projects`/`educations` deletes the row. |
| Principal | Authenticated identity (`CustomUserDetails`) in Spring Security. |
| Authentication | Verifying identity (email/password login). |
| Authorization | Access control rules; current app mainly checks authenticated vs. public. |
| UserDetails | Spring Security interface implemented by `CustomUserDetails`. |
| Security Context | Thread/request-scoped holder of authentication (`SecurityContextHolder`). |
| Security Filter Chain | Spring Security filters before MVC handling (auth, logout, CSRF). |
| BCrypt | Salting/hashing algorithm used by `BCryptPasswordEncoder`. |
| Session | Server-side HTTP session (JSESSIONID cookie) holding auth after login. |
| CSRF | Cross-site request forgery protection enabled by default; tokens required for POSTs. |
| Thymeleaf | Server-side template engine rendering HTML from model attributes. |
| Model Attribute | Named object added to Spring `Model` and accessible in templates (`${profile}`). |
| `@CurrentUserArg` | Custom annotation resolved to signed-in `User` or null by `CurrentUserResolver`. |
| Docker Image | Immutable template (e.g., `postgres:15-alpine`). |
| Container | Running instance of an image (`elite_postgres`, `elite_redis`). |
| Volume | Persisted Docker data (`postgres_data`). |
| Redis Cache | Potential cache backend; currently configured only, not used by app code. |
| DTO | Form-backing data object with validation (`RegisterForm`, `ProfileForm`). |
| Flash Attribute | Redirect-scoped toast/message (`RedirectAttributes.addFlashAttribute`). |
| EntityGraph | JPA hint to eagerly fetch selected relationships in one query. |


## 25. Development and Maintenance Guidelines

### 25.1 Current Conventions (observed)
- **Entities** in `com.elite.model`, Lombok getters/setters, JPA annotations; add new entities there.
- **Repositories** in `com.elite.repository` extending `JpaRepository`; custom query methods use Spring Data/JPQL/specifications.
- **Services** in `com.elite.service`, constructor injection, `@Service`, `@Transactional` for state operations.
- **Controllers** in `com.elite.controller`, constructor injection, return Thymeleaf view names or redirects.
- **Form objects** in `com.elite.dto` with Jakarta validation annotations; templates bind via `th:object`/`th:field`.
- **Current user** resolution via `@CurrentUserArg User`; global template attributes provided by `TemplateModelAdvice`.
- **Templates** in `src/main/resources/templates`, shared markup in `fragments/layout.html`; static assets in `static/`.
- **Configuration** in `application.properties` with env placeholders; test overrides in `src/test/resources/application.properties`.

### 25.2 How to Add Common Changes
- **New entity:** create in `model/`, add relation fields/ownership carefully, add repository, update services/templates/tests.
- **New repository method:** use derived names or JPQL; verify semantics and fetch strategy (avoid N+1).
- **New page/route:** add handler in appropriate controller; add template; add required model attributes; update `SecurityConfig` matchers if needed; add form action/CSRF handling.
- **New form:** create/extend DTO in `dto/`, add validation annotations, bind with `th:object`, handle `BindingResult` errors in controller.
- **Relationship maintenance:** use helper methods (`User.addProject`, `addEducation`, `replaceSkills`) to set both sides and preserve cascades/orphan removal.
- **Config changes:** prefer env placeholders and profile-specific properties; update `docker-compose.yml` only when infra actually needs it.
- **Tests:** add at least a MockMvc web-layer test for new route/template model wiring; add service/repository tests for new logic.
- **Docs:** update `ARCHITECTURE.md` whenever routes/entities/config/status change; keep current-vs-proposed sections separate.

### 25.3 Recommended Future Conventions (not current)
- Split large controllers by domain module; consider service interfaces only where boundaries are useful.
- Introduce Flyway/Liquibase migrations.
- Add API versioning if public JSON API grows.
- Implement Docker app image and CI.
- Add observability (metrics/health) and database query monitoring.


## 26. Documentation Changelog

| Date | Item | Detail |
|---|---|---|
| 2026-12-17 | Created | Initial comprehensive `ARCHITECTURE.md` generated from full source inspection of the workspace tree. |
| 2026-12-17 | Verified source state | HEAD commit `4e8a88f` inspected; working tree had uncommitted modifications/untracked files at inspection time (document reflects actual workspace files). |
| 2026-12-17 | Sections | Added 26 major sections with table of contents, route/mapping tables, class/method docs, Mermaid diagrams, implementation status labels, future proposals, and cross-reference indexes. |
| 2026-12-17 | Validation | Mapped all `@GetMapping`/`@PostMapping`/`@RequestMapping` annotations found in `src/main/java/com/elite/controller`; checked all Java files, templates, static JS, pom, compose, properties, tests. No line numbers invented; annotated where counts checked via search. |

---

## Appendix A — Quality/Completeness Verification Notes

- **Java source inspected:** all 41 production Java files and 1 test class listed in [Section 21.2](#212-class-index) were read/inspected via source tools/search.
- **Controller mappings verified:** 3 class-level `@RequestMapping` + 24 method-level mappings (`rg`/grep exact search).
- **Routes documented:** 26 in route index including 24 controller endpoints and 2 Spring Security endpoints.
- **Templates inspected:** 12 HTML templates (including fragments/error views) — all documented.
- **Diagrams:** 16 Mermaid diagrams across the architecture, startup, request-flow, authentication, data, feature-flow, Docker, and proposed-future sections.
- **Implemented vs planned:** separated in Sections 18 and 20; Redis/status carefully labeled.
- **Potential unverified areas:** full runtime behavior with Docker/PostgreSQL/Gemini API, exact physical DB schema (Hibernate-generated not dumped from live DB) and transitive dependency versions. Baseline `./mvnw test` executed successfully with 22 passing tests.

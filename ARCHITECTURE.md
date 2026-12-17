# Elite Coders — Architecture and Technical Reference

> **Document scope:** This is a codebase-derived reference manual for the Elite Coders Spring Boot application. Every statement about implemented behavior is traced to a file and, where useful, a verified line number. Features that are only configured, only present in the UI, or only planned are explicitly marked. No application source code was modified while producing this document.

## Status labels used throughout

| Label | Meaning |
|---|---|
| **IMPLEMENTED** | Code exists and is connected to the running application workflow. |
| **PARTIALLY IMPLEMENTED** | Some components exist but the complete workflow is missing or unverified end to end. |
| **CONFIGURED ONLY** | A dependency, property, or container is present without application code that uses the feature. |
| **NOT IMPLEMENTED** | No implementation exists in the repository. |
| **PLANNED** | A possible future feature; no implementation exists. Shown only in proposed sections. |

---

## Table of contents

1. [PROJECT OVERVIEW](#1-project-overview)
2. [TECHNOLOGY STACK AND DEPENDENCIES](#2-technology-stack-and-dependencies)
3. [PROJECT DIRECTORY STRUCTURE](#3-project-directory-structure)
4. [HIGH-LEVEL SYSTEM ARCHITECTURE](#4-high-level-system-architecture)
5. [APPLICATION STARTUP AND LIFECYCLE](#5-application-startup-and-lifecycle)
6. [DETAILED JAVA PACKAGE AND CLASS DOCUMENTATION](#6-detailed-java-package-and-class-documentation)
7. [COMPLETE REQUEST MAPPING AND ROUTE REFERENCE](#7-complete-request-mapping-and-route-reference)
8. [COMPLETE AUTHENTICATION AND AUTHORIZATION ARCHITECTURE](#8-complete-authentication-and-authorization-architecture)
9. [DATABASE ARCHITECTURE AND DATA MODEL](#9-database-architecture-and-data-model)
10. [DETAILED DATA FLOW AND END-TO-END FEATURE FLOWS](#10-detailed-data-flow-and-end-to-end-feature-flows)
11. [THYMELEAF FRONTEND ARCHITECTURE](#11-thymeleaf-frontend-architecture)
12. [FRONTEND-BACKEND COMMUNICATION](#12-frontend-backend-communication)
13. [REDIS ARCHITECTURE](#13-redis-architecture)
14. [DOCKER AND CONTAINERIZATION ARCHITECTURE](#14-docker-and-containerization-architecture)
15. [CONFIGURATION REFERENCE](#15-configuration-reference)
16. [ERROR HANDLING AND VALIDATION](#16-error-handling-and-validation)
17. [TESTING ARCHITECTURE](#17-testing-architecture)
18. [CURRENT FEATURE IMPLEMENTATION MATRIX](#18-current-feature-implementation-matrix)
19. [KNOWN LIMITATIONS AND TECHNICAL DEBT](#19-known-limitations-and-technical-debt)
20. [PLANNED FUTURE ARCHITECTURE](#20-planned-future-architecture)
21. [API, CLASS AND FILE CROSS-REFERENCE INDEX](#21-api-class-and-file-cross-reference-index)
22. [LOCAL DEVELOPMENT AND EXECUTION GUIDE](#22-local-development-and-execution-guide)
23. [SECURITY CONSIDERATIONS](#23-security-considerations)
24. [GLOSSARY AND TECHNICAL TERMINOLOGY](#24-glossary-and-technical-terminology)
25. [DEVELOPMENT AND MAINTENANCE GUIDELINES](#25-development-and-maintenance-guidelines)
26. [DOCUMENTATION CHANGELOG](#26-documentation-changelog)

Key quick links: [routes](#7-complete-request-mapping-and-route-reference), [authentication](#8-complete-authentication-and-authorization-architecture), [entities](#9-database-architecture-and-data-model), [Redis status](#13-redis-architecture), [Docker status](#14-docker-and-containerization-architecture), [feature matrix](#18-current-feature-implementation-matrix), [cross-reference index](#21-api-class-and-file-cross-reference-index).

---

# 1. PROJECT OVERVIEW

## 1.1 What is Elite Coders?

Elite Coders is a **single Spring Boot web application** that presents a developer networking and profile-discovery site. The product vision, visible in `src/main/resources/templates/index.html:6-11`, is "The Developer Network": a place where developers showcase work, discover engineering talent, and connect with other developers.

The implemented application is much narrower than that vision. It is currently a **server-rendered member directory plus personal profile manager**:

- Public landing page with developer cards and a name/headline search.
- Email/password registration and Spring Security form login.
- A private dashboard showing the signed-in user's profile, projects, and education.
- Profile editing for headline, bio, and GitHub URL.
- Creation of project and education records.
- A "public" developer profile page that currently still requires login.

Maven coordinates from `pom.xml:11-15`: `com.elite:elite-coders:0.0.1-SNAPSHOT`, described as "Elite Coders Community Application".

## 1.2 Problem it is intended to solve

**Original vision:** make it easy for developers to be discoverable by name, skills, headline, and portfolio, and to connect with like-minded engineers. The homepage copy explicitly mentions skills, projects, GitHub activity, talent discovery, and networking (`index.html:378-395`, `index.html:428-445`).

**Actually solved today:** a small, working subset — registered users can publish a profile with a headline, bio, GitHub link, projects, and education; other registered users can browse and search those profiles from the homepage.

## 1.3 Intended users

| User | Visible evidence | Current support |
|---|---|---|
| Developer / job seeker | Registration form asks for name, email, password, headline, GitHub URL, bio (`register.html:36-65`). | **IMPLEMENTED** — can register, log in, and maintain a profile. |
| Developer browsing peers | `index.html` renders a grid of developer cards with links to `/developer/{id}`. | **IMPLEMENTED** for authenticated visitors; the homepage itself is public. |
| Recruiter / talent Seeker | "Discover Elite Talent" copy (`index.html:432-438`). | **NOT IMPLEMENTED** as a distinct role/account type; no recruiter entity or workflow. |
| Administrator | `model/Role.java` defines `ADMIN`. | **PARTIALLY IMPLEMENTED** — enum and authority string exist, but no admin route or rule. |
| Blog author / forum participant | Navbar and footer contain placeholder links/alerts for Projects board, Community, Blog, Forums (`index.html:346-348`, `index.html:541-545`). | **NOT IMPLEMENTED** — placeholders only. |

## 1.4 Primary purpose of the platform

The primary purpose in the current codebase is **identity + profile discovery**: persist developer profiles in PostgreSQL, authenticate them with Spring Security, and render them through Thymeleaf templates.

## 1.5 Current implemented capabilities

- **IMPLEMENTED** Email/password registration with duplicate-email check and BCrypt hashing (`UserController.registerUser()`, lines 76-93).
- **IMPLEMENTED** Form-based login handled by Spring Security, with `/login` as the custom login page (`config/SecurityConfig.java:28-32`).
- **IMPLEMENTED** Logout, session invalidation, and `JSESSIONID` cookie deletion (`SecurityConfig.java:33-39`).
- **IMPLEMENTED** Developer feed with `?search=` filtering on name or headline and exclusion of the current user (`UserController.index()`, lines 43-62).
- **IMPLEMENTED** Dashboard populated from the authenticated `Principal` (`UserController.dashboard()`, lines 95-102).
- **IMPLEMENTED** Editable profile fields: `headline`, `bio`, `githubLink` (`UserController.update()`, lines 113-124).
- **IMPLEMENTED** Project and education creation tied to the logged-in user (`UserController.addProject()` / `addEducation()`, lines 158-183).
- **IMPLEMENTED** Developer detail page with validation for missing ID and self-profile redirect (`UserController.viewDeveloperProfile()`, lines 127-147).
- **CONFIGURED ONLY** Redis client properties, Redis cache type, and a Redis Docker container ([section 13](#13-redis-architecture)).

## 1.6 Incomplete capabilities

- **PARTIALLY IMPLEMENTED** Registration auto-login: code sets the `SecurityContext` inside the controller (`UserController.java:87-90`) but does not explicitly persist it through `SecurityContextRepository`; session survival after the redirect needs runtime verification ([section 8.2](#82-registration-sequence-implemented-with-verification-caveat)).
- **PARTIALLY IMPLEMENTED** Role-based authorization: `ROLE_USER` / `ROLE_ADMIN` authorities are produced (`CustomUserDetails.getAuthorities()`, line 22), but no `hasRole` / `hasAuthority` rule exists.
- **PARTIALLY IMPLEMENTED** Redis: dependency and configuration exist, but no cache annotations, cache manager customization, or Redis-backed sessions.
- **PARTIALLY IMPLEMENTED** Docker: PostgreSQL and Redis containers exist, but the Spring Boot application itself has no Dockerfile or Compose service.
- **PARTIALLY IMPLEMENTED** Feedback messages: `?updated`, `?projectAdded`, `?educationAdded` are produced and rendered; `?registered` and `?logout` are rendered in `login.html` but not produced by the current flows.
- **NOT IMPLEMENTED** Blogs, discussions, comments, resource sharing, AI bio generation, skills entity, project/education edit or delete, REST/JSON APIs, global exception handling, server-side validation annotations, database migrations, and automated feature tests.

## 1.7 Future direction

The only explicit future signals in the repository are UI placeholders ("coming soon" alerts in `index.html:346-348`, dead footer/nav links, and the comment `// We will create its frontend page later` in `UserController.java:146`, even though that template now exists). A coherent future architecture is described separately in [section 20](#20-planned-future-architecture) and is marked **PROPOSED / NOT IMPLEMENTED**.

## 1.8 Type of web application

A **monolithic, server-side rendered MVC application**:

- Spring MVC controllers return **view names**, not JSON.
- Thymeleaf renders HTML on the server.
- The browser submits ordinary HTML forms (`application/x-www-form-urlencoded`).
- Authentication state is kept in an HTTP session (`JSESSIONID`).
- PostgreSQL is the only application database.
- Redis is provisioned but unused by application code.

There are **no REST controllers**, no `@RestController`, and no JSON endpoints in `src/main/java`.

## 1.9 Architectural approach currently followed

A **thin layered monolith without a service layer**:

```text
Browser → Spring Security filter chain → UserController → repositories → PostgreSQL
                                      ↘ Model + Thymeleaf → HTML response
```

- `com.elite.controller` contains all request handling and most business rules.
- `com.elite.repository` contains Spring Data JPA interfaces.
- `com.elite.model` contains JPA entities and the `Role` enum.
- `com.elite.config` contains Spring Security wiring and the custom `UserDetails` adapter.
- There is **no** `service`, `dto`, `mapper`, `advice`, `exception`, or `util` package.

## 1.10 Current technical limitations

1. All business logic lives in one controller (`UserController.java`, 184 lines).
2. No service layer or transaction boundary is declared explicitly; each repository call is its own transaction unless an OSIV/session context extends it.
3. No server-side Bean Validation (`@Valid`, `@NotBlank`, `@Email`) — only HTML `required`/`type` constraints.
4. CSRF protection is explicitly disabled (`SecurityConfig.java:23`).
5. Database credentials are hardcoded in `application.properties` and `docker-compose.yml`.
6. `spring.jpa.hibernate.ddl-auto=update` meansHibernate, not migrations, owns schema evolution.
7. Redis and Docker are infrastructure-only; neither delivers an application feature yet.
8. Only one smoke test exists and it requires external infrastructure to pass.
9. No role-specific authorization despite a `Role` enum.
10. No REST/JSON surface, no AJAX, and no client-side framework.

---

# 2. TECHNOLOGY STACK AND DEPENDENCIES

## 2.1 Verified technology table

Versions are taken only from files in the repository. "Managed by Boot" means the version is inherited from `spring-boot-starter-parent` and is **not** pinned locally.

| Technology | Actual version (verifiable) | Purpose | Where used | Configuration / implementation files | Status |
|---|---|---|---|---|---|
| Java | `25` (`pom.xml:17`) | Language/runtime target. | All Java classes. | `pom.xml` | **IMPLEMENTED** |
| Spring Boot | `4.0.4` parent (`pom.xml:8`) | Application framework, auto-configuration, embedded server. | Whole application. | `pom.xml`, `EliteCodersApplication.java` | **IMPLEMENTED** |
| Spring Web / Spring MVC | Managed by Boot 4.0.4; via `spring-boot-starter-web` (`pom.xml:22-25`) | HTTP routing, controllers, model binding, embedded Tomcat. | `UserController`, all page routes. | `pom.xml`, `UserController.java` | **IMPLEMENTED** |
| Spring Security | Managed by Boot 4.0.4; via `spring-boot-starter-security` (`pom.xml:67-70`) | Authentication filter chain, form login, logout, password encoding. | `SecurityConfig`, `CustomUserDetails*`, login page. | `pom.xml`, `config/*`, `templates/login.html` | **IMPLEMENTED** (authorization rules limited) |
| Spring Data JPA | Managed by Boot 4.0.4; via `spring-boot-starter-data-jpa` (`pom.xml:28-31`) | Repository abstraction over JPA. | All three repository interfaces. | `pom.xml`, `repository/*.java` | **IMPLEMENTED** |
| Hibernate | Managed by Boot 4.0.4 JPA starter (exact version not pinned locally) | ORM implementation and schema updates. | Entity mappings, SQL generation. | `application.properties:16-19`, `model/*.java` | **IMPLEMENTED** |
| PostgreSQL | Server image `postgres:15-alpine` (`docker-compose.yml:5`); JDBC URL `jdbc:postgresql://localhost:5432/elite_coders_db` (`application.properties:10`) | Application database. | `User`, `Project`, `Education` persistence. | `application.properties`, `docker-compose.yml` | **IMPLEMENTED** (when DB is available) |
| PostgreSQL JDBC driver | Version managed by Boot 4.0.4; artifact `org.postgresql:postgresql`, runtime scope (`pom.xml:34-38`) | JDBC connectivity from Hibernate. | Datasource auto-configuration. | `pom.xml`, `application.properties:13` | **IMPLEMENTED** |
| Redis | Server image `redis:7-alpine` (`docker-compose.yml:18`); host `localhost`, port `6379` (`application.properties:25-26`) | Intended cache / session store. | No application code uses it. | `pom.xml:41-44`, `application.properties:24-26`, `docker-compose.yml:17-22` | **CONFIGURED ONLY** |
| Spring Cache abstraction | Via Redis starter / Boot auto-configuration; no version pinned locally | Cache annotations and `CacheManager`. | No `@EnableCaching`, no `@Cacheable`. | `application.properties:24` | **CONFIGURED ONLY** |
| Thymeleaf | Managed by Boot 4.0.4; via `spring-boot-starter-thymeleaf` (`pom.xml:47-50`) | Server-side HTML template rendering. | Six templates in `templates/`. | `pom.xml`, `templates/*.html` | **IMPLEMENTED** |
| Bootstrap | `5.3.0` — CDN CSS (`index.html:18` etc.) and local bundled JS header (`static/js/bootstrap.bundle.min.js:2`) | Responsive layout, navbar, cards, modals, dropdowns, alerts. | All six templates use CDN CSS; four load local JS. | `templates/*.html`, `static/js/bootstrap.bundle.min.js` | **IMPLEMENTED** |
| Font Awesome | `6.4.0` CDN (`index.html:19` etc.) | Icons in navbar, cards, forms, dashboard. | All six templates. | `templates/*.html` | **IMPLEMENTED** |
| Google Fonts | Space Grotesk + Inter (`index.html:14-16` and other templates) | Typography. | All six templates. | `templates/*.html` | **IMPLEMENTED** |
| JavaScript | Browser JS, no framework; Bootstrap bundle v5.3.0 | Navbar dropdowns/modals plus a small scroll listener. | `index.html:570-582`, `templates/*.html` script tags. | `templates/`, `static/js/` | **IMPLEMENTED** |
| Lombok | Version managed by Boot 4.0.4; optional dependency plus annotation processor (`pom.xml:52-57`, `76-86`) | Generates getters/setters/`equals`/`hashCode`/`toString` for entities. | `model/User.java`, `Project.java`, `Education.java`. | `pom.xml`, `model/*.java` | **IMPLEMENTED** |
| Maven | Wrapper distribution `3.9.14` (`.mvn/wrapper/maven-wrapper.properties:3`); wrapper script version `3.3.4` (line 1) | Build, dependency resolution, test and package. | `mvnw`, `mvnw.cmd`, `pom.xml`. | `pom.xml`, wrapper files | **IMPLEMENTED** |
| JUnit 5 / Spring Boot Test | Via `spring-boot-starter-test` (`pom.xml:60-64`), test scope | Unit/integration testing support. | One smoke test. | `src/test/java/com/elite/EliteProgrammersApplicationTests.java` | **PARTIALLY IMPLEMENTED** |
| Docker | Compose file format `3.8` (`docker-compose.yml:1`) | Local infrastructure orchestration. | PostgreSQL and Redis containers. | `docker-compose.yml` | **IMPLEMENTED** for infrastructure only |
| Docker Compose | `version: '3.8'`; two services | Runs `postgres:15-alpine` and `redis:7-alpine`. | Local development. | `docker-compose.yml` | **IMPLEMENTED** |

## 2.2 Purpose of every dependency in `pom.xml`

| Dependency (`pom.xml` lines) | Why it is present | Functionality provided | Visible usage |
|---|---|---|---|
| `spring-boot-starter-web` (22-25) | Core MVC + embedded server. | `@Controller`, `@GetMapping`, `@PostMapping`, `Model`, form binding, Tomcat. | `UserController` and every route. |
| `spring-boot-starter-data-jpa` (28-31) | Persistence abstraction. | `JpaRepository`, Hibernate, `@Entity`, transactions. | Three repository interfaces and three entities. |
| `org.postgresql:postgresql` (34-38), runtime scope | Connect to PostgreSQL. | JDBC driver implementation. | Datasource URL at `application.properties:10`. |
| `spring-boot-starter-data-redis` (41-44) | Intended Redis access. | `RedisTemplate`, connection factory, Redis repositories. | **No source usage** — configuration only. |
| `spring-boot-starter-thymeleaf` (47-50) | Render HTML server-side. | Template resolver, `th:*` dialect, Spring integration. | Six templates under `src/main/resources/templates`. |
| `org.projectlombok:lombok` (52-57), optional | Reduce boilerplate in entities. | `@Data`, `@ToString.Exclude`. | `User`, `Project`, `Education`. Excluded from final jar via `pom.xml:91-98`. |
| `spring-boot-starter-test` (60-64), test scope | Test framework bundle. | JUnit Jupiter, Spring Boot Test, Mockito, AssertJ, etc. | Only `contextLoads()` exists; the extra libraries are unused. |
| `spring-boot-starter-security` (67-70) | Authentication and protection. | Filter chain, form login, logout, BCrypt, `UserDetailsService`. | `SecurityConfig`, `CustomUserDetailsService`, `CustomUserDetails`. |

Plugins:

- `maven-compiler-plugin` (`pom.xml:76-87`) registers Lombok as an annotation processor so generated getters/setters exist at compile time.
- `spring-boot-maven-plugin` (`pom.xml:88-100`) packages an executable jar and excludes Lombok from the artifact.

## 2.3 Verified but unversioned components

The following exact versions are **not** stated in the repository and are therefore intentionally not invented: Spring Framework, Hibernate ORM, Thymeleaf, Tomcat, Jackson, Mockito, AssertJ, and Lombok. They are selected by the Spring Boot 4.0.4 dependency management. To see resolved versions on a machine with Maven available:

```bash
./mvnw dependency:tree
# Windows:
.\mvnw.cmd dependency:tree
```

---

# 3. PROJECT DIRECTORY STRUCTURE

## 3.1 Actual repository tree

The project root is the directory containing `pom.xml`. A parent `.vscode/settings.json` also exists one level above that root; it is an editor setting, not part of the Maven project.

```text
elite-coders-main/
│
├── .mvn/
│   └── wrapper/
│       └── maven-wrapper.properties      # Wrapper version/distribution URL
├── .gitattributes                       # Line-ending rules for wrapper scripts
├── .gitignore                           # Build output and IDE file exclusions
├── docker-compose.yml                   # PostgreSQL 15 + Redis 7 infrastructure
├── mvnw                                 # POSIX Maven wrapper launcher
├── mvnw.cmd                             # Windows Maven wrapper launcher
├── pom.xml                              # Maven project, dependencies, plugins
│
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/elite/
│   │   │       ├── EliteCodersApplication.java
│   │   │       ├── config/
│   │   │       │   ├── CustomUserDetails.java
│   │   │       │   ├── CustomUserDetailsService.java
│   │   │       │   └── SecurityConfig.java
│   │   │       ├── controller/
│   │   │       │   └── UserController.java
│   │   │       ├── model/
│   │   │       │   ├── Education.java
│   │   │       │   ├── Project.java
│   │   │       │   ├── Role.java
│   │   │       │   └── User.java
│   │   │       └── repository/
│   │   │           ├── EducationRepository.java
│   │   │           ├── ProjectRepository.java
│   │   │           └── UserRepository.java
│   │   │
│   │   └── resources/
│   │       ├── application.properties
│   │       ├── static/
│   │       │   └── js/
│   │       │       └── bootstrap.bundle.min.js
│   │       └── templates/
│   │           ├── dashboard.html
│   │           ├── developer-profile.html
│   │           ├── edit-profile.html
│   │           ├── index.html
│   │           ├── login.html
│   │           └── register.html
│   │
│   └── test/
│       └── java/
│           └── com/elite/
│               └── EliteProgrammersApplicationTests.java
│
└── target/                               # Generated build output, ignored by .gitignore
    ├── classes/
    │   ├── application.properties
    │   ├── com/elite/...                 # Compiled main classes
    │   ├── static/js/bootstrap.bundle.min.js
    │   └── templates/...                 # Copied templates
    └── test-classes/
        └── com/elite/EliteProgrammersApplicationTests.class
```

## 3.2 Directory and file responsibilities

| Path | Contains | Why it exists / responsibility | Depended on by |
|---|---|---|---|
| `.mvn/wrapper/` | `maven-wrapper.properties` | Pins Maven 3.9.14 and wrapper script 3.3.4 so builds work without a system Maven. | `mvnw`, `mvnw.cmd` |
| `.gitattributes` | EOL rules | `mvnw` uses LF; `*.cmd` uses CRLF. | Git checkout behavior. |
| `.gitignore` | Ignore rules | Excludes `target/`, wrapper jar, IDE metadata. | Git. |
| `docker-compose.yml` | Two service definitions | Starts local PostgreSQL and Redis only. | Local runtime; no application container. |
| `mvnw` / `mvnw.cmd` | Wrapper scripts | Download/execute pinned Maven distribution. | Build and test commands. |
| `pom.xml` | Coordinates, properties, 8 dependencies, 2 plugins | Single source of build configuration. | Maven, IDEs. |
| `src/main/java/com/elite/` | Application entry point | Bootstraps Spring Boot. | All components. |
| `config/` | Security-related classes | Password encoder, filter chain, `UserDetails` adapter/service. | Controller, Security filter chain. |
| `controller/` | `UserController` | All HTTP handling and business orchestration. | Browser requests; uses repositories and config classes. |
| `model/` | `User`, `Project`, `Education`, `Role` | JPA entities + role enum; define the data model. | Repositories, controller, templates. |
| `repository/` | Three Spring Data interfaces | CRUD and derived queries. | Controller and `CustomUserDetailsService`. |
| `src/main/resources/application.properties` | 14 active settings | Datasource, JPA/Hibernate, server port, Redis client. | Spring Boot auto-configuration. |
| `resources/static/js/` | Bootstrap 5.3.0 bundle | Served at `/js/bootstrap.bundle.min.js`; enables dropdowns and modals. | Four templates that include the script. |
| `resources/templates/` | Six Thymeleaf pages | Server-rendered UI. | Controller view resolutions. |
| `src/test/java/` | One smoke test | Verifies application context can start. | Build/test lifecycle. |
| `target/` | Compiled classes and copied resources | Build artifact directory; not source code. | Runtime/packaging only. |
| Parent `.vscode/settings.json` | `java.compile.nullAnalysis.mode: automatic` | Editor-only Java null analysis setting. | VS Code, not the application. |

## 3.3 Existing packages versus absent layers

| Actual package | Present | Common architectural layer it plays |
|---|---|---|
| `com.elite` | Yes | Bootstrap / application root. |
| `com.elite.config` | Yes | Security configuration + authentication adapter. |
| `com.elite.controller` | Yes | Presentation/request layer (contains business logic too). |
| `com.elite.model` | Yes | Persistence/domain entity layer. |
| `com.elite.repository` | Yes | Data access layer. |
| `com.elite.service` | **No** | Business service layer is absent. |
| `com.elite.dto` | **No** | Entities are bound directly to forms and views. |
| `com.elite.exception` / `advice` | **No** | No global error handling. |
| `com.elite.security` | **No** | Auth classes live under `config` instead. |
| `com.elite.util` / `mapper` | **No** | No conversion utilities. |

Missing layers are intentional observations, not hidden directories.

---

# 4. HIGH-LEVEL SYSTEM ARCHITECTURE

## 4.1 High-level architecture diagram (actual implementation)

```mermaid
flowchart TB
    Browser["Browser<br/>HTML forms + links"]

    subgraph App["Spring Boot application :8080"]
        Security["Spring Security filter chain<br/>SecurityConfig"]
        MVC["Spring MVC DispatcherServlet"]
        Controller["UserController<br/>10 handler methods"]
        ModelAttr["@ModelAttribute addGlobalAttributes()<br/>populates sessionUser"]
        UDS["CustomUserDetailsService<br/>loadUserByUsername(email)"]
        UD["CustomUserDetails<br/>UserDetails adapter"]
        Repos["Repositories<br/>UserRepository / ProjectRepository / EducationRepository"]
        Thymeleaf["Thymeleaf templates<br/>index, login, register, dashboard,<br/>edit-profile, developer-profile"]
        Static["Static resource handler<br/>/js/bootstrap.bundle.min.js"]
    end

    PG[("PostgreSQL<br/>elite_coders_db")]
    RedisCfg["Redis client configuration<br/>localhost:6379<br/>NO application usage"]
    Redis[("Redis container<br/>redis:7-alpine")]
    DockerPG[("Docker PostgreSQL container<br/>postgres:15-alpine")]

    Browser -->|"GET / , /login , /register<br/>POST form submissions"| Security
    Security -->|"authenticated requests"| MVC
    Security -->|"authentication lookup"| UDS
    UDS --> Repos
    UDS -->|"wraps User"| UD
    MVC --> Controller
    Controller --> ModelAttr
    Controller --> Repos
    Repos -->|"JDBC / Hibernate"| PG
    Controller -->|"Model + view name"| Thymeleaf
    Thymeleaf -->|"rendered HTML"| Browser
    Browser -->|"GET /js/**"| Static
    Static --> Browser
    Security -->|"login/logout redirect"| Browser

    DockerPG -.->|"hosts"| PG
    RedisCfg -.->|"configured only"| Redis
```

**Reading the diagram:** solid arrows are real request/data paths in code or framework configuration. Dotted arrows show infrastructure placement or configuration without application use. There is no service layer in this diagram because none exists in source.

## 4.2 Component responsibilities

| Component | Responsibility | Source |
|---|---|---|
| Browser | Sends GET/POST requests, renders HTML, runs small JS snippets. | Templates |
| Spring Security filter chain | Intercepts every request; permits a small allowlist; handles `/login` POST and `/logout`; enforces `anyRequest().authenticated()`. | `config/SecurityConfig.java:20-42` |
| DispatcherServlet (framework) | Chooses handler methods, binds parameters, populates `Model`, passes view names to the view resolver. | Auto-configured by Spring Boot |
| `UserController` | All ten application routes; duplicate-email logic, encoding, auto-login attempt, user lookup, association of child entities, redirect feedback. | `controller/UserController.java` |
| `CustomUserDetailsService` | Bridges Spring Security to `UserRepository.findByEmail()`. | `config/CustomUserDetailsService.java` |
| `CustomUserDetails` | Adapts the JPA `User` into Spring Security's `UserDetails` contract; maps `Role` to `ROLE_*` authority. | `config/CustomUserDetails.java` |
| Repositories | CRUD and derived queries using Spring Data JPA. | `repository/*.java` |
| Hibernate/JPA | Maps entities to tables, translates repository calls to SQL, manages lazy associations. | `application.properties`, `@Entity` classes |
| PostgreSQL | Stores `users`, `projects`, `education`. | Docker container / configured datasource |
| Thymeleaf | Merges controller `Model` attributes with HTML templates. | `src/main/resources/templates` |
| Static resources | Serves the local Bootstrap JavaScript bundle at `/js/bootstrap.bundle.min.js`. | `src/main/resources/static/js/` |
| Redis (configured only) | Client properties and container exist; no caching/session code. | `pom.xml`, properties, Compose |

## 4.3 Frontend → backend communication

- **Links** are ordinary GET requests: `href="/"`, `href="/login"`, `href="/register"`, `href="/dashboard"`, `href="/edit-profile"`, `href="/logout"`, and Thymeleaf `@{/developer/{id}(id=${u.id})}`.
- **Forms** use `method="get"` (homepage search) or `method="post"` (register, login, update profile, add project, add education).
- **No fetch/XHR/AJAX** calls exist in any template or JavaScript file.
- **No JSON request or response** is produced by application code.
- The server returns complete HTML pages or `redirect:/...` responses.

## 4.4 Spring MVC request processing

1. Tomcat receives the HTTP request.
2. The Spring Security filter chain runs before `DispatcherServlet`.
3. If the route is permitted (`/`, `/login`, `/register`, `/css/**`, `/js/**`), the request continues; otherwise an unauthenticated user is redirected to `/login`.
4. `DispatcherServlet` matches the path and HTTP method to a `@GetMapping`/`@PostMapping` in `UserController`.
5. `@ModelAttribute addGlobalAttributes()` runs for controller requests and, for authenticated users, adds `sessionUser` using `UserRepository.findByEmail()`.
6. Method arguments are resolved: `@RequestParam`, `@PathVariable`, `Principal`, `Model`, `@ModelAttribute` entities, or plain request parameters.
7. The handler reads/writes through repositories and returns either a view name or a redirect string.
8. For a view name, Thymeleaf resolves `src/main/resources/templates/<view>.html`, evaluates `th:*` expressions, and returns HTML.
9. For `redirect:/path`, the browser issues a second GET request.

## 4.5 How controllers reach PostgreSQL

`UserController` holds four `@Autowired` fields (`UserController.java:28-39`): `UserRepository`, `PasswordEncoder`, `ProjectRepository`, and `EducationRepository`. It never creates entity managers or JDBC templates itself. Spring Data JPA implements the repository interfaces at startup; calls such as `findAll()` or `save()` are translated by Hibernate into SQL against the configured datasource (`application.properties:10-13`).

## 4.6 Where Spring Security fits

- Security is applied as a **servlet filter chain**, before MVC handler invocation.
- `CustomUserDetailsService` is discovered automatically because it implements `UserDetailsService` and is annotated `@Service` (`CustomUserDetailsService.java:10-11`).
- `PasswordEncoder` is the BCrypt bean produced by `SecurityConfig.passwordEncoder()`.
- On login POST, Spring Security calls `loadUserByUsername(email)` and compares the submitted password with the stored BCrypt hash using the encoder.
- On every later request, the authenticated `Principal` is available to controller methods and Thymeleaf.

## 4.7 Package/component dependency diagram (actual implementation)

```mermaid
flowchart LR
    Boot["com.elite.EliteCodersApplication"] --> Config["com.elite.config"]
    Boot --> Controller["com.elite.controller"]
    Boot --> Repo["com.elite.repository"]

    Controller -->|"@Autowired"| UserRepo["UserRepository"]
    Controller -->|"@Autowired"| ProjectRepo["ProjectRepository"]
    Controller -->|"@Autowired"| EducationRepo["EducationRepository"]
    Controller -->|"@Autowired PasswordEncoder"| SecConfig["SecurityConfig"]
    Controller -->|"manual principal + authorities"| UserDetails["CustomUserDetails"]
    Controller --> Model["com.elite.model"]

    UDS["CustomUserDetailsService"] --> UserRepo
    UDS --> UserDetails
    UserDetails --> UserEntity["model.User"]
    UserEntity --> Role["model.Role"]
    UserEntity --> Project["model.Project"]
    UserEntity --> Education["model.Education"]
    Project --> UserEntity
    Education --> UserEntity

    UserRepo --> UserEntity
    ProjectRepo --> Project
    EducationRepo --> Education
    SecConfig --> UDS
```

No arrows point to a service layer because the codebase has none. `SecurityConfig` is used by the framework and indirectly by the controller through the shared `PasswordEncoder` bean; the controller does not call `SecurityConfig` methods directly.

## 4.8 HTTP request lifecycle (actual)

```mermaid
flowchart TD
    A["HTTP request"] --> B["Tomcat / embedded server :8080"]
    B --> C{"Security filter chain<br/>SecurityConfig"}
    C -->|"permitted: / , /login , /register , /css/** , /js/**"| D["DispatcherServlet"]
    C -->|"not authenticated"| L["Redirect to /login"]
    C -->|"authenticated"| D
    D --> E["@ModelAttribute addGlobalAttributes()"]
    E --> F["Handler method in UserController"]
    F --> G{"return type"}
    G -->|"view name"| H["Thymeleaf template resolution"]
    H --> I["Rendered HTML response"]
    G -->|"redirect:/..."| J["302 response → browser GET"]
    J --> A
    L --> I
```

## 4.9 Missing architectural layers

| Missing layer/concern | Current substitute | Consequence |
|---|---|---|
| Service layer | Controller methods contain the business logic. | Harder to reuse logic, test in isolation, or apply transactions consistently. |
| DTO layer | Entities are exposed to forms and views. | Persistence model leaks into UI; mass binding risk (see [19.7](#197-security-and-mass-binding-confirmed-from-source)). |
| Validation layer | HTML `required` and `type` attributes. | Malicious/alternate clients bypass validation. |
| Exception/advice layer | Default Spring error handling. | Raw exceptions may surface as generic 500 pages. |
| Mapping layer | Manual field setting in controller. | Repetitive code; no separation between commands and entities. |
| REST/API layer | None. | No programmatic/JSON clients; all interaction is page-based. |
| Caching layer | Redis configuration only. | Every page request queries PostgreSQL. |

---

# 5. APPLICATION STARTUP AND LIFECYCLE

## 5.1 Startup sequence in detail

1. **Maven build phase.** `mvnw` (or `mvnw.cmd`) reads `.mvn/wrapper/maven-wrapper.properties`, downloads Maven 3.9.14 if needed, and reads `pom.xml`. The compiler plugin runs Lombok as an annotation processor (`pom.xml:76-87`), so `@Data` generates getters/setters on `User`, `Project`, and `Education`.
2. **Entry point.** `EliteCodersApplication.main(String[] args)` calls `SpringApplication.run(EliteCodersApplication.class, args)` (`EliteCodersApplication.java:9-11`). `@SpringBootApplication` (line 6) enables component scanning from `com.elite`, auto-configuration, and configuration properties.
3. **Bean discovery.** Component scanning registers `SecurityConfig`, `CustomUserDetailsService`, `CustomUserDetails` (instantiated manually by service/controller, not necessarily as a bean), `UserController`, and the three `@Repository` interfaces become Spring Data proxies.
4. **Dependency injection.** `UserController` receives `UserRepository`, `PasswordEncoder`, `ProjectRepository`, and `EducationRepository` through field injection (`@Autowired`, lines 28-39). `CustomUserDetailsService` receives `UserRepository` via constructor injection (`CustomUserDetailsService.java:13-17`).
5. **Auto-configuration.** Spring Boot reads `application.properties`: server port 8080, datasource values, Hibernate settings, and Redis host/port.
6. **Datasource creation.** HikariCP (Boot default) is configured from `spring.datasource.*` with `org.postgresql.Driver`. **The database must already be reachable**; Spring Boot does not start PostgreSQL itself.
7. **JPA / Hibernate initialization.** Hibernate uses `org.hibernate.dialect.PostgreSQLDialect`, scans the three `@Entity` classes, and with `ddl-auto=update` issues schema create/alter statements as needed. SQL is logged and formatted (`application.properties:18-19`).
8. **Repository initialization.** Spring Data creates implementations for `findByEmail`, `existsByEmail`, `findByEmailAndPassword`, and `findByNameContainingIgnoreCaseOrHeadlineContainingIgnoreCase`; invalid derived query names would fail at startup.
9. **Redis client configuration.** The Redis starter can auto-configure connection factory/template beans from `localhost:6379`. **No cache manager activation or application usage is present** ([section 13](#13-redis-architecture)). A connection is not required for the application to start because nothing injects Redis beans.
10. **Spring Security initialization.** `SecurityConfig.passwordEncoder()` creates the BCrypt bean; `securityFilterChain(HttpSecurity)` builds the filter chain with CSRF disabled, the permit list, form login, and logout. `CustomUserDetailsService` becomes the authentication user lookup.
11. **Embedded web server.** Tomcat starts on port 8080.
12. **Thymeleaf template resolution.** Boot's Thymeleaf auto-configuration registers a resolver with prefix `classpath:/templates/` and suffix `.html`. Templates are parsed lazily when a view name such as `"dashboard"` is returned. Static resources are served from `classpath:/static/`.

## 5.2 Startup flow diagram

```mermaid
flowchart TD
    A["mvnw / mvnw.cmd reads wrapper properties"] --> B["Maven 3.9.14 reads pom.xml"]
    B --> C["Lombok annotation processing<br/>compiles 12 main classes + 1 test"]
    C --> D["EliteCodersApplication.main()"]
    D --> E["@SpringBootApplication:<br/>component scan + auto-configuration"]
    E --> F["Register beans:<br/>SecurityConfig, CustomUserDetailsService,<br/>UserController, repository proxies"]
    F --> G["Apply application.properties<br/>port 8080, datasource, JPA, Redis"]
    G --> H["Create datasource / JDBC driver"]
    H --> I["Hibernate scans @Entity classes<br/>ddl-auto=update → schema sync"]
    I --> J["Spring Data validates/creates<br/>repository query methods"]
    J --> K["Redis client beans configured<br/>(no cache/session feature)"]
    K --> L["Build SecurityFilterChain<br/>BCrypt + form login + logout"]
    L --> M["Start embedded Tomcat on :8080"]
    M --> N["Thymeleaf resolver ready<br/>classpath:/templates/*.html"]
```

## 5.3 Startup versus an HTTP request

| Aspect | Application startup | User HTTP request |
|---|---|---|
| Trigger | `main()` / Maven run. | Browser navigation or form submission. |
| Main actors | Spring Boot, auto-configuration, Hibernate, Security builder. | Filter chain, `DispatcherServlet`, controller, repositories, Thymeleaf. |
| Database activity | Datasource created; Hibernate may alter schema; no user rows loaded. | Derived query or `save()` executes SQL. |
| Security activity | Filter chain and password encoder beans constructed. | Request authenticated/authorized; `Principal` resolved. |
| Output | Listening server on port 8080. | HTML page or redirect. |
| Frequency | Once per process. | Once per user action. |

## 5.4 Runtime consequences of the startup configuration

- If PostgreSQL is not running at startup, datasource/Hibernate initialization can fail; Docker Compose only starts the database, not the app.
- If Redis is down, the application should still start because nothing in application code requires a Redis bean at request time.
- Templates are not validated at startup by default; a typo or bad expression can surface only when the corresponding route is rendered.
- `ddl-auto=update` can change a developer's local schema whenever entity fields change; there is no migration history.

# 6. DETAILED JAVA PACKAGE AND CLASS DOCUMENTATION

All production Java classes are listed below. Line numbers were read directly from the current files.

## 6.1 Main Application Package (`com.elite`)

### 6.1.1 `EliteCodersApplication`

| Item | Detail |
|---|---|
| File | `src/main/java/com/elite/EliteCodersApplication.java` |
| Package | `com.elite` |
| Purpose | Spring Boot entry point. |
| Annotations | `@SpringBootApplication` (line 6): combines `@SpringBootConfiguration`, `@EnableAutoConfiguration`, and `@ComponentScan("com.elite")`. |
| Fields / injected objects | None. |
| Constructors | Implicit default. |
| Methods | `public static void main(String[] args)` (lines 9-11). Parameters: command-line args. Return: `void`. Calls `SpringApplication.run(EliteCodersApplication.class, args)`. |
| Communicates with | Spring Boot framework; indirectly every component under `com.elite`. |
| Used by | `mvnw spring-boot:run`, packaged jar, IDE launch, `@SpringBootTest`. |
| Execution flow | JVM starts → `main` → Boot creates `ApplicationContext` → component scan + auto-config → embedded server. |

## 6.2 Configuration Package (`com.elite.config`)

### 6.2.1 `SecurityConfig`

| Item | Detail |
|---|---|
| File | `src/main/java/com/elite/config/SecurityConfig.java` |
| Package | `com.elite.config` |
| Purpose | Defines the password encoder and the HTTP security filter chain. |
| Annotations | `@Configuration` (line 11), `@EnableWebSecurity` (line 12). |
| Fields | None. No injected objects; both methods are Spring `@Bean` methods. |
| Constructors | Implicit default. |
| Dependencies | `HttpSecurity`, `SecurityFilterChain`, `BCryptPasswordEncoder`, `PasswordEncoder`. |

**Bean: `passwordEncoder()` (lines 15-18)**

- Signature: `public PasswordEncoder passwordEncoder()`.
- Returns a new `BCryptPasswordEncoder()`.
- Used implicitly by Spring Security during login password comparison and explicitly by `UserController.passwordEncoder` during registration (`UserController.java:83`).
- BCrypt is salted and adaptive; the code does not configure a custom strength, so the library default applies.

**Bean: `securityFilterChain(HttpSecurity http)` (lines 20-42)**

| Line(s) | Configuration | Actual effect |
|---|---|---|
| 23 | `.csrf(csrf -> csrf.disable())` | CSRF tokens are not required. Form POSTs work without a hidden token, but state-changing requests are exposed to CSRF. |
| 25 | `.requestMatchers("/", "/login", "/register", "/css/**", "/js/**").permitAll()` | Homepage, login page, registration page, static CSS pattern, and local JS are public. No `/css` directory currently exists in `src/main/resources/static`. |
| 26 | `.anyRequest().authenticated()` | Every route not listed above requires an authenticated session. This includes `/dashboard`, `/edit-profile`, `/updateProfile`, `/addProject`, `/addEducation`, and `/developer/{id}`. |
| 28-32 | `.formLogin(form -> form.loginPage("/login").defaultSuccessUrl("/dashboard", true).permitAll())` | GET `/login` renders the custom page; POST `/login` is handled by Spring Security's username/password filter; success always redirects to `/dashboard` (the `true` forces it even if a saved request exists). The login page itself is public. |
| 33-39 | `.logout(logout -> ...)` | `/logout` is public; success redirects to `/`; HTTP session is invalidated; `JSESSIONID` cookie is deleted. |
| 41 | `return http.build()` | Produces the `SecurityFilterChain` bean consumed by Spring Security's filter proxy. |

**What is absent from `SecurityConfig`:** `hasRole`/`hasAuthority` rules, `/admin/**` matcher, `AuthenticationManager` bean, `UserDetailsService` bean (the one in `CustomUserDetailsService` is auto-detected), remember-me, custom session policy, custom access-denied/error handlers, OAuth/JWT, and CORS configuration.

**Example flow:** unauthenticated GET `/dashboard` → filter chain denies → redirect `/login`; authenticated POST `/addProject` passes → controller runs.

### 6.2.2 `CustomUserDetailsService`

| Item | Detail |
|---|---|
| File | `src/main/java/com/elite/config/CustomUserDetailsService.java` |
| Package | `com.elite.config` |
| Purpose | Connects Spring Security's user lookup to the application's `UserRepository`. |
| Annotations | `@Service` (line 10). Implements `UserDetailsService` (line 11). |
| Injected object | `private final UserRepository userRepository` (line 13), supplied by constructor injection (lines 15-17). |
| Constructors | `CustomUserDetailsService(UserRepository userRepository)`. |
| Methods | `UserDetails loadUserByUsername(String email)` (lines 20-27). |

**`loadUserByUsername(String email)` step by step:**

1. Calls `userRepository.findByEmail(email)` (line 22). The argument is the login form's `username` field, which the UI labels "Email Address" (`login.html:47-48`).
2. If absent, throws `new UsernameNotFoundException("User not found with email: " + email)` (line 23). Spring Security's `DaoAuthenticationProvider` converts this into a failed authentication; the template displays `?error` alert text when redirected to `/login?error`.
3. If present, wraps the entity in `new CustomUserDetails(user)` (line 26) and returns it as `UserDetails`.

**Limitations:** no lowercasing/trimming of email, no account-status checks here (those are hardcoded `true` in `CustomUserDetails`), and no distinction between "not found" and other lookup failures.

### 6.2.3 `CustomUserDetails`

| Item | Detail |
|---|---|
| File | `src/main/java/com/elite/config/CustomUserDetails.java` |
| Package | `com.elite.config` |
| Purpose | Adapter between the application's JPA `User` and Spring Security's `UserDetails` interface. |
| Annotations | None; plain class implementing `UserDetails` (line 11). |
| Field | `private final User user` (line 13). |
| Constructor | `CustomUserDetails(User user)` (lines 15-17). |
| Used by | `CustomUserDetailsService.loadUserByUsername()` and `UserController.registerUser()` (line 87). |

**Method reference:**

| Method | Lines | Return | Implementation detail |
|---|---|---|---|
| `getAuthorities()` | 20-23 | `Collection<? extends GrantedAuthority>` | Returns `Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()))`. With the default enum value this is `ROLE_USER`; for an ADMIN row it is `ROLE_ADMIN`. No other authorities. |
| `getPassword()` | 26-28 | `String` | Delegates to `user.getPassword()` — the BCrypt hash, not plaintext. |
| `getUsername()` | 31-34 | `String` | Delegates to `user.getEmail()`; email is the security principal name. |
| `isAccountNonExpired()` | 37-39 | `boolean` | Always `true`; no expiry field in `User`. |
| `isAccountNonLocked()` | 42-44 | `boolean` | Always `true`; no lockout state. |
| `isCredentialsNonExpired()` | 47-49 | `boolean` | Always `true`; no credential expiry. |
| `isEnabled()` | 52-54 | `boolean` | Always `true`; no enabled flag. |
| `getUser()` | 57-59 | `User` | Custom accessor exposing the wrapped entity. Templates do not use it; `Principal.getName()` is used instead. |

**Relationship to `User`:** the entity is the source of truth for email/password/role; `CustomUserDetails` supplies the Spring Security view of that entity. If `user.getRole()` were `null`, `getAuthorities()` would throw; registration form does not submit `role`, so the entity initializer `Role.USER` normally applies ([19.7](#197-security-and-mass-binding-confirmed-from-source) covers crafted requests).

## 6.3 Controller Package (`com.elite.controller`)

### 6.3.1 `UserController` — class-level contract

| Item | Detail |
|---|---|
| File | `src/main/java/com/elite/controller/UserController.java` |
| Package | `com.elite.controller` |
| Purpose | Single controller for every application page and form handler. |
| Annotations | `@Controller` (line 25). No `@RequestMapping` at class level. |
| Injected fields | `@Autowired UserRepository userRepository` (28-29), `@Autowired PasswordEncoder passwordEncoder` (31-32), `@Autowired ProjectRepository projectRepository` (35-36), `@Autowired EducationRepository educationRepository` (38-39). |
| Constructors | Implicit default; injection is by field. |
| Other dependencies | `CustomUserDetails`, Spring Security `Authentication`/`UsernamePasswordAuthenticationToken`/`SecurityContextHolder`, `Principal`, `Model`, entity classes, `Optional`, streams. |
| Return style | Thymeleaf view names or `redirect:` strings; no `@ResponseBody`. |

### 6.3.2 Method-by-method reference

| Method | Lines | HTTP + route | Parameters | Repository calls | Result |
|---|---|---|---|---|---|
| `index` | 43-62 | GET `/` | `String search`, `Principal principal`, `Model model` | `findByNameContainingIgnoreCaseOrHeadlineContainingIgnoreCase` or `findAll` | View `"index"` with `users`. |
| `login` | 64-67 | GET `/login` | none | none | View `"login"`. |
| `register` | 69-73 | GET `/register` | `Model model` | none | View `"register"` with `user = new User()`. |
| `registerUser` | 76-93 | POST `/register` | `User user`, `Model model` | `existsByEmail`, `save` | View `"register"` on duplicate, else `redirect:/dashboard`. |
| `dashboard` | 95-102 | GET `/dashboard` | `Principal principal`, `Model model` | `findByEmail` | View `"dashboard"` with `user`. |
| `editProfile` | 104-111 | GET `/edit-profile` | `Principal principal`, `Model model` | `findByEmail` | View `"edit-profile"` with `user`. |
| `update` | 113-124 | POST `/updateProfile` | `String headline`, `String bio`, `String githubLink`, `Principal principal` | `findByEmail`, `save` | `redirect:/dashboard?updated=true`. |
| `viewDeveloperProfile` | 127-147 | GET `/developer/{id}` | `Long id`, `Model model`, `Principal principal` | `findById` | View `"developer-profile"` with `dev`, or redirect `/` / `/dashboard`. |
| `addGlobalAttributes` | 149-155 | `@ModelAttribute` (all handler methods) | `Model model`, `Principal principal` | `findByEmail` | Adds `sessionUser` when authenticated. |
| `addProject` | 158-169 | POST `/addProject` | `Project project`, `Principal principal` | `findByEmail`, `save` (project repo) | `redirect:/dashboard?projectAdded=true`. |
| `addEducation` | 172-183 | POST `/addEducation` | `Education education`, `Principal principal` | `findByEmail`, `save` (education repo) | `redirect:/dashboard?educationAdded=true`. |

#### `index(...)`

- `@RequestParam(required = false) String search` comes from `?search=` on GET `/` (homepage form line 398 and popular tag links lines 408-413).
- If `search != null && !search.isEmpty()` (line 47), both query arguments receive the same string; the derived query matches name **or** headline case-insensitively.
- Otherwise `findAll()` loads all users.
- If `principal != null` (line 54), the stream filter removes the row whose email equals `principal.getName()` — the logged-in user is excluded from the feed.
- `model.addAttribute("users", users)` (line 60) supplies `th:each` in `index.html:468`.
- Security: `/` is `permitAll`. Search text is **not** added to the model; the template reads `${param.search}` from the request.
- No sorting, pagination, or skill filtering despite UI copy.

#### `login()`

- Returns the logical view `"login"` → `templates/login.html`.
- Security: public via `requestMatchers("/login").permitAll()`.
- The POST side of login is handled before MVC by Spring Security, not by this method.

#### `register(Model model)`

- Creates a blank `User` and adds it as model attribute `"user"` so `th:object="${user}"` and `th:field="*{...}"` in `register.html:36-60` render with bound names (`name`, `email`, `password`, `headline`, `githubLink`, `bio`).
- Security: public.

#### `registerUser(@ModelAttribute("user") User user, Model model)`

1. `userRepository.existsByEmail(user.getEmail())` (line 78).
2. On duplicate: `model.addAttribute("error", "This email is already registered!")` (line 79) and returns `"register"` (line 80); the template renders `${error}` at lines 32-34.
3. Otherwise `user.setPassword(passwordEncoder.encode(user.getPassword()))` (line 83) — plaintext is replaced by the BCrypt hash.
4. `userRepository.save(user)` (line 84) persists to `users`.
5. Auto-login attempt (lines 87-90): `new CustomUserDetails(user)`, then `new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities())`, then `SecurityContextHolder.getContext().setAuthentication(authentication)`.
6. Returns `redirect:/dashboard` (line 92).

**Caveat:** the code sets the context in the current request only. No `SecurityContextRepository.saveContext(...)` or equivalent is called, so persistence into the HTTP session across the redirect is **not established by source inspection**; see [8.2](#82-registration-sequence-implemented-with-verification-caveat). Also, because `User` is bound directly, a crafted `role=ADMIN` parameter can set the enum before save ([19.7](#197-security-and-mass-binding-confirmed-from-source)).

#### `dashboard(Principal principal, Model model)`

- If `principal != null`, `findByEmail(principal.getName()).ifPresent(user -> model.addAttribute("user", user))` (lines 97-100).
- `principal.getName()` returns the email because `CustomUserDetails.getUsername()` returns `user.getEmail()`.
- Returns `"dashboard"`, which iterates `user.projects` and `user.educations` (`dashboard.html:111-137`).
- Security: authenticated by `anyRequest().authenticated()`.

#### `editProfile(Principal principal, Model model)`

- Same lookup pattern as `dashboard`, but returns `"edit-profile"` and supplies `user` to `edit-profile.html:60-86`.
- Name and email are shown as read-only text (`edit-profile.html:64`); only headline, GitHub URL, and bio are editable.

#### `update(String headline, String bio, String githubLink, Principal principal)`

- Parameters are bound from request parameters with matching names: `headline`, `bio`, `githubLink` (`edit-profile.html:72,78,84`). No `@ModelAttribute` annotation is used here.
- Inside `if (principal != null)`, looks up the user, sets the three fields, and calls `save` (lines 116-120). Lombok setters come from `@Data`.
- Always redirects to `/dashboard?updated=true` (line 123), even if no user was found; the dashboard renders the success alert whenever that query parameter is present (`dashboard.html:66-69`).
- No validation of URL syntax beyond the browser's `type="url"`.

#### `viewDeveloperProfile(@PathVariable Long id, Model model, Principal principal)`

- `@PathVariable Long id` binds `/developer/{id}` from the URL.
- `userRepository.findById(id)` (line 130) is the only use of `findById` in the controller.
- Missing ID: `return "redirect:/"` (lines 133-135).
- Viewing yourself: compares `developer.getEmail()` with `principal.getName()` and redirects to `/dashboard` (lines 140-142).
- Otherwise adds model attribute `dev` (line 145) and returns `"developer-profile"` (line 146). The inline comment says the frontend would be created later, but `developer-profile.html` exists and is rendered.
- Security: route is **authenticated**, despite the template offering "Sign in" when `sessionUser == null` (`developer-profile.html:27`). That branch is effectively unreachable for authenticated requests.
- Projects/education are read through `dev.projects` / `dev.educations` in the template; no explicit repository call fetches them.

#### `addGlobalAttributes(Model model, Principal principal)`

- `@ModelAttribute` without a value means it runs **before every handler method in this controller**.
- For authenticated principals it performs another `findByEmail()` and adds `sessionUser` (lines 151-154).
- Templates use `sessionUser` to switch navbar states (`index.html:352,357,509`, `edit-profile.html:36`, `developer-profile.html:27-28`).
- Consequence: most authenticated requests execute at least two user lookups (one here, one in the handler).
- It does nothing for anonymous users; templates that reference `sessionUser` on public pages use `== null` / `!= null` checks rather than dereferencing it.

#### `addProject(Project project, Principal principal)`

- `Project project` is an implicit model attribute: Spring MVC instantiates `Project` and binds form fields `title`, `techStack`, `projectUrl`, `description` from `dashboard.html:155,159,163,167` by name.
- Looks up the current user with `findByEmail(principal.getName())` (line 161).
- `project.setUser(user)` (line 163) establishes the owning side (`Project.user`, FK `user_id`).
- `projectRepository.save(project)` (line 165) inserts the row.
- Redirects with `?projectAdded=true`, which `dashboard.html:70-73` renders as a success alert.
- No edit, delete, duplicate check, or server-side validation; no project ID is needed from the browser.

#### `addEducation(Education education, Principal principal)`

- Binds `degree`, `institution`, `startYear`, `endYear` from `dashboard.html:190,194,199,203`.
- Resolves the user by email, calls `education.setUser(user)`, and saves through `educationRepository.save(education)` (lines 175-179).
- Redirects with `?educationAdded=true`, rendered at `dashboard.html:74-77`.
- Years are stored as strings, matching the text inputs.

## 6.4 Model / Entity Package (`com.elite.model`)

All three entities use Lombok `@Data`, so getters, setters, `toString()`, `equals()`, and `hashCode()` are generated at compile time. Explicit no-argument constructors satisfy JPA requirements.

### 6.4.1 `User`

| Item | Detail |
|---|---|
| File | `src/main/java/com/elite/model/User.java` |
| Annotations | `@Entity` (9), `@Table(name = "users")` (10), `@Data` (11). |
| Purpose | Registered developer; authentication identity and aggregate root for projects/education. |
| Used by | `UserRepository`, `CustomUserDetails(Service)`, `UserController`, all templates. |

**Field reference**

| Field | Type | Lines | Verified annotations | Meaning / DB implication |
|---|---|---|---|---|
| `id` | `Long` | 14-16 | `@Id`, `@GeneratedValue(strategy = IDENTITY)` | Surrogate PK; PostgreSQL identity/serial generated on insert. |
| `name` | `String` | 18 | none | Display name; nullable by JPA mapping. Used by templates via `#strings.substring(user.name,0,1)`. |
| `email` | `String` | 20-21 | `@Column(unique = true, nullable = false)` | Login identifier; unique + not-null constraint. |
| `password` | `String` | 23 | none | BCrypt hash written by `registerUser()`. |
| `headline` | `String` | 25 | none | Short professional tagline; searchable by derived query. |
| `bio` | `String` | 27 | none | Longer profile text. |
| `githubLink` | `String` | 29 | none | Optional URL; templates hide GitHub button when empty. |
| `role` | `Role` | 32-34 | `@Enumerated(EnumType.STRING)`, `@Column(nullable = false)` | Stored as text (`USER`/`ADMIN`); Java default `Role.USER`. |
| `projects` | `List<Project>` | 37-38 | `@OneToMany(mappedBy = "user", cascade = ALL, orphanRemoval = true)` | Inverse side; owning FK is `projects.user_id`. |
| `educations` | `List<Education>` | 41-42 | `@OneToMany(mappedBy = "user", cascade = ALL, orphanRemoval = true)` | Inverse side; owning FK is `education.user_id`. |
| Constructor | `public User()` | 45 | none | Required by Hibernate and Spring MVC binding. |

**Relationship semantics:** `mappedBy = "user"` means `Project.user` / `Education.user` own the foreign key. Setting only `user.projects.add(project)` would **not** persist the link; the controller correctly calls `project.setUser(user)` (`UserController.java:163`) and `education.setUser(user)` (line 177). Cascade ALL propagates persist/merge/remove/refresh/detach from parent to children; orphan removal deletes children removed from the collections. However, no code deletes a user or removes collection elements, so cascade/orphan behavior is declared but not exercised by current workflows.

### 6.4.2 `Project`

| Item | Detail |
|---|---|
| File | `src/main/java/com/elite/model/Project.java` |
| Annotations | `@Entity` (7), `@Table(name = "projects")` (8), `@Data` (9). |
| Purpose | One portfolio entry belonging to exactly one user. |
| Used by | `ProjectRepository`, `UserController.addProject()`, `dashboard.html`, `developer-profile.html`. |

| Field | Type | Lines | Verified annotations | Meaning |
|---|---|---|---|---|
| `id` | `Long` | 12-14 | `@Id`, `@GeneratedValue(IDENTITY)` | PK. |
| `title` | `String` | 16-17 | `@Column(nullable = false)` | Required project title. |
| `description` | `String` | 19-20 | `@Column(columnDefinition = "TEXT")` | Long description stored as PostgreSQL `TEXT`. |
| `techStack` | `String` | 22 | none | Free-form technology text; no separate skill entity. |
| `projectUrl` | `String` | 23 | none | Optional external link. |
| `user` | `User` | 26-29 | `@ManyToOne(fetch = LAZY)`, `@JoinColumn(name = "user_id", nullable = false)`, `@ToString.Exclude` | Owning side of the FK; `@ToString.Exclude` prevents recursive `toString()` with `User.projects`. |
| Constructor | `public Project()` | 31 | none | JPA/MVC binding. |

### 6.4.3 `Education`

| Item | Detail |
|---|---|
| File | `src/main/java/com/elite/model/Education.java` |
| Annotations | `@Entity` (7), `@Table(name = "education")` (8), `@Data` (9). |
| Purpose | One education record belonging to exactly one user. |
| Used by | `EducationRepository`, `UserController.addEducation()`, dashboard and developer-profile templates. |

| Field | Type | Lines | Verified annotations | Meaning |
|---|---|---|---|---|
| `id` | `Long` | 12-14 | `@Id`, `@GeneratedValue(IDENTITY)` | PK. |
| `degree` | `String` | 16-17 | `@Column(nullable = false)` | Required degree/certificate label. |
| `institution` | `String` | 19 | none | School name. |
| `startYear` | `String` | 20 | none | Start year stored as text. |
| `endYear` | `String` | 21 | none | End/expected year stored as text. |
| `user` | `User` | 24-27 | `@ManyToOne(fetch = LAZY)`, `@JoinColumn(name = "user_id", nullable = false)`, `@ToString.Exclude` | Owning FK to `users.id`. |
| Constructor | `public Education()` | 29 | none | JPA/MVC binding. |

### 6.4.4 `Role`

| Item | Detail |
|---|---|
| File | `src/main/java/com/elite/model/Role.java` |
| Package | `com.elite.model` |
| Purpose | Enum of application roles. |
| Values | `USER`, `ADMIN` (lines 4-5). |
| Used by | `User.role` field and `CustomUserDetails.getAuthorities()`. |
| Runtime effect | Produces authority strings `ROLE_USER` / `ROLE_ADMIN`. No route checks them. |

## 6.5 Repository Package (`com.elite.repository`)

### 6.5.1 `UserRepository`

| Item | Detail |
|---|---|
| File | `src/main/java/com/elite/repository/UserRepository.java` |
| Declaration | `@Repository` (line 10), `interface UserRepository extends JpaRepository<User, Long>` (line 11). |
| Generics | Entity `User`, ID type `Long` matching `User.id`. |
| Purpose | CRUD plus four custom derived queries for users. |

**Custom query methods**

| Method | Return | Lines | Derived-query interpretation | Callers |
|---|---|---|---|---|
| `findByEmail(String email)` | `Optional<User>` | 13 | `WHERE u.email = ?1`; Optional conveys zero/one result. | `CustomUserDetailsService`, `UserController.dashboard`, `editProfile`, `update`, `addGlobalAttributes`, `addProject`, `addEducation`. |
| `existsByEmail(String email)` | `boolean` | 14 | Existence query for duplicate registration check. | `UserController.registerUser` (line 78). |
| `findByEmailAndPassword(String email, String password)` | `User` | 15 | `WHERE email = ?1 AND password = ?2`; **declared but never invoked**. Because stored passwords are BCrypt hashes, passing a raw login password would not match. | None. |
| `findByNameContainingIgnoreCaseOrHeadlineContainingIgnoreCase(String name, String headline)` | `List<User>` | 16 | `WHERE LOWER(name) LIKE %?1% OR LOWER(headline) LIKE %?2%` (conceptually); Spring Data parses `Containing`, `IgnoreCase`, and `Or` from the method name. | `UserController.index` (line 48) for non-empty search. |

**Inherited methods actually invoked by the code:** `findAll()` (`index`, line 50), `findById(Long)` (`viewDeveloperProfile`, line 130), `save(User)` (`registerUser` line 84, `update` line 120). Other inherited methods (`deleteById`, `count`, etc.) exist through `JpaRepository` but are not called anywhere.

### 6.5.2 `ProjectRepository`

| Item | Detail |
|---|---|
| File | `src/main/java/com/elite/repository/ProjectRepository.java` |
| Declaration | `@Repository` (7), `extends JpaRepository<Project, Long>` (8). |
| Custom methods | None. |
| Actually invoked method | `save(Project)` from `UserController.addProject` (line 165). |
| Unused inherited examples | `findAll()`, `findById()`, `deleteById()`. |
| Note | Projects shown on dashboard/profile are reached via `User.projects`, not via a repository query. |

### 6.5.3 `EducationRepository`

| Item | Detail |
|---|---|
| File | `src/main/java/com/elite/repository/EducationRepository.java` |
| Declaration | `@Repository` (7), `extends JpaRepository<Education, Long>` (8). |
| Custom methods | None. |
| Actually invoked method | `save(Education)` from `UserController.addEducation` (line 179). |
| Unused inherited examples | `findAll()`, `findById()`, `deleteById()`. |
| Note | Education rows shown in templates come from `User.educations`. |

## 6.6 Test Package (`com.elite`)

### 6.6.1 `EliteProgrammersApplicationTests`

| Item | Detail |
|---|---|
| File | `src/test/java/com/elite/EliteProgrammersApplicationTests.java` |
| Package | `com.elite` |
| Annotations | `@SpringBootTest` (line 6), `@Test` on `contextLoads()` (line 9). |
| Class name note | Named "Programmers" while the main class is `EliteCodersApplication`; `@SpringBootTest` finds the main `@SpringBootConfiguration` by walking up the package, so the mismatch is cosmetic. |
| Method | `void contextLoads()` (lines 10-11): empty body; only checks that the Spring context starts. |
| Dependencies used implicitly | JUnit Jupiter, Spring Boot Test, JPA, Security, datasource. |
| Does not test | Any controller, repository query, security rule, template, registration, or form flow. |

---

# 7. COMPLETE REQUEST MAPPING AND ROUTE REFERENCE

## 7.1 Exhaustive route inventory

All ten application mappings come from `controller/UserController.java`. Security and framework endpoints are listed separately below them.

| HTTP method | Route | Controller / handler | Authentication | Parameters | PostgreSQL interaction | Result / template | Source |
|---|---|---|---|---|---|---|---|
| GET | `/` | `UserController.index` | Public (`permitAll`) | Optional `?search=` | `findAll()` or derived name/headline search | View `"index"` → `templates/index.html` | lines 43-62 |
| GET | `/login` | `UserController.login` | Public | `?error`, `?logout`, `?registered` only read by template | None | View `"login"` → `templates/login.html` | lines 64-67 |
| POST | `/login` | Spring Security form-login filter (no project handler) | Public endpoint; credentials required | `username` (email), `password` | Indirect: `UserRepository.findByEmail()` via `CustomUserDetailsService` | Redirect `/dashboard` on success; `/login?error` on failure | `SecurityConfig.java:28-32` |
| GET | `/register` | `UserController.register` | Public | none | None | View `"register"` with empty `user` model attribute | lines 69-73 |
| POST | `/register` | `UserController.registerUser` | Public | Form fields `name`, `email`, `password`, `headline`, `githubLink`, `bio` (optional `role` can be bound) | `existsByEmail`, `save` | Duplicate → `"register"` with `error`; success → `redirect:/dashboard` | lines 76-93 |
| GET | `/dashboard` | `UserController.dashboard` | **Required** | none | `findByEmail` | View `"dashboard"` → `templates/dashboard.html` | lines 95-102 |
| GET | `/edit-profile` | `UserController.editProfile` | **Required** | none | `findByEmail` | View `"edit-profile"` → `templates/edit-profile.html` | lines 104-111 |
| POST | `/updateProfile` | `UserController.update` | **Required** | `headline`, `bio`, `githubLink` | `findByEmail`, `save` | `redirect:/dashboard?updated=true` | lines 113-124 |
| GET | `/developer/{id}` | `UserController.viewDeveloperProfile` | **Required** | Path variable `id` (`Long`) | `findById` | View `"developer-profile"`, or redirect `/` (missing) / `/dashboard` (self) | lines 127-147 |
| POST | `/addProject` | `UserController.addProject` | **Required** | `title`, `techStack`, `projectUrl`, `description` | `findByEmail`, `projectRepository.save` | `redirect:/dashboard?projectAdded=true` | lines 158-169 |
| POST | `/addEducation` | `UserController.addEducation` | **Required** | `degree`, `institution`, `startYear`, `endYear` | `findByEmail`, `educationRepository.save` | `redirect:/dashboard?educationAdded=true` | lines 172-183 |
| GET or POST | `/logout` | Spring Security logout filter | Public endpoint; session may be anonymous | none | None | Session invalidated, `JSESSIONID` deleted, `redirect:/` | `SecurityConfig.java:33-39` |
| GET | `/js/**` | Spring static resource handler | Public | File path | None | `bootstrap.bundle.min.js` from `static/js/` | `SecurityConfig.java:25`, `static/js/` |
| Any | `/error` | Spring Boot default `BasicErrorController` (framework, not project code) | Depends on original route | none | None | Default error page/JSON | Auto-configured |

**Route count:** 10 controller handler routes, plus 3 framework/security endpoints explicitly documented above (`POST /login`, `/logout`, `/error`) and one static resource pattern.

## 7.2 Form submission inventory

| Form location | Method + action | Fields | Bound to | Success result |
|---|---|---|---|---|
| `index.html:398-405` | GET `/` | `search` (text) | `@RequestParam String search` | Re-rendered filtered homepage. |
| `register.html:36-65` | POST `/register` (`th:action`) | `name`, `email`, `password`, `headline`, `githubLink`, `bio` via `th:field` | `@ModelAttribute("user") User` | Dashboard redirect or duplicate error view. |
| `login.html:45-61` | POST `/login` | `username` (email), `password` | Spring Security filter | Dashboard redirect or `?error`. |
| `dashboard.html:147-174` | POST `/addProject` | `title`, `techStack`, `projectUrl`, `description` | `Project project` | Dashboard `?projectAdded=true`. |
| `dashboard.html:182-211` | POST `/addEducation` | `degree`, `institution`, `startYear`, `endYear` | `Education education` | Dashboard `?educationAdded=true`. |
| `edit-profile.html:68-94` | POST `/updateProfile` | `headline`, `githubLink`, `bio` | Three `String` parameters | Dashboard `?updated=true`. |

## 7.3 Route categories

| Category | Present? | Examples |
|---|---|---|
| Browser page routes (GET → HTML) | Yes | `/`, `/login`, `/register`, `/dashboard`, `/edit-profile`, `/developer/{id}`. |
| Form submission routes (POST → redirect or re-render) | Yes | `/register`, `/login`, `/updateProfile`, `/addProject`, `/addEducation`. |
| Spring Security filter endpoints | Yes | `POST /login`, `/logout`. |
| REST controllers / JSON APIs | **No** | No `@RestController`, `@ResponseBody`, `@RequestMapping(produces=...)`, or `fetch()` calls. |
| Static resource routes | Yes | `/js/bootstrap.bundle.min.js`; `/css/**` is permitted but no CSS file exists. |

Do not describe any of the Thymeleaf MVC routes as REST APIs: they return HTML views or redirects, not resource-oriented JSON responses.

---

# 8. COMPLETE AUTHENTICATION AND AUTHORIZATION ARCHITECTURE

## 8.1 Components and responsibilities

| Component | Role in authentication |
|---|---|
| `SecurityConfig` | Builds filter chain, BCrypt encoder, form login, logout. |
| `CustomUserDetailsService` | Loads a `User` by email for Spring Security. |
| `CustomUserDetails` | Presents `User` as `UserDetails`; maps role to `ROLE_*` authority. |
| `PasswordEncoder` (BCrypt) | Hashes passwords at registration; verifies them at login. |
| `UserRepository` | Provides `findByEmail` and `existsByEmail`. |
| `Principal` in controllers | Supplies the authenticated email for per-user data lookups. |
| `SecurityContextHolder` | Holds the current request's authentication object. |
| HTTP session (`JSESSIONID`) | Framework-managed storage of the security context between requests (standard Spring Security behavior; no custom session repository is configured). |

## 8.2 Registration sequence (IMPLEMENTED with verification caveat)

```mermaid
sequenceDiagram
    participant B as Browser
    participant C as UserController
    participant R as UserRepository
    participant P as PasswordEncoder
    participant S as SecurityContextHolder
    participant SC as Security filter chain

    B->>C: GET /register
    C-->>B: register.html with blank "user"
    B->>C: POST /register (name,email,password,...)
    C->>R: existsByEmail(email)
    alt duplicate
        R-->>C: true
        C-->>B: register.html with error "This email is already registered!"
    else new email
        R-->>C: false
        C->>P: encode(rawPassword)
        P-->>C: BCrypt hash
        C->>R: save(user with hash and role USER)
        R-->>C: persisted User with id
        C->>S: setAuthentication(UsernamePasswordAuthenticationToken(CustomUserDetails,...))
        C-->>B: 302 redirect:/dashboard
        B->>SC: GET /dashboard
        Note over SC,S: Whether the manually set context survives<br/>this redirect is not established by source alone
    end
```

**Detailed steps:**

1. Email uniqueness is checked with `UserRepository.existsByEmail()` (`UserController.java:78`), backed by the unique column declared at `User.java:20-21`.
2. Password is encoded with BCrypt (`UserController.java:83`) before `save()`; plaintext is never persisted by this path.
3. The user is saved (`save`, line 84) and gets an identity-generated ID.
4. `CustomUserDetails` is constructed from the **saved in-memory entity** (line 87), so its authorities reflect the submitted/default role.
5. An already-authenticated `UsernamePasswordAuthenticationToken` is placed in the `SecurityContext` (lines 88-90). No `AuthenticationManager.authenticate()` call is made.
6. Redirect to `/dashboard` (line 92).

**Verification caveat:** Spring Security 6/4-era applications normally persist the `SecurityContext` through a `SecurityContextRepository` (by default tied to the HTTP session). This controller only mutates `SecurityContextHolder`. Because no explicit `saveContext` is present, auto-login may not survive the redirect and the browser may land on `/login`. This must be checked at runtime. The code intent is clear; the durable session effect is **PARTIALLY IMPLEMENTED**.

## 8.3 Login sequence (IMPLEMENTED)

```mermaid
sequenceDiagram
    participant B as Browser
    participant F as Security filter chain
    participant U as CustomUserDetailsService
    participant R as UserRepository
    participant P as PasswordEncoder
    participant C as UserController

    B->>F: GET /login
    F->>C: dispatch to login()
    C-->>B: login.html
    B->>F: POST /login (username=email, password)
    F->>U: loadUserByUsername(email)
    U->>R: findByEmail(email)
    alt not found
        R-->>U: Optional.empty
        U-->>F: UsernameNotFoundException
        F-->>B: 302 /login?error
    else found
        R-->>U: User
        U-->>F: CustomUserDetails
        F->>P: matches(rawPassword, stored hash)
        alt mismatch
            P-->>F: false
            F-->>B: 302 /login?error
        else match
            P-->>F: true
            F->>F: create authenticated token in SecurityContext<br/>(stored in HTTP session)
            F-->>B: 302 /dashboard (defaultSuccessUrl, always)
            B->>C: GET /dashboard
            C->>R: findByEmail(principal.getName())
            R-->>C: User
            C-->>B: dashboard.html
        end
    end
```

**Notes:**

- The login form names its fields `username` and `password` (`login.html:48,55`), which are the defaults expected by Spring Security's form-login filter.
- `loadUserByUsername` treats `username` as email (`CustomUserDetailsService.java:20-26`).
- `DaoAuthenticationProvider` (framework default) uses the `PasswordEncoder` bean to compare hashes; no custom provider is defined.
- `login.html:35-43` renders alerts for `?registered`, `?error`, and `?logout`. Only `?error` is produced by the configured failure redirect. `?registered` is not produced anywhere (registration redirects to `/dashboard`), and `/logout` redirects to `/` rather than `/login?logout`, so those two alerts are currently unreachable through normal flows.
- `defaultSuccessUrl("/dashboard", true)` forces dashboard even if the user originally requested another protected page.

## 8.4 Accessing a protected dashboard (IMPLEMENTED)

```mermaid
sequenceDiagram
    participant B as Browser
    participant F as Security filter chain
    participant D as DispatcherServlet
    participant A as @ModelAttribute addGlobalAttributes()
    participant C as UserController.dashboard
    participant R as UserRepository
    participant T as Thymeleaf

    B->>F: GET /dashboard (cookie JSESSIONID)
    F->>F: restore SecurityContext from session
    alt unauthenticated
        F-->>B: 302 /login
    else authenticated
        F->>D: continue request with Principal
        D->>A: before handler
        A->>R: findByEmail(principal.getName())
        R-->>A: User
        A->>A: model.addAttribute("sessionUser", user)
        D->>C: dashboard(principal, model)
        C->>R: findByEmail(principal.getName())
        R-->>C: User
        C->>C: model.addAttribute("user", user)
        C-->>T: return "dashboard"
        T-->>B: HTML with profile, projects, education
    end
```

Note the two separate `findByEmail()` calls: one from the global `@ModelAttribute` and one from the handler.

## 8.5 Logout sequence (IMPLEMENTED)

```mermaid
sequenceDiagram
    participant B as Browser
    participant F as Security filter chain
    participant S as HTTP session

    B->>F: GET /logout (link in navbar)
    Note over F: CSRF is disabled, so Spring Security's<br/>logout matcher accepts GET as well as POST
    F->>S: invalidateHttpSession(true)
    F->>B: Delete-Cookie JSESSIONID
    F->>B: 302 redirect:/ (logoutSuccessUrl)
    B->>F: GET /
    F->>B: Public homepage
```

The logout links are plain anchors: `index.html:366`, `dashboard.html:57`, `edit-profile.html:44`. They do not use POST forms.

## 8.6 Authorization reality

- The only authorization decision is `permitAll` versus `authenticated()` (`SecurityConfig.java:24-27`).
- `CustomUserDetails.getAuthorities()` yields `ROLE_USER` or `ROLE_ADMIN`, but **no** `hasRole("ADMIN")`, `hasAuthority(...)`, or `@PreAuthorize` exists anywhere.
- Therefore `USER` and `ADMIN` currently have identical access. An ADMIN can see only the same pages as a USER; no admin dashboard exists.
- Ownership is enforced informally: child entities are always attached to `principal.getName()`'s user on creation. However, because there are no edit/delete routes, there is no route where another user's ID could be modified.

## 8.7 Session and security-context behavior

- No custom `HttpSession`, `@EnableRedisHttpSession`, or `SessionRepository` bean exists.
- The session store is Spring Security's default HTTP session, identified by `JSESSIONID`; logout deletes that cookie.
- No explicit `sessionManagement` configuration: no fixed session ID, no maximum sessions, no custom timeout.
- No remember-me cookie.
- No JWT, OAuth2, bearer tokens, or API keys.

## 8.8 Authentication limitations

| Limitation | Evidence | Impact |
|---|---|---|
| CSRF disabled | `SecurityConfig.java:23` | Cross-site POST possible against authenticated endpoints. |
| Direct context mutation at registration | `UserController.java:87-90` | Auto-login may not persist across redirect. |
| No role checks | `SecurityConfig.java:24-27` | `ROLE_ADMIN` has no privileges. |
| Unnormalized email | `CustomUserDetailsService.java:22` | `User@Example.com` and `user@example.com` are distinct; duplicate-email check is also case-sensitive at database level unless DB collation says otherwise. |
| Dead feedback params | `login.html:35,41` | `?registered` and `?logout` alerts are not emitted by current controller/logout config. |
| No password policy server-side | `register.html:48` placeholder only | Weak passwords can be submitted by non-browser clients. |
| Role mass-binding | `UserController.java:77` binds full `User` | Crafted `role=ADMIN` can be persisted. |

---

# 9. DATABASE ARCHITECTURE AND DATA MODEL

## 9.1 Database configuration

| Property | Value | Effect |
|---|---|---|
| `spring.datasource.url` | `jdbc:postgresql://localhost:5432/elite_coders_db` | Connects to local PostgreSQL database `elite_coders_db`. |
| `spring.datasource.username` / `password` | `elite_user` / `elite_password` | Hardcoded credentials matching Compose environment. |
| `spring.datasource.driver-class-name` | `org.postgresql.Driver` | Explicit JDBC driver. |
| `spring.jpa.properties.hibernate.dialect` | `org.hibernate.dialect.PostgreSQLDialect` | PostgreSQL SQL generation. |
| `spring.jpa.hibernate.ddl-auto` | `update` | Hibernate creates/alters schema on startup; never drops tables. |
| `spring.jpa.show-sql` | `true` | Logs generated SQL. |
| `spring.jpa.properties.hibernate.format_sql` | `true` | Pretty-prints logged SQL. |

## 9.2 ER diagram (verified JPA relationships)

```mermaid
erDiagram
    USERS {
        bigint id PK "IDENTITY"
        varchar name "nullable"
        varchar email "unique, not null"
        varchar password "BCrypt hash"
        varchar headline "nullable"
        varchar bio "nullable"
        varchar githubLink "nullable"
        varchar role "not null, EnumType.STRING: USER/ADMIN"
    }
    PROJECTS {
        bigint id PK "IDENTITY"
        varchar title "not null"
        text description "columnDefinition=TEXT"
        varchar techStack "nullable"
        varchar projectUrl "nullable"
        bigint user_id FK "not null → users.id"
    }
    EDUCATION {
        bigint id PK "IDENTITY"
        varchar degree "not null"
        varchar institution "nullable"
        varchar startYear "nullable (String)"
        varchar endYear "nullable (String)"
        bigint user_id FK "not null → users.id"
    }

    USERS ||--o{ PROJECTS : "mappedBy=user, cascade=ALL, orphanRemoval=true"
    USERS ||--o{ EDUCATION : "mappedBy=user, cascade=ALL, orphanRemoval=true"
```

Relationship cardinality: **User 1 — N Project** and **User 1 — N Education**.

## 9.3 Ownership and deletion behavior

- The owning side of both relationships is the **child** (`Project.user` and `Education.user` with `@JoinColumn(name = "user_id", nullable = false)`).
- `User.projects` and `User.educations` are inverse (`mappedBy = "user"`). Setting the child's `user` field is required when saving, which the controller does.
- If a `User` were deleted through a repository call, `cascade = CascadeType.ALL` would propagate the remove to loaded children, and `orphanRemoval = true` would remove children detached from the collections. **No delete workflow exists in the code**, so this is declared behavior, not exercised behavior.
- Deleting a child through `ProjectRepository.delete(...)` would not automatically update the parent's in-memory collection in the same persistence context.

## 9.4 Field-level data dictionary

### `users` table (`User.java`)

| Column | Java type | Nullable | Unique | Default | Source of value |
|---|---|---|---|---|---|
| `id` | `Long` | No (PK) | Yes | DB identity | Generated by Hibernate `IDENTITY`. |
| `name` | `String` | Yes (no `@Column` restriction) | No | none | Registration form `name`. |
| `email` | `String` | **No** | **Yes** | none | Registration form `email`; login identifier. |
| `password` | `String` | Yes (no explicit restriction) | No | none | `passwordEncoder.encode()` in `registerUser`. |
| `headline` | `String` | Yes | No | none | Registration form or `updateProfile`. |
| `bio` | `String` | Yes | No | none | Registration textarea or `updateProfile`. |
| `githubLink` | `String` | Yes | No | none | Registration URL or `updateProfile`. |
| `role` | `Role` → `String` | **No** | No | Java initializer `USER` | Entity default; potentially overridable by crafted form parameter. |

### `projects` table (`Project.java`)

| Column | Java type | Nullable | FK | Source of value |
|---|---|---|---|---|
| `id` | `Long` | No (PK) | — | Identity. |
| `title` | `String` | **No** | — | `/addProject` form. |
| `description` | `String` (TEXT) | Yes | — | `/addProject` textarea. |
| `techStack` | `String` | Yes | — | `/addProject` form. |
| `projectUrl` | `String` | Yes | — | `/addProject` form. |
| `user_id` | `Long` | **No** | → `users.id` | `project.setUser(currentUser)` in `addProject`. |

### `education` table (`Education.java`)

| Column | Java type | Nullable | FK | Source of value |
|---|---|---|---|---|
| `id` | `Long` | No (PK) | — | Identity. |
| `degree` | `String` | **No** | — | `/addEducation` form. |
| `institution` | `String` | Yes | — | `/addEducation` form. |
| `startYear` | `String` | Yes | — | `/addEducation` text input. |
| `endYear` | `String` | Yes | — | `/addEducation` text input. |
| `user_id` | `Long` | **No** | → `users.id` | `education.setUser(currentUser)` in `addEducation`. |

## 9.5 Verified mappings versus unverified physical schema

**Verified from annotations/properties:** table names, column names where explicitly set (`user_id`), PK strategy, unique/not-null on `email`, not-null on `role`, `title`, `degree`, `user_id`, `EnumType.STRING`, `TEXT` for description, relationships, cascade/orphan settings, and `ddl-auto=update`.

**Not verified:** exact generated column lengths/types, physical constraint names, index names, sequence/identity implementation details, actual database state on any deployed host, and whether a pre-existing production schema differs from Hibernate's generated schema. No live database was queried while writing this document.

**Migration tooling:** no Flyway or Liquibase dependency exists in `pom.xml`, and no `db/migration`, `liquibase`, or SQL script directory exists in `src/main/resources`. Schema evolution is entirely Hibernate `ddl-auto=update`.

## 9.6 Fetching and performance notes

- `@ManyToOne(fetch = FetchType.LAZY)` is explicit for both child-to-parent references.
- `@OneToMany` associations have no explicit fetch type, so JPA's default for collections is **LAZY**.
- Templates traverse `user.projects`, `user.educations`, `dev.projects`, and `dev.educations`. Spring Boot keeps the JPA `EntityManager` open for the web request by default (Open Session in View), which is why lazy collections can render in the view. OSIV is **not explicitly configured** in `application.properties`.
- `index()` loads all users (or all search matches) into memory and filters the current user in Java, not SQL.
- `addGlobalAttributes()` adds an extra user query per authenticated request.

# 10. DETAILED DATA FLOW AND END-TO-END FEATURE FLOWS

## 10.1 Homepage / developer discovery (IMPLEMENTED)

```mermaid
flowchart LR
    B["Browser: GET / or /?search=Java"] --> SEC["Security permitAll"]
    SEC --> C["UserController.index()"]
    C --> Q{"search present and non-empty?"}
    Q -->|"yes"| R1["UserRepository.findByNameContainingIgnoreCaseOrHeadlineContainingIgnoreCase(search,search)"]
    Q -->|"no"| R2["UserRepository.findAll()"]
    R1 --> PG[("PostgreSQL users table")]
    R2 --> PG
    PG --> C
    C --> F["Java stream filter:<br/>remove user whose email == principal.getName()"]
    F --> M["Model: users"]
    M --> T["index.html th:each"]
    T --> B
```

**Trace (browser → DB → browser):**

1. Browser requests GET `/` (or `/?search=...` from the search box/tag links).
2. Spring Security permits the route without authentication (`SecurityConfig.java:25`).
3. `DispatcherServlet` invokes `index(search, principal, model)` (`UserController.java:44`).
4. `@ModelAttribute addGlobalAttributes()` runs first; if a session exists, `sessionUser` is added via `findByEmail()`.
5. With a non-empty `search`, the derived query searches `name` **or** `headline` with case-insensitive containment (`UserController.java:47-48`). Without search, all users are loaded (line 50).
6. When `principal != null`, the current user's card is removed with a Java stream filter (lines 54-58). Anonymous visitors see all users.
7. `users` is placed in the `Model` and `"index"` is returned.
8. Thymeleaf renders one card per user with `th:each="u, iStat : ${users}"` (`index.html:468`), name/headline/bio, a deterministic avatar gradient based on `iStat.index % 6` (line 474), GitHub link when non-empty (line 487), and a link to `/developer/{id}` (lines 473, 480).
9. Empty results render the `th:if="${#lists.isEmpty(users)}"` empty state (`index.html:496-503`).

**Search semantics:** only `name` and `headline` are queried. The placeholder mentions skills (Java, Python, React) and hero copy promises skill search, but there is no `skills` field or related entity.

## 10.2 User registration (IMPLEMENTED intent, auto-login persistence caveat)

Full sequence: [8.2](#82-registration-sequence-implemented-with-verification-caveat). Data flow: browser form → `User` model attribute → duplicate check → BCrypt hash → `users` row → `SecurityContext` mutation → dashboard redirect. Relevant files: `register.html`, `UserController.java:69-93`, `UserRepository.java`, `SecurityConfig.java`, `CustomUserDetails.java`.

## 10.3 User login (IMPLEMENTED)

Full sequence: [8.3](#83-login-sequence-implemented). Data flow: browser POST `/login` → security filter → `CustomUserDetailsService` → `UserRepository.findByEmail` → BCrypt match → session security context → `/dashboard`. Relevant files: `login.html`, `SecurityConfig.java:28-32`, `CustomUserDetailsService.java`, `CustomUserDetails.java`.

## 10.4 Dashboard (IMPLEMENTED)

Full request flow: [8.4](#84-accessing-a-protected-dashboard-implemented). The handler resolves the user by `principal.getName()` (email), adds it as `user`, and `dashboard.html` uses:

- `user.name`, `user.headline`, `user.bio`, `user.githubLink` (`dashboard.html:85-93`).
- `user.projects` with `th:if="${#lists.isEmpty(...)}"` and `th:each` (lines 111-120).
- `user.educations` with the same pattern (lines 131-137).
- Success alerts driven by `param.updated`, `param.projectAdded`, `param.educationAdded` (lines 66-77).
- Two modal forms posting to `/addProject` and `/addEducation` (lines 144-214), toggled by Bootstrap JS loaded at line 216.

## 10.5 Profile editing (IMPLEMENTED)

```mermaid
sequenceDiagram
    participant B as Browser
    participant C as UserController
    participant R as UserRepository
    participant T as Thymeleaf

    B->>C: GET /edit-profile
    C->>R: findByEmail(principal.getName())
    R-->>C: User
    C-->>B: edit-profile.html with "user" (+ global "sessionUser")
    B->>C: POST /updateProfile<br/>headline, bio, githubLink
    C->>R: findByEmail(principal.getName())
    R-->>C: managed User
    C->>C: setHeadline / setBio / setGithubLink
    C->>R: save(user)
    C-->>B: 302 /dashboard?updated=true
    B->>C: GET /dashboard
    C-->>B: dashboard.html with success alert
```

**Detailed steps:**

1. Opening the form: `editProfile()` loads the current user by email and adds `user` (`UserController.java:104-111`); the template pre-fills `headline` and `githubLink` via `th:value` (`edit-profile.html:72-79`) and `bio` via `th:text` inside the textarea (line 86). Name/email are displayed as read-only (`line 64`).
2. Submission: `POST /updateProfile` sends only three fields (`edit-profile.html:68`).
3. `update()` binds them as plain method parameters (`UserController.java:114`) and, if a principal exists, mutates the loaded entity (lines 117-119).
4. `save()` writes the changes (line 120).
5. Redirect adds `?updated=true` (line 123); `dashboard.html:66-69` displays the alert.

**Not updated:** `name`, `email`, `password`, `role`, and any project/education data. No old/new value comparison, no optimistic locking, and no failure feedback if lookup yields no user.

## 10.6 Project creation (IMPLEMENTED)

```mermaid
sequenceDiagram
    participant B as Browser
    participant T as dashboard.html modal
    participant C as UserController.addProject
    participant R as UserRepository
    participant PR as ProjectRepository
    participant PG as PostgreSQL

    B->>T: Click "Add" on Featured Projects
    T->>B: Bootstrap modal opens
    B->>C: POST /addProject<br/>title, techStack, projectUrl, description
    C->>C: Spring MVC binds request params to new Project
    C->>R: findByEmail(principal.getName())
    R->>PG: SELECT users WHERE email = ?
    PG-->>R: User
    C->>C: project.setUser(user)
    C->>PR: save(project)
    PR->>PG: INSERT projects(... user_id ...)
    C-->>B: 302 /dashboard?projectAdded=true
    B->>C: GET /dashboard
    C-->>B: dashboard.html shows new project in user.projects
```

**Key details:**

- The dashboard form is hard-coded to `/addProject` (`dashboard.html:147`); its inputs have no `th:object`, so plain parameter names are bound by Spring MVC.
- `Project project` in `addProject(Project project, Principal principal)` is an implicit model attribute (`UserController.java:159`).
- The owner is **never** taken from the form; it is always the authenticated user found at line 161 and attached at line 163.
- `projectRepository.save()` (line 165) inserts into `projects` with `user_id`.
- The subsequent dashboard request re-loads the user; `user.projects` now includes the new row through the inverse `@OneToMany` mapping.
- Missing: edit, delete, image upload, validation errors, duplicate handling, and sorting.

## 10.7 Education creation (IMPLEMENTED)

```mermaid
sequenceDiagram
    participant B as Browser
    participant T as dashboard.html modal
    participant C as UserController.addEducation
    participant R as UserRepository
    participant ER as EducationRepository
    participant PG as PostgreSQL

    B->>T: Click "Add" on Education & Achievements
    T->>B: Bootstrap modal opens
    B->>C: POST /addEducation<br/>degree, institution, startYear, endYear
    C->>C: Spring MVC binds params to new Education
    C->>R: findByEmail(principal.getName())
    R->>PG: SELECT users WHERE email = ?
    PG-->>R: User
    C->>C: education.setUser(user)
    C->>ER: save(education)
    ER->>PG: INSERT education(... user_id ...)
    C-->>B: 302 /dashboard?educationAdded=true
    B->>C: GET /dashboard
    C-->>B: dashboard.html shows new record in user.educations
```

**Key details:** form at `dashboard.html:182-211`; handler at `UserController.java:172-183`; years are strings (`Education.java:20-21`); ownership is forced from `Principal`; redirect feedback is rendered at `dashboard.html:74-77`. No edit/delete exists.

## 10.8 Developer public profile (IMPLEMENTED, authentication required)

```mermaid
sequenceDiagram
    participant B as Browser
    participant F as Security filter chain
    participant C as UserController.viewDeveloperProfile
    participant R as UserRepository
    participant T as developer-profile.html

    B->>F: GET /developer/{id}
    alt unauthenticated
        F-->>B: 302 /login
    else authenticated
        F->>C: dispatch with id and Principal
        C->>R: findById(id)
        alt id not found
            R-->>C: Optional.empty
            C-->>B: 302 /
        else found
            R-->>C: User
            alt developer email == principal name
                C-->>B: 302 /dashboard
            else different user
                C->>T: model.addAttribute("dev", developer)
                T-->>B: HTML with dev profile, dev.projects, dev.educations
            end
        end
    end
```

**Details:**

- Invalid IDs are handled by redirect to `/` (`UserController.java:133-135`); there is no 404 page or error message.
- Viewing yourself redirects to `/dashboard` (lines 140-142).
- The template uses `dev.name`, `dev.headline`, `dev.bio`, `dev.githubLink` (`developer-profile.html:39-46`), iterates `dev.projects` (lines 55-62) and `dev.educations` (lines 70-74).
- The template has branches for anonymous visitors (`sessionUser == null`, line 27), but the route is protected, so authenticated users normally see "My Dashboard" (line 28).
- `developer-profile.html` contains duplicate closing `</body></html>` tags at lines 83-85; browsers tolerate this, but it is invalid markup.

---

# 11. THYMELEAF FRONTEND ARCHITECTURE

## 11.1 Template inventory and controller mapping

| Template | Controller method(s) that return it | Model attributes received | Forms | External JS |
|---|---|---|---|---|
| `index.html` | `index()` | `users`, optional global `sessionUser` | GET search form | Local Bootstrap bundle + inline scroll script |
| `login.html` | `login()` | None from controller; reads request params `error`, `logout`, `registered` | POST `/login` | CDN CSS only; no local JS |
| `register.html` | `register()`, `registerUser()` on duplicate | `user`, optional `error`, global `sessionUser` | POST `/register` | CDN CSS only; no local JS |
| `dashboard.html` | `dashboard()` | `user`, global `sessionUser`, optional query flags | POST `/addProject`, POST `/addEducation` | Local Bootstrap bundle |
| `edit-profile.html` | `editProfile()` | `user`, global `sessionUser` | POST `/updateProfile` | Local Bootstrap bundle |
| `developer-profile.html` | `viewDeveloperProfile()` | `dev`, global `sessionUser` | None | Local Bootstrap bundle |

Template resolver: Spring Boot defaults `classpath:/templates/` + `.html`, so returning `"index"` renders `src/main/resources/templates/index.html`. No custom template engine configuration exists.

## 11.2 `index.html` — homepage / developer discovery

- **Purpose:** landing page, marketing hero, search, developer grid, CTA and footer.
- **Layout:** dark sticky navbar → dark hero with stats and search card → three value cards → developer grid → CTA (only when `sessionUser == null`) → footer.
- **External assets:** Google Fonts (lines 14-16), Bootstrap 5.3.0 CDN CSS (18), Font Awesome 6.4.0 CDN (19), inline CSS design tokens (21-328), local Bootstrap JS (569), inline scroll listener (570-582).
- **Dynamic expressions:**

| Expression | Lines | Meaning |
|---|---|---|
| `th:if="${sessionUser == null}"` | 352, 509 | Show Sign in/Join buttons and CTA to anonymous visitors. |
| `th:if="${sessionUser != null}"` | 357 | Show logged-in dropdown. |
| `th:text="${#strings.substring(sessionUser.name,0,1)}"` / `${sessionUser.name}` | 359-360 | Avatar initial and display name. |
| `th:value="${param.search}"` | 402 | Preserve search text in the input. |
| `th:if="${param.search}"` / `${!param.search}` | 415, 456-461 | Switch headings between search results and featured developers. |
| `th:text="|${#lists.size(users)} developer(s) found|"` | 459 | Literal substitution with collection size. |
| `th:each="u, iStat : ${users}"` | 468 | Iterate developer cards; `iStat.index` selects avatar gradient. |
| `th:href="@{/developer/{id}(id=${u.id})}"` | 473, 480 | Link-safe URL with path variable. |
| `th:text="${u.name}"`, `${u.headline}`, `${u.bio}` | 480-483 | Developer card content. |
| `th:if="${not #strings.isEmpty(u.githubLink)}"`, `th:href="${u.githubLink}"` | 487 | Conditional external GitHub link. |
| `th:if="${#lists.isEmpty(users)}"` | 496 | Empty result state. |

- **Navigation:** `/`, `/login`, `/register`, `/dashboard`, `/edit-profile`, `/logout`; several Explore/Projects/Community and footer links are `href="#"` or `javascript:void(0)` with "coming soon" alerts (346-348, 527-552).
- **Responsive design:** Bootstrap grid (`col-xl-3 col-lg-4 col-md-6 col-12`), navbar collapse at line 339, custom media queries at 314-322, reduced-motion query at 324-327.

## 11.3 `login.html` — sign-in page

- **Purpose:** collect email/password for Spring Security form login.
- **Structure:** centered card, brand logo, three possible alert blocks, form, "create account" link.
- **Form:** `<form action="/login" method="post">` (line 45), inputs `name="username"` type email (48) and `name="password"` type password (55); both `required`.
- **Thymeleaf:** `th:if="${param.registered}"` (35), `th:if="${param.error}"` (38), `th:if="${param.logout}"` (41). Only `?error` is produced by current code.
- **Assets:** Bootstrap CDN CSS (6), Font Awesome CDN (7), Google Fonts (8), inline CSS (9-18). No local JS include; Bootstrap dropdowns/modals are not used here.
- **Model attributes:** none from `login()`; alert visibility relies solely on request parameters.

## 11.4 `register.html` — registration form

- **Purpose:** create a new developer profile.
- **Structure:** brand logo, card with error alert, six-field form, sign-in link.
- **Form:** `th:action="@{/register}" th:object="${user}" method="POST"` (line 36).
- **Fields via `th:field`:** `name` (40), `email` (44), `password` (48), `headline` (52), `githubLink` (56), `bio` textarea (60). `th:field` generates `name`, `id`, and `value` attributes from the `user` model attribute.
- **Dynamic expression:** `th:if="${error}"` and `<span th:text="${error}">` (32-34) display the duplicate-email message created in `UserController.java:79`.
- **Security fields:** no `role` input; the entity default applies unless a crafted request supplies it.
- **Assets:** Bootstrap CDN CSS, Font Awesome CDN, Google Fonts, inline CSS. No local JS.

## 11.5 `dashboard.html` — private profile dashboard

- **Purpose:** show the current user's profile, projects, education, and add forms.
- **Structure:** dark navbar → three success alerts → two-column layout (profile sidebar + projects/education cards) → two Bootstrap modals.
- **Dynamic expressions:**

| Expression | Lines | Meaning |
|---|---|---|
| `#strings.substring(user.name,0,1)`, `user.name` | 51-52, 85-86 | Avatar initial and name. |
| `param.updated`, `param.projectAdded`, `param.educationAdded` | 66, 70, 74 | Query-flag success alerts. |
| `user.headline`, `user.bio`, `user.githubLink` | 87-91 | Profile fields. |
| `not #strings.isEmpty(user.githubLink)` | 91 | Conditional GitHub button. |
| `#lists.isEmpty(user.projects)` / `th:each="project : ${user.projects}"` | 111, 113 | Empty state and project list. |
| `project.title`, `project.projectUrl`, `project.description`, `project.techStack` | 115-119 | Project fields. |
| `#lists.isEmpty(user.educations)` / `th:each="edu : ${user.educations}"` | 131, 133 | Empty state and education list. |
| `edu.startYear + ' - ' + edu.endYear` | 136 | Concatenated year display. |

- **Forms:** project modal posts `title`, `techStack`, `projectUrl`, `description` to `/addProject` (147-174); education modal posts `degree`, `institution`, `startYear`, `endYear` to `/addEducation` (182-211). Buttons with `data-bs-toggle="modal"` at lines 106 and 126 require Bootstrap JS (216).
- **Navigation:** `/`, `/edit-profile`, `/logout`.
- **Assets:** Bootstrap CDN CSS, Font Awesome CDN, Google Fonts, inline CSS, local Bootstrap JS.

## 11.6 `edit-profile.html` — settings page

- **Purpose:** update headline, GitHub URL, and bio.
- **Structure:** navbar with Cancel button and account dropdown → centered card with read-only identity block and form.
- **Dynamic expressions:** `sessionUser != null` for dropdown (36), `sessionUser.name` (38-39), `user.name` and `user.email` (60-63), `th:value="${user.headline}"` (73), `th:value="${user.githubLink}"` (79), `th:text="${user.bio}"` in textarea (86).
- **Form:** `action="/updateProfile" method="post"` (68) with `headline`, `githubLink`, `bio`; read-only badge at line 64.
- **Assets:** Bootstrap CDN CSS, Font Awesome CDN, Google Fonts, inline CSS, local Bootstrap JS (100).

## 11.7 `developer-profile.html` — public developer detail

- **Purpose:** display another developer's profile and portfolio.
- **Structure:** navbar → profile card → projects card → education card.
- **Dynamic expressions:** title `th:text="${dev.name + ' | Elite Coders'}"` (5), `dev.name/headline/bio/githubLink` (39-46), `sessionUser` conditional nav buttons (27-28), `dev.projects` empty check/iteration (53-61), `dev.educations` empty check/iteration (68-73).
- **Forms:** none. All navigation uses links (`/`, `/login`, `/dashboard`).
- **Assets:** same CDN set plus local Bootstrap JS (80). Invalid duplicate closing tags at 83-85.

## 11.8 Thymeleaf syntax used in this project

| Syntax | Example in repository | Explanation |
|---|---|---|
| `th:text="${...}"` | `th:text="${user.name}"` | Replaces element body with the evaluated expression. |
| `th:if="${...}"` | `th:if="${param.error}"` | Renders the element only when the condition is truthy. |
| `th:unless` | **Not present** | No template uses `th:unless`; inverse conditions are written explicitly (`sessionUser == null`). |
| `th:each` | `th:each="u, iStat : ${users}"` | Iterates a collection; `iStat` exposes iteration metadata such as `index`. |
| `th:href="@{...}"` | `@{/developer/{id}(id=${u.id})}` | Builds a context-relative URL with path-variable substitution. |
| `th:action="@{...}"` | `@{/register}` | Sets a context-relative form action. |
| `th:field="*{...}"` | `*{name}` inside `th:object="${user}"` | Binds an input to a property of the form-backing object. |
| `th:value="${...}"` | `${user.headline}` | Sets an input's `value` attribute. |
| `th:object="${...}"` | `th:object="${user}"` | Establishes the object used by `*{...}` selections. |
| `@{...}` | `@{/js/bootstrap.bundle.min.js}` | Link URL expression; adds context path when deployed under one. |
| `${...}` | `${users}` | Variable expression reading request/model/request-param scope. |
| `*{...}` | `*{email}` | Selection expression relative to `th:object`. |
| Literal substitution `|...|` | `|${#lists.size(users)} developer(s) found|` | Mixes literal text and expressions. |
| Utility objects | `#lists.isEmpty`, `#strings.isEmpty`, `#strings.substring` | Thymeleaf helper expressions used throughout. |
| Request params | `${param.search}`, `${param.updated}` | Reads query/form parameters as maps. |
| `th:classappend` | `th:classappend="|avatar-grad-${iStat.index % 6}|"` | Appends a computed CSS class. |
| `th:src="@{...}"` | local Bootstrap JS includes | Resolves static resource URL. |

## 11.9 Styling and assets summary

| Asset | Delivery | Used for |
|---|---|---|
| Bootstrap 5.3.0 CSS | CDN in all six templates | Grid, navbar, cards, buttons, forms, modals, alerts. |
| Bootstrap 5.3.0 JS bundle | Local `static/js/bootstrap.bundle.min.js` in index, dashboard, edit-profile, developer-profile | Dropdowns, modal toggling, alert dismiss. Not loaded in login/register (not needed). |
| Font Awesome 6.4.0 | CDN in all six templates | Icons (`fa-code`, `fa-github`, `fa-gear`, etc.). |
| Google Fonts | CDN in all six templates | Space Grotesk for headings/brand, Inter for body. |
| Custom CSS | Inline `<style>` blocks in every template | Colors, cards, hero, avatars, responsive tweaks. No `static/css` file exists. |
| Favicon | Inline SVG data URI in `index.html:12` | Laptop emoji icon; other templates have no favicon declaration. |

---

# 12. FRONTEND-BACKEND COMMUNICATION

## 12.1 Communication mechanisms actually used

| Mechanism | Example | Backend counterpart |
|---|---|---|
| GET link | `<a href="/dashboard">` | `@GetMapping("/dashboard")` |
| GET with query parameter | `<form action="/" method="get"><input name="search"></form>`; `href="/?search=Java"` | `@RequestParam(required=false) String search` |
| Path variable | `@{/developer/{id}(id=${u.id})}` | `@GetMapping("/developer/{id}")` + `@PathVariable Long id` |
| POST form | `<form action="/addProject" method="post">` | `@PostMapping("/addProject")` with implicit model attribute binding |
| Object-bound POST form | `th:object="${user}"` + `th:field="*{email}"` | `@ModelAttribute("user") User user` |
| Principal injection | No HTML field; derived from session | `Principal principal` in handlers → `principal.getName()` = email |
| Model → template | `model.addAttribute("users", users)` | `${users}` in Thymeleaf |
| Redirect feedback | `redirect:/dashboard?updated=true` | `${param.updated}` in template |

## 12.2 Model binding details

- `registerUser()` receives a fully bound `User` because of `@ModelAttribute("user")`. Spring MVC instantiates the entity, applies request parameters to matching JavaBean properties (Lombok setters), and makes the same object available under the model key `user`.
- `addProject(Project project, ...)` and `addEducation(Education education, ...)` omit `@ModelAttribute`; Spring MVC still treats non-simple types as model attributes by default.
- `update(String headline, String bio, String githubLink, ...)` uses simple type binding by parameter name.
- No `@InitBinder`, custom `Converter`, or `WebDataBinder` configuration exists.
- No JSON body binding (`@RequestBody`) exists.

## 12.3 Rendering and redirects

- A returned view name such as `"dashboard"` is resolved to a template and rendered with all model attributes in the same request.
- A string beginning with `redirect:` produces an HTTP 302 with a new URL; the browser then issues a fresh GET. Redirect attributes are **query parameters** (`?updated=true`, `?projectAdded=true`, `?educationAdded=true`), not flash attributes.
- The `sessionUser` attribute is added by the global `@ModelAttribute` on every controller handler, so it is available in every rendered template that checks it.

## 12.4 Why this is server-rendered MVC, not a SPA

- There is no frontend build tool (`package.json`, npm, Vite, Webpack) in the repository.
- JavaScript is limited to Bootstrap's bundle and a small scroll listener; no component framework, routing, or state management exists.
- All data comes from Thymeleaf expressions evaluated on the server; the browser receives complete HTML documents.
- The only "navigation" is full-page links and form submissions.
- **REST/JSON communication:** **NOT IMPLEMENTED**. No controller returns JSON and no browser script fetches JSON.

---

# 13. REDIS ARCHITECTURE

## 13.1 Current implementation (CONFIGURED ONLY)

| Item | Evidence | Actual effect |
|---|---|---|
| Dependency | `spring-boot-starter-data-redis` (`pom.xml:41-44`) | Puts Spring Data Redis and a Redis client on the classpath. |
| Cache type | `spring.cache.type=redis` (`application.properties:24`) | Declares Redis as the intended cache backend. |
| Connection | `spring.data.redis.host=localhost`, `port=6379` (`application.properties:25-26`) | Configures where a Redis client would connect. |
| Container | `redis-cache` service, `redis:7-alpine`, container `elite_redis`, port `6379:6379`, `restart: unless-stopped` (`docker-compose.yml:17-22`) | Provides a local Redis server. |
| Auto-configured beans | Spring Boot may create `RedisConnectionFactory`, `RedisTemplate`, and `StringRedisTemplate` beans from the starter/properties. | Beans can exist, but **no application class injects or calls them**. |
| Cache manager | No `@EnableCaching`, no `CacheManager` bean, no custom cache configuration class. | No cache interception is active. |
| Caching annotations | Grep of `src/main/java` finds no `@Cacheable`, `@CachePut`, or `@CacheEvict`. | No method results are cached. |
| Session storage | No `@EnableRedisHttpSession`, no `SessionRepository`, no `spring.session.store-type` property. | Sessions remain in the Servlet container's HTTP session. |
| Direct Redis usage | No `RedisTemplate`, `StringRedisTemplate`, repository, or Lettuce/Jedis import in application code. | No reads/writes to Redis occur. |

**Conclusion:** Redis is **CONFIGURED ONLY**. The dependency, properties, and Docker service describe an intended cache/session infrastructure, but no feature consumes it. The homepage query, user lookups, and dashboard rendering hit PostgreSQL on every request.

## 13.2 Missing implementation

To turn the configuration into a real feature, the following would be required (**NOT IMPLEMENTED** today):

| Feature | Missing pieces |
|---|---|
| Application caching | `@EnableCaching` on a configuration class; `@Cacheable` on suitable read methods (after introducing a service layer); a `RedisCacheManager` with TTL/serialization settings. |
| Cache eviction/invalidation | `@CachePut`/`@CacheEvict` on registration, profile update, project and education creation; explicit key design such as `users::email`. |
| Redis-backed sessions | `spring-session-data-redis` dependency plus `@EnableRedisHttpSession` or `spring.session.store-type=redis`; namespace and TTL configuration. |
| Session expiration | `spring.session.timeout` / Redis key TTL and cookie settings. |
| Redis failure handling | Timeouts, connection pooling, and a fallback strategy when Redis is unavailable. |
| Observability | Health indicator/actuator checks and logging around cache hits/misses. |

---

# 14. DOCKER AND CONTAINERIZATION ARCHITECTURE

## 14.1 `docker-compose.yml` service reference

| Service | Image | Container name | Ports | Environment | Volumes | Restart |
|---|---|---|---|---|---|---|
| `postgres-db` | `postgres:15-alpine` | `elite_postgres` | `5432:5432` | `POSTGRES_DB=elite_coders_db`, `POSTGRES_USER=elite_user`, `POSTGRES_PASSWORD=elite_password` | `postgres_data:/var/lib/postgresql/data` | `unless-stopped` |
| `redis-cache` | `redis:7-alpine` | `elite_redis` | `6379:6379` | none | none | `unless-stopped` |

Top-level named volume: `postgres_data` (`docker-compose.yml:24-25`). Compose format: `version: '3.8'` (line 1).

## 14.2 Docker infrastructure diagram (actual)

```mermaid
flowchart LR
    subgraph Host["Developer machine"]
        App["Spring Boot app :8080<br/>RUNS ON HOST, not in Docker"]
        Browser["Browser"]
    end

    subgraph Compose["docker-compose.yml"]
        PG["Container elite_postgres<br/>postgres:15-alpine :5432"]
        Vol[["Named volume postgres_data<br/>/var/lib/postgresql/data"]]
        Redis["Container elite_redis<br/>redis:7-alpine :6379"]
        Net["Default Compose network"]
    end

    Browser -->|HTTP| App
    App -->|"jdbc:postgresql://localhost:5432/elite_coders_db"| PG
    App -.->|"configured client only; unused"| Redis
    PG --- Vol
    PG --- Net
    Redis --- Net
```

## 14.3 What is and is not containerized

| Aspect | Status |
|---|---|
| PostgreSQL in Docker | **IMPLEMENTED** — `postgres-db` service. |
| Redis in Docker | **IMPLEMENTED** — `redis-cache` service. |
| Spring Boot application in Docker | **NOT IMPLEMENTED** — no `Dockerfile`, no `.dockerignore`, and no `app` service in Compose. |
| Application image build | **NOT IMPLEMENTED** — no build config for a jar image. |
| Inter-container networking for the app | **NOT APPLICABLE** — app runs on the host; host port mappings are used. |
| Volume persistence | **IMPLEMENTED** for PostgreSQL only; Redis has no volume. |
| Environment-variable override of DB credentials | **NOT IMPLEMENTED** — values are literal in both Compose and properties. |
| Health checks | **NOT IMPLEMENTED** — no `healthcheck` blocks. |

## 14.4 Application connection mapping

`application.properties:10-13` points to `localhost:5432`, which reaches the published `5432:5432` port of `elite_postgres`. `application.properties:25-26` points to `localhost:6379`, which reaches `elite_redis`. If the application were later moved into Compose, those `localhost` values would need to become service names such as `postgres-db` and `redis-cache`.

## 14.5 Verified local startup commands

These commands are derived directly from the repository files. They were **not executed** as part of this documentation task, so success depends on the local environment.

```bash
# Start both infrastructure containers (from the project root)
docker compose up -d

# Inspect status
docker compose ps

# Follow logs
docker compose logs -f postgres-db
docker compose logs -f redis-cache

# Run the app on the host (POSIX / Windows respectively)
./mvnw spring-boot:run
mvnw.cmd spring-boot:run

# Stop containers, keeping the PostgreSQL volume
docker compose down

# Stop and delete the named volume (destructive: removes database data)
docker compose down -v
```

---

# 15. CONFIGURATION REFERENCE

## 15.1 `application.properties` (verified line by line)

| Lines | Property | Configured value | Purpose / effect | Related component | Security note |
|---|---|---|---|---|---|
| 1-2 | `spring.application.name` | `elite-coders` | Logical application name for logging/actuator identity. | Boot context | None. |
| 4-5 | `server.port` | `8080` | Embedded Tomcat listens on port 8080. | Tomcat | None. |
| 7-9 | comments | — | Section header for DB config. | — | — |
| 10 | `spring.datasource.url` | `jdbc:postgresql://localhost:5432/elite_coders_db` | JDBC endpoint and database name. | HikariCP / Hibernate | Hardcoded host/database. |
| 11 | `spring.datasource.username` | `elite_user` | DB login. | Datasource | Hardcoded credential. |
| 12 | `spring.datasource.password` | `elite_password` | DB password. | Datasource | **Hardcoded secret**; should be externalized. |
| 13 | `spring.datasource.driver-class-name` | `org.postgresql.Driver` | Explicit JDBC driver class. | Datasource | None. |
| 15-19 | Hibernate comment + settings | — | ORM behavior. | Hibernate/JPA | — |
| 16 | `spring.jpa.properties.hibernate.dialect` | `org.hibernate.dialect.PostgreSQLDialect` | Forces PostgreSQL dialect. | Hibernate | None. |
| 17 | `spring.jpa.hibernate.ddl-auto` | `update` | Creates/alters schema at startup. | Hibernate | Can unintentionally change production schema; migrations recommended. |
| 18 | `spring.jpa.show-sql` | `true` | Logs SQL; useful for development. | Hibernate | Avoid in production if SQL reveals sensitive values. |
| 19 | `spring.jpa.properties.hibernate.format_sql` | `true` | Pretty-prints SQL logs. | Hibernate | Same caution as above. |
| 21-23 | Redis comment | — | Section header. | — | — |
| 24 | `spring.cache.type` | `redis` | Intended cache backend. | Spring Cache auto-config | Inactive without `@EnableCaching`. |
| 25 | `spring.data.redis.host` | `localhost` | Redis host. | Redis client | Hardcoded host. |
| 26 | `spring.data.redis.port` | `6379` | Redis port. | Redis client | No authentication configured. |

## 15.2 `pom.xml`

| Element | Lines | Configuration meaning |
|---|---|---|
| Parent `spring-boot-starter-parent:4.0.4` | 5-10 | Supplies dependency versions and plugin defaults. |
| Coordinates `com.elite:elite-coders:0.0.1-SNAPSHOT` | 11-15 | Artifact identity and description. |
| `<java.version>25</java.version>` | 16-18 | Java language/runtime level. |
| Eight dependencies | 20-72 | See [2.2](#22-purpose-of-every-dependency-in-pomxml). |
| Lombok annotation processor path | 76-87 | Enables `@Data` code generation. |
| Spring Boot plugin with Lombok exclusion | 88-100 | Builds executable jar without Lombok at runtime. |

## 15.3 Maven wrapper configuration

| File | Content | Meaning |
|---|---|---|
| `.mvn/wrapper/maven-wrapper.properties` | `wrapperVersion=3.3.4`, `distributionType=only-script`, `distributionUrl=...apache-maven-3.9.14-bin.zip` | Uses script-only wrapper; downloads Maven 3.9.14. |
| `mvnw` | POSIX shell wrapper (header lines 1-25) | Unix/macOS entry point; LF line endings via `.gitattributes`. |
| `mvnw.cmd` | Windows batch wrapper | Windows entry point; CRLF line endings via `.gitattributes`. |
| `.gitattributes` | `/mvnw text eol=lf`, `*.cmd text eol=crlf` | Prevents line-ending breakage. |
| `.gitignore` | `HELP.md`, `target/`, wrapper jar, IDE files | Keeps generated/IDE content out of version control. |

## 15.4 Docker Compose configuration

See [14.1](#141-docker-composeyml-service-reference). Notable configuration choices: fixed published host ports, literal credentials, named PostgreSQL volume, no networks block (default network is used), no health checks, no application service.

## 15.5 Environment-specific configuration

**NOT IMPLEMENTED.** There is only one `application.properties`, no `application-dev.properties`, `application-prod.properties`, Spring profile blocks, or external config server. No `.env` file exists in the repository.

## 15.6 Values that should be externalized

| Value | Current location | Suggested approach |
|---|---|---|
| DB username/password | `application.properties:11-12`, `docker-compose.yml:9-10` | Environment variables such as `${DB_USER}` / `${DB_PASSWORD}` with local defaults outside source control. |
| DB host/port/name | `application.properties:10` | Profile-specific properties; service names when containerized. |
| Redis host/port | `application.properties:25-26` | Env vars/profile properties. |
| `ddl-auto` | `application.properties:17` | `validate` in production with a migration tool. |
| `show-sql` / `format_sql` | `application.properties:18-19` | Disable or restrict in production. |
| Server port | `application.properties:5` | `${SERVER_PORT:8080}` if deployments need overrides. |

---

# 16. ERROR HANDLING AND VALIDATION

## 16.1 Existing error handling

| Situation | Handling in code | Result |
|---|---|---|
| Duplicate email | `existsByEmail` check in `UserController.registerUser` (line 78) | Adds model attribute `error` and returns `register.html`; template shows the message (lines 32-34). |
| Invalid developer ID | `Optional.isEmpty()` check (lines 133-135) | Redirect to `/`; no message. |
| Viewing own public profile | Email comparison (lines 140-142) | Redirect to `/dashboard`. |
| Failed login | Spring Security default failure handling | Redirect to `/login?error`; `login.html:38-40` shows "Invalid email or password." |
| Logout | `logoutSuccessUrl("/")` (`SecurityConfig.java:35`) | Redirect to homepage. |
| Success feedback | Query flags from redirect URLs | Alerts in `dashboard.html:66-77`. |
| Unauthenticated protected route | `anyRequest().authenticated()` | Security filter redirects to `/login`. |
| Other exceptions | No project handler | Spring Boot default error handling (`/error`). |

## 16.2 Validation behavior

- **Client-side only:** HTML `required`, `type="email"`, `type="url"`, and placeholder hints (`register.html`, `login.html`, `edit-profile.html`, `dashboard.html`).
- **No server-side validation annotations:** no `@Valid`, `@NotBlank`, `@Email`, `@Size`, or custom validators in `src/main/java`.
- **Database constraints:** not-null on `email`, `role`, `title`, `degree`, and `user_id`; unique on `email`. A blank string satisfies `nullable=false`, so empty strings can be persisted unless the client prevents them.
- **No exception translation:** a `DataIntegrityViolationException` (for example, a race-condition duplicate email or missing required field from a crafted client) is not caught; it propagates to the default error handling.
- **No `@ControllerAdvice` / `@ExceptionHandler` / custom error templates** exist.

## 16.3 Feedback-parameter inconsistencies

| Parameter | Produced by | Consumed by | Status |
|---|---|---|---|
| `?error` | Spring Security login failure | `login.html:38` | Wired. |
| `?updated` | `update()` redirect | `dashboard.html:66` | Wired. |
| `?projectAdded` | `addProject()` redirect | `dashboard.html:70` | Wired. |
| `?educationAdded` | `addEducation()` redirect | `dashboard.html:74` | Wired. |
| `?registered` | **Nothing** | `login.html:35` | Dead branch. |
| `?logout` | **Nothing** (logout goes to `/`) | `login.html:41` | Dead branch. |

## 16.4 Confirmed gaps versus recommended improvements

| Gap | Current behavior | Recommendation |
|---|---|---|
| Missing server validation | Malformed emails/URLs accepted by handlers. | Add Bean Validation annotations to entities or dedicated form DTOs and `@Valid` in controllers. |
| Duplicate-email race | Check-then-save is not atomic; unique constraint exception unhandled. | Catch `DataIntegrityViolationException` or use a transaction plus constraint-aware handling. |
| Invalid ID feedback | Silent redirect. | Return 404 view or flash an error message. |
| Generic 500s | Default error page. | Add `@ControllerAdvice` with user-friendly error views and logging. |
| False success flags | Redirects emit success even if `principal == null` or user not found. | Only set success flags after verified persistence. |
| No password policy | Any non-empty password accepted from non-browser clients. | Enforce minimum complexity server-side. |

---

# 17. TESTING ARCHITECTURE

## 17.1 Actual test setup

| Item | Detail |
|---|---|
| Test dependency | `spring-boot-starter-test` (`pom.xml:60-64`, test scope) brings JUnit Jupiter, Spring Boot Test, Mockito, AssertJ, Hamcrest, JSON tooling, etc. |
| Test source directory | `src/test/java/com/elite/` |
| Test class | `EliteProgrammersApplicationTests` (`src/test/java/com/elite/EliteProgrammersApplicationTests.java`). |
| Annotations | `@SpringBootTest` (line 6), `@Test` (line 9). |
| Test method | `contextLoads()` (lines 10-11) — empty; verifies the application context can be created. |

## 17.2 What the existing test validates

- Spring can build the application context with the current classpath and configuration.
- By extension, bean wiring (controller, repositories, security beans) and datasource/JPA initialization succeed **if infrastructure is available**.

## 17.3 What it does not validate

- Any controller method or route.
- Registration, duplicate email, password encoding, auto-login.
- Login failure/success or logout.
- `SecurityConfig` rules or role behavior.
- Profile update, project creation, education creation.
- Search semantics, developer profile redirects.
- Repository derived queries.
- Thymeleaf template rendering.
- Error handling and validation.

## 17.4 Coverage limitations

`@SpringBootTest` starts the full application and expects a PostgreSQL database at `localhost:5432`; there is no H2 test profile, no `@MockBean` for repositories, and no Testcontainers configuration. Therefore running the test requires Docker Compose (or another PostgreSQL instance) to be started first. No test was executed during this documentation task; **no claim of passing tests is made**.

## 17.5 Recommended future tests (NOT IMPLEMENTED)

| Area | Suggested test | Why |
|---|---|---|
| Registration | `@WebMvcTest(UserController)` with mocked repository; verify duplicate path renders `error` and success path calls `encode` + `save`. | Protects core signup flow without DB. |
| Duplicate email | Repository integration test against PostgreSQL/Testcontainers for unique constraint. | Verifies DB-level guarantee. |
| Password encoding | Assert stored password differs from raw and `PasswordEncoder.matches(raw, hash)` is true. | Prevents plaintext regressions. |
| Login | Spring Security integration test (`MockMvc` with form login) for valid/invalid credentials. | Verifies filter chain and `UserDetailsService`. |
| Security restrictions | Parameterized tests for public routes and redirect-to-login for protected routes. | Prevents accidental exposure. |
| Profile updates | POST `/updateProfile` with mocked principal; verify only three fields change. | Guards against mass assignment. |
| Project creation | POST `/addProject`; assert saved project's user matches principal and redirect flag. | Verifies ownership logic. |
| Education creation | Same for `/addEducation`. | Verifies ownership logic. |
| Developer profile | Missing ID → `/`, self → `/dashboard`, other → view with `dev`. | Covers branch behavior. |
| Repository behavior | `@DataJpaTest` for `findByEmail`, `existsByEmail`, search query semantics. | Catches derived-query mistakes. |
| Database integration | Testcontainers PostgreSQL with `ddl-auto` validation. | Confirms schema mapping. |
| Templates | Thymeleaf render tests for key expressions/empty states. | Catches template typos early. |

---

# 18. CURRENT FEATURE IMPLEMENTATION MATRIX

| Feature | Status | Relevant files | What's implemented | What's missing |
|---|---|---|---|---|
| User registration | **IMPLEMENTED** | `UserController.java:69-93`, `register.html`, `UserRepository.java` | Form, duplicate check, BCrypt, save, redirect. | Real server-side validation; atomic duplicate handling; role protection. |
| Auto-login after registration | **PARTIALLY IMPLEMENTED** | `UserController.java:87-90` | Sets `SecurityContext` manually. | Explicit session persistence; runtime verification of redirect behavior. |
| Login/logout | **IMPLEMENTED** | `SecurityConfig.java:28-39`, `CustomUserDetailsService.java`, `login.html` | Form login, custom page, success/failure redirects, session invalidation, cookie deletion. | `?logout` success alert is unreachable with current redirect; no remember-me. |
| Developer discovery | **IMPLEMENTED** | `UserController.index`, `index.html` | All-user feed, cards, GitHub links, own-user exclusion. | Pagination/sorting; skill-based search; public access to detail pages. |
| Search | **PARTIALLY IMPLEMENTED** | `UserRepository:16`, `UserController:47-48`, `index.html:398-417` | Name/headline case-insensitive containment. | Skills search promised by UI; error handling for blank query; SQL-side current-user exclusion. |
| Developer profiles | **PARTIALLY IMPLEMENTED** | `viewDeveloperProfile`, `developer-profile.html` | Detail view, invalid/self redirects, projects/education display. | Route requires login despite "public" intent; no 404 feedback; invalid HTML closing tags. |
| Profile editing | **IMPLEMENTED** | `UserController.update`, `edit-profile.html` | Headline, bio, GitHub URL update and success flag. | Name/email/password edits; validation; failure feedback. |
| Project creation | **IMPLEMENTED** | `UserController.addProject`, `dashboard.html`, `Project.java` | Modal form, binding, ownership, save, success flag. | Edit/delete/list endpoints; validation; image/media. |
| Project listing | **IMPLEMENTED** | `dashboard.html:111-120`, `developer-profile.html:53-62` | Renders `user.projects` / `dev.projects`. | Standalone project page; sorting; pagination. |
| Education creation | **IMPLEMENTED** | `UserController.addEducation`, `dashboard.html`, `Education.java` | Modal form, binding, ownership, save, success flag. | Edit/delete; numeric/date validation. |
| Education listing | **IMPLEMENTED** | `dashboard.html:131-137`, `developer-profile.html:68-74` | Renders `user.educations` / `dev.educations`. | Standalone page; ordering. |
| Blogs | **NOT IMPLEMENTED** | Footer placeholder `index.html:544` | Link only. | Entity, repository, controller, templates, workflows. |
| Discussions | **NOT IMPLEMENTED** | Navbar alert `index.html:348`, footer `Forums` link | Placeholder only. | Forum modules. |
| Comments | **NOT IMPLEMENTED** | No files | Nothing. | Comment entity and moderation. |
| Resource sharing | **NOT IMPLEMENTED** | No files | Nothing. | Uploads, storage, metadata, permissions. |
| AI bio generation | **NOT IMPLEMENTED** | No files | Nothing. | AI client, prompts, quota, moderation. |
| Redis caching | **CONFIGURED ONLY** | `pom.xml:41-44`, `application.properties:24-26`, `docker-compose.yml:17-22` | Dependency/properties/container. | Application code such as `@EnableCaching`, cache annotations, cache keys/TTL, and invalidation. |
| Redis sessions | **NOT IMPLEMENTED** | Only Redis client config exists | HTTP session is framework default. | Spring Session Redis dependency/config. |
| Admin authorization | **PARTIALLY IMPLEMENTED** | `Role.java`, `CustomUserDetails:20-23`, `SecurityConfig:24-27` | Role enum and `ROLE_ADMIN` authority string. | Any admin-only route/rule/dashboard; protection against role mass-binding. |
| Dockerized application | **PARTIALLY IMPLEMENTED** | `docker-compose.yml` | PostgreSQL and Redis containers. | Dockerfile, app service, production networking/env config. |
| Automated testing | **PARTIALLY IMPLEMENTED** | `EliteProgrammersApplicationTests.java` | One context smoke test. | Controller/security/repository/template tests; CI pipeline. |
| REST/JSON APIs | **NOT IMPLEMENTED** | No `@RestController` | None. | API design, DTOs, versioning, docs. |
| CSRF protection | **NOT IMPLEMENTED (disabled)** | `SecurityConfig.java:23` | Explicitly turned off. | Tokens in forms or SPA-aware configuration. |
| Database migrations | **NOT IMPLEMENTED** | `application.properties:17` | Hibernate `ddl-auto=update`. | Flyway/Liquibase scripts and versioning. |
| Global exception handling | **NOT IMPLEMENTED** | No advice classes | Default Spring error page. | `@ControllerAdvice`, custom error views. |

# 19. KNOWN LIMITATIONS AND TECHNICAL DEBT

## 19.1 Missing service layer (CONFIRMED)

- **Current situation:** all orchestration and business logic is in `UserController.java` (184 lines).
- **Why it matters:** rules such as "duplicate email", "associate project with principal", and "build feedback redirects" cannot be reused or unit-tested without MVC plumbing.
- **Consequences:** controller growth, duplicated `findByEmail()` calls, no explicit transaction boundaries around related operations.
- **Recommended improvement:** add `com.elite.service.UserService`, `ProjectService`, `EducationService`, and have controllers delegate to them + DTOs.
- **Files:** `controller/UserController.java`.

## 19.2 Business logic in controller (CONFIRMED)

- **Current situation:** `registerUser()` encodes and authenticates; `index()` filters collections in Java; `addProject()`/`addEducation()` construct ownership.
- **Why it matters:** presentation and domain rules are coupled.
- **Consequences:** harder to test and to change independently of HTTP.
- **Recommendation:** move rules to services; keep controllers thin.
- **Files:** `UserController.java:43-183`.

## 19.3 Incomplete CRUD (CONFIRMED)

- **Current situation:** creation and listing exist for projects/education; no update/delete handlers and no repository delete calls.
- **Why it matters:** users cannot correct mistakes, and declared cascade/orphan-removal behavior is never exercised.
- **Consequences:** data quality issues; dead mapping configuration.
- **Recommendation:** add owner-checked edit/delete routes or remove cascade declarations until used.
- **Files:** `UserController.java`, `ProjectRepository.java`, `EducationRepository.java`, `User.java:37-42`.

## 19.4 CSRF disabled (CONFIRMED)

- **Current situation:** `.csrf(csrf -> csrf.disable())` (`SecurityConfig.java:23`).
- **Why it matters:** all authenticated POST endpoints are reachable from a malicious cross-site form.
- **Consequences:** forced profile updates, project/education creation, or registration actions.
- **Recommendation:** re-enable CSRF and add a CSRF field to forms (Thymeleaf with Spring Security integrates this automatically), or explicitly design a token-based strategy.
- **Files:** `SecurityConfig.java`, all form templates.

## 19.5 Validation gap (CONFIRMED)

- **Current situation:** browser-only validation; no Bean Validation in Java.
- **Why it matters:** clients can post blank names, malformed emails/URLs, or huge payloads.
- **Consequences:** dirty data; not-null constraints can still be bypassed with empty strings; raw exceptions.
- **Recommendation:** DTOs with `@NotBlank`, `@Email`, `@Size`, `@URL`, plus `@Valid` and error rendering.
- **Files:** `UserController.java`, `model/*.java`, form templates.

## 19.6 Authorization gap (CONFIRMED)

- **Current situation:** only permitAll versus authenticated; `ADMIN` has no extra permission.
- **Why it matters:** role enum suggests an admin area that does not exist.
- **Consequences:** misleading security model; future admin features could be exposed by accident.
- **Recommendation:** add explicit matchers such as `/admin/**` with `hasRole("ADMIN")` only when an admin area is implemented.
- **Files:** `SecurityConfig.java:24-27`, `Role.java`, `CustomUserDetails.java:20-23`.

## 19.7 Security and mass binding (CONFIRMED from source)

- **Current situation:** `registerUser(@ModelAttribute("user") User user, ...)` binds every submitted parameter to entity properties (`UserController.java:77`). `User` has a `role` property with a Lombok setter.
- **Why it matters:** a crafted POST that includes `role=ADMIN` can be converted to `Role.ADMIN` and persisted. Today this grants nothing because no role rules exist, but it corrupts the role model and becomes a privilege-escalation bug as soon as admin rules are added.
- **Consequences:** self-assigned admin accounts.
- **Recommendation:** never bind `id` or `role` from forms; use a `RegistrationRequest` DTO with only the six intended fields and set `role = USER` server-side.
- **Files:** `UserController.java:76-93`, `model/User.java:31-34`.

## 19.8 Hardcoded configuration and secrets (CONFIRMED)

- **Current situation:** DB credentials in `application.properties:11-12` and `docker-compose.yml:9-10`; Redis host in properties.
- **Why it matters:** credentials are in source control; environments cannot differ.
- **Consequences:** insecure deployment, configuration drift.
- **Recommendation:** environment variables/profile files and a secret store for non-local deployments.
- **Files:** `application.properties`, `docker-compose.yml`.

## 19.9 Schema migration strategy (CONFIRMED)

- **Current situation:** `ddl-auto=update`; no Flyway/Liquibase files.
- **Why it matters:** schema changes are implicit and unreviewable; production DB may drift from entities.
- **Consequences:** accidental column changes, no rollback path.
- **Recommendation:** versioned migrations with `validate` in production.
- **Files:** `application.properties:17`, `pom.xml`, `model/*.java`.

## 19.10 Redis integration gap (CONFIRMED)

- **Current situation:** dependency/properties/container only; no caching or session code.
- **Why it matters:** extra infrastructure with zero application benefit; can mislead operators into assuming caching exists.
- **Consequences:** repeated DB queries; false operational assumptions.
- **Recommendation:** either implement caching/sessions properly or remove unused configuration.
- **Files:** `pom.xml`, `application.properties`, `docker-compose.yml`.

## 19.11 Docker deployment gap (CONFIRMED)

- **Current situation:** application runs on host; Compose only manages infrastructure.
- **Why it matters:** "Dockerized application" would be inaccurate.
- **Consequences:** environment inconsistency between developers and deployment.
- **Recommendation:** add a multi-stage Dockerfile and an app service with service-name DNS and env overrides.
- **Files:** `docker-compose.yml` (no Dockerfile exists).

## 19.12 Testing gap (CONFIRMED)

- **Current situation:** one empty `@SpringBootTest`.
- **Why it matters:** no behavioral regression protection.
- **Consequences:** refactors can break registration/security silently.
- **Recommendation:** tests listed in [17.5](#175-recommended-future-tests-not-implemented), plus CI.
- **Files:** `src/test/java/`.

## 19.13 Error-handling gap (CONFIRMED)

- **Current situation:** only duplicate-email and redirect-flag handling; no advice or custom error pages.
- **Why it matters:** failures surface as generic 500s or silent redirects.
- **Consequences:** poor UX and harder debugging.
- **Recommendation:** `@ControllerAdvice`, field errors, flash messages, logging correlation IDs.
- **Files:** `UserController.java`, no `advice` package.

## 19.14 Fetching and performance (CONFIRMED / ARCHITECTURAL CONSIDERATION)

- **Current situation:** `findAll()` for the homepage, Java-side filtering, lazy collections rendered in views, two user lookups per authenticated request, no pagination.
- **Why it matters:** cost grows with user/project counts; N+1 queries are possible while rendering collections.
- **Consequences:** slow pages at scale.
- **Recommendation:** paginate/search in SQL, fetch joins or DTO projections for views, cache carefully once Redis is real.
- **Files:** `UserController.java:43-62,149-155`, `dashboard.html`, `developer-profile.html`.

## 19.15 Template organization (CONFIRMED)

- **Current situation:** each template repeats full `<head>`, CSS, navbar and footer markup; no fragments/layout; `developer-profile.html` has duplicate closing tags.
- **Why it matters:** styling changes must be repeated in six files.
- **Consequences:** inconsistency and markup errors.
- **Recommendation:** create `fragments/head.html`, `fragments/navbar.html`, `fragments/footer.html` and use `th:replace`/`th:insert`; fix duplicate tags.
- **Files:** all templates in `src/main/resources/templates/`.

## 19.16 Auto-login persistence risk (CONFIRMED code pattern; runtime behavior NOT VERIFIED)

- **Current situation:** `SecurityContextHolder.getContext().setAuthentication(...)` in a controller without explicit `SecurityContextRepository.saveContext(...)`.
- **Why it matters:** Spring Security's context is request-scoped unless persisted.
- **Consequences:** the dashboard redirect after registration may bounce to `/login`.
- **Recommendation:** use `AuthenticationManager` + successful login flow, or explicitly save the context to the repository; add an integration test.
- **Files:** `UserController.java:86-92`.

## 19.17 Misleading UI placeholders (CONFIRMED)

- **Current situation:** Explore/Projects/Community alerts, dead footer links, unreachable `?registered`/`?logout` alerts, and "public" profile template with anonymous branch behind an authenticated route.
- **Why it matters:** users may expect features that do not exist.
- **Recommendation:** remove or clearly label placeholders; align template branches with security rules.
- **Files:** `index.html:346-348,527-552`, `login.html:35,41`, `developer-profile.html:27-28`.

---

# 20. PLANNED FUTURE ARCHITECTURE

> All content in this section is **PROPOSED / NOT IMPLEMENTED**. No classes, tables, routes, or templates described below exist in the repository. These are design directions derived from UI placeholders and current gaps, not descriptions of the current system.

## 20.1 Proposed architecture diagram (PROPOSED / NOT IMPLEMENTED)

```mermaid
flowchart TB
    subgraph Proposed["Proposed layered architecture — NOT IMPLEMENTED"]
        Browser2["Browser / future SPA or MVC pages"]
        Security2["Security: permit public routes,<br/>+ enforce ROLE_ADMIN"]
        Controller2["Controllers<br/>Auth, Developer, Project,<br/>Blog, Discussion, Admin"]
        DTO2["Request/Response DTOs + validation"]
        Service2["Service layer<br/>UserService, BlogService,<br/>DiscussionService, AIService, CacheService"]
        Repo2["Repositories + Spring Data JPA"]
        Entities2["Entities: User, Profile, Project,<br/>Education, BlogPost, Comment,<br/>Discussion, Thread, Resource"]
        Cache2["Redis cache (real @Cacheable + eviction)"]
        Session2["Redis-backed HTTP sessions"]
        AI2["AI bio generator client"]
    end
    PG2[("PostgreSQL")]
    Browser2 --> Security2 --> Controller2 --> DTO2 --> Service2 --> Repo2 --> Entities2 --> PG2
    Service2 --> Cache2
    Service2 --> Session2
    Service2 --> AI2
    Controller2 -->|"Thymeleaf or JSON"| Browser2
```

## 20.2 Blog system (PROPOSED / NOT IMPLEMENTED)

- **Purpose:** let developers publish articles (footer already has a dead "Blog" link).
- **Proposed entities:** `BlogPost` (id, title, slug, body, author → `User`, createdAt, publishedAt, status) and optional `Tag`.
- **Proposed repositories:** `BlogPostRepository` with `findBySlug`, `findByAuthor`.
- **Proposed services/controllers:** `BlogService`, `BlogController` with `/blog`, `/blog/{slug}`, `/blog/new`, `/blog/edit/{id}`.
- **Proposed templates:** `blog/list.html`, `blog/detail.html`, `blog/editor.html`.
- **Relationships:** `User 1 — N BlogPost`; `BlogPost 1 — N Comment`.
- **Workflow:** author submits editor form → DTO validation → service sets author from `Principal` → save → redirect to slug page.
- **Dependencies:** existing Web/JPA/Thymeleaf; no new dependency strictly required.

## 20.3 Discussion forum (PROPOSED / NOT IMPLEMENTED)

- **Purpose:** community threads (navbar "Community forums are coming soon!" alert).
- **Proposed entities:** `DiscussionThread`, `ForumPost`.
- **Proposed repositories:** `DiscussionThreadRepository`, `ForumPostRepository`.
- **Proposed services/controllers:** `DiscussionService`, `DiscussionController` (`/discussions`, `/discussions/{id}`, POST `/discussions/{id}/reply`).
- **Proposed templates:** `discussions/list.html`, `discussions/thread.html`.
- **Relationships:** `User 1 — N DiscussionThread`; `Thread 1 — N ForumPost`; `User 1 — N ForumPost`.
- **Workflow:** create thread → reply posts → list ordered by latest activity.

## 20.4 Comments and replies (PROPOSED / NOT IMPLEMENTED)

- **Purpose:** comments on blog posts, projects, or threads.
- **Proposed entities:** `Comment` with `parentComment` self-reference for replies.
- **Proposed repositories:** `CommentRepository.findByTargetTypeAndTargetId`.
- **Proposed services/controllers:** `CommentService`, POST `/comments` and `/comments/{id}/reply`.
- **Proposed templates:** shared `fragments/comments.html`.
- **Relationships:** `User 1 — N Comment`; `Comment 1 — N Comment` (self-referential).
- **Workflow:** authenticated POST → validate text → associate author from `Principal` → save → redirect back to target.

## 20.5 Developer resource sharing (PROPOSED / NOT IMPLEMENTED)

- **Purpose:** share articles, tools, and repositories.
- **Proposed entities:** `Resource` (title, URL, description, type, contributor).
- **Proposed repositories/services/controllers/templates:** `ResourceRepository`, `ResourceService`, `ResourceController` (`/resources`), `resources/list.html`.
- **Relationships:** `User 1 — N Resource`.
- **Workflow:** submit URL → validate → save with contributor → moderated listing.
- **Dependencies:** optional file storage if uploads are added (not currently present).

## 20.6 AI-powered bio generation (PROPOSED / NOT IMPLEMENTED)

- **Purpose:** suggest a professional headline/bio from profile data.
- **Proposed components:** `AiBioService` calling an external model API, a DTO for prompt/response, POST `/profile/generate-bio`, and a button in `edit-profile.html`.
- **Proposed safeguards:** explicit user consent, prompt limits, output moderation, rate limiting, no secrets in client.
- **Relationships:** no new core entity required; operates on `User.headline` / `User.bio`.
- **Dependencies:** new HTTP client or SDK; API key via environment variable.
- **Status:** **NOT IMPLEMENTED** — no client, controller, or UI button exists.

## 20.7 Redis caching and Redis-backed sessions (PROPOSED / NOT IMPLEMENTED)

- **Purpose:** reduce repeated PostgreSQL lookups and make sessions shareable across instances.
- **Proposed changes:** `@EnableCaching`, DTO/service methods annotated `@Cacheable`, `@CacheEvict` on writes, `RedisCacheManager` with TTLs, `spring-session-data-redis` + `@EnableRedisHttpSession`.
- **Keys:** `developer:{id}`, `user:email:{email}`, `developer-search:{normalizedQuery}`.
- **Invalidation:** evict on registration/update/project/education creation.
- **Failure handling:** timeouts and graceful degradation to database.

## 20.8 Admin dashboard and role-based access (PROPOSED / NOT IMPLEMENTED)

- **Purpose:** moderate users/content using `Role.ADMIN`.
- **Proposed changes:** `/admin/**` matcher with `hasRole("ADMIN")`, `AdminController`, `admin/dashboard.html`, user list and moderation actions; strict DTOs to prevent role self-assignment.
- **Relationships:** reuses existing `User`; optional `moderation` audit entity.
- **Workflow:** admin login → `/admin` → list users → disable/role-change via explicit endpoint.

## 20.9 Complete Docker deployment (PROPOSED / NOT IMPLEMENTED)

- **Purpose:** run database, Redis, and application together.
- **Proposed changes:** multi-stage `Dockerfile` (build with Maven wrapper, run jar on a slim JRE image), `.dockerignore`, `app` service in Compose, health checks, env-based datasource/Redis URLs, named volumes.
- **Current state:** only `postgres-db` and `redis-cache` services exist ([14](#14-docker-and-containerization-architecture)).

## 20.10 Improved testing (PROPOSED / NOT IMPLEMENTED)

- Add unit, `@WebMvcTest`, `@DataJpaTest`, Spring Security integration, Thymeleaf render, and Testcontainers tests; wire into CI. See [17.5](#175-recommended-future-tests-not-implemented).

---

# 21. API, CLASS AND FILE CROSS-REFERENCE INDEX

## 21.1 Route index

| URL | Method | Handler / owner | File |
|---|---|---|---|
| `/` | GET | `UserController.index` | `src/main/java/com/elite/controller/UserController.java:43` |
| `/?search=...` | GET | `UserController.index` (`@RequestParam`) | same, line 44 |
| `/login` | GET | `UserController.login` | same, line 64 |
| `/login` | POST | Spring Security form-login filter | `src/main/java/com/elite/config/SecurityConfig.java:28` |
| `/register` | GET | `UserController.register` | `UserController.java:69` |
| `/register` | POST | `UserController.registerUser` | `UserController.java:76` |
| `/dashboard` | GET | `UserController.dashboard` | `UserController.java:95` |
| `/edit-profile` | GET | `UserController.editProfile` | `UserController.java:104` |
| `/updateProfile` | POST | `UserController.update` | `UserController.java:113` |
| `/developer/{id}` | GET | `UserController.viewDeveloperProfile` | `UserController.java:127` |
| `/addProject` | POST | `UserController.addProject` | `UserController.java:158` |
| `/addEducation` | POST | `UserController.addEducation` | `UserController.java:172` |
| `/logout` | GET/POST | Spring Security logout filter | `SecurityConfig.java:33` |
| `/js/**` | GET | Static resource handler | `src/main/resources/static/js/` |
| `/error` | Any | Spring Boot `BasicErrorController` | Framework |

## 21.2 Class index

| Class | Package | File | Responsibility |
|---|---|---|---|
| `EliteCodersApplication` | `com.elite` | `src/main/java/com/elite/EliteCodersApplication.java` | Boot entry point. |
| `SecurityConfig` | `com.elite.config` | `src/main/java/com/elite/config/SecurityConfig.java` | Security filter chain + BCrypt bean. |
| `CustomUserDetailsService` | `com.elite.config` | `src/main/java/com/elite/config/CustomUserDetailsService.java` | Email-based `UserDetailsService`. |
| `CustomUserDetails` | `com.elite.config` | `src/main/java/com/elite/config/CustomUserDetails.java` | `User` → `UserDetails` adapter. |
| `UserController` | `com.elite.controller` | `src/main/java/com/elite/controller/UserController.java` | All 10 HTTP handlers. |
| `User` | `com.elite.model` | `src/main/java/com/elite/model/User.java` | Developer account entity. |
| `Project` | `com.elite.model` | `src/main/java/com/elite/model/Project.java` | Portfolio project entity. |
| `Education` | `com.elite.model` | `src/main/java/com/elite/model/Education.java` | Education record entity. |
| `Role` | `com.elite.model` | `src/main/java/com/elite/model/Role.java` | `USER` / `ADMIN` enum. |
| `UserRepository` | `com.elite.repository` | `src/main/java/com/elite/repository/UserRepository.java` | User CRUD + derived queries. |
| `ProjectRepository` | `com.elite.repository` | `src/main/java/com/elite/repository/ProjectRepository.java` | Project CRUD. |
| `EducationRepository` | `com.elite.repository` | `src/main/java/com/elite/repository/EducationRepository.java` | Education CRUD. |
| `EliteProgrammersApplicationTests` | `com.elite` | `src/test/java/com/elite/EliteProgrammersApplicationTests.java` | Context smoke test. |

## 21.3 Method index

| Method | File:line | Called by / purpose |
|---|---|---|
| `main(String[])` | `EliteCodersApplication.java:9` | JVM entry point. |
| `passwordEncoder()` | `SecurityConfig.java:16` | Spring bean; used by registration and login. |
| `securityFilterChain(HttpSecurity)` | `SecurityConfig.java:21` | Builds filter chain. |
| `loadUserByUsername(String)` | `CustomUserDetailsService.java:20` | Login lookup by email. |
| `getAuthorities()` | `CustomUserDetails.java:20` | Produces `ROLE_*` authority. |
| `getUser()` | `CustomUserDetails.java:57` | Exposes wrapped entity. |
| `index(...)` | `UserController.java:44` | Developer feed/search. |
| `login()` | `UserController.java:65` | Login view. |
| `register(Model)` | `UserController.java:70` | Registration view. |
| `registerUser(...)` | `UserController.java:77` | Registration POST. |
| `dashboard(...)` | `UserController.java:96` | Dashboard view. |
| `editProfile(...)` | `UserController.java:105` | Edit view. |
| `update(...)` | `UserController.java:114` | Profile POST. |
| `viewDeveloperProfile(...)` | `UserController.java:128` | Developer detail. |
| `addGlobalAttributes(...)` | `UserController.java:150` | Global `sessionUser`. |
| `addProject(...)` | `UserController.java:159` | Project POST. |
| `addEducation(...)` | `UserController.java:173` | Education POST. |
| `findByEmail(String)` | `UserRepository.java:13` | Seven call sites. |
| `existsByEmail(String)` | `UserRepository.java:14` | Registration duplicate check. |
| `findByEmailAndPassword(...)` | `UserRepository.java:15` | **Unused**. |
| `findByNameContainingIgnoreCaseOrHeadlineContainingIgnoreCase(...)` | `UserRepository.java:16` | Homepage search. |
| `contextLoads()` | `EliteProgrammersApplicationTests.java:10` | Context smoke test. |

## 21.4 Entity index

| Entity / table | File | DB responsibility |
|---|---|---|
| `User` / `users` | `model/User.java` | Identity, profile fields, role; parent of projects/education. |
| `Project` / `projects` | `model/Project.java` | Portfolio item with `user_id` FK. |
| `Education` / `education` | `model/Education.java` | Education item with `user_id` FK. |
| `Role` (enum) | `model/Role.java` | Stored as string in `users.role`; maps to security authority. |

## 21.5 Template index

| Template | Model attributes | Forms / routes used |
|---|---|---|
| `index.html` | `users`, `sessionUser`, `param.search` | GET `/`, `/developer/{id}`, `/login`, `/register`, `/dashboard`, `/edit-profile`, `/logout`. |
| `login.html` | `param.error`, `param.logout`, `param.registered` | POST `/login`; links `/`, `/register`. |
| `register.html` | `user`, `error`, `sessionUser` | POST `/register`; link `/login`. |
| `dashboard.html` | `user`, `sessionUser`, `param.updated`, `param.projectAdded`, `param.educationAdded` | POST `/addProject`, `/addEducation`; links `/`, `/edit-profile`, `/logout`. |
| `edit-profile.html` | `user`, `sessionUser` | POST `/updateProfile`; links `/dashboard`, `/logout`. |
| `developer-profile.html` | `dev`, `sessionUser` | Links `/`, `/login`, `/dashboard`. |

## 21.6 Configuration index

| File | Purpose |
|---|---|
| `pom.xml` | Dependencies, Java 25, Boot 4.0.4, Lombok compiler config, Boot plugin. |
| `src/main/resources/application.properties` | Server, PostgreSQL, Hibernate, Redis client settings. |
| `docker-compose.yml` | PostgreSQL 15 + Redis 7 containers and PostgreSQL volume. |
| `.mvn/wrapper/maven-wrapper.properties` | Maven 3.9.14 distribution, wrapper 3.3.4. |
| `mvnw`, `mvnw.cmd` | Wrapper launchers. |
| `.gitattributes` | Wrapper script line endings. |
| `.gitignore` | Build/IDE exclusions. |
| Parent `.vscode/settings.json` | Editor null-analysis setting only. |

## 21.7 Feature-to-file index

| I want to understand... | Start here | Related files |
|---|---|---|
| User login | [8.3](#83-login-sequence-implemented) | `SecurityConfig.java`, `CustomUserDetailsService.java`, `CustomUserDetails.java`, `login.html` |
| User registration | [8.2](#82-registration-sequence-implemented-with-verification-caveat) | `UserController.java`, `register.html`, `UserRepository.java` |
| Password encoding | [6.2.1](#621-securityconfig) | `SecurityConfig.java:15-18`, `UserController.java:83` |
| Developer discovery | [10.1](#101-homepage--developer-discovery-implemented) | `UserController.index`, `UserRepository`, `index.html` |
| Search semantics | [6.5.1](#651-userrepository) | `UserRepository.java:16`, `UserController.java:47-48` |
| Project creation | [10.6](#106-project-creation-implemented) | `UserController.addProject`, `Project.java`, `dashboard.html` |
| Education creation | [10.7](#107-education-creation-implemented) | `UserController.addEducation`, `Education.java`, `dashboard.html` |
| Profile update | [10.5](#105-profile-editing-implemented) | `UserController.update`, `edit-profile.html` |
| Developer profile | [10.8](#108-developer-public-profile-implemented-authentication-required) | `UserController.viewDeveloperProfile`, `developer-profile.html` |
| Database relationships | [9](#9-database-architecture-and-data-model) | `model/User.java`, `Project.java`, `Education.java` |
| Redis | [13](#13-redis-architecture) | `pom.xml`, `application.properties`, `docker-compose.yml` |
| Docker | [14](#14-docker-and-containerization-architecture) | `docker-compose.yml`, `application.properties` |
| Routes | [7](#7-complete-request-mapping-and-route-reference) | `UserController.java`, `SecurityConfig.java` |
| Tests | [17](#17-testing-architecture) | `src/test/java/` |
| Known debt | [19](#19-known-limitations-and-technical-debt) | Relevant files listed per item |
| Future plans | [20](#20-planned-future-architecture) | No files exist yet |

---

# 22. LOCAL DEVELOPMENT AND EXECUTION GUIDE

## 22.1 Prerequisites

| Requirement | Version / note | Verified from |
|---|---|---|
| Java | 25 (or compatible JDK configured for `java.version=25`) | `pom.xml:17` |
| Maven | Not required if using wrapper; wrapper fetches 3.9.14 | `maven-wrapper.properties` |
| Docker Desktop / Docker Engine | Needed for the two Compose services | `docker-compose.yml` |
| Browser | Any modern browser supporting Bootstrap 5/CSS variables | templates |
| Ports | 8080 (app), 5432 (PostgreSQL), 6379 (Redis) must be free | properties + Compose |

## 22.2 Verified-from-repository steps

```bash
# 1. From the project root (the directory containing pom.xml), start infrastructure
docker compose up -d

# 2. Confirm containers
docker compose ps

# 3a. Start the application (POSIX)
./mvnw spring-boot:run
# 3b. Start the application (Windows PowerShell)
.\.\mvnw.cmd spring-boot:run

# 4. Open the application
# http://localhost:8080
```

## 22.3 First-use walkthrough

1. Open `http://localhost:8080/` — public homepage; initially no developer cards unless users exist.
2. Click **Join the Elite** → `/register`.
3. Submit name, email, password, optional headline/GitHub/bio → redirect target depends on the auto-login caveat ([8.2](#82-registration-sequence-implemented-with-verification-caveat)); if redirected to `/login`, sign in with the same email/password.
4. After login, open `/dashboard` → add a project using the modal, then education; success alerts appear.
5. Open `/edit-profile` → change headline/bio/GitHub URL → save → dashboard shows "Profile updated successfully!"
6. Return to `/` → a second account can search by the first user's name/headline and open `/developer/{id}`.
7. Use the navbar dropdown → **Sign out** → `/logout` → homepage.

## 22.4 Build and test commands

```bash
# Compile + package executable jar (skips nothing explicitly; tests run by default)
./mvnw clean package
# Windows
.\mvnw.cmd clean package

# Run tests only (requires PostgreSQL on localhost:5432 because @SpringBootTest loads the full context)
./mvnw test
# Windows
.\mvnw.cmd test

# Run packaged jar
java -jar target/elite-coders-0.0.1-SNAPSHOT.jar
```

## 22.5 Stopping and cleanup

```bash
# Stop containers, keep data
docker compose down

# Destructive: also remove the postgres_data volume
docker compose down -v
```

## 22.6 Verified versus environment-dependent

| Step | Verification status |
|---|---|
| Commands match repository files (Compose services, wrapper scripts, jar name). | **Verified from source.** |
| Docker starts successfully on the developer machine. | **Environment-dependent** — not executed here. |
| Java 25 installed and compatible. | **Environment-dependent.** |
| `./mvnw` downloads Maven 3.9.14. | **Environment-dependent** — needs network access. |
| Tests pass. | **Not verified** — no test was executed for this document. |
| Registration auto-login survives redirect. | **Not verified** — see caveat. |
| Deployed production URL. | **None exists in repository** — do not assume one. |

---

# 23. SECURITY CONSIDERATIONS

## 23.1 Current implementation

| Topic | Current state | Evidence |
|---|---|---|
| Password storage | BCrypt hashes, salted by library default. | `SecurityConfig.java:15-18`, `UserController.java:83` |
| Authentication | Form login with email as username. | `SecurityConfig.java:28-32`, `CustomUserDetailsService.java` |
| Authorization | Binary public/authenticated only. | `SecurityConfig.java:24-27` |
| Session handling | Default servlet session; `JSESSIONID` deleted on logout. | `SecurityConfig.java:36-37` |
| CSRF | Explicitly disabled. | `SecurityConfig.java:23` |
| Logout | Session invalidation + cookie deletion + redirect `/`. | `SecurityConfig.java:33-39` |
| Input validation | Client-side only. | Templates' `required`/`type` attributes |
| Database credentials | Hardcoded in properties and Compose. | `application.properties:11-12`, `docker-compose.yml:9-10` |
| User-owned data | Ownership assigned from `Principal` on creation; no cross-user edit/delete routes. | `UserController.java:160-166,174-180` |
| Role enforcement | None; `ROLE_ADMIN` has no privileges. | `SecurityConfig.java:24-27` |
| Public routes | `/`, `/login`, `/register`, `/css/**`, `/js/**`. | `SecurityConfig.java:25` |
| Protected routes | Dashboard, edit/update, developer detail, add endpoints. | `anyRequest().authenticated()` |

## 23.2 Present weaknesses (without exaggeration)

1. CSRF is off, so authenticated state-changing POSTs are not protected ([19.4](#194-csrf-disabled-confirmed)).
2. Registration binds the full `User` entity; a crafted `role=ADMIN` is possible ([19.7](#197-security-and-mass-binding-confirmed-from-source)).
3. No server-side validation; empty/malformed values can be persisted within DB constraints.
4. Email lookup is case-sensitive; no normalization.
5. Auto-login context persistence is unverified; users may be unexpectedly asked to log in again.
6. `show-sql=true` may log sensitive values in development.
7. No rate limiting on login/registration (framework-level concern, not currently configured).
8. Redis has no password config and is exposed on host port 6379 by Compose; only suitable for local development.
9. Role enum exists but is not used for decisions — a false sense of authorization.

## 23.3 Recommendations (NOT IMPLEMENTED)

| Recommendation | Addresses |
|---|---|
| Re-enable CSRF and add tokens to forms. | Cross-site POST risk. |
| Introduce DTOs; bind only intended fields; set `role=USER` server-side. | Mass assignment. |
| Add Bean Validation and custom error rendering. | Invalid input. |
| Normalize email (lowercase/trim) and enforce uniqueness consistently. | Duplicate-account confusion. |
| Use standard authentication flow for auto-login or persist context explicitly. | Unreliable post-registration session. |
| Add `hasRole("ADMIN")` rules only alongside a real admin area. | Meaningful RBAC. |
| Externalize credentials and disable SQL logging outside local development. | Secret leakage. |
| Add session timeout/max-sessions settings and secure cookie flags. | Session hardening. |
| Bind Redis/PostgreSQL to localhost or an internal Docker network; add auth. | Infrastructure exposure. |
| Add security-focused automated tests. | Regression protection. |

---

# 24. GLOSSARY AND TECHNICAL TERMINOLOGY

| Term | Meaning in the context of Elite Coders |
|---|---|
| MVC | Model-View-Controller. `UserController` handles requests, `Model` carries data, Thymeleaf templates are the View. |
| IoC | Inversion of Control. Spring creates and manages objects instead of the application constructing them. |
| Dependency Injection | Spring supplies `UserRepository`, `PasswordEncoder`, etc. to `UserController` via `@Autowired`; `CustomUserDetailsService` uses constructor injection. |
| Bean | An object managed by Spring's application context, e.g. `passwordEncoder` or `securityFilterChain`. |
| Entity | A class mapped to a database table: `User`, `Project`, `Education`. |
| Repository | Spring Data interface such as `UserRepository` that provides CRUD and derived queries. |
| ORM | Object-Relational Mapping — representing database rows as Java objects. |
| Hibernate | The JPA implementation that executes SQL and manages entity state. |
| JPA | Jakarta Persistence API — the standard annotations/API used by the entities and repositories. |
| Lazy Loading | Related data is loaded on access rather than immediately. `Project.user`, `Education.user`, and collection associations use it. |
| Cascade | `cascade = ALL` propagates persistence operations from `User` to projects/education. |
| Orphan Removal | Removing a child from `User.projects` / `User.educations` would delete that row; no current code exercises this. |
| Principal | The authenticated user supplied to handler methods; `principal.getName()` is the email. |
| Authentication | Verifying identity via email/password at `POST /login`. |
| Authorization | Deciding what an authenticated user may access; here only "authenticated vs public". |
| UserDetails | Spring Security interface implemented by `CustomUserDetails`. |
| Security Context | Holder of the current request's authentication (`SecurityContextHolder`). |
| Security Filter Chain | Ordered Spring Security filters that run before MVC (`SecurityConfig.securityFilterChain`). |
| BCrypt | Password-hashing algorithm used by `BCryptPasswordEncoder`. |
| Session | Server-side state keyed by `JSESSIONID`; default storage for the security context. |
| CSRF | Cross-Site Request Forgery; protection is currently disabled. |
| Thymeleaf | Server-side template engine rendering the six `.html` files. |
| Model Attribute | Named object added to `Model` (`users`, `user`, `dev`, `sessionUser`) or bound from a form (`@ModelAttribute("user")`). |
| Docker Image | Read-only template used to create containers (e.g. `postgres:15-alpine`). |
| Container | Running instance of an image (`elite_postgres`, `elite_redis`). |
| Volume | Persistent storage mounted into a container (`postgres_data`). |
| Redis Cache | Intended in-memory cache; currently only configured, not used. |
| Derived Query | Repository method name parsed by Spring Data, e.g. `findByNameContainingIgnoreCaseOrHeadlineContainingIgnoreCase`. |
| Open Session in View | Spring Boot default that keeps the JPA session open during rendering, allowing lazy collections in templates. |
| Redirect-Get-Post | Pattern used after form submissions: POST saves, then 302 redirect, then browser GET renders fresh page. |

---

# 25. DEVELOPMENT AND MAINTENANCE GUIDELINES

## 25.1 Current conventions (what exists today)

- New entities go in `com.elite.model` and use `@Entity`, `@Table`, `@Data`, explicit no-arg constructor.
- New repositories go in `com.elite.repository`, extend `JpaRepository<Entity, Long>`, and are annotated `@Repository`.
- Request mappings live directly on `UserController` methods; there is no router config class.
- Templates live in `src/main/resources/templates`, static files in `src/main/resources/static`.
- Model data reaches templates through `Model.addAttribute(...)` or the global `@ModelAttribute`.
- Ownership of child records is set from `Principal` and the owning `@ManyToOne` field.
- Configuration is centralized in `application.properties`; security in `SecurityConfig`.
- Tests, when added, belong under `src/test/java/com/elite`.

## 25.2 Recommended future conventions (NOT current practice)

| Concern | Recommendation |
|---|---|
| Business logic | Add a `service` package; controllers delegate. |
| Form inputs | Use request DTOs instead of binding entities directly. |
| Validation | Annotate DTOs; handle `BindingResult` errors in templates. |
| Transactions | Put `@Transactional` on service methods that span multiple writes. |
| Exceptions | Add `@ControllerAdvice` and dedicated error views. |
| Templates | Create reusable fragments for head/navbar/footer. |
| Configuration | Use profiles and environment-variable placeholders. |
| Schema | Add Flyway/Liquibase migrations; use `ddl-auto=validate` outside local dev. |
| Redis | Introduce it only with explicit cache/session design and tests. |
| Docker | Add a Dockerfile and app service before calling the stack containerized. |

## 25.3 How to add a new entity safely in the current architecture

1. Create the entity class in `com.elite.model` with Lombok `@Data`, `@Id`, `@GeneratedValue(IDENTITY)`, explicit no-arg constructor, and explicit `@Column` constraints where needed.
2. If it belongs to a user, use `@ManyToOne(fetch = LAZY)` + `@JoinColumn(name = "user_id", nullable = false)` on the owning side and add an inverse `@OneToMany(mappedBy = "user")` to `User` only if template rendering needs it.
3. Create a `JpaRepository` interface in `com.elite.repository`.
4. Add controller routes; resolve the owner from `Principal`, never from a form field.
5. Add or extend a Thymeleaf template with `th:each`/`th:if` for listing and a POST form for creation.
6. Add tests for binding, ownership, and redirect behavior.
7. Update this architecture document (routes, entity tables, diagrams, matrix).

## 25.4 Keeping this document current

Whenever code changes, update:

- [Section 6](#6-detailed-java-package-and-class-documentation) — class/method documentation.
- [Section 7](#7-complete-request-mapping-and-route-reference) — route and form inventories.
- [Section 9](#9-database-architecture-and-data-model) — ER diagram and field dictionaries.
- [Section 11](#11-thymeleaf-frontend-architecture) — template inventory.
- [Section 18](#18-current-feature-implementation-matrix) — status labels.
- [Section 21](#21-api-class-and-file-cross-reference-index) — indexes.
- [Section 26](#26-documentation-changelog) — change record.

---

# 26. DOCUMENTATION CHANGELOG

| Item | Detail |
|---|---|
| Document created | 2026-12-18 |
| Repository state inspected | Working tree of the provided `elite-coders-main` snapshot; files listed in [3.1](#31-actual-repository-tree). |
| Commit hash | **Not verifiable from the provided working copy** — no `.git` directory is present inside the project root, and the parent working tree has no commits on its current branch. No hash was fabricated. |
| Initial content | Full 26-section reference manual: implementation status labels, dependency/directory analysis, actual architecture diagrams, all 12 production Java classes + 1 test class, 10 controller routes plus framework endpoints, authentication flows, data model, template documentation, Redis/Docker status, configuration reference, error handling, testing, limitations, proposed future architecture, cross-reference index, local guide, security analysis, glossary, and maintenance rules. |
| Diagrams included | 16 Mermaid diagrams (current-state diagrams contain no invented service layer; proposed diagrams are explicitly labeled). |
| Source modifications | None. Only `ARCHITECTURE.md` was created. |
| Verification performed | All Java sources, all six templates, `pom.xml`, `application.properties`, `docker-compose.yml`, wrapper config, `.gitignore`, `.gitattributes`, test source, and static JS header were read; mapping/security/JPA/Redis/form annotations were searched across `src`. No application was run and no tests were executed. |


# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## What this project is

`spring-order-lab` is the codebase for **PedidoLab**, a 32-week System Design course (see `README.md`, in Portuguese) that evolves a single Spring Boot app into a distributed commerce system (catalog → orders → inventory → payments → messaging → sagas, split across services). The code is built up week by week and tagged `semana-XX`. Today it contains only **Week 01**: an in-memory HTTP product catalog. Expect subsequent features (PostgreSQL + Flyway persistence, orders, Kafka outbox/inbox, gRPC inventory, etc.) to be added into this same repo following the README roadmap.

Stack: Java 21, Spring Boot 4.0.10, Spring MVC, JdbcTemplate (no JPA), PostgreSQL, Redis, Kafka, Docker Compose, JUnit 5, Testcontainers.

## Implementation rule

**Any implementation in this repo follows the `java-spring-*` skills in `.claude/skills/`.** Before writing feature code, build config, persistence, tests, or runtime/config changes, load the matching skill and implement in its (Petclinic-based) house style. Routing:

- `java-spring-jdbc` — repositories, `JdbcTemplate`, hand-written SQL, schemas (the persistence default here)
- `java-spring-web` — controllers, request/response, binding, error mapping
- `java-spring-domain` — domain models, validation
- `java-spring-tests` — `@WebMvcTest`, Testcontainers, persistence/MVC tests
- `java-spring-build` — `pom.xml`, dependencies, wrapper
- `java-spring-runtime` — `application.properties`, DB profiles, `compose.yaml`, Docker
- `java-spring-style` — Spring JavaFormat, EditorConfig, nohttp
- `java-spring-project` — scaffolding a new app / cross-cutting feature

Do not introduce patterns that contradict these skills (e.g. JPA, field injection, technical-layer packages).

### `final` convention (project override)

Declare `final` on **both local variables and parameters** wherever there is a method
body:

- Local variables, including enhanced-`for` loop variables: `final Product saved = ...;`.
- Method and constructor parameters: `getProduct(@PathVariable final Long id)`,
  `ProductController(final ProductRepository productRepository)`. Annotations come before
  `final` (`@RequestBody final CreateProductRequest request`).

Fields stay `final` where possible. Do **not** add `final` to abstract/interface method
parameter declarations (no body — it is not part of the signature and would be noise).

This is an explicit project preference from the owner and takes precedence over the plain
Petclinic style, which omits `final`. It is compatible with Spring JavaFormat
(`./mvnw spring-javaformat:validate` passes).

### Explicit access modifiers (project override)

Every declaration — class, record, interface, constructor, method, field — must carry an
explicit access modifier. **Do not rely on the implicit (blank) package-private default**;
leaving it blank hurts readability. Java has no keyword for package-private, so in practice
this means:

- `public` for the type's used surface: top-level types, constructors, Spring-invoked
  handler/constructor methods, overridden repository methods, and DTO factory methods used
  from other classes (e.g. `public ProductController(...)`, `public ProductResponse from(...)`).
- `private` for members used only inside their own class (e.g. internal constants,
  helper methods).

Exception: do not add a redundant `public` to interface method declarations — they are
already unambiguously public (it is not a blank/ambiguous case). This override also takes
precedence over the Petclinic style, which leaves classes and members package-private.

## Commands

All via the Maven wrapper (`./mvnw`); do not assume a system Maven.

```sh
./mvnw test                                   # run all tests
./mvnw -Dtest=ProductControllerTests test     # run a single test class
./mvnw -Dtest=ProductControllerTests#listsAllProductsAsJson test   # single method
./mvnw verify                                 # tests + format + nohttp checks
./mvnw spring-javaformat:apply                # auto-fix formatting (do this before committing)
./mvnw package                                # build the jar
```

## Running locally

Needs a running Docker daemon. External services are defined in `compose.yaml`:

| Service  | Image             | Host port | Credentials / config                                  |
|----------|-------------------|-----------|-------------------------------------------------------|
| Postgres | `postgres:17.2`   | 5432      | db/user `spring_order_lab`, password `secret`         |
| Redis    | `redis:7.4`       | 6379      | —                                                     |
| Kafka    | `apache/kafka:3.9.0` | 9092   | consumer group `spring-order-lab`                     |

Connection details for these live in `src/main/resources/application.properties`.

Two ways to run — pick based on whether you want persistent data:

- **Managed by Boot (persistent volumes):** `./mvnw spring-boot:run`. The `spring-boot-docker-compose` runtime dependency auto-starts/stops `compose.yaml` and auto-wires the connections, so you don't run Docker Compose by hand. Data survives restarts via the named volumes (`postgres-data`, `redis-data`, `kafka-data`).
- **Testcontainers (ephemeral, throwaway data):** run `TestSpringOrderLabApplication` (in `src/test/java`) — the standard Boot dev-time pattern here. It starts Postgres/Redis/Kafka via `TestcontainersConfiguration` and wires them with `@ServiceConnection`; containers are torn down on exit.

Bring the services up/down manually (e.g. to inspect them without the app):

```sh
docker compose up -d        # start Postgres, Redis, Kafka
docker compose down         # stop them (keeps volumes)
docker compose down -v      # stop and wipe data volumes
```

The app serves the catalog at `http://localhost:8080/api/products` once running.

## Build enforcement (will fail the build)

The `validate` phase runs two gates, so a formatting slip breaks `test`/`package`, not just `verify`:

- **Spring JavaFormat** (`spring-javaformat-maven-plugin`) — enforces Spring's exact code style, including **tabs for indentation**. Run `./mvnw spring-javaformat:apply` to fix.
- **nohttp checkstyle** — scans every file for plain `http://` URLs; use `https://`.

## Architecture & conventions

**Package-by-feature** under `com.example.springorderlab`. Each feature is its own package (currently `catalog/`); do not create technical layer packages (`controllers/`, `services/`). New features from the README get a new feature package.

Within a feature, the established pattern (see `catalog/`):

- The **domain model** and the **wire/response DTO** are separate records (`Product` vs `ProductResponse`), so the JSON contract can evolve independently of persistence. DTOs convert via a static `from(...)` factory.
- The feature **owns a repository interface** (`ProductRepository`) that is `public`; its implementation (`InMemoryProductRepository`) is **package-private** and `@Repository`. The controller is also **package-private** and depends only on the interface. Keep implementations swappable — the in-memory repo is explicitly a placeholder for a future `JdbcTemplate` implementation.
- **Constructor injection** only (no field injection).
- Controllers throw `ResponseStatusException` for HTTP error mapping.

**Persistence direction:** this project uses **plain Spring JDBC `JdbcTemplate` with hand-written SQL**, not JPA and not Spring Data JDBC. When adding persistence, follow the week's README steps and the `java-spring-jdbc` skill.

**Tests:**

- Controllers → `@WebMvcTest` with `@MockitoBean` repositories and `MockMvc` (see `ProductControllerTests`).
- Integration / infra → Testcontainers via `TestcontainersConfiguration` (`@ServiceConnection` beans for Postgres, Redis, Kafka). Reuse it rather than standing up containers ad hoc.

These conventions are the same ones encoded in the `java-spring-*` skills (see "Implementation rule" above), which are modeled on **spring-projects/spring-petclinic**.

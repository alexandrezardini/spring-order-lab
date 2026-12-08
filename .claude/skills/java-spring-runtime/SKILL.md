---
name: java-spring-runtime
description: >-
  Implement application properties, database profiles, local Docker Compose,
  Spring Boot container images, and development-container changes for projects
  explicitly following Spring Petclinic. Use for Petclinic runtime configuration
  and Docker work, not general production infrastructure design.
metadata:
  tags: [java, spring-boot, petclinic, docker, configuration]
  domains: [software-development]
---

# Java Spring runtime implementation

Implement the requested runtime files and exercise the affected startup path.
The reference is `spring-projects/spring-petclinic` at commit
`1a87d2987d2cb7bd4247859db286b068cad1c40c` (2026-12-03).
Read [the runtime contract](references/runtime-contract.md) before changing
properties, database startup, Compose, images, or development containers.

## Choose the affected path

- **Application configuration:** edit `src/main/resources/application.properties`
  and the existing `application-mysql.properties` or
  `application-postgres.properties` when applicable. Preserve `.properties`
  format, exact profile names, and existing environment placeholders.
- **Local database containers:** edit root `docker-compose.yml`, whose services
  are `mysql` and `postgres`. Starting a database does not by itself select the
  application's Spring profile.
- **Application image:** retain the Spring Boot build plugin / buildpacks path.
  This baseline has no application Dockerfile or application Compose service.
  Its `.devcontainer/Dockerfile` is a Gitpod development image, not the app image.
- **Development environment:** `.devcontainer/devcontainer.json` selects its own
  base image/features. Change the separate Dockerfile only for its actual Gitpod
  path or an explicitly requested change to development-environment wiring.

Inspect existing target files and the selected build tool first. Preserve
intentional target changes. If the request introduces an application Dockerfile,
new database, migration framework, or production deployment design, identify it
as an explicit extension beyond this baseline and implement it only within the
user's requested scope; never label it as an upstream Petclinic convention.

## Apply the runtime contract

1. Keep database selection, profile placeholders, driver dependencies, SQL
   locations, and container environment variables coherent. `MYSQL_PASS` /
   `POSTGRES_PASS` are application variables; the container image expects
   `MYSQL_PASSWORD` / `POSTGRES_PASSWORD`.
2. For the baseline JPA branch, keep `ddl-auto=none` and `open-in-view=false`. Schema/data changes belong in
   each affected `db/{h2,mysql,postgres}` dialect. Hibernate schema generation is
   not a replacement for the source SQL contract.
3. Preserve startup behavior: H2 resets its in-memory schema; the external
   profiles use `spring.sql.init.mode=always` and repeatable initialization SQL.
   A `CREATE TABLE IF NOT EXISTS` script does not migrate existing tables; when
   altering an existing schema, explicitly handle that requested upgrade path.
   For an explicitly requested JDBC-only application, follow `java-spring-jdbc`:
   DataSource/profiles and SQL resources still apply, while Hibernate naming,
   `ddl-auto` and other JPA properties do not control JdbcTemplate. Remove those
   properties only after remaining JPA consumers are gone; keep them for coexistence.
4. Keep local development credentials and broad Actuator exposure scoped to
   development/testing as upstream documents. If the user asks for a production
   adaptation, explicitly adjust those settings; do not represent the sample's
   local defaults as production configuration.
5. Retain image-task environment settings and the Gradle JVM-image manifest
   entry from the contract. Match an existing target's image naming convention.
   Building an image does not authorize pushing it to a registry.

## Verify the changed path

From the project root, use only the selected commands needed by the task:

| Path | Command |
|---|---|
| Validate Compose configuration | `docker compose config --quiet` |
| Start MySQL locally | `docker compose up -d mysql` |
| Start PostgreSQL locally | `docker compose up -d postgres` |
| Maven with MySQL | `./mvnw spring-boot:run -Dspring-boot.run.profiles=mysql` |
| Gradle with MySQL | `./gradlew bootRun --args='--spring.profiles.active=mysql'` |
| Maven with PostgreSQL | `./mvnw spring-boot:run -Dspring-boot.run.profiles=postgres` |
| Gradle with PostgreSQL | `./gradlew bootRun --args='--spring.profiles.active=postgres'` |
| Maven JVM image | `./mvnw spring-boot:build-image` |
| Gradle JVM image | `./gradlew bootBuildImage` |

The upstream README documents the Maven image command; the Gradle command is
the corresponding configured Boot task in `build.gradle`. Both require a usable
Docker daemon. For H2 use the ordinary `spring-boot:run` or `bootRun` command.
Observe readiness and an affected application route; successful Compose syntax
validation alone does not establish database connectivity or app startup.

Use the image tag emitted by the successful build when running it; do not assume
the README's `latest` tag matches a version-derived image name. A database in a
separate container also requires a reachable host/network address; application
defaults point at `localhost`, meaning the app container itself when containerized.

For container-backed tests, preserve the repository's MySQL Testcontainers and
PostgreSQL Docker Compose distinction. Read the corresponding test source before
running it: the PostgreSQL test uses force recreation and renewed anonymous
volumes, so run it only against a disposable test Compose project. Report tests
skipped for absent Docker as skipped. Do not stop unrelated containers or remove
volumes while cleaning up this task.

## Completion

Deliver edited runtime files, the selected profile/build/image path, and observed
verification results. Distinguish configuration parsing, image construction,
application readiness, and database-backed behavior. State external services or
checks that could not be exercised, and note any user-requested departure from
the pinned Petclinic pattern.

# Pinned runtime contract

Reference: [Spring Petclinic at 1a87d2987d2cb7bd4247859db286b068cad1c40c](https://github.com/spring-projects/spring-petclinic/tree/1a87d2987d2cb7bd4247859db286b068cad1c40c).
Read only the source branch relevant to the requested runtime change.

## Properties and databases

[application.properties](https://github.com/spring-projects/spring-petclinic/blob/1a87d2987d2cb7bd4247859db286b068cad1c40c/src/main/resources/application.properties)
sets:

- `database=h2` and SQL resources at
  `classpath*:db/${database}/schema.sql` / `data.sql`.
- `spring.thymeleaf.mode=HTML` and message bundle `messages/messages`.
- `spring.jpa.hibernate.ddl-auto=none`, `spring.jpa.open-in-view=false`,
  `PhysicalNamingStrategySnakeCaseImpl`, and Hibernate batch fetch size `16`.
- All web Actuator endpoints exposed, explicitly documented for development and
  testing only; Spring logging at INFO and static resource cache age `12h`.

The build places H2, MySQL, and PostgreSQL drivers at runtime. No Flyway or
Liquibase dependency/configuration appears in the baseline.

| Profile | Database selector | URL environment variable/default | User / password variables |
|---|---|---|---|
| Default | `h2` | Embedded H2, no explicit datasource URL | No explicit properties |
| `mysql` | `mysql` | `MYSQL_URL` / `jdbc:mysql://localhost/petclinic` | `MYSQL_USER` / `MYSQL_PASS`, both default `petclinic` |
| `postgres` | `postgres` | `POSTGRES_URL` / `jdbc:postgresql://localhost/petclinic` | `POSTGRES_USER` / `POSTGRES_PASS`, both default `petclinic` |

Both external profiles set `spring.sql.init.mode=always`. Sources:
[MySQL profile](https://github.com/spring-projects/spring-petclinic/blob/1a87d2987d2cb7bd4247859db286b068cad1c40c/src/main/resources/application-mysql.properties),
[PostgreSQL profile](https://github.com/spring-projects/spring-petclinic/blob/1a87d2987d2cb7bd4247859db286b068cad1c40c/src/main/resources/application-postgres.properties).

## SQL differences matter

[db/h2](https://github.com/spring-projects/spring-petclinic/tree/1a87d2987d2cb7bd4247859db286b068cad1c40c/src/main/resources/db/h2)
drops/recreates tables and inserts fixtures for the embedded development/test DB.
[db/mysql](https://github.com/spring-projects/spring-petclinic/tree/1a87d2987d2cb7bd4247859db286b068cad1c40c/src/main/resources/db/mysql)
uses `CREATE TABLE IF NOT EXISTS`, InnoDB, unsigned auto-increment IDs,
and `INSERT IGNORE` for seeds.
[db/postgres](https://github.com/spring-projects/spring-petclinic/tree/1a87d2987d2cb7bd4247859db286b068cad1c40c/src/main/resources/db/postgres)
uses generated identity IDs, conditional tables/indexes, conditional inserts,
and conflict handling for the join table. Do not equate these with general
schema migrations or destructive-reset permission for a persistent database.

Pet names are unique per owner: H2 uses a case-insensitive name column and a
unique constraint; MySQL has `UNIQUE (owner_id, name)`; PostgreSQL has a unique
index on `(owner_id, LOWER(name))`. Preserve the explicit dialect forms when
changing this behavior; do not assume the same SQL text has the same semantics.

## Compose and images

[docker-compose.yml](https://github.com/spring-projects/spring-petclinic/blob/1a87d2987d2cb7bd4247859db286b068cad1c40c/docker-compose.yml)
defines only these database services:

| Service | Image | Host/container port | Configuration |
|---|---|---|---|
| `mysql` | `mysql:26.10` | `3306:3306` | Empty root password allowed, local `petclinic` user/password/database, `./conf.d:/etc/mysql/conf.d:ro` |
| `postgres` | `postgres:19.0` | `5432:5432` | Local `petclinic` user/password/database |

These version tags are observed source values; retain them for baseline fidelity,
and report pull failures rather than substituting a guessed version. The file has
no application service, healthchecks, or explicit named database-data volumes.
Adding these is an extension, not reproducing existing source.

The [README](https://github.com/spring-projects/spring-petclinic/blob/1a87d2987d2cb7bd4247859db286b068cad1c40c/README.md)
builds the application using `./mvnw spring-boot:build-image` with Docker available.
The [pom.xml](https://github.com/spring-projects/spring-petclinic/blob/1a87d2987d2cb7bd4247859db286b068cad1c40c/pom.xml)
sets image environment `BP_SPRING_CLOUD_BINDINGS_DISABLED=true` because its comment
identifies the bindings 2.x incompatibility with Boot 4.2.
[build.gradle](https://github.com/spring-projects/spring-petclinic/blob/1a87d2987d2cb7bd4247859db286b068cad1c40c/build.gradle)
sets the same variable for `bootBuildImage` and sets the `bootJar` manifest's
`Spring-Boot-Native-Processed` attribute to `false` for ordinary JVM images.
Neither build specifies a custom application Dockerfile.

## Development containers and test startup

[.devcontainer/devcontainer.json](https://github.com/spring-projects/spring-petclinic/blob/1a87d2987d2cb7bd4247859db286b068cad1c40c/.devcontainer/devcontainer.json)
uses `mcr.microsoft.com/devcontainers/base:ubuntu-24.04`, Java feature
`17.0.21.1-ms`, Azure CLI, Docker-in-Docker, and GitHub CLI features.
[.devcontainer/Dockerfile](https://github.com/spring-projects/spring-petclinic/blob/1a87d2987d2cb7bd4247859db286b068cad1c40c/.devcontainer/Dockerfile)
uses a Java development image, SDKMAN JDK setup, and Maven/Gradle cache volumes.
Its source comment and [.gitpod.yml](https://github.com/spring-projects/spring-petclinic/blob/1a87d2987d2cb7bd4247859db286b068cad1c40c/.gitpod.yml)
establish that Gitpod consumes this Dockerfile; the devcontainer JSON does not.

[MySqlIntegrationTests.java](https://github.com/spring-projects/spring-petclinic/blob/1a87d2987d2cb7bd4247859db286b068cad1c40c/src/test/java/org/springframework/samples/petclinic/MySqlIntegrationTests.java)
uses the `mysql` profile, `MySQLContainer`, `@ServiceConnection`, and
`@Testcontainers(disabledWithoutDocker = true)`; its image is `mysql:26.10`.
[MysqlTestApplication.java](https://github.com/spring-projects/spring-petclinic/blob/1a87d2987d2cb7bd4247859db286b068cad1c40c/src/test/java/org/springframework/samples/petclinic/MysqlTestApplication.java)
provides the development launcher and disables Compose on that path.
[PostgresIntegrationTests.java](https://github.com/spring-projects/spring-petclinic/blob/1a87d2987d2cb7bd4247859db286b068cad1c40c/src/test/java/org/springframework/samples/petclinic/PostgresIntegrationTests.java)
uses Compose with `spring.docker.compose.skip.in-tests=false`, selects `postgres`,
and includes `--force-recreate,--renew-anon-volumes` in test startup arguments.
It contains a Docker-availability assumption in `@BeforeAll`; context startup
can precede that guard, so report the observed skip or startup failure rather
than guaranteeing a Docker-less skip. Test fixtures and these lifecycle
options are for disposable test environments, not existing user databases.

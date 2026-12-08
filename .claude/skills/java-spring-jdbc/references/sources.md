# Official evidence for the JDBC extension

Checked 2026-12-04. The original project is pinned to Spring Petclinic commit
`1a87d2987d2cb7bd4247859db286b068cad1c40c`; JdbcTemplate is an explicitly added
alternative. The official Boot 4.2.0 BOM manages Framework 7.1.0. The live
documentation displayed these versions on the review date; tagged source links
below provide stable evidence when the live documentation changes.

## Spring Boot 4.2.0

| Evidence | Supported decision |
|---|---|
| [Published dependency BOM](https://repo.maven.apache.org/maven2/org/springframework/boot/spring-boot-dependencies/4.2.0/spring-boot-dependencies-4.2.0.pom) | Managed Framework 7.1.0 and Boot-managed dependency versions |
| [JDBC starter](https://github.com/spring-projects/spring-boot/blob/v4.2.0/starter/spring-boot-starter-jdbc/build.gradle) | Plain Spring JDBC starter, Boot JDBC support and connection pool |
| [JDBC test starter](https://github.com/spring-projects/spring-boot/blob/v4.2.0/starter/spring-boot-starter-jdbc-test/build.gradle) | `spring-boot-starter-jdbc-test` coordinates and included test modules |
| [SQL databases reference](https://docs.spring.io/spring-boot/reference/data/sql.html) | DataSource properties, constructor injection and template auto-configuration |
| [Template auto-configuration](https://github.com/spring-projects/spring-boot/blob/v4.2.0/module/spring-boot-jdbc/src/main/java/org/springframework/boot/jdbc/autoconfigure/JdbcTemplateAutoConfiguration.java) | Single candidate DataSource condition |
| [Template bean configuration](https://github.com/spring-projects/spring-boot/blob/v4.2.0/module/spring-boot-jdbc/src/main/java/org/springframework/boot/jdbc/autoconfigure/JdbcTemplateConfiguration.java) | Backoff for an existing JdbcOperations bean |
| [JdbcTest annotation](https://github.com/spring-projects/spring-boot/blob/v4.2.0/module/spring-boot-jdbc-test/src/main/java/org/springframework/boot/jdbc/test/autoconfigure/JdbcTest.java) | Boot 4 import, transactional slice and component exclusions |
| [AutoConfigureTestDatabase](https://github.com/spring-projects/spring-boot/blob/v4.2.0/module/spring-boot-jdbc-test/src/main/java/org/springframework/boot/jdbc/test/autoconfigure/AutoConfigureTestDatabase.java) | Default NON_TEST and explicit NONE replacement behavior |
| [AutoConfigureJdbc](https://github.com/spring-projects/spring-boot/blob/v4.2.0/module/spring-boot-jdbc-test/src/main/java/org/springframework/boot/jdbc/test/autoconfigure/AutoConfigureJdbc.java) | Indirect inclusion of SQL DataSource initialization |
| [Official JDBC slice test](https://github.com/spring-projects/spring-boot/blob/v4.2.0/module/spring-boot-jdbc-test/src/test/java/org/springframework/boot/jdbc/test/autoconfigure/JdbcTestIntegrationTests.java) | Schema location properties work in the slice |
| [Testing reference](https://docs.spring.io/spring-boot/reference/testing/spring-boot-applications.html#testing.spring-boot-applications.autoconfigured-jdbc) | JdbcTest versus DataJdbcTest, explicit imported application beans, default rollback |
| [Database initialization](https://docs.spring.io/spring-boot/how-to/data-initialization.html) | Script locations, external-database initialization mode and schema-owner choice |

## Spring Framework 7.1.0

| Evidence | Supported decision |
|---|---|
| [JDBC core reference](https://docs.spring.io/spring-framework/reference/data-access/jdbc/core.html) | Template callbacks, prepared parameters, resource handling and generated keys |
| [JdbcTemplate source](https://github.com/spring-projects/spring-framework/blob/v7.1.0/spring-jdbc/src/main/java/org/springframework/jdbc/core/JdbcTemplate.java) | Exact nondeprecated query/update overloads and exception translation |
| [RowMapper contract](https://github.com/spring-projects/spring-framework/blob/v7.1.0/spring-jdbc/src/main/java/org/springframework/jdbc/core/RowMapper.java) | Map the current row; do not advance the ResultSet |
| [DataAccessUtils](https://github.com/spring-projects/spring-framework/blob/v7.1.0/spring-tx/src/main/java/org/springframework/dao/support/DataAccessUtils.java) | Empty versus multiple-row behavior and optionalResult |
| [KeyHolder](https://github.com/spring-projects/spring-framework/blob/v7.1.0/spring-jdbc/src/main/java/org/springframework/jdbc/support/KeyHolder.java) | Nullable single key and rejection of ambiguous keys |
| [Transactional annotation](https://github.com/spring-projects/spring-framework/blob/v7.1.0/spring-tx/src/main/java/org/springframework/transaction/annotation/Transactional.java) | Rollback rules, read-only semantics and manager selection |
| [Transaction annotation reference](https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative/annotations.html) | Proxy invocation, self-invocation and configuration |
| [Rollback reference](https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative/rolling-back.html) | Default unchecked-exception/Error rollback and checked-exception rules |
| [JDBC transaction manager](https://github.com/spring-projects/spring-framework/blob/v7.1.0/spring-jdbc/src/main/java/org/springframework/jdbc/support/JdbcTransactionManager.java) | Single-DataSource transaction support and exception translation |
| [JPA transaction manager](https://github.com/spring-projects/spring-framework/blob/v7.1.0/spring-orm/src/main/java/org/springframework/orm/jpa/JpaTransactionManager.java) | Shared DataSource support for intentional JPA/JDBC coexistence |
| [JDBC advanced reference](https://docs.spring.io/spring-framework/reference/data-access/jdbc/advanced.html) | Explicit SQL parameter types and null typing |

## Java 17 JDBC

- [PreparedStatement](https://docs.oracle.com/en/java/javase/17/docs/api/java.sql/java/sql/PreparedStatement.html):
  typed value binding, `setBigDecimal`, `setNull` and SQL-type parameters.
- [ResultSet](https://docs.oracle.com/en/java/javase/17/docs/api/java.sql/java/sql/ResultSet.html):
  `getBigDecimal`, primitive getters, SQL NULL and `wasNull`.

## Evidence boundaries

The official [MySQL Connector/J connection properties](https://dev.mysql.com/doc/connector-j/en/connector-j-connp-props-connection.html#cj-conn-prop_useAffectedRows)
document `useAffectedRows` and the found-versus-changed-row distinction. This
supports the update-count caveat; it does not substitute for a driver test.

Framework and Boot behavior comes from the sources above. Feature-package
placement, the `Order` field choices and its SQL schema are package/example
design decisions, not a Spring requirement. The H2 example is separately
compiled and exercised; validation results are in the package's `VALIDACAO.md`.
MySQL/PostgreSQL fixtures require driver-specific execution before portability
can be claimed. SQL dialect choices are not proven merely by a Spring API page.

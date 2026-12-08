# Order example: plain JDBC persistence

Read this when implementing an Order-like model or adapting the bundled tested
example. These files are authored examples based on official Spring APIs, not
files from the original Petclinic repository.

## Files and behavior

| Asset | Target role |
|---|---|
| [Order.java](../assets/order/Order.java) | Plain JavaBean: nullable-before-insert Integer ID, required description up to 80 characters, positive BigDecimal amount with ten integer digits and two fractional digits |
| [JdbcOrderRepository.java](../assets/order/JdbcOrderRepository.java) | Concrete repository with parameterized insert, generated-key checks, optional ID lookup, ordered listing and a transactional create operation |
| [JdbcOrderRepositoryTests.java](../assets/order/JdbcOrderRepositoryTests.java) | JDBC database tests using an explicit configuration, repository import and H2 schema fixture |
| [schema-h2.sql](../assets/order/schema-h2.sql) | Integer identity and DECIMAL(12,2), with required/positive constraints |
| [schema-mysql.sql](../assets/order/schema-mysql.sql) | MySQL identity variant; real-server validation remains required |
| [schema-postgres.sql](../assets/order/schema-postgres.sql) | PostgreSQL identity variant; real-server validation remains required |

The example package is `com.example.order`. Adapt its prefix to the target's
application root, keeping a feature package such as `order`. Put the two
production classes in `src/main/java/<package-path>/`, the test class under
`src/test/java/<package-path>/`, and `schema-h2.sql` under `src/test/resources/`
for the unchanged example test. Keep the test fixture in a disposable database.
Merge schema changes into the target's existing dialect files deliberately;
copying the example's CREATE TABLE does not upgrade an existing table.

Use the Boot 4.2 JDBC dependencies in [implementation.md](implementation.md),
plus `spring-boot-starter-validation` for the model's Bean Validation API and
its validation test. Retain the actual target's application configuration.
The test's explicit minimal `@ContextConfiguration` makes the sample independent
of a generated application's bootstrap class; adapt it when additional
repository collaborators are needed.

```sh
./mvnw -Dtest=JdbcOrderRepositoryTests test
./gradlew test --tests '*.JdbcOrderRepositoryTests'
```

The Maven example harness was compiled with release 17 and executed on JDK 27,
Boot 4.2.0 / Framework 7.1.0 with H2: nine tests passed, none skipped. Spring
JavaFormat 0.0.48 validation passed. The Gradle command is the corresponding
test filter; Gradle execution and actual MySQL/PostgreSQL runs were not performed.

## HTTP integration

This is a persistence example, not an implemented HTTP controller. A requested
JSON API can have a controller invoke `create` for POST and `findById` for GET.
Validate the request before calling the repository. `create` rejects a supplied
ID, returns a separate object with the generated ID, and leaves the input object's
ID unchanged. Map missing Optional to the requested HTTP 404 contract and a
successful insert to HTTP 201; do not convert database failures into “not found”.
REST is an explicit web adaptation of the Thymeleaf-oriented Petclinic baseline.

`@Digits` matters: DECIMAL columns can round excess fractional digits. The JDBC
template does not execute Bean Validation, so the controller's `@Valid` or
another explicitly invoked validation boundary must check the input. The schema
constraints provide separate integrity checks; they are not a perfect replacement
for every Java validation rule.

## What the tests establish

The nine cases cover generated ID/read-back, missing ID, quotes/SQL text treated
as data, ordered listing, exact supported decimal magnitude, surfaced database
constraint errors, caller-supplied ID refusal, explicit Bean Validation, and
multi-write rollback after an intentional exception.

The rollback case disables the test-managed transaction and uses an explicit
TransactionTemplate. It proves that boundary and the participation of repository
writes; it does not by itself prove every production `@Transactional` proxy path.
Add a test invoking the actual proxied business operation when that is the
behavior being implemented. JVM/H2 success also does not verify native images.

For real MySQL/PostgreSQL coverage, select the actual test DataSource, add
`@AutoConfigureTestDatabase(replace = Replace.NONE)`, and use that dialect's
fixture instead of the example's hardcoded H2 `@Sql` path. Verify key retrieval,
constraints and rollback. `CREATE TABLE IF NOT EXISTS` preserves existing data;
use an isolated schema and an intentional cleanup strategy when running repeatedly.

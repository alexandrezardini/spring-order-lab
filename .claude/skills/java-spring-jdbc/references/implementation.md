# JdbcTemplate implementation contract

This is an explicitly requested persistence alternative to the original Petclinic
JPA stack. The version check is Spring Boot 4.2.0 / Framework 7.1.0, using the
official references cataloged in [sources.md](sources.md). Preserve another
target's deliberate version choices and verify the corresponding API generation.

## Dependencies and auto-configuration

Use these additions for a JDBC-only Boot 4.2 application; retain the existing
Boot parent/plugin and managed versions. The driver row below illustrates H2
development/testing; choose the actual target driver for a persistent database.

```xml
<dependency>
  <groupId>org.springframework.boot</groupId>
  <artifactId>spring-boot-starter-jdbc</artifactId>
</dependency>
<dependency>
  <groupId>com.h2database</groupId>
  <artifactId>h2</artifactId>
  <scope>runtime</scope>
</dependency>
<dependency>
  <groupId>org.springframework.boot</groupId>
  <artifactId>spring-boot-starter-jdbc-test</artifactId>
  <scope>test</scope>
</dependency>
```

Equivalent Gradle dependencies in the existing Boot-managed Groovy build:

```groovy
implementation 'org.springframework.boot:spring-boot-starter-jdbc'
runtimeOnly 'com.h2database:h2'
testImplementation 'org.springframework.boot:spring-boot-starter-jdbc-test'
```

For a Boot 3 target, verify that generation's test artifacts and package names;
do not copy the Boot 4 imports blindly. `spring-boot-starter-data-jdbc` selects
Spring Data JDBC, which is not required for a hand-written JdbcTemplate repository.
JPA can already supply Spring JDBC transitively. Inspect the dependency tree
before treating a coexistence change as installation of a missing capability;
declare the direct JDBC dependency when the module owns JDBC persistence.

With a suitable single DataSource and classpath, Boot configures a reusable
JdbcTemplate. Inject it in a concrete `@Repository`. Configure the DataSource
with the existing `spring.datasource.url`, username and password placeholders;
never embed production credentials in examples. Preserve driver runtime scopes
and profiles (`mysql`, `postgres`) when adapting this package's Petclinic base.

The Petclinic scripts use `database` to select `db/${database}/schema.sql` and
`data.sql`. That custom selector can remain for JDBC. `spring.sql.init.mode=always`
enables initialization for an external database when that is the intended
existing behavior. Do not combine a new migration framework with startup DDL
without choosing a single schema owner. In-memory H2 data disappears with its
database lifecycle; it does not establish persistence across application restarts.

## SQL operations and result semantics

The following Framework 7.1 signatures are appropriate for parameter binding:

```java
jdbcTemplate.query(sql, rowMapper, argument);
jdbcTemplate.queryForObject(sql, rowMapper, argument);
jdbcTemplate.update(sql, firstArgument, secondArgument);
```

Prefer these over the deprecated overloads with `Object[]` before the mapper.
Use explicit `Types` or setters for ambiguous/null parameters. For optional
nullable numeric columns, `getInt` alone conflates SQL NULL with zero; use an
appropriate wrapper extraction or `wasNull()`. For decimal amounts, use
`setBigDecimal` / `getBigDecimal` and align validation with SQL precision/scale.

`query` yields an empty list for zero rows. `queryForObject` requires exactly
one row: zero yields `EmptyResultDataAccessException`, multiple rows yield
`IncorrectResultSizeDataAccessException`. A null mapped value is not the same
as an absent row. An Optional lookup can catch only the empty-result exception,
or use `DataAccessUtils.optionalResult(jdbcTemplate.query(...))` to preserve
cardinality checking. Do not use `findFirst()` to hide unexpected duplicate rows.

A RowMapper maps the already-positioned row. It must not call `next()`, close the
ResultSet, or keep request-specific mutable state in a shared mapper. Let the
template manage its connection, statement and result-set lifecycle. In a
PreparedStatementCreator, return the statement rather than closing it before
the template executes it. Do not call `commit`, `rollback`, or `close` on the
template-managed connection.

Bind values even for IDs and search text. For dynamic ordering, map accepted
sort names to known SQL columns and directions. Binding a LIKE value prevents
SQL injection but does not escape `%`/`_` wildcard semantics; define and test
whether the user input is a pattern or literal. Use explicit selected columns,
deterministic `ORDER BY` for lists/pages, and the target dialect's pagination.

## Identity keys and writes

Use `update(PreparedStatementCreator, KeyHolder)` with generated-key extraction
enabled, preferably requesting the single ID column when supported by the driver.
`KeyHolder.getKey()` may be null and rejects multiple returned keys/rows. Check
that an insert affected one row and produced the expected key, then convert it
without silently truncating an out-of-range value. Driver behavior must be
tested; there is no universal generated-key guarantee for every database.

Map `Order` to `orders` to avoid a keyword table name. With the example's
`Integer` identity, choose a compatible integer SQL type. Match explicit-ID
fixtures and sequence handling to each dialect. JDBC updates do not detect
concurrent writes automatically: add an explicit version predicate and check
the count only if optimistic concurrency is part of the requested behavior.

There is no automatic Bean Validation lifecycle on a plain JDBC write. A
controller can invoke it through `@Valid`; another caller needs its own explicit
validation boundary. Keep database constraints for integrity regardless of
which caller invokes the repository. Do not convert all integrity failures into
a duplicate error; identify the actual constraint/business case.

For updates, distinguish matched rows from changed rows under the actual driver
configuration before mapping zero to a missing record. For example, MySQL
Connector/J's `useAffectedRows` option changes these count semantics. An update
that sets an existing row to the same values must not become a false HTTP 404.

## Transaction boundaries

Choose the transaction manager associated with the template's DataSource. A
Boot-configured single JDBC stack normally supplies it. Framework supports
`JdbcTransactionManager` and `DataSourceTransactionManager`; a manual additional
manager is unnecessary when the configured one already meets the need.

Use `org.springframework.transaction.annotation.Transactional` on a public
Spring bean operation invoked externally through its proxy, or use
`TransactionTemplate`. Plain object construction, private annotations and
self-invocation do not create the intended proxy boundary. Related statements
(for example an order and its items) must execute in one transaction.

Under the default rules, RuntimeException and Error trigger rollback, while
checked exceptions need an explicit applicable rollback rule. Existing project
global rules can change this behavior; inspect them. Do not swallow a failure
and return normally when rollback is required. `readOnly=true` is not a portable
security barrier that universally prevents writes.

For JPA/JDBC coexistence, inspect the actual manager and shared DataSource. Do
not introduce two independent managers and assume an operation is atomic across
both. JPA persistence-context state and pending changes can be stale relative
to direct SQL; define flush/refresh boundaries and test mixed operations if they
are required. A JDBC-only feature should not incidentally rewrite existing JPA
transaction behavior.

## Test selection

Boot 4.2 imports:

```java
import org.springframework.boot.jdbc.test.autoconfigure.JdbcTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.jdbc.Sql;
```

Use `@JdbcTest` and `@Import(JdbcOrderRepository.class)`. The slice configures
JDBC support but does not scan ordinary application components. Boot 4.2 also
includes SQL initialization indirectly through `@AutoConfigureJdbc` and
`@AutoConfigureDataSourceInitialization`; configure the intended
`spring.sql.init.schema-locations`, or use an explicit `@Sql` test fixture.
Choose one schema-loading path and verify it rather than running duplicate DDL.
`@DataJdbcTest` tests Spring Data JDBC, and `@DataJpaTest` tests JPA.

Slice tests are transactional and normally roll back. For a test proving the
application transaction itself, disable the surrounding test transaction with
`@Transactional(propagation = Propagation.NOT_SUPPORTED)`, invoke the actual
transactional operation and check state after the failure. A TransactionTemplate
test validates that explicit boundary; it does not validate a production proxy
annotation that it never invokes.

Use `@AutoConfigureTestDatabase(replace = Replace.NONE)` when an explicitly
configured real test database must be retained. Boot 4.2 defaults to `NON_TEST`,
so do not describe the default as unconditional replacement. Use disposable
schemas/containers and the appropriate dialect fixture. Verify actual generated
keys, null/decimal mapping, constraint failures and transaction behavior on each
claimed supported driver. An H2 compatibility mode is not the production driver.

## Full JPA migration checklist

Apply this only when the user requests removing JPA from the application:

- Replace every affected Spring Data JPA repository and its query contracts with
  explicit JDBC operations, including aggregate child writes and ordering.
- Replace JPA-annotated models/base-class inheritance; preserve domain behavior,
  identity semantics and the web contract. Remove stale EntityManager use,
  ORM cascades, dirty-checking assumptions and JPA cache assumptions.
- Replace JPA test slices with database-backed JDBC tests and revisit native
  hints that reference removed classes. Ensure component scanning finds the
  concrete JDBC repositories and does not load removed JPA beans.
- Remove JPA starters/test starters and obsolete `spring.jpa.*` settings only
  after all their consumers are migrated. Check Maven and Gradle if both exist.
- Keep the chosen DataSource, driver, SQL schemas and initialization mechanism.
  Validate behavior, SQL portability and transactions before calling it a
  JDBC-only project. Merely replacing one starter is insufficient.

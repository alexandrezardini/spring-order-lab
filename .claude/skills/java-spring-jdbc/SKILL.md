---
name: java-spring-jdbc
description: >-
  Implement Spring JDBC JdbcTemplate persistence in Java Spring Boot projects.
  Use when JdbcTemplate, explicit SQL repositories, or a JPA-to-JdbcTemplate
  adaptation is requested, including projects organized like Spring Petclinic.
  Distinguish plain Spring JDBC from Spring Data JDBC and JPA.
metadata:
  tags: [java, spring-boot, jdbc, jdbc-template, sql, implementation]
  domains: [software-engineering]
---

# Java Spring JDBC implementation

Implement the requested persistence behavior in files and verify it against a
database. This skill is an explicit extension of the JPA-based Petclinic
baseline, not a claim that upstream Petclinic uses JdbcTemplate.

## Select the persistence scope

1. Inspect the target's Boot version, build files, DataSource, schema lifecycle,
   repositories and tests. Read [the implementation contract](references/implementation.md)
   before editing. Official evidence was checked for Boot 4.2.0 and its managed
   Framework 7.1.0; [sources.md](references/sources.md) records the exact sources.
   For another Boot generation, verify its imports/artifacts before adapting.
2. An explicit JdbcTemplate request selects **Spring JDBC**. Implement concrete
   SQL repositories using `org.springframework.jdbc.core.JdbcTemplate`; do not
   substitute `JpaRepository`, Spring Data JDBC repositories or `JdbcClient`.
3. Determine whether this is a new JDBC-only project, a JDBC feature alongside
   existing JPA features, or a complete migration. Preserve unrelated features.
   A JDBC feature does not authorize removing JPA from the whole application.
4. Retain feature packages and the applicable Java/style/web conventions of the
   target. In a Petclinic-derived project, place `Order`, `JdbcOrderRepository`
   and relevant web/test classes in the `order` feature package. A separate
   repository interface is optional, not an imitation of a generated repository.

## Configure the selected stack

Use Boot-managed `spring-boot-starter-jdbc`, the selected runtime driver, and
`spring-boot-starter-jdbc-test` for the Boot 4.2 JDBC test slice. Keep validation
and web dependencies when their features use them. In dual-build projects,
update Maven and Gradle coherently; consult `java-spring-build` when available.
The contract contains exact coordinates, scope mapping and test imports.

Inject the configured `JdbcTemplate` through the repository constructor.
Preserve `spring.datasource.*`, profile/environment mappings and SQL resources.
For multiple DataSources, qualify the template and transaction manager explicitly.
Do not create a new connection pool or template per request.

## Implement the model and SQL repository

- Use a plain JavaBean model with an identifier matching the schema. For the
  Petclinic-style integer identity example, the ID is `Integer` and is null
  before insertion. Use independent JDBC classes rather than inheriting the
  JPA-annotated `BaseEntity`, `NamedEntity` or `Person` to obtain their fields.
- Write explicit SQL with columns and placeholders. Bind values with template
  arguments or PreparedStatement setters. SQL identifiers and sort directions
  require a fixed mapping/allowlist; placeholders bind values, not SQL syntax.
- Map each row with a `RowMapper`; use `BigDecimal` for decimal money and preserve
  SQL null semantics. The mapper processes its current row and does not advance
  the result set. Read the contract for absent/single/multiple-row semantics.
- For an identity insert, use `GeneratedKeyHolder` and a prepared statement
  requesting the actual generated ID column. Check the affected-row count and
  returned key; never derive an ID using `MAX(id)` or a separate unsafe lookup.
  Verify this path with the actual driver; H2 does not prove driver portability.
- Define create and update semantics explicitly. For update/delete by ID, inspect
  the affected-row count and distinguish absence from successful modification.
  Verify the driver's matched-versus-changed-row semantics before interpreting
  a zero UPDATE count as absence. A database connection or SQL error is separate.
- Let Spring translate SQL failures to `DataAccessException`. Convert only a
  demonstrated business case into a domain result; do not catch every database
  exception and return an empty Optional, empty list, or success.
- Keep validation explicit: Bean Validation annotations on a POJO are not
  automatically executed by JdbcTemplate. Validate at an invoked application/web
  boundary and enforce relevant integrity constraints in the database.

## Transactions and schema

Put related writes inside one Spring-managed transaction. Use a public
transactional operation invoked through its Spring bean proxy, or an explicit
`TransactionTemplate` boundary. Self-invocation does not activate a new proxy
transaction. Read the contract for rollback rules and mixed JPA/JDBC work.
Keep transaction boundaries in the feature; add an orchestration class only
when the operation requires it, not as a mandatory global service layer.

JDBC has no JPA dirty checking, flush, ORM cascades or naming strategy. Write
parent/child SQL in dependency order within the transaction; map table/column
names directly. Update each supported SQL dialect and relevant fixtures. Retain
the existing schema initialization/migration mechanism. Creating missing tables
does not migrate existing tables, and dropping them is not a migration strategy.

For a full JPA removal, follow the migration checklist in the contract. The
`java-spring-project` bundled initializer still materializes the original JPA
sample; selecting this skill does not magically convert that archive.

## Verify and deliver

Use `@JdbcTest` with an explicit `@Import` of the concrete repository and an
explicit test schema fixture. Test against a real JDBC database, not just a
mocked template: generated ID/read-back, missing ID, parameter binding, precision,
constraints and rollback where the feature requires them. Test application
rollback outside the slice's automatic test transaction so it cannot hide a
missing production boundary. Use MVC tests separately for POST/GET contracts.

For the Order example, read [order-example.md](references/order-example.md) and
adapt its [source assets](assets/order/Order.java); they are examples, not a
replacement for an existing domain. Run relevant tests and the target's formatter.
Report executed database/runtime modes, dependencies changed, the selected
JDBC scope, and any unverified dialect or blocked build. Distinguish an example
tested on H2 from a complete JPA migration or an HTTP implementation.

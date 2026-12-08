---
name: java-spring-tests
description: >-
  Implement or repair tests for a Java Spring Boot project explicitly following
  spring-projects/spring-petclinic. Use for MVC forms, JPA persistence, validators,
  localization, concurrency, and database integration tests in that architecture.
metadata:
  tags: [java, spring-boot, petclinic, testing]
  domains: [software-development]
---

# Java Spring tests

Implement the requested tests and run the relevant checks. The reference is
[`spring-projects/spring-petclinic` at `1a87d2987d2cb7bd4247859db286b068cad1c40c`](https://github.com/spring-projects/spring-petclinic/tree/1a87d2987d2cb7bd4247859db286b068cad1c40c).
This is a fixed source contract, not a claim about every Spring Boot project.
Use an explicitly selected different revision only after inspecting its tests
and dependencies; identify the change in the result.

## Choose the existing test seam

1. Inspect the behavior being changed, its nearest test, active build file, and
   database profile. Preserve existing user changes. Read
   [the test matrix](references/test-matrix.md) for the selected kind of test.
2. Write under `src/test/java/<base-package-path>/`, normally in the production
   package. Match nearby `*Tests` names; `I18nPropertiesSyncTest` is an existing
   singular exception. The reference uses JUnit Jupiter, AssertJ, Mockito, and
   MockMvc/Hamcrest, with package-private tests common and public integration
   classes also present. Match the local example rather than normalizing all tests.
3. Exercise observable behavior using the narrowest existing seam:
   - Plain entity/validator/formatter behavior: direct instances; use
     `MockitoExtension` and `@Mock` when a collaborator needs a test double.
   - Controller binding, validation, model, view, and redirects: `@WebMvcTest`
     and `MockMvc`, with repository collaborators supplied through `@MockitoBean`.
   - Mapping, queries, cascades, constraints, and generated IDs: `@DataJpaTest`
     with the real repositories and schema/data fixtures.
   - Real HTTP, localization, or concurrent writes: `@SpringBootTest` with
     `RANDOM_PORT`, `@LocalServerPort`, and `RestClient`.
4. Extend the matching regression coverage, including the failure branch that
   would distinguish the bug or feature from the prior behavior. For forms,
   assert the relevant field error, view, redirect, or persisted effect; a status
   assertion alone is insufficient for a binding or validation change.
5. Run targeted tests first, then the selected build's applicable full checks.
   Use the commands and database limitations in the reference. Fix failures
   caused by the change without removing assertions or changing profiles merely
   to obtain a passing run.

For an explicitly selected JdbcTemplate feature, follow `java-spring-jdbc` for
database tests: Boot 4.2 `org.springframework.boot.jdbc.test.autoconfigure.JdbcTest`,
an explicitly imported concrete repository, and a configured SQL fixture.
Neither `@DataJpaTest` nor Spring Data JDBC's `@DataJdbcTest` is the appropriate
slice for that plain JDBC branch. Keep MVC tests for the web boundary. Existing
JPA tests remain appropriate for unchanged JPA features.

## Baseline-sensitive imports and semantics

The source uses Spring Boot 4.2.0 and these imports:

```java
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
```

Copy the applicable imports from the pinned examples. An older Boot 3 test
template is not interchangeable with this baseline. `ClinicServiceTests` lives
in a test-only `service` package but directly injects repositories; its name
does not establish a production service layer.

Preserve transaction rollback for JPA tests. Real HTTP requests execute in server
transactions, so a transaction on a test method does not roll them back. Plan
fixtures and isolation accordingly; do not rely on test execution order.

Keep existing native/AOT exclusions where their examples require them. Apply
them to a new analogous test only for the same relevant limitation, rather than
disabling every new test in those modes.

## Completion

Report the files changed, tested behavior, commands and observed results, and
database/native modes actually exercised. A Docker-dependent test that was
skipped is not a successful database integration test. A cache method called
twice is smoke coverage, not proof of hit counts or invalidation. If a required
runtime or dependency is unavailable, identify the blocked check and retain the
test rather than claiming it passed.

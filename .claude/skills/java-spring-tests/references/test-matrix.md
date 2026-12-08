# Test seams and execution

All source links below refer to commit
`1a87d2987d2cb7bd4247859db286b068cad1c40c` in `spring-projects/spring-petclinic`.
Paths use the original base package; adapt that prefix when the project is renamed.

## Unit and MVC behavior

| Behavior | Source example | Implementation details |
| --- | --- | --- |
| Bean Validation | [`model/ValidatorTests.java`](https://github.com/spring-projects/spring-petclinic/blob/1a87d2987d2cb7bd4247859db286b068cad1c40c/src/test/java/org/springframework/samples/petclinic/model/ValidatorTests.java) | `LocalValidatorFactoryBean`, explicit English locale when asserting messages, assert the violation property and message. |
| Custom validator | [`owner/PetValidatorTests.java`](https://github.com/spring-projects/spring-petclinic/blob/1a87d2987d2cb7bd4247859db286b068cad1c40c/src/test/java/org/springframework/samples/petclinic/owner/PetValidatorTests.java) | `MapBindingResult`, `@Nested` invalid-input cases; cover name, type, birth date, and length constraints. |
| Formatter | [`owner/PetTypeFormatterTests.java`](https://github.com/spring-projects/spring-petclinic/blob/1a87d2987d2cb7bd4247859db286b068cad1c40c/src/test/java/org/springframework/samples/petclinic/owner/PetTypeFormatterTests.java) | Mockito repository double, direct formatter construction, print/parse and `ParseException` branches. |
| Form controller | [`owner/OwnerControllerTests.java`](https://github.com/spring-projects/spring-petclinic/blob/1a87d2987d2cb7bd4247859db286b068cad1c40c/src/test/java/org/springframework/samples/petclinic/owner/OwnerControllerTests.java) | `@WebMvcTest(OwnerController.class)`, `@MockitoBean OwnerRepository`, form `.param(...)`, model field error codes, view names, redirect URLs, pagination and ID mismatch cases. |

For pet/visit changes also inspect the sibling `PetControllerTests` and
`VisitControllerTests`: they model the parent-owner route and existing aggregate.
Use repository doubles at the same boundary instead of adding a production
service solely to make the test easier to write.

## JPA and database modes

[`service/ClinicServiceTests.java`](https://github.com/spring-projects/spring-petclinic/blob/1a87d2987d2cb7bd4247859db286b068cad1c40c/src/test/java/org/springframework/samples/petclinic/service/ClinicServiceTests.java)
uses `@DataJpaTest` and `@AutoConfigureTestDatabase(replace = Replace.NONE)`.
It uses configured H2 by default and preserves an explicitly configured database.
It tests repositories directly; writes are rolled back through the transactional
test infrastructure. Fixtures are application SQL under `resources/db/<vendor>`.
When testing a constraint, force the operation that reaches the database, as
the duplicate-name test does with `saveAndFlush`; an in-memory object assertion
cannot establish database enforcement.

| Class | Runtime and coverage | Conditions |
| --- | --- | --- |
| [`PetClinicIntegrationTests`](https://github.com/spring-projects/spring-petclinic/blob/1a87d2987d2cb7bd4247859db286b068cad1c40c/src/test/java/org/springframework/samples/petclinic/PetClinicIntegrationTests.java) | H2 by default, random HTTP port, owner pages and Spanish pet/visit forms. Calls `vets.findAll()` twice as cache smoke coverage. | No Docker required for the default H2 path. Its development `main` sets Compose lifecycle management to `NONE`. |
| [`MySqlIntegrationTests`](https://github.com/spring-projects/spring-petclinic/blob/1a87d2987d2cb7bd4247859db286b068cad1c40c/src/test/java/org/springframework/samples/petclinic/MySqlIntegrationTests.java) | `mysql` profile, static `@Container` plus `@ServiceConnection`, `org.testcontainers.mysql.MySQLContainer`, `mysql:26.10`. | `@Testcontainers(disabledWithoutDocker = true)`; excluded in native image and AOT mode. |
| [`PostgresIntegrationTests`](https://github.com/spring-projects/spring-petclinic/blob/1a87d2987d2cb7bd4247859db286b068cad1c40c/src/test/java/org/springframework/samples/petclinic/PostgresIntegrationTests.java) | `postgres` profile; Spring Boot Docker Compose enabled in tests with arguments `--force-recreate,--renew-anon-volumes,postgres`. | Uses a Docker-availability assumption and native-image exclusion. Requires Docker Compose and uses the local Compose service; it is not a PostgreSQL Testcontainers test. The availability guard is not proof that every Docker-less environment will skip before context initialization. |

Run the PostgreSQL Compose integration test only against an isolated local
development instance: its declared startup arguments recreate the service and
renew anonymous volumes. Preserve those arguments in the baseline and explain
their effect; do not point the test at a shared database.

[`MysqlTestApplication`](https://github.com/spring-projects/spring-petclinic/blob/1a87d2987d2cb7bd4247859db286b068cad1c40c/src/test/java/org/springframework/samples/petclinic/MysqlTestApplication.java)
is a development launcher/configuration, with a profile-scoped MySQL service
connection and Compose disabled. It is not itself a JUnit test class.

## Cross-cutting regressions

- [`PetClinicConcurrencyTests`](https://github.com/spring-projects/spring-petclinic/blob/1a87d2987d2cb7bd4247859db286b068cad1c40c/src/test/java/org/springframework/samples/petclinic/PetClinicConcurrencyTests.java)
  synchronizes two real HTTP form submissions with latches. It asserts exactly
  one success, one new pet, and one matching name in storage. Keep database
  uniqueness and controller error handling in the scope of such a regression;
  a mocked repository cannot reproduce the race.
- [`I18nPropertiesSyncTest`](https://github.com/spring-projects/spring-petclinic/blob/1a87d2987d2cb7bd4247859db286b068cad1c40c/src/test/java/org/springframework/samples/petclinic/system/I18nPropertiesSyncTest.java)
  checks literal text in HTML and missing base message keys in locale files.
  `messages_en.properties` is intentionally exempt because it uses fallback.
  This is not an exact equality check of locale key sets or a complete Java
  string audit. Update all required locale files when adding a message key.

## Commands

Run from the project root using the selected wrapper. These targeted filters
select existing classes; substitute actual new class names when needed:

```sh
./mvnw -Dtest=OwnerControllerTests,ClinicServiceTests test
./gradlew test --tests '*.OwnerControllerTests' --tests '*.ClinicServiceTests'
```

The commands above use standard runner filters; the repository's CI commands are
[`./mvnw -B verify`](https://github.com/spring-projects/spring-petclinic/blob/1a87d2987d2cb7bd4247859db286b068cad1c40c/.github/workflows/maven-build.yml)
and [`./gradlew build`](https://github.com/spring-projects/spring-petclinic/blob/1a87d2987d2cb7bd4247859db286b068cad1c40c/.github/workflows/gradle-build.yml).
Full runs include the database integration classes subject to their conditions;
do not present a selected H2/MVC run as full coverage.

The reference has no separate Maven Failsafe or custom Gradle integration-test
source set. `*IntegrationTests` classes are under the normal test source set.
For a full JVM verification use the appropriate CI command and inspect test
reports, including skip counts. Maven writes reports to `target/surefire-reports`;
Gradle uses `build/test-results/test` and `build/reports/tests/test`.

The [`build files`](https://github.com/spring-projects/spring-petclinic/blob/1a87d2987d2cb7bd4247859db286b068cad1c40c/build.gradle)
include JaCoCo reporting; Gradle `test` finalizes with `jacocoTestReport`, while
Maven's report execution runs at `prepare-package`. The reference does not define
a coverage percentage threshold. Add one only as an explicit project change.

---
name: java-spring-build
description: >-
  Implement Maven or Gradle build configuration, wrapper setup, dependency changes,
  and build repairs for Java Spring Boot projects explicitly following Spring
  Petclinic. Use for pom.xml, build.gradle, wrapper, or dependency work within
  that convention; not as a generic Java build policy.
metadata:
  tags: [java, spring-boot, petclinic, maven, gradle]
  domains: [software-development]
---

# Java Spring build implementation

Implement the requested build change and verify it with the project's wrapper.
The reference is `spring-projects/spring-petclinic` at commit
`1a87d2987d2cb7bd4247859db286b068cad1c40c` (2026-12-03), not an evolving `main`.
Read [the build contract](references/build-contract.md) before editing build files.
Use its pinned source links if the relevant baseline file is unavailable locally.

## Establish the build

1. Inspect the target's `pom.xml`, `build.gradle`, `settings.gradle`,
   `gradle.properties`, wrapper properties, and CI workflows that exist. Record
   the selected build tool, Java requirement, Boot version, and existing drift
   from the pinned baseline before making relevant changes.
2. Use the build tool the user selected; otherwise retain the existing tool.
   Both tools exist upstream. In a dual-build project, update both when the
   changed application dependency affects both builds, preserving scope and
   plugin differences described in the contract.
3. Check `java -version` and the selected wrapper's `--version`. The baseline
   targets Java 17. Gradle uses a Java 17 toolchain; a newer shell JVM alone does
   not prove that this toolchain is available.
4. Keep the committed wrappers and their configured distributions. For a missing
   wrapper, restore the complete corresponding wrapper set from the pinned
   source after inspecting it. Maven uses `mvnw`, `mvnw.cmd`, and
   `.mvn/wrapper/maven-wrapper.properties`; Gradle additionally requires its
   `gradle-wrapper.jar` and both wrapper scripts. Preserve executable bits.

The wrappers obtain Maven/Gradle and build dependencies; a global Maven/Gradle
installation is not required. A full JDK is required. If it is missing, identify
the concrete installation requirement and use an already authorized installation
method; do not modify shell startup files as part of dependency resolution.

## Edit dependencies and configuration

- Preserve the Boot-managed dependency model. Leave managed dependency versions
  unspecified; keep explicit WebJars and tooling versions in their existing
  properties. Add only dependencies required by the requested capability.
- Preserve artifact names from this Boot 4.2 baseline, including
  `spring-boot-starter-webmvc`, the separate `*-data-jpa-test` and
  `*-webmvc-test` starters, and Testcontainers' `testcontainers-mysql` artifact.
  Do not substitute familiar coordinates from an older Boot generation.
- Keep database drivers runtime-scoped and container integrations test-scoped.
  Retain Maven optional Devtools versus Gradle `developmentOnly`.
- Preserve formatting, nohttp, coverage, native, SBOM, and image configuration
  already present. When a build fails, diagnose the failing dependency or task;
  do not resolve failure by silently skipping quality checks or downgrading
  the baseline.
- Resolve a version conflict against the pinned build and the target's explicit
  requirements. Upgrading Boot, Java, wrapper distributions, or adding a new
  architecture is a deliberate requested deviation, not routine cleanup.
- Preserve observed asymmetries: Maven has the `css` profile and build/git-info
  configuration; Gradle has no equivalent CSS compilation task in this commit.

For explicitly requested JdbcTemplate persistence, follow `java-spring-jdbc`:
use Boot-managed `spring-boot-starter-jdbc`, the runtime driver and, on Boot 4.2,
`spring-boot-starter-jdbc-test` for JDBC slice tests. Plain JdbcTemplate does not
require `spring-boot-starter-data-jdbc`. Keep JPA dependencies while other
features still use them; remove them only as part of a complete requested JPA
migration. This is a documented extension of the pinned JPA baseline.

## Run the appropriate checks

Run commands from the project root. On Windows use `mvnw.cmd` or `gradlew.bat`.

| Purpose | Maven | Gradle |
|---|---|---|
| Resolve dependencies while compiling | `./mvnw compile` | `./gradlew classes` |
| Inspect dependency graph | `./mvnw dependency:tree` | `./gradlew dependencies` |
| Run focused tests | `./mvnw -Dtest=ClassName test` | `./gradlew test --tests '*ClassName'` |
| CI-equivalent build | `./mvnw -B verify` | `./gradlew build` |
| Start application | `./mvnw spring-boot:run` | `./gradlew bootRun` |

Dependency-report commands are diagnostic; a successful report alone does not
prove compilation or runtime dependency availability. `./mvnw install` means
publishing this project's built artifact into the local Maven repository, not
installing the Maven tool. Use it only when a local consumer needs that artifact.

For changed SCSS/WebJars CSS, follow the baseline's `./mvnw package -P css`,
including in a dual-build checkout. Do not claim Gradle regenerated CSS.
If the target is Gradle-only and lacks Maven files, use a separate scratch copy
of the pinned Maven baseline for CSS compilation, copy the target's SCSS into
it, align the Bootstrap WebJar version, and return only the generated CSS to
the target. This is an adaptation procedure, not an upstream Gradle task.
Verify the generated assets with the target's Gradle build. If this procedure
cannot run, report CSS compilation as blocked. Add a Gradle Sass task only when
that extension is requested; do not silently reintroduce Maven into the target.
For image tasks and profile-specific startup, consult `java-spring-runtime` if
available, or the pinned README and image configuration directly.

## Completion

Deliver the edited build files and wrapper files actually required, the effective
versions/scopes changed, and the checks with their observed outcomes. For
dual-build dependency changes run both builds when the environment supports them.
Report unavailable JDKs, artifact resolution failures, and Docker-dependent test
skips separately from passed checks. Do not claim the pinned external artifacts
were downloaded or the application built unless those operations succeeded.

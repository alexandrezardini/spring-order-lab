# Pinned build contract

Evidence base: [Spring Petclinic commit 1a87d2987d2cb7bd4247859db286b068cad1c40c](https://github.com/spring-projects/spring-petclinic/tree/1a87d2987d2cb7bd4247859db286b068cad1c40c).
These are observed source values, not a promise that every remote artifact remains
available. Existing target files are the source of truth for deliberate changes;
report differences from this baseline instead of silently rewriting them.

## Versions and toolchain

| Setting | Observed value | Source |
|---|---|---|
| Spring Boot parent/plugin | `4.2.0` | `pom.xml`, `build.gradle` |
| Java target/toolchain | `17` | Both builds; both CI workflows test Java 17 |
| Project group/version | `org.springframework.samples` / `4.0.0-SNAPSHOT` | Both builds |
| Maven distribution | `3.10.2` | `.mvn/wrapper/maven-wrapper.properties` |
| Maven wrapper | `3.3.4`, `only-script` | Same file; no wrapper JAR required |
| Gradle distribution | `9.9.3` | `gradle/wrapper/gradle-wrapper.properties` |
| Spring Java Format | `0.0.48` | Both builds |
| nohttp | `0.0.11` | Both builds |
| Checkstyle | `12.3.1` | Both builds; source comment preserves Java 17 support |
| JaCoCo | `0.8.16` | Both builds |
| Bootstrap / Font Awesome | `5.3.9` / `4.7.0` | Explicit WebJars version properties |

Version anchors:
[pom.xml](https://github.com/spring-projects/spring-petclinic/blob/1a87d2987d2cb7bd4247859db286b068cad1c40c/pom.xml),
[build.gradle](https://github.com/spring-projects/spring-petclinic/blob/1a87d2987d2cb7bd4247859db286b068cad1c40c/build.gradle),
[Maven wrapper](https://github.com/spring-projects/spring-petclinic/blob/1a87d2987d2cb7bd4247859db286b068cad1c40c/.mvn/wrapper/maven-wrapper.properties),
[Gradle wrapper](https://github.com/spring-projects/spring-petclinic/blob/1a87d2987d2cb7bd4247859db286b068cad1c40c/gradle/wrapper/gradle-wrapper.properties).

## Dependency mapping

All starters below use group `org.springframework.boot`. Use exact coordinates
from the selected build when editing; this map explains the intended scopes.

| Dependency set | Maven | Gradle |
|---|---|---|
| `spring-boot-starter-cache`, `-data-jpa`, `-thymeleaf`, `-validation`, `-webmvc` | Default compile | `implementation` |
| `spring-boot-starter-actuator` | Default compile | `runtimeOnly` |
| `javax.cache:cache-api`, `jakarta.xml.bind:jakarta.xml.bind-api` | Default compile | `implementation` |
| H2, Caffeine, MySQL Connector/J, PostgreSQL | `runtime` | `runtimeOnly` |
| WebJars locator lite, Bootstrap, Font Awesome | `runtime` | `runtimeOnly` |
| `spring-boot-devtools` | Optional, default compile | `developmentOnly` |
| `spring-boot-starter-data-jpa-test`, `-webmvc-test` | `test` | `testImplementation` |
| `spring-boot-testcontainers`, `spring-boot-docker-compose` | `test` | `testImplementation` |
| `org.testcontainers:testcontainers-junit-jupiter`, `testcontainers-mysql` | `test` | `testImplementation` |

`javax.cache` is intentional here; it is not a blanket rule to retain `javax.*`
in Java source. Persistence and validation use their actual Jakarta packages.

## Maven mechanics

The Boot starter parent supplies dependency/plugin management. Enforcer checks
Java against `${java.version}`. Spring Java Format validation and nohttp
Checkstyle run in `validate`. JaCoCo attaches its agent and produces its report
at `prepare-package`. The Boot plugin produces build information; the Git
commit plugin tolerates absent Git metadata. CycloneDX and the native build
plugin are also present.

The optional `css` profile unpacks Bootstrap and compiles `src/main/scss` into
`src/main/resources/static/resources/css` using LibSass `0.3.4`. The checked-in
CSS supports normal builds without running this profile. `m2e` is IDE metadata,
not an application/runtime profile. Keep the reproducible output timestamp
unless the requested release/version change calls for updating it.

## Gradle mechanics

The build uses Groovy DSL, `mavenCentral()`, dependency-management plugin
`1.1.7`, native plugin `1.1.20`, and CycloneDX plugin `3.6.1`.
`settings.gradle` sets the root project name; there are no subprojects.
JUnit Platform is enabled, and `test` finalizes with `jacocoTestReport`.
The direct SBOM task depends on Java compilation and excludes test configurations.

`gradle.properties` explicitly disables the configuration cache because of
the nohttp plugin's captured project state. AOT format/checkstyle tasks are
disabled. The build makes `formatMain` and `formatTest` depend on their relevant
Checkstyle and nohttp tasks; formatting can therefore encounter validation
errors before rewriting source. Preserve these relationships.

Image-specific settings are `BP_SPRING_CLOUD_BINDINGS_DISABLED=true` for
`bootBuildImage`, and `Spring-Boot-Native-Processed=false` in `bootJar` so ordinary
images remain JVM images. Maven applies the same bindings environment setting.

## Verification evidence

[Maven CI](https://github.com/spring-projects/spring-petclinic/blob/1a87d2987d2cb7bd4247859db286b068cad1c40c/.github/workflows/maven-build.yml)
runs `./mvnw -B verify`;
[Gradle CI](https://github.com/spring-projects/spring-petclinic/blob/1a87d2987d2cb7bd4247859db286b068cad1c40c/.github/workflows/gradle-build.yml)
runs `./gradlew build`.
The [README](https://github.com/spring-projects/spring-petclinic/blob/1a87d2987d2cb7bd4247859db286b068cad1c40c/README.md)
documents application startup, Maven image creation, and the Maven-only CSS profile.

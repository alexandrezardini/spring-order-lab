# Project shape and adaptation

All paths below are relative to the repository at
[commit 1a87d2987d2cb7bd4247859db286b068cad1c40c](https://github.com/spring-projects/spring-petclinic/tree/1a87d2987d2cb7bd4247859db286b068cad1c40c).
The bundled archive permits offline inspection of every file. This reference
describes observed organization; applying it to a new domain is an adaptation.

```text
pom.xml, mvnw, mvnw.cmd, .mvn/wrapper/
build.gradle, settings.gradle, gradle.properties, gradlew, gradlew.bat, gradle/wrapper/
.editorconfig, .gitattributes, .gitignore
docker-compose.yml
src/main/java/<base-package>/
  PetClinicApplication.java
  PetClinicRuntimeHints.java
  package-info.java
  model/                 BaseEntity, NamedEntity, Person
  owner/                 Owner, Pet, Visit, repositories, controllers, validator, formatter
  vet/                   Vet, Specialty, Vets, repository, controller
  system/                technical configuration and simple system controllers
src/main/resources/
  application.properties, application-mysql.properties, application-postgres.properties
  db/{h2,mysql,postgres}/schema.sql, data.sql
  templates/{owners,pets,vets,fragments}/
  messages/messages*.properties
  static/resources/{css,fonts,images}/
src/main/scss/
src/test/java/<base-package>/
src/test/jmeter/
src/checkstyle/
.github/workflows/
.devcontainer/
k8s/
```

`<base-package>` is `org/springframework/samples/petclinic` in upstream. There
are no Maven child modules or Gradle `include` subprojects. Package descriptors
contain package declarations and license notices, not JSpecify annotations or
Spring Modulith declarations. Templates use plural business names whereas Java
packages use the observed singular domain names.

## Renaming a new project

Use an explicit old-to-new identity map rather than a blind whole-tree string
replacement. Account for:

- Maven groupId/artifactId/name; Gradle group and `rootProject.name`.
- Java source and test paths, package statements and imports. Keep the application
  entry point above feature packages for component/entity scanning.
- Application and runtime-hints class names and their references, including
  test-application `main` methods. Preserve existing resource/reflection hints
  when the referenced functionality remains; add hints only for new native needs.
- Domain names in entities, table/column mappings, all three SQL dialects, seeded
  foreign keys, routes, templates, model attributes, messages, formatter bindings
  and behavior tests. Changing a package does not require changing business data.
- Display branding, banner and README; container image name, local database
  defaults and optional Kubernetes manifests if those assets are in scope.
- Build output names in instructions; local database credentials remain demo
  settings. An upstream localhost example is not a production deployment policy.
- `.github` workflows and dev-tool commands for a selected single build system.
  Keep `.editorconfig`, wrapper scripts/properties/JAR where applicable, nohttp
  configuration and their exact dependency links intact.

Use `rg` for the original package, application class and artifact names after
renaming. Review each occurrence; license notices, credits and provenance links
are intentionally retained. Preserve the copied `LICENSE.txt`.

## Authoritative entry points

- [Application and runtime hints](https://github.com/spring-projects/spring-petclinic/tree/1a87d2987d2cb7bd4247859db286b068cad1c40c/src/main/java/org/springframework/samples/petclinic)
- [Maven configuration](https://github.com/spring-projects/spring-petclinic/blob/1a87d2987d2cb7bd4247859db286b068cad1c40c/pom.xml)
- [Gradle configuration](https://github.com/spring-projects/spring-petclinic/blob/1a87d2987d2cb7bd4247859db286b068cad1c40c/build.gradle)
- [Resources](https://github.com/spring-projects/spring-petclinic/tree/1a87d2987d2cb7bd4247859db286b068cad1c40c/src/main/resources)
- [Tests](https://github.com/spring-projects/spring-petclinic/tree/1a87d2987d2cb7bd4247859db286b068cad1c40c/src/test)
- [License](https://github.com/spring-projects/spring-petclinic/blob/1a87d2987d2cb7bd4247859db286b068cad1c40c/LICENSE.txt)

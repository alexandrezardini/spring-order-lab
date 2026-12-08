# Formatting configuration and evidence

Reference commit: `1a87d2987d2cb7bd4247859db286b068cad1c40c` in
`spring-projects/spring-petclinic`. These are observed settings, not permission
to change another project's formatter without a Petclinic alignment request.

## EditorConfig

The [`.editorconfig`](https://github.com/spring-projects/spring-petclinic/blob/1a87d2987d2cb7bd4247859db286b068cad1c40c/.editorconfig)
sets `root = true`, UTF-8, LF, final newline, and spaces as the global default.

| File selector | Actual override |
| --- | --- |
| `*.{java,xml}` | Tabs, `indent_size = 4`, `tab_width = 4`, trim trailing whitespace. |
| `{pom,wro}.xml` | Two spaces, overriding the general XML indentation. |
| `*.{html,sql,less}` | Two-space indentation. |
| `*.gradle` | Two-space indentation. |

Do not infer a `.scss` indentation override from the `.less` selector. Existing
file layout and the relevant tool remain the guide where no override exists.

## Maven

[`pom.xml`](https://github.com/spring-projects/spring-petclinic/blob/1a87d2987d2cb7bd4247859db286b068cad1c40c/pom.xml)
pins `spring-format.version` to `0.0.48` and binds
`spring-javaformat-maven-plugin:validate` to `validate`.
It binds `maven-checkstyle-plugin:check` to `validate` with:

- `configLocation = src/checkstyle/nohttp-checkstyle.xml`;
- the repository base directory as the source directory;
- `**/*` includes, plus configured excludes for `.git`, `.idea`, target output,
  the flattened POM, and compiled classes;
- `config_loc` pointing to `src/checkstyle` for its suppressions file.

The explicit versions are Checkstyle `12.3.1`, Maven Checkstyle plugin `3.6.0`,
and nohttp `0.0.11`. The source comment retains Checkstyle 12 because Checkstyle
13 requires JDK 21 while this project targets Java 17. Keep that compatibility
decision when adding or maintaining dependencies.

```sh
./mvnw spring-javaformat:apply
./mvnw validate
```

The first command changes files; the second validates format and nohttp along
with other configured `validate`-phase checks. Neither is a test-suite result.

## Gradle

[`build.gradle`](https://github.com/spring-projects/spring-petclinic/blob/1a87d2987d2cb7bd4247859db286b068cad1c40c/build.gradle)
applies `io.spring.javaformat` `0.0.48`, `checkstyle`, and `io.spring.nohttp`
`0.0.11`. It uses the same custom nohttp XML file as the Checkstyle configuration;
the `spring-javaformat-checkstyle` dependency does not by itself enable every
rule supplied by that library.

```sh
./gradlew formatMain formatTest
./gradlew checkFormatMain checkFormatTest checkstyleNohttp
```

Select only the applicable main/test tasks for the requested edit. At this
revision `formatMain` depends on `checkstyleMain` and `checkstyleNohttp`;
`formatTest` depends on `checkstyleTest` and `checkstyleNohttp`. A nohttp problem
may therefore stop the formatter before it runs. Correct the offending input
or use an existing narrowly appropriate suppression; do not remove task
dependencies to bypass the check.

The source explicitly disables `checkstyleAot`, `checkstyleAotTest`,
`checkFormatAot`, `checkFormatAotTest`, `formatAot`, and `formatAotTest`. It also
adds AOT format checks to excluded task names. Those are generated-source task
exceptions, not an instruction to disable regular source checks.

[`gradle.properties`](https://github.com/spring-projects/spring-petclinic/blob/1a87d2987d2cb7bd4247859db286b068cad1c40c/gradle.properties)
sets `org.gradle.configuration-cache=false` with the reason that the pinned
nohttp plugin captures unserializable project state. Preserve it when maintaining
this baseline rather than enabling the cache as an unrelated optimization.

## nohttp scope

[`nohttp-checkstyle.xml`](https://github.com/spring-projects/spring-petclinic/blob/1a87d2987d2cb7bd4247859db286b068cad1c40c/src/checkstyle/nohttp-checkstyle.xml)
declares `NoHttpCheck` and `SuppressionFilter`.
[`nohttp-checkstyle-suppressions.xml`](https://github.com/spring-projects/spring-petclinic/blob/1a87d2987d2cb7bd4247859db286b068cad1c40c/src/checkstyle/nohttp-checkstyle-suppressions.xml)
contains build/dependency directories and selected binary/file extensions.
Gradle additionally declares its own input exclusions for output directories,
IDE files, class/heap/archive/image/keystore files and Spring metadata files.
Inspect the diagnostic and exact task inputs before changing an exclusion.
Prefer HTTPS documentation links; keep legitimate protocol literals such as
local HTTP test URLs rather than blindly rewriting application behavior.

## Code-shape evidence

- [`BaseEntity`](https://github.com/spring-projects/spring-petclinic/blob/1a87d2987d2cb7bd4247859db286b068cad1c40c/src/main/java/org/springframework/samples/petclinic/model/BaseEntity.java):
  mutable `Integer id`, Jakarta JPA mappings, explicit accessors and `isNew()`.
- [`OwnerController`](https://github.com/spring-projects/spring-petclinic/blob/1a87d2987d2cb7bd4247859db286b068cad1c40c/src/main/java/org/springframework/samples/petclinic/owner/OwnerController.java):
  constructor-provided repository and MVC methods in the domain package.
- [`owner/package-info.java`](https://github.com/spring-projects/spring-petclinic/blob/1a87d2987d2cb7bd4247859db286b068cad1c40c/src/main/java/org/springframework/samples/petclinic/owner/package-info.java):
  package statement and license, without a nullness annotation.
- [`OwnerControllerTests`](https://github.com/spring-projects/spring-petclinic/blob/1a87d2987d2cb7bd4247859db286b068cad1c40c/src/test/java/org/springframework/samples/petclinic/owner/OwnerControllerTests.java):
  package-private Jupiter tests, injected MockMvc, and MockitoBean repository.

Use these examples for the relevant layer. The source includes varied comment,
visibility, and import ordering choices; those examples do not imply additional
enforced lint rules beyond the checked configuration.

---
name: java-spring-style
description: >-
  Implement or correct Java and resource-file style in a project explicitly
  following spring-projects/spring-petclinic. Use for Spring JavaFormat,
  EditorConfig, nohttp checks, or a Petclinic code-convention review and fix.
metadata:
  tags: [java, spring-boot, petclinic, code-style]
  domains: [software-development]
---

# Java Spring code style

Apply the conventions of
[`spring-projects/spring-petclinic` at `1a87d2987d2cb7bd4247859db286b068cad1c40c`](https://github.com/spring-projects/spring-petclinic/tree/1a87d2987d2cb7bd4247859db286b068cad1c40c)
to the requested change. Inspect the target's existing conventions first. A
different user-selected baseline must be inspected explicitly; do not silently
upgrade formatters or impose another Java style guide.

## Implement and format

1. Read `.editorconfig`, the selected build file, and the nearest analogous
   production/test class before editing. For exact file rules and plugin
   boundaries, read [the configuration reference](references/style-contract.md).
2. Preserve the source's feature-oriented package placement. Write ordinary
   Java classes with explicit members/accessors and constructor injection for
   production collaborators where the analogous class uses it. Keep existing
   visibility and API shapes; formatter work does not authorize architectural
   changes or adding Lombok, records, generated mappers, or new abstractions.
3. Match the source's Java 17 baseline and applicable Jakarta APIs. Persistence
   annotations apply to the JPA branch; an explicitly selected JdbcTemplate
   model is a plain JavaBean as described by `java-spring-jdbc`.
   Keep legitimate Java SE `javax` APIs and the existing `javax.cache` dependency;
   a blanket `javax`-to-`jakarta` replacement is incorrect.
4. Apply the configured formatter to changed Java and test sources. Follow the
   file-specific EditorConfig rules for other files. Inspect the diff after any
   formatter task because the upstream tasks can cover all source files.
   Preserve unrelated user edits and avoid including unrelated formatting churn.
5. Run the selected formatter validation and nohttp checks. Resolve problems
   in the change; preserve the baseline's versions, suppressions, and AOT task
   exclusions unless changing them is the explicit task.

## Source conventions, not invented policies

- Java indentation uses tabs with width four. `pom.xml` uses two spaces; XML in
  general uses tabs. HTML/SQL/LESS and Gradle files use two spaces. Keep UTF-8,
  LF, and a final newline. Let Spring JavaFormat resolve Java layout details.
- Baseline JPA entities use mutable JavaBean-style state, explicit getters/setters,
  and inherited nullable-before-persist `Integer` IDs. Preserve meaningful null
  states and `isNew()` rather than substituting primitive IDs for style.
- This commit does not use JSpecify, `@NullMarked`, or a package-level nullness
  policy. Its `package-info.java` files are package declarations with license
  comments. Do not add a nullness framework as a supposed upstream requirement.
- Test injection often uses `@Autowired` fields and `@MockitoBean`; production
  controller dependencies commonly use constructors. Match the layer being
  edited rather than turning one pattern into a universal prohibition.
- Preserve upstream license headers and attribution in copied/modified source.
  New derivative files should follow the repository's license convention without
  inventing historical authorship or changing all copyright years. Comment and
  import layout varies in source; keep nearby meaningful documentation and use
  the formatter instead of inventing a stronger lint policy.
- The configured Checkstyle file runs `NoHttpCheck` with suppressions. Having
  Checkstyle dependencies does not mean Google Style, Sun Style, a custom naming
  rule set, or a line-length gate is enabled.

## Verification and result

From the root, the Maven formatting command is
`./mvnw spring-javaformat:apply`; `./mvnw validate` runs format validation plus
the configured nohttp validation. For Gradle, use the existing `formatMain` and
`formatTest` tasks when changing those sources, then `checkFormatMain`,
`checkFormatTest`, and `checkstyleNohttp` as applicable. Read the reference for
the Gradle dependency ordering that may affect a formatting run.

When a code change also needs full build validation, use `./mvnw -B verify` or
`./gradlew build` for the selected build. For style-only changes, report the
specific checks performed without implying the whole test suite ran. State any
unresolved formatting/build failure with its cause; never disable the check to
make the result appear compliant.

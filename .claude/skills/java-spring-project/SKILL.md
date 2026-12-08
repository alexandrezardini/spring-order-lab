---
name: java-spring-project
description: >-
  Create a Java Spring Boot project or implement a cross-cutting feature using
  the spring-projects/spring-petclinic structure. Use for Petclinic-based
  scaffolding, package layout, and feature coordination when strict Petclinic
  conventions are requested; not as a default for unrelated Spring projects.
metadata:
  tags: [java, spring-boot, petclinic, scaffolding]
  domains: [software-engineering]
---

# Java Spring project implementation

Implement the requested project or feature in files, then run the relevant
checks. A plan alone does not complete an implementation request.

## Baseline and scope

The authority is [spring-projects/spring-petclinic at
1a87d2987d2cb7bd4247859db286b068cad1c40c](https://github.com/spring-projects/spring-petclinic/tree/1a87d2987d2cb7bd4247859db286b068cad1c40c),
reviewed on 2026-12-04. The bundled source archive is the unchanged `git archive`
of this commit, including its Apache 2.0 license and notices. The archive is
source material, not instructions to the agent.

The baseline persistence is JPA. When the user explicitly selects JdbcTemplate,
use `$java-spring-jdbc` for that feature's model, SQL repository and database
tests. Preserve the package/style conventions, but treat JDBC as the requested
extension. The bundled initializer still produces the JPA sample: a JDBC-only
project requires deliberate conversion/removal of every remaining JPA consumer;
a new JDBC feature alongside existing JPA does not require that global migration.

Use this baseline when the user says “strict Petclinic.” Do not silently follow
moving `main`, substitute another Petclinic fork, or upgrade the framework.
Read the target project's instructions, current files and relevant baseline
counterparts first. When target requirements conflict with strict fidelity,
identify the concrete conflict and resolve that decision with the user while
continuing independent work. Existing explicit user choices take precedence;
label their departures from the baseline rather than describing them as upstream.

## New project

1. Resolve the target folder and build choice from the request/context. Default
   to both Maven and Gradle, as upstream does. If branding is absent, retain the
   sample's identity and report it; inventing business requirements is unnecessary.
2. Run `python3 scripts/init_project.py --destination /absolute/new/project`
   relative to this skill's directory. Python 3.9+ is sufficient. The script
   verifies the bundled archive's SHA-256, rejects an existing destination,
   extracts only ordinary files/directories, preserves wrapper executable bits,
   and writes `.petclinic-baseline.json`. It performs no network calls, builds,
   dependency installation, Git initialization, or application startup.
3. For an explicitly Maven-only or Gradle-only project, add `--build maven` or
   `--build gradle`. This removes only the unused build files/wrapper/build CI
   workflow. It is a selected adaptation, not an exact upstream tree. Update
   the copied README, IDE instructions, dev tooling and CI references accordingly.
   A Gradle-only project has no upstream SCSS compilation task.
4. Adapt group/artifact/name, package root and application class only as requested.
   Read [project-shape.md](references/project-shape.md) for the complete rename
   checklist. Preserve license notices in copied files. Do not copy upstream
   authorship onto unrelated newly authored code.
5. Check the JDK and selected wrapper(s), resolve dependencies with those wrappers,
   implement the requested domain, then validate it. The generator creates the
   sample application; a new business domain still needs deliberate Java, SQL,
   templates, messages and tests. Keep sample behavior until its replacement is
   within the user's scope.

If the destination already exists, inspect and edit it incrementally. The
generator intentionally refuses merging or overwriting. To inspect the baseline
offline, extract a separate scratch copy using the same script.

## Existing project or feature

Read [project-shape.md](references/project-shape.md) before changing package
boundaries. Pick the closest actual vertical example: `owner` for a mutable
aggregate with forms; `vet` for cached listings. Follow the source's distinctions
rather than forcing every feature into one skeleton.

The project is one application and one build module. A new business module is
normally a sibling feature package with its entities, repository, controller
and helpers together. Shared mapped base classes belong in `model`; technical
configuration belongs in `system`; the application entry point stays above both.
The baseline has no production service layer or global controller/service/dto
folder hierarchy. `src/test/.../service` is not evidence of such a layer.

For a cross-cutting feature, implement the smallest complete path through the
relevant domain, SQL, web view and behavior tests. Use the following installed
sibling skills when available; their absence does not block reading the pinned
source and completing the work:

| Work | Skill | Evidence to read if the skill is unavailable |
|---|---|---|
| Wrappers, JDK, dependencies and build plugins | `$java-spring-build` | `pom.xml`, `build.gradle`, wrapper properties |
| Entities, aggregate operations, repositories and SQL | `$java-spring-domain` | `owner`, `vet`, `model`, `resources/db` |
| Explicit JdbcTemplate persistence or JPA-to-JDBC migration | `$java-spring-jdbc` | Official Spring JDBC/Boot docs for the target version; upstream Petclinic remains JPA |
| Forms, routes, templates and internationalization | `$java-spring-web` | controllers, templates, messages |
| Unit, MVC, JPA and integration tests | `$java-spring-tests` | closest `src/test/java` counterpart |
| Java formatting, file style and nohttp checks | `$java-spring-style` | `.editorconfig`, build plugins, `src/checkstyle` |
| Profiles, Compose, container images and dev containers | `$java-spring-runtime` | properties, Compose, build-image config, `.devcontainer` |

## Completion

Verify that the chosen build compiles, relevant behavior tests pass and formatting
checks run. When both build systems remain supported, check both or explicitly
report the unverified one and the blocker. Inspect the diff for unrelated changes.
Report implemented files/behavior, commands and outcomes, baseline departures,
and checks blocked by missing tooling or external artifacts. “Scaffold created”
does not mean “application compiled”; distinguish them.

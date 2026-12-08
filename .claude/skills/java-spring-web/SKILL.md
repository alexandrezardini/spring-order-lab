---
name: java-spring-web
description: >-
  Implement Spring MVC controllers, Thymeleaf forms and views, binding,
  pagination, formatters, and message bundles in Java projects explicitly
  following spring-projects/spring-petclinic. Use for a web feature or form change
  under that reference architecture, rather than a generic REST-only service.
metadata:
  tags: [java, spring-boot, petclinic, spring-mvc, thymeleaf, implementation]
  domains: [software-engineering]
---

# Java Spring Web Implementation

Implement the requested web behavior in the target project using
`spring-projects/spring-petclinic` commit
`1a87d2987d2cb7bd4247859db286b068cad1c40c` (2026-12-03).
Read [the web evidence](references/web-patterns.md), then the analogous source
files from that pinned checkout or its GitHub links before editing.

## Choose the matching flow

- Editable feature: model the flow on `OwnerController` and the owner templates.
- Nested aggregate child: use `PetController` or `VisitController`, with the
  owner loaded from the URL and mutations saved through `OwnerRepository`.
- Read-only catalog: use `VetController` and `vets/vetList.html`.

The default is server-rendered MVC with Thymeleaf. The existing `/vets` method
returns a `Vets` wrapper with `@ResponseBody` inside a `@Controller`; it does not
establish a REST CRUD architecture. If the user explicitly requests REST,
authentication, a global exception contract, or a separate frontend, identify
that requested adaptation rather than presenting it as an upstream convention.
Keep unrelated existing project behavior intact.

The web contract can also use a requested JdbcTemplate-backed feature. In that
case use the concrete JDBC repository and plain model from `java-spring-jdbc`,
while retaining applicable binding/validation and view conventions. JPA repository
types in the baseline examples are not requirements for that explicit branch.

## Implement controllers and binding

1. Put the controller in the feature package beside its domain/repositories.
   Follow the package-private `@Controller` class and constructor-injected
   `private final` repository fields in the reference; public handler methods
   return view names, redirects, or the existing `ModelAndView` pattern.
2. Use `@ModelAttribute` to load or create form backing objects before handlers.
   Resolve IDs from path variables. For children, resolve within the selected
   parent aggregate instead of trusting a submitted parent or child identity.
3. Define `@InitBinder` allowed fields for editable values only, following the
   exact reference flow. Exclude IDs, collections, and unrelated nested fields.
   An existing hidden `id` input in the pet template does not authorize ID
   binding: the model object is loaded by the URL and the binder excludes it.
4. Put `BindingResult` immediately after the `@Valid` form object. Return the
   same form view when validation fails; save only after validation succeeds.
   On success, use the reference's redirect and flash-message pattern.
5. Retain existing entity/validator checks and controller-specific date,
   duplicate, and identity checks. Use form field error codes with
   `rejectValue`; do not convert validation failures into a success redirect.
6. For option-object binding, mirror `PetTypeFormatter`: a `@Component`
   implementing `Formatter<T>`, constructor-injected repository, matching
   display names, and `ParseException` for unknown input. Read the reference
   before changing the select to submit IDs; upstream submits names.

Read the relevant contract in [web-patterns.md](references/web-patterns.md)
when editing search/pagination, nested pet/visit forms, JSON output, or errors.
Preserve quirks that are outside the requested change. Do not claim missing
entity exceptions map to HTTP 404: the baseline throws
`IllegalArgumentException` and has no custom global 404 translation.

## Implement the rendered interface

- Put templates in `src/main/resources/templates/<feature>/` with camel-case
  names matching the controller view string. Reuse
  `fragments/layout :: layout`, `fragments/inputField :: input`, and
  `fragments/selectField :: select` where applicable.
- Bind forms with `th:object` and fields with `th:field`; show validation via
  the existing fragment's `#fields` / `th:errors` behavior. Keep view names,
  model attribute names, fields, and binder allowlists aligned.
- Use `#{messageKey}` for added static UI labels and error messages from
  `src/main/resources/messages/messages*.properties`. Add keys to the base and
  existing translated bundles; `messages_en.properties` intentionally uses
  fallback and is exempt from key synchronization. Existing literal Java flash
  messages are source behavior, not evidence that all Java strings are localized.
- Keep the existing session-based locale resolver, English default, and `lang`
  request parameter. Do not replace the locale strategy during a form change.
- Place static resources beneath `src/main/resources/static/resources` and
  SCSS beneath `src/main/scss`. Preserve the Bootstrap/WebJars approach.
  SCSS changes use Maven's `css` profile; no corresponding Gradle CSS task is
  defined by this baseline. Do not hand-edit generated CSS as the only change.
  In a Gradle-only target, compile its SCSS in a separate pinned Maven scratch
  copy with the target's Bootstrap version, then return the generated CSS and
  validate the target with Gradle. Label this as an adaptation procedure; a new
  Gradle Sass task requires an explicitly requested extension.
- When changing template expressions or resources that matter to native images,
  inspect `PetClinicRuntimeHints` and the target's native tests. Add only hints
  required by that change; JVM tests alone do not establish native compatibility.

## Verify and deliver

Exercise the changed flow with the repository's MVC test style: MockMvc,
`org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest`, and
`org.springframework.test.context.bean.override.mockito.MockitoBean` for
repository collaborators. Preserve the formatter inclusion used by pet tests.
Verify successful form submission, invalid input, model/view or redirect
contract, and relevant boundary cases such as submitted IDs, pagination bounds,
or child ownership. Run i18n synchronization checks when editing labels.

Use the selected Maven/Gradle wrapper and existing formatting checks. Report
which tests actually ran and any unavailable browser/native/database coverage.
Deliver the working controller/templates/resources and tests; do not substitute
a generic controller example or a proposed plan for authorized implementation.

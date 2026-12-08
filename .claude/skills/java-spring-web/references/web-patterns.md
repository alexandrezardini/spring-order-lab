# Web Evidence and Flow Contracts

Baseline: `spring-projects/spring-petclinic` commit
`1a87d2987d2cb7bd4247859db286b068cad1c40c`.
The [pinned source tree](https://github.com/spring-projects/spring-petclinic/tree/1a87d2987d2cb7bd4247859db286b068cad1c40c)
contains the authoritative files. Java paths below use
`src/main/java/org/springframework/samples/petclinic/`.

## Owner forms and search

Read [OwnerController](https://github.com/spring-projects/spring-petclinic/blob/1a87d2987d2cb7bd4247859db286b068cad1c40c/src/main/java/org/springframework/samples/petclinic/owner/OwnerController.java)
before adapting this flow.

| Concern | Existing contract |
| --- | --- |
| Form preparation | `@ModelAttribute("owner")`: new object without owner ID, otherwise `findById(...).orElseThrow(...)` |
| Binding | Only `firstName`, `lastName`, `address`, `city`, `telephone` |
| Create | GET/POST `/owners/new`; view `owners/createOrUpdateOwnerForm`; valid POST saves and redirects to `/owners/<id>` |
| Edit | GET/POST `/owners/{ownerId}/edit`; compares model ID to path ID, assigns the path ID, saves, redirects to detail |
| Detail | GET `/owners/{ownerId}` returns `ModelAndView("owners/ownerDetails")` containing owner |
| Find form | GET `/owners/find` returns `owners/findOwners` |
| Search | GET `/owners`, one-based `page` default 1; null last name becomes empty, other input is stripped; derived prefix query |
| Search outcomes | Empty result adds `lastName/notFound`; exactly one total match redirects to detail; multiple results render list |

Owner and vet pagination use page size 5 and convert one-based UI pages to
zero-based `PageRequest.of(Math.max(page,1)-1,5)`. After querying, invalid page
bounds redirect to page 1. Owner search preserves its nonempty last-name filter
on that redirect. List model attributes are `currentPage`, `totalPages`,
`totalItems`, plus `listOwners` or `listVets`.

These are concrete sample contracts. For a different requested feature, adapt
route nouns and field names while keeping preparation/binding/error/redirect
structure. Do not create pagination services or generic base controllers that
the source does not use.

## Pet and visit forms

Read [PetController](https://github.com/spring-projects/spring-petclinic/blob/1a87d2987d2cb7bd4247859db286b068cad1c40c/src/main/java/org/springframework/samples/petclinic/owner/PetController.java)
and [VisitController](https://github.com/spring-projects/spring-petclinic/blob/1a87d2987d2cb7bd4247859db286b068cad1c40c/src/main/java/org/springframework/samples/petclinic/owner/VisitController.java).

- Pet routes are under `/owners/{ownerId}`: `/pets/new` and
  `/pets/{petId}/edit`. `@ModelAttribute` supplies `owner`, `pet`, and `types`.
  The pet binder installs `new PetValidator()` and allows only `name`,
  `birthDate`, and `type`. The owner binder has the owner field allowlist.
- `PetValidator` checks required name/birth date, maximum name length 30, and
  type for new pets. Controller checks reject future birth dates and another
  pet with the same name in the owner; comparison handles the edited pet's ID.
- Pet writes save/flush the owner and translate only recognized
  `unique_owner_pet_name` violations into the `name/duplicate` form error;
  unrelated `DataIntegrityViolationException` is rethrown. The MySQL schema
  has an unnamed unique constraint, so equivalent translation there is not a
  verified cross-dialect guarantee.
- `PetTypeFormatter` prints the name, or `<null>` if absent; parsing scans
  `findPetTypes()` and compares names with `Objects.equals`. Unknown names
  throw `ParseException`. `selectField.html` submits the displayed item value,
  not a numeric ID.
- Visit creation is GET/POST
  `/owners/{ownerId}/pets/{petId}/visits/new`. Preparation loads the owner and
  child, rejects a missing child with `IllegalArgumentException`, adds a fresh
  visit, and supplies `pet`/`owner` to the model. Only `date` and `description`
  are bindable. The handler persists through the owner.
- A visit defaults to tomorrow; `minVisitDate` is tomorrow; submitted dates
  today or earlier produce `date/typeMismatch.visitDate`. The source does not
  add `@NotNull` to the date field. Do not claim an unimplemented null-date
  constraint, or copy veterinary date rules into an unrelated domain.

## Views, messages, and errors

Read the [templates](https://github.com/spring-projects/spring-petclinic/tree/1a87d2987d2cb7bd4247859db286b068cad1c40c/src/main/resources/templates),
[WebConfiguration](https://github.com/spring-projects/spring-petclinic/blob/1a87d2987d2cb7bd4247859db286b068cad1c40c/src/main/java/org/springframework/samples/petclinic/system/WebConfiguration.java),
and [I18nPropertiesSyncTest](https://github.com/spring-projects/spring-petclinic/blob/1a87d2987d2cb7bd4247859db286b068cad1c40c/src/test/java/org/springframework/samples/petclinic/system/I18nPropertiesSyncTest.java)
when changing the rendered UI.

- Layout calls use `th:replace="~{fragments/layout :: layout (~{::body},'owners')}"`
  or the matching navigation key. Reuse the existing form fragments rather
  than copying their field/error markup into every page.
- Forms use `th:object`, `method="post"`, and `th:field` in fragments.
  `owner['new']` / `pet['new']` selects create/update labels. Controller view
  strings omit the `.html` extension and template-root prefix.
- The base bundle is `messages/messages.properties`, configured by
  `spring.messages.basename=messages/messages`. Locale is stored in the session;
  the default is English and `?lang=...` changes it.
- The i18n test requires base keys in each translated bundle except the
  fallback-only `messages_en.properties`. Its HTML literal scan has limitations;
  a green scan does not prove that every Java flash message or every rendered
  string has been translated. Preserve existing fallback behavior.
- `system/CrashController` deliberately throws at `/oups`, and
  `templates/error.html` provides the error view. Missing owners also raise
  `IllegalArgumentException`. There is no baseline `@ControllerAdvice` or
  established JSON `ProblemDetail`/404 contract.

## Catalog response and native hints

[VetController](https://github.com/spring-projects/spring-petclinic/blob/1a87d2987d2cb7bd4247859db286b068cad1c40c/src/main/java/org/springframework/samples/petclinic/vet/VetController.java)
serves the paginated HTML page at `/vets.html` and a `@ResponseBody Vets`
wrapper at `/vets`. `Vets` carries a lazily initialized list exposed by
`getVetList()` and JAXB annotations. Preserve the wrapper shape rather than
silently replacing it with a raw collection or a new REST envelope. JAXB
annotations alone do not prove an XML media-type contract; check configured
converters and tests before promising XML.

`PetClinicApplication` imports `PetClinicRuntimeHints`. The hints cover database
and message resources, selected serialization types, and reflection for
Thymeleaf `Temporals.format`, `Strings.listJoin`, and `Numbers.sequence`.
Inspect this file when introducing a new expression in native-supported flows.

## Verification targets

Tests live in `src/test/java/org/springframework/samples/petclinic`:

- `owner/OwnerControllerTests`: create/edit validation, ID mismatch, last-name
  trimming, search cardinality, and pagination bounds.
- `owner/PetControllerTests`: MVC slice with an explicit `PetTypeFormatter`
  include filter; repository mocks for owner/type; duplicate/date/type/form
  failures, successful edits, and recognized database violations.
- `owner/VisitControllerTests`: creation and future-date/description checks.
- `owner/PetTypeFormatterTests`: display, successful parse, unknown value.
- `vet/VetControllerTests`: HTML model and response-body contract.
- `system/I18nPropertiesSyncTest`: changed label resources and HTML literals.

Copy actual imports from the selected version. The baseline uses Boot 4's
`org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest` and Spring's
`@MockitoBean`, not older Boot `@MockBean` examples.

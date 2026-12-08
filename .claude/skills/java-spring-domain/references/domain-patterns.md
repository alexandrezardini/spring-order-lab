# Domain Evidence and Adaptation Rules

All paths below belong to `spring-projects/spring-petclinic` at
`1a87d2987d2cb7bd4247859db286b068cad1c40c`. Java paths use the prefix
`src/main/java/org/springframework/samples/petclinic/`.
The [pinned source tree](https://github.com/spring-projects/spring-petclinic/tree/1a87d2987d2cb7bd4247859db286b068cad1c40c)
is the authority if a summary omits a detail. Read the analogous files before
writing code; adapt identifiers and business behavior, not the architecture.

## Model and package decisions

| Source | Observed pattern | Implementation consequence |
| --- | --- | --- |
| `model/BaseEntity.java` | `@MappedSuperclass`, `Serializable`, identity-generated `Integer` ID, null ID means new | Keep nullable creation state; use explicit accessors |
| `model/NamedEntity.java` | Extends base, `@Column @NotBlank` name, null-safe `toString()` | Use for truly named domain objects |
| `model/Person.java` | First/last name, `@Column(length=30)`, `@Size(max=30)`, `@NotBlank` | Use for person-like objects, not arbitrary entity reuse |
| `owner`, `vet` | Feature packages with mixed technical roles | Keep the feature together rather than creating top-level entity/repository/controller directories |
| `model/package-info.java`, `owner/package-info.java` | Plain package declarations and documentation/license | No JSpecify/nullability scheme is established |
| `system` | Web/cache/system configuration and simple system controllers | Keep shared infrastructure separate from business features |

[BaseEntity](https://github.com/spring-projects/spring-petclinic/blob/1a87d2987d2cb7bd4247859db286b068cad1c40c/src/main/java/org/springframework/samples/petclinic/model/BaseEntity.java)
and [Owner](https://github.com/spring-projects/spring-petclinic/blob/1a87d2987d2cb7bd4247859db286b068cad1c40c/src/main/java/org/springframework/samples/petclinic/owner/Owner.java)
are the starting examples. The production tree has no service package. The test
class `service/ClinicServiceTests` is not evidence of a production service layer.

## Relationship behavior

- `Owner` extends `Person`, maps `owners`, and owns a final initialized
  `List<Pet>` using `@OneToMany(cascade=ALL, fetch=EAGER)`,
  `@JoinColumn(name="owner_id")`, and `@OrderBy("name")`.
- `Pet` extends `NamedEntity`, maps `pets`, and references `PetType` using
  `@ManyToOne` / `type_id`. It owns a final `LinkedHashSet<Visit>` using
  `@OneToMany(cascade=ALL, fetch=EAGER)`, `pet_id`, and `@OrderBy("date ASC")`.
  Its public visit accessor returns `Collection<Visit>`.
- `Visit` extends `BaseEntity`, maps `visits`, maps its date to `visit_date`,
  and initializes that date to tomorrow. Dates use `LocalDate` and
  `@DateTimeFormat(pattern="yyyy-MM-dd")`.
- `Vet` extends `Person`, maps `vets`, and holds a many-to-many eager specialty
  set through `vet_specialties(vet_id,specialty_id)`. Its internal set is lazily
  initialized; its public accessor returns a name-sorted list.
- Child mutations are persisted by saving the owner. Pet creates/updates use
  `saveAndFlush` so database constraint exceptions surface inside the handler;
  visit creation uses `save` after `owner.addVisit`.

[Pet](https://github.com/spring-projects/spring-petclinic/blob/1a87d2987d2cb7bd4247859db286b068cad1c40c/src/main/java/org/springframework/samples/petclinic/owner/Pet.java),
[Visit](https://github.com/spring-projects/spring-petclinic/blob/1a87d2987d2cb7bd4247859db286b068cad1c40c/src/main/java/org/springframework/samples/petclinic/owner/Visit.java),
and [Vet](https://github.com/spring-projects/spring-petclinic/blob/1a87d2987d2cb7bd4247859db286b068cad1c40c/src/main/java/org/springframework/samples/petclinic/vet/Vet.java)
establish these exact mappings. They do not establish `EAGER`, `CascadeType.ALL`,
or bidirectional relationships as defaults for every new relationship.

## Repository contracts

| Source | Contract |
| --- | --- |
| `owner/OwnerRepository.java` | `JpaRepository<Owner,Integer>`; `Page<Owner> findByLastNameStartingWith(String, Pageable)`; `Optional<Owner> findById(Integer)` |
| `owner/PetTypeRepository.java` | `JpaRepository<PetType,Integer>`; `@Query("SELECT ptype FROM PetType ptype ORDER BY ptype.name") List<PetType> findPetTypes()` |
| `vet/VetRepository.java` | `Repository<Vet,Integer>`; `findAll()` returns `Collection<Vet>`, overload accepts `Pageable` and returns `Page<Vet>`; both read-only transactional and cached as `vets` |

[OwnerRepository](https://github.com/spring-projects/spring-petclinic/blob/1a87d2987d2cb7bd4247859db286b068cad1c40c/src/main/java/org/springframework/samples/petclinic/owner/OwnerRepository.java)
and [VetRepository](https://github.com/spring-projects/spring-petclinic/blob/1a87d2987d2cb7bd4247859db286b068cad1c40c/src/main/java/org/springframework/samples/petclinic/vet/VetRepository.java)
deliberately differ. Preserve those differences instead of standardizing all
repositories to one base interface or annotation set.

## Validation and SQL

Existing constraints include person names up to 30 characters; owner address up
to 255, city up to 80, and a required ten-digit telephone; visit description
required and up to 255. `PetValidator` requires a nonblank name up to 30,
a birth date, and a type for new pets. Controllers reject future pet birth
dates, duplicate pet names for the same owner, and visit dates today or earlier.
These rules are specific to the sample domain. SQL and Bean Validation do not
perfectly mirror every nullable column or every field length; preserve observed
behavior and implement only the requested corrections.

`application.properties` selects `db/${database}/schema.sql` and `data.sql`,
sets `ddl-auto=none`, disables open-in-view, and uses
`PhysicalNamingStrategySnakeCaseImpl`. SQL owns schema creation.

| Dialect | ID strategy and relevant differences |
| --- | --- |
| H2 | `INTEGER GENERATED BY DEFAULT AS IDENTITY`; drops/recreates tables; `VARCHAR_IGNORECASE` for owner last name and pet name; named `unique_owner_pet_name` constraint |
| MySQL | `INT(4) UNSIGNED ... AUTO_INCREMENT`; `CREATE TABLE IF NOT EXISTS`, InnoDB; inline unnamed `UNIQUE(owner_id,name)`; comparison follows the database collation |
| PostgreSQL | `INT GENERATED BY DEFAULT AS IDENTITY`; `CREATE TABLE IF NOT EXISTS`; text columns; named unique index on `(owner_id, LOWER(name))` |

Read the [H2 schema](https://github.com/spring-projects/spring-petclinic/blob/1a87d2987d2cb7bd4247859db286b068cad1c40c/src/main/resources/db/h2/schema.sql),
[MySQL schema](https://github.com/spring-projects/spring-petclinic/blob/1a87d2987d2cb7bd4247859db286b068cad1c40c/src/main/resources/db/mysql/schema.sql),
and [PostgreSQL schema](https://github.com/spring-projects/spring-petclinic/blob/1a87d2987d2cb7bd4247859db286b068cad1c40c/src/main/resources/db/postgres/schema.sql).
Preserve dependency order for fixtures and indexes. Explicit-ID fixtures and
identity sequence handling must remain consistent within each dialect.

Known fidelity limitation: `PetController` translates a
`DataIntegrityViolationException` only when its message contains
`unique_owner_pet_name`. MySQL's schema does not name its unique constraint that
way. Do not claim identical exception-to-form behavior or case sensitivity
across databases without running those cases. A requested portability fix is a
documented change to the baseline, not a reason to silently edit all schemas.

## Behavioral evidence to exercise

- `src/test/java/.../owner/OwnerTests.java`: aggregate add/lookup behavior.
- `src/test/java/.../owner/PetValidatorTests.java`: required/length validation.
- `src/test/java/.../service/ClinicServiceTests.java`: repository slices,
  generated IDs, updates, cascading visits, duplicate pet names per owner, and
  the same name allowed for different owners.
- `src/test/java/.../PetClinicConcurrencyTests.java`: two concurrent form posts
  must produce one new pet and one successful addition.

Here `...` expands to `org/springframework/samples/petclinic`.
Use the nearest test as an execution pattern, not as proof that unrun database
profiles or newly added behavior already work.

# Pizza Java

Spring Boot REST API for managing pizzas.

## Tech Stack
- Java 21, Spring Boot 3.4.x, Gradle (Kotlin DSL)
- PostgreSQL + Spring Data JPA + Flyway migrations
- Jakarta Bean Validation

## Build & Test
- `./gradlew build` — compile and run tests
- `./gradlew test` — run tests only
- `./gradlew bootRun --args='--spring.profiles.active=local'` — run locally against Postgres

## Project Layout
- `src/main/java/com/example/pizza/` — application code
  - `controller/` — REST controllers
  - `model/` — JPA entities
  - `repository/` — Spring Data repositories
  - `service/` — business logic
- `src/main/resources/db/migration/` — Flyway SQL migrations
- `src/test/` — tests (use H2 in-memory DB via `test` profile)

## Conventions
- Flyway migrations: `V{number}__{description}.sql`
- REST endpoints under `/api/`
- Use constructor injection (no `@Autowired` on fields)
- Profiles: `local` for local Postgres, `test` for H2 test DB

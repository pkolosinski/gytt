# Server (`server/`)

Ktor 3 + PostgreSQL + Flyway backend.

## Commands

- Check: `./gradlew :contract:check :server:app:check :server:modules:ping:check --quiet`
- Format: `./gradlew :contract:ktlintFormat :server:app:ktlintFormat :server:modules:ping:ktlintFormat`
- Build fat JAR: `./gradlew :server:app:shadowJar`

## Rules & Gotchas

- One Gradle module per capability under `server/modules/<name>/`.
- Only `*Module.kt` is `public`; everything else in a capability module must be `internal` (enforced by `ModuleBoundaryTest` via Konsist).
- Flyway SQL migrations live in `server/app/src/main/resources/db/migrations/` (ask-gated).
- Any change to `:contract` DTOs requires updating `contracts/openapi.yaml` (`OpenApiDriftTest` fails on drift) and running `just codegen`.
- PowerSync replicates tables included in the `powersync` Postgres publication; add new synced tables to the publication in their migration.

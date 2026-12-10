# 0003: Storage — PostgreSQL on Server, PowerSync SQLite on Android

## Context

GYST needs durable personal storage on the self-hosted server and offline-first local storage on Android (web is online-only; see ADR 0004). Although v1 is single-user, the server database must cleanly support future accounts, profiles, credentials, preferences, and fine-grained resource sharing between users without a database migration.

## Options

1. **Server: PostgreSQL (+ Flyway) | Android: PowerSync SQLite (PowerSync Kotlin SDK)** — Standard relational DB on server with logical replication for PowerSync, Flyway SQL migrations, and PowerSync-managed local SQLite with reactive `Flow` queries on Android.
2. **Server: SQLite | Android: Room** — Lightweight single-file server DB, but incompatible with PowerSync and hits concurrency/pub-sub limits under future multi-user real-time edits.
3. **Server: Couchbase | Android: Couchbase Lite** — Document-only model poorly suited to relational accounts, profiles, and sharing ACLs.

## Decision

- **Server:** **PostgreSQL** with `wal_level = logical` enabled and **Flyway** for explicit, versioned SQL migrations. The same Postgres instance hosts both the application database and PowerSync's bucket storage database.
- **Android:** **PowerSync Kotlin SDK** managing the local SQLite database directly (reactive `watch()` returning Kotlin `Flow` for Compose, plus the built-in offline upload queue).
- **Web:** No local persistence; in-memory server-state cache via **TanStack Query**.

## Consequences

- **Pros:** Standard, portable PostgreSQL schema ready for relational sharing/ACLs/credentials later; strong Docker Compose and Testcontainers support; single Postgres container serves both app data and PowerSync buckets; zero extra local-migration layer on Android (PowerSync manages its local schema).
- **Cons:** Requires Postgres in `just up` and Testcontainers for server integration tests; Android queries are written against PowerSync's Kotlin SQLite API rather than Room DAOs (can be revisited if a typed query wrapper is ever needed).

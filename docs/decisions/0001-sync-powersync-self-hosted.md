# 0001: Sync — Self-Hosted PowerSync

## Context

GYST must sync personal data between multiple offline-first Android devices and an online-only desktop web app through one self-hosted Ktor server, with zero third-party runtime dependencies or telemetry.

Although v1 is single-user, the sync and persistence foundation is hard to replace later. Future versions are expected to add multiple accounts, profiles within an account, selective resource sharing between users, and live (~1s) item-level updates across users.

## Options

1. **Custom push/pull over HTTP** — Outbox + idempotent push + cursor pull + tombstones on Ktor, adding ACL filtering and WebSocket/SSE fan-out later. Lowest initial footprint, but sharing/revocation and real-time streaming must be built and maintained by hand.
2. **PowerSync (self-hosted Open Edition)** — PowerSync Service reads PostgreSQL logical replication and streams changes to Android's local SQLite in real time via Sync Rules/Streams. Writes still go through Ktor HTTP endpoints.
3. **Couchbase Server + Sync Gateway + Couchbase Lite** — Mature mobile sync, but document-only DB, heavy RAM footprint, BSL license on Sync Gateway, and proprietary data lock-in.

## Decision

Use **self-hosted PowerSync (Open Edition)** for Android offline sync, paired with standard Ktor HTTP endpoints for writes (from both Android and web) and web reads.

- Disable all telemetry in PowerSync (`telemetry.disable_telemetry_sharing: true`).
- Use PostgreSQL (a separate database on the same Postgres instance) for PowerSync bucket storage—no MongoDB required.
- Authenticate PowerSync clients using JWTs minted by Ktor and verified via Ktor's local JWKS endpoint (in v1, a single local user identity; when accounts/sharing arrive later, the same JWT carries user/profile claims into PowerSync Sync Rules).
- Android writes locally to PowerSync SQLite for instant offline responsiveness and uploads queued mutations via `PowerSyncBackendConnector.uploadData()` to Ktor.

## Consequences

- **Pros:** Real-time streaming to Android SQLite, offline queue management, and future per-user/shared-resource sync (including automatic eviction on unshare) are handled by PowerSync while all authoritative data remains in standard PostgreSQL.
- **Cons:** Adds one container (`powersync-service`), PostgreSQL `wal_level = logical`, a sync rules config file, and a minimal Ktor JWT/JWKS endpoint from day 1.
- **Note on real-time scope:** Future collaborative editing targets live item-level updates (~1s), not character-by-character CRDT co-editing.

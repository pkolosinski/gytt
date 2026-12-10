# 0004: Web App — Online-Only

## Context

GYST targets full feature parity across Android (phone, used on the go) and desktop web (browser, used at a desk). We must decide whether the web app also needs an offline-first local database and sync engine.

## Options

1. **Online-only web** — Web talks directly to the Ktor HTTP API using TanStack Query for caching and optimistic updates, and displays an honest disconnected/offline state when the server is unreachable.
2. **Offline-first web** — Run PowerSync JS SDK (SQLite-WASM / IndexedDB) + service worker in the browser.

## Decision

Make the **desktop web app online-only**. Only Android is offline-first.

- Web reads and writes directly through the Ktor HTTP API (using generated TypeScript types from `contracts/openapi.yaml`).
- When the server is unreachable, the UI surfaces the disconnected state clearly instead of silently pretending edits are saved.

## Consequences

- **Pros:** Avoids browser SQLite-WASM/IndexedDB quirks, multi-tab locking issues, and a second client-side sync integration; keeps `web/` small and easy to rebuild.
- **Cons:** Cannot create or edit tasks in the desktop browser when disconnected from the home LAN.
- **Reversibility:** Because PowerSync already has a JS SDK and runs on the server, adding offline web later would be a web-only change if ever needed.

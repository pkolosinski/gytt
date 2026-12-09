# Architecture

TODO (bootstrap step 3): one page, written after the user decides D1–D5 (see `docs/decisions/`).

Decided so far:

- Server: Kotlin (Ktor). Android: Kotlin + Jetpack Compose, works offline. Web: React + TypeScript.
- Several Android devices and the web app sync through one self-hosted server.
- One module per capability in every app, each with one public entry point. Boundaries are enforced by lint.

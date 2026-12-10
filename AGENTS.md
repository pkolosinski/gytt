# GYST

Private, single-user daily task organizer (single-page, Tasks only for v1). Kotlin server (Ktor),
offline-first Android app (Compose) and React web app, all syncing through one self-hosted server.

## Map

- `docs/PRODUCT.md`: what we build and what we don't
- `docs/ARCHITECTURE.md`: apps, modules, sync, boundaries
- `docs/capabilities/<name>.md`: spec per capability; the source of truth for rebuilds
- `docs/work/<date>-<slug>.md`: the active change: slice briefs, status, blockers, next step
- `docs/decisions/`: approved ADRs. `docs/TASTE.md`: what good code looks like here
- `server/`, `android/`, `web/`: each has its own `AGENTS.md` and `modules/<capability>/`

## Commands

TODO (bootstrap step 4): `just up`, `just check`, `just e2e`, `just smoke`, `just logs`,
`just new-module <name>`.

## Principles

- Build for current requirements only. No speculative abstraction, options or "future-proofing".
- One module = one capability, in every app. Other modules use only its public entry point.
- When a requirement changes, delete the module and rebuild it from the updated spec.
  Persisted data and the API/sync contract change only through migrations.
- Copy the reference module (see `docs/TASTE.md`) instead of inventing a new structure.
- Comments only for what the code can't say. Tests check behaviour at agreed seams, not mocks.

## Decision boundary

The user makes every product and architecture decision. When one comes up, stop and present
2–3 options with tradeoffs and a recommendation. Approved decisions become ADRs.
Ask first: new dependencies, build/settings files, migrations, the sync contract, Docker Compose.
Never edit generated code.

## Session start

1. Read the active work file in `docs/work/` and `git log --oneline -15`.
2. Run `just smoke`. If it's red, fix that before anything else.

## Definition of done

- `just check` and the relevant e2e/sync checks are green; paste the command output.
- The work file is updated (status, next step) and the change is committed with a real message.
- If the same check fails twice, stop, record the blocker in the work file and ask.

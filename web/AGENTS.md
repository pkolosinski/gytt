# Web (`web/`)

Online-only React + TypeScript + TanStack Query desktop web app.

## Commands

- Install: `pnpm --dir web install`
- Codegen: `pnpm --dir web codegen` (regenerates `src/generated/api.ts` from `contracts/openapi.yaml`)
- Check: `pnpm --dir web check` (format check, lint + boundary lint, typecheck, unit tests)
- E2E: `pnpm --dir web e2e` (Playwright against live stack)
- Screenshot: `pnpm --dir web screenshot`

## Rules & Gotchas

- One folder per capability under `src/modules/<name>/` with a single public entry point `index.ts`.
- Never import internal files of a capability module from outside it (`eslint-plugin-boundaries` enforces this).
- Never edit `src/generated/*` by hand; run `pnpm --dir web codegen` after changing `contracts/openapi.yaml`.
- Web is online-only (ADR 0004): surface disconnected/error state honestly rather than faking offline saves.

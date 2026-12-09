---
description: Write or change a capability spec by interviewing the user
---

Capability: $ARGUMENTS

Write or update `docs/capabilities/$ARGUMENTS.md` by interviewing the user.

Current spec (empty if new):
!`cat docs/capabilities/$ARGUMENTS.md 2>/dev/null`

Product:
!`cat docs/PRODUCT.md`

Read `docs/ARCHITECTURE.md` and the ADRs in `docs/decisions/` before the first question.

Interview:

- One question at a time, with your recommendation and why. Wait for the answer.
- Product questions: the user answers, you record it.
- Architecture questions (storage, sync, contract, new dependency, cross-app concerns): don't
  decide. Present 2–3 options with tradeoffs and a recommendation; once the user picks, draft an
  ADR in `docs/decisions/`.
- Stop asking when every acceptance check below is concrete.

The spec has exactly these sections:

1. **Purpose**: one paragraph.
2. **Behaviour**: what the user can do, including offline and sync behaviour on each app.
3. **Data**: entities and fields that are persisted or synced.
4. **Acceptance checks**: numbered, each observable on the running app (what to do, what to see).
5. **Out of scope**: what was explicitly left out.

Describe what is true, not how to build it. When the spec changes for an existing capability, list
which acceptance checks changed so `/rebuild` knows what to redo. Then ask the user to approve it.

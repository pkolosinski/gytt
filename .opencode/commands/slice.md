---
description: Split a capability spec into self-contained vertical slice briefs
---

Capability: $ARGUMENTS

Spec:
!`cat docs/capabilities/$ARGUMENTS.md`

Existing modules:
!`ls -d server/modules/*/ android/modules/*/ web/modules/*/ 2>/dev/null`

Read `docs/ARCHITECTURE.md`, `docs/TASTE.md` and the reference module before planning.

Split the spec into slices. One slice = one module in one app, ending in a commit where
`just check` is green. Order them so each slice builds on committed work (usually: contract →
server → web → android → sync scenario).

Write `docs/work/<today>-$ARGUMENTS.md`: a one-line goal, a status table (slice, state), and one
brief per slice. Each brief must work for a model that has read nothing else:

- **Goal**: what exists after this slice, and which acceptance checks it covers.
- **Files**: every file to create or change, with full paths.
- **Copy**: the reference file to copy for each new file.
- **Test first**: the test to write before the code, at which seam, and what it asserts.
- **Verify**: exact commands, and what output means "done".
- **Model**: write "strong model required" for sync/conflict logic, migrations or contract changes.

No speculative slices; only what the spec asks for. If a slice needs a decision that isn't in an
ADR, stop and ask. End with the slice table and let the user glance at it.

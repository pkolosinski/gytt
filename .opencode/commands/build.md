---
description: Build the next slice from the active work file
---

Active work file:
!`ls -t docs/work/*.md | head -1`
!`cat "$(ls -t docs/work/*.md | head -1)"`

Recent commits:
!`git log --oneline -15`

Working tree:
!`git status --short`

Smoke test:
!`just smoke 2>&1 | tail -30`

$ARGUMENTS

1. If the smoke test is red or the working tree has unexplained changes, fix that first and
   commit it on its own.
2. Take the first slice that isn't done (or the one named above). Do only that slice.
3. Write the brief's test first and watch it fail. Then copy the reference file and write the code.
4. Run `just check`. If the same check fails twice, stop: record the blocker in the work file and
   tell the user.
5. Launch the `reviewer` subagent with the diff, the spec path and the brief. Fix its findings and
   re-run `just check`.
6. If the slice covers acceptance checks, launch the `qa` subagent with those checks.
7. Commit with a message that says what changed and why. Update the slice status and the next step
   in the work file and commit that too.

Stop after one slice and report: what was built, `just check` output, reviewer and qa results.

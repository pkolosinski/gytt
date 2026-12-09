---
description: Turn the user's corrections into harness changes and prune unused rules
---

$ARGUMENTS

Work since the last retro:
!`git log --oneline $(git log -1 --format=%h --grep='^Retro' 2>/dev/null || git rev-list --max-parents=0 HEAD)..HEAD`

Harness:
!`cat AGENTS.md docs/TASTE.md`
!`ls .opencode/commands .opencode/agents`

1. Collect the corrections: the ones the user lists above, reverts and fix-up commits in the log,
   reviewer findings recorded in work files.
2. For each, propose the strongest fix that works, in this order: lint rule (with an error message
   that says how to fix it) > change to the reference code > before/after pair in TASTE.md >
   one line in AGENTS.md > a command, agent or skill edit.
3. List harness lines that nothing in this period needed, and propose removing them.
4. Show everything as one numbered list with the proposed diff for each item. The user picks.
5. Apply only the picked items and commit with a message starting "Retro:".

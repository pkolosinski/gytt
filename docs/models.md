# Models

Only `reviewer` has a fixed model (`github-copilot/claude-opus-5.5#medium`). Everything else runs
on the session's model and variant, so pick both before running a command.

| Work | Use |
|---|---|
| `/spec`, `/ui-explore`, `/slice`, `/rebuild`, `/retro`, slices marked "strong model required" | strong: Claude Sonnet 5.5 or GPT-6.2 Sol, variant `medium` |
| `/build` for routine slices, sessions that launch `qa`, code search | cheap: Claude Haiku 5.5 or GPT-6 Luna, variant `max` |

Never cheap: sync/conflict logic, migrations, cross-app contract changes, UI design.

Prefer Sonnet or Sol over Opus. Use Opus (`medium`) only when they get stuck on the same problem
twice.

`qa` runs on the model and variant of the session that launches it.

## Measurements

TODO (bootstrap step 6): same briefs on Haiku 5.5, GPT-6 Luna and a strong model; checks passed, reviewer findings, user corrections.

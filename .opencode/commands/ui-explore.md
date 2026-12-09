---
description: Prototype a capability's screens with mock data and iterate on the look
---

Capability: $ARGUMENTS

Spec:
!`cat docs/capabilities/$ARGUMENTS.md`

Design language:
!`cat docs/DESIGN.md`

Load the `frontend-design` skill. Then build a mock-data prototype of every screen in the spec's
Behaviour section, following `docs/DESIGN.md`. The prototype lives in a throwaway file or route;
no data layer, no API.

Loop, at most 3 rounds per screen:

1. Screenshot it (web: Playwright; Compose: Paparazzi/Roborazzi).
2. Critique the screenshot against the skill and `docs/DESIGN.md`: hierarchy, spacing, typography,
   empty/loading/error states, anything that looks templated.
3. Fix the top problems.

Show the user the final screenshots with one line per design choice. When a choice isn't covered by
`docs/DESIGN.md`, offer at least 2 options and let the user pick. After approval, record new tokens or rules
in `docs/DESIGN.md` and the screenshot paths in the spec.

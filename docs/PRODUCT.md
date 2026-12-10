# Product

## Problem & Purpose

GYST (Get Your Things Together) is a private, single-user daily task organizer built for full data
ownership and an exact personal workflow fit. Third-party task apps require trusting external clouds,
accepting lock-in, and working around rigid opinions you can't reshape. GYST keeps all personal
data on a self-hosted server and starts as a focused, single-page Tasks app across multiple
offline-first Android devices and a desktop web browser—simple enough to use every day and easy to
evolve on your own terms.

## Usage Scenarios

1. **Quick capture on the go:** During the day, when something comes to mind, open the phone (even
   offline) and create a task immediately so it isn't forgotten.
2. **Opportunistic doing:** When there is free space in the day, open the app on phone or desktop,
   scan what is still left to do, and pick whatever fits the available time and energy.
3. **Morning catch-up:** If a task was forgotten yesterday, open the app the next morning and work
   through the unfinished tasks that naturally carried forward.

## Capabilities (Current Scope)

Detailed behaviour, data, and acceptance checks live in each capability's spec, not here.

| Capability | Spec | Perimeter |
|---|---|---|
| `tasks` | `docs/capabilities/tasks.md` (pending `/spec tasks`) | Single-page daily tasks: flexible carry-forward tasks and day-assigned tasks, simple progress states, optional checklists, and past-day review. Full feature parity on Android (offline-first) and desktop web. |

## Product Qualities & Constraints

- **Single-user, self-hosted:** One user, one private dataset, operated in the user's own
  environment.
- **Zero third-party runtime dependencies:** No hosted identity providers, third-party cloud
  services, analytics, telemetry, or remotely hosted runtime assets.
- **Offline-first Android, honest sync state:** Android devices work offline and sync through the
  self-hosted server when connected. When sync or the server is unavailable, surface the state
  clearly rather than pretending unsaved work is synced.
- **Full platform parity:** Everything supported in `tasks` works on both Android and desktop web,
  with layouts adapted to phone and desktop.
- **Durable personal data:** Tasks, progress, and history survive app and server restarts.
- **Usable interaction:** Core actions work cleanly with keyboard, touch, and pointer; state and
  progress never rely solely on color or drag-and-drop.

## Non-Goals & Rabbit Holes

- **Multi-user & sharing** (accounts, family spaces, per-record permissions) — single-user privacy
  is a core constraint, not a missing feature.
- **Other product categories** (calendar, project management, notes/knowledge base) — GYST is for
  daily execution, not long-term planning or reference storage.
- **Unscoped future capabilities** (e.g., habits, dashboard, notes) — do not design abstractions,
  navigation chrome, or schemas for capabilities not listed above.
- **Task-app bloat** — explicitly excluded from `tasks`: priorities, deadlines, time-of-day
  scheduling, reminders/notifications, recurrence, tags, categories, projects, attachments, a
  separate inbox/backlog, and nested subtasks.
- **Rabbit hole — overdue guilt & complex scheduling:** Carrying unfinished tasks forward should
  stay calm and automatic; don't introduce overdue counters, rescheduling wizards, or calendar-like
  time slots.

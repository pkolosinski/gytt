---
description: Delete a capability's modules and rebuild them from the updated spec
---

Capability: $ARGUMENTS

Spec:
!`cat docs/capabilities/$ARGUMENTS.md`

Modules to replace:
!`ls -d server/modules/$ARGUMENTS android/modules/$ARGUMENTS web/modules/$ARGUMENTS 2>/dev/null`

Who uses their public entry points:
!`git grep -l "modules/$ARGUMENTS\|\.$ARGUMENTS\." -- server android web 2>/dev/null | grep -v "/modules/$ARGUMENTS/"`

The spec changed and the code follows it by being rewritten, not patched.

1. Separate what may be deleted from what must be migrated. Persisted data, the API and the sync
   contract are kept; list every change to them, propose the migration and wait for approval.
2. Show the user the plan: modules to delete, migrations, callers that need to change. Wait.
3. Delete the modules in one commit.
4. Run the `/slice` process for this capability (same brief format, same work file rules). The
   build then proceeds with `/build`, one slice per session.

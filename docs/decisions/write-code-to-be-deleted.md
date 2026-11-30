# Write code to be deleted

Status: accepted  
Category: engineering

When a specification or requirement changes, delete and rewrite the affected
slice instead of refactoring or modifying it in place. Code is organized so this
stays cheap: small slices per use case, duplication preferred over shared
abstractions between slices, coupling kept in a few explicit seams, and tests
placed at stable boundaries (capability facades and the HTTP contract) so a
rewrite does not require rewriting its tests.

Persisted data and published contracts are exempt. The stored document schemas
and the OpenAPI contract are the seams that make disposal safe; they change
through deliberate migration or versioning, not by deletion.

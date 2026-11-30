# Separate commands and queries: commands in core, queries in the server

Status: accepted  
Category: architecture

Every persisted capability separates writes from reads without a separate read
store.

- Commands live in the capability's `core/` module, behind its facade and a
  write port. They own domain rules and optimistic concurrency, and return only
  the written identity and version.
- Queries are read-only slices in the capability's `apps/server` feature, one
  per query: the database query, a response type matching the OpenAPI contract,
  and the route. They read the stored documents directly with read-your-writes
  consistency and are covered by integration tests.
- The stored document schema of each capability is defined once and is the
  explicit seam between its command adapter and its query slices.
- HTTP writes respond without a body, carrying the new version as `ETag`;
  clients re-read through queries.

Separate read stores or projections, command buses, and event sourcing are not
used. Introducing a projection for a specific view requires its own decision,
driven by measured need.

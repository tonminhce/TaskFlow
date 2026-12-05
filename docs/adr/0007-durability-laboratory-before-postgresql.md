# ADR 0007 — Durability laboratory before PostgreSQL

**Status** Proposed (accept or reject when activating SPEC-007) · **Date** 2026-12-05

## Context

The curriculum review found that durability went straight to PostgreSQL, so
write-ahead logging, `fsync`, torn writes and recovery were learned only as
database configuration. The maintainer's goals include database internals.

## Problem

How can the maintainer learn durability from first principles without
undermining ADR 0005 (PostgreSQL as the system's durable authority) or
Constitution VI (minimal infrastructure)?

## Constraints

PostgreSQL remains the authority for shared state. No new external service.
Production modules keep their dependency direction (Constitution IV).

## Considered alternatives

1. Go straight to PostgreSQL, as before. Simple, but the internals stay hidden.
2. Make a file journal the engine's authority until a later migration. This
   contradicts ADR 0005 and adds a migration of authoritative data.
3. Build a standalone journal module as a **laboratory and comparator**, exercised
   by a crash harness and a replay demonstration, and never made the authority.

## Decision

Adopt alternative 3. SPEC-007 builds `flow-journal`, a JDK-only module. The
scheduler's durable authority is introduced in SPEC-008 with PostgreSQL, as ADR 0005 states.

## Rationale

Building the journal makes WAL, group commit and recovery concrete, and SPEC-008
can then compare PostgreSQL's behavior with something the maintainer built.

## Consequences

One extra feature and module. The journal's code is not on the production
recovery path, so its bugs cannot corrupt authoritative state.

## Validation methodology

SPEC-007's crash harness (acknowledged implies recovered, recovered is a prefix)
and SPEC-008 T005's comparison of recovery approaches.

## Revisit conditions

If the maintainer later needs an embedded single-node mode without PostgreSQL,
a new ADR may promote the journal, with migration and compatibility plans.

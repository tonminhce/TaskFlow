# Behavioral Contracts — Task Data Passing and Artifact Storage

These are observable interactions for SPEC-014. The maintainer will choose public interfaces and storage representation.

## Ingest and prepare bytes

**Inputs and authority** Authorized workflow output intent, known storage scope and time/budget limits.

**Observable outcomes** Return an explicit complete validated object or failed/incomplete results. Report byte count and expected/observed integrity status.

**Failure, replay, or conflict** Interrupted or oversized stream cannot produce a published result. Incomplete physical state remains subject to reconciliation.

**Traceability** FR-001, FR-002, FR-006.

## Commit an output reference

**Inputs and authority** Current owner, validated physical object evidence, allowed output and stable request identity.

**Observable outcomes** Report durable immutable authoritative reference or an explicit failed/stale/conflicting outcome.

**Failure, replay, or conflict** A matching replay observes earlier acceptance. A stale or incompatible write cannot mutate an accepted output reference.

**Traceability** FR-003, FR-005.

## Resolve and maintain

**Inputs and authority** Authorized consumer or retention operation scoped to declared storage and protected lifetimes.

**Observable outcomes** Read streams report definitive integrity outcome. Cleanup identifies retired/orphan candidates and preserves protected references and operations.

**Failure, replay, or conflict** Unsupported storage path, unavailable bytes, checksum failure, denial or retention expiry remain explicit.

**Traceability** FR-004, FR-005, FR-006.

Read the [functional requirements](../spec.md) and [failure scenarios](../failure-scenarios.md) alongside these contracts.

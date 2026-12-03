# Behavioral Contracts — Dynamic Task Mapping

These are observable interactions for SPEC-010. The maintainer will choose public interfaces and storage representation.

## Accept a manifest

**Inputs and authority** Run-scoped map node, stable descriptors, validated size and ordering policy.

**Observable outcomes** One compatible version of the manifest is accepted, or invalid data is rejected with a reason.

**Failure, replay, or conflict** Repeated identical proposals reuse accepted identity. Conflicts do not rewrite frozen history.

**Traceability** FR-001, FR-006.

## Materialize and publish membership

**Inputs and authority** Known expansion intent and authoritative persisted progress.

**Observable outcomes** A final publication exposes the complete, unique member set for ordinary admission.

**Failure, replay, or conflict** Conflicting expansion or interruptions preserve one result. Staged work is hidden.

**Traceability** FR-002, FR-003.

## Observe and reduce results

**Inputs and authority** Published membership, logical terminal outcomes and a declared result policy.

**Observable outcomes** Read bounded summary data. Run the reduction once logically according to ordinary lifecycle and its own retry behavior.

**Failure, replay, or conflict** Duplicate or stale completions do not change readiness or allow sibling rewriting. Empty and impossible states are explicit.

**Traceability** FR-004, FR-005, FR-006.

Read the [functional requirements](../spec.md) and [failure scenarios](../failure-scenarios.md) alongside these contracts.

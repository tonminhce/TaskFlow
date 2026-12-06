# Behavioral Contracts — Optional: Partitioning, Streaming and Caching Evaluation

These are observable interactions for SPEC-018. The maintainer will choose public interfaces and storage representation.

## Qualify an optional investigation

**Inputs and authority** Baseline and workload evidence or a measurable functional requirement, plus recorded alternatives.

**Observable outcomes** Return a scoped problem and proof requirements, or a retain/defer outcome.

**Failure, replay, or conflict** Lack of evidence yields an honest decision record and an explicit open question.

**Traceability** FR-001, FR-005.

## Evaluate independent stream

**Inputs and authority** Documented committed event, ordering need, and consumer lifecycle.

**Observable outcomes** Explain intended replay, retention, idempotent effect boundary, and publish/ack windows.

**Failure, replay, or conflict** Reassignment, late or duplicate events, poison messages, stream unavailability and an external side effect gap remain observable conditions.

**Traceability** FR-002, FR-004.

## Evaluate derived cache

**Inputs and authority** Bounded dashboard projection and declared read freshness and fallback semantics.

**Observable outcomes** An optional derived answer is clearly scoped. Authority and write decisions still use PostgreSQL.

**Failure, replay, or conflict** Eviction, stampede, lost invalidation and stale reads degrade the optional projection according to its defined policy.

**Traceability** FR-003, FR-004.

Read the [functional requirements](../spec.md) and [failure scenarios](../failure-scenarios.md) alongside these contracts.

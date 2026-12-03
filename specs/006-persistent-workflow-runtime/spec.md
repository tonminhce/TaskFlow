# Feature Specification — Persistent Workflow Runtime

**Feature** SPEC-006 · **Created** 2026-12-03 · **Status** Prepared

**Input** [Roadmap SPEC-006](../../docs/ROADMAP.md#spec-006--persistent-workflow-runtime). Recover a daily financial reconciliation workflow after the local scheduler JVM exits.

## User Scenarios & Testing

### User Story 1 — Run an immutable revision durably (P1)

Given a reconciliation run on a published version, publishing a replacement leaves the first run's original graph, inputs, task identities and attempt history readable after restart. An aborted transition leaves prior committed history intact.

### User Story 2 — Restore interrupted progress (P2)

Given a JVM failure before commit or after commit before notification, restart distinguishes authoritative completion from outstanding work. Downstream processing recovers safely and uncertain external effects are visible to the operator.

### User Story 3 — Diagnose persistence limits (P3)

Given synthetic histories and competing JDBC clients, the operator can reproduce a wait, inspect query and pool behavior, and traverse history with a bounded, documented continuation contract.

## Requirements

- **FR-001** Persist version-pinned runs and run-scoped task instances. Reject invalid relationships and preserve original definition semantics after a newer version is published.
- **FR-002** Record execution attempt history and authoritative lifecycle changes atomically. A rolled-back transition leaves no partial outcome. A committed terminal attempt remains stable.
- **FR-003** Distinguish confirmed commit, confirmed rejection and an outcome requiring reconciliation. Equivalent replays converge on one authoritative result. Conflicting intent remains visible.
- **FR-004** Find remaining work after process restart from committed facts. Losing a local notification cannot strand committed successors. Apply the declared replay policy to work with an uncertain external effect.
- **FR-005** Bound resource acquisition and expose database unavailability, transaction conflict and an exhausted connection pool. Restore safe progress and clean up connections after interruption or rollback.
- **FR-006** Provide bounded access to active work and historical run/attempt summaries, with explicit ordering and continuation. Compare behavior under representative history, write load and connection limits.
- **NFR-001** Keep core/domain pure Java. Use JDBC and maintainer-authored SQL in the persistence adapter. Declare durability and isolation assumptions.
- **NFR-002** Declare dataset shape, run count/skew, engine settings, transaction timing, pool pressure, and sample variation. Maintain equivalent correctness when comparing performance.

### Correctness and edge cases

| Property | Boundary case |
| --- | --- |
| [INV-003](../../docs/architecture/INVARIANTS.md#inv-003) | A new definition is published while historical work resumes. |
| [INV-004](../../docs/architecture/INVARIANTS.md#inv-004) | Replay an attempt terminal result, conflict with its outcome, or rollback halfway. |
| [INV-006](../../docs/architecture/INVARIANTS.md#inv-006) | Commit precedes a lost reply, or precedes lost notification to a successor. |
| [INV-008](../../docs/architecture/INVARIANTS.md#inv-008) | Process restart, database restart, pool exhaustion and recovery. |

## Success Criteria

- **SC-001** Reload both workflow versions and recover committed work with independent run histories.
- **SC-002** Controlled faults distinguish rollback, committed work with a lost response, external uncertainty and safe replay.
- **SC-003** Reproduce a query and connection baseline and one comparable alternative with unchanged guarantees.

## Assumptions and Clarifications

Requires SPEC-005. Begin with one scheduling JVM and one PostgreSQL authority. Commit defines durable acceptance under a declared storage configuration. Cross-JVM claims and pool accounting arrive in SPEC-007, and remote ownership in SPEC-008. Relational layout, migration method, isolation and resolution of transaction retries are maintainer decisions.

## Testing Expectations and Definition of Done

Demonstrate the [failure scenarios](failure-scenarios.md) from independent client observations and disclose replay limits. Keep representative synthetic history and baseline measurements reproducible. Present the transition and schema decisions for review, document affected caller and data compatibility, and verify existing behavior and the Java 25 build with your own tests before explicit approval.

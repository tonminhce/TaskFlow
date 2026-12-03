# Feature Specification — Distributed Workers and Execution API

**Feature** SPEC-008 · **Created** 2026-12-03 · **Status** Prepared

**Input** [Roadmap SPEC-008](../../docs/ROADMAP.md#spec-008--distributed-workers-and-execution-api). Run synthetic ETL partitions in separate worker JVMs through an explicit execution API.

## User Scenarios & Testing

### User Story 1 — Start and operate independent workers (P1)

Operate two workers against a control plane. A worker can authenticate and get an eligible assignment subject to available capacity. Workers stop taking assignments when draining and report recoverable failures without arbitrary table access.

### User Story 2 — Recover authority after a partition (P2)

Worker A owns an attempt at epoch 41 and loses connectivity while still running. Worker B gets a newer ownership epoch after expiry and policy validation. A's late renewal, start or completion cannot change the authoritative outcome or release the newer reservation.

### User Story 3 — Reconcile repeated reports and external actions (P3)

A worker sends a successful completion and loses its reply. Exact retry converges. In a separate exercise a payment stub may have accepted a request but failed to return a response. The operator can distinguish committed metadata from downstream uncertainty.

## Requirements

- **FR-001** Separate control-plane decisions and PostgreSQL mutation from execution-plane workload. Authorize worker operations by worker identity and scoped assignment. Validate requests, support a documented API version compatibility policy, and distinguish refusal, conflict, retryable unavailability and acknowledged results.
- **FR-002** Recoverably dispatch durable work under SPEC-007 bounds. Distinguish work made available, assignment accepted, worker body started, and outcome durably accepted. Lost replies are reconcilable by operation identity.
- **FR-003** Persist ownership with a lease whose expiry uses a declared time authority. Issue a strictly newer epoch for replacement ownership in the same work scope. Accept heartbeats and renewals only under current valid ownership. A missed heartbeat is a suspicion signal.
- **FR-004** Reject state changes from stale, expired or unauthorized ownership without altering the current attempt, reservations or downstream readiness. Check ownership and authoritative transition at the same atomic boundary. A current epoch still must satisfy the lifecycle transition rules, including accepted run cancellation and task deadlines.
- **FR-005** Accept equivalent fresh or replayed reports consistently. An exact replay of an already recorded result may return that known result without mutation, while conflicting, divergent or stale reports cannot rewrite attempts or release capacity twice.
- **FR-006** Detect ambiguous external effects and apply a declared idempotent retry or reconciliation policy. External deduplication requires cooperation at the resource. At-least-once execution is a recovery objective under replay and availability assumptions and can invoke work multiple times.
- **FR-007** Expose worker health, readiness, bounded network waits and retry budgets, drain and release observations. A draining worker stops claiming. Shutdown budgets and lease expiry leave a recoverable or explicitly uncertain state.
- **FR-008** Demonstrate an adapter boot and shutdown lifecycle and compare manual JDBC and Spring-managed transaction boundaries, propagation, proxy self-invocation and thread changes. Equivalent control-plane requests preserve identical state invariants across these experiments.
- **NFR-001** Keep Java 25 domain/core framework-independent. Select verified Spring Boot/Framework compatibility at activation. Separate scopes for network, database and workload lifetimes.
- **NFR-002** Show distinguishable worker/attempt/operation observations, renewal latency and drain outcomes without credentials or unnecessary payloads in logs. Test delayed, reordered and duplicate observations.

## Success Criteria

- **SC-001** Two independent worker JVMs execute a small admitted workload via the authenticated versioned contract, with correct drain and runtime visibility.
- **SC-002** A repeatable 41→42 ownership timeline demonstrates safe renewal, expiry, replacement, stale rejection and exact report replay with one logical outcome.
- **SC-003** Capture two ambiguous external-effect histories and demonstrate how downstream cooperation changes what can be guaranteed.
- **SC-004** Demonstrate manual JDBC versus Spring transaction behavior, including a thread hop and proxy boundary, with equivalent authoritative outcomes.

## Assumptions and Clarifications

Requires SPEC-007. PostgreSQL remains authoritative. Scope epochs to the contested work and declare storage/time durability assumptions, including clock changes. Loss of contact or timeout never implies body exit. Reserve resources for normal work as in SPEC-007. Logical authority after expiry is distinct from physical resource consumption by a stale worker. API routes, keys, credentials, lease duration, clock policy, timing, Spring component structure and schema are maintainer decisions. Optional subprocess comparisons belong to SPEC-005.

SPEC-004 requires confirmed body exit before an ordinary local retry. This feature adds a distinct remote recovery path after revocation, eligible replay policy and newer authority. An execution that may have started keeps its history and uncertainty attribution. Concurrent or repeated dispatch is subject to a documented attempt identity and retry budget, including the cases of confirmed no-start and uncertain start. Declared task deadlines and drain wait budgets are separate from lease validity.

## Testing Expectations and Definition of Done

Verify the [fault cases](failure-scenarios.md) with independent worker processes, controlled network faults, database observations and synthetic downstream effects. Record protocol compatibility, lease and timeout assumptions, authoritative evidence, and any unresolved external effect. Show equivalent JDBC and Spring transaction behavior for the chosen boundaries. Pass the Java 25 build and your authored checks, and obtain maintainer approval based on the evidence.

# Feature Specification — High Availability Scheduler

**Feature** SPEC-007 · **Created** 2026-12-03 · **Status** Prepared

**Input** [Roadmap SPEC-007](../../docs/ROADMAP.md#spec-007--high-availability-scheduler). Coordinate multiple scheduling JVMs over one PostgreSQL authority.

## User Scenarios & Testing

### User Story 1 — Enforce a shared weighted limit (P1)

Two schedulers see three free ledger-work reservation units. Two independent reconciliation partitions each need two. At most one can reserve units. Repeat with candidates needing several pools and verify that a partially admitted candidate never becomes executable. The actual connection pool independently enforces its own physical limit.

### User Story 2 — Preserve durable work through scheduler failure (P2)

A scheduler commits ready work, crashes before local pickup and loses its reply. A second scheduler sees the same durable item. In a separate case, cancellation races with pickup. Report the authoritative winner and keep capacity balanced.

### User Story 3 — Explain scaling limits (P3)

An operator observes more scheduling JVMs competing for the same pool, then compares disjoint pools and different batch sizes. Report when the throughput, queue latency or fairness behavior changes and what evidence supports the explanation.

## Requirements

- **FR-001** Admit only logically eligible work. Atomically publish each executable work item together with its authoritative weighted reservations. Partial acquisition across pools cannot make work claimable.
- **FR-002** Across scheduling JVMs, enforce each configured global pool limit at every externally visible decision. Independent task claims and shared pool accounting must each be safe.
- **FR-003** Concurrent claimants get at most one current claim per work item. A confirmed claim is distinct from worker start. Work committed before lost notification or pickup remains discoverable.
- **FR-004** Release each reservation once under an authorized lifecycle transition. Duplicate reports, cancellation, timeout and concurrent completion cannot free additional capacity or corrupt history.
- **FR-005** Resume work that was durably queued without a claim. On a confirmed local executor death, apply the recovery policy to claimed work. If executor status is uncertain, expose unresolved ownership without declaring its capacity available solely because a scheduler vanished. SPEC-008 adds the bounded lease and fencing protocol for remote ownership.
- **FR-006** Bound backlog, polling and scheduling batch work. Document the priority policy, handling of delayed work and the progress assumptions under contention. Report overload explicitly.
- **FR-007** Observe scheduler decision lag, queue and admission waits, lock/connection pressure and accounting under comparable single- and multi-scheduler workloads. Show how contention affects progress.
- **NFR-001** PostgreSQL is the scheduling authority. JVM synchronization is local. Use approved infrastructure only after activation and preserve the pure Java core.
- **NFR-002** Declare lock and retry scope, progress assumptions, batch and capacity units, and failure visibility. Prove invariants before optimizing.

## Success Criteria

- **SC-001** Adversarial two-process schedules preserve the reservation limit and unique current claim for both same-item and different-item races.
- **SC-002** A lost response, process exit, rollback and duplicate release leave a recoverable or explicitly unresolved state and consistent accounting.
- **SC-003** A comparable contention experiment produces queue, lock and scheduling evidence for one and multiple schedulers.

## Assumptions and Clarifications

Requires SPEC-006 and its durable transition contract. Use multiple scheduler JVMs with local execution for this feature. PostgreSQL may be a single availability dependency. Unknown ownership can delay progress. This stage uses bounded polling for recovery as a testable baseline. Notifications are an optional wake-up hint. Isolation, SQL, exact locking strategy, priority policy and query layout remain human-owned.

## Testing Expectations and Definition of Done

Use controlled multi-process and transaction interleavings for [failure cases](failure-scenarios.md). Verify authority from an independent database observation, including no leaked reservations and no duplicate claims. Document contention, fairness and retry assumptions, run the Java 25 build and your authored checks, then bring state and measurement evidence to review.

# Feature Specification — Remote Workers, Leases and Fencing

**Feature** `SPEC-011` · `011-remote-workers-leases-fencing`

**Created** 2026-12-03 · **Revised** 2026-12-05 (was SPEC-008; Spring moved to SPEC-010 and external effects to SPEC-012; adds `SIGSTOP` reproduction, fault injection and history checking) · **Revised** 2026-12-06 (adds worker queues, User Story 5, T008)

**Status** Prepared for manual work after SPEC-010

**Input** [Roadmap SPEC-011](../../docs/ROADMAP.md#spec-011--remote-workers-leases-and-fencing). Run synthetic ETL partitions in separate worker processes through an explicit execution API.

## Problem and learning objectives

Workers on other machines fail independently and are reached over a network
that delays, drops and duplicates messages. A worker that stops responding may
be dead, paused by a GC or `SIGSTOP`, or partitioned. It may still be running
the task. If the control plane gives its work to someone else, the old worker
can return and report a result for work it no longer owns.

Learn partial failure, the impossibility of distinguishing slow from dead,
timeouts as policy, leases and the clocks they depend on, monotonic fencing
tokens checked at the point of mutation, idempotent operations and lost
replies, pull-based work distribution with backpressure, controlled network
fault injection, and checking recorded histories against invariants
(Jepsen-style).

## Reproduce first

1. A worker holds an attempt with a 10-second lease. `kill -STOP` it for 30
   seconds. The control plane reassigns the work. `kill -CONT` it. Its late
   completion overwrites the new owner's result.
2. A worker sends a completion, the reply is dropped by a fault proxy, and the worker retries. The completion is applied twice.
3. Lease expiry is computed with the worker's clock, which is skewed 20 seconds ahead.

## Scope

A `flow-worker` process that pulls assignments through a versioned execution
API served by `flow-server`, runs tasks with the SPEC-006 supervisor, renews
leases with heartbeats, and reports through fenced, idempotent operations.
Workers serve named queues, so tasks can be routed to the workers that can run
them. Also a fault-injection setup and a history checker.

### Non-goals

Effects on external systems and their idempotency (SPEC-012), artifacts
(SPEC-014), mutual TLS and secret management beyond documented placeholders,
and autoscaling.

## User Scenarios & Testing

### User Story 1 — Run work on independent workers (P1)

Two workers pull assignments subject to capacity. A draining worker stops
pulling and finishes or hands back its work. Workers never touch the database directly.

### User Story 2 — Exclude stale owners (P2)

Worker A owns an attempt at epoch 41 and is paused. Worker B gets epoch 42
after expiry. A's late renewal, start or completion cannot change the outcome
or release B's reservation, even though A's body may still run.

### User Story 3 — Converge despite lost replies and network faults (P3)

Completions, renewals and claims are retried through dropped, delayed and
duplicated messages. Each logical operation takes effect once, and a conflicting
retry is reported as a conflict.

### User Story 4 — Check histories, not just outcomes (P4)

A test run records every client operation with invocation and completion times
and results. A checker verifies safety invariants over the whole history.

### User Story 5 — Route tasks to the workers that can run them (P5)

A task that needs a GPU, a large heap or a network zone declares a queue. Only
workers serving that queue receive it. A queue with no live worker is visible
to the operator instead of silently holding work.

## Requirements

- **FR-001** Workers interact only through the execution API. Operations
  authenticate the worker and scope it to its assignments. Responses distinguish
  refusal, conflict, retryable unavailability and acknowledgement, under a documented versioning policy.
- **FR-002** Assignment is pull-based and bounded by worker-declared capacity and
  SPEC-009 admission. Assignment, start and outcome are separately recorded.
- **FR-003** Ownership has a lease whose expiry is decided by one declared time
  authority (the database clock). Replacement ownership gets a strictly greater epoch.
- **FR-004** Every mutation by a worker MUST carry its epoch, and MUST be checked
  against the current epoch in the same atomic database operation as the mutation.
- **FR-005** Each worker operation has an operation identity. An exact replay
  returns the recorded result without mutation. A divergent replay is a conflict.
- **FR-006** Workers bound every network call with a timeout and a retry budget,
  and drain on shutdown within a documented budget.
- **FR-007** A fault-injection setup MUST be able to add latency, drop
  connections and partition a worker from the control plane.
- **FR-008** A history checker MUST verify at least: one accepted outcome per
  attempt, monotonic epochs per work item, and no accepted mutation from a stale epoch.
- **FR-009** Each task MUST resolve to exactly one queue, with a default. A worker MUST declare the queues it serves and MUST receive only assignments from those queues. Pool and capacity limits MUST still hold across queues. Work waiting on a queue without a live worker MUST be reported with its queue and age.
- **NFR-001** Domain and core stay framework-free. The worker may use plain Java
  `HttpClient` or Spring; justify the choice.
- **NFR-002** Logs and diagnostics identify worker, attempt, epoch and operation without credentials or payloads.

## Success Criteria

- **SC-001** Two worker processes execute a workload through the API, with correct drain behavior.
- **SC-002** The `SIGSTOP` 41→42 timeline is reproduced and then defeated by fencing.
- **SC-003** Under injected faults, every operation converges or conflicts visibly, and the history checker reports no violations across many seeded runs.
- **SC-004** Clock skew on the worker does not affect lease decisions.
- **SC-005** With two workers on different queues, every assignment reaches a worker serving its queue, a busy queue does not delay another queue's work, and work for an unserved queue is reported, then runs once a worker for it starts.

## Prior art

Airflow 3 introduced the **Execution API** (Task SDK) so that workers no longer
access the metadata database. The supervisor authenticates with a scoped token,
starts the task (`ti_run`), heartbeats, and updates state. The API checks the
current try and expected state, and validates heartbeat host and PID. Airflow
uses a task-instance UUID per try, but does not fence external systems
([research](../../docs/research/AIRFLOW_ARCHITECTURE.md)). Temporal fences shard
ownership with a monotonically increasing `RangeID`. Kleppmann's fencing token
argument and Jepsen's history-based checking are in [other systems](../../docs/research/OTHER_SYSTEMS.md).

## Assumptions

Requires SPEC-010. PostgreSQL remains the authority. Loss of contact never
implies body exit. API shape, transport, lease duration, heartbeat interval,
credentials and the fault-injection tool are maintainer decisions. Toxiproxy
(with its Testcontainers module) is a justified candidate for FR-007. A small
hand-written TCP proxy is an equally valid learning choice.

## Definition of Done

Verify the [failure scenarios](failure-scenarios.md) with independent worker
processes, controlled faults and database observations. Record protocol,
lease and timeout assumptions. Run the build and obtain explicit approval.

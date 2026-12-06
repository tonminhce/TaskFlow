# Feature Specification — Multi-Scheduler Coordination

**Feature** `SPEC-009` · `009-multi-scheduler-coordination`

**Created** 2026-12-03 · **Revised** 2026-12-05 (was SPEC-007 "High Availability Scheduler"; adds starvation, orphan recovery, leader election and a comparison with Airflow, Quartz and db-scheduler) · **Revised** 2026-12-06 (adds per-workflow limits and `depends_on_past`, User Story 5, T008)

**Status** Prepared for manual work after SPEC-008

**Input** [Roadmap SPEC-009](../../docs/ROADMAP.md#spec-009--multi-scheduler-coordination). Coordinate several scheduler JVMs over one PostgreSQL authority.

## Problem and learning objectives

One scheduler JVM is a single point of failure. Running two exposes a new class
of bugs: every lock and counter from SPEC-004 is per-process, so two correct
schedulers can together overbook a pool or claim one task twice. Airflow solves
this *leaderless*: every scheduler runs the same loop, coordinated by database
locks. Quartz and many Kubernetes controllers elect a *leader* instead. This
feature has you build the leaderless design, break it, fix it, then build a
leader-elected variant and compare them.

Learn row locks, `SKIP LOCKED` and its inconsistent view, advisory locks,
lock ordering and deadlock detection, serialized versus fine-grained admission,
starvation in batched selection, heartbeats, orphan adoption, leader election
on a database, and contention measurement (`pg_locks`, wait events).

## Reproduce first

1. Two scheduler JVMs, each enforcing a pool limit of 3 with a local lock,
   admit 2+2 units into the same pool.
2. Two schedulers `SELECT` the same ready row and both `UPDATE` it to queued.
3. With `LIMIT 10` candidate batches ordered by priority, ten high-priority
   tasks in a full pool block a lower-priority task whose pool is empty, forever.
4. A scheduler dies after marking tasks queued. Nobody runs them.

## Scope

Several scheduler JVMs with local execution, coordinating through PostgreSQL.
Claim uniqueness, weighted multi-pool admission, starvation-aware selection,
scheduler heartbeats with orphan and stuck-queued recovery, per-workflow
active-run and active-task limits, `depends_on_past`, and a leader-elected comparator.

### Non-goals

Remote workers and leases with fencing (SPEC-011), PostgreSQL high availability
and failover, cross-database coordination, and Raft.

## User Scenarios & Testing

### User Story 1 — Never overbook a shared pool (P1)

Two schedulers see three free units. Two candidates need two each. At most one
is admitted. Candidates needing several pools are never partially admitted.

### User Story 2 — Claim each task once, without starving anyone (P2)

Concurrent schedulers claim disjoint work. A lower-priority task in an idle pool
is admitted even while higher-priority tasks wait on a full pool.

### User Story 3 — Recover from a dead scheduler (P3)

A scheduler commits queued work and dies. Another scheduler detects the missed
heartbeat and adopts or resets that work according to policy. Capacity accounting stays balanced.

### User Story 4 — Choose between leaderless and leader-elected (P4)

The operator runs the same workload with N leaderless schedulers and with one
elected leader plus standbys, and compares throughput, latency, lock waits and failover time.

### User Story 5 — Limit one workflow without starving the others (P5)

A heavy workflow is limited to one active run and four active tasks, and its
daily task waits for yesterday's instance of the same task to succeed. Other
workflows keep using the free global capacity.

## Requirements

- **FR-001** Admit only logically eligible work. Publish each admitted item
  together with its weighted reservations atomically. Partial multi-pool acquisition MUST NOT be observable.
- **FR-002** Enforce every global pool limit across all schedulers at every committed decision.
- **FR-003** Concurrent claimants get at most one current claim per work item. Committed work stays discoverable after lost notifications.
- **FR-004** Release each reservation exactly once under an authorized transition.
- **FR-005** Schedulers MUST heartbeat. Work owned by a scheduler whose heartbeat
  expired MUST be adopted or reset under a documented policy. Work queued longer
  than a threshold without starting MUST be detected and handled.
- **FR-006** Candidate selection MUST be bounded per pass and MUST NOT starve an
  admissible task because inadmissible higher-priority tasks fill the batch.
- **FR-007** A leader-elected variant MUST guarantee at most one active leader
  per committed decision. Its failover time MUST be measured.
- **FR-008** Observe decision lag, admission waits, lock waits and connection use for one and several schedulers.
- **FR-009** Per-workflow limits on active runs and on active tasks MUST hold across all schedulers at every committed decision, together with the global pool limits. A task with `depends_on_past` MUST NOT start until the same task in the workflow's previous run (ordered by run start here, by logical date once SPEC-013 adds schedules) has a final successful or skipped outcome, and the waiting reason MUST be visible. A limited workflow MUST NOT block admissible work of other workflows.
- **NFR-001** PostgreSQL is the coordination authority. JVM locks are local optimizations only.
- **NFR-002** Declare lock scope, isolation level, batch size, heartbeat and timeout values, and progress assumptions.

## Success Criteria

- **SC-001** Adversarial two-process schedules preserve pool limits and claim uniqueness for same-item and different-item races.
- **SC-002** The starvation reproduction is fixed and a regression test guards it.
- **SC-003** Scheduler death leads to recovery within a measured bound, with consistent accounting.
- **SC-004** A comparison report of leaderless versus leader-elected designs under the same workload.
- **SC-005** Two schedulers racing on a workflow at its run and task limits never exceed them, a `depends_on_past` chain runs in order after a failed day is repaired, and other workflows keep their throughput.

## Prior art

- **Airflow** runs several schedulers with no leader. The critical section takes
  a transaction-scoped advisory lock (`pg_try_advisory_xact_lock`), locks pool
  rows, and selects task instances `FOR UPDATE SKIP LOCKED` ordered by
  `priority_weight`. Its `_select_task_instances_to_queue` loop collects
  `starved_pools`, `starved_dags` and `starved_tasks` and re-queries with them
  excluded. Recovery timers handle orphaned tasks (`adopt_or_reset_orphaned_tasks`),
  tasks stuck in queued (`_handle_tasks_stuck_in_queued`), and heartbeat
  timeouts. Airflow 3 removed the mini-scheduler because of lock contention.
- **Quartz** clustering serializes trigger acquisition with `SELECT ... FOR UPDATE`
  on a `QRTZ_LOCKS` row and detects failed nodes through check-in timestamps.
- **db-scheduler** offers optimistic claim (fetch, then conditional `UPDATE`)
  and `lock-and-fetch` with `SKIP LOCKED`, plus heartbeats for dead-execution detection.
- **Kubernetes** leader election uses a Lease object with renew deadlines.

See [Airflow research](../../docs/research/AIRFLOW_ARCHITECTURE.md) and
[other systems](../../docs/research/OTHER_SYSTEMS.md). Read them after your first design.

## Assumptions

Requires SPEC-008. Schedulers execute locally. PostgreSQL may be a single
availability dependency. Polling with bounded intervals is the baseline. `LISTEN/NOTIFY`
is an optional wake-up hint. SQL, locking strategy, priority policy and
heartbeat parameters are maintainer decisions.

## Definition of Done

Verify the [failure scenarios](failure-scenarios.md) with independent database
observations. Document contention, fairness and recovery assumptions, run the
build, and bring evidence to review.

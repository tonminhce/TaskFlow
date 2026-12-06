# Tasks — Multi-Scheduler Coordination

**Feature** `SPEC-009`

**Input** [Requirements](spec.md), [plan](plan.md), [research](research.md),
[admission contract](contracts/admission.md), [failure scenarios](failure-scenarios.md),
[quickstart](quickstart.md). Each task follows the
[engineering loop](../../docs/learning/ENGINEERING_LOOP.md). Multi-process
tests start scheduler JVMs through the SPEC-006 supervisor or a test harness.

## Phase 1 — Setup

Confirm SPEC-008's transition and recovery contracts. Prepare a harness that
starts N scheduler processes against one database and can pause them at named points.

## Phase 2 — Safety (US1, US2)

### T001 — Reproduce the thread-to-process coordination gap

- [ ] T001 [US1] Show that per-JVM coordination is insufficient.
  - **Dependencies** SPEC-008.
  - **Reproduce** Run two scheduler JVMs with your SPEC-004 local pool limits against one database. Overbook a shared pool and claim one task twice.
  - **Understand** Explain why a JVM lock protects nothing across processes, and which invariants now need database authority.
  - **Design** List the shared invariants (claim uniqueness, pool bound) and what protects each.
  - **Build** The reproduction harness.
  - **Prove** Deterministic reproduction using pause points.
  - **Evaluate** Note which SPEC-004 structures can stay as local caches and which must move.
  - **Read** [Explicit locking](https://www.postgresql.org/docs/current/explicit-locking.html).
  - **Done when** The reproduction and analysis are reviewed.

### T002 — Claim work exactly once

- [ ] T002 [US2] Claim ready work without duplicates, comparing claim strategies.
  - **Dependencies** T001.
  - **Reproduce** `SELECT` candidates, then `UPDATE` them, from two schedulers with a pause between the two steps.
  - **Understand** Explain `SELECT ... FOR UPDATE`, `SKIP LOCKED` and the inconsistent
    view it produces by design, and optimistic claim by conditional `UPDATE ... WHERE state = 'ready'`.
  - **Design** Choose between lock-and-fetch with `SKIP LOCKED` and fetch-then-conditional-update, as db-scheduler offers both.
  - **Build** The claim path (FR-003).
  - **Prove** Same-item races in both orders, many schedulers on few items, and lost notification after commit.
  - **Evaluate** Measure claim throughput and wasted work for both strategies at 1, 2 and 4 schedulers.
  - **Read** [SELECT locking clause](https://www.postgresql.org/docs/current/sql-select.html#SQL-FOR-UPDATE-SHARE),
    [db-scheduler](https://github.com/kagkarlsson/db-scheduler) README (polling strategies).
  - **Done when** Uniqueness evidence and measurements are reviewed.

### T003 — Enforce weighted multi-pool limits globally

- [ ] T003 [US1] Admit atomically across pools without overbooking or deadlock.
  - **Dependencies** T002, SPEC-008 T001.
  - **Reproduce** Two schedulers each read pool occupancy and insert reservations under READ COMMITTED (write skew). Then lock two pools in opposite orders and trigger a PostgreSQL deadlock error.
  - **Understand** Explain why claim locks on task rows do not protect a pool total.
    Compare Airflow's design (a transaction-scoped advisory lock plus pool row locks),
    per-pool row locks with global lock ordering, and SERIALIZABLE with retries.
  - **Design** Choose the protection and the lock order, and state the resulting serialization point.
  - **Build** Weighted admission (FR-001, FR-002, FR-004, INV-005).
  - **Prove** Different-item contenders on a nearly full pool, multi-pool candidates, release replay, rollback, and the deadlock case.
  - **Evaluate** Measure admission latency and abort rate for two designs.
  - **Read** [Airflow capacity acquisition](https://github.com/apache/airflow/blob/619a787ac81e8b7c8a9102fc78e3f0b00625d04e/airflow-core/src/airflow/jobs/scheduler_job_runner.py#L690),
    [Advisory locks](https://www.postgresql.org/docs/current/explicit-locking.html#ADVISORY-LOCKS), [deadlocks](https://www.postgresql.org/docs/current/explicit-locking.html#LOCKING-DEADLOCKS).
  - **Done when** Safety evidence and the comparison are reviewed.

### T004 — Select candidates without starvation

- [ ] T004 [US2] Bound each scheduling pass without starving admissible work.
  - **Dependencies** T003.
  - **Reproduce** Order candidates by priority with `LIMIT 10`. Fill one pool with
    ten high-priority tasks and leave an idle pool with one low-priority task. Show it never runs.
  - **Understand** Read Airflow's `_select_task_instances_to_queue` loop and explain
    how it grows starved sets and re-queries, and when it stops. Explain what it still cannot prevent.
  - **Design** Choose your approach: exclusion sets, per-pool queries, or a
    fair-queueing policy from SPEC-004 T006 applied to database candidates.
  - **Build** Starvation-aware selection (FR-006).
  - **Prove** The reproduction as a regression test, plus a mixed workload with recorded maximum wait per pool.
  - **Evaluate** Measure queries per pass and pass duration against batch size.
  - **Read** [Airflow scheduler source](https://github.com/apache/airflow/blob/619a787ac81e8b7c8a9102fc78e3f0b00625d04e/airflow-core/src/airflow/jobs/scheduler_job_runner.py), [scheduler tuning docs](https://airflow.apache.org/docs/apache-airflow/stable/administration-and-deployment/scheduler.html).
  - **Done when** The fix and its measurements are reviewed.

### T008 — Enforce per-workflow limits and `depends_on_past`

- [ ] T008 [US5] Bound one workflow's runs and tasks across schedulers, and order a task after its previous run.
  - **Dependencies** T003, T004.
  - **Reproduce** (a) Check a workflow's active-task count with a `SELECT count(*)`
    and admit in a separate statement. With two schedulers, show the limit
    exceeded. (b) Put a limited workflow's tasks at the front of the candidate
    batch and show other workflows starve behind it. (c) Fail the previous run of a
    `depends_on_past` task and show the next instance waits forever with no visible reason.
  - **Understand** Explain why a per-workflow limit is one more pool from T003's
    point of view, and where it differs (one limit per workflow instead of one
    shared pool). Explain how Airflow applies `max_active_runs`, `max_active_tasks`
    and `depends_on_past`, and why the last one is a dependency on time, not on the graph.
  - **Design** Decide where each limit is counted (derived counter or count query),
    how T004's starvation-aware selection skips a workflow at its limit, and what
    "previous run" means. Record the question SPEC-013 must answer again after
    backfills and manual runs exist.
  - **Build** Per-workflow limits and `depends_on_past` (FR-009).
  - **Prove** All three reproductions as regression tests with two schedulers, plus
    a repaired failed run that releases the chain (SC-005).
  - **Evaluate** Measure the extra queries or lock waits per pass that the limits add,
    and compare with T003's global pools.
  - **Read** [Airflow DAGs](https://airflow.apache.org/docs/apache-airflow/stable/core-concepts/dags.html),
    [Airflow tasks and `depends_on_past`](https://airflow.apache.org/docs/apache-airflow/stable/core-concepts/tasks.html).
  - **Done when** Reproductions, fix and measurements are reviewed.

## Phase 3 — Recovery (US3)

### T005 — Detect dead schedulers and recover their work

- [ ] T005 [US3] Heartbeat schedulers, then adopt or reset orphaned and stuck work.
  - **Dependencies** T003.
  - **Reproduce** Kill a scheduler after it commits queued work and before local
    pickup. Separately, pause it with `SIGSTOP` for longer than the heartbeat timeout, then resume it.
  - **Understand** Explain why a missed heartbeat is only *suspicion*, and what the
    paused-then-resumed scheduler can still do. This is the problem SPEC-011's fencing solves for workers.
  - **Design** Choose heartbeat interval, timeout, adoption versus reset, a stuck-queued
    threshold, and what the resumed scheduler must check before acting.
  - **Build** Heartbeats and recovery passes (FR-005).
  - **Prove** Kill, pause and resume, cancellation racing with pickup, and duplicate release attempts.
  - **Evaluate** Measure detection and recovery time against heartbeat settings.
  - **Read** [Airflow orphan adoption](https://github.com/apache/airflow/blob/619a787ac81e8b7c8a9102fc78e3f0b00625d04e/airflow-core/src/airflow/jobs/scheduler_job_runner.py#L3753),
    [stuck in queued](https://github.com/apache/airflow/blob/619a787ac81e8b7c8a9102fc78e3f0b00625d04e/airflow-core/src/airflow/jobs/scheduler_job_runner.py#L3465).
  - **Done when** Recovery evidence is reviewed.

## Phase 4 — Design comparison (US4)

### T006 — Build a leader-elected variant

- [ ] T006 [US4] Elect one active scheduler through the database and compare it with leaderless operation.
  - **Dependencies** T005.
  - **Reproduce** Use a session-level advisory lock (`pg_try_advisory_lock`) as
    leadership. Kill the leader's connection with `pg_terminate_backend` while its
    JVM keeps running, and show two processes acting as leader.
  - **Understand** Explain why leadership tied to a connection or a time-based
    lease can be lost without the old leader noticing (GC pause, network delay),
    and why every leader action must be checked against a monotonic term (an epoch, or "fencing").
  - **Design** Choose the mechanism (advisory lock, lease row with term number)
    and how each committed decision verifies the current term.
  - **Build** The leader-elected variant (FR-007).
  - **Prove** At most one term commits decisions during failover, including the killed-connection and paused-leader cases.
  - **Evaluate** Compare with leaderless operation: throughput, decision latency, lock waits, failover time and code complexity.
  - **Read** [Kubernetes leases](https://kubernetes.io/docs/concepts/architecture/leases/),
    [Quartz clustering](https://www.quartz-scheduler.org/documentation/quartz-2.3.0/configuration/ConfigJDBCJobStoreClustering.html),
    Martin Kleppmann, [How to do distributed locking](https://martin.kleppmann.com/2016/02/08/how-to-do-distributed-locking.html).
  - **Done when** Safety evidence and the comparison report are reviewed.

### T007 — Explain contention and scaling limits

- [ ] T007 [US4] Measure how scheduler count and batch size affect throughput and fairness.
  - **Dependencies** T004, T006, T008.
  - **Reproduce** Add schedulers until throughput stops improving or drops.
  - **Understand** Use `pg_locks`, `pg_stat_activity.wait_event` and `pg_stat_statements`
    to explain where time goes. Explain Amdahl's law for a serialized critical section.
  - **Design** Plan experiments that change one factor at a time: scheduler count, batch size, and polling interval versus `LISTEN/NOTIFY` wake-ups.
  - **Build** The experiment harness.
  - **Prove** Each configuration preserves SC-001 invariants before its numbers count.
  - **Evaluate** Recommend scheduler count and batch size for your workload, with revisit conditions (FR-008).
  - **Read** [Monitoring stats](https://www.postgresql.org/docs/current/monitoring-stats.html), [LISTEN](https://www.postgresql.org/docs/current/sql-listen.html).
  - **Done when** The report is reviewed.

## Dependencies & Execution Order

```text
T001 → T002 → T003 → T004 → T008 ─┐
                 └──→ T005 → T006 ─┴→ T007
```

## Traceability

| Success criterion | Tasks |
| --- | --- |
| SC-001 | T001–T003 |
| SC-002 | T004 |
| SC-003 | T005 |
| SC-004 | T006, T007 |
| SC-005 | T008 |

NFR-001 is evidenced in T001–T003 (database authority). NFR-002 is evidenced in T003, T005 and T007 (declared lock scope, timeouts, batch size).

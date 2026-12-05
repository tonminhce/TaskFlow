# Lessons from other mature systems

Airflow is FlowEngine's main reference ([Airflow research](AIRFLOW_ARCHITECTURE.md)).
These systems solve the same problems differently, and each contributes a
specific exercise. Read the relevant section *after* your first design attempt
for the named task. Facts here were checked against the linked primary sources
on 2026-12-05. Re-verify versions when you activate a feature.

| System | What it does differently | Where FlowEngine uses the lesson |
| --- | --- | --- |
| Temporal | Durable execution through event histories, sharded ownership, an outbox inside the engine | SPEC-007, SPEC-012, SPEC-018 |
| Quartz (JDBC JobStore, clustered) | Java scheduler that serializes trigger acquisition on database lock rows, with misfire policies | SPEC-009, SPEC-013 |
| db-scheduler | Java, PostgreSQL-backed task queue with two claim strategies and heartbeats | SPEC-009, SPEC-011 |
| Kubernetes controllers | Level-triggered reconciliation, leases for leader election | SPEC-004, SPEC-009 |
| FoundationDB, TigerBeetle | Deterministic simulation testing | SPEC-004, SPEC-007 |
| Chubby, Kleppmann on locking | Fencing tokens (sequencers) checked by the resource | SPEC-009, SPEC-011, SPEC-012 |
| Jepsen and Elle | Checking recorded histories against consistency models | SPEC-011, SPEC-017 |
| Stripe | Idempotency keys stored with results | SPEC-011, SPEC-012 |
| Celery | Prefork worker processes, late acknowledgement, visibility timeouts | SPEC-006, SPEC-011 |

## Temporal

Temporal's server has a **history service** partitioned into a fixed number of
**shards**. Each shard owns a set of workflow executions and is assigned to one
history host. Every state transition appends **history events** (event
sourcing) and updates the workflow's mutable state. **Transfer and timer tasks**
are written in the *same database transaction* as the mutable state, and queue
processors later deliver them to the **matching service**, which holds task
queues that workers poll. That is a transactional outbox inside the engine.
Shard ownership carries a monotonically increasing **RangeID**, used to fence a
previous owner. Workflow code must be deterministic because the worker rebuilds
it by replaying history. Activities, which perform side effects, must be
idempotent or not retried.
[Architecture](https://github.com/temporalio/temporal/blob/main/docs/architecture/README.md) ·
[History service](https://github.com/temporalio/temporal/blob/main/docs/architecture/history-service.md).

**Lessons.**

- Replay-based recovery (SPEC-007 T003) needs deterministic apply logic.
- An engine that notifies other components should use an outbox (SPEC-012 T003).
- Sharded ownership with fencing is the scaling path beyond one serialized critical section (SPEC-018 T006).
- Temporal's split between workflow tasks (decisions) and activity tasks (effects) mirrors FlowEngine's split between scheduler decisions and worker execution.

## Quartz Scheduler (clustered JDBC JobStore)

Quartz is the classic Java job scheduler. In clustered mode, every node shares
a database. Trigger acquisition and firing are serialized through row locks on a
`QRTZ_LOCKS` table, for example the `TRIGGER_ACCESS` lock acquired with
`SELECT ... FOR UPDATE`. Nodes "check in" periodically in `QRTZ_SCHEDULER_STATE`,
and a node that stops checking in has its in-progress jobs recovered by
another node if they are marked as requesting recovery. **Misfire instructions**
decide what to do with triggers whose fire time passed while nothing was running
(fire now once, fire all missed, skip).
[Clustering configuration](https://www.quartz-scheduler.org/documentation/quartz-2.3.0/configuration/ConfigJDBCJobStoreClustering.html).

**Lessons.**

- A single named lock row is the coarsest possible critical section. Compare it with Airflow's advisory lock plus `SKIP LOCKED` in SPEC-009 T003.
- Misfire policies are exactly SPEC-013's catch-up policies.
- Check-in timestamps are heartbeats, and their timeout is suspicion, not proof (SPEC-009 T005).

## db-scheduler

db-scheduler is a small Java library: one table of scheduled executions,
claimed by competing scheduler instances. It offers two **polling strategies**.
`fetch` reads due executions and claims each at execution time with a
conditional update (optimistic). `lock-and-fetch` uses
`SELECT ... FOR UPDATE SKIP LOCKED`, which saves one update per execution and
suits high throughput. Running executions update a **heartbeat**. An execution
whose heartbeat goes stale is considered dead and handled by a configurable
`onDeadExecution` policy, by default rescheduling it, so a task interrupted by
a crash may run again.
[Repository and README](https://github.com/kagkarlsson/db-scheduler).

**Lessons.**

- Both claim strategies are worth implementing and measuring (SPEC-009 T002).
- Heartbeat-based dead-execution detection implies at-least-once execution, so task bodies must tolerate repeats (SPEC-011, SPEC-012).

## Kubernetes controllers and leases

Controllers watch desired and observed state and **reconcile** in a loop. Watch
events only enqueue a key for reconciliation, and the reconcile function reads
current state and acts on it: **level-triggered** rather than edge-triggered. A
missed event therefore does not lose work. For leader election, client-go uses
a **Lease** object with a holder identity, a lease duration and renew deadlines.
[Controllers](https://kubernetes.io/docs/concepts/architecture/controller/) ·
[Leases](https://kubernetes.io/docs/concepts/architecture/leases/).

**Lessons.**

- Make readiness recomputable from authoritative state, and treat events as hints (SPEC-004 T002, SPEC-008 T005).
- A lease-based leader can still act after losing the lease, so decisions need a term or epoch check (SPEC-009 T006).

## FoundationDB and TigerBeetle: deterministic simulation

FoundationDB runs the entire distributed database in one thread inside a
simulator that controls the network, disks, clocks and scheduling, driven by a
random seed. Faults are injected deterministically, so any failure can be
replayed exactly from its seed. TigerBeetle's VOPR applies the same idea.
[FoundationDB testing](https://apple.github.io/foundationdb/testing.html) ·
[TigerBeetle](https://github.com/tigerbeetle/tigerbeetle).

**Lessons.** Design the core with injectable time and task hand-off from the
start (SPEC-004 T003). Simulate the disk to test durability (SPEC-007 T001, T006).

## Fencing tokens: Chubby and Kleppmann

Google's Chubby lock service returns a **sequencer** with each lock, which
servers can check to reject requests from an old lock holder. Martin
Kleppmann's analysis of distributed locking shows that a lease cannot protect a
resource by itself: a process paused by GC can wake after expiry and act.
Only a **monotonically increasing fencing token checked by the resource**
prevents the stale write.
[Chubby (OSDI 2006)](https://research.google/pubs/the-chubby-lock-service-for-loosely-coupled-distributed-systems/) ·
[How to do distributed locking](https://martin.kleppmann.com/2016/02/08/how-to-do-distributed-locking.html).

**Lessons.** Reproduce the pause with `SIGSTOP` (SPEC-011 T004), then extend
fencing to an external resource that you control (SPEC-012 T002).

## Jepsen and Elle

Jepsen tests record a **history** of operations (invocation, completion, and
`info` for unknown outcomes) under injected faults, then check it against a
model. Elle infers isolation anomalies from such histories.
[Jepsen analyses](https://jepsen.io/analyses).

**Lessons.** Treat operations with unknown outcomes as possibly applied. Check
whole histories, not single assertions (SPEC-011 T007, SPEC-017 T006).

## Stripe idempotency keys

A client sends an `Idempotency-Key` header. The server stores the key with the
request parameters and the result. A retry with the same key and parameters gets
the stored result, and a retry with different parameters is an error. Keys expire
after a retention period.
[Idempotent requests](https://docs.stripe.com/api/idempotent_requests) ·
[Designing robust APIs with idempotency](https://stripe.com/blog/idempotency).

**Lessons.** The key, fingerprint, result and effect must commit together, and
the guarantee ends when the key expires (SPEC-011 T005, SPEC-012 T001).

## Celery

Celery workers commonly run task code in **prefork** child processes for
isolation. With `acks_late`, a task message is acknowledged after execution, so a
worker crash causes redelivery (at-least-once). Some brokers use a **visibility
timeout** after which unacknowledged messages are redelivered, which is a lease
in disguise and can deliver a long-running task twice.
[Celery tasks guide](https://docs.celeryq.dev/en/stable/userguide/tasks.html).

**Lessons.** Process isolation is the standard answer to runaway task code
(SPEC-006 T005). Any timeout-based redelivery needs fencing or idempotency (SPEC-011).

## Retries, backoff and overload

Marc Brooker's Amazon Builders' Library article shows that exponential backoff
alone keeps clients synchronized, and that jitter spreads them out. The Google
SRE book chapters on overload and cascading failure introduce retry budgets,
deadline propagation and load shedding.
[Timeouts, retries and backoff with jitter](https://aws.amazon.com/builders-library/timeouts-retries-and-backoff-with-jitter/) ·
[Handling overload](https://sre.google/sre-book/handling-overload/) ·
[Addressing cascading failures](https://sre.google/sre-book/addressing-cascading-failures/).

**Lessons.** SPEC-005 T002 (local retry storms) and SPEC-012 T005 (cross-service amplification).

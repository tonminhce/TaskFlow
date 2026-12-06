# FlowEngine roadmap

FlowEngine is a curriculum disguised as a workflow orchestrator. Each feature
starts from a problem you can **reproduce**, asks you to **explain** the
mechanism behind it, then to **design, build, prove, and evaluate** a solution.
The [engineering loop](learning/ENGINEERING_LOOP.md) describes that cycle and
the [curriculum review](CURRICULUM_REVIEW.md) explains why the roadmap was
restructured on 2026-12-05.

The numbered order is the learning sequence. Activate one feature at a time,
after checking its prerequisites against what you actually built. See the
[master specification](MASTER_SPEC.md), [dependency graph](SPEC_DEPENDENCIES.md),
[task index](MASTER_TASK_INDEX.md) and [learning matrix](LEARNING_MATRIX.md).

| Part | Features | Central question |
| --- | --- | --- |
| I — Java and the JVM in one process | 001–003 | What does the JVM actually guarantee, and how do I see what it is doing? |
| II — A local workflow engine | 004–006 | How does a scheduler turn a graph into safe, bounded, cancellable work? |
| III — Durability | 007–008 | What does "committed" mean, from `fsync` up to PostgreSQL MVCC? |
| IV — Coordination and services | 009–012 | What changes when there are several processes, a network, and side effects? |
| V — Orchestration over time and data | 013–016 | How do time, data size, fan-out and external waiting change the model? |
| VI — Evidence at scale | 017–018 | Which claims about capacity and architecture can I defend with data? |
| Tracks | 019–020, career | Can I ship, secure and explain this like a professional engineer? |

## Core path

The full curriculum is large. The core path is the shortest route to a
**working distributed mini-Airflow**: definitions are scheduled on a timetable,
run on remote workers, survive crashes, and are coordinated by several
schedulers over PostgreSQL. Finish it first. Everything else is an extension
that you choose by interest or by the role you are aiming for. Nothing is
removed, and the numbered order still applies inside the path.

| Step | Feature | Scope on the core path | You can now… |
| --- | --- | --- | --- |
| 1 | SPEC-001 Java Concurrency Primitives | All mandatory tasks | Reason about threads, locks, the memory model and executors |
| 2 | SPEC-002 Workflow Definition and DAG Model | All | Define and validate a DAG |
| 3 | SPEC-003 JVM Runtime Laboratory | **T002 only** (benchmarks that survive the JIT) | Measure without fooling yourself; SPEC-006 T007 needs it |
| 4 | SPEC-004 Local Workflow Execution | All | Run a DAG in one process with bounded concurrency |
| 5 | SPEC-005 Task Lifecycle and Failure Handling | All | Retry, time out and cancel tasks |
| 6 | SPEC-006 Execution Isolation and Supervision | All mandatory tasks | Run tasks in supervised child processes |
| 7 | SPEC-007 Durability Laboratory | **T001–T003**, then write the T006 comparison note without the crash harness | Explain what "committed" means and rebuild state by replay |
| 8 | SPEC-008 PostgreSQL Workflow Runtime | All | Keep all engine state in PostgreSQL |
| 9 | SPEC-009 Multi-Scheduler Coordination | All | Run several schedulers safely |
| 10 | SPEC-010 Spring Boot Control Plane | All | Serve the operator API; SPEC-011 needs this server |
| 11 | SPEC-011 Remote Workers, Leases and Fencing | All | Run tasks on remote workers that can fail or pause |
| 12 | SPEC-013 Timetables, Scheduling and Backfill | T001–T006 (T007 is optional) | Schedule runs over time, catch up and backfill |

That is 77 of the 142 tasks. Two shortcuts differ from the full order: SPEC-003
is reduced to T002, and SPEC-008 T001 may start after SPEC-007 T003 plus the
comparison note. SPEC-013's learning order normally follows SPEC-012, but its
technical prerequisite is SPEC-009, so it fits here.

**Extensions** after the core path, in any order that respects
[dependencies](SPEC_DEPENDENCIES.md):

| Extension | Choose it when you want… |
| --- | --- |
| SPEC-003 (rest), SPEC-007 T004–T006 | JVM internals and storage-engine depth (infrastructure and JVM roles) |
| SPEC-012 External Effects and the Outbox | Microservices, idempotency and sagas (backend and payments roles) |
| SPEC-014–016 Data passing, mapping, deferrable tasks | The rest of Airflow's feature set |
| SPEC-017 Observability and Capacity | Performance and SRE evidence |
| SPEC-018 Partitioning, Streaming, Caching | Kafka and Redis, only with a measured need |
| SPEC-019 and SPEC-020 tracks | Shipping and security; their early tasks already anchor on core features |

---

## Part I — Java and the JVM in one process

### SPEC-001 — Java Concurrency Primitives *(active)*

- **Specification** [Bounded queue, worker pool, cancellation, shutdown](../specs/001-java-concurrency-primitives/spec.md).
- **Depends on** Java 25 bootstrap.
- **Reproduce first** A racy counter that loses updates, a stop flag that the
  JIT hoists out of a loop, a lost wake-up, a lock-ordering deadlock and a
  thread-starvation deadlock in a bounded pool.
- **Build** A bounded blocking FIFO queue, a fixed worker pool with explicit
  admission, futures, cancellation and graceful shutdown. Then read the JDK's
  `ArrayBlockingQueue`/`ThreadPoolExecutor` source and compare designs.
- **Learn** JMM happens-before, monitors versus `ReentrantLock`/`Condition`,
  interruption, safe publication, AQS, liveness diagnosis with `jcmd`/JFR, and
  your first JCStress experiment.

### SPEC-002 — Workflow Definition and DAG Model

- **Specification** [Immutable versioned DAG definitions](../specs/002-workflow-definition-dag-model/spec.md).
- **Depends on** Java 25 bootstrap. SPEC-001 comes first in learning order.
- **Reproduce first** An "immutable" definition mutated through an aliased
  collection, and a recursive cycle check that overflows the stack on a deep chain.
- **Build** Identity, immutable snapshots, validation diagnostics, cycle
  detection, deterministic topological order.
- **Learn** OOP modeling (identity versus value), records and sealed types used
  where they pay off, defensive copying, graph representations and complexity.
- **Changed** Typed I/O wiring moved to SPEC-014 and the manifest format to
  SPEC-008, where a consumer exists.

### SPEC-003 — JVM Runtime Laboratory *(new)*

- **Specification** [Measure footprint, JIT, GC and contention on your own code](../specs/003-jvm-runtime-laboratory/spec.md).
- **Depends on** SPEC-002 (the workload) and SPEC-001 (the contention subjects).
- **Reproduce first** A 1M-task DAG that uses far more heap than its data
  suggests, a JMH benchmark that the JIT deletes, a GC pause that dominates
  latency, and false sharing between two counters.
- **Build** Benchmarks and measurement harnesses only. Production code changes
  must be justified by the measurements.
- **Learn** Object layout and compact object headers (JEP 519), JOL, JMH pitfalls,
  JIT tiers, inlining and megamorphic call sites, escape analysis, GC logs and
  collectors (G1, ZGC, Generational Shenandoah), JFR and async-profiler.

## Part II — A local workflow engine

### SPEC-004 — Local Workflow Execution Engine

- **Specification** [Eligibility, bounded dispatch and deterministic simulation](../specs/004-local-workflow-execution/spec.md).
- **Depends on** SPEC-001, SPEC-002, and SPEC-003 for measurement.
- **Reproduce first** A join scheduled twice when two parents complete together,
  and a test that passes or fails depending on thread timing.
- **Build** A single-JVM scheduler that pins runs to versions, computes
  readiness, admits within limits and drains cleanly. Design it with an
  injectable clock and executor so you can test it with deterministic simulation.
- **Learn** Edge-triggered versus level-triggered scheduling (Airflow scheduler
  loop, Kubernetes controllers), priority and starvation, testing concurrent
  systems deterministically (FoundationDB-style simulation).

### SPEC-005 — Task Lifecycle and Failure Handling

- **Specification** [State machine, retries, deadlines, cancellation, trigger rules](../specs/005-task-lifecycle-failure-handling/spec.md).
- **Depends on** SPEC-004.
- **Reproduce first** A retry storm from synchronized immediate retries, a timed
  out task that keeps running, and a join stuck forever after a skipped branch.
- **Build** An explicit lifecycle state machine with attempt history, retry with
  exponential backoff and jitter, deadlines, cancellation, branching and trigger rules.
- **Learn** State machines (enum + transition table versus the State pattern),
  time sources, backoff, jitter and retry budgets.

### SPEC-006 — Execution Isolation and Process Supervision

- **Specification** [Virtual threads, CPU pools and supervised subprocesses](../specs/006-execution-isolation-supervision/spec.md).
- **Depends on** SPEC-005.
- **Reproduce first** A task that ignores interruption and can never be stopped
  inside the JVM, 10,000 virtual threads exhausting a 10-connection resource, a
  CPU-bound task starving an I/O pool, and a child process deadlocked on a full pipe.
- **Build** Platform-pool, virtual-thread and ForkJoin in-process executors, plus
  a supervised subprocess executor with heartbeats and hard termination, behind
  one port. With two real execution environments, the port is now justified.
- **Learn** Virtual-thread scheduling and pinning, `ScopedValue` (final in Java 25),
  work stealing, `ProcessBuilder`/`ProcessHandle`, signals, pipes and why Airflow
  runs every task under a supervisor process.

## Part III — Durability

### SPEC-007 — Durability Laboratory: a Write-Ahead Journal *(new)*

- **Specification** [Append-only journal, fsync, torn writes, recovery](../specs/007-durability-write-ahead-journal/spec.md).
- **Depends on** SPEC-005 (events to record) and SPEC-006 (kill a child process mid-write).
- **Reproduce first** Lose acknowledged state with `kill -9` when you skip
  `force()`, and corrupt recovery with a torn final record.
- **Build** A standalone, file-based run journal: framing, checksums, recovery
  scan, snapshots with compaction, group commit. It is a laboratory and
  comparator. PostgreSQL remains the system's authority ([ADR 0007](adr/0007-durability-laboratory-before-postgresql.md)).
- **Learn** WAL, page cache versus durable media, `FileChannel.force`, event
  sourcing (Temporal histories), log compaction, and the latency/throughput
  trade-off of group commit.

### SPEC-008 — PostgreSQL Workflow Runtime

- **Specification** [Relational authority, MVCC, indexes and recovery](../specs/008-postgresql-workflow-runtime/spec.md).
- **Depends on** SPEC-007.
- **Reproduce first** Lost update and write skew under READ COMMITTED, an
  index the planner ignores, table bloat from a hot `task_instance` row, and a
  pool deadlock from nested connections.
- **Build** Hand-written JDBC and SQL for version-pinned runs, task instances
  and attempt history, conditional state transitions, restart recovery, and
  a serialized definition format with schema migrations.
- **Learn** MVCC (`xmin`/`xmax`), isolation levels and their anomalies, B-tree
  indexes and `EXPLAIN (ANALYZE, BUFFERS)`, HOT updates and vacuum, WAL and
  `synchronous_commit`, HikariCP sizing, Flyway.

## Part IV — Coordination and services

### SPEC-009 — Multi-Scheduler Coordination

- **Specification** [Claims, weighted pools, starvation, leaderless versus leader](../specs/009-multi-scheduler-coordination/spec.md).
- **Depends on** SPEC-008.
- **Reproduce first** Two scheduler JVMs overbooking a pool that each JVM
  enforces correctly on its own, and a high-priority heavy task starving
  forever behind `LIMIT n` batches.
- **Build** `SKIP LOCKED` claims, serialized weighted admission, starvation-aware
  candidate selection, orphan recovery, and a leader-elected variant to compare
  with Airflow's leaderless design.
- **Learn** Row and advisory locks, deadlock detection, competing consumers,
  Airflow's starvation loop and critical section, Quartz and db-scheduler designs, leases.

### SPEC-010 — Spring Boot Control Plane *(new)*

- **Specification** [DI, proxies, transactions and an operator API](../specs/010-spring-boot-control-plane/spec.md).
- **Depends on** SPEC-009.
- **Reproduce first** Composition-root pain in `Main`, then `@Transactional`
  silently not applying through self-invocation, a checked exception that
  commits, and a `REQUIRES_NEW` call that deadlocks a small connection pool.
- **Build** A hand-made mini container and JDK dynamic-proxy transaction
  interceptor (laboratory), then a Spring Boot `flow-server` adapter with an
  operator REST API, lifecycle-managed scheduler loop, actuator health and
  graceful shutdown.
- **Learn** IoC, bean lifecycle, AOP proxies (JDK versus CGLIB), transaction
  propagation, `SmartLifecycle`, Problem Details (RFC 9457), test slices and Testcontainers.

### SPEC-011 — Remote Workers, Leases and Fencing

- **Specification** [Execution API, heartbeats, leases, fencing tokens](../specs/011-remote-workers-leases-fencing/spec.md).
- **Depends on** SPEC-010.
- **Reproduce first** Freeze a worker with `SIGSTOP` past its lease, resume it,
  and watch its late completion overwrite the replacement's result.
- **Build** A worker process that pulls assignments through a versioned execution
  API, renews leases, and reports through fenced, idempotent operations. Add a
  history checker that verifies recorded operation logs against invariants.
- **Learn** Partial failure, timeouts versus failure detection, leases and clock
  assumptions, fencing tokens, at-least-once execution, Jepsen-style checking, fault injection.

### SPEC-012 — External Effects, Idempotency and the Outbox *(new)*

- **Specification** [A ledger microservice, idempotency keys, outbox, sagas](../specs/012-external-effects-idempotency-outbox/spec.md).
- **Depends on** SPEC-011.
- **Reproduce first** A payment posted twice after a lost response, a webhook
  lost by the dual-write between database commit and HTTP call, and a retry
  storm against a slow dependency.
- **Build** A separate ledger service with its own database that validates
  idempotency keys and fencing tokens, a transactional outbox with an idempotent
  consumer, deadline propagation, retry budgets, circuit breaking, and a
  compensating multi-step workflow.
- **Learn** Microservice boundaries and data ownership, the dual-write problem,
  outbox versus CDC, sagas, backoff with jitter, and why exactly-once is a property of
  the receiver.

## Part V — Orchestration over time and data

### SPEC-013 — Timetables, Scheduling and Backfill

- **Specification** [Interval identity and bounded historical runs](../specs/013-timetables-scheduling-backfill/spec.md).
- **Depends on** SPEC-009 technically. Learning order follows SPEC-012.
- **Reproduce first** A daily run created twice across the autumn DST overlap
  and skipped in the spring gap, and a backfill that starves live runs.
- **Learn** `java.time`, zones and offsets, half-open intervals, watermarks,
  idempotent creation, effective-dated configuration.
- **Optional** T007 adds asset-triggered runs (Airflow 3 assets): a consumer
  runs when a producer task updates its data, without losing or duplicating updates.

### SPEC-014 — Task Data Passing and Artifact Storage

- **Specification** [Small outputs, typed wiring, claim checks, streaming](../specs/014-task-data-artifact-storage/spec.md).
- **Depends on** SPEC-011.
- **Reproduce first** An out-of-memory failure from reading a 2 GiB output into a
  `byte[]`, and a 50 MB value in a metadata row that slows every scheduler query.
- **Learn** XCom-style small values versus claim check, typed wiring at the erasure
  boundary, NIO channels and buffers, checksums, atomic publication with rename.

### SPEC-015 — Dynamic Task Mapping

- **Specification** [Frozen membership and recoverable expansion](../specs/015-dynamic-task-mapping/spec.md).
- **Depends on** SPEC-014 (mapping consumes upstream output) and SPEC-013.
- **Reproduce first** A scheduler pass that loads 10,000 mapped instances and
  stalls, and a reduction that runs before expansion finished.
- **Learn** Batch inserts, keyset pagination, derived counters versus scans, and
  memory-bounded aggregation.

### SPEC-016 — Deferrable Tasks and Trigger Engine

- **Specification** [Durable waits and an asynchronous trigger engine](../specs/016-deferrable-tasks-trigger-engine/spec.md).
- **Depends on** SPEC-011 and SPEC-015.
- **Reproduce first** 500 tasks waiting on an external approval holding 500
  worker slots, and a wait lost when the triggerer restarts.
- **Learn** Async I/O with `HttpClient` and `CompletableFuture` versus virtual
  threads, timer wheels and delay queues, event correlation, durable wake-ups.

## Part VI — Evidence at scale

### SPEC-017 — Observability and Capacity Engineering

- **Specification** [Tracing, SLOs, load and chaos with correctness gates](../specs/017-observability-capacity-engineering/spec.md).
- **Depends on** SPEC-012 through SPEC-016 for the full workload. Earlier
  experiments can use completed slices.
- **Reproduce first** A load test whose p99 looks great because of coordinated
  omission, and a metric that blows up memory because of a per-run label.
- **Learn** RED/USE metrics, OpenTelemetry traces across services, Little's law
  and queueing, open versus closed load models, capacity planning, PostgreSQL
  partitioning of history, controlled fault injection.

### SPEC-018 — Optional: Partitioning, Streaming and Caching

- **Specification** [Evidence-gated evaluation](../specs/018-optional-streaming-caching-partitioning/spec.md).
- **Depends on** SPEC-017 evidence or a concrete unmet requirement. Adoption of
  Kafka or Redis requires a separate approved ADR ([ADR 0006](adr/0006-defer-redis-and-kafka.md)).
- **Learn** Partitioned ownership (Temporal-style shards), log-based messaging,
  consumer groups and offsets, cache invalidation, and deciding *not* to adopt.

---

## Parallel tracks

Added 2026-12-05 for software engineer role readiness. Track tasks are
activated *with* an anchor feature, never on their own ([ADR 0010](adr/0010-cross-cutting-tracks.md)).

| Track | Anchors | Content |
| --- | --- | --- |
| [SPEC-019 Delivery Engineering](../specs/019-delivery-engineering/spec.md) | 001, 002, 004+, 010, 011–013, 017 | CI, quality gates, code review of others' code, JVM container images, Compose, rolling deploys with expand/contract migrations, releases and rollback |
| [SPEC-020 Security Fundamentals](../specs/020-security-fundamentals/spec.md) | 008, 010, 011, 012, 016, 019 | Secrets, SQL injection, authentication and object-level authorization, scoped worker tokens, deserialization and SSRF, dependency scanning, threat modeling |
| [Career track](career/README.md) | Weekly, alongside everything | Algorithms practice for coding interviews, 45-minute system design mocks, a story bank and a portfolio |

## Deliberately excluded

| Topic | Why it is not a feature |
| --- | --- |
| Implementing Raft or Paxos | PostgreSQL already provides the single authority. Implementing consensus here would be an exercise with no consumer. Read the Raft paper during SPEC-009 and SPEC-011 instead. |
| Kubernetes executor | It teaches Kubernetes, not engine internals. SPEC-006's subprocess supervisor and SPEC-011's remote workers cover the same isolation and failure problems. |
| ORM (JPA/Hibernate) for the control plane | Hand-written SQL makes locking, isolation and query plans visible. SPEC-010 may compare a JPA read model as an optional exercise. |
| Arbitrary user-code sandboxing | Security isolation needs OS-level controls beyond the curriculum. |
| Lombok and code generators | They hide the boilerplate this curriculum wants you to reason about. |

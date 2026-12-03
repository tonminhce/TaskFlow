# FlowEngine roadmap

FlowEngine starts as a JVM library and grows into a durable and distributed DAG
runtime. The numbered order is the learning sequence. The links open complete
initial feature backlogs. Preparation is complete through analysis. Activate
one feature at a time after verifying its prerequisites against the actual
implementation. See the [master specification](MASTER_SPEC.md), [dependency graph](SPEC_DEPENDENCIES.md)
and [preparation status](PREPARATION_STATUS.md).

## SPEC-001 — Java Concurrency Primitives

- **Depends on** The Java 25 bootstrap.
- **Deliverable** A standalone concurrency module with bounded blocking queues,
  producer–consumer coordination, a reusable thread pool, backpressure,
  future semantics, cancellation, interrupt handling, and graceful shutdown.
- **Learning** Atomicity, safe publication, and correctness under the Java Memory Model.
- **Read** [SPEC-001](../specs/001-java-concurrency-primitives/spec.md) and
  [JLS §17](https://docs.oracle.com/javase/specs/jls/se25/html/jls-17.html).

## SPEC-002 — Workflow Definition and DAG Model

- **Specification** [Versioned DAG and authoring contract](../specs/002-workflow-definition-dag-model/spec.md).
- **Depends on** The Java 25 bootstrap.
- **Deliverable** A framework-independent workflow definition model with
  immutable definitions and explicit validation.
- **Learning** Domain modeling, generics, fluent APIs, graph representations,
  cycle detection, and topological sorting.
- **Read** *Effective Java* on immutability, builders, and generics, and
  [Airflow DAG concepts](https://airflow.apache.org/docs/apache-airflow/stable/core-concepts/dags.html).

## SPEC-003 — Local Workflow Execution Engine

- **Specification** [Eligibility and bounded local execution](../specs/003-local-workflow-execution/spec.md).
- **Depends on** SPEC-001 and SPEC-002.
- **Deliverable** A single-JVM DAG runtime that resolves dependency eligibility,
  runs independent tasks in parallel within limits, and propagates completion
  through fan-out and fan-in.
- **Learning** Coordination between graph readiness, execution capacity, and task completion.
- **Read** [Airflow scheduler](https://airflow.apache.org/docs/apache-airflow/stable/scheduler.html)
  and [Java 25 ExecutorService](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/concurrent/ExecutorService.html).

## SPEC-004 — Task Lifecycle and Failure Handling

- **Specification** [Attempt history, retry and lifecycle races](../specs/004-task-lifecycle-failure-handling/spec.md).
- **Depends on** SPEC-003.
- **Deliverable** A local execution lifecycle with explicit transitions, failure
  propagation, retries, timeouts, and cancellation.
- **Learning** Define contested outcomes and verify them using deterministic tests.
- **Read** *Java Concurrency in Practice*, chapters 6–7, and *Release It!* on stability patterns.

## SPEC-005 — Pluggable Executors and Java 25 Concurrency

- **Specification** [JDK execution models and admission](../specs/005-pluggable-executors-java25/spec.md).
- **Depends on** SPEC-004.
- **Deliverable** Interchangeable execution models compared under representative
  CPU-bound and I/O-bound workloads.
- **Learning** Executor abstractions, platform and virtual threads, scoped values,
  ForkJoinPool, work stealing, backpressure, resource isolation, and comparative
  benchmarking. An optional structured concurrency experiment stays isolated.
- **Read** [JEP 444](https://openjdk.org/jeps/444), [JEP 506](https://openjdk.org/jeps/506),
  [JEP 505](https://openjdk.org/jeps/505), and
  [ForkJoinPool](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/concurrent/ForkJoinPool.html).

## SPEC-006 — Persistent Workflow Runtime

- **Specification** [Durable transitions and restart](../specs/006-persistent-workflow-runtime/spec.md).
- **Depends on** SPEC-005.
- **Deliverable** Durable workflow execution and crash recovery with PostgreSQL.
- **Learning** Relational modeling, JDBC and connection management, transaction
  boundaries, durable transitions, indexes, query plans, batching, and recovery.
- **Read** [JDBC Java API](https://docs.oracle.com/en/java/javase/25/docs/api/java.sql/java/sql/package-summary.html),
  [PostgreSQL indexes](https://www.postgresql.org/docs/current/indexes.html),
  [Using EXPLAIN](https://www.postgresql.org/docs/current/using-explain.html),
  and *Database Internals* on storage engines.

## SPEC-007 — High Availability Scheduler

- **Specification** [Weighted admission, task claiming and contention](../specs/007-high-availability-scheduler/spec.md).
- **Depends on** SPEC-006.
- **Deliverable** Multiple schedulers claim tasks and enforce resource pools and
  global concurrency constraints using the shared database.
- **Learning** Concurrent claiming, row locks, optimistic and pessimistic
  coordination, ACID, MVCC, isolation, and `SKIP LOCKED`.
- **Read** [PostgreSQL concurrency control](https://www.postgresql.org/docs/current/mvcc.html),
  [SELECT locking clauses](https://www.postgresql.org/docs/current/sql-select.html),
  and [Airflow scheduler](https://airflow.apache.org/docs/apache-airflow/stable/scheduler.html).

## SPEC-008 — Distributed Workers and Execution API

- **Specification** [Worker API, leased authority and Spring adapter](../specs/008-distributed-workers-execution-api/spec.md).
- **Depends on** SPEC-007.
- **Deliverable** Distributed execution across worker JVMs with a Spring Boot
  execution API, remote dispatch, heartbeats, leases, fencing tokens, and
  idempotent completion.
- **Learning** Worker lifecycle, network timeouts, partial failure, duplicate
  delivery, at-least-once execution, and network failure recovery.
- **Read** [Spring Boot system requirements](https://docs.spring.io/spring-boot/system-requirements.html)
  and *Designing Data-Intensive Applications* on transactions and distributed failure.

## SPEC-009 — Timetables, Scheduling, and Backfill

- **Specification** [Interval identity and bounded historical runs](../specs/009-timetables-scheduling-backfill/spec.md).
- **Depends on** SPEC-007.
- **Deliverable** Recurring and historical runs with reproducible data intervals,
  catch-up and backfill policy, and a traceable workflow version.
- **Learning** Java Time, time zones, DST gaps and overlaps, and scheduling boundaries.
- **Read** [Java 25 java.time](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/time/package-summary.html)
  and [Airflow timetables](https://airflow.apache.org/docs/apache-airflow/stable/authoring-and-scheduling/timetable.html).

## SPEC-010 — Dynamic Task Mapping

- **Specification** [Frozen membership and recoverable expansion](../specs/010-dynamic-task-mapping/spec.md).
- **Depends on** SPEC-008 and SPEC-009.
- **Deliverable** Runtime task expansion with large fan-out and fan-in, partial
  retries, and enforcement of concurrency limits.
- **Learning** Batch persistence, keyset pagination where applicable, and
  memory-efficient aggregation.
- **Read** [Airflow dynamic task mapping](https://airflow.apache.org/docs/apache-airflow/stable/authoring-and-scheduling/dynamic-task-mapping.html)
  and [PostgreSQL INSERT](https://www.postgresql.org/docs/current/sql-insert.html).

## SPEC-011 — Deferrable Tasks and Trigger Engine

- **Specification** [Durable registration and wake-up authority](../specs/011-deferrable-tasks-trigger-engine/spec.md).
- **Depends on** SPEC-008 and SPEC-010.
- **Deliverable** A durable waiting and trigger facility that resumes deferred
  work after an asynchronous event or a restart.
- **Learning** Asynchronous I/O, trigger evaluation, event-driven resumption,
  duplicate signals, and recovery.
- **Read** [Airflow deferrable tasks](https://airflow.apache.org/docs/apache-airflow/stable/authoring-and-scheduling/deferring.html)
  and [Java 25 asynchronous channels](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/nio/channels/AsynchronousChannel.html).

## SPEC-012 — Artifact Storage and Data Processing

- **Specification** [Streaming content and publication](../specs/012-artifact-storage-data-processing/spec.md).
- **Depends on** SPEC-008.
- **Deliverable** Artifact references and streaming large-file processing across
  worker execution boundaries.
- **Learning** Java NIO, streaming, buffer management, checksums, publication, and cleanup.
- **Read** [Java 25 NIO](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/nio/package-summary.html)
  and [FileChannel](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/nio/channels/FileChannel.html).

## SPEC-013 — Observability and Performance Engineering

- **Specification** [Correctness-preserving performance laboratory](../specs/013-observability-performance-engineering/spec.md).
- **Depends on** SPEC-008 through SPEC-012 for full workload coverage.
- **Deliverable** Repeatable profiling, load, contention, and failure experiments
  with latency distributions and resource saturation evidence.
- **Learning** JFR, JMH, JCStress, lock contention, pool saturation, database
  plans, partitioning, vacuum, table bloat, and failure injection. Add telemetry
  infrastructure only for identified signals.
- **Read** [JFR](https://docs.oracle.com/en/java/javase/25/docs/api/jdk.jfr/module-summary.html),
  [JMH](https://github.com/openjdk/jmh), [JCStress](https://github.com/openjdk/jcstress),
  [PostgreSQL vacuuming](https://www.postgresql.org/docs/current/routine-vacuuming.html),
  and *Java Performance*.

## SPEC-014 — Optional Event Streaming and Caching

- **Specification** [Optional evaluation and ADR gate](../specs/014-optional-streaming-caching/spec.md).
- **Depends on** SPEC-013 evidence or a concrete architectural requirement, and
  explicit ADR approval before adding a service.
- **Deliverable** An evidence-based decision about whether Kafka or Redis solves
  a demonstrated problem with acceptable consistency and operational cost.
- **Learning** Cache invalidation, delivery semantics, replication, partitioning,
  and transactional outbox or idempotent consumer patterns when justified.
- **Read** [ADR 0006](adr/0006-defer-redis-and-kafka.md) and
  *Designing Data-Intensive Applications* on stream processing.

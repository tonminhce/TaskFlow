# FlowEngine preparation status

**As of** 2026-12-03

| Feature | Documentation status | Unchecked tasks |
| --- | --- | --- |
| SPEC-001 · Java Concurrency Primitives | Existing behavioral baseline retained. One internal link repaired. Active Spec Kit feature. | 10 |
| SPEC-002 · Workflow Definition and DAG Model | Prepared | 5 |
| SPEC-003 · Local Workflow Execution Engine | Prepared | 6 |
| SPEC-004 · Task Lifecycle and Failure Handling | Prepared | 6 |
| SPEC-005 · Pluggable Executors and Java 25 Concurrency | Prepared | 8, including 2 optional labs |
| SPEC-006 · Persistent Workflow Runtime | Prepared | 6 |
| SPEC-007 · High Availability Scheduler | Prepared | 5 |
| SPEC-008 · Distributed Workers and Execution API | Prepared | 7 |
| SPEC-009 · Timetables, Scheduling, and Backfill | Prepared | 6 |
| SPEC-010 · Dynamic Task Mapping | Prepared | 6 |
| SPEC-011 · Deferrable Tasks and Trigger Engine | Prepared | 6 |
| SPEC-012 · Artifact Storage and Data Processing | Prepared | 6 |
| SPEC-013 · Observability and Performance Engineering | Prepared | 8 |
| SPEC-014 · Event Streaming and Caching | Prepared as an optional evaluation. Adoption requires a separate approved ADR. | 5 optional |

**Total** 90 unchecked tasks, including 7 optional exercises. Find feature and
task prerequisites in the [dependency graph](SPEC_DEPENDENCIES.md) and
[master task index](MASTER_TASK_INDEX.md).

## Evidence collected during preparation

- Airflow 3.4.0 was inspected at commit `619a787ac81e8b7c8a9102fc78e3f0b00625d04e`.
  The [source report](research/AIRFLOW_ARCHITECTURE.md) identifies actual responsibilities,
  transaction calls, recovery paths and the proposals specific to FlowEngine.
- Checked artifact presence, Spec Kit 1.4.7 path and template resolution,
  requirements-to-task coverage, dependency topology, and repository
  documentation links. The audit mapped 100 functional requirements, 30
  nonfunctional requirements and 52 success criteria. Both dependency graphs
  were acyclic. All 711 local references and 119 probed external URLs resolved.
  An independent source audit verified the pinned Airflow links across 28
  source files. The read-only workflow resolves later features with
  `SPECIFY_FEATURE_NO_PERSIST=1`. The persistent pointer still names
  `specs/001-java-concurrency-primitives`.
- Independent review checked durable authority, reservations and stale-worker
  semantics. The corrected backlog makes overload, expired assignment replay,
  remote retry versus local retry, and logical versus physical capacity
  directly observable.
- `.\mvnw.cmd --batch-mode --no-transfer-progress clean verify` passed on
  Maven 3.10.2 and Microsoft JDK 25.0.4.1. The only test is the existing build
  JVM smoke test. The production JARs are empty and Maven reports its expected
  warnings. Bare `java` and `javac` resolve to JDK 17 on this workstation.
  The wrapper uses JDK 25 via `JAVA_HOME`.

## Assumptions to revalidate on activation

- Preserve earlier behavioral and data contracts. Confirm actual module boundaries,
  execution attempts and compatibility decisions before adopting future plans.
- PostgreSQL 18 documentation provides a stable reference for persistence
  exercises. At activation verify and pin the exact supported PostgreSQL/JDBC
  combination and durability assumptions. Spring Boot 4.2.0 is a documented
  compatible Java 25 candidate. Verify the selected release and dependencies.
- SPEC-009 uses a documented DST gap/overlap policy. SPEC-010 requires complete
  frozen membership before exposing mapped work. SPEC-011 releases task
  reservations during durable waiting and requires ordinary admission on resume.
  SPEC-012 starts with explicit shared filesystem visibility and storage limits.
- Schema, protocol, execution, calendar, storage, performance and infrastructure
  decisions with meaningful alternatives remain tied to human tasks.
  Load and performance amounts in the documents are hypotheses or dataset
  examples. Measurements will come from the maintainer's experiments.

There are no documentation prerequisites blocking [SPEC-001 T001](../specs/001-java-concurrency-primitives/tasks.md#t001--establish-the-bounded-fifo-contract).
The existing bootstrap and staged executable wrapper remain on `main`.

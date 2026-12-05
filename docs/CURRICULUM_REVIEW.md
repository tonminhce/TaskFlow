# Curriculum review — 2026-12-05

This review evaluated the 14-feature roadmap prepared on 2026-12-03 against the
maintainer's learning goals: Java 25, JVM internals, concurrency, OOP and applied
design patterns, Spring Boot, database internals, distributed systems,
microservices, and the topics of *Designing Data-Intensive Applications*. It
used the repository, the pinned Airflow 3.4.0 source and other mature systems
([research](research/)). The outcome is the [18-feature roadmap](ROADMAP.md).

## What was already strong

- The vocabulary separates definition, version, run, task instance, attempt,
  claim, lease and epoch. That separation is the core insight of every serious
  orchestrator, and it is preserved.
- Invariants, failure windows and the "logical outcome versus physical exit"
  distinction are rigorous and were retained ([INVARIANTS](architecture/INVARIANTS.md),
  [FAILURE_MODEL](architecture/FAILURE_MODEL.md)).
- PostgreSQL-first coordination and the evidence gate for Kafka and Redis are
  sound and match Airflow's design. They were kept.
- SPEC-001's contract (commit-or-interrupt, scoped interrupts, separate
  termination) is a high-quality concurrency exercise and is preserved unchanged.
  T001 and T002 remain as you completed them.

## Problems found

| # | Finding | Effect on learning | Change |
| --- | --- | --- | --- |
| 1 | Tasks described the *solution contract* but rarely asked you to provoke the *problem* first. | You learn to satisfy wording instead of discovering why the mechanism exists. | Every task now has **Reproduce → Understand → Design → Build → Prove → Evaluate** steps ([engineering loop](learning/ENGINEERING_LOOP.md)). |
| 2 | JVM internals were almost absent: no object layout, JIT, GC, class loading or safepoints. | One of the stated goals had no exercise. | New **SPEC-003 JVM Runtime Laboratory**, using your own DAG model as the workload. JIT and GC observations recur in SPEC-006, SPEC-015 and SPEC-017. |
| 3 | Measurement tools (JFR, JMH, JCStress) arrived only in SPEC-013, at the end. | You could not "understand why it happens" in the first twelve features with evidence. | JCStress and thread dumps enter in SPEC-001, JMH, JOL and GC logs in SPEC-003. SPEC-017 becomes capacity engineering rather than a first encounter with tools. |
| 4 | SPEC-001 had no labs for the failures that motivate the JMM: lost updates, visibility, deadlock, thread-starvation deadlock. | Happens-before stays abstract. | Labs T011–T014 added to SPEC-001 (plus optional T015 for lock-free CAS and ABA). Existing T001–T010 are unchanged apart from added Reproduce/Evaluate notes. |
| 5 | SPEC-002 required typed input/output wiring and a manifest format before any runtime or store consumed them. | Premature abstraction (Principle XI). Generics at the erasure boundary were exercised without a real caller. | Typed wiring moved to **SPEC-014** where task outputs exist. The serialized definition format moved to **SPEC-008** where the database stores it, like Airflow's serialized DAG. |
| 6 | SPEC-010 mapped over an upstream task's output, but no feature defined how a task produces output. | Incorrect dependency assumption. | Task data passing and artifacts merged into **SPEC-014**, which now precedes mapping (SPEC-015). |
| 7 | "Pluggable executors" introduced a port when all three strategies were in-process thread pools. Process supervision was optional. | The port was not yet justified by real variation, and the most important reason Airflow has a supervisor (you cannot stop a Java thread that ignores interruption) was optional. | SPEC-006 is now **Execution Isolation and Process Supervision**. The subprocess supervisor is mandatory and motivated by a reproduced unstoppable task, so the port has two genuinely different implementations. |
| 8 | Durability jumped straight to PostgreSQL. | Database internals (WAL, fsync, torn writes, recovery, compaction) were learned only as PostgreSQL configuration. | New **SPEC-007 Durability Laboratory**: a standalone write-ahead journal. PostgreSQL remains the authority ([ADR 0007](adr/0007-durability-laboratory-before-postgresql.md)), and SPEC-008 compares the two. |
| 9 | SPEC-008 mixed Spring Boot, the worker protocol, leases, fencing and external effects in one feature. | Too large for one review unit. Spring was one task, so DI, AOP proxies and transaction propagation would be learned shallowly. | Split into **SPEC-010 Spring Boot Control Plane** (including a hand-made mini container and proxy lab), **SPEC-011 Remote Workers, Leases and Fencing**, and **SPEC-012 External Effects, Idempotency and the Outbox**. |
| 10 | Microservices had no real service boundary: workers are not a separate data owner, and the outbox lived only in the optional Kafka evaluation. | Data ownership, dual writes, sagas and the outbox were never encountered for real. | SPEC-012 adds a **ledger service** with its own database. It enforces idempotency keys and fencing tokens. The outbox works on PostgreSQL alone, with no broker. |
| 11 | Concurrency tests relied on hand-built barriers only. Scheduler logic was not designed for deterministic testing. | Flaky tests and unexplained timing failures in SPEC-004 onward. | SPEC-004 introduces deterministic simulation (injected clock and executor), inspired by FoundationDB and Temporal's time-skipping test server. |
| 12 | Scheduling policy (priority, starvation, fairness) appeared only as words in SPEC-007. | Airflow's most instructive scheduler code (the starvation loop in `_select_task_instances_to_queue`) had no matching exercise. | SPEC-004 introduces priority and starvation locally. SPEC-009 reproduces batch starvation across schedulers and compares with Airflow's algorithm. |
| 13 | Leader-based coordination was never contrasted with Airflow's leaderless schedulers. | A central distributed-systems trade-off was missing. | SPEC-009 adds a leader-elected variant (advisory-lock or lease) to compare with the leaderless design. |
| 14 | Retry policy lacked backoff, jitter and retry budgets. Timeouts lacked deadline propagation. | Retry storms and cascading failure, both common production incidents, were not covered. | SPEC-005 (local) and SPEC-012 (cross-service). |
| 15 | Leases were discussed, but no exercise physically paused a process. | Kleppmann's fencing argument stayed theoretical. | SPEC-011 freezes a worker with `SIGSTOP`, and a history checker validates the recorded operations. |

## Sequence change at a glance

| Old | New | Note |
| --- | --- | --- |
| 001 | 001 | Labs added. In progress. |
| 002 | 002 | Narrowed to the model and graph algorithms. |
| — | 003 | New JVM runtime laboratory. |
| 003 | 004 | Adds deterministic simulation, priority and starvation. |
| 004 | 005 | Adds an explicit state machine, backoff and jitter. |
| 005 | 006 | Reframed: execution isolation and supervision. |
| — | 007 | New durability laboratory. |
| 006 | 008 | Adds MVCC inspection, bloat, migrations, definition serialization. |
| 007 | 009 | Adds starvation, leader election and Airflow/Quartz comparison. |
| — | 010 | New Spring Boot control plane. |
| 008 | 011 | Narrowed to workers, leases, fencing and history checking. |
| — | 012 | New external effects, outbox and sagas. |
| 009 | 013 | Timetables. |
| 012 | 014 | Moved earlier, absorbs typed data passing. |
| 010 | 015 | Mapping now depends on data passing. |
| 011 | 016 | Deferral. |
| 013 | 017 | Capacity engineering capstone. |
| 014 | 018 | Optional evaluation, now including partitioned ownership. |

## What did not change

The constitution, the human implementation boundary, the PostgreSQL-first
decision, ADR 0006, and the task completion protocol are unchanged. New ADRs
0007–0009 have **Proposed** status. The maintainer accepts or rejects them when
activating the feature that needs them. No application code or tests were written.

## Constitution check

| Principle | How the revision complies |
| --- | --- |
| I, XII | Tasks describe behavior, questions and evidence. No signatures, classes, SQL or test code are prescribed. |
| VI | New modules (`flow-journal`, `flow-server`, `flow-worker`, `ledger-service`) are introduced by the feature that needs them, at activation. Kafka and Redis remain behind ADR 0006. The journal is a laboratory, not the system's durable authority. |
| XI | Two premature abstractions were removed (typed wiring in SPEC-002, executor port before a second environment). Every pattern prompt states the concrete problem first. |
| V | ADRs 0007–0009 document the new architectural directions with alternatives and revisit conditions. |

## Addendum — role-readiness tracks (2026-12-05)

The maintainer asked to cover four skills a software engineer role tests that
the curriculum did not: algorithms for coding interviews, system design
interviews, shipping practices, and security basics.

- **Shipping and security** became track specs **SPEC-019** and **SPEC-020**,
  whose tasks are activated with anchor features (Proposed [ADR 0010](adr/0010-cross-cutting-tracks.md)).
  Both use the same reproduce-first loop: break the build, kill the container,
  inject the query, steal the token, then fix and prove.
- **Interview skills** became the [career track](career/README.md): a pattern-based
  algorithms plan mapped to places FlowEngine uses each structure, a 45-minute
  system design format with prompts unlocked by completed features, and a story bank.

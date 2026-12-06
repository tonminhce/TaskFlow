# Engineering learning matrix

Organized by the maintainer's learning goals. Each row names the tasks where
the topic is *encountered as a problem*, then *built*, then *revisited at a
larger scale*. Book topics are edition-independent. Look them up in your
edition and bring your own examples to review. Revised 2026-12-05
([curriculum review](CURRICULUM_REVIEW.md)) and 2026-12-06 (required labs and Airflow feature tasks). Task links are in the
[task index](MASTER_TASK_INDEX.md).

## 1. Java 25 language and APIs

| Topic | First problem | Build | Revisit | Question to bring to review |
| --- | --- | --- | --- | --- |
| Records, immutability, defensive copies | SPEC-002 T001 (aliased list) | SPEC-002 T001 | SPEC-008 T003 (codec) | What can still escape a record? |
| Sealed types, pattern matching, expression problem | SPEC-002 T005 (add a kind) | SPEC-002 T005 | SPEC-005 T001 (state machine), SPEC-014 T002 | Which future operation did your choice make hard? |
| Generics and erasure | SPEC-014 T002 (runtime type failure) | SPEC-014 T002 | SPEC-008 T003 | What can the compiler not check across a serialized boundary? |
| `java.time`, clocks, zones | SPEC-005 T003 (wall-clock deadline) | SPEC-013 T001 | SPEC-011 T003 (skewed lease) | Which clock decides expiry, and why that one? |
| NIO channels, buffers, files | SPEC-007 T001 (`force`) | SPEC-014 T003–T008 | SPEC-007 T005 (atomic rename) | What is durable after `write`, and after `force`? |
| `ScopedValue` (JEP 506), virtual threads (JEP 444/491) | SPEC-006 T004 (ThreadLocal leak), T002 (connection flood) | SPEC-006 T002, T004 | SPEC-010 T002 (thread-bound transactions) | What is a virtual thread *not* a unit of? |
| `ProcessBuilder`, `ProcessHandle`, `HttpClient` | SPEC-006 T005 (pipe deadlock) | SPEC-006 T005, SPEC-011 T002 | SPEC-016 T005 (async probes) | What evidence proves a process tree is gone? |

## 2. JVM internals

| Topic | First problem | Build | Revisit | Question |
| --- | --- | --- | --- | --- |
| Object layout, headers, compressed oops, JEP 519 | SPEC-003 T001 (1M-task heap) | SPEC-003 T001 | SPEC-015 T003 | Where do the bytes per task go? |
| JIT tiers, inlining, megamorphic calls, escape analysis | SPEC-003 T002 (deleted benchmark) | SPEC-003 T002–T003 | SPEC-017 T007 | What did the JIT do to your benchmark? |
| Garbage collectors and GC logs | SPEC-003 T004 (pause in probe) | SPEC-003 T004 | SPEC-015 T005, SPEC-017 T004 | Which collector per process role, and why? |
| Class loading, metaspace | SPEC-003 T006 (leaked loader) | SPEC-003 T006 | SPEC-006 T005 (process versus loader isolation) | When is a class unloadable? |
| JVM startup, AOT cache (JEPs 483/514/515) | SPEC-006 T005 (startup per attempt) | SPEC-006 T005 | SPEC-011 T002 | When does subprocess cost become acceptable? |
| Diagnostics: `jcmd`, JFR, async-profiler | SPEC-001 T013 (deadlock dump) | SPEC-003 T005 | SPEC-017 | Which tool answered which question? |

## 3. Multithreading and concurrency

| Topic | First problem | Build | Revisit | Question |
| --- | --- | --- | --- | --- |
| JMM, visibility, atomicity | SPEC-001 T011 (lost update, hoisted flag) | SPEC-001 T002–T003 | SPEC-001 T012 (JCStress) | Which happens-before edge does your code rely on? |
| Locks, conditions, AQS | SPEC-001 T002 (`if` versus `while`) | SPEC-001 T002 | SPEC-001 T014 (JDK source) | Why two conditions and one lock? |
| Executors, futures, cancellation, shutdown | SPEC-001 T004–T009 | SPEC-001 | SPEC-006 T001 | What does `close()` do that `shutdown()` does not? |
| Structured concurrency (JEP 505, preview) | SPEC-006 T008 (leaked subtask) | SPEC-006 T008 | — | Which lifetime does the scope own that an executor does not? |
| Liveness: deadlock, starvation, livelock | SPEC-001 T013 | SPEC-004 T006 (fair admission) | SPEC-009 T004 | What is your starvation bound? |
| Lock-free and CAS | SPEC-001 T015 (ABA) | SPEC-001 T015 | SPEC-003 T005 (false sharing) | Why does `LongAdder` pad? |
| Deterministic testing of concurrent code | SPEC-004 T003 (flaky sleep test) | SPEC-004 T003 | SPEC-005 T002, SPEC-007 T006 | What can simulation not find? |
| Group commit as a concurrency design | SPEC-007 T004 | SPEC-007 T004 | SPEC-008 (`commit_delay`) | How does each writer know it is covered? |
| Work stealing | SPEC-006 T003 | SPEC-006 T003 | — | What granularity makes stealing pay? |

## 4. OOP and applied design patterns

Each pattern appears only where a reproduced problem calls for it.

| Pattern or principle | Problem that justifies it | Task |
| --- | --- | --- |
| Value objects, encapsulation | Aliased mutable state | SPEC-002 T001 |
| Visitor versus sealed + switch versus polymorphism | Adding a task kind | SPEC-002 T005 |
| State (or table-driven state machine) | Meaningless boolean combinations | SPEC-005 T001 |
| Strategy, Specification | Trigger rules that genuinely vary | SPEC-005 T005 |
| Observer | Slow listener stalls the scheduler | SPEC-004 T007 |
| Ports and Adapters, Dependency Inversion | Scheduler knows which execution environment it uses | SPEC-006 T006 |
| Repository, Data Mapper | Hand-written JDBC mapping | SPEC-008 T003 |
| Dependency injection, Proxy, AOP | Wiring boilerplate, transaction demarcation | SPEC-010 T001–T002 |
| Circuit Breaker, Bulkhead | Cascading failure | SPEC-012 T005 |
| Outbox, Idempotent Receiver, Saga | Dual writes, duplicates, partial failure across services | SPEC-012 T003–T006 |
| Claim Check | Large payloads in metadata | SPEC-014 T001, T003 |

For every pattern you adopt, record the concrete problem, the simpler
alternative, the coupling removed, the new cost and the removal condition.

## 5. Spring Boot

| Topic | Task | Question |
| --- | --- | --- |
| IoC container, bean lifecycle | SPEC-010 T001, T003 | What did auto-configuration decide for you? |
| Proxies and AOP | SPEC-010 T002 | Why does self-invocation bypass advice? |
| Transactions and propagation | SPEC-010 T005 | Where does each request's transaction begin and end? |
| REST, validation, Problem Details | SPEC-010 T004 | What does a client learn from each error? |
| Actuator, Micrometer, graceful shutdown | SPEC-010 T003, T006 | Liveness versus readiness? |
| Testing: slices, Testcontainers | SPEC-010 T004–T005 | What does a slice test hide? |
| A second service | SPEC-012 T001 | What does the ledger own that FlowEngine must never touch? |

## 6. Database internals

| Topic | First problem | Build | Revisit | Question |
| --- | --- | --- | --- | --- |
| WAL, `fsync`, torn writes, recovery | SPEC-007 T001–T002 | SPEC-007 | SPEC-008 (PostgreSQL WAL) | What did you promise on acknowledgement? |
| Event sourcing, compaction | SPEC-007 T003, T005 | SPEC-007 | SPEC-018 T006 | Why must replay be deterministic? |
| Isolation levels and anomalies | SPEC-008 T001 | SPEC-008 T004 | SPEC-009 T003 (write skew on pools) | Which anomaly does each operation need prevented? |
| MVCC, vacuum, HOT, bloat | SPEC-008 T002 | SPEC-008 T007 | SPEC-017 T005 | Why does a hot row grow a table? |
| B-tree indexes, plans, pagination | SPEC-008 T007 | SPEC-008 T007 | SPEC-015 T003 | What does each index cost on the write path? |
| Locks: row, advisory, `SKIP LOCKED`, deadlocks | SPEC-009 T002–T003 | SPEC-009 | SPEC-012 T003 (outbox relay) | What does `SKIP LOCKED` deliberately show inconsistently? |
| Connection pools and timeouts | SPEC-008 T006 | SPEC-008 T006 | SPEC-010 T005 | Why is a bigger pool often slower? |
| Partitioning and retention | SPEC-017 T005 | SPEC-017 T005 | — | Detach or delete? |

Reading: Alex Petrov, *Database Internals*. *DDIA* ch. 3 and 7. The PostgreSQL manual chapters linked in SPEC-008.

## 7. Distributed systems

| Topic | First problem | Build | Revisit | Question |
| --- | --- | --- | --- | --- |
| Shared-state coordination across processes | SPEC-009 T001 | SPEC-009 T002–T003 | — | Which invariant needs database authority? |
| Heartbeats, failure detection | SPEC-009 T005 | SPEC-009 T005 | SPEC-011 T003 | Is a missed heartbeat proof of death? |
| Leader election versus leaderless | SPEC-009 T006 | SPEC-009 T006 | SPEC-018 T006 | What happens when the old leader wakes up? |
| Leases, clocks | SPEC-011 T003 | SPEC-011 T003 | — | Whose clock decides expiry? |
| Fencing tokens | SPEC-011 T004 (`SIGSTOP`) | SPEC-011 T004 | SPEC-012 T002 | Who checks the token? |
| Idempotency, lost replies | SPEC-011 T005 | SPEC-011 T005 | SPEC-012 T001 | How long does your guarantee last? |
| Fault injection, history checking | SPEC-011 T006–T007 | SPEC-011 | SPEC-017 T006 | What does an `info` operation mean? |
| Partitioning, sharded ownership | SPEC-017 T004 | SPEC-018 T006 | — | What happens to global limits? |
| Check-then-act across processes (pause, per-workflow limits, clear) | SPEC-009 T008 | SPEC-013 T008, SPEC-010 T007 | — | Which commit does the other process's commit have to be ordered against? |
| Routing and liveness of unserved work | SPEC-011 T008 | SPEC-011 T008 | SPEC-017 | How would you notice a queue nobody consumes? |
| Event-triggered work (assets) | SPEC-013 T007 | SPEC-013 T007 | SPEC-016 | Is it one run per event, or one per batch of events? |

Reading: *DDIA* ch. 5–9. Kleppmann on distributed locking. Gray & Cheriton on leases. The Chubby paper. Jepsen analyses.

## 8. Microservices

| Topic | Task | Question |
| --- | --- | --- |
| Service boundaries and data ownership | SPEC-012 T001, ADR 0009 | What data does each service own? |
| API contracts and versioning | SPEC-010 T004, SPEC-011 T001 | How does an old worker talk to a new server? |
| Dual writes and the outbox | SPEC-012 T003 | Why is no write order safe? |
| Idempotent consumers | SPEC-012 T004 | Where does the dedupe record commit? |
| Timeouts, retries, deadlines, circuit breakers | SPEC-005 T002, SPEC-012 T005 | Which single layer retries? |
| Sagas and compensation | SPEC-012 T006 | What can a concurrent reader observe mid-saga? |
| Reconciliation | SPEC-012 T007 | What still needs a human? |
| Callbacks and notifications | SPEC-012 T008 | What keeps a slow receiver out of the scheduler's critical path? |
| Log shipping and live tails | SPEC-006 T009, SPEC-014 T009 | Who owns a log while the attempt runs, and after? |
| Distributed tracing | SPEC-017 T002 | How does context cross an asynchronous hop? |

## 9. Designing Data-Intensive Applications, chapter by chapter

| DDIA chapter | Where you build it |
| --- | --- |
| 1 Reliable, scalable, maintainable | SPEC-017 (SLOs, load, capacity) |
| 2 Data models | SPEC-002, SPEC-008 T003 |
| 3 Storage and retrieval | SPEC-007, SPEC-008 T002 and T007 |
| 4 Encoding and evolution | SPEC-008 T003 (definition format), SPEC-011 T001 (API versions) |
| 5 Replication | SPEC-018 (evaluation), [failure model](architecture/FAILURE_MODEL.md) |
| 6 Partitioning | SPEC-017 T005, SPEC-018 T006 |
| 7 Transactions | SPEC-008 T001 and T004, SPEC-009 T003 |
| 8 Trouble with distributed systems | SPEC-009 T005–T006, SPEC-011 |
| 9 Consistency and consensus | SPEC-009 T006, SPEC-011 T004 and T007 |
| 10 Batch processing | SPEC-014, SPEC-015 |
| 11 Stream processing | SPEC-012 T003–T004, SPEC-016, SPEC-018 |
| 12 Future of data systems | SPEC-012 T007 (reconciliation), SPEC-017 |

## 10. Shipping software (SPEC-019 track)

| Topic | Task | Question |
| --- | --- | --- |
| Continuous integration, quality gates | SPEC-019 T001–T002 | Which check would have caught your last real bug? |
| Code review of others' code | SPEC-019 T003 | What did the real reviewers see that you missed? |
| JVM container images | SPEC-019 T004 | Why did the container die below its heap limit? |
| Multi-service environments | SPEC-019 T005 | What still needs a manual step after a restart? |
| Zero-downtime deployment | SPEC-019 T006 | How do versions N and N+1 share one schema? |
| Releases and rollback | SPEC-019 T007 | What makes a rollback impossible? |

## 11. Security (SPEC-020 track)

| Topic | Task | Question |
| --- | --- | --- |
| Secrets and least privilege | SPEC-020 T001 | Where could a credential leak, and how fast can you rotate it? |
| Injection | SPEC-020 T002 | Which input reaches a query unbound? |
| Authentication and authorization | SPEC-020 T003 | Is authorization checked per object or only per endpoint? |
| Machine credentials | SPEC-020 T004 | What can a stolen worker token do, and for how long? |
| Deserialization, SSRF | SPEC-020 T005 | Which input reaches a network call? |
| Supply chain | SPEC-020 T006 | What do you ship that you did not write? |
| Connections, variables and secrets backends | SPEC-020 T008 | What can masking never catch? |
| Threat modeling | SPEC-020 T007 | Which risks did you accept, and why? |

## 12. Interview readiness (career track)

| Skill | Guide |
| --- | --- |
| Algorithms and data structures | [DSA track](career/DSA_TRACK.md), mapped to the FlowEngine places each pattern appears |
| System design interviews | [System design track](career/SYSTEM_DESIGN_TRACK.md), prompts unlocked by FlowEngine features |
| Behavioral interviews and portfolio | [Career track](career/README.md) story bank |

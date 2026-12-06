# FlowEngine master task index

Generated from the `tasks.md` files on 2026-12-05 after the [curriculum review](CURRICULUM_REVIEW.md),
updated 2026-12-06 (optional tasks made required, eight Airflow feature tasks added).
Open a task for its Reproduce → Understand → Design → Build → Prove → Evaluate steps
([engineering loop](learning/ENGINEERING_LOOP.md)). Prerequisites are the incoming edges
of each feature's task graph. Unqualified task IDs refer to the same feature. Feature
handoffs are in the [dependency graph](SPEC_DEPENDENCIES.md).

**150 tasks** across 20 specifications: 1 complete, none optional.

## SPEC-001 — Java Concurrency Primitives

[Specification](../specs/001-java-concurrency-primitives/spec.md) · [Plan](../specs/001-java-concurrency-primitives/plan.md) · [Tasks](../specs/001-java-concurrency-primitives/tasks.md)

| Task | Status | Prerequisites | Focus |
| --- | --- | --- | --- |
| [T001 — Establish the bounded FIFO contract](../specs/001-java-concurrency-primitives/tasks.md#t001--establish-the-bounded-fifo-contract) | done | Bootstrap. | Choose the minimal typed queue API and establish item accounting and capacity boundaries. |
| [T002 — Coordinate producers and consumers](../specs/001-java-concurrency-primitives/tasks.md#t002--coordinate-producers-and-consumers) | open | T001. | Coordinate producers and consumers with state-dependent blocking and atomic transfers. |
| [T003 — Preserve queue interruption and visibility](../specs/001-java-concurrency-primitives/tasks.md#t003--preserve-queue-interruption-and-visibility) | open | T002. | Identify the happens-before edge and handle an interrupt that races with a transfer. |
| [T004 — Establish worker ownership and reuse](../specs/001-java-concurrency-primitives/tasks.md#t004--establish-worker-ownership-and-reuse) | open | T003. | Define how work belongs to the pool and when its resource lifetimes begin and end. |
| [T005 — Enforce bounded admission](../specs/001-java-concurrency-primitives/tasks.md#t005--enforce-bounded-admission) | open | T004. | Make caller-visible backpressure predictable under load. |
| [T006 — Publish results and task failures](../specs/001-java-concurrency-primitives/tasks.md#t006--publish-results-and-task-failures) | open | T005. | Design ownership and publication of a result across threads. |
| [T007 — Cancel work before execution](../specs/001-java-concurrency-primitives/tasks.md#t007--cancel-work-before-execution) | open | T006. | Reconcile pending task ownership, result outcomes, and backlog capacity. |
| [T008 — Contain running cancellation and interrupts](../specs/001-java-concurrency-primitives/tasks.md#t008--contain-running-cancellation-and-interrupts) | open | T007. | Separate task result lifetime from execution lifetime and reason about interrupt ownership. |
| [T009 — Finish graceful closure and bounded termination observation](../specs/001-java-concurrency-primitives/tasks.md#t009--finish-graceful-closure-and-bounded-termination-observation) | open | T008. | Make admission closure, drain, and stable termination observable under races. |
| [T010 — Review integrated safety and progress evidence](../specs/001-java-concurrency-primitives/tasks.md#t010--review-integrated-safety-and-progress-evidence) | open | T003, T006, T008, T009, and labs T011–T014. | Validate the feature across boundaries and communicate which concurrency claims are established by reasoning and which are exercised by tests. |
| [T011 — Lab: reproduce races and visibility failures](../specs/001-java-concurrency-primitives/tasks.md#t011--lab-reproduce-races-and-visibility-failures) | open | T002. Do it before T003. | Explain (a) as a non-atomic read-modify-write and (b) as a legal compiler transformation (loop-invariant hoisting) under JLS §17.4. |
| [T012 — Lab: first JCStress experiment](../specs/001-java-concurrency-primitives/tasks.md#t012--lab-first-jcstress-experiment) | open | T003. | Explain JCStress outcome classes (ACCEPTABLE, FORBIDDEN, ACCEPTABLE_INTERESTING) and why a FORBIDDEN outcome that never appears is still not a proof. |
| [T013 — Lab: deadlock and liveness diagnosis](../specs/001-java-concurrency-primitives/tasks.md#t013--lab-deadlock-and-liveness-diagnosis) | open | T006. Do it before T007. | Capture `jcmd <pid> Thread.print` and a JFR recording for (a) and (b). |
| [T014 — Read the JDK: compare with `ArrayBlockingQueue` and `ThreadPoolExecutor`](../specs/001-java-concurrency-primitives/tasks.md#t014--read-the-jdk-compare-with-arrayblockingqueue-and-threadpoolexecutor) | open | T009. | In `ThreadPoolExecutor`, explain how `ctl` packs run state and worker count into one `AtomicInteger`, why `Worker` extends `AbstractQueuedSynchronizer`, and wha |
| [T015 — Lab: lock-free stack and the ABA problem](../specs/001-java-concurrency-primitives/tasks.md#t015--lab-lock-free-stack-and-the-aba-problem) | open | T012. Do it before T014, so the JDK reading can compare your CAS loop with the lock-free fast paths in `ThreadPoolExecutor` and AQS. | Explain why garbage collection normally prevents ABA in Java and what `AtomicStampedReference` adds. |

## SPEC-002 — Workflow Definition and DAG Model

[Specification](../specs/002-workflow-definition-dag-model/spec.md) · [Plan](../specs/002-workflow-definition-dag-model/plan.md) · [Tasks](../specs/002-workflow-definition-dag-model/tasks.md)

| Task | Status | Prerequisites | Focus |
| --- | --- | --- | --- |
| [T001 — Define identity and freeze a definition](../specs/002-workflow-definition-dag-model/tasks.md#t001--define-identity-and-freeze-a-definition) | open | Java 25 bootstrap. SPEC-001 precedes this in learning order. | Explain the difference between an unmodifiable *view* and an immutable *copy*. |
| [T002 — Report every structural error deterministically](../specs/002-workflow-definition-dag-model/tasks.md#t002--report-every-structural-error-deterministically) | open | T001. | Explain why hash iteration order is unspecified, and why nondeterministic diagnostics make tests and reviews unreliable. |
| [T003 — Detect cycles and produce a stable topological order](../specs/002-workflow-definition-dag-model/tasks.md#t003--detect-cycles-and-produce-a-stable-topological-order) | open | T002. | Compare Kahn's algorithm with iterative DFS: which reports *where* the cycle is, which gives a natural tie-break, and what each costs in memory. |
| [T004 — Design the scheduler's read model](../specs/002-workflow-definition-dag-model/tasks.md#t004--design-the-schedulers-read-model) | open | T003. | Explain adjacency lists, edge lists and index-based compact representations (task IDs mapped to `int` indices, neighbours in arrays). |
| [T005 — Model task kinds and confront the expression problem](../specs/002-workflow-definition-dag-model/tasks.md#t005--model-task-kinds-and-confront-the-expression-problem) | open | T002. | Explain the expression problem: object-oriented polymorphism makes new kinds easy and new operations hard, while sealed types with exhaustive `switch` (JEP 441) |

## SPEC-003 — JVM Runtime Laboratory

[Specification](../specs/003-jvm-runtime-laboratory/spec.md) · [Plan](../specs/003-jvm-runtime-laboratory/plan.md) · [Tasks](../specs/003-jvm-runtime-laboratory/tasks.md)

| Task | Status | Prerequisites | Focus |
| --- | --- | --- | --- |
| [T001 — Predict and measure object footprint](../specs/003-jvm-runtime-laboratory/tasks.md#t001--predict-and-measure-object-footprint) | open | SPEC-002 T004. | Draw the layout of one task: object header (mark word and class pointer), fields, padding, references, the `String` and its `byte[]`, collection entries, and bo |
| [T002 — Write benchmarks that survive the JIT](../specs/003-jvm-runtime-laboratory/tasks.md#t002--write-benchmarks-that-survive-the-jit) | open | T001, SPEC-001 T011. | Explain dead-code elimination, constant folding, on-stack replacement, profile pollution across benchmarks in one JVM (why forks matter), and what `Blackhole` a |
| [T003 — Observe tiered compilation, inlining and megamorphic dispatch](../specs/003-jvm-runtime-laboratory/tasks.md#t003--observe-tiered-compilation-inlining-and-megamorphic-dispatch) | open | T002, SPEC-002 T005. | Explain interpreter, C1 and C2 tiers, inline caches (monomorphic, bimorphic, megamorphic), why inlining enables other optimizations, and how escape analysis can |
| [T004 — Compare garbage collectors on your own workload](../specs/003-jvm-runtime-laboratory/tasks.md#t004--compare-garbage-collectors-on-your-own-workload) | open | T001. | Explain generational collection, G1 regions and humongous objects, ZGC's concurrent relocation with load barriers, and Shenandoah. |
| [T005 — Reproduce false sharing and lock contention](../specs/003-jvm-runtime-laboratory/tasks.md#t005--reproduce-false-sharing-and-lock-contention) | open | T002. | Explain cache lines, MESI-style coherence traffic and why independent variables can interfere. |
| [T006 — Load versioned code and leak a class loader](../specs/003-jvm-runtime-laboratory/tasks.md#t006--load-versioned-code-and-leak-a-class-loader) | open | T001. | Explain parent delegation, class identity (name plus defining loader), why a class loader is unloadable only when every class and instance it defined is unreach |

## SPEC-004 — Local Workflow Execution Engine

[Specification](../specs/004-local-workflow-execution/spec.md) · [Plan](../specs/004-local-workflow-execution/plan.md) · [Tasks](../specs/004-local-workflow-execution/tasks.md)

| Task | Status | Prerequisites | Focus |
| --- | --- | --- | --- |
| [T001 — Create isolated runs pinned to accepted versions](../specs/004-local-workflow-execution/tasks.md#t001--create-isolated-runs-pinned-to-accepted-versions) | open | SPEC-001, SPEC-002. | Explain the identity dimensions: workflow, version, run, task instance, attempt. |
| [T002 — Evaluate readiness: level-triggered versus edge-triggered](../specs/004-local-workflow-execution/tasks.md#t002--evaluate-readiness-level-triggered-versus-edge-triggered) | open | T001. | Contrast edge-triggered (react to each event) and level-triggered (recompute from current state) designs. |
| [T003 — Make the coordinator deterministically testable](../specs/004-local-workflow-execution/tasks.md#t003--make-the-coordinator-deterministically-testable) | open | T002. | Explain how FoundationDB-style simulation works: one thread, a virtual clock, every source of nondeterminism (time, scheduling order, randomness) supplied by th |
| [T004 — Establish bounded dispatch and explicit refusal](../specs/004-local-workflow-execution/tasks.md#t004--establish-bounded-dispatch-and-explicit-refusal) | open | T003. | Explain why eligibility, admission and executor acceptance are three facts, and where acceptance becomes authoritative. |
| [T005 — Account for fast and duplicate outcome observations](../specs/004-local-workflow-execution/tasks.md#t005--account-for-fast-and-duplicate-outcome-observations) | open | T004. | Explain the publication and ownership problem, and why a `CompletableFuture` callback may run on the completing thread or the registering thread. |
| [T006 — Prioritize without starving](../specs/004-local-workflow-execution/tasks.md#t006--prioritize-without-starving) | open | T005. | Explain strict priority, aging, weighted fair queueing and deficit round robin. |
| [T007 — Publish bounded diagnostics and explicit run outcomes](../specs/004-local-workflow-execution/tasks.md#t007--publish-bounded-diagnostics-and-explicit-run-outcomes) | open | T005. | Explain why observers must not be authorities, and the trade-offs of dropping, sampling or blocking when an observer falls behind. |
| [T008 — Close and drain the local runtime](../specs/004-local-workflow-execution/tasks.md#t008--close-and-drain-the-local-runtime) | open | T007. | Explain why internal admission must continue for accepted runs while external run admission stops. |

## SPEC-005 — Task Lifecycle and Failure Handling

[Specification](../specs/005-task-lifecycle-failure-handling/spec.md) · [Plan](../specs/005-task-lifecycle-failure-handling/plan.md) · [Tasks](../specs/005-task-lifecycle-failure-handling/tasks.md)

| Task | Status | Prerequisites | Focus |
| --- | --- | --- | --- |
| [T001 — Make the lifecycle an explicit state machine with immutable history](../specs/005-task-lifecycle-failure-handling/tasks.md#t001--make-the-lifecycle-an-explicit-state-machine-with-immutable-history) | open | SPEC-004. | Explain why a task instance's logical state and each attempt's outcome are different state machines. |
| [T002 — Retry with exponential backoff, jitter and a budget](../specs/005-task-lifecycle-failure-handling/tasks.md#t002--retry-with-exponential-backoff-jitter-and-a-budget) | open | T001. | Explain why jitter breaks synchronization. |
| [T003 — Decide timeouts against competing completions](../specs/005-task-lifecycle-failure-handling/tasks.md#t003--decide-timeouts-against-competing-completions) | open | T002. | Explain monotonic versus wall-clock time (`System.nanoTime`, `Clock`, `InstantSource`), and why the deadline starts at body start, not at readiness. |
| [T004 — Cancel at task and run boundaries](../specs/005-task-lifecycle-failure-handling/tasks.md#t004--cancel-at-task-and-run-boundaries) | open | T003. | Explain the linearization point of cancellation, and why a cooperative interrupt is a request, not an outcome. |
| [T005 — Add branching and trigger rules](../specs/005-task-lifecycle-failure-handling/tasks.md#t005--add-branching-and-trigger-rules) | open | T004. | Read Airflow's trigger-rule dependency and explain how `all_success`, `all_done`, `one_success`, `one_failed` and `none_failed_min_one_success` treat skipped an |
| [T006 — Verify run aggregation and the lifecycle trace](../specs/005-task-lifecycle-failure-handling/tasks.md#t006--verify-run-aggregation-and-the-lifecycle-trace) | open | T005. | Explain why the run outcome needs its own rule, separate from trigger rules. |

## SPEC-006 — Execution Isolation and Process Supervision

[Specification](../specs/006-execution-isolation-supervision/spec.md) · [Plan](../specs/006-execution-isolation-supervision/plan.md) · [Tasks](../specs/006-execution-isolation-supervision/tasks.md)

| Task | Status | Prerequisites | Focus |
| --- | --- | --- | --- |
| [T001 — Adopt a standard bounded platform pool](../specs/006-execution-isolation-supervision/tasks.md#t001--adopt-a-standard-bounded-platform-pool) | open | SPEC-005. | Explain `ThreadPoolExecutor` core/max sizes, queue choice and rejection policy, and how they map to your SPEC-001 contract (SPEC-001 T014). |
| [T002 — Use virtual threads with explicit resource admission](../specs/006-execution-isolation-supervision/tasks.md#t002--use-virtual-threads-with-explicit-resource-admission) | open | T001. | Explain carriers, mounting and unmounting, the default scheduler (a ForkJoinPool), and why a virtual thread is a unit of waiting, not of CPU or connections. |
| [T003 — Isolate CPU-bound work on ForkJoin](../specs/006-execution-isolation-supervision/tasks.md#t003--isolate-cpu-bound-work-on-forkjoin) | open | T002. | Explain work stealing, deque-per-worker, why `ForkJoinPool.commonPool()` is shared JVM-wide (including parallel streams), and granularity trade-offs. |
| [T004 — Scope execution context and stop leakage](../specs/006-execution-isolation-supervision/tasks.md#t004--scope-execution-context-and-stop-leakage) | open | T003. | Explain why `ThreadLocal` is risky with pooling and costly with millions of virtual threads, and how `ScopedValue` (JEP 506, final in Java 25) bounds lifetime b |
| [T005 — Supervise tasks in child processes](../specs/006-execution-isolation-supervision/tasks.md#t005--supervise-tasks-in-child-processes) | open | T001. It can run in parallel with T002–T004. | Explain pipes and their kernel buffers, why output must be drained concurrently or redirected, SIGTERM versus SIGKILL (`destroy` versus `destroyForcibly`), `Pro |
| [T006 — Extract the execution port and run one conformance suite](../specs/006-execution-isolation-supervision/tasks.md#t006--extract-the-execution-port-and-run-one-conformance-suite) | open | T004, T005. | Explain Ports and Adapters and Dependency Inversion. |
| [T007 — Measure strategies and choose defaults](../specs/006-execution-isolation-supervision/tasks.md#t007--measure-strategies-and-choose-defaults) | open | T006, SPEC-003 T002. | Explain workload equivalence, offered load versus throughput, and queue time versus service time. |
| [T008 — Structured Concurrency preview laboratory](../specs/006-execution-isolation-supervision/tasks.md#t008--structured-concurrency-preview-laboratory) | open | T004. | Explain structured concurrency's lifetime rule and how JEP 505 (fifth preview) changed the API to static factories. |
| [T009 — Capture per-attempt task logs](../specs/006-execution-isolation-supervision/tasks.md#t009--capture-per-attempt-task-logs) | open | T005. | Explain why the drain thread from T005 is the natural place to write the log, what is lost when the parent itself crashes, and why a reader needs an offset rath |

## SPEC-007 — Durability Laboratory: a Write-Ahead Journal

[Specification](../specs/007-durability-write-ahead-journal/spec.md) · [Plan](../specs/007-durability-write-ahead-journal/plan.md) · [Tasks](../specs/007-durability-write-ahead-journal/tasks.md)

| Task | Status | Prerequisites | Focus |
| --- | --- | --- | --- |
| [T001 — Separate process crashes from OS crashes](../specs/007-durability-write-ahead-journal/tasks.md#t001--separate-process-crashes-from-os-crashes) | open | SPEC-006 T005, SPEC-005 T006. | Explain user-space buffers, the kernel page cache, `write` versus `fsync`/`fdatasync`, `FileChannel.force(boolean metadata)`, disk write caches, and what macOS  |
| [T002 — Frame and checksum records, survive torn writes](../specs/007-durability-write-ahead-journal/tasks.md#t002--frame-and-checksum-records-survive-torn-writes) | open | T001. | Explain why sector writes are atomic only up to some size, why a length prefix alone is unsafe, and what CRC32C detects and does not detect. |
| [T003 — Rebuild run state by replay](../specs/007-durability-write-ahead-journal/tasks.md#t003--rebuild-run-state-by-replay) | open | T002. | Explain event sourcing, why replay must be deterministic (no wall clock, randomness or iteration-order dependence during apply), and why Temporal requires deter |
| [T004 — Group commit](../specs/007-durability-write-ahead-journal/tasks.md#t004--group-commit) | open | T001. | Explain the leader/follower group-commit design: one thread forces on behalf of all writes appended so far, and each writer waits until the forced position cove |
| [T005 — Snapshot and compact safely](../specs/007-durability-write-ahead-journal/tasks.md#t005--snapshot-and-compact-safely) | open | T003. | Explain atomic rename, why the directory entry needs its own `force`, and the snapshot-then-truncate ordering. |
| [T006 — Run the crash harness and compare with a database](../specs/007-durability-write-ahead-journal/tasks.md#t006--run-the-crash-harness-and-compare-with-a-database) | open | T004, T005. | Explain why random crash points find bugs that hand-picked points miss, and the limits of a simulated disk. |

## SPEC-008 — PostgreSQL Workflow Runtime

[Specification](../specs/008-postgresql-workflow-runtime/spec.md) · [Plan](../specs/008-postgresql-workflow-runtime/plan.md) · [Tasks](../specs/008-postgresql-workflow-runtime/tasks.md)

| Task | Status | Prerequisites | Focus |
| --- | --- | --- | --- |
| [T001 — Reproduce isolation anomalies](../specs/008-postgresql-workflow-runtime/tasks.md#t001--reproduce-isolation-anomalies) | open | SPEC-007 T006 (on the roadmap core path: SPEC-007 T003 plus the comparison note). | Explain snapshot isolation, why PostgreSQL's REPEATABLE READ prevents lost update by aborting (serialization failure) but permits write skew, and how SERIALIZAB |
| [T002 — Watch MVCC, vacuum and HOT at work](../specs/008-postgresql-workflow-runtime/tasks.md#t002--watch-mvcc-vacuum-and-hot-at-work) | open | T001. | Explain tuple visibility rules, why every UPDATE writes a new tuple, HOT updates (no indexed column changed, room on the page), `fillfactor`, vacuum versus `VAC |
| [T003 — Persist definitions, runs and history with migrations](../specs/008-postgresql-workflow-runtime/tasks.md#t003--persist-definitions-runs-and-history-with-migrations) | open | T002, SPEC-002. | Explain normalization versus storing the serialized definition as a document (`jsonb`), and how Airflow separates `serialized_dag` from runs. |
| [T004 — Make transitions atomic, conditional and replayable](../specs/008-postgresql-workflow-runtime/tasks.md#t004--make-transitions-atomic-conditional-and-replayable) | open | T003, T001. | Explain `UPDATE ... |
| [T005 — Recover after restart from committed facts](../specs/008-postgresql-workflow-runtime/tasks.md#t005--recover-after-restart-from-committed-facts) | open | T004, SPEC-004 T002. | Explain why your level-triggered readiness path (SPEC-004 T002) makes recovery simple, and what to do with attempts that were RUNNING when the scheduler died. |
| [T006 — Bound connections and avoid pool deadlock](../specs/008-postgresql-workflow-runtime/tasks.md#t006--bound-connections-and-avoid-pool-deadlock) | open | T004. | Explain HikariCP `maximumPoolSize`, `connectionTimeout`, PostgreSQL `statement_timeout`, `lock_timeout` and `idle_in_transaction_session_timeout`. |
| [T007 — Index and query history at scale](../specs/008-postgresql-workflow-runtime/tasks.md#t007--index-and-query-history-at-scale) | open | T005, T002. | Explain B-tree structure, selectivity, composite index column order, partial indexes (for example only active states), index-only scans and the visibility map,  |

## SPEC-009 — Multi-Scheduler Coordination

[Specification](../specs/009-multi-scheduler-coordination/spec.md) · [Plan](../specs/009-multi-scheduler-coordination/plan.md) · [Tasks](../specs/009-multi-scheduler-coordination/tasks.md)

| Task | Status | Prerequisites | Focus |
| --- | --- | --- | --- |
| [T001 — Reproduce the thread-to-process coordination gap](../specs/009-multi-scheduler-coordination/tasks.md#t001--reproduce-the-thread-to-process-coordination-gap) | open | SPEC-008. | Explain why a JVM lock protects nothing across processes, and which invariants now need database authority. |
| [T002 — Claim work exactly once](../specs/009-multi-scheduler-coordination/tasks.md#t002--claim-work-exactly-once) | open | T001. | Explain `SELECT ... |
| [T003 — Enforce weighted multi-pool limits globally](../specs/009-multi-scheduler-coordination/tasks.md#t003--enforce-weighted-multi-pool-limits-globally) | open | T002, SPEC-008 T001. | Explain why claim locks on task rows do not protect a pool total. |
| [T004 — Select candidates without starvation](../specs/009-multi-scheduler-coordination/tasks.md#t004--select-candidates-without-starvation) | open | T003. | Read Airflow's `_select_task_instances_to_queue` loop and explain how it grows starved sets and re-queries, and when it stops. |
| [T005 — Detect dead schedulers and recover their work](../specs/009-multi-scheduler-coordination/tasks.md#t005--detect-dead-schedulers-and-recover-their-work) | open | T003. | Explain why a missed heartbeat is only *suspicion*, and what the paused-then-resumed scheduler can still do. |
| [T006 — Build a leader-elected variant](../specs/009-multi-scheduler-coordination/tasks.md#t006--build-a-leader-elected-variant) | open | T005. | Explain why leadership tied to a connection or a time-based lease can be lost without the old leader noticing (GC pause, network delay), and why every leader ac |
| [T007 — Explain contention and scaling limits](../specs/009-multi-scheduler-coordination/tasks.md#t007--explain-contention-and-scaling-limits) | open | T004, T006, T008. | Use `pg_locks`, `pg_stat_activity.wait_event` and `pg_stat_statements` to explain where time goes. |
| [T008 — Enforce per-workflow limits and `depends_on_past`](../specs/009-multi-scheduler-coordination/tasks.md#t008--enforce-per-workflow-limits-and-depends_on_past) | open | T003, T004. | Explain why a per-workflow limit is one more pool from T003's point of view, and where it differs (one limit per workflow instead of one shared pool). |

## SPEC-010 — Spring Boot Control Plane

[Specification](../specs/010-spring-boot-control-plane/spec.md) · [Plan](../specs/010-spring-boot-control-plane/plan.md) · [Tasks](../specs/010-spring-boot-control-plane/tasks.md)

| Task | Status | Prerequisites | Focus |
| --- | --- | --- | --- |
| [T001 — Build a miniature dependency-injection container](../specs/010-spring-boot-control-plane/tasks.md#t001--build-a-miniature-dependency-injection-container) | open | SPEC-009. | Explain inversion of control, constructor injection, the dependency graph (and its cycle detection, as in SPEC-002 T003), singleton versus prototype scope, and  |
| [T002 — Build a transaction proxy and break it](../specs/010-spring-boot-control-plane/tasks.md#t002--build-a-transaction-proxy-and-break-it) | open | T001, SPEC-008 T004. | Explain JDK dynamic proxies (interfaces only) versus subclass proxies (CGLIB/ByteBuddy, used by Spring for classes), why `this` calls bypass both, and how the c |
| [T003 — Compose the control plane on Spring Boot](../specs/010-spring-boot-control-plane/tasks.md#t003--compose-the-control-plane-on-spring-boot) | open | T002. | Explain the application context lifecycle, `SmartLifecycle` phases, `@ConfigurationProperties` binding and validation, and auto-configuration with conditions. |
| [T004 — Design the operator REST API](../specs/010-spring-boot-control-plane/tasks.md#t004--design-the-operator-rest-api) | open | T003. | Explain resource modeling, idempotent versus non-idempotent HTTP methods, status codes for conflicts and validation, Problem Details, pagination with keyset cur |
| [T005 — Reproduce Spring's transaction pitfalls](../specs/010-spring-boot-control-plane/tasks.md#t005--reproduce-springs-transaction-pitfalls) | open | T004. | Explain physical versus logical transactions, propagation behaviors, default rollback rules, and why transaction scope should not include network calls. |
| [T006 — Make the service operable](../specs/010-spring-boot-control-plane/tasks.md#t006--make-the-service-operable) | open | T005. | Explain liveness versus readiness, why a liveness check must not depend on the database, and metric cardinality. |
| [T007 — Clear and rerun task instances](../specs/010-spring-boot-control-plane/tasks.md#t007--clear-and-rerun-task-instances) | open | T004. SPEC-005's lifecycle state machine and SPEC-008 T004's conditional transitions. | Explain why clearing is a new transition into your lifecycle state machine (a terminal state is no longer final), why the attempt number must keep growing, how  |

## SPEC-011 — Remote Workers, Leases and Fencing

[Specification](../specs/011-remote-workers-leases-fencing/spec.md) · [Plan](../specs/011-remote-workers-leases-fencing/plan.md) · [Tasks](../specs/011-remote-workers-leases-fencing/tasks.md)

| Task | Status | Prerequisites | Focus |
| --- | --- | --- | --- |
| [T001 — Design the execution API contract](../specs/011-remote-workers-leases-fencing/tasks.md#t001--design-the-execution-api-contract) | open | SPEC-010. | Explain why each operation needs explicit outcomes: refused, conflict, retryable and acknowledged. |
| [T002 — Pull work with backpressure and drain](../specs/011-remote-workers-leases-fencing/tasks.md#t002--pull-work-with-backpressure-and-drain) | open | T001, SPEC-006 T005. | Explain push versus pull, short polling versus long polling, and how pull provides natural backpressure (competing consumers). |
| [T003 — Grant leases on one clock](../specs/011-remote-workers-leases-fencing/tasks.md#t003--grant-leases-on-one-clock) | open | T002. | Explain why leases depend on bounded clock drift, why one authority should decide expiry, and why the worker must still stop *before* its lease ends by its own  |
| [T004 — Fence stale owners](../specs/011-remote-workers-leases-fencing/tasks.md#t004--fence-stale-owners) | open | T003. | Explain why a lease alone cannot prevent this (A cannot know it was paused), and why a fencing token works only where it is checked. |
| [T005 — Make worker operations idempotent across lost replies](../specs/011-remote-workers-leases-fencing/tasks.md#t005--make-worker-operations-idempotent-across-lost-replies) | open | T004. | Explain why the client cannot distinguish "not applied" from "applied, reply lost", and how a stored operation identity and result make retries safe. |
| [T006 — Inject network faults and bound every wait](../specs/011-remote-workers-leases-fencing/tasks.md#t006--inject-network-faults-and-bound-every-wait) | open | T005. | Explain connect, read and overall timeouts, retry budgets, and why a timeout says nothing about whether the server applied the request. |
| [T007 — Check recorded histories against invariants](../specs/011-remote-workers-leases-fencing/tasks.md#t007--check-recorded-histories-against-invariants) | open | T006. | Explain operation histories (invoke, ok, fail, info for unknown outcomes), why "info" operations must be treated as possibly applied, and what Jepsen and Elle c |
| [T008 — Route assignments through worker queues](../specs/011-remote-workers-leases-fencing/tasks.md#t008--route-assignments-through-worker-queues) | open | T002, T004. Do it after T007 so the history checker covers routing. | Explain how Airflow's `queue` attribute and Celery queues route work, why routing is a filter on who may claim, not a separate scheduler, and why a queue withou |

## SPEC-012 — External Effects, Idempotency and the Outbox

[Specification](../specs/012-external-effects-idempotency-outbox/spec.md) · [Plan](../specs/012-external-effects-idempotency-outbox/plan.md) · [Tasks](../specs/012-external-effects-idempotency-outbox/tasks.md)

| Task | Status | Prerequisites | Focus |
| --- | --- | --- | --- |
| [T001 — Build the ledger service and make postings idempotent](../specs/012-external-effects-idempotency-outbox/tasks.md#t001--build-the-ledger-service-and-make-postings-idempotent) | open | SPEC-011. | Explain why the sender alone cannot achieve exactly-once, and why the key, the fingerprint, the result and the posting must commit together. |
| [T002 — Validate fencing tokens at the resource](../specs/012-external-effects-idempotency-outbox/tasks.md#t002--validate-fencing-tokens-at-the-resource) | open | T001, SPEC-011 T004. | Explain why the token must be checked by the system that applies the effect, and why idempotency keys alone do not stop a stale owner with a different request. |
| [T003 — Reproduce the dual-write problem and build an outbox](../specs/012-external-effects-idempotency-outbox/tasks.md#t003--reproduce-the-dual-write-problem-and-build-an-outbox) | open | T001, SPEC-010. | Explain why no ordering of two independent writes is safe, the outbox pattern, why the relay gives at-least-once delivery, and how per-run ordering interacts wi |
| [T004 — Consume idempotently](../specs/012-external-effects-idempotency-outbox/tasks.md#t004--consume-idempotently) | open | T003. | Explain the inbox pattern, and why the dedupe record must commit with the consumer's effect. |
| [T005 — Propagate deadlines, budget retries and break circuits](../specs/012-external-effects-idempotency-outbox/tasks.md#t005--propagate-deadlines-budget-retries-and-break-circuits) | open | T002. | Explain retry amplification, deadline propagation (the remaining time travels with the request), retry budgets (a ratio of retries to requests), the circuit bre |
| [T006 — Orchestrate a saga with compensations](../specs/012-external-effects-idempotency-outbox/tasks.md#t006--orchestrate-a-saga-with-compensations) | open | T002, SPEC-005 T005. | Explain sagas, compensating transactions (semantic undo, not rollback), orchestration versus choreography, and why compensations must be idempotent and retryabl |
| [T007 — Reconcile uncertain effects](../specs/012-external-effects-idempotency-outbox/tasks.md#t007--reconcile-uncertain-effects) | open | T006. | Explain why reconciliation (asking the source of truth) is the final safety net, and why it needs a lookup by idempotency key or business reference. |
| [T008 — Deliver task callbacks and notifications through the outbox](../specs/012-external-effects-idempotency-outbox/tasks.md#t008--deliver-task-callbacks-and-notifications-through-the-outbox) | open | T004, T005. | Explain why a callback is the T003 dual-write problem again, why it must leave the scheduler's critical path, and where Airflow 3 runs callbacks (worker for tas |

## SPEC-013 — Timetables, Scheduling, and Backfill

[Specification](../specs/013-timetables-scheduling-backfill/spec.md) · [Plan](../specs/013-timetables-scheduling-backfill/plan.md) · [Tasks](../specs/013-timetables-scheduling-backfill/tasks.md)

| Task | Status | Prerequisites | Focus |
| --- | --- | --- | --- |
| [T001 — Model deterministic timeline boundaries](../specs/013-timetables-scheduling-backfill/tasks.md#t001--model-deterministic-timeline-boundaries) | open | SPEC-009 prerequisite gate. | Civil time, offset ambiguity, half-open intervals, controlled clocks. |
| [T002 — Create run identity and pin the definition version](../specs/013-timetables-scheduling-backfill/tasks.md#t002--create-run-identity-and-pin-the-definition-version) | open | T001. | Transaction visibility, idempotent creation, effective-dated versions. |
| [T003 — Resume discovery according to the catch-up policy](../specs/013-timetables-scheduling-backfill/tasks.md#t003--resume-discovery-according-to-the-catch-up-policy) | open | T002. | Watermarks, derived progress, reconciliation, measurable liveness. |
| [T004 — Make a historical request replayable](../specs/013-timetables-scheduling-backfill/tasks.md#t004--make-a-historical-request-replayable) | open | T003. | Stable intent identity, read-only previews, version compatibility, lifecycle history. |
| [T005 — Limit backfill work and retain live service](../specs/013-timetables-scheduling-backfill/tasks.md#t005--limit-backfill-work-and-retain-live-service) | open | T004. | Backpressure, contention, bounded work and differentiated capacity. |
| [T006 — Validate effective schedule revisions and restricted cron](../specs/013-timetables-scheduling-backfill/tasks.md#t006--validate-effective-schedule-revisions-and-restricted-cron) | open | T005. | Temporal versioning, compatibility, declarative validation, cron versus calendar semantics. |
| [T007 — Trigger runs from asset updates](../specs/013-timetables-scheduling-backfill/tasks.md#t007--trigger-runs-from-asset-updates) | open | T002. SPEC-012 T003 (outbox) is useful background if you have done it. | Explain why this is the dual-write problem again, the difference between time-based and event-based triggers, coalescing versus one run per event, and how Airfl |
| [T008 — Pause, resume and trigger runs with parameters](../specs/013-timetables-scheduling-backfill/tasks.md#t008--pause-resume-and-trigger-runs-with-parameters) | open | T003 (catch-up policy) and T007 (all automatic run sources exist). SPEC-010 T004 if you expose it through the operator API. | Explain why "read the flag, then act" is a check-then-act race across processes, what a pause point means when several schedulers commit concurrently, and why r |

## SPEC-014 — Task Data Passing and Artifact Storage

[Specification](../specs/014-task-data-artifact-storage/spec.md) · [Plan](../specs/014-task-data-artifact-storage/plan.md) · [Tasks](../specs/014-task-data-artifact-storage/tasks.md)

| Task | Status | Prerequisites | Focus |
| --- | --- | --- | --- |
| [T001 — Pass small outputs between tasks](../specs/014-task-data-artifact-storage/tasks.md#t001--pass-small-outputs-between-tasks) | open | SPEC-011 prerequisite gate. | Explain why Airflow documents XCom for small values only, how a large row is stored out of line by TOAST, and why output size must not affect scheduling cost. |
| [T002 — Type the wiring at the erasure boundary](../specs/014-task-data-artifact-storage/tasks.md#t002--type-the-wiring-at-the-erasure-boundary) | open | T001, SPEC-002 T005. | Explain generics and type erasure (JLS §4.6), why `Class<T>` tokens cannot express `List<String>`, super-type tokens, and what must be checked when values cross |
| [T003 — Define bounded metadata and scoped references](../specs/014-task-data-artifact-storage/tasks.md#t003--define-bounded-metadata-and-scoped-references) | open | T002. | Claim Check, identity and scope, immutability, media and digest semantics. |
| [T004 — Bound streaming transfer and verify integrity](../specs/014-task-data-artifact-storage/tasks.md#t004--bound-streaming-transfer-and-verify-integrity) | open | T003. | Java NIO, byte-oriented verification, interruption, file resource ownership. |
| [T005 — Bind immutable bytes to an authorized output](../specs/014-task-data-artifact-storage/tasks.md#t005--bind-immutable-bytes-to-an-authorized-output) | open | T004. | Unknown outcomes, release/epoch safety, data publication and transaction boundaries. |
| [T006 — Resolve authorized artifact references across workers](../specs/014-task-data-artifact-storage/tasks.md#t006--resolve-authorized-artifact-references-across-workers) | open | T005. | Logical authority versus availability, portable reference semantics, read failure and compatibility. |
| [T007 — Reconcile abandoned storage safely](../specs/014-task-data-artifact-storage/tasks.md#t007--reconcile-abandoned-storage-safely) | open | T006. | Retention invariants, reconciliation, reader/writer protection, restartable maintenance. |
| [T008 — Validate large streaming processing and diagnostics](../specs/014-task-data-artifact-storage/tasks.md#t008--validate-large-streaming-processing-and-diagnostics) | open | T007. | Streaming transformation, workload equivalence, compression trade-offs, reproducible resource measurement. |
| [T009 — Ship and serve task logs from remote workers](../specs/014-task-data-artifact-storage/tasks.md#t009--ship-and-serve-task-logs-from-remote-workers) | open | T006, SPEC-006 T009. | Reusing a publication path for a new artifact kind, offset-based streaming reads, live versus published sources of truth, authorization on diagnostic data. |

## SPEC-015 — Dynamic Task Mapping

[Specification](../specs/015-dynamic-task-mapping/spec.md) · [Plan](../specs/015-dynamic-task-mapping/plan.md) · [Tasks](../specs/015-dynamic-task-mapping/tasks.md)

| Task | Status | Prerequisites | Focus |
| --- | --- | --- | --- |
| [T001 — Freeze run-scoped mapping membership](../specs/015-dynamic-task-mapping/tasks.md#t001--freeze-run-scoped-mapping-membership) | open | SPEC-014 T002 (typed outputs), SPEC-011, SPEC-013 prerequisite gate. | Deterministic identity, immutability, typed descriptor boundaries, input validation. |
| [T002 — Recover staged expansion and publish exact membership](../specs/015-dynamic-task-mapping/tasks.md#t002--recover-staged-expansion-and-publish-exact-membership) | open | T001. | Chunked persistence, authoritative progress, uncertain commit, concurrency-safe publication. |
| [T003 — Admit large mappings under existing limits](../specs/015-dynamic-task-mapping/tasks.md#t003--admit-large-mappings-under-existing-limits) | open | T002. | Backpressure, admission fairness, keyset pagination, bounded runtime overhead. |
| [T004 — Retry mapped items with independent attempt histories](../specs/015-dynamic-task-mapping/tasks.md#t004--retry-mapped-items-with-independent-attempt-histories) | open | T003. | Attempt lineage, stale ownership, idempotent completion, cancellation propagation. |
| [T005 — Evaluate reduction with bounded result access](../specs/015-dynamic-task-mapping/tasks.md#t005--evaluate-reduction-with-bounded-result-access) | open | T004. | Fan-in, derived counts, bounded aggregation, deterministic output. |
| [T006 — Verify mapping across historical runs and traceability](../specs/015-dynamic-task-mapping/tasks.md#t006--verify-mapping-across-historical-runs-and-traceability) | open | T005. | Run isolation, workload observability, diagnostic cardinality, cross-feature validation. |

## SPEC-016 — Deferrable Tasks and Trigger Engine

[Specification](../specs/016-deferrable-tasks-trigger-engine/spec.md) · [Plan](../specs/016-deferrable-tasks-trigger-engine/plan.md) · [Tasks](../specs/016-deferrable-tasks-trigger-engine/tasks.md)

| Task | Status | Prerequisites | Focus |
| --- | --- | --- | --- |
| [T001 — Define durable deferral and capacity relinquishment](../specs/016-deferrable-tasks-trigger-engine/tasks.md#t001--define-durable-deferral-and-capacity-relinquishment) | open | SPEC-011, SPEC-015 prerequisite gate. | Durable intent, resource lifetime, lost acknowledgement, state ownership. |
| [T002 — Recover registrations independently of process lifetime](../specs/016-deferrable-tasks-trigger-engine/tasks.md#t002--recover-registrations-independently-of-process-lifetime) | open | T001. | Reconciliation, retryable lookup, durable liveness, stale observations. |
| [T003 — Arbitrate wake timeout and cancellation](../specs/016-deferrable-tasks-trigger-engine/tasks.md#t003--arbitrate-wake-timeout-and-cancellation) | open | T002. | Event correlation, authority, concurrency interleavings, idempotent replay. |
| [T004 — Readmit resumed mapped work](../specs/016-deferrable-tasks-trigger-engine/tasks.md#t004--readmit-resumed-mapped-work) | open | T003. | Lifecycle lineage, admission versus eligibility, weighted release, independent siblings. |
| [T005 — Bound external observation independently of execution](../specs/016-deferrable-tasks-trigger-engine/tasks.md#t005--bound-external-observation-independently-of-execution) | open | T004. | Explicit resource admission, virtual threads, request timing, fair progress under saturation. |
| [T006 — Validate two trigger sources and operator visibility](../specs/016-deferrable-tasks-trigger-engine/tasks.md#t006--validate-two-trigger-sources-and-operator-visibility) | open | T005. | Typed event correlation, provider failure boundaries, latency decomposition, saturation diagnosis. |

## SPEC-017 — Observability and Capacity Engineering

[Specification](../specs/017-observability-capacity-engineering/spec.md) · [Plan](../specs/017-observability-capacity-engineering/plan.md) · [Tasks](../specs/017-observability-capacity-engineering/tasks.md)

| Task | Status | Prerequisites | Focus |
| --- | --- | --- | --- |
| [T001 — Define SLIs, SLOs and bounded metrics](../specs/017-observability-capacity-engineering/tasks.md#t001--define-slis-slos-and-bounded-metrics) | open | SPEC-012–SPEC-016. | Explain RED versus USE, histograms versus summaries (why percentiles cannot be averaged), cardinality, SLIs, SLOs, error budgets and multi-window burn-rate aler |
| [T002 — Trace one run across every process](../specs/017-observability-capacity-engineering/tasks.md#t002--trace-one-run-across-every-process) | open | T001. | Explain spans, context propagation (W3C `traceparent`), sampling, why a trace must survive a process boundary and an asynchronous hop (outbox, triggerer), and w |
| [T003 — Build a load generator that does not lie](../specs/017-observability-capacity-engineering/tasks.md#t003--build-a-load-generator-that-does-not-lie) | open | T001. | Explain coordinated omission, intended versus actual start time, and HdrHistogram. |
| [T004 — Model the system as queues and find the knee](../specs/017-observability-capacity-engineering/tasks.md#t004--model-the-system-as-queues-and-find-the-knee) | open | T003. | Explain Little's law (L = λW), utilization, why waiting time grows as 1/(1−ρ) in simple queues, and the Universal Scalability Law for adding schedulers (SPEC-00 |
| [T005 — Partition history and retain it cheaply](../specs/017-observability-capacity-engineering/tasks.md#t005--partition-history-and-retain-it-cheaply) | open | T001, SPEC-008 T007. | Explain declarative partitioning, partition pruning, the cost of cross-partition unique constraints, and detaching versus deleting. |
| [T006 — Run the mixed workload with scheduled faults](../specs/017-observability-capacity-engineering/tasks.md#t006--run-the-mixed-workload-with-scheduled-faults) | open | T002, T004, T005, SPEC-011 T007. | Explain why faults must be scheduled and recorded to be reproducible, and what "steady state" means before injecting. |
| [T007 — Write a capacity plan or defend the baseline](../specs/017-observability-capacity-engineering/tasks.md#t007--write-a-capacity-plan-or-defend-the-baseline) | open | T006. | Explain why a change that improves one stage can hurt fairness, correctness or another stage. |

## SPEC-018 — Partitioning, Streaming and Caching Evaluation

[Specification](../specs/018-streaming-caching-partitioning/spec.md) · [Plan](../specs/018-streaming-caching-partitioning/plan.md) · [Tasks](../specs/018-streaming-caching-partitioning/tasks.md)

| Task | Status | Prerequisites | Focus |
| --- | --- | --- | --- |
| [T001 — Qualify an evidence-backed requirement](../specs/018-streaming-caching-partitioning/tasks.md#t001--qualify-an-evidence-backed-requirement) | open | SPEC-017 prerequisite gate. | Outcome definitions, measurement design, requirement falsifiability, cost of change. |
| [T002 — Model lifecycle streaming and non-atomic delivery](../specs/018-streaming-caching-partitioning/tasks.md#t002--model-lifecycle-streaming-and-non-atomic-delivery) | open | T001. | Partitions, order scope, consumer groups, offsets, reassignment, relaying the SPEC-012 outbox to a broker, backpressure and poison events. |
| [T003 — Model bounded dashboard caching and fallback](../specs/018-streaming-caching-partitioning/tasks.md#t003--model-bounded-dashboard-caching-and-fallback) | open | T001. | Cache-aside, TTL and eviction, atomic update scope, invalidation, stampede and degraded fallback. |
| [T004 — Compare operation failure and rollback costs](../specs/018-streaming-caching-partitioning/tasks.md#t004--compare-operation-failure-and-rollback-costs) | open | T002, T003. | Failure modeling, compatibility, independent consumer recovery, progressive engineering decisions. |
| [T005 — Record a defer retain or propose-adoption recommendation](../specs/018-streaming-caching-partitioning/tasks.md#t005--record-a-defer-retain-or-propose-adoption-recommendation) | open | T004. | Evidence-based ADRs, compatibility constraints, operational trade-offs and decision maintenance. |
| [T006 — Prototype partitioned scheduler ownership](../specs/018-streaming-caching-partitioning/tasks.md#t006--prototype-partitioned-scheduler-ownership) | open | T001, SPEC-009 T007. | Explain hash and range partitioning, consistent hashing, rebalancing, shard leases with fencing (Temporal `RangeID`), and why global limits (pools) become cross |

## SPEC-019 — Delivery Engineering (cross-cutting track)

[Specification](../specs/019-delivery-engineering/spec.md) · [Plan](../specs/019-delivery-engineering/plan.md) · [Tasks](../specs/019-delivery-engineering/tasks.md)

| Task | Status | Prerequisites | Focus |
| --- | --- | --- | --- |
| [T001 — Build a CI pipeline](../specs/019-delivery-engineering/tasks.md#t001--build-a-ci-pipeline) | open | None. | Explain what CI guarantees (a clean, reproducible build per change) and what it does not. |
| [T002 — Add quality gates](../specs/019-delivery-engineering/tasks.md#t002--add-quality-gates) | open | T001. | Explain what formatters, linters and bug-pattern analyzers (Error Prone, SpotBugs) each catch. |
| [T003 — Review other people's code and ship small pull requests](../specs/019-delivery-engineering/tasks.md#t003--review-other-peoples-code-and-ship-small-pull-requests) | open | None. | Explain what good review looks for (correctness first, then design, tests, readability), how to phrase findings kindly and specifically, and why small pull requ |
| [T004 — Build container images for the JVM services](../specs/019-delivery-engineering/tasks.md#t004--build-container-images-for-the-jvm-services) | open | T001. | Explain container memory limits and cgroups, how the JVM detects them, heap versus non-heap memory (metaspace, thread stacks, direct buffers, code cache), and ` |
| [T005 — Run the whole system locally](../specs/019-delivery-engineering/tasks.md#t005--run-the-whole-system-locally) | open | T004. | Explain `depends_on` with health conditions, why services must still retry on startup, and readiness versus liveness. |
| [T006 — Deploy with rolling upgrades and zero-downtime migrations](../specs/019-delivery-engineering/tasks.md#t006--deploy-with-rolling-upgrades-and-zero-downtime-migrations) | open | T005, SPEC-008 T003 (migrations), SPEC-011 T002 (worker drain). | Explain rolling, blue-green and canary deployments, and the expand/contract pattern (add new, dual-write or backfill, switch readers, remove old) for schemas an |
| [T007 — Release, deliver and roll back](../specs/019-delivery-engineering/tasks.md#t007--release-deliver-and-roll-back) | open | T006. | Explain semantic versioning, immutable image tags, image provenance and SBOMs, and why rollback is harder after a contract migration step. |

## SPEC-020 — Security Fundamentals (cross-cutting track)

[Specification](../specs/020-security-fundamentals/spec.md) · [Plan](../specs/020-security-fundamentals/plan.md) · [Tasks](../specs/020-security-fundamentals/tasks.md)

| Task | Status | Prerequisites | Focus |
| --- | --- | --- | --- |
| [T001 — Keep secrets out of the repository](../specs/020-security-fundamentals/tasks.md#t001--keep-secrets-out-of-the-repository) | open | SPEC-019 T001 (for the CI scan). | Explain why deleting a secret does not remove it from history, what rotation means, the difference between configuration and secrets, and the least-privilege ro |
| [T002 — Stop injection at every boundary](../specs/020-security-fundamentals/tasks.md#t002--stop-injection-at-every-boundary) | open | SPEC-008 T003. | Explain how prepared statements separate code from data, why identifiers need allow-lists, and why validation belongs at the boundary while parameterization bel |
| [T003 — Authenticate operators and enforce object-level authorization](../specs/020-security-fundamentals/tasks.md#t003--authenticate-operators-and-enforce-object-level-authorization) | open | T002, SPEC-010 T004. | Explain authentication versus authorization, password hashing (bcrypt or Argon2, salts, work factors), sessions versus bearer tokens, JWT pitfalls (algorithm co |
| [T004 — Give workers scoped, short-lived credentials](../specs/020-security-fundamentals/tasks.md#t004--give-workers-scoped-short-lived-credentials) | open | T003, SPEC-011 T001. | Explain scoped tokens (subject, audience, expiry, assignment claims), signature verification, key rotation with key IDs, and how Airflow 3 issues a short-lived  |
| [T005 — Refuse unsafe deserialization and server-side request forgery](../specs/020-security-fundamentals/tasks.md#t005--refuse-unsafe-deserialization-and-server-side-request-forgery) | open | SPEC-008 T003. | Explain why Java deserialization of untrusted data is dangerous (gadget chains), what serialization filters (JEP 290, JEP 415) provide, and how SSRF abuses a se |
| [T006 — Scan dependencies and produce an SBOM](../specs/020-security-fundamentals/tasks.md#t006--scan-dependencies-and-produce-an-sbom) | open | SPEC-019 T001. | Explain transitive dependencies, CVE databases, false positives, and what an SBOM (CycloneDX) is for. |
| [T007 — Threat-model FlowEngine and review it against OWASP](../specs/020-security-fundamentals/tasks.md#t007--threat-model-flowengine-and-review-it-against-owasp) | open | T001–T005, T008. | Explain trust boundaries, data-flow diagrams and STRIDE (spoofing, tampering, repudiation, information disclosure, denial of service, elevation of privilege). |
| [T008 — Store connections and variables behind a secrets backend](../specs/020-security-fundamentals/tasks.md#t008--store-connections-and-variables-behind-a-secrets-backend) | open | T001, T004. SPEC-006 T009 for log masking. | Explain envelope encryption (data key encrypted by a key encryption key), why Airflow's Fernet key needs rotation support, how a secrets backend lookup order wo |

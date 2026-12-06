# Tasks — Execution Isolation and Process Supervision

**Feature** `SPEC-006`

**Input** [Requirements](spec.md), [plan](plan.md), [research](research.md),
[execution contract](contracts/executor.md), [benchmark plan](benchmark-plan.md),
[concurrency learning guide](learning-guide.md), [quickstart](quickstart.md).
In-process strategies live in `flow-core` or a module you justify. The
subprocess supervisor may need a small task-runner entry point (a `main` class
started in the child), in a module created at activation. Each task follows the
[engineering loop](../../docs/learning/ENGINEERING_LOOP.md).

## Phase 1 — Setup

Re-run your SPEC-005 T004 interrupt-ignoring scenario and keep it as the motivating failing case.

## Phase 2 — In-process strategies (US2)

### T001 — Adopt a standard bounded platform pool

- [ ] T001 [US2] Replace or wrap the execution path with a JDK platform pool under the SPEC-004 contract.
  - **Dependencies** SPEC-005.
  - **Reproduce** Configure `Executors.newFixedThreadPool` and show its unbounded
    `LinkedBlockingQueue` hiding overload. This was SPEC-001 T005's failure, but in the JDK.
  - **Understand** Explain `ThreadPoolExecutor` core/max sizes, queue choice and
    rejection policy, and how they map to your SPEC-001 contract (SPEC-001 T014).
  - **Design** Choose a configuration that preserves explicit refusal.
  - **Build** The platform strategy.
  - **Prove** Full backlog, immediate refusal, an exception followed by worker reuse, delayed exit, close, reject and drain.
  - **Evaluate** List the contract differences from SPEC-001's pool.
  - **Read** [ThreadPoolExecutor](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/concurrent/ThreadPoolExecutor.html).
  - **Done when** Scenarios pass and differences are documented.

### T002 — Use virtual threads with explicit resource admission

- [ ] T002 [US2] Run I/O tasks on virtual threads without exceeding downstream limits.
  - **Dependencies** T001.
  - **Reproduce** (a) 10,000 virtual-thread tasks against a 10-permit fake connection
    pool with no admission. Record wait times and timeouts. (b) Pin a virtual thread
    by blocking inside a native frame or a class initializer, and observe the
    `jdk.VirtualThreadPinned` JFR event. (c) Note that JEP 491 removed pinning for
    `synchronized`, and verify it on Java 25.
  - **Understand** Explain carriers, mounting and unmounting, the default
    scheduler (a ForkJoinPool), and why a virtual thread is a unit of waiting, not of CPU or connections.
  - **Design** Choose where admission happens (`Semaphore`, the resource's own pool,
    or the scheduler) and how cancellation releases a permit exactly once.
  - **Build** The virtual-thread strategy with explicit limits (FR-004).
  - **Prove** Flood at full quota, cancellation while waiting and while holding a permit, and repeated recovery.
  - **Evaluate** Compare memory per blocked task for platform and virtual threads, using SPEC-003 methods.
  - **Read** [JEP 444](https://openjdk.org/jeps/444), [JEP 491](https://openjdk.org/jeps/491),
    [Virtual threads guide](https://docs.oracle.com/en/java/javase/25/core/virtual-threads.html).
  - **Done when** Limits hold under floods and the pinning observations are reviewed.

### T003 — Isolate CPU-bound work on ForkJoin

- [ ] T003 [US2] Run CPU tasks with bounded, isolated parallelism.
  - **Dependencies** T002.
  - **Reproduce** Run CPU checksum tasks on the I/O strategy or the common pool, and measure I/O task latency degradation.
  - **Understand** Explain work stealing, deque-per-worker, why `ForkJoinPool.commonPool()`
    is shared JVM-wide (including parallel streams), and granularity trade-offs.
  - **Design** Choose a dedicated pool size and decomposition threshold.
  - **Build** The CPU strategy (FR-005).
  - **Prove** Many small items versus few large ones, failures, cancellations and accounting.
  - **Evaluate** Record the latency isolation you achieved, and the granularity sweet spot.
  - **Read** [ForkJoinPool](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/concurrent/ForkJoinPool.html),
    Doug Lea, [A Java Fork/Join Framework](https://gee.cs.oswego.edu/dl/papers/fj.pdf).
  - **Done when** Isolation and granularity evidence is reviewed.

### T004 — Scope execution context and stop leakage

- [ ] T004 [US2] Prevent context and interrupt leakage across tasks.
  - **Dependencies** T003.
  - **Reproduce** Set a `ThreadLocal` (for example the current run ID) in one task on a pooled thread and read it in the next unrelated task.
  - **Understand** Explain why `ThreadLocal` is risky with pooling and costly
    with millions of virtual threads, and how `ScopedValue` (JEP 506, final in Java 25) bounds lifetime by a scope.
  - **Design** Decide what context a task sees and how it is bound and cleared.
  - **Build** Context scoping in every in-process strategy (FR-006).
  - **Prove** Overlapping runs, reused workers, an interrupted body followed by unrelated work, and a callback before the submit result.
  - **Evaluate** Compare `ScopedValue` with explicit parameter passing for readability and safety.
  - **Read** [JEP 506](https://openjdk.org/jeps/506), [ScopedValue](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/lang/ScopedValue.html).
  - **Done when** Leakage tests pass in all strategies.

## Phase 3 — Process supervision (US1)

### T005 — Supervise tasks in child processes

- [ ] T005 [US1] Build a subprocess strategy with heartbeats and graceful-then-forced termination.
  - **Dependencies** T001. It can run in parallel with T002–T004.
  - **Reproduce** (a) The interrupt-ignoring task from SPEC-005, now unstoppable
    in-process. (b) A child that writes 1 MiB to stdout while the parent calls
    `waitFor()` before reading: a deadlock. (c) A child that spawns a grandchild,
    where `destroy()` leaves the grandchild running.
  - **Understand** Explain pipes and their kernel buffers, why output must be
    drained concurrently or redirected, SIGTERM versus SIGKILL (`destroy` versus
    `destroyForcibly`), `ProcessHandle.descendants()`, exit codes such as 137 = 128 + 9,
    and how a child can detect that its supervisor died (stdin EOF, parent PID polling).
  - **Design** Choose the heartbeat channel (stdout lines, stdin, or a local
    socket), the outcome report format, the grace period, and output limits. Compare with Airflow's supervisor.
  - **Build** The subprocess strategy (FR-002, FR-003, INV-002, INV-004).
  - **Prove** Normal exit, non-zero exit, spawn failure, a missing heartbeat, timeout
    with a cooperative child, timeout with an uncooperative child and grandchild, large
    output, and the supervisor dying with a child still running.
  - **Evaluate** Measure JVM startup per attempt, then with an AOT cache
    (`-XX:AOTCacheOutput` / `-XX:AOTCache`, JEPs 483 and 514/515). Record when the subprocess cost is acceptable.
  - **Read** [ProcessBuilder](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/lang/ProcessBuilder.html),
    [ProcessHandle](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/lang/ProcessHandle.html),
    [Airflow supervisor](https://github.com/apache/airflow/blob/619a787ac81e8b7c8a9102fc78e3f0b00625d04e/task-sdk/src/airflow/sdk/execution_time/supervisor.py#L1660),
    [JEP 483](https://openjdk.org/jeps/483), [JEP 515](https://openjdk.org/jeps/515), *The Linux Programming Interface* ch. 20–26 and 44 (signals, processes, pipes).
  - **Done when** All failure cases pass and startup measurements are reviewed.

## Phase 4 — Port and evidence (US3, US4)

### T006 — Extract the execution port and run one conformance suite

- [ ] T006 [US3] Put all strategies behind one port and prove identical scheduler-visible behavior.
  - **Dependencies** T004, T005.
  - **Reproduce** Run the SPEC-004/005 scenarios against the subprocess strategy
    without a port. List each place the scheduler had to know which strategy it was using.
  - **Understand** Explain Ports and Adapters and Dependency Inversion. Explain why
    the port is justified *now* (two real environments) and was not in SPEC-004.
  - **Design** Define the port around the [execution contract](contracts/executor.md).
    Keep strategy-specific resource accounting inside the adapters.
  - **Build** The port and a conformance test suite run against every adapter (FR-001, INV-001, INV-003).
  - **Prove** Temporary and permanent refusal, early result, duplicate and late report,
    adapter shutdown while a body is alive, across all strategies.
  - **Evaluate** Record what the port hides and what it cannot hide (startup latency, exit evidence quality).
  - **Read** Alistair Cockburn, [Hexagonal architecture](https://alistair.cockburn.us/hexagonal-architecture/).
  - **Done when** The conformance suite passes for all strategies.

### T007 — Measure strategies and choose defaults

- [ ] T007 [US4] Compare strategies under equivalent constraints.
  - **Dependencies** T006, SPEC-003 T002.
  - **Reproduce** Run a naive comparison with a different queue bound per strategy, and show it measures the bound, not the strategy.
  - **Understand** Explain workload equivalence, offered load versus throughput, and queue time versus service time.
  - **Design** Define the workloads and constraints in [benchmark-plan.md](benchmark-plan.md).
  - **Build** The benchmark harness.
  - **Prove** Output equivalence before timing. Unsaturated and saturated runs, repeated samples, and failures.
  - **Evaluate** Recommend a default per workload type, with revisit conditions (FR-007).
  - **Read** [SPEC-003](../003-jvm-runtime-laboratory/spec.md) T002 report.
  - **Done when** The report and recommendation are reviewed.

### T008 — Structured Concurrency preview laboratory

- [ ] T008 [LAB] Compare `StructuredTaskScope` with explicit task lifetimes in an isolated preview build.
  - **Dependencies** T004.
  - **Reproduce** Fan out three subtasks with `ExecutorService` and let one fail. Show the others keep running and leak.
  - **Understand** Explain structured concurrency's lifetime rule and how JEP 505 (fifth preview) changed the API to static factories.
  - **Design** Choose the joiner policy (fail on first failure versus collect all) and what the scope's owner observes on cancellation.
  - **Build** An isolated lab compiled with `--enable-preview`, outside the production reactor (FR-009).
  - **Prove** A bounded test shows the leaked subtask with `ExecutorService` and its absence with `StructuredTaskScope` (SC-006).
  - **Evaluate** Decide whether any production code would benefit once the API is final.
  - **Read** [JEP 505](https://openjdk.org/jeps/505).
  - **Done when** The lab and evaluation are reviewed.

### T009 — Capture per-attempt task logs

- [ ] T009 [US1] Capture each supervised attempt's output into a bounded, attempt-scoped log that survives a hard kill.
  - **Dependencies** T005.
  - **Reproduce** (a) Collect child output into an unbounded `StringBuilder` and
    run a child that prints in a tight loop: watch the heap grow. (b) Buffer the
    log in the parent and write it only on exit, then `kill -9` the child and show
    its last lines are gone. (c) Write two attempts of the same task to one file
    and show you cannot tell them apart.
  - **Understand** Explain why the drain thread from T005 is the natural place to
    write the log, what is lost when the parent itself crashes, and why a reader
    needs an offset rather than "the whole file". Explain how Airflow writes task
    logs per try (`attempt=N.log`) and serves them while the task runs.
  - **Design** Choose the log location and naming per attempt, the size limit and
    truncation policy (head, tail or both), how stdout and stderr are interleaved
    or kept apart, and how a reader follows a growing log.
  - **Build** Per-attempt log capture and a follow-from-offset reader (FR-008).
  - **Prove** All three reproductions fail against the fixed version, including a
    kill after a final line and a reader following a live log (SC-005).
  - **Evaluate** Compare writing every line with `force()` against relying on the
    page cache, using the SPEC-007 results once you have them. SPEC-014 T009
    ships these logs off the worker.
  - **Read** [Airflow logging for tasks](https://airflow.apache.org/docs/apache-airflow/stable/administration-and-deployment/logging-monitoring/logging-tasks.html),
    [ProcessBuilder.Redirect](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/lang/ProcessBuilder.Redirect.html).
  - **Done when** Reproductions, fix and evaluation are reviewed.

## Dependencies & Execution Order

```text
T001 → T002 → T003 → T004 ─┐
  └──────→ T005 ───────────┴→ T006 → T007
                     T004 → T008
                     T005 → T009
```

| Success criterion | Tasks |
| --- | --- |
| SC-001 | T005 |
| SC-002 | T006 |
| SC-003 | T002, T003, T004 |
| SC-004 | T007 |
| SC-005 | T009 |
| SC-006 | T008 |

## Traceability

FR-008 is covered by T009 and FR-009 by T008. NFR-001 governs T008 (preview isolation) and the production build. NFR-002 governs T002, T005 and T007.

# Tasks — Local Workflow Execution Engine

**Feature** `SPEC-004`

**Input** [Requirements](spec.md), [plan](plan.md), [research](research.md),
[data model](data-model.md), [dispatch contract](contracts/dispatch.md),
[quickstart](quickstart.md). Production code goes in
`flow-core/src/main/java/io/flowengine/core/` and tests in
`flow-core/src/test/java/io/flowengine/core/`. Each task follows the
[engineering loop](../../docs/learning/ENGINEERING_LOOP.md).

**Track tasks activated with this feature** ([ADR 0010](../../docs/adr/0010-cross-cutting-tracks.md)): SPEC-019 T003 (code review practice) starts here and recurs once per feature.

## Phase 1 — Setup

Confirm SPEC-001 and SPEC-002 deliverables match this spec's assumptions. Read
the Airflow scheduler trace in the [research report](../../docs/research/AIRFLOW_ARCHITECTURE.md).

## Phase 2 — User Story 1 (P1)

### T001 — Create isolated runs pinned to accepted versions

- [ ] T001 [US1] Create run-scoped state pinned to a definition version.
  - **Dependencies** SPEC-001, SPEC-002.
  - **Reproduce** Key task state by task ID only, start two runs of one
    definition, and watch one run's completion advance the other.
  - **Understand** Explain the identity dimensions: workflow, version, run, task
    instance, attempt. Explain why a run holds a reference to an immutable snapshot rather than a copy.
  - **Design** Decide who issues run identity and where run state lives.
  - **Build** Isolated runs within a run-admission limit (FR-001, INV-001).
  - **Prove** Two overlapping runs with equal task IDs and different versions, admission denial, invalid input.
  - **Evaluate** Note the memory held per active run, using SPEC-003 methods if useful.
  - **Read** [JLS §17.5](https://docs.oracle.com/javase/specs/jls/se25/html/jls-17.html#jls-17.5).
  - **Done when** Isolation tests pass and review is requested.

### T002 — Evaluate readiness: level-triggered versus edge-triggered

- [ ] T002 [US1] Compute ready, waiting and impossible task states with attributable reasons.
  - **Dependencies** T001.
  - **Reproduce** Implement an edge-triggered callback ("on parent completion,
    check children") and drive two parents of a join to completion concurrently
    with a barrier. Capture the double scheduling, or explain the interleaving that
    produces it if your design happens to hide it.
  - **Understand** Contrast edge-triggered (react to each event) and level-triggered
    (recompute from current state) designs. Explain why Airflow's scheduler and
    Kubernetes controllers are level-triggered, and why Airflow 3 removed the mini-scheduler.
  - **Design** Choose: full scan per pass, a ready set, per-task remaining-parent
    counters, or a hybrid with events as wake-up hints. Record what must be
    recomputable from authoritative state, because SPEC-008 will need it after a restart.
  - **Build** Three-way eligibility under all-upstream-success (FR-002, FR-005, INV-002).
  - **Prove** Diamond, independent branches, failed upstream, several ready roots,
    a half-complete join, and a repeated readiness query with no mutation.
  - **Evaluate** Compare the cost per completion for scan and counter designs on
    SPEC-002's wide graph.
  - **Read** [Airflow `DagRun.update_state`](https://github.com/apache/airflow/blob/619a787ac81e8b7c8a9102fc78e3f0b00625d04e/airflow-core/src/airflow/models/dagrun.py#L1279),
    [Kubernetes controllers](https://kubernetes.io/docs/concepts/architecture/controller/).
  - **Done when** Fixture outcomes, the chosen trigger model and its rationale are reviewed.

## Phase 3 — User Story 2 (P2)

### T003 — Make the coordinator deterministically testable

- [ ] T003 [US2] Run the scheduler under a simulated clock and a seeded, step-by-step executor.
  - **Dependencies** T002.
  - **Reproduce** Write the scheduler test with `Thread.sleep` to order events.
    Run it 1,000 times (for example with JUnit `@RepeatedTest`) and record the
    failure rate and how hard each failure is to diagnose.
  - **Understand** Explain how FoundationDB-style simulation works: one thread,
    a virtual clock, every source of nondeterminism (time, scheduling order,
    randomness) supplied by the harness from one seed.
  - **Design** Identify every place the core reads time or hands work to a thread.
    Decide the smallest seams that let a test supply both (FR-008). Be careful
    not to invent an abstraction the production path does not need (Principle XI).
  - **Build** The seams in production code, plus a test harness that executes
    queued work in a seed-determined order and advances virtual time.
  - **Prove** The same seed gives an identical trace. Reverting the T002 fix lets
    some seed in a sweep of N seeds find the double scheduling. Record N.
  - **Evaluate** Note what simulation cannot find: real JMM reorderings within a
    single step, and executor implementation bugs. Those still need SPEC-001-style tests.
  - **Read** [FoundationDB testing](https://apple.github.io/foundationdb/testing.html),
    Will Wilson, "Testing Distributed Systems w/ Deterministic Simulation" (Strange Loop 2014),
    TigerBeetle's VOPR simulator ([repository](https://github.com/tigerbeetle/tigerbeetle)).
  - **Done when** Seeded traces, the seed sweep and the limits are reviewed.

## Phase 4 — User Story 3 (P3)

### T004 — Establish bounded dispatch and explicit refusal

- [ ] T004 [US3] Admit within limits and make refusal observable.
  - **Dependencies** T003.
  - **Reproduce** Submit ready tasks to an executor with an unbounded queue,
    and show that the scheduler loses any notion of overload. Then make refusal
    an exception that marks the task failed, and show a healthy task "failing".
  - **Understand** Explain why eligibility, admission and executor acceptance are
    three facts, and where acceptance becomes authoritative.
  - **Design** Decide how a temporarily refused task returns to consideration
    without busy-waiting or a second backlog.
  - **Build** Bounded dispatch with explicit refusal (FR-003, FR-004, INV-002, [dispatch contract](contracts/dispatch.md)).
  - **Prove** Hold workers, fill the budget, race submissions, release a body, and inject a permanent pre-start refusal.
  - **Evaluate** Compare the SPEC-001 pool and a JDK `ThreadPoolExecutor` as the
    production executor under this contract. Record any contract gap.
  - **Read** [ThreadPoolExecutor](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/concurrent/ThreadPoolExecutor.html).
  - **Done when** Refusal, progress and capacity scenarios pass in both real-thread and simulation tests.

### T005 — Account for fast and duplicate outcome observations

- [ ] T005 [US3] Apply at most one outcome and one release per attempt.
  - **Dependencies** T004.
  - **Reproduce** Let the executor complete a task before `submit` returns to
    the scheduler, and find the window where the outcome has no owner.
  - **Understand** Explain the publication and ownership problem, and why a
    `CompletableFuture` callback may run on the completing thread or the registering thread.
  - **Design** Decide which single operation applies final evidence.
  - **Build** Idempotent outcome application (FR-004, INV-003).
  - **Prove** Acceptance and report crossover, simultaneous final parents, repeated
    reports, and a forged report from another run. Run the simulation over many seeds.
  - **Evaluate** Explain why the proof does not depend on callback thread or ordering.
  - **Read** [CompletableFuture](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/concurrent/CompletableFuture.html), [JLS §17.4](https://docs.oracle.com/javase/specs/jls/se25/html/jls-17.html#jls-17.4).
  - **Done when** Controlled interleavings and a publication argument are reviewed.

### T006 — Prioritize without starving

- [ ] T006 [US3] Admit by priority with a bounded-starvation guarantee.
  - **Dependencies** T005.
  - **Reproduce** Use strict priority order. Under a continuous flood of
    high-priority short tasks, show a low-priority task waiting indefinitely in simulation.
  - **Understand** Explain strict priority, aging, weighted fair queueing and
    deficit round robin. Read Airflow's `_select_task_instances_to_queue` loop and
    explain the starvation it prevents (a saturated pool blocking lower-priority
    tasks of other pools) and the one it does not (a heavy task behind a stream of light ones).
  - **Design** Choose a policy and state its guarantee in the form FR-009 asks for.
  - **Build** Priority admission with the guard (FR-009, INV-005).
  - **Prove** Simulated flood with a measured maximum wait, plus a test that fails if the guard is removed.
  - **Evaluate** Record the throughput or latency cost of fairness for high-priority work.
  - **Read** [Airflow priority weights](https://airflow.apache.org/docs/apache-airflow/stable/administration-and-deployment/priority-weight.html),
    [Airflow scheduler source](https://github.com/apache/airflow/blob/619a787ac81e8b7c8a9102fc78e3f0b00625d04e/airflow-core/src/airflow/jobs/scheduler_job_runner.py),
    Shreedhar & Varghese, "Efficient Fair Queuing using Deficit Round Robin" (SIGCOMM 1995).
  - **Done when** The policy, guarantee and evidence are reviewed.

## Phase 5 — User Story 4 (P4)

### T007 — Publish bounded diagnostics and explicit run outcomes

- [ ] T007 [US4] Aggregate run outcomes and expose bounded observations.
  - **Dependencies** T005.
  - **Reproduce** Make a diagnostic listener synchronous and slow, and watch the scheduler throughput drop to the listener's speed.
  - **Understand** Explain why observers must not be authorities, and the
    trade-offs of dropping, sampling or blocking when an observer falls behind.
  - **Design** Choose the observation model and its bounded retention policy.
  - **Build** Stable run outcomes after all tasks settle, and bounded diagnostics (FR-005, FR-007, INV-004).
  - **Prove** A failed parent, a successful independent branch, a blocked downstream, and a slow or interrupted observer.
  - **Evaluate** Record what is lost when observations are dropped.
  - **Read** *Design Patterns* on Observer, [JFR events API](https://docs.oracle.com/en/java/javase/25/docs/api/jdk.jfr/jdk/jfr/Event.html) as an alternative channel.
  - **Done when** Aggregation and isolation-from-observer tests pass and review is requested.

### T008 — Close and drain the local runtime

- [ ] T008 [US4] Close admission and drain accepted runs.
  - **Dependencies** T007.
  - **Reproduce** Close the executor while accepted runs still have unready tasks, and watch them strand.
  - **Understand** Explain why internal admission must continue for accepted runs while external run admission stops.
  - **Design** Define closure, drain and termination observations.
  - **Build** Graceful closure (FR-006, INV-004).
  - **Prove** Close and run-admission races in both orders, a held body past the observation budget, and no leftover workers.
  - **Evaluate** Write the restart thought experiment: which facts would SPEC-007 and SPEC-008 need to resume these runs after `kill -9`?
  - **Read** [ExecutorService](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/concurrent/ExecutorService.html).
  - **Done when** Drain tests pass and the thought experiment is recorded.

## Dependencies & Execution Order

```text
T001 → T002 → T003 → T004 → T005 → T006
                              └──→ T007 → T008
```

| Success criterion | Tasks |
| --- | --- |
| SC-001 | T001, T002 |
| SC-002 | T003 |
| SC-003 | T004, T005, T006 |
| SC-004 | T007, T008 |

## Implementation Strategy

NFR-001 applies to every race test in T003–T008: each needs a barrier-controlled or simulated version. NFR-002 is checked at every review.

Build the simulation seams in T003 before the concurrency-heavy tasks. Every
later race in T004–T008 should have both a real-thread test and a seeded simulation test.

# Tasks — Task Lifecycle and Failure Handling

**Feature** `SPEC-005`

**Input** [Requirements](spec.md), [plan](plan.md), [research](research.md),
[lifecycle contract](contracts/lifecycle.md), [trigger rules](contracts/trigger-rules.md),
[failure scenarios](failure-scenarios.md), [quickstart](quickstart.md).
Code in `flow-core`. Each task follows the
[engineering loop](../../docs/learning/ENGINEERING_LOOP.md). Use the SPEC-004
simulation harness for every time-dependent scenario.

## Phase 1 — Setup

Confirm SPEC-004's attempt identity, simulation seams and drain contract match this spec.

## Phase 2 — User Story 1 (P1)

### T001 — Make the lifecycle an explicit state machine with immutable history

- [ ] T001 [US1] Define legal transitions and retained attempt history.
  - **Dependencies** SPEC-004.
  - **Reproduce** Model lifecycle with independent boolean flags. Enumerate the
    reachable combinations and find at least two that are meaningless, for
    example cancelled and succeeded at once.
  - **Understand** Explain why a task instance's logical state and each attempt's
    outcome are different state machines. Explain what "legal predecessor" and "authority" mean for a transition.
  - **Design** Choose between an enum with a transition table, the State pattern
    (one class per state), and a sealed hierarchy with pattern matching. Draw the
    diagram. Compare your state set with Airflow's `TaskInstanceState` and justify each difference.
  - **Build** Legal transitions, one result per attempt, retained history (FR-001, INV-001).
  - **Prove** Success, failure, illegal transition, repeated completion, mismatched
    attempt identity, and reading old history after a new attempt appears. Test the transition table exhaustively.
  - **Evaluate** Note which design makes adding `DEFERRED` (SPEC-016) easiest.
  - **Read** *Design Patterns* on State, [Airflow task instance states](https://airflow.apache.org/docs/apache-airflow/stable/core-concepts/tasks.html#task-instances).
  - **Done when** The diagram, table, tests and comparison are reviewed.

### T002 — Retry with exponential backoff, jitter and a budget

- [ ] T002 [US1] Bound retries and space them safely.
  - **Dependencies** T001.
  - **Reproduce** In simulation, fail 100 tasks at once against a fake dependency
    that recovers only when fewer than N requests arrive per virtual second. Run
    with immediate retry, fixed delay and exponential backoff without jitter.
    Plot request rate over virtual time and find the synchronized waves.
  - **Understand** Explain why jitter breaks synchronization. Compare "full jitter"
    with "equal jitter" from Brooker's analysis. Explain why the next attempt must
    wait for the prior body's exit locally.
  - **Design** Choose the policy parameters, the retryable/permanent classification,
    and whether a run-wide retry budget is needed.
  - **Build** Bounded retries with capped exponential backoff and jitter (FR-002).
  - **Prove** Transient versus permanent failure, limit one and more, retry time
    before or after deadline, late body exit, an old failure replayed after the retry
    starts, and a seed-stable jitter sequence in simulation.
  - **Evaluate** Compare completion time and peak load on the fake dependency for each policy.
  - **Read** Marc Brooker, [Timeouts, retries, and backoff with jitter](https://aws.amazon.com/builders-library/timeouts-retries-and-backoff-with-jitter/),
    Google SRE book, [Handling Overload](https://sre.google/sre-book/handling-overload/).
  - **Done when** The plots, policy and tests are reviewed.

## Phase 3 — User Story 2 (P2)

### T003 — Decide timeouts against competing completions

- [ ] T003 [US2] Arbitrate deadline expiry against completion with one stable outcome.
  - **Dependencies** T002.
  - **Reproduce** Use `System.currentTimeMillis()` for deadlines and shift the
    wall clock (or simulate an NTP step) mid-attempt. Observe premature or missed expiry.
  - **Understand** Explain monotonic versus wall-clock time (`System.nanoTime`, `Clock`, `InstantSource`),
    and why the deadline starts at body start, not at readiness.
  - **Design** Define the cutoff point and what "at the deadline" means.
  - **Build** One stable terminal result, separate from interruption and exit evidence (FR-003, FR-005).
  - **Prove** Completion just before, at and after the deadline, a delayed deadline
    notification, a wall-clock shift, a late success, and a body that outlives its outcome.
  - **Evaluate** Explain what a timeout tells an operator about the external world. It tells them nothing certain.
  - **Read** [InstantSource](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/time/InstantSource.html), [System.nanoTime](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/lang/System.html#nanoTime()).
  - **Done when** Both race orders are demonstrated and the cutoff is documented.

### T004 — Cancel at task and run boundaries

- [ ] T004 [US2] Cancel waiting, admitted, retry-waiting and running work.
  - **Dependencies** T003.
  - **Reproduce** Cancel a run while one task is in its retry wait. Show the retry starting after cancellation with a naive design.
  - **Understand** Explain the linearization point of cancellation, and why a cooperative interrupt is a request, not an outcome.
  - **Design** Define run-scoped and task-scoped cancellation boundaries.
  - **Build** Cancellation without future starts or retries, and without double release (FR-004, FR-005, INV-002, INV-003).
  - **Prove** Pre-start versus cancel, completion versus cancel, retry wait versus run
    cancel, and an interrupt-ignoring body that keeps its slot until exit.
  - **Evaluate** Record how long uncooperative bodies held capacity. SPEC-006 adds hard termination.
  - **Read** *Java Concurrency in Practice* ch. 7.
  - **Done when** Race evidence in both orders is reviewed.

## Phase 4 — User Story 3 (P3)

### T005 — Add branching and trigger rules

- [ ] T005 [US3] Distinguish skip, failure and upstream failure in trigger evaluation.
  - **Dependencies** T004.
  - **Reproduce** Skip one branch and observe a default join that either waits forever or runs incorrectly.
  - **Understand** Read Airflow's trigger-rule dependency and explain how
    `all_success`, `all_done`, `one_success`, `one_failed` and
    `none_failed_min_one_success` treat skipped and failed upstreams.
  - **Design** Choose the supported rules and how a branch selects its successors.
    Evaluate whether the Specification or Strategy pattern helps, and only if the rules really vary.
  - **Build** The rules in the [trigger contract](contracts/trigger-rules.md) (FR-006, INV-004).
  - **Prove** A truth table over parent outcomes, all-skipped, retrying parents, an early witness, and invalid branch metadata.
  - **Evaluate** Compare your table with Airflow's behaviour for the same combinations.
  - **Read** [Airflow trigger rules](https://airflow.apache.org/docs/apache-airflow/stable/core-concepts/dags.html#trigger-rules),
    [trigger_rule_dep.py](https://github.com/apache/airflow/blob/619a787ac81e8b7c8a9102fc78e3f0b00625d04e/airflow-core/src/airflow/ti_deps/deps/trigger_rule_dep.py#L399).
  - **Done when** The truth table and tests are reviewed.

### T006 — Verify run aggregation and the lifecycle trace

- [ ] T006 [US3] Aggregate run outcomes and trace lifecycle evidence end to end.
  - **Dependencies** T005.
  - **Reproduce** Let a cleanup leaf succeed after a critical failure, and show a naive "last leaf decides" aggregate reporting success.
  - **Understand** Explain why the run outcome needs its own rule, separate from trigger rules.
  - **Design** Define the aggregate rule and the bounded lifecycle trace.
  - **Build** Stable run outcomes and diagnostics (FR-007).
  - **Prove** Exhausted retry plus successful cleanup, cancellation after failure, a late body exit, and repeated reports.
  - **Evaluate** Decide which lifecycle events SPEC-007's journal must record to rebuild this state. Write the list down.
  - **Read** [Airflow DagRun state evaluation](https://github.com/apache/airflow/blob/619a787ac81e8b7c8a9102fc78e3f0b00625d04e/airflow-core/src/airflow/models/dagrun.py#L1196).
  - **Done when** End-to-end tests pass and the event list is recorded.

## Dependencies & Execution Order

```text
T001 → T002 → T003 → T004 → T005 → T006
```

| Success criterion | Tasks |
| --- | --- |
| SC-001 | T001, T002 |
| SC-002 | T003, T004 |
| SC-003 | T005, T006 |

## Implementation Strategy

NFR-001 is checked at every review (lifecycle semantics stay independent of runtime classes). NFR-002 applies to every race and time test in T002–T006.

Keep the state machine as the single place where transitions are decided.
Every later feature (persistence, leases, deferral) adds transitions to it.

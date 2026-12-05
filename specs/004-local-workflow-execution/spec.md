# Feature Specification — Local Workflow Execution Engine

**Feature** `SPEC-004` · `004-local-workflow-execution`

**Prepared** 2026-12-03 · **Revised** 2026-12-05 (was SPEC-003; adds deterministic simulation, priority and starvation)

**Status** Prepared for manual implementation after prerequisite review

**Input** [Roadmap SPEC-004](../../docs/ROADMAP.md#spec-004--local-workflow-execution-engine)

## Problem and learning objectives

A reporting workflow has a valid DAG but still needs a coordinator that decides
what can run, admits only work there is capacity for, observes completion, and
publishes independent run outcomes. Upstream completions and capacity releases
race. Tests of such a coordinator are notoriously flaky unless time and
thread scheduling are under the test's control.

Practice in-process scheduling, dependency eligibility, edge-triggered versus
level-triggered coordination, capacity accounting, concurrency-safe completion,
fan-out/fan-in, priority and starvation, and deterministic simulation testing.

## Reproduce first

1. Two parents of a join complete on two threads at the same moment. With a
   naive "on completion, check children" callback, observe the join scheduled twice.
2. Write a scheduler test that uses `Thread.sleep` to order events, run it 1,000
   times, and count the failures.
3. Give every task the same priority, then flood the engine with short tasks and
   observe a long-waiting task that never runs.

## Scope

Run frozen SPEC-002 definitions inside one JVM: a default all-upstream-success
rule, bounded admission, one Execution Attempt per accepted dispatch, monotonic
outcome observation, priority with a starvation guard, and a stop-and-drain
contract. Several runs can be active without cross-run state bleed. The core
is designed so that the clock and the executor can be replaced by deterministic
test doubles.

### Non-goals

Persistence, replay across JVM restart, periodic scheduling, retries, timeouts,
running-task cancellation, out-of-process execution, and rich trigger rules
(SPEC-005).

## User Scenarios & Testing

### User Story 1 — Execute isolated runs of a frozen graph (P1)

An operator starts two reports from different definition versions and expects
independent work and outcomes.

**Independent test** Compare the invocation ledger and observation views for two runs of a small diamond DAG.

1. Roots can run concurrently within the execution bound. A join waits until its own run's upstreams succeed.
2. A newer definition version leaves an admitted run pinned to its original snapshot.

### User Story 2 — Test the coordinator deterministically (P2)

A maintainer wants to replay the exact interleaving of a failing test.

**Independent test** Run the same scenario with a simulated clock and a
step-by-step executor under a fixed random seed, and compare the event traces.

1. The same seed produces the same trace. A different seed explores a different interleaving.
2. A bug found by a seed can be reproduced and turned into a regression test.

### User Story 3 — Keep eligible work accountable under saturation (P3)

A reconciliation burst creates more ready tasks than the runtime can admit.

**Independent test** Use the controlled executor to withhold capacity, then release it.

1. Eligibility and admission are distinguishable. Temporary refusal is observable and later admission works.
2. Concurrent completions and repeated reports never over-admit a join or release capacity twice.
3. Under a flood of high-priority work, a waiting low-priority task is eventually admitted according to the documented starvation policy.

### User Story 4 — Observe outcomes and drain local resources (P4)

An operator must see an upstream failure and know whether the runtime has finished draining.

**Independent test** Run a failing branch beside a successful branch, then race a new run submission with closure.

1. An impossible downstream task becomes visibly blocked and never runs. A failed required task makes the run unsuccessful.
2. After closure, accepted runs finish. A finite waiter distinguishes expiry from complete drain.

### Edge cases

- A result may arrive before the submission call returns. Bookkeeping still refers to the same attempt.
- Temporary saturation, closure refusal and permanent pre-start refusal are different observations.
- A temporarily unadmitted task must not create a second unbounded backlog or a busy loop.
- Disconnected components progress independently.
- A slow diagnostic observer must not slow scheduling or grow memory without bound.

## Requirements

### Functional requirements

- **FR-001** The runtime MUST admit valid runs against configured capacity and pin each run to its accepted version. Task Instance identity and status MUST be scoped to their own run.
- **FR-002** The default rule MUST distinguish ready, waiting and impossible. Logical eligibility MUST be observable separately from resource admission.
- **FR-003** The runtime MUST bound concurrent accepted task work and active runs. A saturated submission MUST be refused without blocking, MUST NOT execute, and MUST remain eligible for later admission.
- **FR-004** An accepted dispatch MUST create one Execution Attempt. Concurrent readiness and completion notifications MUST never start the same task twice or release admission twice.
- **FR-005** The engine MUST expose stable task and run outcomes, causes, and the blocking prerequisite when known. A run is terminal only when every Task Instance is terminal.
- **FR-006** Graceful closure MUST stop new run admission and drain accepted runs. Termination observation MUST distinguish closure, wait expiry or interruption, and actual drain.
- **FR-007** Diagnostic observations MUST be bounded and MUST NOT decide execution outcomes.
- **FR-008** The coordinator MUST obtain time and task execution through replaceable dependencies so that a test can run it single-threaded under a seeded, deterministic schedule.
- **FR-009** Admission order MUST follow a documented priority policy with a documented anti-starvation guarantee. For example: every eligible task is admitted within a bounded number of admission decisions while capacity is available.

### Nonfunctional requirements

- **NFR-001** Human-authored tests MUST control races explicitly through barriers or the deterministic simulation. Sleeps alone are insufficient.
- **NFR-002** `flow-core` stays pure Java 25. A JDK executor may be the production baseline. The SPEC-001 pool is an educational comparator.

### Invariants

| ID | Property | Validation evidence |
| --- | --- | --- |
| INV-001 | An admitted run observes only its pinned snapshot and its own task outcomes. | Overlap two runs and record the version at each dispatch. |
| INV-002 | Starting a task requires eligibility in that run and admission within the limit. | Saturated diamond, start counts, limits. |
| INV-003 | One attempt cannot gain several bodies, outcomes or releases. | Replayed completions, fast reports, concurrent joins, and simulation with many seeds. |
| INV-004 | Logical termination follows terminal task dispositions. Drain additionally requires all owned bodies to exit. | Impossible descendants and a blocked body. |
| INV-005 | No eligible task waits longer than the documented starvation bound while capacity is available. | Simulation with a priority flood. |

## Success Criteria

- **SC-001** Overlapping two-version runs with zero cross-run advances.
- **SC-002** A deterministic simulation reproduces a seeded interleaving exactly and finds the reproduce-first double-scheduling bug when the fix is reverted.
- **SC-003** Explicit overload, post-saturation progress, one start and one release under duplicate completions, and bounded starvation under a priority flood.
- **SC-004** Downstream impossibility, attributable failure, and a drain observation before and after resource release.

## Prior art

- **Airflow** is *level-triggered*. Each scheduler loop re-reads run and task
  state and recomputes readiness (`DagRun.update_state`, `schedule_tis`). It does not
  trust completion events. Airflow 2's "mini-scheduler" added an *edge-triggered*
  fast path after task completion, and Airflow 3 removed it because concurrent
  completions caused lock contention ([research](../../docs/research/AIRFLOW_ARCHITECTURE.md)).
- **Kubernetes controllers** reconcile desired and observed state level-triggered
  and use events only as wake-up hints ([other systems](../../docs/research/OTHER_SYSTEMS.md)).
- **Airflow priority** sorts candidates by `priority_weight`, and its starvation
  loop excludes saturated pools and DAGs and re-queries, so lower-priority work
  is not blocked by a full pool.
- **FoundationDB** and **TigerBeetle** test distributed code through deterministic
  simulation, controlling time, scheduling and faults from one seed.

Design your own approach first. Then compare it with these in T002 and T006.

## Assumptions

- Rejected submissions are diagnostic events, not Execution Attempts.
- Run admission, work admission and executor queue capacity are separate bounds.
- Priority values and the starvation policy are the maintainer's design.

## Definition of Done

Pass the controlled DAG, simulation, refusal, duplicate, starvation, failure and
drain scenarios in [tasks.md](tasks.md). Record the state owner, the
submission and completion boundaries, and the progress assumptions. Run
targeted and reactor verification and obtain maintainer review.

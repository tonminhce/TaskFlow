# Feature Specification — Local Workflow Execution Engine

**Feature** `SPEC-003` · `003-local-workflow-execution`

**Prepared** 2026-12-03

**Status** Initial backlog prepared for manual implementation after prerequisite review

**Input** [Roadmap SPEC-003](../../docs/ROADMAP.md#spec-003--local-workflow-execution-engine)

## Problem and learning objectives

A reporting workflow has a valid DAG but still needs a coordinator to decide what can run, admit only work there is capacity for, observe completion, and publish independent run outcomes. Finishing an upstream task and releasing capacity race in a real runtime.

Practice in-process scheduling, dependency eligibility, capacity accounting, concurrency-safe completion, fan-out/fan-in, and the boundary between scheduler, executor, and task body.

## Scope

Run frozen Workflow Definition versions within one JVM. Supply a default all-upstream-success rule, bounded admission, a single Execution Attempt for each accepted task execution, monotonic outcome observation, and a basic stop-and-drain contract. Accept multiple runs without cross-run state bleed. [SPEC-001](../001-java-concurrency-primitives/spec.md) supplies prior concurrency practice, and [SPEC-002](../002-workflow-definition-dag-model/spec.md) supplies validated DAGs.

### Non-goals

Persistence, replay across JVM restart, periodic scheduling, retry or timeout policy, running-task cancellation, multiple production executor modes, and cross-process workers. Rich branching and additional trigger rules arrive in [SPEC-004](../004-task-lifecycle-failure-handling/spec.md).

## User Scenarios & Testing

### User Story 1 — Execute isolated runs of a frozen reporting graph (P1)

A report operator starts two reports from different definition versions and expects independent work and outcomes.

**Independent test** Compare the invocation ledger and observation views for two runs of a small diamond DAG.

1. Roots can run concurrently within the configured execution bounds. A join remains waiting until its own run's direct upstream tasks succeed.
2. Adding a newer definition version leaves an already admitted run pinned to its original snapshot. Terminal results in one run never advance another run.

### User Story 2 — Keep eligible work accountable under saturation (P2)

A reconciliation burst creates more ready tasks than the runtime can admit.

**Independent test** Use a controlled executor boundary to stop capacity returning and then free it.

1. Admission distinguishes currently eligible tasks from accepted submissions. Temporary refusal is observable and allows later admission without a phantom execution failure.
2. Independent completions and repeated reports do not over-admit a downstream task or release capacity twice. A fatal submission refusal is a visible terminal orchestration failure for that candidate.

### User Story 3 — Observe outcomes and drain local resources (P3)

An operator must see an upstream failure and understand whether the runtime has finished draining.

**Independent test** Run a failure branch beside a successful branch, then race a fresh run submission with closure.

1. An impossible downstream task becomes visibly blocked by its prerequisites and never runs. A failed required task keeps the run unsuccessful even when independent leaves succeed.
2. Once run admission is closed, accepted runs continue to coordinate until terminal under the documented progress assumptions. A finite waiter can distinguish observation expiry from complete drain and actual body exit.

### Edge cases

- A result may become observable before the submission call returns. Publication and bookkeeping still refer to the same acceptance and attempt identity.
- Treat unambiguous temporary saturation, refusal due to closure, and a permanent pre-start submission defect as distinct observations. Internal adapter ownership must resolve outcomes within this local boundary.
- Accepting a Workflow Run creates bounded logical graph state. A temporary inability to start a task cannot grow a second unbounded backlog or spin while capacity stays unavailable.
- Disconnected components proceed independently. A task whose required upstream succeeds only in another run remains unready.
- Process termination loses in-memory coordination and history for this feature. Subscriber interruption or a slow observer does not cancel the run.

## Requirements

### Functional requirements

- **FR-001** The runtime MUST admit valid runs against configured capacity and pin each run to its accepted version. Task Instance identity and status MUST be scoped to its own run.
- **FR-002** The default rule MUST distinguish ready, waiting, and impossible under all-upstream-success including failed or upstream-blocked tasks. The runtime MUST expose logical eligibility separately from resource admission.
- **FR-003** The runtime MUST bound concurrent accepted task work and admitted active runs by documented positive limits. A saturated submission MUST be visibly refused without blocking for space, avoid execution, and remain eligible for later admission if there is no terminal cause.
- **FR-004** An accepted local dispatch MUST create one attributable Execution Attempt. Concurrent readiness and completion notifications MUST never start the same attempt twice or release admission twice, including results published before submission returns.
- **FR-005** The engine MUST expose stable task and run outcomes, failure cause, and the blocking prerequisite when available. A run becomes terminal only when every Task Instance has a terminal disposition. Any failed or upstream-blocked required task makes this scope's run unsuccessful.
- **FR-006** Graceful closure MUST end new run admission and drain accepted runs subject to the progress assumptions. Termination observation MUST distinguish closure, finite wait expiry or interruption, and actual drain with no owned executing bodies.
- **FR-007** The engine MUST expose bounded diagnostic observations linking run, definition version, task, attempt when one exists, and eligibility, admission, start or outcome changes. Slow diagnostic consumption MUST have a documented bounded effect and MUST NOT decide execution outcomes.

### Nonfunctional requirements

- **NFR-001** Human-authored tests MUST coordinate races explicitly, use finite waits and clean up resources. Timing order inferred from sleeps alone is insufficient.
- **NFR-002** Each module MUST retain Java 25 stable-JDK boundaries. Definition objects stay independent of runtime dependencies. A standard guarded JDK executor may be used for the product baseline. Any SPEC-001 adapter is an educational comparator and must honor this feature's contract.

### Key entities and invariants

[Conceptual model](data-model.md) distinguishes Workflow Run, Task Instance, Execution Attempt, local admission and observations. A run's outcome is owned by the runtime, with execution outcome evidence produced by the executor.

| ID | Property | Validation evidence |
| --- | --- | --- |
| INV-001 | An admitted run always observes its pinned snapshot and only its own task outcomes. | Overlap two runs and record the version at each dispatch and completion. |
| INV-002 | Starting a task requires eligibility in that run and admission within the configured limit. | Control a diamond with a temporarily saturated executor and assert start counts and resource limits. |
| INV-003 | A single initialized attempt cannot gain multiple bodies, terminal outcomes or capacity releases. | Replay completion and control the fast-report and concurrent-join interleavings. |
| INV-004 | Logical termination follows all terminal task dispositions. Runtime drain additionally requires all owned bodies to exit. | Inject impossible descendants and an independently blocked body while observing run and runtime states. |

## Success Criteria

- **SC-001** Run an overlapping two-version report DAG with blocked early joins and zero cross-run advances.
- **SC-002** Demonstrate explicit overload, post-saturation progress, and one start and one release under duplicate and overlapping completions.
- **SC-003** Demonstrate downstream impossibility, attributable failure and a bounded drain observation before and after complete resource release.

## Assumptions and clarifications

- Task submission attempts rejected before ownership are diagnostic events rather than Execution Attempts. The adapter must handle a valid early report before the accepting caller observes its result.
- Run admission bounds are separate from work admission bounds and executor queue capacity. The work admission limit includes accepted work whose body exit is still unconfirmed.
- Fairness beyond eventual progress for a finite workload under available capacity and cooperative task bodies is outside this initial contract. Scheduler observation ordering is causal per identity, with no globally deterministic completion order.

## Definition of Done

Pass the controlled DAG, refusal, duplicate, failure and drain scenarios in [tasks.md](tasks.md). Record the state owner, the submission and completion boundaries, and the assumptions of any progress claim. Run targeted and reactor verification and obtain maintainer review.

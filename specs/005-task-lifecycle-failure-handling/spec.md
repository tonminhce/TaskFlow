# Feature Specification — Task Lifecycle and Failure Handling

**Feature** `SPEC-005` · `005-task-lifecycle-failure-handling`

**Prepared** 2026-12-03

**Revised** 2026-12-05 (was SPEC-004; adds explicit state machine, backoff with jitter, reproduction labs)

**Status** Initial backlog prepared for manual implementation after prerequisite review

**Input** [Roadmap SPEC-005](../../docs/ROADMAP.md#spec-005--task-lifecycle-and-failure-handling)

## Problem and learning objectives

A financial report may fail transiently, take too long, or be cancelled while a body keeps running. Users need stable lifecycle decisions, preserved attempt histories, and a credible account of what may still be executing.

Practice legal transitions as an explicit state machine, race arbitration, time sources, retry policy with exponential backoff, jitter and budgets, cooperative cancellation, trigger outcomes, and deterministic failure injection with the SPEC-004 simulation harness.

## Reproduce first

1. Model lifecycle with several booleans (`started`, `done`, `failed`, `cancelled`) and find a reachable combination that means nothing.
2. In simulation, fail 100 tasks at once against a fake dependency that recovers only below a load threshold. With immediate or fixed-delay retries, observe synchronized retry waves that keep it down.
3. Time out a task whose body ignores interruption and observe it still holding its slot after the "timed out" outcome.
4. Skip one branch and watch a default `all_success` join wait forever, or never become impossible.

## Scope

Extend the local runtime from [SPEC-004](../004-local-workflow-execution/spec.md) with bounded retries, task-attempt deadlines, task and run cancellation, branch and skip outcomes, selected trigger rules, immutable outcome histories, and bounded lifecycle observation.

### Non-goals

Crash durability, remote leases, at-least-once delivery, external compensation, forced Java-thread termination, and guaranteed rollback of task side effects. These are local lifecycle semantics suitable for later persistence review.

## User Scenarios & Testing

### User Story 1 — Recover from a transient task failure with history (P1)

A ledger fetch times out and can be retried with a controlled policy, while a malformed report must fail predictably.

**Independent test** Advance authoritative elapsed time manually while comparing each retained execution outcome and the next-attempt eligibility.

1. A retryable outcome within the configured limit leads to a retry wait, then a distinct Execution Attempt after the delay and confirmed prior body exit.
2. A rejected retry classification or exhausted limit yields a stable Task Instance failure. Earlier outcomes remain inspectable with their causes.

### User Story 2 — Resolve conflicting lifecycle events (P2)

Cancellation, completion, and deadline expiry can reach the same task concurrently.

**Independent test** Schedule events in both observable orders for start/cancel, completion/cancel, and completion/expiry.

1. One outcome wins for a given attempt. Suppressed or late evidence does not rewrite that result, start a replacement prematurely, or release capacity a second time.
2. Run cancellation closes admission for future work of that run, including pending retries. A running body may still hold capacity, and failed cooperative interruption is observable as outstanding activity.

### User Story 3 — Handle skips and branching without stalled joins (P3)

An empty report branch is skipped. The report may publish through a skip-tolerant join or leave an audit result when a branch fails.

**Independent test** Drive parent outcome combinations and independently verify the trigger classification and run outcome.

1. Default strict joins never run past an impossible prerequisite. A join that explicitly tolerates skipped branches can run when its selected condition is satisfied.
2. An early witness for one-success or one-failed can establish eligibility before other parents terminate, but admission and run-level cancellation are still checked. An impossible predicate becomes a visible terminal disposition.

### Edge cases

- An attempt deadline starts with accepted body start, not ready wait or queue time. A result received at or after the authoritative deadline cannot commit success for that attempt.
- If a run cancellation has won against a new start, an admitted-but-not-started body does not begin. Previously committed task results remain stable.
- A timeout or cancel result can precede physical exit. Body-owned execution capacity stays occupied, and an uncooperative body prevents replacement and true runtime drain.
- A parent retry wait and a timed-out-but-retryable previous attempt are nonterminal at Task Instance level. Trigger evaluation consumes final parent dispositions.
- Ordinary branch skips are not equivalent to cancellation or terminal upstream failure. Default run aggregation remains explicit even when a cleanup task succeeds.

## Requirements

### Functional requirements

- **FR-001** The runtime MUST expose allowed conceptual lifecycle transitions, preserve one result per admitted Execution Attempt, and keep source identity, cause, terminal decision and independent body activity observable. Duplicate or late observations MUST NOT rewrite accepted history.
- **FR-002** A configured retry policy MUST distinguish retryable and final outcomes, count the first attempt in a positive maximum, and delay next eligibility until its earliest retry time and confirmation of prior body exit. Delay MUST support exponential backoff with a cap and jitter. Cancellation MUST suppress future retry admissions.
- **FR-003** Attempt deadlines MUST use a controllable elapsed-time boundary. At or after the deadline a still-undecided accepted result cannot win as on-time success, and the outcome and cooperative interruption request MUST be independently observable.
- **FR-004** Task cancellation MUST cover waiting, admitted-before-start, retry-waiting and running work. Run cancellation MUST establish a run-scoped boundary against future starts and retries. Racing operations MUST expose one stable decision per affected attempt and repeating a cancellation MUST NOT release capacity twice.
- **FR-005** Actual exit or proven never-started MUST be observable separately from logical timeout or cancellation. Admission accounting MUST retain body-held execution capacity until exit and release each reservation once.
- **FR-006** Eligibility MUST distinguish waiting, ready, and impossible over direct final upstream Task Instance outcomes under the rules in the [trigger contract](contracts/trigger-rules.md). Unselected authored branches MUST reach explicit skipped outcomes. A terminal parent cannot be reopened by late evidence.
- **FR-007** Run outcome aggregation MUST remain explicit for success, failure and cancellation, preserving the evidence of earlier task failures and attempt history. Lifecycle diagnostics MUST distinguish wait, retry, timeout, cancellation request, terminal attempt outcome and eventual exit without unbounded event retention.

### Nonfunctional requirements

- **NFR-001** Use Java 25 stable APIs. Dependency, retry, time and interruption semantics remain independent of runtime-specific implementation classes.
- **NFR-002** Human-authored replayable tests MUST cover both race orders, explicit time advancement, and participant cleanup. Explain the cutoff at the deadline and any final outcome decision point in review.

### Key entities and invariants

The [lifecycle contract](contracts/lifecycle.md) places retry policy at Task Instance level, the elapsed limit on each running Execution Attempt, and the cancellation boundary at task or run scope.

| ID | Property | Validation evidence |
| --- | --- | --- |
| INV-001 | An admitted attempt records one terminal result and retained evidence. A retry has a different identity. | Reorder or repeat completion, timeout and cancellation across a retry boundary. |
| INV-002 | Running bodies and admitted resource ownership are accounted independently from logical outcome. | Use a body that ignores interruption, confirm its slot remains held, then establish one release on exit. |
| INV-003 | A cancelled logical scope cannot produce a new start or retry after its cancellation boundary. | Race prestart/retry eligibility with task and run cancellation and preserve earlier committed results. |
| INV-004 | Dependency readiness uses final direct dependency evidence and cannot reserve capacity by itself. | Exercise failed, skipped, cancelled, retrying and already terminal parents in the trigger matrix. |

## Success Criteria

- **SC-001** Reproduce a bounded retriable report failure while retaining previous attempt outcomes and preserving downstream readiness until a final outcome.
- **SC-002** Demonstrate both race orders for start, cancel, deadline and completion, and prove an uncooperative body retains capacity.
- **SC-003** Demonstrate the selected trigger table, branch skip disposition, and stable run outcome even when cleanup succeeds.

## Prior art

Airflow's `TaskInstanceState` has more than a dozen states (`scheduled`,
`queued`, `running`, `up_for_retry`, `deferred`, `upstream_failed`, `skipped`
and others), and its trigger-rule dependency evaluates direct upstream states.
Retries use `retry_delay` with optional `retry_exponential_backoff` and
`max_retry_delay`. Marc Brooker's analysis shows why *jittered* exponential
backoff matters more than the exponent ([other systems](../../docs/research/OTHER_SYSTEMS.md)).
Compare your state set and transition table with Airflow's after T001.

## Assumptions and clarifications

- The first valid terminal decision wins before the deadline. At the deadline timeout has precedence over any still-undecided normal completion. An earlier committed cancellation stands. Define the exact local observation point in the human design.
- Full attempt history is retained for inspected live or returned runs. Diagnostics and retained runtime references require explicit lifetime boundaries. Crash durability belongs to SPEC-008.
- The default aggregate intentionally treats required failed or upstream-failed tasks as run failures even after a successful cleanup leaf. Root handling, skip and cancellation meanings are defined in the trigger contract. Cases involving external effects require human reasoning about uncertain outcomes.

## Definition of Done

Review transition and trigger tables against the implemented outcomes, prove hold-and-release behavior under interruption, run targeted plus reactor verification, and obtain maintainer review. Record what a local terminal outcome says about execution and external effects.

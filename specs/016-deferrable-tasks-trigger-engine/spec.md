# Feature Specification — Deferrable Tasks and Trigger Engine

**Feature** `SPEC-016` · `016-deferrable-tasks-trigger-engine`

**Created** 2026-12-03

**Revised** 2026-12-05 — Was SPEC-011. Adds reproduction labs and an explicit event-loop versus virtual-thread comparison for the trigger engine.
**Status** Prepared for manual work after prerequisite review

**Input** [Roadmap SPEC-016](../../docs/ROADMAP.md#spec-016--deferrable-tasks-and-trigger-engine). Represent external waiting durably so a task can release execution capacity and resume after an authorized, replayable signal or deadline decision.

## Problem and learning objectives

A financial-report task waits for three partner inputs that can arrive hours apart. Keeping a worker occupied consumes capacity but still loses the wait on process restart. Durable waiting should retain the logical task and its history while separating trigger work, task work, and permission to resume.

- Separate durable waiting from a waiting thread, registrations from external evidence, and events from authoritative task transitions.
- Give cancellation, expiry, and resume explicit race semantics under duplicated and delayed observations.
- Reason about trigger concurrency, downstream connection limits, virtual-thread trade-offs, and stable progress identity.

## Reproduce first

1. Make 500 tasks wait for an external approval by sleeping in the task body and watch every worker slot stay occupied.
2. Keep wait registrations only in memory, restart the triggerer, and lose the waits.
3. Deliver a wake event and a timeout at the same moment and resume the task twice.

## Scope

Durable per-task wait registrations, O(1) logical resume decisions per wait, one time-based trigger plus a bounded replayable external probe, mapped-task participation, and failure recovery on triggerer or worker restart.

### Non-goals

Arbitrary plug-in execution from stored payload, unsupported non-replayable external event sources, transport broker, a separate triggerer deployable before evidence requires one (start the trigger engine inside `flow-server` and split it into its own process only if T005 or SPEC-017 shows interference, per [ADR 0009](../../docs/adr/0009-service-decomposition-and-spring-boot-adapters.md)), and guaranteed external exactly-once processing.

## User Scenarios & Testing

### User Story 1 — Suspend a report until its input is available (P1)

A worker suspends a report task while its external file-readiness condition is unmet and releases long-lived worker capacity.

**Why this priority** Durable deferral provides the core testable benefit and binds the worker protocol to task lifecycle.

**Independent test** Pause a controlled run at deferral, restart all execution and trigger processes, and verify that the published registration is recoverable.

**Acceptance scenarios**

1. Given the worker durably defers with matching execution ownership, when it returns from task code, then the task can wait without an occupied execution slot or task pool reservation and remains visible with its wait deadline.
2. Given the worker loses acknowledgement or the triggerer dies before observing registration, when the state is recovered, then the same wait is reconstructed from the authority.

### User Story 2 — Resume or terminate one wait safely (P2)

An operator expects one logical resume when a valid event wins, and a visible timeout or cancellation otherwise.

**Why this priority** Wake race semantics protect terminal behavior and downstream readiness.

**Independent test** Present the same valid observation twice and race one with cancellation or deadline expiry under controlled time.

**Acceptance scenarios**

1. Given an active registration, when an authorized and matching observation wins its current-generation decision, then one durable resumption becomes eligible for normal dependency and resource checks.
2. Given a terminal or superseded registration, when a stale signal arrives, then it cannot revive or reschedule the task.

### User Story 3 — Scale asynchronous probing safely (P3)

An operator wants many paused reports to recover and make progress without exhausting storage, workers, or the input partner's service.

**Why this priority** Measured resource limits matter even when each wait uses inexpensive concurrency.

**Independent test** Use a fake time source or controlled test endpoint with a bounded number of concurrent requests and observe queue and trigger progress through overload.

**Acceptance scenarios**

1. Given probes exceed permitted concurrency or rate, when the triggerer is active, then it respects resource bounds and exposes delay.
2. Given an authorized observation arrives for one mapped member, when it resumes, then sibling registrations, memberships and attempts are unchanged.

### Edge cases and failure scenarios

- Trigger engine unavailable after a committed registration, or registration acknowledgement lost.
- Duplicate readiness observations from competing triggerers, stale registration generation, and invalid observation origin.
- Readiness arrives near deadline or cancellation, denied reacquisition, and worker continues executing briefly after deferral or loss of ownership.
- Slow dependency, network interruption, saturated connection or rate limits, and restart of an outstanding probe.

See the [failure scenarios](failure-scenarios.md) for the initial state, failure point, expected outcome, recovery condition, and validation.

## Prior art

Airflow's triggerer runs many `BaseTrigger` coroutines on one asyncio event loop per process. Triggers are rows in the `trigger` table and are assigned to healthy triggerers with capacity. A deferring task commits its `DEFERRED` state and the trigger registration in one update. An event moves the task back to `SCHEDULED` ([research](../../docs/research/AIRFLOW_ARCHITECTURE.md)). In Java, the closest analogues are an `HttpClient.sendAsync` event loop with `CompletableFuture`s and a timer (`ScheduledExecutorService`, `DelayQueue` or a hashed timer wheel), or virtual threads with explicit admission. T005 compares them.

## Requirements

### Functional requirements

- **FR-001** The current Execution Attempt owner MUST be able to request durable deferral with a validated trigger description, correlation, deadline, and resume intent. A committed deferral MUST be observable after lost acknowledgement and make ordinary execution ownership ineligible for further authoritative completion.
- **FR-002** An active deferred registration MUST survive coordinator and worker restart and yield to reconciliation. Transient observation delivery MUST NOT be the sole way to discover pending waits or complete an already accepted resume.
- **FR-003** Wake observations MUST match current registration identity, source authorization, and generation. Only one wake, timeout, or cancellation decision can win for that registration. Replays and stale observations MUST be safe and expose a distinguishable outcome.
- **FR-004** A wake that wins MUST make the same Task Instance eligible for normal resume scheduling. It MUST preserve frozen mapping membership, historical attempts and the failure-retry budget. Resume MUST acquire new valid execution ownership and any required task capacity before running.
- **FR-005** Deferred tasks MUST release their former weighted task reservation on durable deferral and retain no worker execution slot once the old invocation stops. Temporary probe ownership, concurrency and rate limits MUST be bounded independently of task admission.
- **FR-006** Support a time-based trigger and one external probe with replayable or re-observable evidence. The trigger engine MUST expose deadline expiry, selected terminal reason, registration backlog, and retry or saturation evidence.

### Non-functional requirements

- **NFR-001** Registration scans, outstanding probes, connection and rate budgets and result payload sizes MUST be configurable or explicitly bounded. Routine operations MUST keep making progress under healthy storage and admissible load.
- **NFR-002** Record durable wait-to-observation and observation-to-resume timing separately; diagnostics identify the task and wait, while timing metrics avoid per-task or per-wait labels.

### Key entities

- **Wait registration** Durable intent for a particular Task Instance to await a condition.
- **Trigger description** Validated request for a known small observation operation.
- **Trigger observation** A claim about external evidence or a due-time condition.
- **Resume intent** Durable outcome of a successful wake.
- **Probe ownership** Temporary permission to perform or report a bounded trigger probe.

See the [conceptual model](data-model.md) and [behavioral contracts](contracts/behavior.md).

### Correctness invariants

| ID | Type | Property | Evidence |
| --- | --- | --- | --- |
| INV-001 | Safety | The acknowledged deferral corresponds to durable accepted intent. Loss of an ephemeral registration or acknowledgement cannot discard it. | Interrupt before or after commit and restart all relevant processes. |
| INV-002 | Safety | Each registration generation has a single authoritative wake, timeout, or cancellation decision. Stale or unauthorized observations have no lifecycle effect. | Race the three decision paths and replay obsolete observations. |
| INV-003 | Safety | A resume retains Task Instance identity and history. The retired execution owner cannot write authoritative completion and a new owner cannot bypass capacity checks. | Send a stale task report and delay dispatch while normal capacity is unavailable. |
| INV-004 | Safety | The previous weighted reservation is released once on accepted deferral. Trigger capacity and task resource controls are independent. | Duplicate deferral or wake, active probe overload, and concurrent weighted task capacity checks. |
| INV-005 | Liveness | Active waits eventually reach an authorized observation or deadline decision given healthy storage, progressing time, and available probe capacity. Accepted resume remains discoverable until picked up. | Restart while registration is pending, while observing, and after accepted wake before scheduling. |

### Project invariant mapping

- **INV-001** Durable wait intent. [Project invariant 006](../../docs/architecture/INVARIANTS.md#inv-006) · [Project invariant 009](../../docs/architecture/INVARIANTS.md#inv-009).
- **INV-002** One authoritative wake decision. [Project invariant 002](../../docs/architecture/INVARIANTS.md#inv-002) · [Project invariant 007](../../docs/architecture/INVARIANTS.md#inv-007) · [Project invariant 009](../../docs/architecture/INVARIANTS.md#inv-009).
- **INV-003** Resume identity and fresh ownership. [Project invariant 004](../../docs/architecture/INVARIANTS.md#inv-004) · [Project invariant 007](../../docs/architecture/INVARIANTS.md#inv-007) · [Project invariant 009](../../docs/architecture/INVARIANTS.md#inv-009).
- **INV-004** Independent probe capacity and one task reservation release. [Project invariant 001](../../docs/architecture/INVARIANTS.md#inv-001) · [Project invariant 005](../../docs/architecture/INVARIANTS.md#inv-005).
- **INV-005** Conditional recovery and progress. [Project invariant 006](../../docs/architecture/INVARIANTS.md#inv-006) · [Project invariant 008](../../docs/architecture/INVARIANTS.md#inv-008) · [Project invariant 009](../../docs/architecture/INVARIANTS.md#inv-009).

## Success Criteria

### Measurable outcomes

- **SC-001** After an injected restart and lost response, observe one recoverable registration with preserved task identity, its deadline, and zero remaining logical task pool weight from the relinquished execution.
- **SC-002** Under duplicate wake, timeout and cancellation races, observe one decision and zero wake-induced schedules after losing authority.
- **SC-003** Complete time and external-probe fixtures within declared backlog, connection and rate limits. Confirm diagnostic latency from registration through resume.
- **SC-004** Resume one deferred member of a published mapped group while capacity is initially exhausted. A successful resume has new ownership and no additional failure retry caused solely by waiting.

## Assumptions and dependencies

**Dependencies** [SPEC-011](../011-remote-workers-leases-fencing/spec.md), [SPEC-015](../015-dynamic-task-mapping/spec.md).

- SPEC-011 provides durable worker ownership and an authorization boundary, and SPEC-015 provides a stable Task Instance identity for mapped members.
- Interrupted or stale workers may still execute external effects. Durable deferral retires authority and logical reservation, and workflow authors must account for any side effects still in flight.
- The baseline external event is observable on repeated probe or supports replay through its provider. The time trigger has an earliest wake instant strictly before its expiry deadline. Evaluate both with authoritative time. A first-time wake accepted at or after expiry cannot replace the expiry outcome.
- Probe execution may be hosted with existing applications after predecessor review. Recovery does not assume permanent per-trigger local threads or successful best-effort notification.

## Clarifications

### Session 2026-12-03

- Waiting does not consume a weighted task reservation in this baseline. Resumption must reacquire execution admission rather than inheriting previous capacity.
- A cooperative invocation that exits and a durable status change are distinct evidence. Wait provenance preserves historical attempts and does not itself consume retry-on-failure budget.
- Event matching and provider constraints are proposed contracts. Endpoint selection and payload implementation remain maintainer decisions.

## Testing expectations and Definition of Done

Use a controlled clock, deterministic service or file readiness, temporary process failure, duplicate or delayed observations, and bounded load. Check authoritative records and observable slot use, including across multiple triggerer participants. The maintainer authors the evidence and submits the design reasoning, failure outcomes, and applicable compatibility decisions for review. Only the maintainer approves completion.

## Prerequisites and reading

Know SPEC-011 attempt ownership, SPEC-015 mapping identity, JDK execution and interruption, and the distinction between durable coordination and transient I/O observations. [Airflow deferrable operators and triggers](https://airflow.apache.org/docs/apache-airflow/stable/authoring-and-scheduling/deferring.html) · [Java 25 Virtual Threads](https://docs.oracle.com/en/java/javase/25/core/virtual-threads.html) · [Java 25 HttpClient](https://docs.oracle.com/en/java/javase/25/docs/api/java.net.http/java/net/http/HttpClient.html) · [Java 25 Semaphore](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/concurrent/Semaphore.html) · [PostgreSQL NOTIFY notification contract](https://www.postgresql.org/docs/18/sql-notify.html).

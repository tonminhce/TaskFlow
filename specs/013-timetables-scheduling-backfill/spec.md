# Feature Specification — Timetables, Scheduling, and Backfill

**Feature** `SPEC-013` · `013-timetables-scheduling-backfill`

**Created** 2026-12-03

**Revised** 2026-12-05 — Was SPEC-009. Adds reproduction labs. Technically depends on SPEC-009, and is learned after SPEC-012. Adds asset-triggered scheduling (User Story 4, T007).
**Revised** 2026-12-06 — Asset-triggered scheduling is mandatory. Adds operator schedule control: pause, resume and manual runs with parameters (User Story 5, T008).
**Status** Prepared for manual work after prerequisite review

**Input** [Roadmap SPEC-013](../../docs/ROADMAP.md#spec-013--timetables-scheduling-and-backfill). Generate ordinary and historical Workflow Runs with durable interval identity, version pinning, and bounded admission.

## Problem and learning objectives

A reporting team closes its daily transaction ledger at the reporting zone’s date boundary. Startup delays, time-zone changes, overlapping historical requests, and two schedulers must not duplicate or silently skip an interval. The exercise brings deterministic time rules into the durable scheduler.

- Distinguish wall-clock time, data intervals, logical dates, due instants, and observed execution.
- Reason about time-zone gaps, overlaps, and effective-dated configuration.
- Make catch-up and backfill restartable under competing scheduler and operator requests.
- Study how run limits and the separate weighted task resources constrain historical work.

## Reproduce first

1. Add 24 hours to compute the next daily boundary in `Europe/Berlin` or `America/New_York` and run across both DST transitions.
2. Let two schedulers create the same due run with check-then-insert.
3. Start a year-long backfill and watch live daily runs wait behind it.

## Scope

Versioned schedule definitions with fixed-duration and local-calendar rules, ordinary due-run creation, configurable catch-up, and restartable historical batch creation. The baseline supports daily calendar recurrence and fixed intervals. A restricted cron projection is an explicit final exercise with its own validated syntax subset. Asset-triggered runs let a consumer workflow run when assets produced by FlowEngine tasks are updated. Operators can pause and resume a workflow's scheduling and start a manual run with validated parameters.

### Non-goals

Distributed worker API, external triggers (including asset events from outside FlowEngine), a full cron dialect, data source rewrites, and automatic reassignment of existing runs after a definition change.

## User Scenarios & Testing

### User Story 1 — Schedule daily ledger processing (P1)

An operator expects one report per closed business interval with an explorable explanation for the run’s timing and chosen definition version.

**Why this priority** Stable interval boundaries and identity are prerequisites for any historical execution.

**Independent test** Advance a controlled clock around a UTC and a local-zone boundary, then inspect due intervals and created runs without distributed workers.

**Acceptance scenarios**

1. Given a daily run that covers a half-open interval, when its end and configured due instant have passed, then it becomes eligible for creation and retains the original boundaries even if it executes late.
2. Given multiple schedulers see the same due interval, when creation races, then they observe one ordinary run with the same identity and pinned definition version.

### User Story 2 — Catch up and backfill historical ledgers (P2)

An operator previews historical work and fills gaps while regular processing continues.

**Why this priority** Restarts and competing requests should preserve progress without saturating the live workload.

**Independent test** Replay the same historical request through a simulated interruption while a newly due ordinary run and a bounded backfill compete.

**Acceptance scenarios**

1. Given an operator previews a large historical range, when they submit the request, then the accepted request retains its interval bounds, selected version policy, replay policy, and configured backfill limit.
2. Given overlapping ordinary and historical discovery, when both select an interval without a run, then they observe one ordinary run for that schedule lane and interval.

### User Story 3 — Explain schedule changes and constrained cron (P3)

A maintainer can compare aligned historical expectations before adopting an updated calendar setting.

**Why this priority** Effective dating and schedule parsing are easier to verify after the core interval contract exists.

**Independent test** Prepare a timetable revision at a defined cutover and compare previews for supported calendar fixtures.

**Acceptance scenarios**

1. Given a new schedule revision becomes effective, when old and new candidate intervals overlap, then the explicit cutover policy selects one applicable revision without altering an existing run.
2. Given unsupported cron syntax or an invalid local schedule rule, when it is submitted, then validation rejects it before discovery begins.

### User Story 4 — Run when upstream data is updated (P4)

A reporting workflow runs when the ledger it reads has been updated, not at a
fixed time. This is Airflow 3's asset-triggered (data-aware) scheduling.

**Why this priority** It reuses durable run identity from User Story 1 and adds
a second trigger source, which Airflow 3 treats as a first-class scheduling mode.

**Independent test** A producer task updates an asset; a consumer workflow that
depends on it gets exactly one run, even with a crash and two schedulers.

**Acceptance scenarios**

1. Given a producer task succeeds and declares an output asset, when the scheduler is killed at any point after the success commit, then the asset update is not lost and the consumer eventually gets a run.
2. Given several updates arrive before the consumer runs and two schedulers observe them, when runs are created, then the documented policy (coalesce or one run per update) holds with no duplicate run, and each run records which updates it consumed.

### User Story 5 — Pause, resume and start runs by hand (P5)

An operator pauses the daily ledger workflow during an incident, resumes it
later, and starts one manual run with a parameter that selects a ledger account.
This is Airflow's pause toggle and "trigger DAG with config".

**Why this priority** It reuses run identity, catch-up and run creation, and adds
operator intent as a third run source next to the timetable and assets.

**Independent test** Pause while two schedulers are mid-pass, resume after
several missed intervals, and start a manual run with valid and invalid parameters.

**Acceptance scenarios**

1. Given a workflow is paused while a scheduler is creating runs, when the pause commits, then no ordinary or asset-triggered run is created after the pause point, and runs already created keep running.
2. Given a workflow resumes after missed intervals, when the scheduler runs, then the catch-up policy from User Story 2 decides which intervals get runs, exactly as after scheduler downtime.
3. Given a manual run request with parameters, when the parameters fail the workflow's declared schema, then the request is rejected with a reason and no run exists. When they pass, the run records the validated parameters and tasks can read them.
4. Given the same manual run request is retried after a lost response, then one run exists.

### Edge cases and failure scenarios

- DST spring gaps, fall overlaps, leap dates, and host zone or clock configuration changes.
- Two ordinary discoveries or a scheduled run racing a missing-only backfill.
- Backfill restarting after run commit but before progress acknowledgement.
- Concurrent schedule edit, late detection, operator replay, and exhausted run or task resources.

See the [failure scenarios](failure-scenarios.md) for the initial state, failure point, expected outcome, recovery condition, and validation.

## Prior art

Airflow's `Timetable` returns a `DagRunInfo` with a data interval and the earliest time a run may be created (`next_dagrun_create_after`). The scheduler checks for an existing run at `(dag_id, next_dagrun)` before creating one, and backfills are separate records with their own active-run limit ([research](../../docs/research/AIRFLOW_ARCHITECTURE.md)). Quartz distinguishes misfire policies for triggers that should have fired while the scheduler was down. Compare your catch-up policy with both.

Airflow 3 assets (called datasets before 3.0): a task lists assets as `outlets`. When it succeeds, Airflow records an asset event and queues the consuming DAGs. The scheduler creates a consumer run once the DAG's asset condition is met, and updates that arrive before the run are combined into it rather than creating one run each. Conditions can combine assets with AND and OR ([Airflow asset scheduling](https://airflow.apache.org/docs/apache-airflow/stable/authoring-and-scheduling/asset-scheduling.html)).

## Requirements

### Functional requirements

- **FR-001** Each timed candidate MUST expose its half-open interval, due instant, logical date equal to interval start, and the schedule revision used. Fixed duration runs preserve elapsed length. Calendar runs follow local boundaries with an explicit zone and ordering policy for ambiguous times.
- **FR-002** An ordinary run MUST be durably unique for the workflow, stable schedule lane, and its resolved interval. Run creation MUST be safe to retry across schedulers and pin one applicable Workflow Definition Version using a documented effective-time rule.
- **FR-003** Catch-up MUST offer a gap-filling policy and a latest-due-only policy, with creation proceeding in bounded passes. Progress MUST survive scheduler downtime and restart without reinterpreting durably created runs.
- **FR-004** A backfill MUST offer a deterministic read-only preview, classify existing runs, use a stable request identity, and capture applicable interval bounds and version selection policy. Default execution fills missing intervals and converges with ordinary discovery. Explicit replay of eligible terminal intervals MUST create separately identifiable historical runs and preserve prior run and attempt histories.
- **FR-005** An accepted backfill MUST materialize runs in bounded passes and enforce its persisted active-run limit alongside ordinary global workflow and weighted task pool limits. Available ordinary capacity MUST remain usable while a history request is pending.
- **FR-006** Schedule revision activation MUST have an explicit non-overlapping ownership policy for interval boundaries around cutover, preserving existing run pins. A restricted cron exercise MUST document and validate its supported subset, zone policy, and rejection of unsupported syntax.
- **FR-007** A task's declared asset update MUST be recorded atomically with its success. A consumer run MUST be created at most once per documented trigger condition across schedulers, MUST record the updates it consumed, and MUST follow a documented coalescing policy.

- **FR-008** Pausing a workflow MUST stop new ordinary and asset-triggered run creation from a committed pause point across all schedulers, without cancelling existing runs. Resuming MUST apply the configured catch-up policy. A manual run MUST carry a request identity, MUST validate its parameters against a schema declared on the Workflow Definition Version, and MUST store the validated parameters immutably with the run.

### Non-functional requirements

- **NFR-001** The timetable calculation MUST accept controlled time and explicit zone inputs. A preview MUST classify candidates at one stated observation point.
- **NFR-002** Historical preview, progress tracking, and run admission MUST have configurable bounded work per pass. Expose interval lag, creation outcomes, skipped or replayed counts, and backfill backlog without using run identity as a metrics label.

### Key entities

- **Schedule lane** Stable logical recurring series for a Workflow Definition.
- **Schedule revision** Effective-dated timing policy, with recurrence, zone and cutover semantics.
- **Timed occurrence** Data interval, logical date and earliest due instant.
- **Workflow Run** One realized timed or explicitly replayed execution.
- **Backfill request** Durable historical intent and its progress.
- **Asset and asset update** A named data product, and a durable record that a successful task attempt updated it.
- **Pause state** Durable, versioned operator intent that suspends run creation for a workflow.
- **Run parameters** Validated, immutable key-value input of a run, declared by a parameter schema on the definition version.

See the [conceptual model](data-model.md) and [behavioral contracts](contracts/behavior.md).

### Correctness invariants

| ID | Type | Property | Evidence |
| --- | --- | --- | --- |
| INV-001 | Safety | Every resolved interval has strictly increasing instant boundaries and a candidate is due no earlier than the interval end. | Fixed-clock fixtures across normal days, gaps, overlaps and UTC offset changes. |
| INV-002 | Safety | Competing schedulers and missing-only backfills produce at most one ordinary run for a lane and interval. Existing runs keep their original version and timestamps. | Independent schedulers, duplicate request, restart and overlapping version activation. |
| INV-003 | Safety | An explicit historical replay preserves previous runs and yields at most one new run per selected interval within the same request. | Lost response replay and distinct request identifiers with a recorded prior-run relationship. |
| INV-004 | Safety | Backfill active-run count and global task capacity stay within their independent limits. | Two concurrent backfills and due live work with both limits near exhaustion. |
| INV-005 | Liveness | An eligible interval eventually becomes discoverable and a pending eligible request progresses in bounded passes under healthy storage and available capacity. | Recover the scheduler while advancing a controlled clock and confirm gap-filling policy, resumable progress, and service of live work. |

### Project invariant mapping

- **INV-001** Interval identity. [Project invariant 009](../../docs/architecture/INVARIANTS.md#inv-009).
- **INV-002** Ordinary uniqueness and immutable version pin. [Project invariant 002](../../docs/architecture/INVARIANTS.md#inv-002) · [Project invariant 003](../../docs/architecture/INVARIANTS.md#inv-003) · [Project invariant 009](../../docs/architecture/INVARIANTS.md#inv-009).
- **INV-003** Explicit replay identity and history. [Project invariant 003](../../docs/architecture/INVARIANTS.md#inv-003) · [Project invariant 004](../../docs/architecture/INVARIANTS.md#inv-004) · [Project invariant 009](../../docs/architecture/INVARIANTS.md#inv-009).
- **INV-004** Independent capacity and one release. [Project invariant 005](../../docs/architecture/INVARIANTS.md#inv-005).
- **INV-005** Recoverable discovery and progress. [Project invariant 006](../../docs/architecture/INVARIANTS.md#inv-006) · [Project invariant 008](../../docs/architecture/INVARIANTS.md#inv-008).

## Success Criteria

### Measurable outcomes

- **SC-001** Enumerate fixed and daily calendar intervals across both DST transition shapes without duplicate boundaries and with a documented due instant for every selected case.
- **SC-002** For at least two schedulers selecting the same ordinary interval, observe one run with a stable definition pin after an injected restart and lost acknowledgement.
- **SC-003** Preview then process a 365-day historical request with bounded work and active-run capacity while ordinary work remains serviceable under its configured limits.
- **SC-004** Replay the same explicit repair request after a simulated lost response and observe one additional run per selected interval, with original history preserved.
- **SC-005** Demonstrate one schedule cutover with a race and one accepted and rejected restricted cron expression using deterministic fixtures.
- **SC-006** With two schedulers and a scheduler kill injected after the producer's success commit, observe no lost asset update and no duplicate consumer run, and show the consumed updates for each run.
- **SC-007** Pause during an active scheduler pass creates no run after the pause point. Resume follows the catch-up policy. A manual run with invalid parameters is rejected, and a retried manual request yields one run.

## Assumptions and dependencies

**Dependencies** [SPEC-009](../009-multi-scheduler-coordination/spec.md).

- SPEC-009 provides durable run identity, transaction protection, independent scheduler processes, and the weighted resource pool accounting used by task admission. Verify actual predecessor behavior before activation.
- Wall time controls due-run discovery. Runtime elapsed duration and lease authority are distinct concerns owned by the predecessor runtime.
- Calendar baseline resolves a missing local boundary to the first valid instant after the gap and chooses the earlier offset in an overlap. A configuration that cannot yield a strictly increasing interval sequence is rejected for affected occurrences with an operator-visible reason.
- Explicit replay is limited to terminal intervals allowed by the submitted policy. An ordinary or replayed run already in progress is ineligible for a new replay at that observation point.

## Clarifications

### Session 2026-12-03

- Ordinary uniqueness is independent of the Workflow Definition Version. Version pinning records the decision made on creation and does not permit a duplicate run after a version change.
- A backfill request is recoverable and independently rate-limited. Read-only previews describe a snapshot and concurrent commits may change what the following accepted request can start.
- Exact syntax, persistence, cutover implementation, and fairness algorithm belong to the maintainer. Operator evidence must expose any omitted or ambiguous interval.

## Testing expectations and Definition of Done

Validate time rules without sleeps, then exercise actual database commit boundaries, concurrent schedulers, and bounded history processing with disposable data. The maintainer authors the evidence and submits the design reasoning, failure outcomes, and applicable compatibility decisions for review. Only the maintainer approves completion.

## Prerequisites and reading

Know Java civil time versus absolute time, transactional uniqueness, admission accounting, and retry after an uncertain commit. Read the locale and recurrence source contracts before choosing a restricted cron syntax. [Airflow Timetables](https://airflow.apache.org/docs/apache-airflow/stable/authoring-and-scheduling/timetable.html) · [Airflow DAG Runs and catch-up](https://airflow.apache.org/docs/apache-airflow/stable/core-concepts/dag-run.html) · [Airflow Backfill](https://airflow.apache.org/docs/apache-airflow/stable/core-concepts/backfill.html) · [Java 25 Clock](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/time/Clock.html) · [Java 25 ZoneRules](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/time/zone/ZoneRules.html) · [PostgreSQL transaction isolation](https://www.postgresql.org/docs/18/transaction-iso.html).

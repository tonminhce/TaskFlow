# Tasks — Timetables, Scheduling, and Backfill

**Feature** `SPEC-013`

**Inputs** [Specification](spec.md), [plan](plan.md), [research](research.md), [behavioral contracts](contracts/behavior.md), and [quickstart](quickstart.md).

**Paths** Work in the existing FlowEngine domain/core paths and the scheduler/persistence boundary selected by SPEC-009. Evidence belongs with the task review. Existing module boundaries and filenames are revalidated upon activation.

**Engineering loop** These tasks keep their original field names. Read them as: **Reproduce** → *Problem and context*; **Understand** → *Learning objectives* and *Design questions*; **Design** → *Constraints and invariants*; **Build** → *Expected behavior*; **Prove** → *Acceptance criteria* and *Required test scenarios*; **Evaluate** → the *Evaluate* bullet. See the [engineering loop](../../docs/learning/ENGINEERING_LOOP.md).

## Phase 1 — Setup and foundation

Confirm [SPEC-009](../009-multi-scheduler-coordination/spec.md) against actual contracts. Verify JDK 25 and the current wrapper. The implementation task list starts with T001.

## Phase 2 — User Story 1 (P1)

Advance a controlled clock around a UTC and a local-zone boundary, then inspect due intervals and created runs without distributed workers.

### T001 — Model deterministic timeline boundaries
- [ ] T001 [US1] Define and manually implement timetable evaluation for the interval contract in this feature.
  - **Dependencies** SPEC-009 prerequisite gate.
  - **Reproduce** (a) Compute the next daily boundary as `instant.plus(Duration.ofHours(24))` across both DST transitions in `America/New_York`, and observe the local boundary shift to 23:00 or 01:00. (b) Resolve a local time inside the autumn overlap (for example 01:30) with `ZonedDateTime.of` and observe two valid offsets, which can create two runs for one label if your identity uses local time.
  - **Evaluate** Compare `Duration` and `Period` arithmetic and document which one each schedule type uses.
  - **Problem and context** Daily ledger days and fixed-duration feeds have different elapsed-time behavior at DST transitions.
  - **Learning objectives** Civil time, offset ambiguity, half-open intervals, controlled clocks.
  - **Constraints and invariants** Only one chosen offset for an overlapping local boundary, and explicit invalid configuration handling. (INV-001).
  - **Expected behavior** Timetable candidates expose complete resolved bounds and due time before scheduling is involved.
  - **Acceptance criteria** Validate daily and fixed timelines across DST with known expected Instants.
  - **Required test scenarios** UTC day, leap date, spring gap, autumn overlap, prior and future candidate order. Failure cases FS-001.
  - **Design questions** What does the schedule own and what does the clock own? When is a boundary a label rather than an instant?
  - **Primary sources** [Airflow Timetables](https://airflow.apache.org/docs/apache-airflow/stable/authoring-and-scheduling/timetable.html) · [Airflow DAG Runs and catch-up](https://airflow.apache.org/docs/apache-airflow/stable/core-concepts/dag-run.html) · [Java 25 Clock](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/time/Clock.html) · [Java 25 ZoneRules](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/time/zone/ZoneRules.html).
  - **Review focus** Look for dependence on ambient time and accidental fixed-duration local-day math.
  - **Definition of Done** Submit controlled-clock examples and your explanation of ambiguous zones.
  - **Traceability** FR-001, NFR-001, SC-001.

### T002 — Create run identity and pin the definition version
- [ ] T002 [US1] Establish one durable ordinary run per schedule lane and interval across competing schedulers.
  - **Dependencies** T001.
  - **Reproduce** Run two schedulers that both discover the same due interval with check-then-insert. Observe two runs for one interval.
  - **Evaluate** Compare a unique constraint plus `ON CONFLICT DO NOTHING` with locking. Which one makes retries trivially safe?
  - **Problem and context** Scheduler discovery can repeat after an uncertain commit or a process restart.
  - **Learning objectives** Transaction visibility, idempotent creation, effective-dated versions.
  - **Constraints and invariants** Run identity is independent of definition revision, and accepted pins are immutable. (INV-002, INV-005).
  - **Expected behavior** Repeated discovery yields the same ordinary run and definition pin.
  - **Acceptance criteria** Two schedulers and a lost response leave one committed ordinary run, with its original pin surviving version selection changes.
  - **Required test scenarios** Duplicate discovery, concurrent create, restart after commit, later definition activation. Failure cases FS-002.
  - **Design questions** Which inputs identify the occurrence? Which parts are durable before reporting success?
  - **Primary sources** [Airflow DAG Runs and catch-up](https://airflow.apache.org/docs/apache-airflow/stable/core-concepts/dag-run.html) · [PostgreSQL transaction isolation](https://www.postgresql.org/docs/18/transaction-iso.html).
  - **Review focus** Distinguish the uniqueness boundary from the choice of workflow revision and plan for lost acknowledgements.
  - **Definition of Done** Present a controlled transaction timeline and persisted identity observations.
  - **Traceability** FR-002, SC-002.

## Phase 3 — User Story 2 (P2)

Replay the same historical request through a simulated interruption while a newly due ordinary run and a bounded backfill compete.

### T003 — Resume discovery according to the catch-up policy
- [ ] T003 [US2] Make scheduled downtime recoverable in bounded discovery passes.
  - **Dependencies** T002.
  - **Reproduce** Stop the scheduler for three simulated days, restart it, and observe either a burst of every missed run or silent skips, depending on your naive policy.
  - **Evaluate** Measure catch-up burst size against the run-admission limit, and decide what an operator should see.
  - **Problem and context** A stopped scheduler may miss a reporting range or create too much work when it returns.
  - **Learning objectives** Watermarks, derived progress, reconciliation, measurable liveness.
  - **Constraints and invariants** Latest-only omissions are visible. Gap-filling progresses without exceeding a declared work budget per pass. (INV-002, INV-005).
  - **Expected behavior** Each policy creates the admissible subset and restart re-observes already accepted occurrences.
  - **Acceptance criteria** A fixed-scope missed interval range can be replayed under both policies with observable omissions and work bounded by configuration.
  - **Required test scenarios** Downtime over several windows, crash after committed create, retry with pending next window. Failure cases FS-002, FS-003.
  - **Design questions** Can a cursor fall ahead of durable acceptance? How do you observe the difference between intentionally skipped and lost work?
  - **Primary sources** [Airflow DAG Runs and catch-up](https://airflow.apache.org/docs/apache-airflow/stable/core-concepts/dag-run.html) · [Airflow Backfill](https://airflow.apache.org/docs/apache-airflow/stable/core-concepts/backfill.html) · [PostgreSQL transaction isolation](https://www.postgresql.org/docs/18/transaction-iso.html).
  - **Review focus** Inspect cursor semantics and metrics label cardinality.
  - **Definition of Done** Provide fixtures for both policies and a restart trace.
  - **Traceability** FR-003, NFR-002.

### T004 — Make a historical request replayable
- [ ] T004 [US2] Expose read-only historical preview and persist an idempotent backfill intent with explicit repair policy.
  - **Dependencies** T003.
  - **Reproduce** Submit the same backfill twice after a lost response and observe duplicated historical runs.
  - **Evaluate** Compare request-level idempotency with interval-level uniqueness. Which one survives a partially processed request?
  - **Problem and context** An operator needs to repair prior results without duplicating live history or losing the exact request accepted.
  - **Learning objectives** Stable intent identity, read-only previews, version compatibility, lifecycle history.
  - **Constraints and invariants** Preview is a snapshot and replay preserves originals. Conflicting repeated requests cannot change an accepted intent. (INV-002, INV-003).
  - **Expected behavior** Missing-only converges with ordinary scheduling. Explicit replay permits one new run in a request for an eligible terminal interval.
  - **Acceptance criteria** An overlapping historical request and scheduler produce one ordinary run; retrying an accepted replay yields one new run per eligible interval.
  - **Required test scenarios** Concurrent ordinary discovery, prior in-progress run, lost acknowledgement, different request with different intent. Failure cases FS-002, FS-004.
  - **Design questions** Which version policy is captured at acceptance? What does a preview promise when the durable state changes?
  - **Primary sources** [Airflow DAG Runs and catch-up](https://airflow.apache.org/docs/apache-airflow/stable/core-concepts/dag-run.html) · [Airflow Backfill](https://airflow.apache.org/docs/apache-airflow/stable/core-concepts/backfill.html) · [PostgreSQL transaction isolation](https://www.postgresql.org/docs/18/transaction-iso.html).
  - **Review focus** Check durable request and run identities and history preservation.
  - **Definition of Done** Provide preview and persisted history evidence, including replay after a lost response.
  - **Traceability** FR-004, NFR-001, SC-004.

### T005 — Limit backfill work and retain live service
- [ ] T005 [US2] Apply independent backfill and global admission policies to bounded history processing.
  - **Dependencies** T004.
  - **Reproduce** Start a year-long backfill and observe live daily runs waiting behind it.
  - **Evaluate** Measure live-run delay with and without a backfill concurrency cap, and relate it to SPEC-004 T006 fairness.
  - **Problem and context** Historical demand competes with the latest reporting window and can saturate admission if generated all at once.
  - **Learning objectives** Backpressure, contention, bounded work and differentiated capacity.
  - **Constraints and invariants** Keep independent run and weighted task limits and document progress conditions. (INV-004, INV-005).
  - **Expected behavior** A pending history backlog resumes in bounded batches while ordinary work can use available normal capacity.
  - **Acceptance criteria** For a 365-day request with two scheduler participants, run limits hold and ordinary work progresses when required capacity is available.
  - **Required test scenarios** Backfill limit exhausted, overlapping live work, crash mid-batch, drain and resume, duplicate completion predecessor check. Failure cases FS-003.
  - **Design questions** How do you measure bounded materialization separately from requests admitted? What policy prevents starvation within declared assumptions?
  - **Primary sources** [Airflow Backfill](https://airflow.apache.org/docs/apache-airflow/stable/core-concepts/backfill.html) · [PostgreSQL transaction isolation](https://www.postgresql.org/docs/18/transaction-iso.html).
  - **Review focus** Distinguish work discovered, runs admitted, and task pool reservation. Check persisted restart evidence.
  - **Definition of Done** Record load setup, observed upper bounds, ordinary progress evidence, and failure timeline.
  - **Traceability** FR-005, NFR-002, SC-003.

## Phase 4 — User Story 3 (P3)

Prepare a timetable revision at a defined cutover and compare previews for supported calendar fixtures.

### T006 — Validate effective schedule revisions and restricted cron
- [ ] T006 [US3] Give schedule cutovers clear ownership, and evaluate a documented subset of cron rules without implicit defaults.
  - **Dependencies** T005.
  - **Reproduce** Parse a cron expression with a general library, then feed it `0 2 * * *` in a zone where 02:00 does not exist on one day. Record what fires.
  - **Evaluate** Record the cron subset you support, and why a smaller supported dialect is a feature.
  - **Problem and context** Switching rules mid-history can produce overlapping candidates or rewrite existing schedule meaning.
  - **Learning objectives** Temporal versioning, compatibility, declarative validation, cron versus calendar semantics.
  - **Constraints and invariants** Validate the chosen syntax conservatively and preserve all existing run pins. (INV-001, INV-002).
  - **Expected behavior** The applicable revision at a documented cutover is explainable, and unsupported expressions fail before entering scheduling.
  - **Acceptance criteria** Demonstrate competing cutover observation and accepted/rejected cron fixtures without an ordinary run duplicate or mutated pin.
  - **Required test scenarios** Cutover inside a would-be interval, cutover on interval boundary, cron ambiguity, daylight-saving transition. Failure cases FS-001, FS-005.
  - **Design questions** Which candidate owns an interval that straddles cutover? Is the cron subset small enough to state and exhaustively exercise?
  - **Primary sources** [Airflow Timetables](https://airflow.apache.org/docs/apache-airflow/stable/authoring-and-scheduling/timetable.html) · [Java 25 Clock](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/time/Clock.html) · [Java 25 ZoneRules](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/time/zone/ZoneRules.html).
  - **Review focus** Check that operator previews explain excluded intervals and selected revisions.
  - **Definition of Done** Supply the supported grammar and cutover examples, preserve historic behavior, and request review.
  - **Traceability** FR-006, SC-005.

## Phase 5 — User Story 4 (P4)

A producer task updates an asset, and a consumer workflow runs exactly once per the documented policy.

### T007 — Trigger runs from asset updates

- [ ] T007 [US4] Create consumer runs from durable asset updates without losing or duplicating them.
  - **Dependencies** T002. SPEC-012 T003 (outbox) is useful background if you have done it.
  - **Reproduce** Build a naive version on a throwaway branch: mark the producer
    successful in one transaction and record the asset update in a second.
    (a) Kill the process between the two and show the consumer never runs.
    (b) Let two schedulers poll pending updates and show a duplicate consumer run.
  - **Understand** Explain why this is the dual-write problem again, the
    difference between time-based and event-based triggers, coalescing versus one
    run per event, and how Airflow queues consumers and attaches the consumed asset events to each run.
  - **Design** Define the asset update record, the coalescing policy, AND/OR
    conditions over several assets (or why you leave them out), and what makes consumer run creation unique.
  - **Build** Atomic update recording and consumer run creation (FR-007).
  - **Prove** Both reproductions fail against the fixed version, including a kill at every step and two schedulers (SC-006, FS-006).
  - **Evaluate** Compare with a timetable that runs "a bit after the producer usually finishes": what breaks, and when is the timetable still the better choice?
  - **Read** [Airflow asset scheduling](https://airflow.apache.org/docs/apache-airflow/stable/authoring-and-scheduling/asset-scheduling.html),
    DDIA chapter 11 (stream processing and change data capture).
  - **Done when** Reproductions, fix and evaluation are reviewed.
  - **Traceability** FR-007, SC-006.

## Phase 6 — User Story 5 (P5)

An operator pauses and resumes a workflow and starts manual runs with parameters.

### T008 — Pause, resume and trigger runs with parameters

- [ ] T008 [US5] Let operators suspend run creation and start validated manual runs without races or duplicates.
  - **Dependencies** T003 (catch-up policy) and T007 (all automatic run sources exist). SPEC-010 T004 if you expose it through the operator API.
  - **Reproduce** On a throwaway branch, store pause as a flag that each
    scheduler reads at the start of its pass. Pause between one scheduler's read
    and its run commit, and show a run created after the operator saw "paused".
    Then retry a manual run request after dropping its response and show two runs.
  - **Understand** Explain why "read the flag, then act" is a check-then-act race
    across processes, what a pause point means when several schedulers commit
    concurrently, and why resume is the same problem as scheduler downtime. Explain
    why run parameters belong to the run, not the definition, and why they must be
    validated before the run exists.
  - **Design** Choose how a run commit is ordered against the pause commit (row
    lock, version check or conditional insert), the parameter schema vocabulary
    and its limits, the identity of a manual request, and whether a manual run is
    accepted while the workflow is paused (Airflow accepts it and holds it queued).
  - **Build** Durable pause and resume, manual run creation with parameters, and
    parameter access for tasks (FR-008).
  - **Prove** The pause race, resume after missed intervals under both catch-up
    policies, invalid parameters, and a lost-response retry (SC-007, FS-007).
  - **Evaluate** Compare your pause semantics with Airflow's `is_paused`: what does
    each promise about runs that were already queued? Where would per-run
    parameter overrides break reproducibility of a backfill?
  - **Read** [Airflow DAG Runs](https://airflow.apache.org/docs/apache-airflow/stable/core-concepts/dag-run.html),
    [Airflow Params](https://airflow.apache.org/docs/apache-airflow/stable/core-concepts/params.html).
  - **Done when** Reproductions, fix and evaluation are reviewed.
  - **Traceability** FR-008, SC-007.

## Dependencies & Execution Order

| Task | Prerequisites | Coverage |
| --- | --- | --- |
| T001 | SPEC-009 | FR-001, NFR-001, INV-001, SC-001, FS-001 |
| T002 | T001 | FR-002, INV-002, INV-005, SC-002, FS-002 |
| T003 | T002 | FR-003, NFR-002, INV-002, INV-005, FS-002, FS-003 |
| T004 | T003 | FR-004, NFR-001, INV-002, INV-003, SC-004, FS-002, FS-004 |
| T005 | T004 | FR-005, NFR-002, INV-004, INV-005, SC-003, FS-003 |
| T006 | T005 | FR-006, INV-001, INV-002, SC-005, FS-001, FS-005 |
| T007 | T002 | FR-007, INV-002, INV-005, SC-006, FS-006 |
| T008 | T003, T007 | FR-008, INV-002, INV-005, SC-007, FS-007 |

## Implementation Strategy

Require deterministic timing and ordinary-run identity before processing historical intent. Add bounded history processing and revalidate timeline policies against failure recovery with two schedulers before broadening recurrence. Run the feature evidence and review before the maintainer approves the task. Report hypotheses and measurements separately.

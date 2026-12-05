# Tasks — Deferrable Tasks and Trigger Engine

**Feature** `SPEC-016`

**Inputs** [Specification](spec.md), [plan](plan.md), [research](research.md), [behavioral contracts](contracts/behavior.md), and [quickstart](quickstart.md).

**Paths** Use existing domain/core and execution API boundaries from SPEC-011 and coordinator/persistence adapters selected by predecessors. Provider probes remain in adapters. Evidence belongs with the task review. Existing module boundaries and filenames are revalidated upon activation.

**Engineering loop** These tasks keep their original field names. Read them as: **Reproduce** → *Problem and context*; **Understand** → *Learning objectives* and *Design questions*; **Design** → *Constraints and invariants*; **Build** → *Expected behavior*; **Prove** → *Acceptance criteria* and *Required test scenarios*; **Evaluate** → the *Evaluate* bullet. See the [engineering loop](../../docs/learning/ENGINEERING_LOOP.md).

**Track tasks activated with this feature** ([ADR 0010](../../docs/adr/0010-cross-cutting-tracks.md)): SPEC-020 T005 part (b) (SSRF protection for HTTP probes).

## Phase 1 — Setup and foundation

Confirm [SPEC-011](../011-remote-workers-leases-fencing/spec.md), [SPEC-015](../015-dynamic-task-mapping/spec.md) against actual contracts. Verify JDK 25 and the current wrapper. The implementation task list starts with T001.

## Phase 2 — User Story 1 (P1)

Pause a controlled run at deferral, restart all execution and trigger processes, and verify that the published registration is recoverable.

### T001 — Define durable deferral and capacity relinquishment
- [ ] T001 [US1] Implement the accepted deferral behavior with persisted intent and current execution ownership.
  - **Dependencies** SPEC-011, SPEC-015 prerequisite gate.
  - **Reproduce** Implement waiting as `Thread.sleep` or polling inside the task body, start 500 waiting tasks, and watch every worker slot occupied.
  - **Evaluate** Measure slot usage before and after durable deferral.
  - **Problem and context** A worker carrying a pending result can restart before the triggerer ever sees the wait.
  - **Learning objectives** Durable intent, resource lifetime, lost acknowledgement, state ownership.
  - **Constraints and invariants** Extend the SPEC-005 lifecycle state machine with a `DEFERRED` state and its legal transitions rather than adding a side flag. Accepted deferral ends old authority and releases weight once. Actual old code may stop later. (INV-001, INV-003, INV-004).
  - **Expected behavior** Authorized deferral has one recoverable accepted result including correlation, deadline and release observation.
  - **Acceptance criteria** A repeated deferral after acknowledgement loss yields one accepted wait and one resource release.
  - **Required test scenarios** Reject stale owner, retry a deferral, interrupt before and after durable commit, check worker and weighted capacity separately. Failure cases FS-001.
  - **Design questions** Which effects must survive the acknowledgement loss? What does stopping the old invocation prove beyond durable status?
  - **Primary sources** [Airflow deferrable operators and triggers](https://airflow.apache.org/docs/apache-airflow/stable/authoring-and-scheduling/deferring.html) · [PostgreSQL NOTIFY notification contract](https://www.postgresql.org/docs/18/sql-notify.html).
  - **Review focus** Inspect the transition/release boundary against the earlier worker contract.
  - **Definition of Done** Submit both commit-order scenarios, accepted state evidence and ownership argument.
  - **Traceability** FR-001, SC-001.

### T002 — Recover registrations independently of process lifetime
- [ ] T002 [US1] Make deferred waits and accepted resume intents discoverable across triggerer restart.
  - **Dependencies** T001.
  - **Reproduce** Keep wait registrations only in the triggerer's memory, restart it, and observe tasks waiting forever.
  - **Evaluate** Compare reconciliation by periodic scan with relying on a startup scan only.
  - **Problem and context** A local event pump or callback can disappear without alerting the durable state owner.
  - **Learning objectives** Reconciliation, retryable lookup, durable liveness, stale observations.
  - **Constraints and invariants** Transient signals can accelerate but cannot be a prerequisite for discovery. (INV-001, INV-002, INV-005).
  - **Expected behavior** Recovery rediscovers unobserved waits and previously accepted wakes.
  - **Acceptance criteria** Restart after registration commit, during probe, and after accepted wake; recover each valid state without duplicate logical decision.
  - **Required test scenarios** Lost registration acknowledgement, competing recovery participants, missing transient notification. Failure cases FS-001, FS-002.
  - **Design questions** Which facts can be reconstructed from durable authority? What state expires and what is retained for audit?
  - **Primary sources** [Airflow deferrable operators and triggers](https://airflow.apache.org/docs/apache-airflow/stable/authoring-and-scheduling/deferring.html) · [PostgreSQL NOTIFY notification contract](https://www.postgresql.org/docs/18/sql-notify.html).
  - **Review focus** Reject callback-only recovery assumptions. Check ordinary resume intent visibility after crashes.
  - **Definition of Done** Present failure-window observations and measured bounded recovery progress.
  - **Traceability** FR-002, NFR-001.

## Phase 3 — User Story 2 (P2)

Present the same valid observation twice and race one with cancellation or deadline expiry under controlled time.

### T003 — Arbitrate wake timeout and cancellation
- [ ] T003 [US2] Protect one authoritative decision for the current wait generation.
  - **Dependencies** T002.
  - **Reproduce** Deliver a wake event and a timeout at the same instant with check-then-act code, and resume the task twice.
  - **Evaluate** Compare a single conditional update with an explicit generation number for arbitrating wake, timeout and cancel.
  - **Problem and context** A valid observation can overlap a deadline, a user cancellation, or an older registration's delayed callback.
  - **Learning objectives** Event correlation, authority, concurrency interleavings, idempotent replay.
  - **Constraints and invariants** Deadline authority and authorization checks must be explicit. Terminal states cannot revive. (INV-002, INV-005).
  - **Expected behavior** Only valid current evidence can produce one durable resume decision.
  - **Acceptance criteria** Race accepted wake, timeout, and cancellation in both meaningful orders. No terminal or stale registration resumes.
  - **Required test scenarios** Duplicate callbacks, failed authorization, expired waits, matching and conflicting replay, superseded wait. Failure cases FS-002, FS-003.
  - **Design questions** Which clock decides admission at the deadline? Can two reports have the same correlation but legitimately different meanings?
  - **Primary sources** [Airflow deferrable operators and triggers](https://airflow.apache.org/docs/apache-airflow/stable/authoring-and-scheduling/deferring.html) · [Java 25 HttpClient](https://docs.oracle.com/en/java/javase/25/docs/api/java.net.http/java/net/http/HttpClient.html) · [PostgreSQL NOTIFY notification contract](https://www.postgresql.org/docs/18/sql-notify.html).
  - **Review focus** Check recorded outcomes, replay conflicts and stale generation checks.
  - **Definition of Done** Document a legal transition matrix and both losing/winning fault timelines for review.
  - **Traceability** FR-003, SC-002.

### T004 — Readmit resumed mapped work
- [ ] T004 [US2] Integrate a resume intent with normal admission, worker ownership and mapped Task Instance scope.
  - **Dependencies** T003.
  - **Reproduce** Resume a deferred mapped item without re-admission and observe pool limits exceeded.
  - **Evaluate** Record resume latency added by re-admission under a full pool.
  - **Problem and context** A wake can be valid while the task pool is full or an obsolete worker is still alive.
  - **Learning objectives** Lifecycle lineage, admission versus eligibility, weighted release, independent siblings.
  - **Constraints and invariants** Resume uses the original Task Instance and preserves failure retry policy and sibling histories. (INV-003, INV-004, INV-005).
  - **Expected behavior** A ready intent waits for new authority without lending old permission or resource weight.
  - **Acceptance criteria** One mapped member resumes after capacity is freed and receives current ownership. Its siblings are unchanged.
  - **Required test scenarios** Wake with exhausted capacity, old worker reports completion, cancellation before re-admission, successful resumed segment. Failure cases FS-003, FS-004.
  - **Design questions** Which attempt and generation can publish effects? Where is resume distinct from application failure retry?
  - **Primary sources** [Airflow deferrable operators and triggers](https://airflow.apache.org/docs/apache-airflow/stable/authoring-and-scheduling/deferring.html) · [PostgreSQL NOTIFY notification contract](https://www.postgresql.org/docs/18/sql-notify.html).
  - **Review focus** Inspect durable readiness and weighted capacity transitions, including stale-worker reports.
  - **Definition of Done** Submit worker and mapped history trace with before/after capacity and ownership evidence.
  - **Traceability** FR-004, SC-004.

## Phase 4 — User Story 3 (P3)

Use a fake time source or controlled test endpoint with a bounded number of concurrent requests and observe queue and trigger progress through overload.

### T005 — Bound external observation independently of execution
- [ ] T005 [US3] Compare supported probe execution models and enforce independent workload and provider budgets.
  - **Dependencies** T004.
  - **Reproduce** Poll 5,000 external conditions with one platform thread each, then with unbounded virtual threads against a rate-limited stub. Observe thread exhaustion, then rate-limit violations.
  - **Evaluate** Compare an event-loop design (`HttpClient.sendAsync` with `CompletableFuture`, a timer wheel or `DelayQueue`) with virtual threads plus a `Semaphore` and rate limiter, on code clarity and resource use.
  - **Problem and context** Cheap local waiting can still consume external provider requests and unbounded resident work records.
  - **Learning objectives** Explicit resource admission, virtual threads, request timing, fair progress under saturation.
  - **Constraints and invariants** Logical weighted task capacity stays released while waiting. Probe concurrency, rate and connection limits are independent and apply through failure. (INV-004, INV-005).
  - **Expected behavior** Probe pressure remains bounded and its startup/restart backlog remains observable.
  - **Acceptance criteria** Exercise declared concurrent probe, rate and retained result limits across sustained and burst input.
  - **Required test scenarios** Slow provider, request timeout and cancellation, unavailable provider, restart at peak backlog. Failure cases FS-004, FS-005.
  - **Design questions** Which resource first saturates? Could blocking on a permit accidentally couple task execution to the trigger thread pool?
  - **Primary sources** [Java 25 Virtual Threads](https://docs.oracle.com/en/java/javase/25/core/virtual-threads.html) · [Java 25 HttpClient](https://docs.oracle.com/en/java/javase/25/docs/api/java.net.http/java/net/http/HttpClient.html) · [Java 25 Semaphore](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/concurrent/Semaphore.html).
  - **Review focus** Separate cheap waiting from resource consumption and examine provider and local error handling.
  - **Definition of Done** Record limits, measured observations and an argument for transport/executor selection.
  - **Traceability** FR-005, NFR-001.

### T006 — Validate two trigger sources and operator visibility
- [ ] T006 [US3] Demonstrate one scheduled wake and one repeatably observable external condition with bounded diagnostics.
  - **Dependencies** T005.
  - **Reproduce** Slow down one stage at a time (registration scan, provider response, re-admission under a full pool) and try to tell which one is delaying a workflow using only task states. Record how long it takes and what was ambiguous.
  - **Evaluate** Decompose wait-to-observe and observe-to-resume latency and identify the dominant term.
  - **Problem and context** An operator needs to know whether registration, readiness or worker re-admission is delaying a workflow.
  - **Learning objectives** Typed event correlation, provider failure boundaries, latency decomposition, saturation diagnosis.
  - **Constraints and invariants** Use authorized sources and bounded metric dimensions. Trigger results must not bypass authority. (INV-001, INV-002, INV-004, INV-005).
  - **Expected behavior** Time and external readiness lead to expected outcomes while diagnostics distinguish waiting, ready and capacity constrained.
  - **Acceptance criteria** Under stated load, demonstrate both supported sources and the measured in-flight and rate bounds, plus diagnostics across restart.
  - **Required test scenarios** Timer reaches its earliest wake before expiry, process returns after expiry, external condition already true on recovery, malformed evidence, and slow probe with available capacity. Failure cases FS-001, FS-003, FS-005.
  - **Design questions** What observer delay is measurable separately from waiting on provider data? Can transient errors be distinguished from a definitive negative observation?
  - **Primary sources** [Airflow deferrable operators and triggers](https://airflow.apache.org/docs/apache-airflow/stable/authoring-and-scheduling/deferring.html) · [Java 25 Virtual Threads](https://docs.oracle.com/en/java/javase/25/core/virtual-threads.html) · [Java 25 HttpClient](https://docs.oracle.com/en/java/javase/25/docs/api/java.net.http/java/net/http/HttpClient.html) · [PostgreSQL NOTIFY notification contract](https://www.postgresql.org/docs/18/sql-notify.html).
  - **Review focus** Look for unverified source or durable-state assumptions and missing observation boundaries.
  - **Definition of Done** Submit controlled test histories, traces and measured budgets, then request review.
  - **Traceability** FR-006, NFR-001, NFR-002, SC-003.

## Dependencies & Execution Order

| Task | Prerequisites | Coverage |
| --- | --- | --- |
| T001 | SPEC-011, SPEC-015 | FR-001, INV-001, INV-003, INV-004, SC-001, FS-001 |
| T002 | T001 | FR-002, NFR-001, INV-001, INV-002, INV-005, FS-001, FS-002 |
| T003 | T002 | FR-003, INV-002, INV-005, SC-002, FS-002, FS-003 |
| T004 | T003 | FR-004, INV-003, INV-004, INV-005, SC-004, FS-003, FS-004 |
| T005 | T004 | FR-005, NFR-001, INV-004, INV-005, FS-004, FS-005 |
| T006 | T005 | FR-006, NFR-001, NFR-002, INV-001, INV-002, INV-004, INV-005, SC-003, FS-001, FS-003, FS-005 |

## Implementation Strategy

Solve durability and one-winner behavior before choosing how to scale probe execution. Exercise ordinary re-admission and per-member scope, then compare measured usability of time and external sources. Run the feature evidence and review before the maintainer approves the task. Report hypotheses and measurements separately.

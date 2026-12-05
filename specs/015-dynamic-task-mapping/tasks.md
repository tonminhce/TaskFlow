# Tasks — Dynamic Task Mapping

**Feature** `SPEC-015`

**Inputs** [Specification](spec.md), [plan](plan.md), [research](research.md), [behavioral contracts](contracts/behavior.md), and [quickstart](quickstart.md).

**Paths** Use the existing domain/core surface and the scheduler/persistence or worker protocol boundaries selected by SPEC-009 and SPEC-011. Evidence belongs with the task review. Existing module boundaries and filenames are revalidated upon activation.

**Engineering loop** These tasks keep their original field names. Read them as: **Reproduce** → *Problem and context*; **Understand** → *Learning objectives* and *Design questions*; **Design** → *Constraints and invariants*; **Build** → *Expected behavior*; **Prove** → *Acceptance criteria* and *Required test scenarios*; **Evaluate** → the *Evaluate* bullet. See the [engineering loop](../../docs/learning/ENGINEERING_LOOP.md).

## Phase 1 — Setup and foundation

Confirm [SPEC-011](../011-remote-workers-leases-fencing/spec.md), [SPEC-013](../013-timetables-scheduling-backfill/spec.md) against actual contracts. Verify JDK 25 and the current wrapper. The implementation task list starts with T001.

## Phase 2 — User Story 1 (P1)

Use a small manifest fixture, reorder input enumeration, and compare membership before and after replay.

### T001 — Freeze run-scoped mapping membership
- [ ] T001 [US1] Design and implement a bounded manifest acceptance contract for runtime mapping membership.
  - **Dependencies** SPEC-014 T002 (typed outputs), SPEC-011, SPEC-013 prerequisite gate.
  - **Reproduce** Make the upstream discovery task list a directory (`Files.list` order is unspecified), retry it, and expand by position. Observe the same map index referring to different files across attempts.
  - **Evaluate** Compare positional indexes with stable content-derived keys for retry and audit.
  - **Problem and context** Current file discovery may vary in input order or content across retries and historical runs.
  - **Learning objectives** Deterministic identity, immutability, typed descriptor boundaries, input validation.
  - **Constraints and invariants** Frozen accepted membership remains stable and historical runs are independent. (INV-001).
  - **Expected behavior** An accepted manifest has a stable key/order policy and conflicts are explicit.
  - **Acceptance criteria** Identical replay and independent historical data produce the expected member identities; conflicting content cannot rewrite the old group.
  - **Required test scenarios** Zero inputs, duplicate key, invalid descriptor, excessive size, and concurrent same-group submissions. Failure cases FS-001.
  - **Design questions** What is identity compared to equality for each member? How do you preserve deterministic order when upstream listing is unstable?
  - **Primary sources** [Airflow mapped tasks](https://airflow.apache.org/docs/apache-airflow/stable/authoring-and-scheduling/dynamic-task-mapping.html) · [MapReduce original paper](https://research.google/pubs/mapreduce-simplified-data-processing-on-large-clusters/).
  - **Review focus** Inspect run scoping, duplicate handling, and canonical descriptor claims.
  - **Definition of Done** Submit representative acceptance fixtures and key/order contract.
  - **Traceability** FR-001.

## Phase 3 — User Story 2 (P2)

Interrupt materialization and one mapped attempt independently; verify durable staged count, final exact membership, and attempt histories.

### T002 — Recover staged expansion and publish exact membership
- [ ] T002 [US2] Establish a recoverable expansion boundary with bounded materialization and one visibility decision.
  - **Dependencies** T001.
  - **Reproduce** Insert 10,000 mapped instances one row per round trip and time it. Kill the scheduler halfway and observe a partial, dispatchable expansion.
  - **Evaluate** Measure batch insert, multi-row `INSERT` and `COPY` throughput, and the cost of the staged-publication step.
  - **Problem and context** A scheduler may die halfway through a file list while a peer tries to expand the same group.
  - **Learning objectives** Chunked persistence, authoritative progress, uncertain commit, concurrency-safe publication.
  - **Constraints and invariants** Unpublished mappings cannot execute or satisfy a dependent node. (INV-002, INV-003, INV-005).
  - **Expected behavior** Recovery realizes exactly the accepted membership and one observable publication.
  - **Acceptance criteria** Interrupt and replay a 10,000-member group with two scheduler participants and reconstruct the expected count of unique visible children.
  - **Required test scenarios** Crash after chunk commit before acknowledgement; pre-publication crash; second scheduler claiming the same expansion. Failure cases FS-002.
  - **Design questions** What progress is derived and what is authoritative? How do you distinguish committed partial work from fully visible work?
  - **Primary sources** [Airflow mapped tasks](https://airflow.apache.org/docs/apache-airflow/stable/authoring-and-scheduling/dynamic-task-mapping.html) · [PostgreSQL transaction isolation](https://www.postgresql.org/docs/18/transaction-iso.html) · [PostgreSQL query plans](https://www.postgresql.org/docs/18/using-explain.html).
  - **Review focus** Check stale and competing transactions and absence of premature readiness.
  - **Definition of Done** Provide the publication contract, failure timeline, and exact-member evidence.
  - **Traceability** FR-002, NFR-001, SC-001.

### T003 — Admit large mappings under existing limits
- [ ] T003 [US2] Apply bounded scheduling passes, workflow bounds, and weighted resource reservation to mapped tasks.
  - **Dependencies** T002.
  - **Reproduce** Load all 10,000 mapped instances into one scheduler pass and watch pass duration and heap explode, using SPEC-003 tools.
  - **Evaluate** Compare keyset-paginated passes against pass latency and fairness to other runs.
  - **Problem and context** Publishing thousands of children increases work discovery pressure and may crowd out ordinary requests.
  - **Learning objectives** Backpressure, admission fairness, keyset pagination, bounded runtime overhead.
  - **Constraints and invariants** Keep worker capacity and task admission independent of published member count. (INV-004, INV-005).
  - **Expected behavior** Only admissible children execute and work per scheduling pass remains within the configured bounds.
  - **Acceptance criteria** Demonstrate the configured bounds during one full 10,000-item mapping and concurrent ordinary work.
  - **Required test scenarios** Full weighted pool, busy worker, available ordinary capacity, and competing large groups. Failure cases FS-003.
  - **Design questions** What should be paged? How can heap use or query work grow even if active-task count is bounded?
  - **Primary sources** [Airflow mapped tasks](https://airflow.apache.org/docs/apache-airflow/stable/authoring-and-scheduling/dynamic-task-mapping.html) · [PostgreSQL transaction isolation](https://www.postgresql.org/docs/18/transaction-iso.html) · [PostgreSQL query plans](https://www.postgresql.org/docs/18/using-explain.html).
  - **Review focus** Inspect task reservation lifetime and measured pass and heap budgets.
  - **Definition of Done** Show the declared bounds, fixture and measured resource evidence without claiming a general capacity result.
  - **Traceability** FR-003, NFR-001, SC-002.

### T004 — Retry mapped items with independent attempt histories
- [ ] T004 [US2] Integrate mapped Task Instances with existing attempt and cancellation ownership.
  - **Dependencies** T003.
  - **Reproduce** Retry one failed mapped item by re-running the whole group, and observe successful siblings re-executing.
  - **Evaluate** Record attempt-history growth per item under repeated failure.
  - **Problem and context** Partial failures are routine when many files are processed. Retrying the group would duplicate sibling work.
  - **Learning objectives** Attempt lineage, stale ownership, idempotent completion, cancellation propagation.
  - **Constraints and invariants** Retry preserves mapped identity and leaves unrelated results unchanged. (INV-003, INV-004).
  - **Expected behavior** Per-item retry and cancellation respect ordinary resource release and epoch rules.
  - **Acceptance criteria** Retry one failed item without duplicate siblings or stale outcome application.
  - **Required test scenarios** Fail one member, delayed completion from former owner, cancellation racing completion, other members already terminal. Failure cases FS-004.
  - **Design questions** Which identities travel through the worker contract? Does cancellation affect an active attempt, the mapped group, or both?
  - **Primary sources** [Airflow mapped tasks](https://airflow.apache.org/docs/apache-airflow/stable/authoring-and-scheduling/dynamic-task-mapping.html) · [PostgreSQL transaction isolation](https://www.postgresql.org/docs/18/transaction-iso.html).
  - **Review focus** Inspect scope of history mutation and compare upstream release-once behavior.
  - **Definition of Done** Provide attempt and resource observations before and after injected races.
  - **Traceability** FR-004, SC-003.

## Phase 4 — User Story 3 (P3)

Compare empty, fully successful, and terminal partial-failure manifests with a reference oracle for expected readiness and output.

### T005 — Evaluate reduction with bounded result access
- [ ] T005 [US3] Expose a run-scoped downstream result policy and validate empty, failed and successful groups.
  - **Dependencies** T004.
  - **Reproduce** Compute the reduction by loading every mapped output into a `List` and observe heap growth with 10,000 outputs. Make it ready before expansion is sealed.
  - **Evaluate** Compare a streaming or incremental aggregate with a full load, using SPEC-003 memory measurement.
  - **Problem and context** A reducer cannot infer readiness from some observed results or retain arbitrary fan-out in memory.
  - **Learning objectives** Fan-in, derived counts, bounded aggregation, deterministic output.
  - **Constraints and invariants** Reduction consumes only the published group and its declared terminal result policy. (INV-002, INV-003, INV-005).
  - **Expected behavior** Every definitive group reaches the applicable reduction decision once logically.
  - **Acceptance criteria** Match expected outcomes for empty, success, permanently failed, and canceled groups, while bounds hold for large groups.
  - **Required test scenarios** Out-of-order result arrival, duplicate completion, empty set, permanent child failure, canceled group. Failure cases FS-004, FS-005.
  - **Design questions** Which reductions are order-independent? How do you detect a terminally impossible dependency without conflating it with missing evidence?
  - **Primary sources** [Airflow mapped tasks](https://airflow.apache.org/docs/apache-airflow/stable/authoring-and-scheduling/dynamic-task-mapping.html) · [MapReduce original paper](https://research.google/pubs/mapreduce-simplified-data-processing-on-large-clusters/) · [PostgreSQL query plans](https://www.postgresql.org/docs/18/using-explain.html).
  - **Review focus** Check reduction policy, logical uniqueness and bounded reads, including degraded paths.
  - **Definition of Done** Document oracle results and the measured input-read and summary bounds.
  - **Traceability** FR-005, NFR-001, SC-004.

### T006 — Verify mapping across historical runs and traceability
- [ ] T006 [US3] Exercise the complete mapped workload across two historical runs and add minimal diagnostics.
  - **Dependencies** T005.
  - **Reproduce** Run two historical runs of a mapped workflow concurrently and look for any shared mutable state between them.
  - **Evaluate** Check metric and log cardinality at 10,000 items using SPEC-010 T006 rules.
  - **Problem and context** Operationally indistinguishable groups and runs make retries and capacity regressions hard to diagnose.
  - **Learning objectives** Run isolation, workload observability, diagnostic cardinality, cross-feature validation.
  - **Constraints and invariants** Use bounded metric labels and preserve run/mapping identity in logs or diagnostic records. (INV-001, INV-003, INV-005).
  - **Expected behavior** Operators can distinguish group membership, attempts, admission and reduction outcomes across runs.
  - **Acceptance criteria** Two historical runs on one definition produce independent member sets and correct isolated counts.
  - **Required test scenarios** Overlapping historical runs with different file manifests, re-observation of one run, peer scheduler recovery. Failure cases FS-001, FS-002, FS-005.
  - **Design questions** What low-cardinality metric signals stalled expansion? Which concrete identities belong in a diagnostic event rather than a metric label?
  - **Primary sources** [Airflow mapped tasks](https://airflow.apache.org/docs/apache-airflow/stable/authoring-and-scheduling/dynamic-task-mapping.html) · [PostgreSQL transaction isolation](https://www.postgresql.org/docs/18/transaction-iso.html) · [Designing Data-Intensive Applications](https://dataintensive.net/).
  - **Review focus** Compare durable identities and metrics, then verify cross-feature assumptions at the revalidation gate.
  - **Definition of Done** Submit two-run evidence, failure timeline and scope/compatibility observations.
  - **Traceability** FR-006, NFR-002, SC-005.

## Dependencies & Execution Order

| Task | Prerequisites | Coverage |
| --- | --- | --- |
| T001 | SPEC-014, SPEC-011, SPEC-013 | FR-001, INV-001, FS-001 |
| T002 | T001 | FR-002, NFR-001, INV-002, INV-003, INV-005, SC-001, FS-002 |
| T003 | T002 | FR-003, NFR-001, INV-004, INV-005, SC-002, FS-003 |
| T004 | T003 | FR-004, INV-003, INV-004, SC-003, FS-004 |
| T005 | T004 | FR-005, NFR-001, INV-002, INV-003, INV-005, SC-004, FS-004, FS-005 |
| T006 | T005 | FR-006, NFR-002, INV-001, INV-003, INV-005, SC-005, FS-001, FS-002, FS-005 |

## Implementation Strategy

Finish frozen membership and partial recovery first. Validate ordinary resource and attempt semantics before exposing reduction. Use real storage evidence at scale. File payloads stay behind SPEC-014 artifact references; the mapped collection itself is a SPEC-014 task output. Run the feature evidence and review before the maintainer approves the task. Report hypotheses and measurements separately.

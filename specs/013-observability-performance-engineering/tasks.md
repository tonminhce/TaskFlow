# Tasks — Observability and Performance Engineering

**Feature** `SPEC-013`

**Inputs** [Specification](spec.md), [plan](plan.md), [research](research.md), [behavioral contracts](contracts/behavior.md), and [quickstart](quickstart.md).

**Paths** Start from existing flow-concurrency and runtime boundaries introduced by completed specs. Approve any isolated benchmark dependencies and their activation scope separately. Evidence belongs with the task review. Existing module boundaries and filenames are revalidated upon activation.

## Phase 1 — Setup and foundation

Confirm [SPEC-008](../008-distributed-workers-execution-api/spec.md), [SPEC-009](../009-timetables-scheduling-backfill/spec.md), [SPEC-010](../010-dynamic-task-mapping/spec.md), [SPEC-011](../011-deferrable-tasks-trigger-engine/spec.md), [SPEC-012](../012-artifact-storage-data-processing/spec.md) against actual contracts. Verify JDK 25 and the current wrapper. The implementation task list starts with T001.

## Phase 2 — User Story 1 (P1)

Trace a generated workflow through a capacity bottleneck and a stale attempt using existing state and application-side observations.

### T001 — Define measurement and workload evidence
- [ ] T001 [US1] Specify the data populations, timing boundaries, independent oracles and environment metadata used for comparisons.
  - **Dependencies** SPEC-008, SPEC-009, SPEC-010, SPEC-011, SPEC-012 prerequisite gate.
  - **Problem and context** Percentiles or throughput become incomparable when variants hide rejected work or use different clocks and resource bounds.
  - **Learning objectives** Clock domains, offered load, outcome denominators, percentiles, experimental controls.
  - **Constraints and invariants** Use a comparable measurement scope and explicit degraded data handling. (INV-002, INV-003).
  - **Expected behavior** Every signal has units, observation point, outcome inclusion, resource budget and correctness criterion.
  - **Acceptance criteria** Produce a protocol that rejects a comparison with mixed clocks or differing accepted work populations.
  - **Required test scenarios** Clock skew, saturation, missing samples, repeated retries overriding logical success counts. Failure cases FS-002.
  - **Design questions** How would you remove coordinated omission from an experiment? Which result class legitimately shares a latency histogram?
  - **Primary sources** [Java 25 elapsed-time contract](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/lang/System.html#nanoTime()) · [Prometheus metric and label naming](https://prometheus.io/docs/practices/naming/).
  - **Review focus** Check the proposed sample definitions and document assumptions before measuring.
  - **Definition of Done** Submit the workload/metrics protocol and examples that qualify or invalidate a comparison.
  - **Traceability** FR-002, NFR-003.

### T002 — Expose observable lifecycle and capacity signals
- [ ] T002 [US1] Strengthen timing, rejection, retry, recovery and capacity observations at existing runtime boundaries.
  - **Dependencies** T001.
  - **Problem and context** Without distinct phase signals an operator cannot tell stalled scheduling from slow execution or delayed recovery.
  - **Learning objectives** Structured events, cardinality, observability health, queue delay analysis.
  - **Constraints and invariants** Telemetry remains observational. Verify degraded emission and avoid secret and unbounded label dimensions. (INV-001, INV-003).
  - **Expected behavior** Operators distinguish backlog, execution time, ownership change, retry and saturation at measurable boundaries.
  - **Acceptance criteria** Demonstrate correlation for saturation and stale ownership without unbounded labels or changes to durable decisions.
  - **Required test scenarios** Sink unavailable, full pool, timeout, duplicate completion, and retry after acknowledgement loss. Failure cases FS-001, FS-002.
  - **Design questions** Where is the authoritative outcome observable? What fields belong in correlation events rather than metrics?
  - **Primary sources** [Java 25 JDK Flight Recorder API](https://docs.oracle.com/en/java/javase/25/docs/api/jdk.jfr/module-summary.html) · [Java 25 elapsed-time contract](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/lang/System.html#nanoTime()) · [Prometheus metric and label naming](https://prometheus.io/docs/practices/naming/).
  - **Review focus** Check diagnostics for misleading missing-data or recovery behavior and measure observation overhead.
  - **Definition of Done** Provide representative events, phase metrics and a healthy/degraded comparison.
  - **Traceability** FR-001, FR-002, NFR-002, SC-001.

## Phase 3 — User Story 2 (P2)

Run one JVM experiment and one scheduler database experiment on repeated deterministic datasets and check correctness before judging results.

### T003 — Measure an equivalent JVM microbenchmark
- [ ] T003 [US2] Compare an educational and a JDK primitive, and two comparable dependency readiness approaches. Use separate repeatable fixtures and reuse equivalent predecessor evidence.
  - **Dependencies** T002.
  - **Problem and context** Short ad hoc timings commonly measure startup, fixture generation or JIT effects rather than the operation.
  - **Learning objectives** JMH, warmup, forks, independent samples, contention, semantic equivalence.
  - **Constraints and invariants** Match queue, rejection, ordering and resource policy for concurrency comparisons. Report unequal behavior separately. (INV-002, INV-003).
  - **Expected behavior** Repeated runs produce scoped comparisons with evidence and confounders.
  - **Acceptance criteria** Reproduce two comparable variants for each investigation, with at least one isolated microbenchmark and independent logical equivalence checks.
  - **Required test scenarios** Warm versus cold sample, full or empty queue, high contention, mismatch in acceptance or delivery guarantees. Failure cases FS-002.
  - **Design questions** What exactly executes in the timed region? Are compiler elimination and benchmark fixtures representative?
  - **Primary sources** [OpenJDK JCStress](https://github.com/openjdk/jcstress) · [OpenJDK JMH](https://github.com/openjdk/jmh) · [Java 25 elapsed-time contract](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/lang/System.html#nanoTime()).
  - **Review focus** Examine harness isolation, controlled variants and outcome measurement.
  - **Definition of Done** Submit commands, samples, validity checks and the narrowed interpretation.
  - **Traceability** FR-003, NFR-003, SC-002.

### T004 — Evaluate a concurrent outcome with JCStress
- [ ] T004 [US2] Design and run a targeted stress experiment with justified allowed and forbidden outcomes.
  - **Dependencies** T003.
  - **Problem and context** A race can be too rare to show under integration tests or example performance workloads.
  - **Learning objectives** Java Memory Model, happens-before, stress-test outcome classifications and evidence limits.
  - **Constraints and invariants** Stress observations complement design reasoning and targeted reproducible concurrency tests. (INV-002, INV-004).
  - **Expected behavior** An outcome matrix reflects the applicable Java Memory Model and proposed contract.
  - **Acceptance criteria** Explain each observed or permitted outcome, and classify violations without treating a lack of observed failures as proof.
  - **Required test scenarios** Contested publication or ownership, schedule-dependent mixed observation, stress across more than one run configuration where feasible. Failure cases FS-002.
  - **Design questions** Which Java Memory Model edges make an outcome disallowed? Does the observation code add synchronization that masks the tested race?
  - **Primary sources** [OpenJDK JCStress](https://github.com/openjdk/jcstress) · [OpenJDK JMH](https://github.com/openjdk/jmh) · [Java SE 25 JLS Threads and Locks](https://docs.oracle.com/javase/specs/jls/se25/html/jls-17.html).
  - **Review focus** Inspect outcome classes and the reasoning behind testing overhead and observations.
  - **Definition of Done** Submit a literature-backed outcome matrix and observations for review.
  - **Traceability** FR-004, NFR-003, SC-002.

### T005 — Profile execution models under bounded resources
- [ ] T005 [US2] Compare platform thread and virtual thread modes for controlled CPU and blocking-I/O applications.
  - **Dependencies** T002.
  - **Problem and context** A lower application thread count might improve memory use and still be constrained by CPU or backend resources.
  - **Learning objectives** JFR, scheduling, allocation, carrier and platform threads, I/O saturation.
  - **Constraints and invariants** Use equal resource and correctness constraints. No whole-system claim follows from a single profile. (INV-002, INV-003).
  - **Expected behavior** Profile observations explain which signal correlates with measured throughput or tail latency for the assigned load.
  - **Acceptance criteria** Report both workload classes with profiles, offered demand and limits, and account for one throughput or latency difference.
  - **Required test scenarios** CPU saturation, blocked I/O, external connection limit, overload and recovery. Failure cases FS-001, FS-002.
  - **Design questions** How do you tell downstream resource saturation from executor starvation? What could explain an apparent reduction in work per task?
  - **Primary sources** [Java 25 JDK Flight Recorder API](https://docs.oracle.com/en/java/javase/25/docs/api/jdk.jfr/module-summary.html) · [Java 25 jcmd](https://docs.oracle.com/en/java/javase/25/docs/specs/man/jcmd.html) · [Java 25 Virtual Threads](https://docs.oracle.com/en/java/javase/25/core/virtual-threads.html).
  - **Review focus** Compare resource guard equivalence and distinguish profile correlation from causal support.
  - **Definition of Done** Submit reproducible configuration, profile notes, measurements and bounded conclusions.
  - **Traceability** FR-005, NFR-003, SC-003.

### T006 — Compare database and multi-scheduler costs
- [ ] T006 [US2] Measure throughput and database pressure across repeated scheduler, batch, index and admission-policy comparisons.
  - **Dependencies** T002.
  - **Problem and context** Additional schedulers and wider batches can increase contention and pressure rather than reducing queue delay.
  - **Learning objectives** Explain plans, composite or partial indexes, lock waits, connection saturation, bloat, maintenance and transaction duration.
  - **Constraints and invariants** Use disposable data and maintain logical claim and weighted resource invariants. (INV-002, INV-003, INV-004, INV-005).
  - **Expected behavior** Report changes across a realistic history distribution with scheduler, CPU, connection, storage and correctness context.
  - **Acceptance criteria** Compare one and multiple schedulers, at least two values for batch size and index choice, and two admission policies. Vary each independently where practical and record retention or vacuum observations in repeated trials.
  - **Required test scenarios** Contention near resource limits, sustained history growth, connection exhaustion, rollback or deadlock case and restart. Failure cases FS-003.
  - **Design questions** Which read improvements cost writes or prolong locks? What evidence suggests vacuuming, partitioning or an index is worth further evaluation?
  - **Primary sources** [PostgreSQL Using EXPLAIN](https://www.postgresql.org/docs/18/using-explain.html) · [PostgreSQL cumulative statistics](https://www.postgresql.org/docs/18/monitoring-stats.html) · [PostgreSQL routine vacuuming](https://www.postgresql.org/docs/18/routine-vacuuming.html).
  - **Review focus** Inspect storage and scheduling data distribution, execution-performing analysis safety and competing explanations.
  - **Definition of Done** Supply plans, counter/latency samples, known confounders and proof no logical capacity invariant regressed.
  - **Traceability** FR-006, NFR-001, NFR-003, SC-004.

## Phase 4 — User Story 3 (P3)

Start a mixed run from known data and inject fault scenarios with independent correctness observations before and after.

### T007 — Exercise mixed workloads and recover from faults
- [ ] T007 [US3] Run the reference scale workloads together and capture failures and healthy recovery evidence.
  - **Dependencies** T004, T005, T006.
  - **Problem and context** Queueing, storage and observed readiness interact under mixed workloads; benchmarks of one phase can miss failures in another.
  - **Learning objectives** End-to-end design evidence, fault timing, throughput and tail behavior, recovery measurement.
  - **Constraints and invariants** Use independent observations for durable state authority and retain omitted/rejected workload counts. (INV-001, INV-002, INV-004, INV-005).
  - **Expected behavior** Bounded history, mapping, wait and artifact workflows show their distinct failure and recovery behavior.
  - **Acceptance criteria** Exercise the full mixed fixture with scheduler/worker stoppage, database disruption and a slow external provider while validating safety, conditional progress and resource bounds.
  - **Required test scenarios** Mapped expansion stall, backfill saturation, in-flight artifact interruption, triggerer restart, stale completion, database outage. Failure cases FS-001, FS-003, FS-004.
  - **Design questions** What marks recovery in each phase? Are observer and target machine failures distinguishable?
  - **Primary sources** [Java 25 JDK Flight Recorder API](https://docs.oracle.com/en/java/javase/25/docs/api/jdk.jfr/module-summary.html) · [PostgreSQL Using EXPLAIN](https://www.postgresql.org/docs/18/using-explain.html) · [PostgreSQL cumulative statistics](https://www.postgresql.org/docs/18/monitoring-stats.html) · [PostgreSQL routine vacuuming](https://www.postgresql.org/docs/18/routine-vacuuming.html).
  - **Review focus** Check reproducibility and causal timelines, independent oracle outcomes and benchmark limitations.
  - **Definition of Done** Submit fault timelines, counts, boundedness evidence and sample distributions.
  - **Traceability** FR-007, NFR-001, NFR-002, NFR-003, SC-005.

### T008 — Defend an optimization or retain the baseline
- [ ] T008 [US3] Review evidence across layers and record a measured, reversible optimization or a baseline decision.
  - **Dependencies** T007.
  - **Problem and context** Changes that raise throughput while worsening errors, tail latency or correctness need explicit trade-off reasoning.
  - **Learning objectives** Evidence-driven ADRs, causal skepticism, regression gates, scope of claims.
  - **Constraints and invariants** Keep measured outcomes separate from expectations and derive no universal target from one environment. (INV-002, INV-003, INV-004, INV-005).
  - **Expected behavior** A selected change has comparable results, applicable correctness tests and rollback/revisit criteria, or the baseline remains for documented reasons.
  - **Acceptance criteria** Reproduce one before/after or baseline-retention decision under equal workload and review all critical invariants.
  - **Required test scenarios** Marginal improvement within variance, faster but unfair scheduling, transient telemetry loss, non-reproducible difference. Failure cases FS-001, FS-002, FS-003, FS-004.
  - **Design questions** What evidence would reverse your decision? Which measurements are observational and which comparisons warrant a causal claim?
  - **Primary sources** [Java 25 JDK Flight Recorder API](https://docs.oracle.com/en/java/javase/25/docs/api/jdk.jfr/module-summary.html) · [PostgreSQL Using EXPLAIN](https://www.postgresql.org/docs/18/using-explain.html) · [Prometheus metric and label naming](https://prometheus.io/docs/practices/naming/) · [PostgreSQL cumulative statistics](https://www.postgresql.org/docs/18/monitoring-stats.html) · [PostgreSQL routine vacuuming](https://www.postgresql.org/docs/18/routine-vacuuming.html).
  - **Review focus** Require provenance, uncertainty, exclusions and a clear policy for inconsistent results.
  - **Definition of Done** Provide the final evidence report and a maintainer review against the stated scope and rollback plan.
  - **Traceability** FR-008, NFR-001, NFR-003, SC-005.

## Dependencies & Execution Order

| Task | Prerequisites | Coverage |
| --- | --- | --- |
| T001 | SPEC-008, SPEC-009, SPEC-010, SPEC-011, SPEC-012 | FR-002, NFR-003, INV-002, INV-003, FS-002 |
| T002 | T001 | FR-001, FR-002, NFR-002, INV-001, INV-003, SC-001, FS-001, FS-002 |
| T003 | T002 | FR-003, NFR-003, INV-002, INV-003, SC-002, FS-002 |
| T004 | T003 | FR-004, NFR-003, INV-002, INV-004, SC-002, FS-002 |
| T005 | T002 | FR-005, NFR-003, INV-002, INV-003, SC-003, FS-001, FS-002 |
| T006 | T002 | FR-006, NFR-001, NFR-003, INV-002, INV-003, INV-004, INV-005, SC-004, FS-003 |
| T007 | T004, T005, T006 | FR-007, NFR-001, NFR-002, NFR-003, INV-001, INV-002, INV-004, INV-005, SC-005, FS-001, FS-003, FS-004 |
| T008 | T007 | FR-008, NFR-001, NFR-003, INV-002, INV-003, INV-004, INV-005, SC-005, FS-001, FS-002, FS-003, FS-004 |

## Implementation Strategy

Start with measurable correctness and trustworthy telemetry. Establish JVM and database comparisons independently, then combine with mixed-world failure tests and make a documented optimization decision. Run the feature evidence and review before the maintainer approves the task. Report hypotheses and measurements separately.

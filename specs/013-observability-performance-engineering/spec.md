# Feature Specification — Observability and Performance Engineering

**Feature** `SPEC-013` · `013-observability-performance-engineering`

**Created** 2026-12-03

**Status** Prepared for manual work after prerequisite review

**Input** [Roadmap SPEC-013](../../docs/ROADMAP.md#spec-013--observability-and-performance-engineering). Make operational bottlenecks and recovery behavior observable and quantify trade-offs with correctness-gated experiments.

## Problem and learning objectives

A shared PostgreSQL scheduler handles current reporting and historical runs while workers execute CPU tasks, wait for external data, map 10,000 inputs, and publish gigabyte artifacts. A single throughput number hides rejection, tail latency, lock contention, recovery delay, and heap pressure. Earlier features expose local evidence for their own requirements. This specification combines it into comparable experiments.

- Define operational metrics from transition boundaries and distinct clock domains.
- Use JFR for profiling, JMH for comparable JVM microbenchmarks, JCStress for targeted memory-model questions, and integration/load tests for distributed behavior.
- Interpret PostgreSQL plans, lock waits, connections, indexes, batch sizes, dead tuples, retention and maintenance evidence.
- Evaluate optimizations with reproducible experiments, competing explanations, and invariant-preserving results.

## Scope

Progressive diagnostics in existing boundaries and isolated, human-authored correctness and performance experiments spanning local execution and full distributed workload scenarios. All experimental budgets are tied to stated hardware, topology, fixtures and correctness conditions.

### Non-goals

Production service-level promises, benchmark numbers without measured data, an observability platform by default, and altering execution correctness solely to raise throughput.

## User Scenarios & Testing

### User Story 1 — Explain an observed bottleneck (P1)

An operator separates scheduler lag, capacity wait, task execution, retries, and recovery without exposing user payloads or constructing unbounded time-series dimensions.

**Why this priority** Operational reasoning depends on trustworthy clocks and correctly classified admission and completion.

**Independent test** Trace a generated workflow through a capacity bottleneck and a stale attempt using existing state and application-side observations.

**Acceptance scenarios**

1. Given accepted and rejected work under load, when metrics are inspected, then scheduling lag, waiting while queued, task execution, and rejection are distinguishable.
2. Given clock drift or missing telemetry, when a report shows cross-process timings, then each measurement is marked as supported, estimated, or unavailable with its clock provenance.

### User Story 2 — Compare concurrency and database choices (P2)

A maintainer wants to compare queue/implementation variants, execution models, graph traversal, and database configurations under equivalent workloads.

**Why this priority** Controlled comparisons reveal trade-offs without hiding safety regressions.

**Independent test** Run one JVM experiment and one scheduler database experiment on repeated deterministic datasets and check correctness before judging results.

**Acceptance scenarios**

1. Given two execution designs with the same work and correctness obligations, when benchmarks run, then throughput and tail latency are reported with variance and resource limits.
2. Given an alternate query plan or batch size improves one stage, when tested with multi-scheduler contention, then effects on fairness, task claims and global pool correctness are visible.

### User Story 3 — Practice failure diagnosis at data-intensive scale (P3)

A learner diagnoses the saturation and recovery behavior of a workflow that mixes history, mapping, deferral and large artifacts.

**Why this priority** A narrow microbenchmark cannot show failures or recovery in a large workflow.

**Independent test** Start a mixed run from known data and inject fault scenarios with independent correctness observations before and after.

**Acceptance scenarios**

1. Given a delay, crash or storage problem under load, when it is reproduced and recovered, then evidence distinguishes the failed boundary and quantifies recovery using declared start and end events.
2. Given a proposed change alters speed but breaks an invariant or lacks enough comparable data, when a review is produced, then its correctness gate or uncertainty is part of the finding.

### Edge cases and failure scenarios

- Warmup bias, operational load generation slower than offered rate, queue coordinated omission of slow or rejected work, and percentiles calculated over incompatible populations.
- Clock skew or unit mismatch across processes, low sample count, missing or retried statuses, and cardinality growth.
- JDBC pool exhaustion, deadlock, lock contention, changed plans, autovacuum or retention effects.
- Scheduler or worker termination, stale owner, timeout mid-transfer, large expanded group and trigger backlog during mixed work.

See the [failure scenarios](failure-scenarios.md) for the initial state, failure point, expected outcome, recovery condition, and validation.

## Requirements

### Functional requirements

- **FR-001** The runtime MUST expose observations for scheduled or eligible time, admission, execution, terminal publication, retry/rejection, and recovery within available state boundaries. Operators MUST be able to distinguish schedule backlog, resource saturation, and execution delay.
- **FR-002** Telemetry MUST document units, denominators, timing boundaries, and sample inclusion. Use clocks comparable for elapsed durations and mark missing/estimated cross-process timings. Avoid unbounded metric dimensions, secret fields and full task payloads.
- **FR-003** The maintainer MUST compare an educational concurrency component against a JDK equivalent and compare at least two dependency readiness strategies at identical logical outcomes. Reuse comparable predecessor experiments where evidence is retained. Create at least one reproducible microbenchmark and give both comparisons a baseline, scenario and uncertainty record.
- **FR-004** The maintainer MUST create one JCStress experiment for an identified possible publication or ownership interleaving and describe allowed/forbidden outcomes against the Java Memory Model. A performance run MUST NOT substitute for correctness evidence.
- **FR-005** The maintainer MUST compare platform threads and virtual threads under CPU-bound and blocking-I/O loads with the same resource/admission policies. Inspect execution profiles and explain workload-specific constraints rather than reporting universal rankings.
- **FR-006** The maintainer MUST compare at least two scheduler counts, two batch sizes, two index choices, and two resource admission policies under representative durable workload. Change one factor per comparison where practical. Record connection use, lock waits, transaction duration, explain plans, and relevant history or vacuum effects.
- **FR-007** The maintainer MUST exercise a mixed multi-stage load with accepted and rejected work, bounded backfill, mapping, deferred tasks, and artifact transfers. Inject process, database and provider fault windows with observable progress and safety checks.
- **FR-008** Performance conclusions MUST include the resource budgets, raw samples, frequencies, correctness applies-to scope, known confounders and rollback or revisit rationale. Optimization changes MUST preserve the approved contracts in all tested scenarios.

### Non-functional requirements

- **NFR-001** Use an isolated, disposable test environment for destructive timing or fault experiments. Declare the environment and workload seed before experiments. Do not run mutation or EXPLAIN ANALYZE exercises against production data.
- **NFR-002** Instrumentation MUST have a measured or explicitly unknown overhead and degraded mode. Its failure MUST preserve execution and durable control-plane decisions.
- **NFR-003** A report MUST separate JVM microbenchmarks, stress outcomes, profiler observations, and distributed load measurements. State scope and comparative methodology for every quantitative claim.

### Key entities

- **Lifecycle observation** One structured fact about a transition, denial, or relevant resource.
- **Workload fixture** Deterministic task, dependency, byte or history pattern for one experiment.
- **Measurement run** Recorded test of a hypothesis and variant/configuration.
- **Acceptance oracle** Independent assertion about observed logical contracts and counts.
- **Evidence report** Reviewable conclusion, alternatives, unknowns and follow-up.

See the [conceptual model](data-model.md) and [behavioral contracts](contracts/behavior.md).

### Correctness invariants

| ID | Type | Property | Evidence |
| --- | --- | --- | --- |
| INV-001 | Safety | Telemetry emission cannot authorize or duplicate workflow decisions. Missing data means unknown per the declared measure. | Disable the telemetry sink and rerun authority and lifecycle checks. |
| INV-002 | Safety | Comparison populations share the declared correctness contract and record outcome, rejection and workload denominators. | Run withheld baseline tests, saturation and a fixed input oracle across variants. |
| INV-003 | Safety | Confirmed reports include only resource and timing claims supported by measured and correctly scoped evidence. | Review sample sets, duration boundaries, units, clock domains and excluded runs. |
| INV-004 | Safety | Safety and resource invariants remain true during fault testing and under any proposed optimization. | Check project invariants across crash and replay scenarios with independent observations. |
| INV-005 | Liveness | Given restored dependencies, available capacity and progressing inputs, a stalled workflow becomes diagnosable and progresses within its measured scenario. | Observe recovery after infrastructure faults and preserve reason codes when conditions for progress are unmet. |

### Project invariant mapping

- **INV-001** Instrumentation equivalence. [Project invariant 012](../../docs/architecture/INVARIANTS.md#inv-012).
- **INV-002** Comparable workloads. [Project invariant 012](../../docs/architecture/INVARIANTS.md#inv-012).
- **INV-003** Scoped evidence. [Project invariant 012](../../docs/architecture/INVARIANTS.md#inv-012).
- **INV-004** Correctness under faults and optimization. [Project invariant 001](../../docs/architecture/INVARIANTS.md#inv-001) · [Project invariant 002](../../docs/architecture/INVARIANTS.md#inv-002) · [Project invariant 005](../../docs/architecture/INVARIANTS.md#inv-005) · [Project invariant 006](../../docs/architecture/INVARIANTS.md#inv-006) · [Project invariant 007](../../docs/architecture/INVARIANTS.md#inv-007) · [Project invariant 010](../../docs/architecture/INVARIANTS.md#inv-010) · [Project invariant 011](../../docs/architecture/INVARIANTS.md#inv-011) · [Project invariant 012](../../docs/architecture/INVARIANTS.md#inv-012).
- **INV-005** Observed conditional progress. [Project invariant 008](../../docs/architecture/INVARIANTS.md#inv-008) · [Project invariant 012](../../docs/architecture/INVARIANTS.md#inv-012).

## Success Criteria

### Measurable outcomes

- **SC-001** Use traces and metrics from at least one saturation and one stale-owner scenario to identify timing boundaries and reasons without secrets or unbounded labels.
- **SC-002** Show reproducible custom/JDK and dependency-readiness comparisons plus one JCStress investigation, showing equivalent semantics or explaining an invalid comparison.
- **SC-003** Record platform versus virtual-thread comparisons for one CPU and one blocking-I/O fixture with comparable constraints, and explain at least one profile feature relevant to observed latency.
- **SC-004** Compare one and multiple schedulers, database access or batch variants, and resource admission policies against the same data, reporting resource trade-offs and validating all applicable invariants.
- **SC-005** Run the full mixed workload with documented scale, failure windows and retained measurement artifacts, then defend an optimization, rollback or retain-baseline decision.

## Assumptions and dependencies

**Dependencies** [SPEC-008](../008-distributed-workers-execution-api/spec.md), [SPEC-009](../009-timetables-scheduling-backfill/spec.md), [SPEC-010](../010-dynamic-task-mapping/spec.md), [SPEC-011](../011-deferrable-tasks-trigger-engine/spec.md), [SPEC-012](../012-artifact-storage-data-processing/spec.md).

- SPEC-008 through SPEC-012 provide the representative runtime capabilities. Earlier phase observability is reused and coherence checked rather than replaced with a new monitoring architecture.
- JMH and JCStress are isolated learning tools when this specification is activated. JFR and database diagnostic tools are observation mechanisms. No mandatory exporter, service or deployment follows from this document.
- One measured workload does not establish a performance target. Predeclare evidence conditions and report the actual environment, budgets, and any unavailable instrumentation.

## Clarifications

### Session 2026-12-03

- Latency is always attached to named endpoints, such as eligible-to-admitted, admitted-to-started, started-to-terminal, or fault-injected-to-recovery. Cross-process monotonic clocks are not subtracted.
- Count rejected, failed and canceled work separately from successful completions, even if a metric is specific to one outcome class.
- The optimization decision can retain the baseline, reject the comparison or identify an additional controlled experiment.

## Testing expectations and Definition of Done

Collect independent contract evidence before each benchmark and following any changes. Use controlled local JVM experiments, disposable database fixtures, repeated load trials, perturbation measurements and process-/network-level failure evidence. The maintainer authors the evidence and submits the design reasoning, failure outcomes, and applicable compatibility decisions for review. Only the maintainer approves completion.

## Prerequisites and reading

Know Java 25 memory ordering, profiling, database plans and lock contention, and the project-wide recovery model. Read metric naming guidance as a convention reference. [Java 25 JDK Flight Recorder API](https://docs.oracle.com/en/java/javase/25/docs/api/jdk.jfr/module-summary.html) · [Java 25 jcmd](https://docs.oracle.com/en/java/javase/25/docs/specs/man/jcmd.html) · [OpenJDK JCStress](https://github.com/openjdk/jcstress) · [OpenJDK JMH](https://github.com/openjdk/jmh) · [Java 25 elapsed-time contract](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/lang/System.html#nanoTime()) · [PostgreSQL Using EXPLAIN](https://www.postgresql.org/docs/18/using-explain.html) · [Prometheus metric and label naming](https://prometheus.io/docs/practices/naming/) · [PostgreSQL cumulative statistics](https://www.postgresql.org/docs/18/monitoring-stats.html) · [PostgreSQL routine vacuuming](https://www.postgresql.org/docs/18/routine-vacuuming.html) · [Java SE 25 JLS Threads and Locks](https://docs.oracle.com/javase/specs/jls/se25/html/jls-17.html) · [Java 25 Virtual Threads](https://docs.oracle.com/en/java/javase/25/core/virtual-threads.html).

# Feature Specification — JVM Runtime Laboratory

**Feature** `SPEC-003` · `003-jvm-runtime-laboratory`

**Prepared** 2026-12-05

**Status** Prepared for manual work after SPEC-002

**Input** [Roadmap SPEC-003](../../docs/ROADMAP.md#spec-003--jvm-runtime-laboratory-new). Added by the [curriculum review](../../docs/CURRICULUM_REVIEW.md) because JVM internals had no exercise.

## Problem and learning objectives

SPEC-015 will expand one run into 10,000 mapped tasks, and SPEC-017 will run
hundreds of runs at once. Before building any of that, you need to know what
your own objects cost, why the same code gets faster after a few seconds, when
the garbage collector pauses you, and whether a benchmark measures anything at
all. This feature uses the code you already wrote (the SPEC-001 queue and
counters, the SPEC-002 graph model) as the subject of experiments.

Learn object layout and headers, compressed oops and compact object headers
(JEP 519), boxing and collection overhead, JMH methodology and its failure modes,
tiered JIT compilation, inlining, megamorphic dispatch, escape analysis, garbage
collector designs and logs, false sharing and lock contention, and class
loading with metaspace.

## Reproduce first

1. Build a 1,000,000-task graph with your SPEC-002 model and observe heap usage
   far beyond the "data" size.
2. Write a naive JMH benchmark whose result is never used and observe an
   impossibly fast score.
3. Run an allocation-heavy loop and find the GC pauses in the log.
4. Put two hot counters in adjacent fields, update them from two threads, and
   observe the slowdown compared with padded counters.

## Scope

Measurement harnesses, benchmarks and written analysis. A production change to
SPEC-001 or SPEC-002 code is allowed only when a measurement justifies it, and
it must keep all existing tests green (Constitution II).

### Non-goals

Tuning for a specific deployment, comparing JVM vendors, native image, and
claims that generalize beyond the recorded machine.

## User Scenarios & Testing

### User Story 1 — Explain the memory footprint of a large definition (P1)

**Independent test** Measure retained size per task for two representations and
for different header and oop settings.

1. The maintainer can predict, then measure, bytes per task, and explain the difference.
2. The effect of `-XX:+UseCompactObjectHeaders` and of turning compressed oops off is measured and explained.

### User Story 2 — Produce a benchmark result you can defend (P2)

**Independent test** Show a broken benchmark and its corrected version side by side.

1. Dead-code elimination, constant folding, missing warm-up and a single fork
   are each demonstrated and corrected.
2. Results report mean, error, forks, iterations and environment.

### User Story 3 — Watch the JIT and the GC work (P3)

**Independent test** Correlate a benchmark score change with compilation and GC log events.

1. A call site's performance changes when it goes from monomorphic to megamorphic, and the compilation log shows why.
2. Under the same allocation workload, two collectors give different pause and throughput profiles, and the logs explain it.

### User Story 4 — Diagnose contention and class-loading costs (P4)

**Independent test** Profile a contended workload and a class-loader leak.

1. False sharing and monitor contention are visible in measurements and in JFR or async-profiler output.
2. Loading two versions of one class side by side works, and a leaked class loader shows growing metaspace.

## Requirements

### Functional requirements

- **FR-001** Measure the retained heap size of SPEC-002 definitions for at least
  two representations and three JVM flag configurations, with predictions recorded first.
- **FR-002** Provide JMH benchmarks for the SPEC-001 counter fixes (T011), the
  SPEC-001 queue against `ArrayBlockingQueue`, and one SPEC-002 graph query. Each
  must include a demonstrated broken variant.
- **FR-003** Demonstrate tiered compilation, inlining and a megamorphic call site
  with compilation logs, and demonstrate escape analysis removing an allocation.
- **FR-004** Compare at least two garbage collectors on one allocation workload
  using GC logs and JFR. Report pause distribution, allocation rate and throughput.
- **FR-005** Reproduce false sharing and monitor contention, and diagnose both
  with JFR or async-profiler.
- **FR-006** Load two versions of a class in separate class loaders, show their
  isolation, and reproduce and fix a class-loader leak.

### Nonfunctional requirements

- **NFR-001** Every reported number names the machine, OS, JDK build, flags,
  JMH settings, and sample variability. Do not compare numbers across machines.
- **NFR-002** Benchmarks live in a separate `flow-bench` module that production
  modules do not depend on. JMH and JOL are added at activation (Constitution VI).

### Invariants

| ID | Property | Evidence |
| --- | --- | --- |
| INV-001 | No optimization changes observable behavior. | All SPEC-001/002 tests pass before and after any optimization. |
| INV-002 | Every benchmark claim has a broken-variant control and an error estimate. | Review of benchmark sources and reports. |

## Success Criteria

- **SC-001** A written footprint model for definitions that predicts measurements within a stated tolerance.
- **SC-002** At least three JMH benchmarks with documented pitfalls avoided and results reported with error.
- **SC-003** Compilation and GC logs annotated to explain at least two observed performance changes.
- **SC-004** A contention diagnosis and a class-loader leak diagnosis with profiler evidence.

## Prior art

Airflow's scheduler is Python, so its costs differ. The analogous lesson is in
Airflow's tuning guide: database query cost, not CPU, bounds the scheduler
([research](../../docs/research/AIRFLOW_ARCHITECTURE.md)). This laboratory
establishes the JVM half of that picture so that SPEC-017 can attribute
latency correctly.

## Definition of Done

All tasks are demonstrated with recorded evidence, any production change keeps
tests green, and the maintainer approves completion.

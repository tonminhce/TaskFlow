# Feature Specification — Observability and Capacity Engineering

**Feature** `SPEC-017` · `017-observability-capacity-engineering`

**Created** 2026-12-03 · **Revised** 2026-12-05 (was SPEC-013. JMH, JCStress and JFR now arrive in SPEC-001 and SPEC-003, so this feature becomes a capacity-engineering capstone with tracing, queueing theory, history partitioning and chaos experiments)

**Status** Prepared for manual work after SPEC-012 through SPEC-016

**Input** [Roadmap SPEC-017](../../docs/ROADMAP.md#spec-017--observability-and-capacity-engineering)

## Problem and learning objectives

FlowEngine now spans a control plane, workers, a triggerer, a ledger service
and PostgreSQL. A single throughput number hides rejection, tail latency, lock
contention, recovery delay and heap pressure. A request that crosses four
processes cannot be explained by any one process's logs. This feature turns
the system into something you can operate and size: you define what "healthy"
means, trace work end to end, model the system as queues, and push it until it
breaks, while every experiment stays gated on correctness.

Learn RED and USE metrics, SLIs and SLOs with error budgets, distributed tracing
and context propagation (OpenTelemetry), clock domains across processes,
Little's law and utilization-latency curves, open versus closed load models and
coordinated omission, PostgreSQL partitioning and retention for history tables,
controlled fault injection, and evidence-based capacity planning.

## Reproduce first

1. Run a closed-loop load test against a stalling scheduler and observe a
   flattering p99. Then run an open-loop test at the same rate and observe the real tail (coordinated omission).
2. Add a metric labelled by run ID, run 100,000 runs, and watch memory and scrape time grow.
3. Follow one slow run across four processes using only logs, and record how long the diagnosis takes.
4. Grow `task_instance` history to tens of millions of rows and time a retention `DELETE`, its WAL volume and vacuum lag.

## Scope

Lifecycle metrics and SLOs across services, OpenTelemetry tracing for the
run → assignment → task → ledger path, a load generator with open and closed
models, a queueing model of the scheduler, history partitioning with retention,
a mixed workload with scheduled fault injection, and a capacity plan.

### Non-goals

Production SLO commitments, a hosted observability stack by default (a local
collector, Prometheus and Jaeger or Grafana via Compose are allowed when
activated), and changing correctness to raise throughput.

## User Scenarios & Testing

### User Story 1 — Define and watch service levels (P1)

An operator sees scheduling lag, queue wait, execution time, rejection and
recovery as bounded-cardinality metrics with SLOs and burn-rate alerts.

### User Story 2 — Explain one slow run end to end (P2)

A single trace shows where time went across the control plane, worker,
triggerer and ledger, with clock-domain caveats for cross-process timings.

### User Story 3 — Predict and measure saturation (P3)

A queueing model predicts where latency bends upward, and an open-loop load
test confirms or refutes it.

### User Story 4 — Keep history cheap (P4)

Partitioned history supports cheap retention, and the hot tables stay small.

### User Story 5 — Survive the mixed workload with faults (P5)

A mixed workload (daily runs, backfill, 10,000-item mapping, deferred waits,
gigabyte artifacts, payments) survives scheduled process, database and network
faults with invariants intact and measured recovery times.

## Requirements

- **FR-001** Expose RED metrics per service and USE metrics per resource (worker slots, pools, connections, triggerer capacity), with no unbounded labels.
- **FR-002** Define at least three SLIs with SLO targets and an error-budget burn-rate alert rule.
- **FR-003** Propagate trace context across HTTP calls and task execution, including into subprocess tasks and the outbox relay. Mark cross-process durations with their clock provenance.
- **FR-004** Provide a load generator that supports open (arrival-rate) and closed (concurrency) models and records intended start time to avoid coordinated omission.
- **FR-005** Model the scheduler and worker pool as queues. Predict latency against utilization, and compare with measurements.
- **FR-006** Partition history tables by time and implement retention by detaching or dropping partitions. Compare with row deletion.
- **FR-007** Run a mixed workload with a fault schedule (kill, pause, partition, database restart, ledger slowdown) and check the SPEC-011 history invariants afterwards.
- **FR-008** Produce a capacity plan: for a stated workload, the number of schedulers, workers and connections, and the evidence behind it. Any optimization adopted must preserve all approved contracts.
- **NFR-001** Experiments run in a disposable environment with a declared seed, environment and topology. Measurement overhead is measured or declared unknown.
- **NFR-002** Reports separate microbenchmarks (SPEC-003 methods), profiles, load tests and fault experiments, and state the scope of every quantitative claim.

## Success Criteria

- **SC-001** Dashboards or queries that answer "is FlowEngine meeting its SLOs, and if not, where is time going?"
- **SC-002** One trace explains a deliberately slowed run across all services.
- **SC-003** Predicted and measured saturation curves agree within a stated tolerance, or the disagreement is explained.
- **SC-004** Retention by partition is shown to be cheaper than deletion, with numbers.
- **SC-005** The mixed workload passes the history checker under faults, with recovery times recorded.
- **SC-006** A capacity plan with revisit conditions.

## Prior art

Airflow emits StatsD/OpenTelemetry metrics (scheduler loop duration, pool
open and queued slots, starvation gauges) and supports OpenTelemetry traces.
Its tuning guide stresses that scheduler throughput is bounded by database
performance ([research](../../docs/research/AIRFLOW_ARCHITECTURE.md)). Gil Tene's
"How NOT to Measure Latency" explains coordinated omission. Google's SRE books
define SLOs and burn-rate alerting.

## Definition of Done

Each experiment passes its correctness gate before its numbers count. The
capacity plan and reports are reviewed, and the maintainer approves completion.

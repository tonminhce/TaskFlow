# Tasks — Observability and Capacity Engineering

**Feature** `SPEC-017`

**Input** [Requirements](spec.md), [plan](plan.md), [research](research.md),
[benchmark plan](benchmark-plan.md), [failure scenarios](failure-scenarios.md),
[quickstart](quickstart.md). Each task follows the
[engineering loop](../../docs/learning/ENGINEERING_LOOP.md). Reuse SPEC-003
methodology for every JVM-level measurement.

**Track tasks activated with this feature** ([ADR 0010](../../docs/adr/0010-cross-cutting-tracks.md)): SPEC-019 T007 (releases and rollback).

## Phase 1 — Setup

Confirm the full workload slices from SPEC-012 through SPEC-016. Decide which
local telemetry components (collector, Prometheus, a trace UI) to run in
Compose, and record the decision.

## Phase 2 — Signals (US1, US2)

### T001 — Define SLIs, SLOs and bounded metrics

- [ ] T001 [US1] Instrument RED and USE metrics and define SLOs.
  - **Dependencies** SPEC-012–SPEC-016.
  - **Reproduce** Reproduce-first case 2: a run-ID label, 100,000 runs, and growing memory and scrape time.
  - **Understand** Explain RED versus USE, histograms versus summaries (why
    percentiles cannot be averaged), cardinality, SLIs, SLOs, error budgets and multi-window burn-rate alerts.
  - **Design** Choose the SLIs (for example scheduling lag, run success ratio, task start latency) and their targets.
  - **Build** Metrics and alert rules (FR-001, FR-002).
  - **Prove** Bounded series under the 100,000-run load, and alerts firing on an injected slowdown.
  - **Evaluate** Measure instrumentation overhead.
  - **Read** Google SRE workbook, [Alerting on SLOs](https://sre.google/workbook/alerting-on-slos/),
    Brendan Gregg, [The USE Method](https://www.brendangregg.com/usemethod.html).
  - **Done when** SLOs, alert rules and overhead are reviewed.

### T002 — Trace one run across every process

- [ ] T002 [US2] Propagate trace context through HTTP, subprocess tasks and the outbox.
  - **Dependencies** T001.
  - **Reproduce** Reproduce-first case 3: diagnose a deliberately slowed run from logs alone, and time it.
  - **Understand** Explain spans, context propagation (W3C `traceparent`), sampling,
    why a trace must survive a process boundary and an asynchronous hop (outbox, triggerer),
    and why cross-host span durations depend on clock synchronization.
  - **Design** Decide span boundaries (scheduler pass, assignment, task attempt, ledger call),
    how context crosses into a subprocess task, and sampling.
  - **Build** Tracing (FR-003).
  - **Prove** One trace explains the slowed run, including the ledger call and the subprocess.
  - **Evaluate** Compare diagnosis time with the log-only attempt, and measure tracing overhead.
  - **Read** [OpenTelemetry Java](https://opentelemetry.io/docs/languages/java/), [W3C Trace Context](https://www.w3.org/TR/trace-context/),
    Sigelman et al., "Dapper" (Google, 2010).
  - **Done when** The trace and comparison are reviewed.

## Phase 3 — Saturation (US3)

### T003 — Build a load generator that does not lie

- [ ] T003 [US3] Generate open and closed load and record latency correctly.
  - **Dependencies** T001.
  - **Reproduce** Reproduce-first case 1: closed-loop versus open-loop p99 against a scheduler that stalls for 2 seconds every 30 seconds.
  - **Understand** Explain coordinated omission, intended versus actual start time, and HdrHistogram.
  - **Design** Choose arrival processes (constant, Poisson, bursts) and the run mix.
  - **Build** The generator (FR-004).
  - **Prove** The stall shows up in the open-loop tail and is hidden in the closed-loop tail.
  - **Evaluate** Record the generator's own capacity limit.
  - **Read** Gil Tene, "How NOT to Measure Latency" (talk), [HdrHistogram](https://github.com/HdrHistogram/HdrHistogram).
  - **Done when** The generator and its validation are reviewed.

### T004 — Model the system as queues and find the knee

- [ ] T004 [US3] Predict and measure latency against utilization.
  - **Dependencies** T003.
  - **Reproduce** Raise the arrival rate step by step until scheduling lag explodes.
  - **Understand** Explain Little's law (L = λW), utilization, why waiting time grows
    as 1/(1−ρ) in simple queues, and the Universal Scalability Law for adding schedulers (SPEC-009 T007).
  - **Design** Identify the bottleneck resource for each stage, and predict the knee from measured service times.
  - **Build** The model, in a spreadsheet or notebook, and the experiment runs (FR-005).
  - **Prove** Measured versus predicted curves, with correctness checks passing at every load point.
  - **Evaluate** Explain each disagreement between model and measurement.
  - **Read** Neil Gunther on the Universal Scalability Law, Mor Harchol-Balter, *Performance Modeling and Design of Computer Systems* ch. 1–6.
  - **Done when** The curves and explanations are reviewed.

## Phase 4 — Data growth (US4)

### T005 — Partition history and retain it cheaply

- [ ] T005 [US4] Partition history tables by time and implement retention.
  - **Dependencies** T001, SPEC-008 T007.
  - **Reproduce** Reproduce-first case 4: delete a month of history rows and measure duration, WAL volume, lock impact and vacuum lag.
  - **Understand** Explain declarative partitioning, partition pruning, the cost of
    cross-partition unique constraints, and detaching versus deleting.
  - **Design** Choose which tables move to history (hot versus cold split), partition key and size, and how attempts are archived.
  - **Build** Migrations and the retention job (FR-006).
  - **Prove** Plans show pruning, and retention leaves hot-path latency unchanged under load.
  - **Evaluate** A numbers table for deletion versus partition drop.
  - **Read** [Table partitioning](https://www.postgresql.org/docs/current/ddl-partitioning.html).
  - **Done when** Migration, measurements and retention policy are reviewed.

## Phase 5 — Chaos and the plan (US5)

### T006 — Run the mixed workload with scheduled faults

- [ ] T006 [US5] Exercise the full system under a fault schedule and check invariants.
  - **Dependencies** T002, T004, T005, SPEC-011 T007.
  - **Reproduce** Run the mixed workload once with no faults and record the baseline.
  - **Understand** Explain why faults must be scheduled and recorded to be reproducible, and what "steady state" means before injecting.
  - **Design** Write the fault schedule: scheduler kill, worker `SIGSTOP`, partition, database restart, ledger slowdown, triggerer restart.
  - **Build** The orchestration for the experiment (FR-007).
  - **Prove** History checker passes, artifacts verify, ledger reconciles, and recovery times are recorded per fault.
  - **Evaluate** Rank faults by recovery time and user impact.
  - **Read** [Principles of Chaos Engineering](https://principlesofchaos.org/).
  - **Done when** The experiment report is reviewed.

### T007 — Write a capacity plan or defend the baseline

- [ ] T007 [US5] Size the system for a stated workload and justify any optimization.
  - **Dependencies** T006.
  - **Reproduce** Propose one optimization, for example a larger batch size, a new index or more schedulers, and show where it helps.
  - **Understand** Explain why a change that improves one stage can hurt fairness, correctness or another stage.
  - **Design** State the workload, the SLOs, and the resources needed.
  - **Build** The plan, and the optimization only if it passes every correctness gate (FR-008).
  - **Prove** Before-and-after evidence under comparable load, or a recorded decision to keep the baseline.
  - **Evaluate** Write revisit conditions, then decide whether SPEC-018 has a real trigger.
  - **Read** The [benchmark plan](benchmark-plan.md) decision rule.
  - **Done when** The plan and its ADR, if any, are reviewed.

## Dependencies & Execution Order

```text
T001 → T002 ───────────┐
  ├──→ T003 → T004 ────┼→ T006 → T007
  └──→ T005 ───────────┘
```

## Traceability

| Success criterion | Tasks |
| --- | --- |
| SC-001 | T001 |
| SC-002 | T002 |
| SC-003 | T003, T004 |
| SC-004 | T005 |
| SC-005 | T006 |
| SC-006 | T007 |

NFR-001 is evidenced in T003 and T006 (declared seed, environment, overhead). NFR-002 is evidenced in T004 and T007 (separated, scoped reports).

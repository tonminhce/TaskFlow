# Implementation Plan — Observability and Capacity Engineering

**Feature** `SPEC-017` · **Date** 2026-12-03 · **Spec** [spec.md](spec.md)

## Summary

Define SLIs, SLOs and bounded metrics, trace runs across services, build a load generator free of coordinated omission, model the system as queues, partition history for cheap retention, then run the mixed workload under scheduled faults and write a capacity plan. JVM microbenchmarks and JCStress were moved to SPEC-001 and SPEC-003 and are only revisited here when a profile points at them (revised 2026-12-05).

## Technical Context

| Area | Constraint |
| --- | --- |
| Language | Java 25 where code is in scope. The domain and core remain framework-independent. |
| System boundary | Metrics and diagnostics observe the orchestration and adapter boundaries. Human-authored harnesses and profilers run against disposable workloads. |
| Prerequisites | [SPEC-012](../012-external-effects-idempotency-outbox/spec.md), [SPEC-013](../013-timetables-scheduling-backfill/spec.md), [SPEC-014](../014-task-data-artifact-storage/spec.md), [SPEC-015](../015-dynamic-task-mapping/spec.md), [SPEC-016](../016-deferrable-tasks-trigger-engine/spec.md) |
| Storage and authority | Durable authoritative events come from the installed runtime's trusted lifecycle and database observations. Counters, profiles and derived summaries are evidence only. |
| Testing | Collect independent contract evidence before each benchmark and following any changes. Use controlled local JVM experiments, disposable database fixtures, repeated load trials, perturbation measurements and process-/network-level failure evidence. |
| Workload and limits | Exercise a CPU fixture, blocked I/O, one and multiple schedulers, 365 historical reporting intervals, 10,000 mapped files, many concurrent waits, and a 3 GiB artifact stream. Record parameters and measured saturation responses. |
| Project stage | Manual implementation increment |

## Constitution Check

| Principles | Planning gate and review evidence |
| --- | --- |
| I, X, XII | The maintainer authors implementation and tests and approves completion. Artifacts specify behavior and open design questions. |
| II, III, VII | Demonstrate race outcomes, limits, failure and recovery before optimizing. Trace FR, NFR, INV, SC, and FS identifiers into tasks. |
| IV, VI, XI | Keep current boundaries and introduce infrastructure only after an approved scope and evidence justify it. |
| V, VIII, IX | Define the oracle and evidence quality before performance work. Trace proposed changes to safety gates and eventual acceptance, rejected comparisons or rollback. |

## Project Structure

### Documentation

[Research](research.md) · [Conceptual data model](data-model.md) · [Behavioral contracts](contracts/behavior.md) · [Failure scenarios](failure-scenarios.md) · [Quickstart](quickstart.md) · [Tasks](tasks.md) · [Requirements checklist](checklists/requirements.md) · [benchmark-plan.md](benchmark-plan.md).

### Source Code

Start from existing flow-concurrency and runtime boundaries introduced by completed specs. Approve any isolated benchmark dependencies and their activation scope separately. Revalidate existing package and adapter boundaries after prerequisite implementations. The maintainer chooses exact classes, APIs, persistence representation, and filenames.

## Phase 0 — Outline and Research

SLIs and burn-rate alerting, distributed tracing (OpenTelemetry, W3C Trace Context), open versus closed load models and coordinated omission, Little's law and the Universal Scalability Law, and PostgreSQL partitioning. JFR, JMH and JCStress are tools you already used in SPEC-001 and SPEC-003. See [research.md](research.md).

## Phase 1 — Design and Contracts

1. Inventory metrics and baseline evidence retained by earlier specifications and define units, clock domains, outcomes, and acceptable label sets.
2. Add cross-service tracing and validate it on a deliberately slowed run.
3. Build the load generator, model the queues, and compare predicted with measured saturation.
4. Partition history and measure retention cost.
5. Run mixed scale and failure tests, then write the capacity plan with rollback or revisit decisions.

Review [failures](failure-scenarios.md) and [requirements quality](checklists/requirements.md) before starting the [manual backlog](tasks.md).

## Activation and compatibility

Confirm actual predecessor workload surfaces, current JDK and datastore compatibility, available local test infrastructure and correctness contracts. Identify metrics dashboards or experiments that must keep their previous semantics if instrumentation changes.

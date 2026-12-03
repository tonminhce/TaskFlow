# Implementation Plan — Deferrable Tasks and Trigger Engine

**Feature** `SPEC-011` · **Date** 2026-12-03 · **Spec** [spec.md](spec.md)

## Summary

Defer one task durably, make registrations recoverable, then prove arbitration among wake, timeout and cancellation. Include two trigger sources and compare IO execution models under the same resource limits.

## Technical Context

| Area | Constraint |
| --- | --- |
| Language | Java 25 where code is in scope. The domain and core remain framework-independent. |
| System boundary | Trigger observation is logically separate from scheduler eligibility, worker authority and task code. The orchestration side accepts authorized observations and owns durable transitions. |
| Prerequisites | [SPEC-008](../008-distributed-workers-execution-api/spec.md), [SPEC-010](../010-dynamic-task-mapping/spec.md) |
| Storage and authority | PostgreSQL owns registrations and resume decisions. A provider knows whether its external condition holds. A local trigger runtime only owns in-flight probe effort. |
| Testing | Use a controlled clock, deterministic service or file readiness, temporary process failure, duplicate or delayed observations, and bounded load. Check authoritative records and observable slot use, including across multiple triggerer participants. |
| Workload and limits | A report waiting on partner files, a pollable synthetic HTTP endpoint, a time-only wait, and a mapped 1,000-item fixture with limited active probes. |
| Project stage | Manual implementation increment |

## Constitution Check

| Principles | Planning gate and review evidence |
| --- | --- |
| I, X, XII | The maintainer authors implementation and tests and approves completion. Artifacts specify behavior and open design questions. |
| II, III, VII | Demonstrate race outcomes, limits, failure and recovery before optimizing. Trace FR, NFR, INV, SC, and FS identifiers into tasks. |
| IV, VI, XI | Keep current boundaries and introduce infrastructure only after an approved scope and evidence justify it. |
| V, VIII, IX | Demonstrate retirement of old ownership with recoverable intent before freeing worker/task capacity for real use. Fence stale observations across generation turnover. |

## Project Structure

### Documentation

[Research](research.md) · [Conceptual data model](data-model.md) · [Behavioral contracts](contracts/behavior.md) · [Failure scenarios](failure-scenarios.md) · [Quickstart](quickstart.md) · [Tasks](tasks.md) · [Requirements checklist](checklists/requirements.md).

### Source Code

Use existing domain/core and execution API boundaries from SPEC-008 and coordinator/persistence adapters selected by predecessors. Provider probes remain in adapters. Revalidate existing package and adapter boundaries after prerequisite implementations. The maintainer chooses exact classes, APIs, persistence representation, and filenames.

## Phase 0 — Outline and Research

Airflow uses deferral to move waiting out of worker execution and distinguishes worker capacity from pool slots. FlowEngine proposes a fixed initial release policy, controlled provider observations, and its own authority boundary. See [research.md](research.md).

## Phase 1 — Design and Contracts

1. Define deferral, accepted condition, and terminal decision as observable lifecycle semantics with a bounded provider contract.
2. Choose durable registration and probe-reconciliation boundaries with an explicit failure model for external evidence.
3. Exercise wake, timeout, cancellation, and stale reporting with ordinary re-admission and independent resource budgets.
4. Measure restart progress and saturation on closed-loop and bursty probe workloads.

Review [failures](failure-scenarios.md) and [requirements quality](checklists/requirements.md) before starting the [manual backlog](tasks.md).

## Activation and compatibility

Compare SPEC-008’s execution completion, release and ownership timing and SPEC-010’s run-scoped mapped identity. A new deferral capability must preserve existing task transitions and never silently reinterpret older history.

# Implementation Plan — Dynamic Task Mapping

**Feature** `SPEC-015` · **Date** 2026-12-03 · **Spec** [spec.md](spec.md)

## Summary

Freeze membership, validate exact child identity, and distinguish preparation from publication. Add ordinary admission, per-item retry and bounded reduction only after failure recovery of materialization is observable.

## Technical Context

| Area | Constraint |
| --- | --- |
| Language | Java 25 where code is in scope. The domain and core remain framework-independent. |
| System boundary | Expansion coordination belongs to the scheduler. Definitions remain immutable. Workers execute ordinary Task Instances that carry stable mapped identity. |
| Prerequisites | [SPEC-014](../014-task-data-artifact-storage/spec.md) (task outputs), [SPEC-011](../011-remote-workers-leases-fencing/spec.md), [SPEC-013](../013-timetables-scheduling-backfill/spec.md) |
| Storage and authority | PostgreSQL stores accepted manifest identity, materialization progress, published membership and durable task or attempt observations. Execution claims continue to follow SPEC-011. |
| Testing | Use predecessor integration infrastructure, two schedulers, deterministic manifests, controlled interruption at storage boundaries, and a recorded heap budget. Separate count correctness, scheduling boundedness, and heap evidence. |
| Workload and limits | Discover 10,000 file descriptors over two history runs, admit workers under a configurable weighted pool, retry independent failures, and reduce to aggregate counts or checksums over bounded metadata. |
| Project stage | Manual implementation increment |

## Constitution Check

| Principles | Planning gate and review evidence |
| --- | --- |
| I, X, XII | The maintainer authors implementation and tests and approves completion. Artifacts specify behavior and open design questions. |
| II, III, VII | Demonstrate race outcomes, limits, failure and recovery before optimizing. Trace FR, NFR, INV, SC, and FS identifiers into tasks. |
| IV, VI, XI | Keep current boundaries and introduce infrastructure only after an approved scope and evidence justify it. |
| V, VIII, IX | Exercise partial materialization and historical isolation before enabling dispatch. Revalidate that run and attempt identity remains compatible with the existing worker API. |

## Project Structure

### Documentation

[Research](research.md) · [Conceptual data model](data-model.md) · [Behavioral contracts](contracts/behavior.md) · [Failure scenarios](failure-scenarios.md) · [Quickstart](quickstart.md) · [Tasks](tasks.md) · [Requirements checklist](checklists/requirements.md).

### Source Code

Use the existing domain/core surface and the scheduler/persistence or worker protocol boundaries selected by SPEC-009 and SPEC-011. Revalidate existing package and adapter boundaries after prerequisite implementations. The maintainer chooses exact classes, APIs, persistence representation, and filenames.

## Phase 0 — Outline and Research

Airflow's mapping reference describes scheduler-driven expansion from runtime inputs and downstream reduction. FlowEngine narrows the exercise to one bounded mapping level with explicit staged versus visible membership. See [research.md](research.md).

## Phase 1 — Design and Contracts

1. Design run-scoped member identity and validation with an immutable manifest contract.
2. Choose transaction and recovery boundaries for staged materialization and publication. Evaluate conflicting and duplicate proposals.
3. Integrate ordinary admission and attempt handling, then validate bounded reduction under representative load and failures.

Review [failures](failure-scenarios.md) and [requirements quality](checklists/requirements.md) before starting the [manual backlog](tasks.md).

## Activation and compatibility

Confirm how predecessor Workflow Runs resolve retryability, cancellation and downstream failure. Align mapped identifiers with the existing API’s backward compatibility and preserve non-mapped run behavior unchanged.

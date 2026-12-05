# Implementation Plan — Local Workflow Execution Engine

**Feature** `SPEC-004` · **Prepared** 2026-12-03

## Summary

Use a frozen definition to create isolated local run state, coordinate eligibility separately from executor acceptance, and demonstrate bounded progress, failure propagation, and graceful drain. See [spec.md](spec.md).

## Technical Context

| Area | Constraint |
| --- | --- |
| Language and testing | Java 25 stable APIs, Maven Wrapper and maintainer-authored JUnit tests. |
| Production runtime | One JVM and explicitly owned local resources. A standard JDK executor is a candidate and the educational SPEC-001 implementation is a comparator. |
| Evidence | Controlled acceptance/refusal, concurrent upstream completion, fast callback, duplicates, run isolation and runtime drain. |
| Review prerequisites | Review SPEC-001's transfer/worker semantics and complete SPEC-002's definition/graph contract. Compare the earlier API with the assumptions in the current spec before designing the runtime. |

## Constitution Check

The plan uses the [constitution](../../.specify/memory/constitution.md) as its gate.

| Principles | Review evidence |
| --- | --- |
| I, X, XII | The maintainer owns APIs, implementation, meaningful tests and task approval. |
| II, III, VII | Requirements name observable results and safety assumptions. Human tests cover controlled failures and races where applicable. |
| IV, VI, XI | Keep domain and core JDK-only. Add abstraction after demonstrating a concrete point of variation. |
| V, VIII, IX | Compare alternatives and keep each increment independently verifiable. Record compatibility and restart boundaries. |

## Project Structure

Work remains in the existing `flow-core` module, with source and test locations chosen by the maintainer.

Read [research](research.md), [quickstart](quickstart.md) and the [requirements checklist](checklists/requirements.md). The [tasks](tasks.md) carry the run order and handoffs. The [conceptual model](data-model.md) and [local execution contract](contracts/dispatch.md) identify boundaries reused by later features.

## Phase 0 — Research and compatibility

Compare graph scanning, ready candidates, completion-driven discovery, and derived dependency summaries. Compare direct callbacks with asynchronous observations and examine their concurrency and ordering obligations.

## Phase 1 — Design and validation

- US1 introduces run pinning and Task Instance isolation using a small report DAG.
- US3 makes executor refusal, early completion and admission accounting explicit. Compare liveness under a deliberately saturated case.
- US2 adds deterministic simulation seams for time and execution (FR-008). Keep them minimal: a clock and a task hand-off.
- US3 also introduces priority with a starvation guard (FR-009).
- US4 exposes terminal causality and the difference between graph drain and resource exit. Preserve prior accepted runs during closure.

## Complexity Tracking

No architecture exception. One useful in-process scheduler/executor boundary suffices. Isolate diagnostic consumption so evidence collection cannot become an unbounded queue or change scheduling policy.

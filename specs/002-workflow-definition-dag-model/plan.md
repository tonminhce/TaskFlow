# Implementation Plan — Workflow Definition and DAG Model

**Feature** `SPEC-002` · **Prepared** 2026-12-03

## Summary

Build and review immutable definition versions, complete deterministic diagnostics, cycle detection with stable topology, the scheduler read model, and task kinds. Typed wiring moved to SPEC-014 and the serialized format to SPEC-008 (revised 2026-12-05). See [spec.md](spec.md).

## Technical Context

| Area | Constraint |
| --- | --- |
| Language and testing | Java 25 stable APIs, Maven Wrapper and maintainer-authored JUnit tests. |
| Production runtime | Pure Java domain definitions with in-process construction. No serialization in this feature. |
| Evidence | Correctness fixtures, time/space analysis, and a recorded deep/wide/sparse structural comparison. |
| Review prerequisites | Confirm the Java 25 bootstrap and review SPEC-001 as the curriculum sequence. SPEC-002 needs no concurrency module dependency. |

## Constitution Check

The plan uses the [constitution](../../.specify/memory/constitution.md) as its gate.

| Principles | Review evidence |
| --- | --- |
| I, X, XII | The maintainer owns APIs, implementation, meaningful tests and task approval. |
| II, III, VII | Requirements name observable results and safety assumptions. Human tests cover controlled failures and races where applicable. |
| IV, VI, XI | Keep domain and core JDK-only. Add abstraction after demonstrating a concrete point of variation. |
| V, VIII, IX | Compare alternatives and keep each increment independently verifiable. Record compatibility and restart boundaries. |

## Project Structure

Work remains in the existing `flow-domain` module, with source and test locations chosen by the maintainer.

Read [research](research.md), [quickstart](quickstart.md) and the [requirements checklist](checklists/requirements.md). The [tasks](tasks.md) carry the run order and handoffs. The [conceptual model](data-model.md) describes definition identity and graph membership.

## Phase 0 — Research and compatibility

Review static graph validity and the difference between object identity, logical version identity, equality, and presentation ordering. Compare graph representations against the expected editing, validation and inspection patterns.

## Phase 1 — Design and validation

- US1 starts with independent, deeply immutable snapshots and attributable draft failures.
- US2 exercises structural validation before publishing deterministic graph inspection.
- US3 designs the scheduler read model for 100,000-task graphs.
- US4 models task kinds and evaluates sealed types against Visitor and polymorphism.

## Complexity Tracking

No architecture exception. Treat a builder, a Visitor, or a separate index-based representation as options that require a concrete usability, validation, or compatibility problem.

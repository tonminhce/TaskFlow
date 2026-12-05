# Implementation Plan — Task Lifecycle and Failure Handling

**Feature** `SPEC-005` · **Prepared** 2026-12-03

## Summary

Make the lifecycle an explicit state machine, add retained execution history, retries with capped exponential backoff and jitter, and explicit time, cancellation and trigger semantics, while preserving the local runtime's admission and coordination boundaries. Time-dependent scenarios use the SPEC-004 simulation harness (revised 2026-12-05). See [spec.md](spec.md).

## Technical Context

| Area | Constraint |
| --- | --- |
| Language and testing | Java 25 stable APIs, Maven Wrapper and maintainer-authored JUnit tests. |
| Production runtime | Single JVM. Use conceptually separate elapsed-duration and wall-clock observation, controlled through maintainer-chosen time boundaries. Ordinary Java interruption is cooperative. |
| Evidence | Own both sides of each controlled race, prove that attempt and body lifetimes diverge safely, and record timeout and retry timing evidence. |
| Review prerequisites | Complete SPEC-004's accountable local dispatch, immutable outcomes and run isolation. Review SPEC-001's cooperative cancellation and true termination contract. |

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

Read [research](research.md), [quickstart](quickstart.md) and the [requirements checklist](checklists/requirements.md). The [tasks](tasks.md) carry the run order and handoffs. Use the [lifecycle](contracts/lifecycle.md) and [trigger rules](contracts/trigger-rules.md) contracts and the [failure timelines](failure-scenarios.md).

## Phase 0 — Research and compatibility

Review time, attempt and resource ownership boundaries against actual SPEC-004 behavior. Confirm that the earlier acceptance contract distinguishes temporary refusal from accepted work, and document any compatibility changes before adding lifecycle policy.

## Phase 1 — Design and validation

- US1 demonstrates stable, preserved history and conditional next eligibility after retryable outcomes.
- US2 tests deterministic arbitration and confirms that actual body exit controls capacity. Extend the same authority to root run cancellation.
- US3 adds branch skip and explicit trigger behavior, then tests aggregation and observable causality across a full report run.

## Complexity Tracking

No architecture exception. Choose a representation for legal semantic transitions and favor an explicit, small behavioral surface. Add Strategy or State only after naming why a simpler compositional design is insufficient.

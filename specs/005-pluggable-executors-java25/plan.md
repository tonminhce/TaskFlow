# Implementation Plan — Pluggable Executors and Java 25 Concurrency

**Feature** `SPEC-005` · **Prepared** 2026-12-03

## Summary

Refactor the local scheduler only after writing a shared execution contract, then compare standard platform, virtual and CPU strategies against the same lifecycle, resource and workload constraints. See [spec.md](spec.md).

## Technical Context

| Area | Constraint |
| --- | --- |
| Language and testing | Java 25 stable APIs, Maven Wrapper and maintainer-authored JUnit tests. |
| Production runtime | Java 25 platform threads, virtual threads and ForkJoinPool as distinct local execution strategies. Process and preview labs remain optional. |
| Evidence | Common conformance, bounded admission/resource use, lifecycle visibility, and reproducible comparable experiments with environment details. |
| Review prerequisites | Complete SPEC-004 and confirm the local cancellation, outcome and exit guarantees. Review the SPEC-001 educational pool and distinguish any behavioral differences from a standard executor. |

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

Read [research](research.md), [quickstart](quickstart.md) and the [requirements checklist](checklists/requirements.md). The [tasks](tasks.md) carry the run order and handoffs. Use [executor contracts](contracts/executor.md), the [benchmark plan](benchmark-plan.md), and the [concurrency learning guide](learning-guide.md).

## Phase 0 — Research and compatibility

Review current stable and preview JDK capabilities, then choose the minimum port based on the actual scheduler and lifecycle boundaries. Review the three baseline workload classes before deciding benchmark instrumentation.

## Phase 1 — Design and validation

- US1 establishes an adapter-independent submission, refusal and result contract and moves the default strategy to standard JDK facilities.
- US2 makes individual resource and context lifecycles visible across virtual and platform strategies and adds the CPU execution mode.
- US3 runs conformance and measurements under equal constraints, then documents an evidence-based recommendation. Optional labs have their own acceptance and no production dependency.

## Complexity Tracking

A candidate executor port earns its size through actual strategy variation. Keep the portable contract smaller than the union of all JDK executor features. Preserve existing scheduler policy rather than delegating it into each adapter.

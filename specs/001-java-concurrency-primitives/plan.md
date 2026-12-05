# Implementation Plan — Java Concurrency Primitives

**Feature** `SPEC-001` · **Date** 2026-12-03 · **Spec** [spec.md](spec.md)

## Summary

Build and review the bounded queue first, then a bounded local worker pool and
result observation, then cancellation and shutdown races. Keep the module
independent. Each increment identifies the behavior and evidence the maintainer
will demonstrate before moving on.

## Technical Context

| Area | Constraint |
| --- | --- |
| Language | Java 25, standard APIs, no preview features |
| Runtime dependencies | JDK only |
| Testing | Human-authored JUnit Jupiter 6.1.3 tests via the Maven Wrapper |
| Platform and storage | Single JVM, platform threads, in-memory state |
| Performance | Fixed resource bounds and no busy waits. Quantitative tuning follows correctness. |
| Scale and scope | Standalone library for queue transfers, local execution, and lifecycle learning |

## Constitution Check

The scope and design artifacts pass the planning gate before research and after
design. Implementation compliance is assessed in task reviews.

| Principles | Evidence required |
| --- | --- |
| I, X, XII | The maintainer designs APIs, writes application code and tests, and approves completion after a task-based review. |
| II, III, VII | Specs define observable limits, race outcomes and happens-before obligations. Tests and reasoning cover both normal and failed operations. |
| IV, VI | A self-contained JDK-only production module has no domain dependency or external service. |
| V, XI | Record choices and counterexamples before making durable architecture commitments. Defer public executor abstractions to a feature that needs multiple implementations. |
| VIII, IX | Deliver the queue, bounded execution, and lifecycle as reviewable increments. Document compatibility effects and keep failure claims within one JVM. |

## Project Structure

### Documentation

```text
specs/001-java-concurrency-primitives/
├── spec.md
├── plan.md
├── research.md
├── quickstart.md
├── checklists/
│   ├── requirements.md
│   └── concurrency.md
└── tasks.md
```

The specification holds the in-process behavioral contracts and conceptual
state boundaries. There is no transport contract or persistent data model in
this feature.

### Source Code

```text
flow-concurrency/
├── src/main/java/io/flowengine/concurrency/
└── src/test/java/io/flowengine/concurrency/
```

Classes, interfaces, method signatures, internal packages, and state
representations are maintainer decisions. The root reactor and other modules
need no application changes for this feature.

## Phase 0 — Research

[Research notes](research.md) explain the workload boundaries, reference semantics,
and design alternatives. The specification fixes observable behavior. The
maintainer chooses and justifies a design for each task.

## Phase 1 — Design boundaries and verification

| Boundary | Evidence for review |
| --- | --- |
| Queue handoff | An ordering argument for FIFO and the exact guarantee a consumer has about a producer's earlier writes. |
| Pool admission and execution | A bound on pending storage and workers, an accounted outcome for each submission, and a demonstration of progress after failure or saturation. |
| Result and worker lifetimes | One terminal outcome per handle, safe publication, a defensible cancellation ownership rule, and evidence that a completed result can coexist with a still-running body. |
| Shutdown | Clear close-admission and termination semantics, evidence for both submission race outcomes, and worker cleanup. |

Use low worker counts and small backlogs for adversarial scenarios. Capture
enough evidence to tell which participant is blocked when a wait expires.
For verification commands and manual review, see [quickstart.md](quickstart.md).

## Laboratories (added 2026-12-05)

Labs T011–T015 run in the test source tree or, for T012, in a JCStress source
set. JCStress is a test-only dependency justified by LAB-002: JUnit cannot
classify memory-model outcomes. The mentor may add the build scaffolding on
request. Production code stays JDK-only. The labs follow the
[engineering loop](../../docs/learning/ENGINEERING_LOOP.md).

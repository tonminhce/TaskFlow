# Implementation Plan — Durability Laboratory: a Write-Ahead Journal

**Feature** `SPEC-007` · **Prepared** 2026-12-05 · **Spec** [spec.md](spec.md)

## Summary

Build a standalone append-only journal with framing, checksums, recovery, group commit and compaction. Validate it with a crash harness, then write the comparison note that motivates SPEC-008.

## Technical Context

| Area | Constraint |
| --- | --- |
| Language and testing | Java 25 stable APIs, Maven Wrapper, maintainer-authored tests. |
| Modules | New `flow-journal`, JDK only. A laboratory and comparator, not system authority (ADR 0005, ADR 0007). |
| Crash testing | SPEC-006 supervisor for `kill -9`, plus a fault-injecting file layer for simulated OS crashes. |
| Evidence | Acknowledgement logs, randomized crash points, latency/throughput tables. |

## Constitution Check

| Principles | Review evidence |
| --- | --- |
| I, X, XII | The maintainer owns designs, code, tests, measurements and task approval. The mentor may add build scaffolding only. |
| II, III, VII | Each task starts from a reproduced failure and ends with tests that fail on the broken variant. |
| IV, VI, XI | New modules and dependencies are introduced at activation because this feature requires them. Domain and core stay framework-free. |
| V, VIII, IX | Decisions with real alternatives are recorded. Failure and recovery claims state their assumptions. |

## Project Structure

See [tasks](tasks.md) for module locations and order, [research](research.md) for background, and [quickstart](quickstart.md) for commands. Follow the [engineering loop](../../docs/learning/ENGINEERING_LOOP.md).

## Complexity Tracking

No exception to the constitution. New infrastructure is limited to what the Technical Context lists.

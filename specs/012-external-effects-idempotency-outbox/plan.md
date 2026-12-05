# Implementation Plan — External Effects, Idempotency and the Outbox

**Feature** `SPEC-012` · **Prepared** 2026-12-05 · **Spec** [spec.md](spec.md)

## Summary

Build a ledger service that owns its data and cooperates through idempotency keys, fencing tokens and status lookup. Add a transactional outbox, an idempotent consumer, resilience policies, a saga and reconciliation.

## Technical Context

| Area | Constraint |
| --- | --- |
| Language and testing | Java 25 stable APIs, Maven Wrapper, maintainer-authored tests. |
| Modules | New `ledger-service` (Spring Boot, own schema and migrations). Outbox in `flow-persistence` and `flow-server`. |
| Dependencies | No broker. A hand-written breaker comes first. Resilience4j is an optional comparison only. |
| Evidence | Crash tests around the outbox, replay histories, load tests with a degraded dependency. |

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

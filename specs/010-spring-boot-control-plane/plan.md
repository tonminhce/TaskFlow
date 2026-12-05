# Implementation Plan — Spring Boot Control Plane

**Feature** `SPEC-010` · **Prepared** 2026-12-05 · **Spec** [spec.md](spec.md)

## Summary

Build a mini container and a JDK-proxy transaction interceptor to learn the mechanism, then host the scheduler and an operator API in a Spring Boot `flow-server` adapter and reproduce the classic transaction pitfalls.

## Technical Context

| Area | Constraint |
| --- | --- |
| Language and testing | Java 25 stable APIs, Maven Wrapper, maintainer-authored tests. |
| Modules | New `flow-server` (Spring Boot). `flow-domain`, `flow-core` and `flow-persistence` stay framework-free. |
| Dependencies | Spring Boot release verified for Java 25 at activation, Testcontainers, Actuator, Micrometer. |
| Evidence | Lab code, regression tests for each pitfall, lifecycle and API tests. |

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

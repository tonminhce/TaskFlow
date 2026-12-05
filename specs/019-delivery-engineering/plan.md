# Implementation Plan — Delivery Engineering (cross-cutting track)

**Feature** `SPEC-019` · **Prepared** 2026-12-05 · **Spec** [spec.md](spec.md)

## Summary

Add CI and quality gates early, practice code review throughout, then containerize, compose, deploy with rolling upgrades and expand/contract migrations, and release with rollback. Each task is activated with its anchor feature (ADR 0010).

## Technical Context

| Area | Constraint |
| --- | --- |
| Language and testing | Java 25 stable APIs, Maven Wrapper, maintainer-authored tests. |
| Tools | GitHub Actions, one formatter and one static analyzer, Docker, Compose, kind (local Kubernetes) or a single VM. All pinned. |
| Scope | Build and deployment configuration only. No application logic. The maintainer writes the pipeline and manifests. |
| Evidence | Failing-then-passing pipeline runs, image metrics, rollout and rollback timelines. |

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

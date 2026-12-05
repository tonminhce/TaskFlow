# Implementation Plan — Security Fundamentals (cross-cutting track)

**Feature** `SPEC-020` · **Prepared** 2026-12-05 · **Spec** [spec.md](spec.md)

## Summary

Attack your own FlowEngine services, then defend them: secrets, injection, operator authentication and object-level authorization, worker tokens, deserialization and SSRF, dependency scanning, and a threat model. Each task is activated with its anchor feature (ADR 0010).

## Technical Context

| Area | Constraint |
| --- | --- |
| Language and testing | Java 25 stable APIs, Maven Wrapper, maintainer-authored tests. |
| Tools | Spring Security (SPEC-010), a JWT library chosen at activation, gitleaks or an equivalent secret scanner, OWASP Dependency-Check or Dependabot, a CycloneDX SBOM plugin. |
| Safety | Attacks run only against local services and throwaway data. |
| Evidence | Attack reproduction, fix, regression test, and recorded residual risk. |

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

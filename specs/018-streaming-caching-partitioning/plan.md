# Implementation Plan — Optional: Partitioning, Streaming and Caching Evaluation

**Feature** `SPEC-018` · **Date** 2026-12-03 · **Spec** [spec.md](spec.md)

## Summary

Start with evidence intake and a baseline comparison. Research bounded Kafka and Redis use cases and, optionally, partitioned scheduler ownership (T006 prototype on PostgreSQL only) separately, test each decision with failure timelines and capture the trade-off in a recommendation.

## Technical Context

| Area | Constraint |
| --- | --- |
| Language | Java 25 where code is in scope. The domain and core remain framework-independent. |
| System boundary | Decision and research are in scope. Optional runtime or adapter changes need a later approved ADR and specification. The T006 partitioning prototype is the only code exception (NFR-002). |
| Prerequisites | [SPEC-017](../017-observability-capacity-engineering/spec.md) |
| Storage and authority | Existing PostgreSQL remains authoritative. Downstream views, subscriptions and notification signals are derived, advisory, and independently recoverable where retention permits. |
| Testing | Use SPEC-017 reproductions or falsifiable functional acceptance, tabletop timings, explicit limits and independent contract checks. Label any projected value or proposed follow-up experiment as such. |
| Workload and limits | Hypothetical independent audit feed for repeated financial-report lifecycle events and read-heavy status dashboard. Revalidate against actual SPEC-017 evidence or a concrete functional requirement before use. |
| Project stage | Optional evidence and decision exercise |

## Constitution Check

| Principles | Planning gate and review evidence |
| --- | --- |
| I, X, XII | The maintainer authors implementation and tests and approves completion. Artifacts specify behavior and open design questions. |
| II, III, VII | Demonstrate race outcomes, limits, failure and recovery before optimizing. Trace FR, NFR, INV, SC, and FS identifiers into tasks. |
| IV, VI, XI | Keep current boundaries and introduce infrastructure only after an approved scope and evidence justify it. |
| V, VIII, IX | A reviewable recommendation requires evidence and the maintainer's acceptance. Adoption requires a separate ADR and approval before implementation. |

## Project Structure

### Documentation

[Research](research.md) · [Conceptual data model](data-model.md) · [Behavioral contracts](contracts/behavior.md) · [Failure scenarios](failure-scenarios.md) · [Quickstart](quickstart.md) · [Tasks](tasks.md) · [Requirements checklist](checklists/requirements.md) · [evaluation-plan.md](evaluation-plan.md).

### Source Code

Write decision evidence near this specification and a proposed ADR following the existing repository convention. Exact future adapter boundaries remain deferred. Revalidate existing package and adapter boundaries after prerequisite implementations. The maintainer chooses exact classes, APIs, persistence representation, and filenames.

## Phase 0 — Outline and Research

Kafka documentation describes independent consumers and ordering and transactional semantics within supported Kafka contexts. Redis documentation describes cache expiration and eviction. FlowEngine considers these mechanisms only for named problems. See [research.md](research.md).

## Phase 1 — Design and Contracts

1. Confirm a real problem or availability of a falsifiable functional acceptance, and compare cost and outcomes of the current baseline and simpler changes.
2. Trace Kafka and Redis candidates for distinct workloads. Analyze authority, failure and replay windows and the burden of reconstructing derived state.
3. Draft a recommendation with comparable evidence, failure validation and a rollback plan. Propose any adoption ADR separately.

Review [failures](failure-scenarios.md) and [requirements quality](checklists/requirements.md) before starting the [manual backlog](tasks.md).

## Activation and compatibility

Use exact currently deployed versions and actual traffic/functional need when considering an isolated evaluation. Preserve APIs and authoritative Workflow Run/Task Instance behavior. Document rollout and rollback only for an adopted scope.

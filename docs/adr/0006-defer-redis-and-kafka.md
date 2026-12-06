# ADR 0006 — Defer Redis and Kafka

**Status** Accepted · **Date** 2026-12-03 · **Amended** 2026-12-06

## Context

The first coordination store is PostgreSQL. The current learning phases need
local execution and, later, durable workflow state.

## Problem

Additional infrastructure needs a demonstrated bottleneck or an explicit
architectural requirement to justify new consistency and operational obligations.

## Constraints

SPEC-018 is a required evaluation (amended 2026-12-06). Adoption is not. An
explicit approved ADR must describe the exact problem,
evidence of baseline insufficiency, alternatives, consistency implications,
operational complexity, and benchmark and validation methodology.

## Considered alternatives

Retain PostgreSQL and tune the workload. Evaluate Redis for a concrete caching
or ephemeral coordination need. Evaluate Kafka for a concrete durable
streaming, fan-out, or replay requirement.

## Decision

Defer Redis and Kafka in production. SPEC-018 evaluates them against the
measured baseline after SPEC-017, and a separate approved ADR decides any adoption.

## Rationale

A single initial durable source of truth makes failure recovery easier to
reason about while the database coordination design is being learned.

## Consequences

Introducing another service later requires deciding which state it owns.
Cache invalidation, delivery duplication, ordering and replay, deployment,
monitoring, and recovery become explicit costs in the proposed ADR.

## Validation methodology

Compare a tuned baseline and a candidate on the same workload, reporting
throughput, latency distributions, resource use, and operational work. Exercise
stale data, redelivery, service outage, and recovery against stated invariants.

## Revisit conditions

An approved requirement needs capabilities beyond the baseline, or repeatable
measurements show that targeted changes to PostgreSQL cannot meet the agreed goal.

## Amendment 2026-12-06

The maintainer made SPEC-018 a required part of the curriculum. The change
concerns learning scope only:

- Every SPEC-018 task, including the T006 partitioning prototype on PostgreSQL,
  is required after SPEC-017.
- If SPEC-017 shows no bottleneck at the target load, SPEC-018 T001 raises the
  load until the baseline's ceiling is found, so the evaluation always has evidence.
- Retain or defer is still a valid result. Kafka and Redis stay out of
  production modules unless a separate ADR with the evidence listed above is approved.
- Constitution principle VI is unchanged: evaluation is not introduction.

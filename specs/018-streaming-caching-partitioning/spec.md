# Feature Specification — Partitioning, Streaming and Caching Evaluation

**Feature** `SPEC-018` · `018-streaming-caching-partitioning` (folder renamed from `018-optional-streaming-caching-partitioning` on 2026-12-06)

**Created** 2026-12-03

**Revised** 2026-12-05 — Was SPEC-014. Adds partitioned scheduler ownership (Temporal-style shards) as a third candidate, evaluated on PostgreSQL alone. The transactional outbox itself moved to SPEC-012, so a broker is evaluated only as a relay target.

**Revised** 2026-12-06 — The evaluation is mandatory after SPEC-017, including the T006 partitioning prototype. Adopting Kafka or Redis in production still requires a separately approved ADR ([ADR 0006](../../docs/adr/0006-defer-redis-and-kafka.md)), and retain or defer remains a valid outcome.

**Status** Mandatory evaluation after SPEC-017. Adoption is gated by a separate ADR.

**Input** [Roadmap SPEC-018](../../docs/ROADMAP.md#spec-018--partitioning-streaming-and-caching). Evaluate concrete event-streaming or caching needs against the PostgreSQL baseline and prepare an adoption recommendation only when evidence warrants one.

## Problem and learning objectives

A durable scheduler may encounter a dashboard read hotspot or a need for independent audit-stream consumers. Redis and Kafka solve different classes of problems and add new failure models. The curriculum teaches evaluating concrete needs and learning when a simpler baseline is the better architecture.

- Distinguish durable coordination, independent event distribution, and disposable read projections.
- Reason about consistency and external side effects across transaction publication, consumer progress, cache staleness, and degraded operation.
- Compare evidence and operations costs before proposing a reversible technology change.

## Scope

Required investigation and decision artifacts for a specific measured bottleneck or explicit functional requirement. The PostgreSQL engine remains the baseline; exercises define or review isolated alternatives, failure models, and read-only or non-authoritative projections.

### Non-goals

Deploying Kafka or Redis, adding production adapters or dependencies, moving scheduler authority away from PostgreSQL, and implementing alternative consumers or caches within this evaluation, except the isolated partitioning prototype in T006.

## User Scenarios & Testing

### User Story 1 — Qualify one problem and compare simpler alternatives (P1)

A maintainer wants an independent replayable audit feed or relief for a measured dashboard read hotspot without undermining existing durability.

**Why this priority** A concrete requirement and an observed baseline prevent infrastructure-by-fashion decisions.

**Independent test** Identify one primary workload and evaluate documented baseline performance and acceptance criteria with an ADR gate.

**Acceptance scenarios**

1. Given a documented bottleneck or unmet capability, when the baseline and simpler alternatives are compared, then the intake quantifies the gap or defines the required semantics and states how the claim is falsifiable.
2. Given evidence does not support a candidate, when the exercise concludes, then retain or defer is a valid recorded outcome.

### User Story 2 — Evaluate stream or cache failure contracts (P2)

An operator needs a plausible candidate design that can degrade without breaking scheduling and authority.

**Why this priority** A broker or cache introduces stale observations, duplicate delivery, availability, retention and rebuild trade-offs.

**Independent test** Trace representative commit, read, failure and recovery timelines without requiring proposed infrastructure in the existing runtime.

**Acceptance scenarios**

1. Given a source database transaction commits and a publish acknowledgement is lost, when the event path is retried, then documented duplicate and consumer semantics preserve authoritative history.
2. Given the cache provides stale data or becomes unreachable, when callers observe the condition, then it cannot authorize task admission or overwrite current execution state.

### User Story 4 — Evaluate partitioned scheduling ownership (P4)

When SPEC-017, or the load raised in T001, shows the serialized admission critical section (SPEC-009) as the limit, the maintainer evaluates partitioning runs into shards, each owned by one scheduler under a lease with a fencing epoch, as Temporal's history shards are, against the leaderless baseline.

1. Given shard ownership moves during a scheduler failure, no run is scheduled by two owners, and global pool limits remain enforced or the design explains which limits become per-shard.

### User Story 3 — Record an evidence-based adoption decision (P3)

A reviewer needs a decision with ownership, operational cost and explicit rollback and acceptance criteria.

**Why this priority** An evidence-only exercise should finish without forcing any technology into production.

**Independent test** Review the measured baseline, semantics and failure comparison and record one candidate, defer or retain decision.

**Acceptance scenarios**

1. Given comparable evidence or a verified functional gap, when a candidate is recommended, then a separate proposed ADR records proof obligations, cost, operational response, and fallback for approval.
2. Given substantial evidence is unavailable, when the exercise is reviewed, then the report lists the exact open question and a bounded evaluation plan.

### Edge cases and failure scenarios

- Database commit known versus uncertain publish acknowledgement, stalled outbox, duplicate consumer effects, reassigned partitions, stale offsets, and poison messages.
- Cache miss stampede, eviction, delayed invalidation, stale dashboard reads, cache unavailable and primary pressure during fallback.
- High cardinality, security/authorization and retention of audit payload metadata, replay after schema changes, candidate infrastructure unavailable, and failure of baseline measurement.

See the [failure scenarios](failure-scenarios.md) for the initial state, failure point, expected outcome, recovery condition, and validation.

## Requirements

### Functional requirements

- **FR-001** Evaluation MUST start with one named and reproducible baseline bottleneck or an independently verifiable functional requirement. Capture scope, observable acceptance budget, required freshness or replay semantics, and simpler alternatives before recommending extra infrastructure.
- **FR-002** Kafka evaluation MUST explain partition ordering, consumer groups, offsets and reassignment, duplicate handling, retention and replay, poison messages, backpressure, and the window between database commit and broker delivery. Compare transactional outbox, PostgreSQL-only options, and logical decoding where relevant.
- **FR-003** Redis evaluation MUST explain allowed read staleness, TTL and eviction, invalidation races, cache stampedes, fallback and recovery. Comparison MUST include a no-cache or simpler tuning alternative. Cached read state MUST NOT act as scheduling authority.
- **FR-004** For either candidate, the evaluation MUST specify verification of authoritative PostgreSQL invariants under outage and recovery, retention and reprocessing, operational ownership, and rollback effects. External exactly-once behavior MUST NOT be assumed.
- **FR-005** Close with a recorded recommendation grounded in documented evidence, missing evidence and accepted trade-offs. Any actual adoption requires a separate approved ADR with specific problem, alternatives, evidence, expected benefit, new failure modes, consistency obligations, operational cost, and validation plan.

- **FR-006** A partitioning evaluation MUST define shard assignment, rebalancing, ownership fencing, and the treatment of cross-shard global limits, and MUST compare a prototype with the SPEC-009 baseline under the same workload.

### Non-functional requirements

- **NFR-001** Use reproducible recorded evaluation inputs and distinguish tabletop reasoning, simulation and measured evidence. Compare reliability, privacy, performance and operating cost with the same problem framing.
- **NFR-002** Deployment of evaluated services and changes to production modules are outside this feature. The only permitted code is T006's partitioning prototype, which uses PostgreSQL only, lives in a separate experimental module or branch, and is not merged into the production path without a separately approved ADR. Existing control-plane operations keep the same authoritative contract when a non-authoritative observer is unavailable.

### Key entities

- **Evidence intake** One measurable bottleneck or testable unmet capability.
- **Lifecycle event candidate** Conceptual durable fact for downstream consumers to replay.
- **Cache projection candidate** Non-authoritative read-only view for diagnostics or dashboard access.
- **Non-authoritative consumer or projection observer** Independent participant reading external or derived state.
- **Decision record** Proposed adoption, deferral or retention of baseline.

See the [conceptual model](data-model.md) and [behavioral contracts](contracts/behavior.md).

### Correctness invariants

| ID | Type | Property | Evidence |
| --- | --- | --- | --- |
| INV-001 | Safety | The baseline produces the same authoritative orchestration outcomes with candidate paths unavailable. | Compare before/after outcomes and run failover or tabletop assertions for claims, capacity, and completion. |
| INV-002 | Safety | Duplicate, delayed or poison records and cache staleness cannot authoritatively mutate run/attempt state or resource ownership. | Trace one uncertain publication, one consumer replay, one stale cache read and one fallback read. |
| INV-003 | Safety | Recommendations clearly distinguish measured baseline results, source-derived semantics, hypotheses and experiments still required. | Review evidence provenance and entry gate before drafting an adoption ADR. |
| INV-004 | Liveness | A non-authoritative observer may recover by replay or rebuild under its declared retention and availability assumptions, while baseline progress is independent. | Trace recovery after candidate infrastructure loss and evaluate feasibility of history retention. |

### Project invariant mapping

- **INV-001** Baseline equivalence when candidate infrastructure fails. [Project invariant 005](../../docs/architecture/INVARIANTS.md#inv-005) · [Project invariant 006](../../docs/architecture/INVARIANTS.md#inv-006) · [Project invariant 007](../../docs/architecture/INVARIANTS.md#inv-007) · [Project invariant 012](../../docs/architecture/INVARIANTS.md#inv-012).
- **INV-002** Effect boundary and non-authoritative projections. [Project invariant 007](../../docs/architecture/INVARIANTS.md#inv-007) · [Project invariant 011](../../docs/architecture/INVARIANTS.md#inv-011) · [Project invariant 012](../../docs/architecture/INVARIANTS.md#inv-012).
- **INV-003** Evidence for conditional adoption. [Project invariant 012](../../docs/architecture/INVARIANTS.md#inv-012).
- **INV-004** Conditional replay, rebuild and baseline progress. [Project invariant 006](../../docs/architecture/INVARIANTS.md#inv-006) · [Project invariant 008](../../docs/architecture/INVARIANTS.md#inv-008) · [Project invariant 012](../../docs/architecture/INVARIANTS.md#inv-012).

## Success Criteria

### Measurable outcomes

- **SC-001** Produce one problem statement and two baseline or simpler alternatives with the same workload or required functionality, including a stop condition if evidence is insufficient.
- **SC-002** Trace database-to-stream delivery, duplicates, consumer progress and ordering for one audit workload, and cache staleness and stampede for one dashboard workload, labeling hypothetical outcomes.
- **SC-003** Submit a reviewable recommendation with an explicit fallback, rollback and revalidation plan. If recommending adoption, present a separate proposed ADR for maintainer approval.

## Assumptions and dependencies

**Dependencies** [SPEC-017](../017-observability-capacity-engineering/spec.md).

- SPEC-017 evidence is the normal performance input. If SPEC-017 recorded no bottleneck at the target load, T001 raises the offered load until the baseline's ceiling is found and evaluates against that ceiling. A concrete functional requirement, such as independently replayable audit events, may start the decision work earlier if its acceptance is explicit and predecessor boundaries are known.
- None of the evaluation activities authorize new dependencies or production integrations. Review source claims against the exact distribution and version considered in any subsequent proof of concept.
- PostgreSQL remains the authoritative state store and queue. A notification is advisory, a cache value is a projection, and a broker acknowledgement is evidence about broker delivery.

## Clarifications

### Session 2026-12-03

- This feature is primarily a decision investigation. Basic comparison of both candidates does not require either to be deployed.
- Never compare audit streaming and dashboard caching as interchangeable solutions. Evaluate each against the applicable problem and simpler alternatives.
- An unapproved ADR is evidence to discuss. New implementation work requires its own approved scope.

## Testing expectations and Definition of Done

Use SPEC-017 reproductions or falsifiable functional acceptance, tabletop timings, explicit limits and independent contract checks. Label any projected value or proposed follow-up experiment as such. The maintainer authors the evidence and submits the design reasoning, failure outcomes, and applicable compatibility decisions for review. Only the maintainer approves completion.

## Prerequisites and reading

Know transaction boundaries, replay and uncertain result semantics. Review partition ordering and durable records separately from derived cache freshness, then plan an approved experiment if proof remains needed. [Apache Kafka 4.1 design and semantics](https://kafka.apache.org/41/design/design/) · [Apache Kafka 4.1 consumer configuration](https://kafka.apache.org/41/configuration/consumer-configs/) · [Redis cache-aside](https://redis.io/docs/latest/develop/use-cases/cache-aside/) · [Redis key eviction](https://redis.io/docs/latest/develop/reference/eviction/) · [PostgreSQL notification contract](https://www.postgresql.org/docs/18/sql-notify.html) · [PostgreSQL logical decoding](https://www.postgresql.org/docs/18/logicaldecoding.html) · [Designing Data-Intensive Applications](https://dataintensive.net/) · [Chris Richardson Transactional Outbox pattern](https://microservices.io/patterns/data/transactional-outbox.html) · [Redis Lua scripting](https://redis.io/docs/latest/develop/programmability/eval-intro/).

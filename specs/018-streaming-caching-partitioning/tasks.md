# Tasks — Partitioning, Streaming and Caching Evaluation

**Feature** `SPEC-018`

**Inputs** [Specification](spec.md), [plan](plan.md), [research](research.md), [behavioral contracts](contracts/behavior.md), and [quickstart](quickstart.md).

**Paths** Write decision evidence near this specification and a proposed ADR following the existing repository convention. Exact future adapter boundaries remain deferred. Evidence belongs with the task review. Existing module boundaries and filenames are revalidated upon activation.

**Engineering loop** These tasks keep their original field names. Read them as: **Reproduce** → *Problem and context*; **Understand** → *Learning objectives* and *Design questions*; **Design** → *Constraints and invariants*; **Build** → *Expected behavior*; **Prove** → *Acceptance criteria* and *Required test scenarios*; **Evaluate** → the *Evaluate* bullet. See the [engineering loop](../../docs/learning/ENGINEERING_LOOP.md).

## Phase 1 — Setup and foundation

Confirm [SPEC-017](../017-observability-capacity-engineering/spec.md) against actual contracts. Verify JDK 25 and the current wrapper. The implementation task list starts with T001.

## Phase 2 — User Story 1 (P1)

Identify one primary workload and evaluate documented baseline performance and acceptance criteria with an ADR gate.

### T001 — Qualify an evidence-backed requirement
- [ ] T001 [US1] Document a concrete streaming or caching problem and compare it with simpler PostgreSQL-centered alternatives.
  - **Dependencies** SPEC-017 prerequisite gate.
  - **Reproduce** Take the bottleneck or missing capability SPEC-017 recorded and reproduce it on the PostgreSQL baseline with the SPEC-017 load generator. If SPEC-017 found none at the target load, raise the offered load until throughput or latency breaks its budget, and use that ceiling.
  - **Evaluate** Record the threshold at which the simplest PostgreSQL-only fix (index, batch size, read replica, materialized view) stops being enough.
  - **Problem and context** New infrastructure can look desirable before any application needs replay or faster read projections.
  - **Learning objectives** Outcome definitions, measurement design, requirement falsifiability, cost of change.
  - **Constraints and invariants** Prefer existing measurement evidence or explicit observable required functionality as the gate. (INV-001, INV-003).
  - **Expected behavior** A reasoned intake records baseline behavior, at least two alternatives, and the gap the candidates must close. The evaluation continues even when the gap is small, because retain is a result T005 must justify.
  - **Acceptance criteria** Identify one reproducible gap or required capability and a threshold that would justify retain/defer.
  - **Required test scenarios** A bottleneck disappears after indexing, false freshness measurement, required audit replay with defined retention. Failure cases FS-004.
  - **Design questions** Is this a read-hotspot, retention, consumer independence or another concrete need? How would a simpler approach meet it?
  - **Primary sources** [PostgreSQL notification contract](https://www.postgresql.org/docs/18/sql-notify.html) · [PostgreSQL logical decoding](https://www.postgresql.org/docs/18/logicaldecoding.html) · [Designing Data-Intensive Applications](https://dataintensive.net/).
  - **Review focus** Inspect the equivalence of alternative workloads and relevance of required guarantees.
  - **Definition of Done** Submit an evidence intake document with reproducible inputs and a gate outcome.
  - **Traceability** FR-001, NFR-001, SC-001.

## Phase 3 — User Story 2 (P2)

Trace representative commit, read, failure and recovery timelines without requiring proposed infrastructure in the existing runtime.

### T002 — Model lifecycle streaming and non-atomic delivery
- [ ] T002 [US2] Evaluate a hypothetical Kafka event-feed design against simpler alternatives and trace broker and consumer failure windows.
  - **Dependencies** T001.
  - **Reproduce** Replay the SPEC-012 outbox relay with a consumer that needs independent replay from an arbitrary point in history, and show what the webhook design cannot provide.
  - **Evaluate** Compare per-run ordering, retention and replay cost of the existing outbox relay with an outbox relay publishing to Kafka.
  - **Problem and context** A durable transition can commit without successful publication, and replays can duplicate delivery or downstream effects.
  - **Learning objectives** Partitions, order scope, consumer groups, offsets, reassignment, relaying the SPEC-012 outbox to a broker, backpressure and poison events.
  - **Constraints and invariants** PostgreSQL authority remains unchanged. An application DB commit and broker acceptance carry different guarantees. (INV-001, INV-002, INV-004).
  - **Expected behavior** An ordering, retention and effect model explains delay, replay, duplicate delivery and invalid-message handling.
  - **Acceptance criteria** Compare one lifecycle event trace across PostgreSQL-only and Kafka alternatives, including an uncertain acknowledgement and consumer reassignment.
  - **Required test scenarios** Crash after commit, duplicate publication, offset before external effect, reassigned consumer, poison event, broker outage. Failure cases FS-001, FS-002.
  - **Design questions** Which identity is stable across republishing? Does partition order fit the domain need? What consumer effects can be deduplicated atomically?
  - **Primary sources** [Apache Kafka 4.1 design and semantics](https://kafka.apache.org/41/design/design/) · [Apache Kafka 4.1 consumer configuration](https://kafka.apache.org/41/configuration/consumer-configs/) · [PostgreSQL logical decoding](https://www.postgresql.org/docs/18/logicaldecoding.html) · [Chris Richardson Transactional Outbox pattern](https://microservices.io/patterns/data/transactional-outbox.html).
  - **Review focus** Limit exactly-once claims to evidence and trace consumer uncertainty separately from broker durability.
  - **Definition of Done** Submit delivery and role timeline, required tests for any later implementation, and operating and schema-change questions.
  - **Traceability** FR-002, NFR-002, SC-002.

### T003 — Model bounded dashboard caching and fallback
- [ ] T003 [US2] Evaluate a hypothetical Redis read view for a measured hotspot and document its failure/freshness envelope.
  - **Dependencies** T001.
  - **Reproduce** Load the operator dashboard queries from SPEC-010 at the measured hot rate and observe primary database load; then simulate simultaneous expiry of cached entries (a stampede) in a tabletop timeline.
  - **Evaluate** Compare an indexed or materialized PostgreSQL view with a cache-aside design for freshness, load and failure behaviour.
  - **Problem and context** Derived dashboard data can go stale or drive a flood of source-of-truth queries when cache entries disappear.
  - **Learning objectives** Cache-aside, TTL and eviction, atomic update scope, invalidation, stampede and degraded fallback.
  - **Constraints and invariants** A stale or unavailable projection cannot authorize scheduling, leasing, or task state changes. (INV-001, INV-002, INV-004).
  - **Expected behavior** A clear contract states acceptable staleness and what occurs on miss, eviction, disconnect and restoration.
  - **Acceptance criteria** Trace an updated run seen by a stale dashboard, simultaneous expiry and cache outage without any authoritative write effect.
  - **Required test scenarios** Cache stampede, noisy eviction, lost invalidation, delayed refill, connection failure and primary read pressure. Failure cases FS-003.
  - **Design questions** Where is read freshness measured? What would cache-side atomicity guarantee and what changed independently in PostgreSQL?
  - **Primary sources** [Redis cache-aside](https://redis.io/docs/latest/develop/use-cases/cache-aside/) · [Redis key eviction](https://redis.io/docs/latest/develop/reference/eviction/) · [PostgreSQL notification contract](https://www.postgresql.org/docs/18/sql-notify.html) · [Redis Lua scripting](https://redis.io/docs/latest/develop/programmability/eval-intro/).
  - **Review focus** Check source authority and fallback resource limits, read scope and privacy.
  - **Definition of Done** Submit freshness and fallback reasoning with measured baseline or an explicit follow-up experiment proposal.
  - **Traceability** FR-003, NFR-002, SC-002.

## Phase 4 — User Story 3 (P3)

Review the measured baseline, semantics and failure comparison and record one candidate, defer or retain decision.

### T004 — Compare operation failure and rollback costs
- [ ] T004 [US3] Compare candidate outage effects, replay/rebuild procedures, security, operating load, and rollback conditions.
  - **Dependencies** T002, T003.
  - **Reproduce** Walk through a tabletop outage of each candidate: broker down for an hour, cache flushed at peak.
  - **Evaluate** Estimate operating cost (on-call, upgrades, monitoring) against the measured benefit.
  - **Problem and context** A derived path may improve user-facing latency or delivery while increasing recovery complexity and support cost.
  - **Learning objectives** Failure modeling, compatibility, independent consumer recovery, progressive engineering decisions.
  - **Constraints and invariants** Preserve authoritative baseline and label hypothetical observations distinctly. (INV-001, INV-002, INV-003, INV-004).
  - **Expected behavior** The same failure story identifies both the cost of the candidate dependency and its baseline alternative.
  - **Acceptance criteria** Demonstrate a tabletop loss/recovery/rollback plan across applicable failure windows and verify the authority decision remains with PostgreSQL.
  - **Required test scenarios** Lost broker, delayed offset recovery, retention coverage insufficient, entirely empty cache, repeated state reconstruction. Failure cases FS-001, FS-002, FS-003, FS-004.
  - **Design questions** What would the team need to operate and retain? During rollback, which derived data are lost, and which can be rebuilt?
  - **Primary sources** [Apache Kafka 4.1 design and semantics](https://kafka.apache.org/41/design/design/) · [Redis cache-aside](https://redis.io/docs/latest/develop/use-cases/cache-aside/) · [PostgreSQL logical decoding](https://www.postgresql.org/docs/18/logicaldecoding.html) · [Designing Data-Intensive Applications](https://dataintensive.net/) · [Chris Richardson Transactional Outbox pattern](https://microservices.io/patterns/data/transactional-outbox.html).
  - **Review focus** Look for silent dependency on a non-authoritative projection and undeclared retention or security assumptions.
  - **Definition of Done** Provide comparative cost and failure evidence, limits, rollback and future validation plan.
  - **Traceability** FR-004, NFR-001, NFR-002, SC-002.

### T005 — Record a defer retain or propose-adoption recommendation
- [ ] T005 [US3] Write the decision evidence and prepare a separate proposed ADR only if an adoption recommendation passes the gate.
  - **Dependencies** T004.
  - **Reproduce** Revisit the T001 threshold with the latest evidence and confirm it still holds.
  - **Evaluate** State what evidence would reverse your decision and when to re-check it.
  - **Problem and context** An unreviewed candidate can become an accidental production assumption.
  - **Learning objectives** Evidence-based ADRs, compatibility constraints, operational trade-offs and decision maintenance.
  - **Constraints and invariants** Evaluation is required but yields no automatic implementation or approval. (INV-001, INV-003, INV-004).
  - **Expected behavior** An explicit retain/defer/recommend outcome states what evidence would reverse it.
  - **Acceptance criteria** Record baseline and candidate trade-offs, adoption/retention rationale and failure validation. If proposing adoption, present a separate unapproved ADR.
  - **Required test scenarios** No measured gap, clear requirement currently unsupported, evidence becomes outdated, operations budget exceeded. Failure cases FS-004.
  - **Design questions** What is implementable without the extra service? If a candidate is adopted later, what smallest safe scope can be separately approved?
  - **Primary sources** [Apache Kafka 4.1 design and semantics](https://kafka.apache.org/41/design/design/) · [Redis cache-aside](https://redis.io/docs/latest/develop/use-cases/cache-aside/) · [PostgreSQL logical decoding](https://www.postgresql.org/docs/18/logicaldecoding.html) · [Designing Data-Intensive Applications](https://dataintensive.net/).
  - **Review focus** Ensure evidence matches the problem, projected results are labeled, and approval remains separate.
  - **Definition of Done** Submit the decision and any proposed ADR to maintainer review, with rollback and revisit conditions.
  - **Traceability** FR-005, NFR-001, NFR-002, SC-003.

### T006 — Prototype partitioned scheduler ownership

- [ ] T006 [US4] Partition runs into shards owned by leased, fenced schedulers and compare with the leaderless baseline.
  - **Dependencies** T001, SPEC-009 T007.
  - **Reproduce** Show the measurement (SPEC-017, or the raised load from T001) where adding schedulers stops helping because of the serialized admission section. If another limit comes first, record it and raise the scheduler count until the critical section dominates.
  - **Understand** Explain hash and range partitioning, consistent hashing, rebalancing,
    shard leases with fencing (Temporal `RangeID`), and why global limits (pools) become cross-shard coordination.
  - **Design** Choose shard count, assignment, ownership protocol (reuse SPEC-009 T006 and SPEC-011 T004), and pool-limit strategy.
  - **Build** A prototype on PostgreSQL only.
  - **Prove** Ownership moves during failure with no double scheduling (SPEC-011 history checker), and pool limits hold or are explicitly per-shard.
  - **Evaluate** Compare throughput, latency, failover time and complexity with SPEC-009. Record a retain or adopt decision.
  - **Read** *DDIA* ch. 6, [Temporal history service](https://github.com/temporalio/temporal/blob/main/docs/architecture/history-service.md),
    Karger et al., "Consistent Hashing and Random Trees" (STOC 1997).
  - **Done when** The comparison and decision are reviewed.

## Dependencies & Execution Order

| Task | Prerequisites | Coverage |
| --- | --- | --- |
| T001 | SPEC-017 | FR-001, NFR-001, INV-001, INV-003, SC-001, FS-004 |
| T002 | T001 | FR-002, NFR-002, INV-001, INV-002, INV-004, SC-002, FS-001, FS-002 |
| T003 | T001 | FR-003, NFR-002, INV-001, INV-002, INV-004, SC-002, FS-003 |
| T004 | T002, T003 | FR-004, NFR-001, NFR-002, INV-001, INV-002, INV-003, INV-004, SC-002, FS-001, FS-002, FS-003, FS-004 |
| T006 | T001, SPEC-009 T007 | FR-006 |
| T005 | T004 | FR-005, NFR-001, NFR-002, INV-001, INV-003, INV-004, SC-003, FS-004 |

## Implementation Strategy

Stop after recording an honest decision. Continue to a separately approved ADR only if adoption is warranted, with its own scoped evidence and follow-up. Run the feature evidence and review before the maintainer approves the task. Report hypotheses and measurements separately.

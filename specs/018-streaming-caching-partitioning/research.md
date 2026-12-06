# Research — Optional: Partitioning, Streaming and Caching Evaluation

**Feature** `SPEC-018` · **Prepared** 2026-12-03

Kafka documentation describes independent consumers and ordering and transactional semantics within supported Kafka contexts. Redis documentation describes cache expiration and eviction. FlowEngine considers these mechanisms only for named problems.

## Retain baseline as default

**Decision** Start with PostgreSQL-only adjustments and evidence from the existing system.

**Rationale** Added infrastructure creates new operational and consistency obligations. A shared dashboard query hotspot and independent event replay are different problems.

**Alternatives and trade-offs** Compare indexing, bounded pagination, projections, polling or notifications combined with durable state. Assess PostgreSQL logical decoding where compatible and measurable.

**Decision retained by maintainer** Propose experimental acceptance if the baseline cannot meet the concrete need. Identify owners and operational constraints first. [PostgreSQL notification contract](https://www.postgresql.org/docs/18/sql-notify.html) · [PostgreSQL logical decoding](https://www.postgresql.org/docs/18/logicaldecoding.html) · [Designing Data-Intensive Applications](https://dataintensive.net/).

## Kafka for independent lifecycle events

**Decision** Consider a Kafka audit stream only when independent replay or distribution makes its costs worthwhile.

**Rationale** Partitions impose ordering scope and offsets describe consumer progress. Kafka transactions may provide guarantees within supported Kafka pipelines, and they do not commit the application database or an arbitrary external effect.

**Alternatives and trade-offs** Compare database read projections, outbox delivery and logical decoding. Publication and progress replay can duplicate events. Consumers need declared idempotency and poison-event and backpressure policies.

**Decision retained by maintainer** Choose event identity, order and evolution scope, partition and consumer boundaries, retention and replay ownership only if the decision proceeds. [Apache Kafka 4.1 design and semantics](https://kafka.apache.org/41/design/design/) · [Apache Kafka 4.1 consumer configuration](https://kafka.apache.org/41/configuration/consumer-configs/) · [PostgreSQL logical decoding](https://www.postgresql.org/docs/18/logicaldecoding.html) · [Chris Richardson Transactional Outbox pattern](https://microservices.io/patterns/data/transactional-outbox.html).

## Redis for optional dashboard views

**Decision** Consider a read-only cache for aggregate status queries if evidence supports it.

**Rationale** Eviction and TTL bound parts of cache lifecycle but do not alone specify read freshness or avoid concurrent refill/invalidation races.

**Alternatives and trade-offs** Compare a tuned primary read or database materialized/derived view with cache-aside, differentiated cache expiry and rate handling. Evaluate stampede, restart, eviction, and primary fallback.

**Decision retained by maintainer** Choose acceptable freshness, degraded behavior, key policy and memory budget. Keep authoritative state and ownership checks outside cache state. [Redis cache-aside](https://redis.io/docs/latest/develop/use-cases/cache-aside/) · [Redis key eviction](https://redis.io/docs/latest/develop/reference/eviction/) · [PostgreSQL notification contract](https://www.postgresql.org/docs/18/sql-notify.html) · [Redis Lua scripting](https://redis.io/docs/latest/develop/programmability/eval-intro/).

## Reading exercise

Describe the behavior during a broker publish retry or a stale cache hit using the concrete approval criteria. Then identify a PostgreSQL-only alternative and the evidence that would eliminate each option. The [project bibliography](../../docs/learning/README.md) provides further reading. Publisher-verified topics are sufficient when edition-specific numbering would add ambiguity.

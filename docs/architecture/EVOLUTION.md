# Architecture evolution

Each row names a problem that justifies the next boundary. Status and
dependencies live in the [roadmap](../ROADMAP.md) and [dependency graph](../SPEC_DEPENDENCIES.md).
Promotion requires evidence from the relevant manual exercises. Revised
2026-12-05 ([curriculum review](../CURRICULUM_REVIEW.md)).

| Stage | Starting limitation (reproduce it) | Introduce and demonstrate | Boundary to keep clear |
| --- | --- | --- | --- |
| SPEC-001 · Java laboratory | Lost updates, invisible writes, deadlocks, unbounded backlogs. | Bounded FIFO, worker pool, result and interrupt contracts, JCStress. | Queue waiting and executor rejection have separate contracts. |
| SPEC-002–003 · Model and runtime costs | Aliased "immutable" definitions, deep-graph stack overflow, unexplained heap and benchmark numbers. | Frozen versions, scheduler read model, measurement methodology. | Structure (topology) versus runtime eligibility. Measure before optimizing. |
| SPEC-004–005 · Local engine | Double-scheduled joins, flaky timing tests, retry storms, meaningless state combinations. | Level-triggered readiness, deterministic simulation, priority with a starvation bound, explicit state machine. | Logical outcome versus physical body exit. |
| SPEC-006 · Isolation | An uncancellable task, connection floods from virtual threads, CPU work starving I/O. | Supervised subprocess execution and an execution port with two real environments. | Process boundary for termination. In-process strategies for cooperative work. |
| SPEC-007–008 · Durability | Process exit erases state. Acknowledged writes lost without `force`. | Journal laboratory, then PostgreSQL authority with MVCC-aware design. | The journal is a comparator. PostgreSQL is the authority (ADR 0005, 0007). |
| SPEC-009 · Shared coordination | Two correct schedulers overbook together. Batches starve work. Dead schedulers strand work. | Database claims, serialized weighted admission, recovery timers, leader-elected comparator. | Claim uniqueness versus global capacity. Suspicion versus proof of death. |
| SPEC-010 · Service shell | Wiring and transaction boilerplate. Proxy pitfalls. | Spring Boot `flow-server` around framework-free core. | Spring only in adapters (ADR 0009). |
| SPEC-011 · Remote execution | Paused workers return and overwrite results. Lost replies double-apply. | Execution API, leases on one clock, fencing, idempotent operations, history checking. | Fencing protects only what checks the token. |
| SPEC-012 · Effects and services | Double payments, lost webhooks, retry storms, stranded sagas. | Ledger service with keys and tokens, outbox, inbox, resilience policies, compensation, reconciliation. | Each service owns its data. Exactly-once requires the receiver. |
| SPEC-013–016 · Time, data, fan-out, waiting | DST duplicates, oversized outputs, partial expansion, waits holding slots. | Interval identity, typed small outputs and claim checks, frozen membership, durable triggers. | Calendar intent, output identity, mapped identity and wait occurrence each have their own semantics. |
| SPEC-017 · Evidence at scale | Flattering p99s, cardinality blow-ups, untraceable slow runs, expensive retention. | SLOs, tracing, queueing models, partitioned history, chaos runs, capacity plan. | Correctness gates every number. |
| SPEC-018 · Evaluation | A measured limit the baseline cannot meet, found by SPEC-017 or by raising the load in SPEC-018 T001. | Sharded ownership, broker relay or cache, only with an approved ADR. | PostgreSQL stays authoritative. |

## Rationale for the sequence

- Tools before claims: measurement (SPEC-001 labs, SPEC-003) precedes any feature that makes performance claims.
- Mechanism before framework: a journal before PostgreSQL, and a mini container and proxy before Spring.
- One new failure mode per stage: threads (001–006), crashes (007–008), processes sharing a database (009), the network (011), other services (012).
- Features over time and data (013–016) come after the distributed core because each one adds durable identity that must survive the failures already studied.

When activating a feature, compare its assumptions with the actual APIs,
stored data, measured constraints and review findings of its prerequisites.
Amend the roadmap first when scope changes, then update the dependent specs.

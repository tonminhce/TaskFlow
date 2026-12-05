# Research — External Effects, Idempotency and the Outbox

**Feature** `SPEC-012` · **Prepared** 2026-12-05

## Decisions and alternatives

### Idempotency keys

**Evidence** Stripe stores the key with the request and its result, and returns the stored result on retry. [Stripe idempotency](https://stripe.com/blog/idempotency).

**Implication for FlowEngine** Key, fingerprint, result and effect commit together.

### Outbox

**Evidence** Writing an event to an outbox table in the same transaction avoids dual writes, and a relay delivers at least once. [Transactional outbox](https://microservices.io/patterns/data/transactional-outbox.html). Temporal uses the same idea for transfer tasks.

**Implication for FlowEngine** FlowEngine lifecycle notifications use an outbox on PostgreSQL alone.

### Sagas

**Evidence** Long-lived transactions as a sequence of local transactions with compensations (Garcia-Molina & Salem, 1987).

**Implication for FlowEngine** FlowEngine is itself a saga orchestrator.

## Questions to carry into the design review

- Which effects can only the receiver deduplicate?
- What is the longest a lifecycle event can stay undelivered, and who notices?
- Which saga anomaly would a concurrent reader observe?

## Prior art

See the Prior art section of [spec.md](spec.md), the [Airflow research](../../docs/research/AIRFLOW_ARCHITECTURE.md) and [other systems](../../docs/research/OTHER_SYSTEMS.md).

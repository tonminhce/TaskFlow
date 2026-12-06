# Feature Specification — External Effects, Idempotency and the Outbox

**Feature** `SPEC-012` · `012-external-effects-idempotency-outbox`

**Prepared** 2026-12-05 · **Revised** 2026-12-06 (adds task callbacks and notifications, User Story 5, T008)

**Status** Prepared for manual work after SPEC-011. Requires acceptance of [ADR 0009](../../docs/adr/0009-service-decomposition-and-spring-boot-adapters.md) at activation.

**Input** [Roadmap SPEC-012](../../docs/ROADMAP.md#spec-012--external-effects-idempotency-and-the-outbox-new). Added by the [curriculum review](../../docs/CURRICULUM_REVIEW.md) so that microservice data ownership, dual writes and sagas are built, not only discussed.

## Problem and learning objectives

FlowEngine's guarantees end at its own database. SPEC-011 made metadata safe
against stale workers, but a task that posts a payment to another service can
still post it twice: a lost response leads to a retry, and a paused worker can
call the service after losing its lease. Notifying other systems that a run
finished has the mirror-image problem: commit, then send, and a crash in
between loses the notification. Send, then commit, and a rollback leaves a lie.

Build a second service with its own database, the **ledger**, and make these
failures visible and then impossible, as far as each technique allows. Learn
service boundaries and data ownership, idempotency keys with request
fingerprints, fencing tokens validated at the resource, timeouts with deadline
propagation, retry budgets and circuit breakers, the dual-write problem, the
transactional outbox, the idempotent consumer (inbox), sagas with compensation,
and reconciliation of unknown outcomes.

## Reproduce first

1. A task posts a 100.00 transfer, the response is dropped, and the task retries: the account is debited twice.
2. A worker paused past its lease (SPEC-011) resumes and posts a transfer that the new owner already posted.
3. The control plane commits "run succeeded" and then calls a webhook, and the process is killed between the two. The webhook never fires.
4. The ledger is slow. Each layer retries 3 times. One request becomes 27 at the ledger, and every worker thread waits on it.
5. A three-step transfer workflow fails at step 3 and leaves funds reserved forever.

## Scope

A `ledger-service` (Spring Boot, its own PostgreSQL schema or database, its own
API) that cooperates with FlowEngine: idempotency keys, fencing-token checks,
status lookup. FlowEngine gains a transactional outbox for run lifecycle
events with a relay, a webhook consumer that deduplicates, timeout/deadline and
retry-budget policies for task calls, a circuit breaker, a compensating saga
workflow, a reconciliation job, and task callbacks and notifications delivered
through the outbox.

### Non-goals

Kafka (an outbox relay to a broker is a SPEC-018 evaluation), distributed
transactions or two-phase commit (studied, not built), a real payment network,
and exactly-once claims without receiver cooperation.

## User Scenarios & Testing

### User Story 1 — Post each logical payment once (P1)

**Independent test** Replay the reproduce-first histories 1 and 2 against the ledger.

1. A retry with the same idempotency key returns the original result. The same key with a different request is rejected as a conflict.
2. A transfer carrying a stale fencing token is rejected by the ledger.

### User Story 2 — Never lose or invent a lifecycle notification (P2)

**Independent test** Kill the control plane at every point around commit and delivery.

1. Every committed run outcome is eventually delivered to the webhook consumer at least once, and no uncommitted outcome is ever delivered.
2. The consumer applies each event once, even when it is delivered several times.

### User Story 3 — Fail fast instead of cascading (P3)

**Independent test** Make the ledger slow or unavailable under load.

1. Deadlines propagate, total retries stay within a budget, and the circuit opens and recovers.

### User Story 4 — Compensate and reconcile (P4)

**Independent test** Fail a multi-step transfer at each step. Then lose the response of a posting entirely.

1. Each failure leads to a consistent end state through compensations, which are themselves idempotent.
2. A reconciliation job classifies every uncertain effect as applied or not applied, using the ledger's status lookup.

### User Story 5 — Notify the on-call engineer when a task fails (P5)

A workflow declares a failure callback that posts to a chat webhook and a
success callback that records an audit line. A failing callback never changes
the task's outcome, and a crash never loses or doubles a notification beyond
what the receiver can deduplicate. This is Airflow's `on_failure_callback` and notifiers.

**Independent test** Fail a task, kill the control plane around the commit, and
make the notification endpoint slow and then failing.

1. Each final task outcome that declares a callback produces exactly one callback event in the outbox, committed with the outcome.
2. A callback that fails or times out is retried within its budget and then recorded as failed, while the task and run outcome stay unchanged.

## Requirements

- **FR-001** The ledger MUST own its data. FlowEngine MUST NOT read or write ledger tables.
- **FR-002** The ledger MUST accept an idempotency key per posting, store it with a request fingerprint and the result in the same transaction as the posting, return the stored result for an exact replay, and reject a divergent replay.
- **FR-003** The ledger MUST validate a fencing token per work scope and reject tokens lower than the highest seen.
- **FR-004** Run lifecycle events MUST be written to an outbox in the same transaction as the state change, and a relay MUST deliver them at least once, in order per run.
- **FR-005** The webhook consumer MUST deduplicate events by event identity within its own transaction.
- **FR-006** Task calls to services MUST carry a deadline, MUST bound total retries with a budget, and MUST stop calling a failing dependency through a circuit breaker.
- **FR-007** A multi-step transfer workflow MUST define a compensation for each completed step and reach a documented consistent state after a failure at any step.
- **FR-008** A reconciliation job MUST resolve uncertain effects using the ledger's status lookup and report what remains unresolved.
- **FR-009** A task or workflow MAY declare callbacks for success, failure and retry. The callback event MUST be written to the outbox in the transaction that records the outcome. Callback execution MUST happen outside the scheduler's critical path, MUST be bounded by a deadline and retry budget, MUST carry an event identity for receiver deduplication, and MUST NOT change the task or run outcome.
- **NFR-001** Each service has its own schema and migration history. Contracts between services are versioned.
- **NFR-002** Build a minimal circuit breaker and retry budget by hand first: a closed/open/half-open state machine with tests. Resilience4j may be added afterwards only as a comparison, with the differences recorded (Constitution: frameworks must not perform the learning exercise).

## Success Criteria

- **SC-001** The five reproduce-first histories are demonstrated and then prevented or made visible.
- **SC-002** Crash tests around the outbox show no lost and no invented notifications.
- **SC-003** A load test with a degraded ledger stays within the retry budget, and the breaker's state transitions are visible.
- **SC-004** The saga reaches a consistent state from every failure point, and reconciliation resolves or flags every uncertain posting.
- **SC-005** Crash tests around a failing task show one callback event per declared outcome, a slow or failing receiver does not delay scheduling, and every callback ends delivered or visibly failed.

## Prior art

- Airflow does not fence external systems. Task authors must make operators idempotent. Its callbacks and notifications run after state commits, without an outbox.
- Temporal writes transfer and timer tasks in the same transaction as workflow
  state, and a queue processor delivers them to the matching service: a
  transactional outbox inside the engine ([other systems](../../docs/research/OTHER_SYSTEMS.md)).
- Stripe's idempotency keys, Chris Richardson's outbox, inbox and saga patterns,
  and Garcia-Molina & Salem's original Sagas paper (1987) are the primary references.

## Definition of Done

All stories demonstrated with crash and fault evidence, service boundaries
respected, decisions recorded, and the maintainer approves completion.

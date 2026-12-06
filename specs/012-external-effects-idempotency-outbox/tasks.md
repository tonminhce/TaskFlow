# Tasks — External Effects, Idempotency and the Outbox

**Feature** `SPEC-012`

**Input** [Requirements](spec.md), [plan](plan.md), [research](research.md),
[quickstart](quickstart.md). New modules: `ledger-service` (created at
activation). Outbox code belongs in `flow-persistence` and `flow-server`. Each
task follows the [engineering loop](../../docs/learning/ENGINEERING_LOOP.md).

**Track tasks activated with this feature** ([ADR 0010](../../docs/adr/0010-cross-cutting-tracks.md)): SPEC-019 T005 extended with the ledger, T006 (rolling deploys), SPEC-020 T007 (threat model).

## Phase 1 — Setup

Create the ledger's database or schema with its own role and migrations
([local database guide](../../docs/LOCAL_DATABASE.md)). Write the ledger's
domain in one paragraph: accounts, postings, balance, double-entry.

## Phase 2 — Exactly-once effects need the receiver (US1)

### T001 — Build the ledger service and make postings idempotent

- [ ] T001 [US1] Create `ledger-service` with idempotency keys and request fingerprints.
  - **Dependencies** SPEC-011.
  - **Reproduce** Reproduce-first history 1: drop the posting response with the fault proxy and retry. Observe a double debit.
  - **Understand** Explain why the sender alone cannot achieve exactly-once, and why
    the key, the fingerprint, the result and the posting must commit together. Explain key scope and retention.
  - **Design** Choose key format, fingerprint (which fields), storage, the response for an in-flight duplicate, and expiry.
  - **Build** The service and idempotent posting (FR-001, FR-002).
  - **Prove** Exact replay, divergent replay, concurrent duplicates (two requests with one key at once), and replay after a ledger restart.
  - **Evaluate** Record storage cost and the guarantees that end when keys expire.
  - **Read** [Stripe: designing robust APIs with idempotency](https://stripe.com/blog/idempotency), [IETF draft Idempotency-Key header](https://datatracker.ietf.org/doc/draft-ietf-httpapi-idempotency-key-header/).
  - **Done when** All replay cases pass against the running service.

### T002 — Validate fencing tokens at the resource

- [ ] T002 [US1] Make the ledger reject stale workers.
  - **Dependencies** T001, SPEC-011 T004.
  - **Reproduce** Reproduce-first history 2: the `SIGSTOP` timeline, but the late write goes to the ledger, where SPEC-011's fencing does not reach.
  - **Understand** Explain why the token must be checked by the system that applies
    the effect, and why idempotency keys alone do not stop a stale owner with a different request.
  - **Design** Choose the fencing scope (per work item or per account) and how the ledger stores the highest token seen.
  - **Build** Token validation (FR-003).
  - **Prove** Stale, equal and newer tokens, and concurrent requests with different tokens.
  - **Evaluate** Discuss which external systems you could not change, and what you would do for them (reconciliation, T007).
  - **Read** Kleppmann, [How to do distributed locking](https://martin.kleppmann.com/2016/02/08/how-to-do-distributed-locking.html).
  - **Done when** The timeline is defeated at the ledger.

## Phase 3 — Notifications without dual writes (US2)

### T003 — Reproduce the dual-write problem and build an outbox

- [ ] T003 [US2] Write lifecycle events transactionally and relay them at least once.
  - **Dependencies** T001, SPEC-010.
  - **Reproduce** Reproduce-first history 3 in both orders (commit-then-send and send-then-commit), killing the process between the two steps.
  - **Understand** Explain why no ordering of two independent writes is safe, the outbox pattern,
    why the relay gives at-least-once delivery, and how per-run ordering interacts with parallel relays.
  - **Design** Choose the outbox schema, the relay's claim strategy (reuse SPEC-009 T002), retry and backoff,
    poison-event handling, and cleanup. Compare polling, `LISTEN/NOTIFY` as a hint, and logical decoding (CDC).
  - **Build** The outbox and relay (FR-004).
  - **Prove** Crash at every point: before commit, after commit, during delivery, after delivery before marking sent. Also two relays at once.
  - **Evaluate** Measure delivery latency and database cost for polling intervals.
  - **Read** Chris Richardson, [Transactional outbox](https://microservices.io/patterns/data/transactional-outbox.html),
    [PostgreSQL logical decoding](https://www.postgresql.org/docs/current/logicaldecoding.html), *DDIA* ch. 11.
  - **Done when** No lost or invented events in crash tests.

### T004 — Consume idempotently

- [ ] T004 [US2] Build a webhook consumer that applies each event once.
  - **Dependencies** T003.
  - **Reproduce** Deliver the same event twice and out of order to a naive consumer that increments a counter.
  - **Understand** Explain the inbox pattern, and why the dedupe record must commit with the consumer's effect.
  - **Design** Choose where the consumer lives (inside the ledger, or a small notification service) and how it handles a gap in ordering.
  - **Build** The idempotent consumer (FR-005).
  - **Prove** Duplicates, reordering, consumer crash after effect and before acknowledgement.
  - **Evaluate** Discuss the "exactly-once processing = at-least-once delivery + idempotent effect" equation and its limits.
  - **Read** *Enterprise Integration Patterns* on Idempotent Receiver.
  - **Done when** Duplicate and crash tests pass.

## Phase 4 — Resilience (US3)

### T005 — Propagate deadlines, budget retries and break circuits

- [ ] T005 [US3] Keep a slow ledger from taking FlowEngine down.
  - **Dependencies** T002.
  - **Reproduce** Reproduce-first history 4: nested retries at three layers against a slow ledger. Count requests at the ledger and blocked worker threads.
  - **Understand** Explain retry amplification, deadline propagation (the remaining
    time travels with the request), retry budgets (a ratio of retries to requests),
    the circuit breaker's closed, open and half-open states, and load shedding.
  - **Design** Decide which single layer retries, the deadline header, the budget, and breaker thresholds. Build your own breaker first, then optionally compare it with Resilience4j (NFR-002).
  - **Build** The policies (FR-006).
  - **Prove** A slow ledger, a down ledger, and recovery, with request counts and breaker transitions recorded.
  - **Evaluate** Compare completion rate and latency with and without each mechanism.
  - **Read** Google SRE book, [Addressing Cascading Failures](https://sre.google/sre-book/addressing-cascading-failures/),
    *Release It!* (Nygard) on Circuit Breaker and Bulkhead, [Resilience4j](https://resilience4j.readme.io/).
  - **Done when** Load-test evidence is reviewed.

## Phase 5 — Sagas and reconciliation (US4)

### T006 — Orchestrate a saga with compensations

- [ ] T006 [US4] Model a multi-step transfer as a FlowEngine workflow with compensating tasks.
  - **Dependencies** T002, SPEC-005 T005.
  - **Reproduce** Reproduce-first history 5: fail the third step of reserve, post, notify, and find the reserved funds stranded.
  - **Understand** Explain sagas, compensating transactions (semantic undo, not rollback),
    orchestration versus choreography, and why compensations must be idempotent and retryable.
    Notice that FlowEngine itself is a saga orchestrator.
  - **Design** Express compensation using your trigger rules (for example `one_failed`),
    or decide that a new workflow construct is needed and justify it.
  - **Build** The saga workflow and the ledger operations it needs (FR-007).
  - **Prove** Failure injected at each step, a compensation that itself fails and is retried, and a worker crash mid-compensation.
  - **Evaluate** Discuss isolation anomalies sagas allow (a concurrent reader sees reserved funds) and countermeasures (semantic locks).
  - **Read** Garcia-Molina & Salem, "Sagas" (SIGMOD 1987), [microservices.io saga](https://microservices.io/patterns/data/saga.html).
  - **Done when** Every failure point ends consistent.

### T007 — Reconcile uncertain effects

- [ ] T007 [US4] Classify every uncertain posting as applied or not applied.
  - **Dependencies** T006.
  - **Reproduce** Lose both the response and the worker for a posting. Show that FlowEngine records an attempt with unknown effect.
  - **Understand** Explain why reconciliation (asking the source of truth) is the final safety net,
    and why it needs a lookup by idempotency key or business reference.
  - **Design** Define the reconciliation job, its schedule, its report, and the operator decision for unresolvable cases.
  - **Build** Status lookup in the ledger and the reconciliation job (FR-008).
  - **Prove** Applied, not applied, and ledger-unavailable cases, and the job's own idempotency.
  - **Evaluate** Record mean time to resolve and what still needs a human.
  - **Read** The [failure model](../../docs/architecture/FAILURE_MODEL.md#effect-reconciliation-exercises).
  - **Done when** The reconciliation report is reviewed.

### T008 — Deliver task callbacks and notifications through the outbox

- [ ] T008 [US5] Run declared success, failure and retry callbacks without losing them or letting them change outcomes.
  - **Dependencies** T004, T005.
  - **Reproduce** On a throwaway branch, call the notification webhook inside the
    scheduler right after committing a failure. (a) Kill the process between commit
    and call: the notification is lost. (b) Make the webhook take 30 seconds: every
    scheduling pass stalls. (c) Throw from the callback: the task is marked failed
    for the wrong reason or the pass aborts.
  - **Understand** Explain why a callback is the T003 dual-write problem again,
    why it must leave the scheduler's critical path, and where Airflow 3 runs
    callbacks (worker for task callbacks, DAG processor for DAG callbacks) and why.
  - **Design** Choose the callback declaration on the definition, the event
    payload and identity, who executes callbacks, and the deadline, retry budget
    and final-failure record (reuse T005).
  - **Build** Callback events in the outbox and a bounded callback executor (FR-009).
  - **Prove** All three reproductions fail against the fixed version, including
    kills around the outcome commit and a receiver that deduplicates by event identity (SC-005).
  - **Evaluate** Compare callbacks with an event subscription where receivers read
    the T003 lifecycle stream. Which one keeps the definition simpler, and which
    one gives operators more control?
  - **Read** [Airflow callbacks](https://airflow.apache.org/docs/apache-airflow/stable/administration-and-deployment/logging-monitoring/callbacks.html),
    [Airflow notifications](https://airflow.apache.org/docs/apache-airflow/stable/howto/notifications.html).
  - **Done when** Reproductions, fix and evaluation are reviewed.

## Dependencies & Execution Order

```text
T001 → T002 → T005
  │      └──→ T006 → T007
  └──→ T003 → T004 ─┐
          T005 ──────┴→ T008
```

## Traceability

| Success criterion | Tasks |
| --- | --- |
| SC-001 | T001 (history 1), T002 (2), T003 (3), T005 (4), T006 (5) |
| SC-002 | T003, T004 |
| SC-003 | T005 |
| SC-004 | T006, T007 |
| SC-005 | T008 |

NFR-001 is evidenced in T001 and T003 (separate schemas, versioned contracts). NFR-002 is evidenced in T005.

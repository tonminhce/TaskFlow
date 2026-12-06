# Tasks — Remote Workers, Leases and Fencing

**Feature** `SPEC-011`

**Input** [Requirements](spec.md), [plan](plan.md), [research](research.md),
[execution contract](contracts/execution.md), [failure scenarios](failure-scenarios.md),
[quickstart](quickstart.md). The worker goes in a new `flow-worker` module and
the API in `flow-server`. Each task follows the
[engineering loop](../../docs/learning/ENGINEERING_LOOP.md).

**Track tasks activated with this feature** ([ADR 0010](../../docs/adr/0010-cross-cutting-tracks.md)): SPEC-019 T005 (multi-service local environment), SPEC-020 T004 (scoped worker tokens).

## Phase 1 — Setup

Confirm SPEC-010's server, transaction rules and SPEC-009's admission. Choose the fault-injection tool.

## Phase 2 — Workers (US1)

### T001 — Design the execution API contract

- [ ] T001 [US1] Define worker operations, identity, versioning and error taxonomy.
  - **Dependencies** SPEC-010.
  - **Reproduce** Let a worker update task rows directly over JDBC. List what goes
    wrong: credentials everywhere, schema coupling, no authorization, no version boundary.
    Airflow 3 removed direct database access from workers for these reasons.
  - **Understand** Explain why each operation needs explicit outcomes: refused,
    conflict, retryable and acknowledged. Explain what "at-least-once request delivery" means for API design.
  - **Design** Define the operations in [contracts/execution.md](contracts/execution.md)
    concretely: payloads, operation identity, epoch, worker credential, and version negotiation.
  - **Build** The API endpoints in `flow-server` (FR-001).
  - **Prove** Wrong worker, wrong scope, unsupported version, and each error class.
  - **Evaluate** Compare with Airflow's Execution API routes.
  - **Read** [Airflow Execution API routes](https://github.com/apache/airflow/blob/619a787ac81e8b7c8a9102fc78e3f0b00625d04e/airflow-core/src/airflow/api_fastapi/execution_api/routes/task_instances.py#L152).
  - **Done when** The contract and tests are reviewed.

### T002 — Pull work with backpressure and drain

- [ ] T002 [US1] Build `flow-worker`: pull assignments within capacity, run them supervised, and drain.
  - **Dependencies** T001, SPEC-006 T005.
  - **Reproduce** Push assignments to workers regardless of their capacity, and overload one.
    Then poll every 10 ms with 20 workers and measure database load.
  - **Understand** Explain push versus pull, short polling versus long polling,
    and how pull provides natural backpressure (competing consumers).
  - **Design** Choose polling strategy, capacity declaration and drain protocol.
  - **Build** The worker (FR-002, FR-006).
  - **Prove** Two workers share load, a draining worker stops pulling, and a killed worker's work is recoverable after lease expiry.
  - **Evaluate** Measure assignment latency against polling interval and database load.
  - **Read** *Enterprise Integration Patterns* on Competing Consumers and Polling Consumer.
  - **Done when** Multi-worker evidence is reviewed.

## Phase 3 — Authority (US2)

### T003 — Grant leases on one clock

- [ ] T003 [US2] Lease ownership with heartbeats, using the database as the time authority.
  - **Dependencies** T002.
  - **Reproduce** Compute expiry on the worker with a clock skewed by 20 seconds (use an injected `Clock`), and show premature or late expiry.
  - **Understand** Explain why leases depend on bounded clock drift, why one authority
    should decide expiry, and why the worker must still stop *before* its lease ends
    by its own monotonic clock (a safety margin).
  - **Design** Choose lease duration, renewal interval, and the worker's self-stop rule.
  - **Build** Leases and renewal (FR-003).
  - **Prove** Renewal versus expiry races, worker clock skew in both directions, and database restart during renewal.
  - **Evaluate** Relate lease duration to failover time and false expiry rate.
  - **Read** Gray & Cheriton, "Leases: An Efficient Fault-Tolerant Mechanism for Distributed File Cache Consistency" (SOSP 1989),
    *DDIA* ch. 8 on unreliable clocks.
  - **Done when** Lease evidence is reviewed.

### T004 — Fence stale owners

- [ ] T004 [US2] Reject mutations from stale epochs atomically.
  - **Dependencies** T003.
  - **Reproduce** The reproduce-first `SIGSTOP` timeline: pause worker A past its lease, let B take epoch 42, resume A, and observe A's late completion winning.
  - **Understand** Explain why a lease alone cannot prevent this (A cannot know it
    was paused), and why a fencing token works only where it is checked. Explain the
    check-then-act race if the epoch is checked in a separate statement.
  - **Design** Decide where epochs live and how every worker mutation checks them in the same statement or transaction.
  - **Build** Fenced operations (FR-004, INV-007).
  - **Prove** The `SIGSTOP` timeline, late renewal, late start, late completion, and late release, all rejected without side effects.
  - **Evaluate** List what fencing does *not* protect: anything outside the database. SPEC-012 handles that.
  - **Read** Kleppmann, [How to do distributed locking](https://martin.kleppmann.com/2016/02/08/how-to-do-distributed-locking.html),
    Burrows, "The Chubby lock service" (OSDI 2006), sequencers section.
  - **Done when** The timeline test passes with fencing and fails without it.

## Phase 4 — Convergence (US3, US4)

### T005 — Make worker operations idempotent across lost replies

- [ ] T005 [US3] Apply each logical operation once and expose conflicting retries.
  - **Dependencies** T004.
  - **Reproduce** Drop the reply to a completion with the fault proxy, retry, and observe a double application (a second release or a duplicate history entry).
  - **Understand** Explain why the client cannot distinguish "not applied" from "applied, reply lost", and how a stored operation identity and result make retries safe.
  - **Design** Define operation-identity scope, retention, and the response to a divergent retry.
  - **Build** Idempotent operations (FR-005).
  - **Prove** Repeated, reordered and conflicting reports, and replay after a server restart.
  - **Evaluate** Estimate storage cost for operation records and choose a retention policy.
  - **Read** [Stripe idempotent requests](https://docs.stripe.com/api/idempotent_requests), [RFC 9110 idempotent methods](https://www.rfc-editor.org/rfc/rfc9110#name-idempotent-methods).
  - **Done when** Replay and conflict tests pass under injected reply loss.

### T006 — Inject network faults and bound every wait

- [ ] T006 [US3] Run the worker protocol through latency, drops and partitions.
  - **Dependencies** T005.
  - **Reproduce** Add 5 seconds of latency to every response, and watch a worker without client timeouts hang and miss its lease.
  - **Understand** Explain connect, read and overall timeouts, retry budgets, and why a timeout says nothing about whether the server applied the request.
  - **Design** Choose timeouts relative to the lease and the retry budget, and how the worker behaves during a partition.
  - **Build** The fault-injection setup and the worker's timeout policy (FR-006, FR-007).
  - **Prove** Latency, connection reset, a one-way partition, and a full partition longer than the lease.
  - **Evaluate** Record recovery time and duplicate body executions per fault type.
  - **Read** [Toxiproxy](https://github.com/Shopify/toxiproxy), Brooker, [Timeouts, retries, and backoff with jitter](https://aws.amazon.com/builders-library/timeouts-retries-and-backoff-with-jitter/).
  - **Done when** Fault-run evidence is reviewed.

### T007 — Check recorded histories against invariants

- [ ] T007 [US4] Build a history recorder and checker for the worker protocol.
  - **Dependencies** T006.
  - **Reproduce** Disable fencing from T004 and run randomized fault schedules. Confirm the checker finds the violation that example-based tests missed.
  - **Understand** Explain operation histories (invoke, ok, fail, info for unknown
    outcomes), why "info" operations must be treated as possibly applied, and what
    Jepsen and Elle check.
  - **Design** Choose recorded fields and the invariants to check (FR-008).
  - **Build** The recorder and the checker.
  - **Prove** Many seeded runs with zero violations, and a known-broken variant that the checker catches.
  - **Evaluate** Note what the checker cannot detect (liveness, unrecorded effects).
  - **Read** [Jepsen analyses](https://jepsen.io/analyses), Kingsbury & Alvaro, "Elle: Inferring Isolation Anomalies from Experimental Observations" (VLDB 2020).
  - **Done when** Checker results, including the caught broken variant, are reviewed.

### T008 — Route assignments through worker queues

- [ ] T008 [US5] Route each task to workers that serve its queue, without breaking capacity, fairness or fencing.
  - **Dependencies** T002, T004. Do it after T007 so the history checker covers routing.
  - **Reproduce** Run a task that needs a resource only one worker has on any
    worker that pulls it, and show it fail. Then add a queue filter to the pull
    query and fill one queue: show that `LIMIT n` batches of the busy queue keep
    another queue's work waiting (the SPEC-009 T004 starvation again).
  - **Understand** Explain how Airflow's `queue` attribute and Celery queues
    route work, why routing is a filter on who may claim, not a separate
    scheduler, and why a queue without a consumer is a liveness problem that only
    observability can reveal.
  - **Design** Choose how a task resolves its queue, how a worker declares its
    queues in the execution API, how the pull query stays starvation-aware per
    queue, and what the operator sees for an unserved queue.
  - **Build** Queue routing in assignment and the unserved-queue report (FR-009).
  - **Prove** Both reproductions fail against the fixed version, the history
    checker passes with routed work, and an unserved queue drains once a worker
    starts (SC-005).
  - **Evaluate** Compare routing by queue with routing by worker labels and
    selectors (Kubernetes node selectors). Which one would you need for
    heterogeneous capacity?
  - **Read** [Airflow Celery executor queues](https://airflow.apache.org/docs/apache-airflow-providers-celery/stable/celery_executor.html#queues),
    *Enterprise Integration Patterns* on Message Router.
  - **Done when** Reproductions, fix and evaluation are reviewed.

## Dependencies & Execution Order

```text
T001 → T002 → T003 → T004 → T005 → T006 → T007 → T008
```

## Traceability

| Success criterion | Tasks |
| --- | --- |
| SC-001 | T001, T002 |
| SC-002 | T003, T004 |
| SC-003 | T005–T007 |
| SC-004 | T003 |
| SC-005 | T008 |

NFR-001 is evidenced in T002 (worker technology choice, framework-free core). NFR-002 is evidenced in T005–T007 (identifiable, credential-free diagnostics).

# Research — Deferrable Tasks and Trigger Engine

**Feature** `SPEC-016` · **Prepared** 2026-12-03

Airflow uses deferral to move waiting out of worker execution and distinguishes worker capacity from pool slots. FlowEngine proposes a fixed initial release policy, controlled provider observations, and its own authority boundary.

## Durable registration

**Decision** Represent a wait and the corresponding lifecycle transition as recoverable authoritative intent.

**Rationale** A process can terminate after acceptance without ever registering a local callback. Local futures cannot preserve a wait through a restart.

**Alternatives and trade-offs** Compare a coordinated registration transition, recoverable staged intent, and callback-only registration. The last cannot meet committed wait recovery without other durable evidence.

**Decision retained by maintainer** Choose transaction and recoverable states based on the predecessor lifecycle and demonstrate that both reported and uncertain acknowledgements converge. [Airflow deferrable operators and triggers](https://airflow.apache.org/docs/apache-airflow/stable/authoring-and-scheduling/deferring.html) · [PostgreSQL NOTIFY notification contract](https://www.postgresql.org/docs/18/sql-notify.html).

## External observations

**Decision** Support an observation that can be retried or replayed, with a durable one-winner decision per registration generation.

**Rationale** A replayable condition survives a triggerer process and duplicate observation delivery. Transient events alone can disappear while no subscriber is present.

**Alternatives and trade-offs** Polling trades freshness and requests against simplicity. Notifications can lower latency when paired with durable reconciliation. Hooks with no durable replay require a different contract.

**Decision retained by maintainer** Choose observer identity, lifecycle and deadline semantics and trace what happens during a lost wake acknowledgement. [Airflow deferrable operators and triggers](https://airflow.apache.org/docs/apache-airflow/stable/authoring-and-scheduling/deferring.html) · [Java 25 HttpClient](https://docs.oracle.com/en/java/javase/25/docs/api/java.net.http/java/net/http/HttpClient.html) · [PostgreSQL NOTIFY notification contract](https://www.postgresql.org/docs/18/sql-notify.html).

## Concurrency and capacity

**Decision** Release task weight while waiting and choose independently bounded trigger execution.

**Rationale** Virtual threads reduce costs of blocked I/O, and the underlying downstream service and connection pools still have limits.

**Alternatives and trade-offs** Compare bounded platform threads, async HTTP, and one virtual thread per probe with explicit admission guards. Low local threads can still consume many external service requests.

**Decision retained by maintainer** Choose limits, timeout and rate strategy, and measure both probe throughput and wait/recovery behavior before tuning. [Java 25 Virtual Threads](https://docs.oracle.com/en/java/javase/25/core/virtual-threads.html) · [Java 25 HttpClient](https://docs.oracle.com/en/java/javase/25/docs/api/java.net.http/java/net/http/HttpClient.html) · [Java 25 Semaphore](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/concurrent/Semaphore.html).

## Reading exercise

Compare the outcomes after a callback-only process restart, a deferred state with no reconstructible intent, and a durable intent recoverable by a new triggerer. Explain the maximum waiting resource use in each case. The [project bibliography](../../docs/learning/README.md) provides further reading. Publisher-verified topics are sufficient when edition-specific numbering would add ambiguity.

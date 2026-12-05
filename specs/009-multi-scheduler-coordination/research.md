# Research — Multi-Scheduler Coordination

## Two coordination problems

A row claim can protect one work identity while two transactions reserve different items against the same scarce capacity. Compare locked shared pool facts, conditional updates and serializable transactions. Document lock/transaction scope, retries, ordering when multiple pools are needed and the cost of contention. [PostgreSQL explicit locking](https://www.postgresql.org/docs/18/explicit-locking.html) · [Isolation](https://www.postgresql.org/docs/18/transaction-iso.html).

Airflow 3.4.0 uses a PostgreSQL advisory try-lock and locks pool rows for weighted admission in the selected path, followed by locking/selecting task candidates. This motivates examining two independent invariants and the granularity of shared locks in FlowEngine. See the [pinned Airflow source trace](../../docs/research/AIRFLOW_ARCHITECTURE.md).

## Starvation and leader election

Airflow's `_select_task_instances_to_queue` grows starved pool, DAG and task sets and re-queries so that full pools do not hide admissible work ([deep dive](../../docs/research/AIRFLOW_ARCHITECTURE.md#scheduler-internals-deep-dive-added-2026-12-05)). Quartz and Kubernetes elect a leader instead; any leader action must still be checked against a monotonic term ([other systems](../../docs/research/OTHER_SYSTEMS.md)).

## Polling, ordering and contention

PostgreSQL describes `SKIP LOCKED` as useful for queue-like consumers while returning an inconsistent view. Skipping work can raise priority/fairness questions without violating claim uniqueness. Compare `NOWAIT`, waiting, single pool coordination and finer-grained alternatives. `LISTEN` and `NOTIFY` can reduce idle delay but are wake-up hints in this design. The durable queue and bounded recovery scan provide correctness evidence. [Locking clauses](https://www.postgresql.org/docs/18/sql-select.html) · [LISTEN](https://www.postgresql.org/docs/18/sql-listen.html) · [NOTIFY](https://www.postgresql.org/docs/18/sql-notify.html).

Read *Designing Data-Intensive Applications* on transactions, partial failures and derived data. Explain the difference between safe admission, fair admission and useful throughput.

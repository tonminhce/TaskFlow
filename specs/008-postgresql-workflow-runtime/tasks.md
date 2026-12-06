# Tasks — PostgreSQL Workflow Runtime

**Feature** `SPEC-008`

**Input** [Requirements](spec.md), [plan](plan.md), [research](research.md),
[data model](data-model.md), [failure scenarios](failure-scenarios.md),
[quickstart](quickstart.md), [local database guide](../../docs/LOCAL_DATABASE.md).
Adapter code goes in a new `flow-persistence` module created at activation.
Anomaly labs can use plain `psql` sessions or JDBC tests. Each task follows the
[engineering loop](../../docs/learning/ENGINEERING_LOOP.md).

**Track tasks activated with this feature** ([ADR 0010](../../docs/adr/0010-cross-cutting-tracks.md)): SPEC-020 T001 (secrets, least privilege), T002 (SQL injection), T005 part (a) (no unsafe deserialization in the definition codec).

## Phase 1 — Setup

Start the Compose database. Ask for module scaffolding with pinned PostgreSQL
JDBC, HikariCP, Flyway and Testcontainers versions verified for Java 25.

## Phase 2 — Database internals labs

### T001 — Reproduce isolation anomalies

- [ ] T001 [US3] Reproduce lost update, non-repeatable read, phantom and write skew, and the level that prevents each.
  - **Dependencies** SPEC-007 T006 (on the roadmap core path: SPEC-007 T003 plus the comparison note).
  - **Reproduce** Use two `psql` sessions or two JDBC connections with explicit
    step ordering. Use FlowEngine-shaped tables: two schedulers updating one
    task's state, and two transactions each checking pool occupancy before inserting a reservation.
  - **Understand** Explain snapshot isolation, why PostgreSQL's REPEATABLE READ
    prevents lost update by aborting (serialization failure) but permits write
    skew, and how SERIALIZABLE (SSI) detects dangerous structures.
  - **Design** For each FlowEngine operation you foresee (transition, claim,
    reservation), choose the protection: constraint, `SELECT ... FOR UPDATE`,
    conditional `UPDATE`, or SERIALIZABLE with retry.
  - **Build** A reproducible anomaly lab.
  - **Prove** Each anomaly appears at the weaker level and is prevented at the stronger one or by the chosen technique.
  - **Evaluate** Record the retry cost of SERIALIZABLE under contention.
  - **Read** [Transaction isolation](https://www.postgresql.org/docs/current/transaction-iso.html),
    *DDIA* ch. 7, Ports & Grittner, "Serializable Snapshot Isolation in PostgreSQL" (VLDB 2012), Berenson et al., "A Critique of ANSI SQL Isolation Levels".
  - **Done when** The anomaly matrix with timelines is reviewed.

### T002 — Watch MVCC, vacuum and HOT at work

- [ ] T002 [US3] Observe tuple versions and explain bloat.
  - **Dependencies** T001.
  - **Reproduce** Update one row repeatedly and inspect `xmin`, `xmax` and `ctid`
    after each update. Watch `n_dead_tup` in `pg_stat_user_tables` grow. Hold a long
    transaction in another session and show `VACUUM` unable to remove dead tuples.
    Use the `pageinspect` extension to view the heap page before and after a HOT update.
  - **Understand** Explain tuple visibility rules, why every UPDATE writes a new
    tuple, HOT updates (no indexed column changed, room on the page), `fillfactor`,
    vacuum versus `VACUUM FULL`, and transaction ID wraparound.
  - **Design** Predict how a frequently updated `task_instance` table will
    behave, and which columns must not be indexed if you want HOT updates.
  - **Build** The lab script and measurements.
  - **Prove** Show HOT versus non-HOT update counts (`n_tup_hot_upd`) for two index designs.
  - **Evaluate** Decide fillfactor and indexing for hot tables, and the risk of long transactions in the scheduler.
  - **Read** [MVCC intro](https://www.postgresql.org/docs/current/mvcc-intro.html),
    [Routine vacuuming](https://www.postgresql.org/docs/current/routine-vacuuming.html),
    [pageinspect](https://www.postgresql.org/docs/current/pageinspect.html), *Database Internals* ch. 5.
  - **Done when** Observations and design implications are reviewed.

## Phase 3 — Durable runtime (US1, US2)

### T003 — Persist definitions, runs and history with migrations

- [ ] T003 [US1] Design the schema, the definition format, and JDBC mapping.
  - **Dependencies** T002, SPEC-002.
  - **Reproduce** Serialize a definition with Java serialization, change a class, and fail to read it back. That is why a versioned, explicit format is needed.
  - **Understand** Explain normalization versus storing the serialized definition
    as a document (`jsonb`), and how Airflow separates `serialized_dag` from runs.
    Explain forward and backward compatibility for a format revision.
  - **Design** Choose tables, keys (surrogate versus natural), constraints, the
    definition codec and its revision field, and the migration tool.
  - **Build** Migrations, the codec, and repositories with hand-written SQL (FR-001, FR-007).
  - **Prove** Round-trip definitions, reject an unknown format revision, publish a new
    version while an old run is readable, and apply migrations to an empty and an existing database.
  - **Evaluate** Compare your mapping effort with what an ORM would have hidden,
    and what it would have hidden that you needed to see.
  - **Read** [Flyway](https://github.com/flyway/flyway) documentation on versioned migrations,
    [Airflow serialization](https://github.com/apache/airflow/blob/619a787ac81e8b7c8a9102fc78e3f0b00625d04e/airflow-core/docs/administration-and-deployment/dag-serialization.rst),
    *Patterns of Enterprise Application Architecture* on Repository and Data Mapper.
  - **Done when** Schema, codec and migration evidence are reviewed.

### T004 — Make transitions atomic, conditional and replayable

- [ ] T004 [US2] Apply lifecycle transitions as compare-and-set with operation identity.
  - **Dependencies** T003, T001.
  - **Reproduce** Read state, decide, then write in separate statements, and race two sessions. Then drop the commit reply (close the socket after commit) and retry blindly.
  - **Understand** Explain `UPDATE ... WHERE state = expected` and its affected-row
    count as a compare-and-set, and why a lost reply leaves the client unable to tell commit from abort.
  - **Design** Decide operation identity and how a retry discovers the earlier result.
  - **Build** Atomic transitions with history (FR-002, FR-003, INV-004, INV-006).
  - **Prove** Concurrent conflicting transitions, rollback halfway, lost reply after commit and after abort, and an exact replay.
  - **Evaluate** Compare optimistic CAS with pessimistic `FOR UPDATE` for this workload.
  - **Read** [Explicit locking](https://www.postgresql.org/docs/current/explicit-locking.html), *DDIA* ch. 7–8.
  - **Done when** Transition and replay tests pass against a real database.

### T005 — Recover after restart from committed facts

- [ ] T005 [US2] Resume scheduling from the database after `kill -9`.
  - **Dependencies** T004, SPEC-004 T002.
  - **Reproduce** Rely on in-memory notifications to schedule successors, kill
    after commit and before notification, restart, and watch the successor never run.
  - **Understand** Explain why your level-triggered readiness path (SPEC-004 T002)
    makes recovery simple, and what to do with attempts that were RUNNING when the scheduler died.
  - **Design** Define the recovery pass and the replay policy for uncertain attempts.
  - **Build** Restart recovery (FR-004, INV-006, INV-008).
  - **Prove** The [failure scenarios](failure-scenarios.md), using the SPEC-006 supervisor to kill the scheduler at controlled points.
  - **Evaluate** Compare recovery time and complexity with SPEC-007 journal replay.
  - **Read** [Airflow `adopt_or_reset_orphaned_tasks`](https://github.com/apache/airflow/blob/619a787ac81e8b7c8a9102fc78e3f0b00625d04e/airflow-core/src/airflow/jobs/scheduler_job_runner.py#L3753).
  - **Done when** Recovery scenarios pass and review is requested.

## Phase 4 — Limits and evidence (US3)

### T006 — Bound connections and avoid pool deadlock

- [ ] T006 [US3] Size and bound the pool, statements and transactions.
  - **Dependencies** T004.
  - **Reproduce** With a pool of 2 and 2 threads that each hold one connection
    and request a second, show the deadlock. Leave a transaction idle and show locks held indefinitely.
  - **Understand** Explain HikariCP `maximumPoolSize`, `connectionTimeout`, PostgreSQL
    `statement_timeout`, `lock_timeout` and `idle_in_transaction_session_timeout`.
    Explain the pool-sizing rule (connections ≈ cores × 2 + effective spindles) and why bigger is often slower.
  - **Design** Choose pool size and timeouts, and a rule that forbids nested acquisition.
  - **Build** Bounded acquisition and clean recovery after errors (FR-005).
  - **Prove** Exhaustion, timeouts, database restart with borrowed connections, and recovery.
  - **Evaluate** Measure throughput against pool size and find the knee.
  - **Read** [HikariCP pool sizing](https://github.com/brettwooldridge/HikariCP/wiki/About-Pool-Sizing), [Client connection defaults](https://www.postgresql.org/docs/current/runtime-config-client.html).
  - **Done when** Deadlock reproduction, fix and measurements are reviewed.

### T007 — Index and query history at scale

- [ ] T007 [US3] Choose indexes and pagination with plan evidence.
  - **Dependencies** T005, T002.
  - **Reproduce** Load millions of synthetic attempts. Query active work and
    paginate history with `OFFSET`, and capture `EXPLAIN (ANALYZE, BUFFERS)` output for both.
  - **Understand** Explain B-tree structure, selectivity, composite index column
    order, partial indexes (for example only active states), index-only scans and the
    visibility map, and why `OFFSET` pagination degrades.
  - **Design** Choose indexes for the scheduler's hot queries, keeping T002's HOT trade-off in mind.
  - **Build** Keyset-paginated queries and indexes (FR-006).
  - **Prove** Plans before and after, and write cost (`pg_stat_statements`, WAL bytes) for each index design.
  - **Evaluate** Record read speed-up against write amplification.
  - **Read** [Indexes](https://www.postgresql.org/docs/current/indexes.html), [Using EXPLAIN](https://www.postgresql.org/docs/current/using-explain.html),
    Markus Winand, [Use The Index, Luke](https://use-the-index-luke.com/).
  - **Done when** Plans, measurements and the chosen design are reviewed.

## Dependencies & Execution Order

```text
T001 → T002 → T003 → T004 → T005 → T007
                       └──→ T006
```

| Success criterion | Tasks |
| --- | --- |
| SC-001 | T003, T005 |
| SC-002 | T004, T005 |
| SC-003 | T001, T002, T006 |
| SC-004 | T006, T007 |

## Traceability

NFR-001 is evidenced in T001 (declared isolation) and T003 (adapter boundary, durability settings). NFR-002 is evidenced in T006 and T007.

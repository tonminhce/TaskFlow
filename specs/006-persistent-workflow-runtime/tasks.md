# Tasks — Persistent Workflow Runtime

**Input** [Spec](spec.md) · [Plan](plan.md) · [Research](research.md) · [Failure scenarios](failure-scenarios.md)

Use the persistence adapter boundary approved at activation and change pure Java core/domain only where needed. The maintainer designs paths, application code and tests.

## Phase 1 — User Story 1 · Durable history (P1)

### T001 — Reproduce database concurrency anomalies

- [ ] T001 [US1] Reproduce unsafe histories with independent PostgreSQL sessions in the persistence lab.
  - **Dependencies** SPEC-005.
  - **Learning objectives** ACID, MVCC, lost updates, non-repeatable reads, write skew and transaction replay.
  - **Problem and expected behavior** A locally valid decision can violate a shared invariant. Compare what each client observes under the selected isolation levels.
  - **Invariants and constraints** FR-002, INV-004. Use disposable data and identify statement, commit and external effect boundaries.
  - **Acceptance and required tests** Coordinate two sessions to demonstrate non-repeatable reads, a lost application update, write skew and a deadlock or serialization conflict. Compare observable histories across isolation levels.
  - **Failure scenario and design questions** Two clients make jointly invalid decisions. Which choice belongs in schema, isolation, or a safe retry boundary?
  - **Primary source** [PostgreSQL isolation](https://www.postgresql.org/docs/18/transaction-iso.html).
  - **Review focus and done** Explain interleavings and recoverable failure behavior with reproducible evidence.

### T002 — Persist workflow identity and history

- [ ] T002 [US1] Give workflow runs durable version and task relationships in the persistence adapter.
  - **Dependencies** T001.
  - **Learning objectives** Relational modeling, key design, JDBC mapping and backward compatibility.
  - **Problem and expected behavior** Version changes must leave prior run definitions and independent histories intact (FR-001).
  - **Invariants and constraints** INV-003, NFR-001. Decide which keys and relational checks the database owns. Core and domain stay pure Java.
  - **Acceptance and required tests** Launch two runs across distinct versions, restart, test missing and inconsistent relations, and preserve committed history through an aborted write.
  - **Failure scenario and design questions** Reload an old run during publication of a new definition. What is sufficient to reconstruct the historical graph and inputs?
  - **Primary source** [Constraints](https://www.postgresql.org/docs/18/ddl-constraints.html).
  - **Review focus and done** Bring conceptual relationships and safe migration evidence (SC-001).

### T003 — Make transitions atomic and replayable

- [ ] T003 [US1] Persist terminal outcomes and retained attempts in the persistence adapter.
  - **Dependencies** T002.
  - **Learning objectives** Transaction boundaries, optimistic and pessimistic choices, operation identity.
  - **Problem and expected behavior** Replay equivalent outcomes safely, expose conflicts and distinguish committed, rejected and unknown results (FR-002, FR-003).
  - **Invariants and constraints** INV-004, INV-006. A network observation has no durable authority and external actions are outside the database transaction.
  - **Acceptance and required tests** Abort between related writes, duplicate a completion, race conflicting outcomes, and simulate loss of a successful and an unsuccessful commit reply.
  - **Failure scenario and design questions** Both clients think a transition is valid. Which condition decides the winner? What is the operation identity across restart?
  - **Primary source** [JDBC Connection](https://docs.oracle.com/en/java/javase/25/docs/api/java.sql/java/sql/Connection.html).
  - **Review focus and done** Present commit points, replay and alternate histories (SC-002).

## Phase 2 — User Story 2 · Restart (P2)

### T004 — Restore schedulable work after process failure

- [ ] T004 [US2] Reconcile persisted progress through the scheduler's approved persistence boundary.
  - **Dependencies** T003.
  - **Learning objectives** WAL durability assumptions, reconciliation, external effect uncertainty and the limits of future chains.
  - **Problem and expected behavior** A lost in-memory completion notification cannot strand a committed successor. Recoverable work progresses and ambiguous external effects are classified (FR-004).
  - **Invariants and constraints** INV-006, INV-008, INV-011. Liveness depends on database availability and declared safe replay.
  - **Acceptance and required tests** Kill the JVM before commit, after commit before notifying a successor, and after a payment stub effect before result recording. Compare durable state, downstream work and unknown effects.
  - **Failure scenario and design questions** A report never receives a wake-up. Should actionable work be derived or durably indicated? How do you reconcile an uncertain side effect?
  - **Primary source** [WAL reliability](https://www.postgresql.org/docs/18/wal-reliability.html).
  - **Review focus and done** Explain each recovery timeline and demonstrate SC-001 and SC-002.

## Phase 3 — User Story 3 · Bounded JDBC and query evidence (P3)

### T005 — Bound connection ownership

- [ ] T005 [US3] Exercise connection acquisition, timeout and cleanup in the JDBC boundary.
  - **Dependencies** T003.
  - **Learning objectives** Connection pooling, transaction timeout scope, rollback and resource recovery.
  - **Problem and expected behavior** Independent failures must leave capacity reusable. Surface waits, timeouts and uncertainty (FR-005).
  - **Invariants and constraints** INV-008. Execution lifetime and connection lifetime are separate.
  - **Acceptance and required tests** Exhaust a small pool, interrupt a waiting caller and restart the DB during a borrowed transaction. Observe no leaks and healthy work resumes.
  - **Failure scenario and design questions** A suspended borrower consumes a scarce connection. Which scope releases it on every exit? What does each timeout bound?
  - **Primary source** [JDBC Connection](https://docs.oracle.com/en/java/javase/25/docs/api/java.sql/java/sql/Connection.html) · [PostgreSQL monitoring](https://www.postgresql.org/docs/18/monitoring-stats.html).
  - **Review focus and done** Present pool evidence before, during and after the fault.

### T006 — Measure execution history at representative sizes

- [ ] T006 [US3] Validate bounded access, query plans and batch behavior in the persistence lab.
  - **Dependencies** T004, T005.
  - **Learning objectives** Selectivity, composite and partial indexes, keyset pagination, plans and write amplification.
  - **Problem and expected behavior** As history grows, work discovery and paging should have intelligible bounds and stable identity semantics (FR-006, NFR-002).
  - **Invariants and constraints** Preserve FR-001–004 while changing access paths. State continuation semantics when concurrent writes change the result set.
  - **Acceptance and required tests** Compare at least two index and batch choices at realistic synthetic skew. Exercise paging during insertion. Report rows, I/O, duration, lock and connection waits and write cost.
  - **Failure scenario and design questions** A plan degrades at high historical bloat or skew. What changes as selectivity shifts? Can a measurement be repeated without a previous warm run?
  - **Primary source** [Using EXPLAIN](https://www.postgresql.org/docs/18/using-explain.html) · [Indexes](https://www.postgresql.org/docs/18/indexes.html).
  - **Review focus and done** Review comparable measurements with correctness evidence and baseline settings (SC-003).

## Dependencies & Execution Order

T001 → T002 → T003. T004 and T005 can then collect evidence separately. T006 combines them.

| Requirements | Tasks |
| --- | --- |
| FR-001, NFR-001, SC-001 | T002, T004 |
| FR-002, FR-003, SC-002 | T001, T003, T004 |
| FR-004 | T004 |
| FR-005 | T005 |
| FR-006, NFR-002, SC-003 | T006 |

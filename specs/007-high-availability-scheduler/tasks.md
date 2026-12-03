# Tasks — High Availability Scheduler

**Input** [Spec](spec.md) · [Plan](plan.md) · [Admission contract](contracts/admission.md) · [Faults](failure-scenarios.md).

Use the approved scheduling/persistence adapter boundaries and isolated database lab. The maintainer owns code, transaction design and tests.

## Phase 1 — User Story 1 · Weighted global limits (P1)

### T001 — Reproduce the thread-to-process coordination gap

- [ ] T001 [US1] Compare a shared-resource race under JVM-local protection and two independent scheduler JVMs.
  - **Dependencies** SPEC-006.
  - **Learning objectives** Local lock authority, cross-process interleavings, shared-resource invariants.
  - **Problem and expected behavior** A lock can serialize actors sharing a JVM without coordinating another JVM. Exhibit a shared limit race under the throwaway local-only baseline (NFR-001).
  - **Invariants and constraints** Start with weighted INV-005 and declare which observations are authoritative. Keep the unsafe model isolated.
  - **Acceptance and required tests** Contrast two JVM threads with two independent processes applying the same workload under controlled barriers. Explain why same-item exclusion fails to prevent different-item overcommit.
  - **Failure scenario and design questions** Two scheduler JVMs see the same remainder. Which observable boundary protects capacity after they diverge?
  - **Primary source** [JLS §17.1](https://docs.oracle.com/javase/specs/jls/se25/html/jls-17.html#jls-17.1) · [PostgreSQL explicit locking](https://www.postgresql.org/docs/18/explicit-locking.html).
  - **Review focus and done** Review both interleavings and identify the required shared authority.

### T002 — Design and validate weighted admission

- [ ] T002 [US1] Preserve global pool limits while admitting eligible candidates through PostgreSQL.
  - **Dependencies** T001.
  - **Learning objectives** Atomic reservation, weighted multi-pool limits, transaction interleavings and deadlock.
  - **Problem and expected behavior** Eligible work requires all its reservations to become executable; a local queue cannot prove shared capacity (FR-001, FR-002).
  - **Invariants and constraints** INV-005. One admissible result contains committed work and complete reservations. A failure exposes neither partially.
  - **Acceptance and required tests** Exercise different candidates consuming a shared three-slot pool, multi-pool conflicts, concurrent rollback and lock-order failure. Compare isolation/locking options.
  - **Failure scenario and design questions** Two transactions claim different task rows and contend for the last weighted units. Which facts must agree at commit? What protections prevent write skew?
  - **Primary source** [PostgreSQL locking](https://www.postgresql.org/docs/18/explicit-locking.html) · [Transaction isolation](https://www.postgresql.org/docs/18/transaction-iso.html).
  - **Review focus and done** Demonstrate weighted and multi-pool safety and explain transaction/retry scopes (SC-001).

## Phase 2 — User Story 2 · Pickup and recovery (P2)

### T003 — Claim work through bounded discovery

- [ ] T003 [US2] Give runnable work independent claim identity and observable pickup in the scheduling adapter.
  - **Dependencies** T002.
  - **Learning objectives** Queue discovery, delayed eligibility, priority, conflicting claims and delivery gaps.
  - **Problem and expected behavior** A queued item remains discoverable until claim. A single claimant acquires it and acknowledgement is distinct from actual start (FR-003, FR-006).
  - **Invariants and constraints** INV-005, INV-006. Explain batch and polling limits, priority/skipping, and progress for hot versus cold candidates (NFR-002).
  - **Acceptance and required tests** Race two claimants, publish delayed work, and drop a local wake-up. Fill the declared committed backlog, check the explicit refusal or deferral without leaked reservations, then free space and demonstrate renewed admission. Show bounded scans and no duplicate current claim.
  - **Failure scenario and design questions** Admission commits and the JVM dies before pickup. How will polling discover it, and which outcomes are possible when a higher-priority item is locked?
  - **Primary source** [PostgreSQL SELECT locking clauses](https://www.postgresql.org/docs/18/sql-select.html).
  - **Review focus and done** Review ordering and independent transaction observations (SC-001, SC-002).

### T004 — Reconcile capacity and abandoned work

- [ ] T004 [US2] Preserve release and recovery under concurrent lifecycle observations.
  - **Dependencies** T003.
  - **Learning objectives** Release ownership, bounded retries, operation identity and ambiguous outcomes.
  - **Problem and expected behavior** Work may be unclaimed, claimed by a live local executor, confirmed dead, or uncertain. Release once and recover according to the declared policy (FR-004, FR-005).
  - **Invariants and constraints** INV-004–008. Reserve capacity during unresolved claims until safe release is established. Immediate redispatch after silence belongs to no guarantee in this stage.
  - **Acceptance and required tests** Race pickup with cancellation, completion with timeout, duplicate release with a new admission, controlled kill with a process pause, and database restart. Compare release counts and replay outcomes.
  - **Failure scenario and design questions** A paused executor appears dead and a late result arrives. How does this phase establish local termination, and what will SPEC-008 change?
  - **Primary source** [PostgreSQL transactions](https://www.postgresql.org/docs/18/tutorial-transactions.html) · [Pinned Airflow source trace](../../docs/research/AIRFLOW_ARCHITECTURE.md).
  - **Review focus and done** Explain known and uncertain failures, use authorized release evidence and show SC-002.

## Phase 3 — User Story 3 · Contention and recovery measurement (P3)

### T005 — Explain scheduler contention and progress

- [ ] T005 [US3] Compare single and multiple scheduler JVMs in the database lab.
  - **Dependencies** T004.
  - **Learning objectives** Batching, lock waits, database connection pressure, starvation and experiment controls.
  - **Problem and expected behavior** Under equal work, different contention patterns may change progress and latency (FR-007, NFR-002).
  - **Invariants and constraints** Revalidate INV-005–008 at configured load. Treat throughput, fairness and tail latency as distinct observables.
  - **Acceptance and required tests** Compare one versus multiple schedulers, hot versus disjoint pools, and two batch sizes. Exercise deadlocks, connection exhaustion and delayed item pickup. Record workload and data skew, duration, row/lock waits and p95/p99 scheduling/queue lag.
  - **Failure scenario and design questions** Small tasks repeatedly pass larger weighted candidates. What is acceptable starvation behavior? Is a finer-grained coordination candidate justified?
  - **Primary source** [PostgreSQL monitoring statistics](https://www.postgresql.org/docs/18/monitoring-stats.html) · [pg_locks](https://www.postgresql.org/docs/18/view-pg-locks.html).
  - **Review focus and done** Supply measured SC-003 evidence and a safe alternative or an evidence-based decision to keep the baseline.

## Dependencies & Execution Order

T001 → T002 → T003 → T004 → T005.

| Requirements | Tasks |
| --- | --- |
| FR-001, FR-002, NFR-001 | T001, T002 |
| FR-003, FR-006, SC-001 | T002, T003 |
| FR-004, FR-005, SC-002 | T003, T004 |
| FR-007, NFR-002, SC-003 | T003, T005 |

# Feature Specification — PostgreSQL Workflow Runtime

**Feature** `SPEC-008` · `008-postgresql-workflow-runtime`

**Created** 2026-12-03 · **Revised** 2026-12-05 (was SPEC-006; adds MVCC inspection, bloat, pool deadlock, migrations and definition serialization)

**Status** Prepared for manual work after SPEC-007

**Input** [Roadmap SPEC-008](../../docs/ROADMAP.md#spec-008--postgresql-workflow-runtime). Recover a daily reconciliation workflow after the scheduler JVM exits, with PostgreSQL as the authority.

## Problem and learning objectives

Your SPEC-007 journal gives one writer durability, but it has no concurrent
transactions, no queries, no indexes, and no way for a second process to share
state. PostgreSQL provides all of these. It also brings isolation anomalies,
MVCC garbage, lock waits, and connection limits. This feature makes PostgreSQL
the authority for definitions, runs, task instances and attempts, and teaches
what the database is doing underneath.

Learn transactions and isolation levels (and the anomalies each permits),
MVCC tuple versions and visibility, vacuum and bloat, HOT updates, B-tree
indexes and query plans, conditional updates as compare-and-set, the
commit-reply uncertainty window, connection pooling, schema migrations, and
serialized definition formats.

## Reproduce first

1. Two JDBC sessions read a task's state and both update it under READ
   COMMITTED: a lost update. Two sessions each check "pool has room" and both insert: write skew.
2. Update one `task_instance` row 100,000 times and watch dead tuples and table
   size grow. Hold a transaction open in another session and watch vacuum fail to reclaim them.
3. A query on active task instances does a sequential scan on a large history table.
4. A pool of 2 connections, and code that borrows a second connection while
   holding the first (as `REQUIRES_NEW` will do in SPEC-010), run from 2 threads: a deadlock.

## Scope

A JDBC persistence adapter (`flow-persistence`) with hand-written SQL,
migrations, a versioned serialized definition format, durable runs, task
instances and attempts, atomic lifecycle transitions, restart recovery for
one scheduler JVM, connection-pool limits, and query evidence on representative history.

### Non-goals

Multiple schedulers (SPEC-009), remote workers (SPEC-011), ORMs, replication and
failover, and partitioning (SPEC-017).

## User Scenarios & Testing

### User Story 1 — Run an immutable version durably (P1)

Given a run on a published version, publishing a replacement leaves the first
run's graph, task identities and attempt history readable after restart. An
aborted transition leaves prior history intact.

### User Story 2 — Restore interrupted progress (P2)

Given a JVM failure before commit, or after commit before notification,
restart distinguishes committed completion from outstanding work. Downstream
processing resumes, and uncertain external effects are visible.

### User Story 3 — Explain what PostgreSQL is doing (P3)

Given competing sessions and synthetic history, the operator can show which
anomaly each isolation level permits, where dead tuples come from, why a plan
was chosen, and why a pool stalled.

## Requirements

- **FR-001** Persist version-pinned runs and run-scoped task instances with
  referential integrity. Store definitions in a versioned serialized format that
  can be read back into SPEC-002 models. Reject unsupported format revisions.
- **FR-002** Record attempt history and lifecycle transitions atomically. A
  rolled-back transition leaves no partial outcome. A transition applies only
  from its expected prior state (compare-and-set).
- **FR-003** Distinguish confirmed commit, confirmed rejection, and an outcome
  requiring reconciliation after a lost reply. Replays with the same operation
  identity converge on one result.
- **FR-004** After restart, find remaining work from committed facts
  (level-triggered recovery). Losing an in-memory notification cannot strand committed successors.
- **FR-005** Bound connection acquisition, statement time and idle-in-transaction
  time. Expose pool exhaustion, conflicts and database unavailability distinctly, and recover afterwards.
- **FR-006** Provide bounded, keyset-paginated access to active work and history.
  Compare query plans and write cost for at least two index designs on representative data.
- **FR-007** Manage schema changes through versioned migrations, applied identically in tests and locally.
- **NFR-001** Domain and core stay pure Java. JDBC, SQL, migrations and the
  definition codec live in the adapter. Declare isolation and durability settings
  (`synchronous_commit`, `fsync`).
- **NFR-002** Record dataset shape, PostgreSQL version and settings, pool size and sample variation for every measurement.

### Correctness and edge cases

| Property | Boundary case |
| --- | --- |
| [INV-003](../../docs/architecture/INVARIANTS.md#inv-003) | A new definition is published while historical work resumes. |
| [INV-004](../../docs/architecture/INVARIANTS.md#inv-004) | Replay an attempt's terminal result, conflict with its outcome, or roll back halfway. |
| [INV-006](../../docs/architecture/INVARIANTS.md#inv-006) | Commit precedes a lost reply, or precedes lost notification to a successor. |
| [INV-008](../../docs/architecture/INVARIANTS.md#inv-008) | Process restart, database restart, pool exhaustion and recovery. |

## Success Criteria

- **SC-001** Reload both versions and recover committed work with independent run histories after `kill -9`.
- **SC-002** Controlled faults distinguish rollback, committed-with-lost-reply, external uncertainty and safe replay.
- **SC-003** Each reproduce-first anomaly is demonstrated, explained with MVCC or locking evidence, and prevented by the final design.
- **SC-004** A query and pool baseline plus one alternative with unchanged guarantees.

## Prior art

Airflow stores serialized DAGs (`serialized_dag` table) separately from runs and
task instances, and pins runs to a `dag_version`. Its state updates check the
expected current state, and its scheduler uses `SELECT ... FOR UPDATE SKIP LOCKED`
on DagRuns ([research](../../docs/research/AIRFLOW_ARCHITECTURE.md)). Compare its
`task_instance` and `task_instance_history` split with your attempt model.

## Assumptions and Clarifications

Requires SPEC-007's comparison note. One scheduler JVM and one PostgreSQL
instance (local Compose, [LOCAL_DATABASE](../../docs/LOCAL_DATABASE.md)).
Relational layout, migration tool, codec format, isolation and retry policy are
maintainer decisions. Flyway, HikariCP, the PostgreSQL JDBC driver and
Testcontainers are introduced at activation with pinned versions.

## Testing Expectations and Definition of Done

Demonstrate the [failure scenarios](failure-scenarios.md) from independent
database observations. Keep synthetic datasets reproducible. Present schema,
transition and index decisions for review, run the Java 25 build, and obtain explicit approval.

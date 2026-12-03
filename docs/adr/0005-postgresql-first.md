# ADR 0005 — PostgreSQL-first persistence and coordination

**Status** Accepted direction for SPEC-006 through SPEC-008 · **Date** 2026-12-03

## Context

Persistent workflow state, crash recovery, scheduler coordination, and worker
claims arrive after the local runtime.

## Problem

Durable state transitions and claims need a clear transaction boundary under
concurrent access and process failure.

## Constraints

One initial durable source of truth, no required broker, and database-enforced
correctness for scheduler limits. SQL, schema, isolation level, claim strategy,
leases, and indexes will be designed in their active specifications.

## Considered alternatives

A broker alongside a relational store separates delivery from state.
A dedicated coordination service adds another failure and consistency boundary.
A PostgreSQL-backed work queue keeps the first design within one durable store.

## Decision

Use PostgreSQL as the initial durable state store and distributed work queue.
Evaluate its transaction and locking behavior against the exact invariants in
SPEC-006 and SPEC-007.

## Rationale

Related state and queue claims can share transactions. Airflow's scheduler
shows a precedent for coordination through a metadata database. PostgreSQL
documents the inconsistent view produced by skipping locked rows, so any queue
claim design must account for that behavior. [Airflow scheduler](https://airflow.apache.org/docs/apache-airflow/stable/scheduler.html) ·
[PostgreSQL SELECT](https://www.postgresql.org/docs/current/sql-select.html).

## Consequences

Queue work shares database capacity and maintenance with persisted state.
Contention, stale ownership, fairness, recovery and connection pressure require
explicit evaluation in later specs.

## Validation methodology

Exercise concurrent claims, process termination during transitions, duplicate
completion, and restoration of scheduler progress. Measure claim latency, DB
resource use, and lock waits under representative concurrency.

## Revisit conditions

Representative tests show unmet latency, availability, or isolation objectives
after evaluating PostgreSQL tuning and workload isolation.

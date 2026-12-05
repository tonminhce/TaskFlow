# Implementation Plan — Multi-Scheduler Coordination

**Feature** SPEC-009 · **Spec** [spec.md](spec.md) · **Date** 2026-12-03

## Summary

Move admission and work claims to a shared transaction authority. First establish the distinct invariants for same-item exclusion and weighted capacity, then fix batch starvation, add heartbeats and orphan recovery, and finally compare the leaderless design with a leader-elected variant under the same workload (revised 2026-12-05).

## Technical Context

Java 25 and the SPEC-008 JDBC layer over the same PostgreSQL database. Multiple JVMs run the same scheduling policy with local executors in this lab. Compare named row locks, conditional updates and serializable transactions against the chosen invariants. Design indexes and batch experiments with identical workload and correctness.

## Constitution Check

Only the infrastructure boundary needs database coordination. Runtime policy remains testable in Java. Ownership, wait assumptions and documented outcomes under failures precede benchmark claims. All schemas, transactions, operations and tests remain maintainer-designed.

## Project Structure

Keep eligibility in the scheduling policy, durable decisions in the transaction boundary, and dispatch through the execution boundary. Approved lab setup runs independent JVMs against one disposable database. [Coordination contract](contracts/admission.md) · [Failure scenarios](failure-scenarios.md).

## Phase 0 — Research

Verify Airflow's pinned scheduler behavior, PostgreSQL transaction behavior and SPEC-008's authoritative commit semantics.

## Phase 1 — Design and validation

Exercise thread and process baselines, then admission, claims, reconciliation and load separately. Compare lock waits, transaction durations, borrowed connections and steady-state progress.

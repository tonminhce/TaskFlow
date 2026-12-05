# ADR 0008 — Process-isolated task execution under a supervisor

**Status** Proposed (accept or reject when activating SPEC-006) · **Date** 2026-12-05

## Context

Java cannot stop a thread that ignores interruption (`Thread.stop` throws
`UnsupportedOperationException`). Task deadlines and cancellation in SPEC-005
can therefore end the logical attempt without freeing its capacity. Airflow
runs every task in a subprocess under a supervisor, and Celery uses prefork worker processes.

## Problem

Provide a hard termination boundary and failure containment for task bodies.

## Constraints

Domain and core stay framework-free. In-process execution remains available
for cooperative and short tasks. No container orchestrator.

## Considered alternatives

1. In-process only, documenting that uncooperative tasks leak capacity.
2. Class-loader isolation in one JVM (SPEC-003 T006). This gives code isolation, but no termination or memory containment.
3. A child process per attempt under a supervisor, with heartbeats and graceful-then-forced termination.
4. Containers per task. Out of scope.

## Decision

Adopt alternative 3 as a mandatory strategy in SPEC-006, behind an execution
port shared with the in-process strategies. Choose per task type at configuration time.

## Rationale

It is the only option that can reclaim capacity from a runaway body. It also
prepares the worker supervisor for SPEC-011.

## Consequences

JVM startup per attempt (mitigated and measured with the AOT cache), IPC
design, process-tree cleanup, and orphan detection become part of the curriculum.

## Validation methodology

SPEC-006 T005 failure cases and the conformance suite in T006.

## Revisit conditions

Startup cost dominates the workload even with the AOT cache. Consider
long-lived child worker processes that each run many attempts, as Airflow's LocalExecutor does.

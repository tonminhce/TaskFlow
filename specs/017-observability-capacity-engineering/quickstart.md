# Quickstart — Observability and Capacity Engineering

The baseline build verifies only existing source. Begin by choosing a completed predecessor workload and deciding which timing and correctness evidence are feasible on your machine.

## Prepare the manual exercise

1. Review [SPEC-012](../012-external-effects-idempotency-outbox/spec.md), [SPEC-013](../013-timetables-scheduling-backfill/spec.md), [SPEC-015](../015-dynamic-task-mapping/spec.md), [SPEC-016](../016-deferrable-tasks-trigger-engine/spec.md), [SPEC-014](../014-task-data-artifact-storage/spec.md) and compare their implemented contracts with [Assumptions and dependencies](spec.md#prior-art).
2. Read the [tasks](tasks.md), [behavioral contracts](contracts/behavior.md), and [failure scenarios](failure-scenarios.md). Choose the first task and identify the observable invariant it exercises.
3. Begin with a repeatable queue and worker fixture and a small transactional run. Next use 365 historical intervals, 10,000 file descriptors, controlled external waiting and a 3 GiB stream with documented CPU, memory, storage, dataset and connection limits.
4. Run the existing root build with `.\mvnw.cmd clean verify` (PowerShell) or `./mvnw clean verify` (POSIX) using JDK 25. Run your targeted evidence after implementing the selected task. Preserve the run evidence and explain the failure boundary.
5. Use the [review protocol](../../docs/reviews/README.md). Request a review with `codex "Review SPEC-017 T001 in my current Git changes. Follow AGENTS.md and the FlowEngine code review protocol."` when that task is ready.

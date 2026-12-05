# Quickstart — Timetables, Scheduling, and Backfill

Use a generated daily ledger fixture with just enough metadata to count distinct run intents. Business data processing is unnecessary for validating timing and admission.

## Prepare the manual exercise

1. Review [SPEC-009](../009-multi-scheduler-coordination/spec.md) and compare their implemented contracts with [Assumptions and dependencies](spec.md#assumptions-and-dependencies).
2. Read the [tasks](tasks.md), [behavioral contracts](contracts/behavior.md), and [failure scenarios](failure-scenarios.md). Choose the first task and identify the observable invariant it exercises.
3. Prepare one fixed UTC timeline and a changing-offset local timeline, then preview 365 historical dates for the reporting workflow. Record interval starts, ends, due instants, selected definition versions, and the expected active-run limits before introducing failures.
4. Run the existing root build with `.\mvnw.cmd clean verify` (PowerShell) or `./mvnw clean verify` (POSIX) using JDK 25. Run your targeted evidence after implementing the selected task. Preserve the run evidence and explain the failure boundary.
5. Use the [review protocol](../../docs/reviews/README.md). Request a review with `codex "Review SPEC-013 T001 in my current Git changes. Follow AGENTS.md and the FlowEngine code review protocol."` when that task is ready.

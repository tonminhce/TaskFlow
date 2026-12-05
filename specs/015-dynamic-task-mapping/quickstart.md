# Quickstart — Dynamic Task Mapping

Use a synthetic descriptor list whose stable keys and expected results can be independently counted. In a single test session keep source identity and Workflow Run identity visible.

## Prepare the manual exercise

1. Review [SPEC-014](../014-task-data-artifact-storage/spec.md) (typed task outputs), [SPEC-011](../011-remote-workers-leases-fencing/spec.md), [SPEC-013](../013-timetables-scheduling-backfill/spec.md) and compare their implemented contracts with [Assumptions and dependencies](spec.md#assumptions-and-dependencies).
2. Read the [tasks](tasks.md), [behavioral contracts](contracts/behavior.md), and [failure scenarios](failure-scenarios.md). Choose the first task and identify the observable invariant it exercises.
3. Prepare small zero-, one-, and three-member lists first. Then generate 10,000 deterministic descriptors and record batch and heap budgets before starting the crash, contention, and retry experiments.
4. Run the existing root build with `.\mvnw.cmd clean verify` (PowerShell) or `./mvnw clean verify` (POSIX) using JDK 25. Run your targeted evidence after implementing the selected task. Preserve the run evidence and explain the failure boundary.
5. Use the [review protocol](../../docs/reviews/README.md). Request a review with `codex "Review SPEC-015 T001 in my current Git changes. Follow AGENTS.md and the FlowEngine code review protocol."` when that task is ready.

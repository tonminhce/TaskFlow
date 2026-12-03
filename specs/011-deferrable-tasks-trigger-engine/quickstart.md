# Quickstart — Deferrable Tasks and Trigger Engine

Use an approval-like proof supplied by an authorized test provider with retained state, plus a time-only fixture. This demonstrates recovery without an additional event broker.

## Prepare the manual exercise

1. Review [SPEC-008](../008-distributed-workers-execution-api/spec.md), [SPEC-010](../010-dynamic-task-mapping/spec.md) and compare their implemented contracts with [Assumptions and dependencies](spec.md#assumptions-and-dependencies).
2. Read the [tasks](tasks.md), [behavioral contracts](contracts/behavior.md), and [failure scenarios](failure-scenarios.md). Choose the first task and identify the observable invariant it exercises.
3. Deferrably wait for a synthetic provider, kill the trigger process after the registration commits, and restart with the condition already satisfied. Repeat with a canceled predicate and with occupied task capacity.
4. Run the existing root build with `.\mvnw.cmd clean verify` (PowerShell) or `./mvnw clean verify` (POSIX) using JDK 25. Run your targeted evidence after implementing the selected task. Preserve the run evidence and explain the failure boundary.
5. Use the [review protocol](../../docs/reviews/README.md). Request a review with `codex "Review SPEC-011 T001 in my current Git changes. Follow AGENTS.md and the FlowEngine code review protocol."` when that task is ready.

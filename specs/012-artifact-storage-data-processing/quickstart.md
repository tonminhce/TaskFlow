# Quickstart — Artifact Storage and Data Processing

Prepare independent expected length and digest fixtures. Begin with constrained small files and then use a 3 GiB synthetic transaction export with a documented heap, available disk, and bounded concurrent transfers.

## Prepare the manual exercise

1. Review [SPEC-008](../008-distributed-workers-execution-api/spec.md) and compare their implemented contracts with [Assumptions and dependencies](spec.md#assumptions-and-dependencies).
2. Read the [tasks](tasks.md), [behavioral contracts](contracts/behavior.md), and [failure scenarios](failure-scenarios.md). Choose the first task and identify the observable invariant it exercises.
3. Run two local worker JVMs over one supported file root. Attempt an interrupted write and a post-finalization crash, then validate replay and inspect retirement while one reader remains active.
4. Run the existing root build with `.\mvnw.cmd clean verify` (PowerShell) or `./mvnw clean verify` (POSIX) using JDK 25. Run your targeted evidence after implementing the selected task. Preserve the run evidence and explain the failure boundary.
5. Use the [review protocol](../../docs/reviews/README.md). Request a review with `codex "Review SPEC-012 T001 in my current Git changes. Follow AGENTS.md and the FlowEngine code review protocol."` when that task is ready.

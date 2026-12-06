# Quickstart — Optional: Partitioning, Streaming and Caching Evaluation

Use a recorded baseline performance investigation or a named replay/freshness requirement. The exercise can be completed with documentation and measured baseline evidence alone.

## Prepare the manual exercise

1. Review [SPEC-017](../017-observability-capacity-engineering/spec.md) and compare their implemented contracts with [Assumptions and dependencies](spec.md#assumptions-and-dependencies).
2. Read the [tasks](tasks.md), [behavioral contracts](contracts/behavior.md), and [failure scenarios](failure-scenarios.md). Choose the first task and identify the observable invariant it exercises.
3. Select one dashboard hot read or one independent financial-report audit consumer. Draw commit, delivery/refresh, operation and acknowledgement timelines for baseline and candidate, then characterize one outage before making a decision.
4. Run the existing root build with `.\mvnw.cmd clean verify` (PowerShell) or `./mvnw clean verify` (POSIX) using JDK 25. Run your targeted evidence after implementing the selected task. Preserve the run evidence and explain the failure boundary.
5. Use the [review protocol](../../docs/reviews/README.md). Request a review with `codex "Review SPEC-018 T001 in my current Git changes. Follow AGENTS.md and the FlowEngine code review protocol."` when that task is ready.

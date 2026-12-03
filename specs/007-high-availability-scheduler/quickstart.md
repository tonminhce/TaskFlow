# Quickstart — SPEC-007

Complete SPEC-006. Use an approved disposable PostgreSQL instance and at least two scheduler JVMs. Start with two synthetic reconciliation partitions each requesting two slots from a pool of three. Observe durable claims and reservations from a separate session. Then add multiple pools, skewed queue priorities, delayed work and a larger batch.

Compare a one-JVM baseline with the same race from two JVMs. Reproduce crashes before and after commit from the [fault table](failure-scenarios.md), and keep admission and pickup observations separate. Run `.\mvnw.cmd clean verify` and your authored checks. [Tasks](tasks.md) · [Review protocol](../../docs/reviews/README.md).

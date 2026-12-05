# Quickstart — SPEC-008

Complete SPEC-007 and its comparison note (SPEC-005 and SPEC-006 behaviour must already be in place). Compare implemented lifecycle semantics and instance identity with the [model](data-model.md). Begin T001 with two independent sessions against a disposable database approved for this feature. Record JDBC/database versions and settings.

Create a synthetic daily reconciliation run with two published versions, a failed partition and a downstream report. Demonstrate the [failure scenarios](failure-scenarios.md), then vary history size, workload skew and connection limits. Keep query plans and independent history observations for review.

Run `.\mvnw.cmd clean verify` for the existing Java build, and run your authored tests when available. [Tasks](tasks.md) · [Review protocol](../../docs/reviews/README.md).

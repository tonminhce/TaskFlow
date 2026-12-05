# Quickstart — SPEC-011

Complete SPEC-010. Review execution and ownership assumptions before approving `flow-worker` scaffolding. Begin with T001's protocol contract, and keep the reproduce-first `SIGSTOP` timeline as a failing test until T004.

Use two worker JVMs and isolated PostgreSQL with synthetic partition work. Pause worker A after claim, wait or advance controlled lease time, then grant worker B a later epoch. Try a delayed A report and lose B's reply before replaying it. Compare authoritative database observations, API responses and workload effect counts using both cooperating and non-cooperating stubs. [Fault cases](failure-scenarios.md).

Run `.\mvnw.cmd clean verify` for the existing build and run your authored verification on the supported database and JDK. Capture a report for each tested process/network history. [Tasks](tasks.md) · [Review protocol](../../docs/reviews/README.md).

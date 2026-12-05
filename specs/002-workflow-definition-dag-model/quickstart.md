# Quickstart — Workflow Definition and DAG Model

**Feature** `SPEC-002` · **Prepared** 2026-12-03

## Before starting

Confirm the Java 25 bootstrap and review SPEC-001 as the curriculum sequence. SPEC-002 needs no concurrency module dependency. Run the wrapper from the repository root and verify that its JVM is Java 25. Read [tasks.md](tasks.md) before creating any files.

## Workload

Author a transaction-report diamond (`extract-ledger`, `read-rates`, `reconcile`, `publish`) with a separate audit component. Create two definition versions and malformed variants. Record the large-graph fixture dimensions before running representation comparisons.

## Validate after manual implementation

```powershell
.\mvnw.cmd --version
.\mvnw.cmd -pl flow-domain -am test
.\mvnw.cmd clean verify
```

The bootstrap contains only a build smoke test. The phase-specific scenarios must be authored and verified by the maintainer. Expect stable graph inspection, diagnostics for every invalid graph, no mutations of accepted snapshots, oracle agreement for graph queries, and recorded measurements for 100,000-task fixtures.

## Request review

From the repository root, use this prompt for the initial task and substitute your task ID on subsequent reviews.

```powershell
codex "Review SPEC-002 T001 in my current Git changes. Follow AGENTS.md and the FlowEngine code review protocol."
```

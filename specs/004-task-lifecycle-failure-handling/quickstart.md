# Quickstart — Task Lifecycle and Failure Handling

**Feature** `SPEC-004` · **Prepared** 2026-12-03

## Before starting

Complete SPEC-003's accountable local dispatch, immutable outcomes and run isolation. Review SPEC-001's cooperative cancellation and true termination contract. Run the wrapper from the repository root and verify that its JVM is Java 25. Read [tasks.md](tasks.md) before creating any files.

## Workload

Use a two-version reporting fixture containing a retriable ledger read, an optional branch, a skip-tolerant join and an audit path. Complete a controlled duplicate, timeout-then-late-result and cancellation-then-exit timeline before running the integration suite.

## Validate after manual implementation

```powershell
.\mvnw.cmd --version
.\mvnw.cmd -pl flow-core -am test
.\mvnw.cmd clean verify
```

The bootstrap contains only a build smoke test. The phase-specific scenarios must be authored and verified by the maintainer. Check that attempt identities and history are stable, blocked descendants settle, stale reports have no effect on release or retry, and terminal outcomes do not imply background work has stopped.

## Request review

From the repository root, use this prompt for the initial task and substitute your task ID on subsequent reviews.

```powershell
codex "Review SPEC-004 T001 in my current Git changes. Follow AGENTS.md and the FlowEngine code review protocol."
```

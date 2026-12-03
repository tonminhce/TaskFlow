# Quickstart — Local Workflow Execution Engine

**Feature** `SPEC-003` · **Prepared** 2026-12-03

## Before starting

Review SPEC-001's transfer/worker semantics and complete SPEC-002's definition/graph contract. Compare the earlier API with the assumptions in the current spec before designing the runtime. Run the wrapper from the repository root and verify that its JVM is Java 25. Read [tasks.md](tasks.md) before creating any files.

## Workload

Execute a report diamond for overlapping versions, hold both upstream suppliers, and free them in a controlled order. Exercise temporary saturation, one repeated report, one permanently rejected start, one upstream failure, and a run submitted during closure.

## Validate after manual implementation

```powershell
.\mvnw.cmd --version
.\mvnw.cmd -pl flow-core -am test
.\mvnw.cmd clean verify
```

The bootstrap contains only a build smoke test. The phase-specific scenarios must be authored and verified by the maintainer. Use counters or a bounded invocation ledger to prove starts and releases. Check every failure retains identity and reason and that the body is actually inactive at drain.

## Request review

From the repository root, use this prompt for the initial task and substitute your task ID on subsequent reviews.

```powershell
codex "Review SPEC-003 T001 in my current Git changes. Follow AGENTS.md and the FlowEngine code review protocol."
```

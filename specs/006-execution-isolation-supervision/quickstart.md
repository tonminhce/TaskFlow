# Quickstart — Execution Isolation and Process Supervision

**Feature** `SPEC-006` · **Prepared** 2026-12-03

## Before starting

Complete SPEC-005 and confirm the local cancellation, outcome and exit guarantees. Review the SPEC-001 educational pool and distinguish any behavioral differences from a standard executor. Run the wrapper from the repository root and verify that its JVM is Java 25. Read [tasks.md](tasks.md) before creating any files.

## Workload

Run the identical record-checksum workflow under platform and CPU strategies, and a controlled blocking-file or loopback-I/O workload under platform and virtual strategies. Run the interrupt-ignoring task from SPEC-005 under the subprocess strategy and confirm the process tree is gone after timeout. Include consistent work output totals, bounded admission, and saturated resource controls. Follow the benchmark plan for repeatability.

## Validate after manual implementation

```powershell
.\mvnw.cmd --version
.\mvnw.cmd -pl flow-core -am test
.\mvnw.cmd clean verify
```

The bootstrap contains only a build smoke test. The phase-specific scenarios must be authored and verified by the maintainer. Require the same correctness ledger before comparison. The optional Structured Concurrency lab is a separate preview run with its own scope and evidence.

## Request review

From the repository root, use this prompt for the initial task and substitute your task ID on subsequent reviews.

```powershell
codex "Review SPEC-006 T001 in my current Git changes. Follow AGENTS.md and the FlowEngine code review protocol."
```

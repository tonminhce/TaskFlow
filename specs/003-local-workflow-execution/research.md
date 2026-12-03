# Research — Local Workflow Execution Engine

**Feature** `SPEC-003` · **Prepared** 2026-12-03

## Decisions and alternatives

### Eligibility versus topology

**Evidence** A topological order provides dependency ordering information but cannot tell whether a parent succeeded, has failed, or has yet to finish.

**Implication for FlowEngine** Keep logical eligibility independent of execution slots. Compare direct scanning, a candidate collection and a derived completion summary for observation cost and duplicate-report resilience. Record where recovered or recomputed authoritative evidence would come from in a future durable system. [MIT topological sort lecture](https://ocw.mit.edu/courses/6-006-introduction-to-algorithms-fall-2011/resources/lecture-14-depth-first-search-dfs-topological-sort/) · [Airflow research](../../docs/research/AIRFLOW_ARCHITECTURE.md).

### Submission and early observation

**Evidence** The Java executor contract has an explicit acceptance boundary and documents memory consistency. CompletableFuture non-async dependent actions may run on a caller publishing completion.

**Implication for FlowEngine** No outcome ordering assumption may let a completion race ahead of the attempt's accountable ownership. Decide how to observe accepted, temporary refusal and permanent pre-start failure. Preserve a visible work limit, distinct from readiness. [ExecutorService](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/concurrent/ExecutorService.html) · [CompletableFuture](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/concurrent/CompletableFuture.html).

### Persistence thought experiment

**Evidence** Java completion stages model in-process asynchronous completion and do not commit durable Workflow Run or attempt state.

**Implication for FlowEngine** Compare a chain of incomplete in-process stages with the durable facts required to resume a suspended workflow after fresh JVM startup. Keep this feature's contract local and carry the written failure window into SPEC-006. [CompletionStage](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/concurrent/CompletionStage.html).

## Questions to carry into the design review

- Who owns a Task Instance update and the release of its reservation?
- How is completion suppressed or reconciled when a report is repeated or arrives before the submit response?
- Which progress claims depend on finite body runtime, scheduling opportunities or known admission outcomes?

## Reading sequence

Use *Java Concurrency in Practice* on task execution and publication, and *Design Patterns* on Observer and Command to compare signaling choices against the simpler local boundary.

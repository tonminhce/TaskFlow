# Research — Local Workflow Execution Engine

**Feature** `SPEC-004` · **Prepared** 2026-12-03

## Decisions and alternatives

### Eligibility versus topology

**Evidence** A topological order provides dependency ordering information but cannot tell whether a parent succeeded, has failed, or has yet to finish.

**Implication for FlowEngine** Keep logical eligibility independent of execution slots. Compare direct scanning, a candidate collection and a derived completion summary for observation cost and duplicate-report resilience. Record where recovered or recomputed authoritative evidence would come from in a future durable system. [MIT topological sort lecture](https://ocw.mit.edu/courses/6-006-introduction-to-algorithms-fall-2011/resources/lecture-14-depth-first-search-dfs-topological-sort/) · [Airflow research](../../docs/research/AIRFLOW_ARCHITECTURE.md).

### Submission and early observation

**Evidence** The Java executor contract has an explicit acceptance boundary and documents memory consistency. CompletableFuture non-async dependent actions may run on a caller publishing completion.

**Implication for FlowEngine** No outcome ordering assumption may let a completion race ahead of the attempt's accountable ownership. Decide how to observe accepted, temporary refusal and permanent pre-start failure. Preserve a visible work limit, distinct from readiness. [ExecutorService](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/concurrent/ExecutorService.html) · [CompletableFuture](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/concurrent/CompletableFuture.html).

### Persistence thought experiment

**Evidence** Java completion stages model in-process asynchronous completion and do not commit durable Workflow Run or attempt state.

**Implication for FlowEngine** Compare a chain of incomplete in-process stages with the durable facts required to resume a suspended workflow after fresh JVM startup. Keep this feature's contract local and carry the written failure window into SPEC-008. [CompletionStage](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/concurrent/CompletionStage.html).

### Level-triggered versus edge-triggered coordination

**Evidence** Airflow's scheduler recomputes readiness from database state on every
loop. Airflow 2's mini-scheduler (an edge-triggered fast path run by the task
after completion) was removed in Airflow 3 because simultaneous completions
caused heavy locking ([discussion #45540](https://github.com/apache/airflow/discussions/45540)).
Kubernetes controllers reconcile level-triggered, with events only as hints.

**Implication for FlowEngine** Whatever local optimization you choose, keep a
level-triggered recomputation path. SPEC-008 recovery depends on it.

### Deterministic simulation

**Evidence** FoundationDB runs its whole cluster in one thread under a simulated
network and clock, driven by a seed ([testing](https://apple.github.io/foundationdb/testing.html)).
Temporal's test server skips time for timers.

**Implication for FlowEngine** Inject the clock and the work hand-off into the
core (FR-008). This also prepares SPEC-005's deadline and backoff tests.

## Questions to carry into the design review

- Who owns a Task Instance update and the release of its reservation?
- How is completion suppressed or reconciled when a report is repeated or arrives before the submit response?
- Which progress claims depend on finite body runtime, scheduling opportunities or known admission outcomes?

## Reading sequence

Use *Java Concurrency in Practice* on task execution and publication, and *Design Patterns* on Observer and Command to compare signaling choices against the simpler local boundary.

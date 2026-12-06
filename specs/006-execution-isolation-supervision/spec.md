# Feature Specification — Execution Isolation and Process Supervision

**Feature** `SPEC-006` · `006-execution-isolation-supervision`

**Prepared** 2026-12-03 · **Revised** 2026-12-05 (was SPEC-005 "Pluggable Executors"; subprocess supervision is now mandatory and motivates the port)

**Status** Prepared for manual work after SPEC-005

**Input** [Roadmap SPEC-006](../../docs/ROADMAP.md#spec-006--execution-isolation-and-process-supervision)

## Problem and learning objectives

SPEC-005 left a hole you reproduced yourself: a task that ignores interruption
cannot be stopped. Java removed `Thread.stop` (it now throws
`UnsupportedOperationException`), so the only hard boundary is the process.
Meanwhile, I/O-heavy file tasks and CPU-heavy checksum tasks need different
thread strategies, and cheap virtual threads can still exhaust expensive
resources such as connections.

Learn platform versus virtual threads and how virtual threads are scheduled
on carriers, pinning and how to observe it, explicit resource admission, the
ForkJoin pool and work stealing, `ScopedValue` versus `ThreadLocal`, and
process supervision: `ProcessBuilder`, pipes and their buffers, exit codes,
signals, process trees, heartbeats, and JVM startup cost with the AOT cache.
With two genuinely different execution environments (in-process and
subprocess), an execution port is now justified (Principle XI).

## Reproduce first

1. A task body in a `while (true)` loop without interruption checks. Cancel it
   and time it out. Show that nothing in the JVM can stop it.
2. Ten thousand virtual-thread tasks each borrow from a 10-connection fake pool
   without admission control. Observe timeouts and queueing, not speed.
3. CPU-bound checksum tasks submitted to the same pool as I/O tasks. Observe I/O latency collapsing.
4. A child process writes more than the pipe buffer to stdout while the parent
   waits for exit before reading. Observe the deadlock.
5. A `ThreadLocal` set by one task on a pooled thread is read by the next unrelated task.

## Scope

In-process strategies (bounded platform pool, virtual thread per task with
explicit resource admission, ForkJoin for CPU work) and a supervised subprocess
strategy with heartbeats, graceful then forced termination, and output
handling. All strategies pass one conformance suite behind an execution port.
Comparative measurements choose defaults.

### Non-goals

Security sandboxing of untrusted code, remote workers (SPEC-011), container
orchestration, durable recovery (SPEC-007/008), remote log shipping (SPEC-014).
Structured Concurrency is a required preview laboratory that stays outside the
production build.

## User Scenarios & Testing

### User Story 1 — Stop a runaway task for real (P1)

**Independent test** Run an interrupt-ignoring task under the subprocess strategy, time it out, and verify the process tree is gone.

1. A timed-out subprocess receives a graceful stop, then a forced kill after a grace period. The attempt outcome is terminal and the slot is released only after exit is confirmed.
2. Child output larger than the pipe buffer never deadlocks the supervisor, and is bounded in memory.

### User Story 2 — Run I/O and CPU work on suitable strategies (P2)

**Independent test** Run the same conformance workload on each in-process strategy.

1. Virtual-thread tasks never exceed configured downstream resource limits, however many tasks are submitted.
2. CPU tasks on a dedicated ForkJoin pool do not degrade I/O task latency beyond a recorded bound.
3. No context or interrupt status leaks from one task to the next.

### User Story 3 — Swap strategies without changing scheduler policy (P3)

**Independent test** Run SPEC-004/005 scenarios against every strategy through the port.

1. Accepted, saturated, closed and pre-start failure outcomes, one terminal report per attempt, and exit evidence are identical across strategies.

### User Story 4 — Choose defaults with defensible evidence (P4)

**Independent test** Compare strategies under equivalent workloads using SPEC-003 methods.

1. The report gives workload, limits, environment, latency distributions and failures before any throughput claim, and covers subprocess startup cost with and without an AOT cache.

### Edge cases

- A subprocess spawns its own children. Forced termination must cover descendants.
- A child exits before the supervisor reads its output, or never writes a heartbeat.
- A supervisor dies. The child must not run unsupervised forever. Decide how it detects orphaning, for example parent liveness or stdin EOF.
- Virtual threads pinned in native frames hold carriers. JEP 491 removed pinning for `synchronized` in Java 24+.
- A task that is cancelled while waiting for a resource permit must not leak the permit.

## Requirements

### Functional requirements

- **FR-001** The scheduler MUST use one execution port whose observable contract is the [execution contract](contracts/executor.md): explicit accepted, saturated, closed and permanent pre-start outcomes, one terminal report per accepted attempt, and separate body-exit evidence.
- **FR-002** The subprocess strategy MUST start each attempt in a child process, monitor liveness with heartbeats, stop it gracefully on cancellation or deadline, force-terminate it and its descendants after a grace period, and report exit code and cause.
- **FR-003** The subprocess strategy MUST consume child output concurrently with bounded memory and MUST NOT deadlock on full pipes.
- **FR-004** The virtual-thread strategy MUST enforce documented downstream resource limits independently of thread count. Cancellation while waiting for or holding a resource MUST release it once.
- **FR-005** The CPU strategy MUST use bounded parallelism isolated from other strategies and from the common pool.
- **FR-006** Each strategy MUST prevent context and interrupt leakage between tasks. Execution context MUST be scoped to the attempt.
- **FR-007** The maintainer MUST compare strategies under equivalent constraints, including subprocess startup cost with and without the JDK AOT cache, and record a default per workload type.
- **FR-008** The subprocess strategy MUST capture each attempt's output into a per-attempt log with a size limit and a visible truncation marker. The log MUST be readable while the attempt runs, MUST keep the output written before a hard kill, and MUST identify the attempt it belongs to.
- **FR-009** A preview laboratory MUST compare `StructuredTaskScope` with explicit task lifetimes for fan-out with one failing subtask, outside the production reactor.

### Nonfunctional requirements

- **NFR-001** Production code uses stable Java 25 APIs. A Structured Concurrency lab (JEP 505, preview) stays outside the production reactor.
- **NFR-002** Comparative evidence follows SPEC-003 T002 methodology.

### Invariants

| ID | Property | Validation evidence |
| --- | --- | --- |
| INV-001 | An accepted attempt has at most one body start and one accepted outcome, in every strategy. | Conformance suite across strategies. |
| INV-002 | Every resource and slot is released exactly once, after exit is confirmed. | Interrupt-ignoring bodies, killed children, cancelled permit waiters. |
| INV-003 | Executor details never mutate Task Instance or run state directly. | Swap strategies in a two-run workload and audit decisions. |
| INV-004 | No child process outlives its supervisor's decision by more than the grace period plus a documented bound. | Process tree checks after forced termination and after supervisor death. |

## Success Criteria

- **SC-001** An interrupt-ignoring task is terminated with its process tree, and capacity returns.
- **SC-002** All strategies pass the same conformance suite.
- **SC-003** Resource limits hold under virtual-thread floods, and CPU isolation is measured.
- **SC-004** A reproducible comparison with a recommended default per workload type.
- **SC-005** A child that floods output, writes a final line and is then killed has a bounded per-attempt log that contains that line or a truncation marker, and a reader can follow the log while the child runs.
- **SC-006** The preview laboratory shows a leaked subtask with `ExecutorService` and none with `StructuredTaskScope`, and records a production recommendation.

## Prior art

Airflow runs every task in a subprocess under a **supervisor**
(`task-sdk/.../supervisor.py`). The supervisor handles start, heartbeats, log
forwarding, exit and outcome reporting through the Execution API. Its
LocalExecutor uses a pool of worker processes. Celery workers use prefork
process pools for the same isolation reason. Compare your supervisor's
responsibilities with Airflow's after T005 ([research](../../docs/research/AIRFLOW_ARCHITECTURE.md)).

## Assumptions

- One active strategy per task type is sufficient. Strategy selection happens at configuration time.
- Task code for subprocesses is on a classpath known to the supervisor. Versioned bundles are discussed in SPEC-003 T006.
- Port signatures, heartbeat transport (pipe or socket) and grace periods are maintainer decisions.

## Definition of Done

All strategies pass the conformance suite, the subprocess supervisor handles
the failure cases above, measurements choose defaults, and the maintainer approves completion.

# Feature Specification — Java Concurrency Primitives

**Feature** `SPEC-001` · `001-java-concurrency-primitives`

**Created** 2026-12-03

**Status** Active. T001 complete. Labs added 2026-12-05 (see [curriculum review](../../docs/CURRICULUM_REVIEW.md)).

**Input** Build a standalone learning module for bounded producer–consumer coordination and local execution.

## Problem and learning objectives

A later workflow engine will need to admit work within resource limits, publish
results across threads, and stop without losing accepted work. First, implement
and reason about these guarantees in a small library that can be studied without
workflow concepts.

Practice the Java Memory Model, atomicity and safe publication, blocking and
interrupt handling, worker reuse, backpressure, futures, cancellation races, and
graceful shutdown.

## Scope

A bounded FIFO queue, a fixed-size pool of reusable platform threads with bounded
admission, interruptible result observation, cooperative cancellation, and
graceful shutdown. This is a single-JVM learning module with no earlier feature
dependencies. The root Java 25 build is its only project prerequisite.

### Non-goals

DAGs, orchestration, networking, persistence, retries, task execution deadlines,
forced shutdown, worker resizing, waiter fairness guarantees, nested dependency
waiting, timed queue operations, virtual threads, work stealing, and benchmarks.
Preview structured concurrency is examined in an isolated SPEC-006 laboratory. Labs T011–T015 are exempt from these non-goals: they may time
and compare code, but they add no product behavior.

## User Scenarios & Testing

### User Story 1 — Transfer items through a bounded queue (P1)

A producer and a consumer coordinate without allowing the producer to grow the
queue indefinitely. The queue is testable independently using known items,
including distinct instances that compare equal.

1. **Given** accepted items, **when** consumers remove them, **then** they are
   delivered once per insertion in queue order (FR-001, INV-001).
2. **Given** a full or empty queue, **when** a producer or consumer must wait,
   **then** it can proceed when its condition becomes true or exit on interruption
   without a partial change (FR-002, FR-003).
3. **Given** a payload initialized before insertion, **when** another thread
   removes it, **then** it sees the writes made before insertion (FR-004).

### User Story 2 — Execute work with bounded admission (P2)

A caller can submit finite work, observe its value or exception, and detect
saturation. A small controlled workload can exercise this slice without cancellation.

1. **Given** all workers are occupied and the pending backlog is full, **when**
   another task is submitted, **then** the caller receives rejection and the
   task has no execution side effects (FR-005, FR-006).
2. **Given** accepted tasks that return a value or throw an exception, **when**
   their observers wait, **then** each sees its own outcome. Subsequent work
   still executes (FR-007, FR-008).
3. **Given** initialized input and a successful task, **when** it runs and a
   caller retrieves its result, **then** submitter writes are visible to the
   task and task writes are visible to that caller (FR-009).

### User Story 3 — Cancel an accepted task safely (P3)

A caller can cancel queued work and request interruption of running work.
Controlled queued and running tasks can exercise cancellation before shutdown.

1. **Given** a pending task, **when** cancellation wins over start, **then**
   the body never runs, one pending slot is available again on return, and all
   observers see cancellation (FR-010, FR-011).
2. **Given** a running task, **when** interrupting cancellation wins over
   completion, **then** observers see cancellation, the running task receives
   a cooperative interrupt request, and the next task inherits neither that
   request nor an interrupt left behind by the previous task (FR-012, FR-013).
3. **Given** cancellation and completion racing, **when** observers retrieve
   the outcome, **then** they agree on the single winner (FR-011).

### User Story 4 — Drain the pool during shutdown (P4)

A caller can end admission, allow accepted work to drain, and observe termination.
Test this with an idle pool and with a controlled running and pending workload.

1. **Given** a racing submission and shutdown, **when** each resolves, **then**
   the task is either accepted and eligible to drain or rejected and never
   executed (FR-014).
2. **Given** a task still running with an already cancelled handle, **when**
   termination is awaited with a finite budget, **then** the wait can time out.
   After the body exits, termination can be observed (FR-015).
3. **Given** repeated shutdown and multiple termination observers, **when** all
   running work exits and pending work drains, **then** each observer can
   observe the stable terminated state (FR-014, FR-015).

### Edge cases and failure scenarios

| Scenario | Expected behavior |
| --- | --- |
| Queue capacity, worker count, or backlog capacity is zero or negative, or a queue item or submitted task is null | Explicit input failure and no partial resource acquisition or mutation (FR-001, FR-005). |
| Queue capacity is one, with producers and consumers contending | Bound, item accounting, FIFO by committed insertion, and transfer visibility still hold (FR-001–004). |
| A queue operation is already interrupted on entry, or interruption races with an enabled transfer | Pre-existing interruption fails without mutation. During a wait, the transfer commits and succeeds or interruption is reported with no mutation by that call. A successful call preserves any concurrent interrupt delivered to it (FR-003). |
| Task result is null, or task throws an ordinary exception | Null is a successful result. Failure preserves its cause. Neither consumes a worker permanently (FR-007). |
| Result observer is interrupted while waiting | Observer exits with interruption. Task and other observers remain independent (FR-008). |
| Non-interrupting cancellation targets a running task, or any cancellation targets a terminal task | The request reports failure and leaves the existing outcome or execution intact (FR-011, FR-012). |
| Cancelled body ignores interruption | Result remains cancelled. The running body occupies its worker until it exits (FR-012, FR-015). |
| Termination observer is interrupted, supplies a negative budget, or supplies zero | Interruption ends that wait without changing the pool. A negative budget is invalid. Zero is an immediate observation (FR-015). |

## Requirements

### Functional Requirements

- **FR-001** The queue MUST accept only a positive fixed capacity and non-null items.
  Successful insertions and removals MUST have an observable FIFO order based on
  their committed effects. Each insertion transfers one item, including duplicates.
- **FR-002** An insertion MUST wait for space when full and a removal MUST wait for
  an item when empty. With the condition satisfied and the waiting caller given
  scheduling opportunities, eligible operations MUST be able to make progress.
- **FR-003** Queue waits MUST be interruptible. Valid pre-interrupted calls report
  interruption without transferring an item. An interrupted operation that reports
  interruption has no transfer effect. If the transfer commits in a race and reports
  success, the interrupt remains observable to the caller.
- **FR-004** Writes by a producer before insertion MUST happen-before accesses by
  the consumer after removing that item.
- **FR-005** The pool MUST enforce a positive, fixed worker bound and a positive,
  fixed backlog bound. It MUST reject null tasks and invalid bounds explicitly.
  With sufficient pending work it MUST support concurrent execution up to the
  configured worker bound on reusable pool platform threads.
- **FR-006** While admission is open, a valid submission MUST be accepted and
  return one result handle if the pending backlog has room at admission. A full
  backlog MUST result in explicit rejection without waiting for capacity, including
  when a worker has yet to pick up waiting work. Rejection has no execution side effects.
- **FR-007** An accepted task MUST run exactly once if it is never cancelled,
  previously accepted work eventually finishes, and the workers receive execution
  time. Its successful value, including null, or failure with its original
  exception as cause MUST be observable unless cancellation wins. Ordinary task
  exceptions MUST leave the pool able to execute subsequent work.
- **FR-008** Multiple callers MUST be able to await and later re-read the same
  terminal outcome. Result waits MUST report interruption without changing the task
  or any other observer's result.
- **FR-009** Submitter writes before accepted submission MUST happen-before actions
  in the task. Task writes before completion MUST happen-before observations after
  retrieval of the successful or failed outcome. Observing cancellation carries
  no publication guarantee for writes by a still-running body.
- **FR-010** If cancellation wins before a task starts, the body MUST never run.
  If that task occupies a pending slot, it MUST release that slot by the time the
  successful cancellation call returns. This applies with either cancellation mode.
- **FR-011** The result handle MUST expose one stable terminal outcome. Cancellation
  and completion race for the same outcome. Requests on terminal handles MUST
  report that no new cancellation occurred.
- **FR-012** A non-interrupting request against a running task MUST fail. When
  interrupting cancellation wins against completion of a running task, it MUST
  request interruption of that task and publish the cancelled outcome. The body
  may continue and continues occupying its worker until it exits.
- **FR-013** A pooled worker MUST begin each new task without an interrupt left
  over from prior work. Any cancellation interrupt MUST be scoped to the task
  whose cancellation won, including when that task exits during the request.
- **FR-014** Graceful shutdown MUST close admission promptly and be safe to repeat.
  Accepted work drains subject to caller cancellation. A racing submission MUST
  be accounted for once as accepted or rejected. Submissions after admission closes
  MUST be rejected.
- **FR-015** A caller MUST be able to observe stable termination and wait for it
  with a finite budget. There is no termination while work is pending, a body
  is executing, or a pool worker remains alive. Expiry and interruption are
  distinct from termination. A zero budget is a snapshot and a negative one is invalid.

### Non-functional requirements

- **NFR-001** Waiting for queue availability, results, or termination MUST avoid
  busy waiting and unbounded polling. Progress assumes runnable threads receive
  execution time. No strict ordering of waiting threads is promised.
- **NFR-002** Queue and pool configuration MUST bound storage for waiting items,
  retained backlog entries, and live pool workers. Repeated cancellations MUST
  preserve these bounds. A graceful drain with finite task bodies MUST release
  all pool workers.
- **NFR-003** Human-authored tests MUST use controlled interleavings, bounded waits,
  and participant cleanup. Timing delays alone cannot establish an ordering.
  Repeat contention cases with bounded runs and give enough context to diagnose
  failures. This feature has no throughput or latency target.

### Correctness invariants

| ID | Invariant |
| --- | --- |
| INV-001 | Queue occupancy stays in `[0, capacity]`. The contents are exactly successful insertions minus successful removals in committed FIFO order (FR-001–003). |
| INV-002 | Live workers and pending submissions each stay within their own configured bound. A rejected submission executes zero times and an accepted one at most once (FR-005–007, FR-010, FR-014). |
| INV-003 | For each accepted submission, success, failure, and cancellation are mutually exclusive and terminal (FR-007–012). |
| INV-004 | Published task and queue data obey the documented happens-before relationships. Worker interruption from one task cannot cross into another (FR-004, FR-009, FR-013). |
| INV-005 | Admission moves only toward closure. Terminated means admission closed, no pending or running work, and all workers exited (FR-014–015). |

### Laboratory objectives

Labs do not add product behavior. They provide the evidence the contract
assumes you understand. They follow the [engineering loop](../../docs/learning/ENGINEERING_LOOP.md).

- **LAB-001** Reproduce a lost update and a JIT-hoisted visibility failure, then
  explain each in terms of JLS §17.4 and compare the fixes (T011).
- **LAB-002** Classify memory-model outcomes of an unsafe publication and of the
  queue handoff with JCStress (T012).
- **LAB-003** Reproduce and diagnose a lock-ordering deadlock and a
  thread-starvation deadlock with thread dumps and JFR (T013).
- **LAB-004** Compare the feature's contract and design with the JDK's
  `ArrayBlockingQueue`, `LinkedBlockingQueue`, `ThreadPoolExecutor` and AQS (T014).
- **LAB-005** Reproduce the ABA problem on a CAS-based stack with recycled
  nodes, fix it, and compare with a lock-based stack (T015).

## Success Criteria

- **SC-001** For capacity one and greater, transfer a known set of items without
  loss, duplication, FIFO violations, capacity overshoot, or stale payloads.
- **SC-002** Fill the configured execution and backlog capacity, observe explicit
  rejection, then free capacity and observe successful admission and stable results.
- **SC-003** Exercise cancel-before-start, cancel-while-running, completion winning
  over cancellation, and worker reuse. Each controlled race yields only outcomes
  allowed by the contract, with no cancellation interrupt affecting another task.
- **SC-004** Observe zero live pool workers after a completed graceful drain, with
  every accepted handle terminal and every rejected task unexecuted.
- **SC-005** For each lab, present a reproduction, a mechanism-level explanation,
  and the limit of the evidence (LAB-001–005).

## Assumptions

- Callers configure bounds and manage pool lifecycle. Tasks and payloads are
  in-memory and tasks eventually return for a successful graceful drain.
- Fatal JVM failures are out of scope. Results distinguish successful values,
  ordinary task failures, cancellation, and interruption of a waiting caller.
- Queue FIFO orders committed items. The pool makes no public task execution
  or completion ordering guarantee. Backpressure is visible rejection.

## Clarifications

### Session 2026-12-03

- Queue interruption has an explicit commit-or-interrupt outcome, including
  pre-interruption. Waiter FIFO and timed queue operations stay outside the scope.
- Pool saturation rejects synchronously. A queued cancellation releases capacity
  before returning, so callers can distinguish real backlog from cancelled work.
- A cancelled result may precede completion of the task body. Graceful termination
  depends on worker lifetime, and a separate finite wait distinguishes expiry.

## Testing expectations and Definition of Done

Human-authored tests cover all four stories, the listed edge and failure cases,
and the concurrency evidence in the task list. Include multiple producers,
consumers, and result observers, both outcomes of controlled races, progress after
interruption, and verification that all worker threads stop. Pair observed behavior
with a brief happens-before and ownership argument. Tests exercise interleavings
and do not substitute for that argument.

All task acceptance criteria are demonstrated, the Java 25 reactor passes
`clean verify`, and the maintainer reviews the API and race reasoning, resolves
review findings, and explicitly approves completion.

## Prerequisites and reading

Understand generics, exceptions, thread lifecycle, interrupt status, and basic
JUnit assertions. Read [JLS §17.2 and §17.4](https://docs.oracle.com/javase/specs/jls/se25/html/jls-17.html),
the Java 25 [concurrency package](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/concurrent/package-summary.html),
[BlockingQueue](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/concurrent/BlockingQueue.html),
[ExecutorService](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/concurrent/ExecutorService.html),
and [Future](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/concurrent/Future.html).
For deeper study use *Java Concurrency in Practice* chapters 3, 5–7, and 14,
especially publication, execution, cancellation, and state-dependent waits.

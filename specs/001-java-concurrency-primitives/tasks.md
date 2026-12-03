# Tasks — Java Concurrency Primitives

**Feature** `SPEC-001`

**Inputs** [Requirements](spec.md), [plan](plan.md), [research](research.md), and
[quickstart](quickstart.md).

**Paths** Item paths identify the existing package directories. Choose the
application and test filenames yourself. Production work belongs in
`flow-concurrency/src/main/java/io/flowengine/concurrency/`.
Write the scenario tests under `flow-concurrency/src/test/java/io/flowengine/concurrency/`.

## Phase 1 — Setup

The Java 25 reactor and JUnit smoke test are available. Verify the toolchain using
the [quickstart](quickstart.md). The first application task is T001.

## Phase 2 — Foundation and User Story 1 (P1)

Demonstrate the queue on its own with known items and controlled contention.

### T001 — Establish the bounded FIFO contract

- [ ] T001 [US1] Establish the uncontended bounded FIFO contract in `flow-concurrency/src/main/java/io/flowengine/concurrency/`.
  - **Dependencies** Bootstrap.
  - **Objective and learning** Choose the minimal typed queue API and establish item accounting and capacity boundaries.
  - **Expected behavior and invariants** Positive fixed capacity, explicit rejection of null items and invalid capacity, FIFO under sequential transfers, one removal per successful insertion (FR-001, INV-001).
  - **Acceptance and test scenarios** Exercise capacities one and greater, repeated fill and drain, duplicate equal items, invalid capacity, and null insertion without a change to queued items.
  - **Constraints** Keep the eventual blocking contract in view. T002 owns waiting behavior. The maintainer chooses the API and representation.
  - **Questions** What identifies an insertion when two items are equal? Which API decisions will have to survive the addition of blocking behavior?
  - **Reading** [BlockingQueue](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/concurrent/BlockingQueue.html), especially capacity, null, and blocking semantics.
  - **Completion checklist**
    - [ ] Document the API choices and invariant. Run the scenario tests and request review.

### T002 — Coordinate producers and consumers

- [ ] T002 [US1] Add bounded waiting in `flow-concurrency/src/main/java/io/flowengine/concurrency/`.
  - **Dependencies** T001.
  - **Objective and learning** Coordinate producers and consumers with state-dependent blocking and atomic transfers.
  - **Expected behavior and invariants** Full and empty calls wait until transfer is possible. Contention preserves the occupancy bound and FIFO accounting (FR-001, FR-002, INV-001, NFR-001).
  - **Acceptance and test scenarios** Cover full and empty waits and progress when the condition changes. Exercise multiple producers and consumers without loss or duplication. Use known, non-overlapping insertions to establish FIFO and explain what can be inferred for concurrent insertions.
  - **Constraints** No waiter fairness requirement or busy wait. Keep the tests' waits bounded.
  - **Questions** What shared state exists? What must be atomic when several awakened callers try to proceed?
  - **Reading** [JLS §17.2](https://docs.oracle.com/javase/specs/jls/se25/html/jls-17.html#jls-17.2) and *Java Concurrency in Practice*, chapter 14.
  - **Completion checklist**
    - [ ] Demonstrate progress and preserve T001's invariants. Run the contention scenarios and request review.

### T003 — Preserve queue interruption and visibility

- [ ] T003 [US1] Complete interruption and publication in `flow-concurrency/src/main/java/io/flowengine/concurrency/`.
  - **Dependencies** T002.
  - **Objective and learning** Identify the happens-before edge and handle an interrupt that races with a transfer.
  - **Expected behavior and invariants** Interrupt before a transfer gives no partial effect. A successful transfer preserves a concurrent interrupt delivered to that caller. Prior writes publish with the item (FR-003, FR-004, INV-001, INV-004).
  - **Acceptance and test scenarios** Pre-interrupted calls against an available queue, blocked producer and consumer interruptions, both allowed race outcomes, continued progress afterward, and a payload with prior writes read after transfer.
  - **Constraints** Cover the published queue contract. Describe any extra synchronization introduced by the tests that could mask visibility defects.
  - **Questions** At which point has the operation become observable? What happens if interruption arrives immediately before or after that point?
  - **Reading** [JLS §17.2.4 and §17.4.5](https://docs.oracle.com/javase/specs/jls/se25/html/jls-17.html) and [BlockingQueue memory consistency](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/concurrent/BlockingQueue.html).
  - **Completion checklist**
    - [ ] Explain the happens-before edge and interrupt race. Run the targeted tests and request review.

## Phase 3 — User Story 2 (P2)

Exercise bounded work and result observation without requiring the cancellation
feature. Keep pool resources releasable in each increment.

### T004 — Establish worker ownership and reuse

- [ ] T004 [US2] Establish worker ownership and cleanup in `flow-concurrency/src/main/java/io/flowengine/concurrency/`.
  - **Dependencies** T003.
  - **Objective and learning** Define how work belongs to the pool and when its resource lifetimes begin and end.
  - **Expected behavior and invariants** Validate worker and backlog bounds and non-null tasks. A pool can run multiple tasks concurrently within its limit, reuse workers, and end worker lifetimes after a basic graceful drain (FR-005, FR-007, FR-014, INV-002).
  - **Acceptance and test scenarios** Reject invalid bounds and null work without creating resources for them. Exercise one-worker reuse, parallel work with two workers, and shutdown of an idle pool and a simple finite workload.
  - **Constraints** Reusable platform threads. Include basic lifecycle cleanup now so callers and tests can release workers. T009 covers stronger closure and wait guarantees.
  - **Questions** Who owns a worker and what demonstrates its lifetime has ended? Where can construction or startup fail?
  - **Reading** [Thread](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/lang/Thread.html) and [ExecutorService](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/concurrent/ExecutorService.html).
  - **Completion checklist**
    - [ ] Document worker ownership and demonstrate reuse, bounds, and cleanup. Run tests and request review.

### T005 — Enforce bounded admission

- [ ] T005 [US2] Enforce bounded admission in `flow-concurrency/src/main/java/io/flowengine/concurrency/`.
  - **Dependencies** T004.
  - **Objective and learning** Make caller-visible backpressure predictable under load.
  - **Expected behavior and invariants** Admission is explicit. A full backlog rejects without waiting for space. Rejected work never runs and accepted work stays accountable (FR-005–007, INV-002, NFR-002).
  - **Acceptance and test scenarios** Occupy all workers, fill the backlog, submit from competing callers, observe rejection without task effects, and show admission resumes when a slot becomes available.
  - **Constraints** Account for execution slots and backlog separately. Continue to bound retained entries under later cancellation work.
  - **Questions** What event admits a task? Which capacity guarantees hold while submission and worker pickup race?
  - **Reading** [ThreadPoolExecutor saturation policies](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/concurrent/ThreadPoolExecutor.html).
  - **Completion checklist**
    - [ ] Demonstrate saturation, rejection, and renewed admission. Run tests and request review.

### T006 — Publish results and task failures

- [ ] T006 [US2] Publish observable task outcomes in `flow-concurrency/src/main/java/io/flowengine/concurrency/`.
  - **Dependencies** T005.
  - **Objective and learning** Design ownership and publication of a result across threads.
  - **Expected behavior and invariants** Accepted work yields an observable handle. Success (including null) and failure are stable. Observer interruption is distinct from failure, and task exceptions leave the worker pool usable (FR-006–009, INV-003, INV-004).
  - **Acceptance and test scenarios** Read success and failure from multiple observers, including before and after completion. Interrupt a waiting observer without affecting the task. Verify input and result visibility and that work continues after an exception.
  - **Constraints** Preserve the original failure cause. Describe the visibility guarantee for failed retrieval as well as successful retrieval.
  - **Questions** What distinguishes an absent result from null success? What makes both a late observer and a previously waiting observer see the same outcome?
  - **Reading** [Future](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/concurrent/Future.html) and [JLS §17.4.5](https://docs.oracle.com/javase/specs/jls/se25/html/jls-17.html#jls-17.4.5).
  - **Completion checklist**
    - [ ] Explain result publication. Run success, failure, and interruption scenarios and request review.

## Phase 4 — User Story 3 (P3)

Use controlled pending and running tasks to evaluate cancellation separately
from final pool termination.

### T007 — Cancel work before execution

- [ ] T007 [US3] Specify in code the effect of queued cancellation in `flow-concurrency/src/main/java/io/flowengine/concurrency/`.
  - **Dependencies** T006.
  - **Objective and learning** Reconcile pending task ownership, result outcomes, and backlog capacity.
  - **Expected behavior and invariants** A pending cancellation that wins prevents execution, exposes a stable cancelled outcome, and frees the occupied slot by return (FR-010, FR-011, INV-002, INV-003, NFR-002).
  - **Acceptance and test scenarios** Exercise both modes for a pending task, reuse its slot while workers remain busy, repeat cancellation attempts and repeated cancel-and-resubmit cycles, and race cancellation with start.
  - **Constraints** Repeated cancellations must preserve the backlog storage bound.
  - **Questions** When is a task eligible to move from pending to running? What can another submitter rely on once cancellation returns?
  - **Reading** [Future cancellation contract](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/concurrent/Future.html).
  - **Completion checklist**
    - [ ] Demonstrate capacity reuse and account for each permitted race outcome. Run tests and request review.

### T008 — Contain running cancellation and interrupts

- [ ] T008 [US3] Handle running-task cancellation and worker reuse in `flow-concurrency/src/main/java/io/flowengine/concurrency/`.
  - **Dependencies** T007.
  - **Objective and learning** Separate task result lifetime from execution lifetime and reason about interrupt ownership.
  - **Expected behavior and invariants** A non-interrupting running cancellation fails. An interrupting winner publishes cancellation and requests an interrupt scoped to the running task. Completion is stable, and subsequent work starts clean (FR-011–013, INV-003, INV-004).
  - **Acceptance and test scenarios** Exercise cooperative and interrupt-ignoring tasks, cancellation and completion winning in separate cases, repeated cancellation, body exit while cancellation is in progress, and the next task on a reused worker.
  - **Constraints** A still-running cancelled task continues to occupy its worker. Treat task exceptions and interrupt delivery as separate concerns.
  - **Questions** What evidence identifies which task owns the worker when a request is made? Which result wins if the body exits while cancellation is in flight?
  - **Reading** *Java Concurrency in Practice*, chapter 7, and [Thread interruption](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/lang/Thread.html).
  - **Completion checklist**
    - [ ] Explain the lifetime and race rules. Run cancellation and reuse scenarios and request review.

## Phase 5 — User Story 4 (P4)

Verify closure against concurrent submission and distinguish result completion
from the end of every worker lifetime.

### T009 — Finish graceful closure and bounded termination observation

- [ ] T009 [US4] Finish graceful closure and its termination contract in `flow-concurrency/src/main/java/io/flowengine/concurrency/`.
  - **Dependencies** T008.
  - **Objective and learning** Make admission closure, drain, and stable termination observable under races.
  - **Expected behavior and invariants** Closing admission is irreversible and repeatable. Each racing submission is accounted for. A bounded wait distinguishes termination, expiry, and interruption (FR-014, FR-015, INV-002, INV-005, NFR-001, NFR-002).
  - **Acceptance and test scenarios** Exercise both submission/close outcomes, multiple close callers and termination observers, idle drain, zero and invalid budgets, wait expiry and interruption, and a cancelled body that outlives its handle.
  - **Constraints** Graceful closure does not interrupt work on its own. Termination includes actual worker exit and availability of the terminal outcomes.
  - **Questions** What makes admission closure observable to another thread? What must have happened before a termination observer can report success?
  - **Reading** [ExecutorService shutdown and termination](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/concurrent/ExecutorService.html).
  - **Completion checklist**
    - [ ] Account for all accepted work, confirm worker exit, run closure scenarios and request review.

## Phase 6 — Cross-cutting evidence

### T010 — Review integrated safety and progress evidence

- [ ] T010 Review integrated evidence with the tests in `flow-concurrency/src/test/java/io/flowengine/concurrency/`.
  - **Dependencies** T003, T006, T008, T009.
  - **Objective and learning** Validate the feature across boundaries and communicate which concurrency claims are established by reasoning and which are exercised by tests.
  - **Expected behavior and invariants** The integrated queue and pool preserve INV-001 through INV-005. Test runs remain bounded and clean up all participating threads (NFR-001–003).
  - **Acceptance and test scenarios** Re-run the feature tests and the whole reactor. Repeat a bounded mix of producers, submissions, failures, cancellations, and shutdown. Record controlled race demonstrations, worker cleanup, and scope limits of the evidence.
  - **Constraints** Keep validation focused on correctness. Use [SC-001 through SC-004](spec.md#success-criteria) and the Definition of Done as the review basis.
  - **Questions** Which case could still pass because the test itself publishes state? Which required interleaving has no direct test evidence?
  - **Reading** [JLS §17](https://docs.oracle.com/javase/specs/jls/se25/html/jls-17.html) and the [review protocol](../../docs/reviews/README.md).
  - **Completion checklist**
    - [ ] Present the evidence and resolve review findings. The maintainer explicitly approves completion.

## Dependencies & Execution Order

```text
T001 → T002 → T003 → T004 → T005 → T006 → T007 → T008 → T009 → T010
```

Tasks change closely related behavior. The recommended order keeps reviews small
and is designed for one maintainer. Use task acceptance and its scenarios
together as the review unit.

| Requirements | Tasks |
| --- | --- |
| FR-001–004, SC-001 | T001–T003 |
| FR-005–009, SC-002 | T004–T006 |
| FR-010–013, SC-003 | T007–T008 |
| FR-014–015, SC-004 | T004, T009 |
| NFR-001–003, INV-001–005 | T001–T010, with integrated evidence in T010 |

## Implementation Strategy

Deliver US1 as the initial usable slice. Review the three queue increments
before beginning the pool. Demonstrate US2, then cancellation, then full
shutdown. Close the feature with the integrated evidence review.

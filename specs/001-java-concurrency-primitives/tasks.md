# Tasks — Java Concurrency Primitives

**Feature** `SPEC-001`

**Inputs** [Requirements](spec.md), [plan](plan.md), [research](research.md), and
[quickstart](quickstart.md).

**Paths** Item paths identify the existing package directories. Choose the
application and test filenames yourself. Production work belongs in
`flow-concurrency/src/main/java/io/flowengine/concurrency/`.
Write the scenario tests under `flow-concurrency/src/test/java/io/flowengine/concurrency/`.

**Track tasks activated with this feature** ([ADR 0010](../../docs/adr/0010-cross-cutting-tracks.md)): SPEC-019 T001 (CI pipeline), any time after T003.

## Phase 1 — Setup

The Java 25 reactor and JUnit smoke test are available. Verify the toolchain using
the [quickstart](quickstart.md). The first application task is T001.

## Phase 2 — Foundation and User Story 1 (P1)

Demonstrate the queue on its own with known items and controlled contention.

### T001 — Establish the bounded FIFO contract

- [x] T001 [US1] Establish the uncontended bounded FIFO contract in `flow-concurrency/src/main/java/io/flowengine/concurrency/`.
  - **Dependencies** Bootstrap.
  - **Objective and learning** Choose the minimal typed queue API and establish item accounting and capacity boundaries.
  - **Expected behavior and invariants** Positive fixed capacity, explicit rejection of null items and invalid capacity, FIFO under sequential transfers, one removal per successful insertion (FR-001, INV-001).
  - **Acceptance and test scenarios** Exercise capacities one and greater, repeated fill and drain, duplicate equal items, invalid capacity, and null insertion without a change to queued items.
  - **Constraints** Keep the eventual blocking contract in view. T002 owns waiting behavior. The maintainer chooses the API and representation.
  - **Questions** What identifies an insertion when two items are equal? Which API decisions will have to survive the addition of blocking behavior?
  - **Reading** [BlockingQueue](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/concurrent/BlockingQueue.html), especially capacity, null, and blocking semantics.
  - **Completion checklist**
    - [x] Document the API choices and invariant. Run the scenario tests and request review.

### T002 — Coordinate producers and consumers

- [ ] T002 [US1] Add bounded waiting in `flow-concurrency/src/main/java/io/flowengine/concurrency/`.
  - **Dependencies** T001.
  - **Objective and learning** Coordinate producers and consumers with state-dependent blocking and atomic transfers.
  - **Expected behavior and invariants** Full and empty calls wait until transfer is possible. Contention preserves the occupancy bound and FIFO accounting (FR-001, FR-002, INV-001, NFR-001).
  - **Acceptance and test scenarios** Cover full and empty waits and progress when the condition changes. Exercise multiple producers and consumers without loss or duplication. Use known, non-overlapping insertions to establish FIFO and explain what can be inferred for concurrent insertions.
  - **Constraints** No waiter fairness requirement or busy wait. Keep the tests' waits bounded.
  - **Questions** What shared state exists? What must be atomic when several awakened callers try to proceed?
  - **Reading** [JLS §17.2](https://docs.oracle.com/javase/specs/jls/se25/html/jls-17.html#jls-17.2) and *Java Concurrency in Practice*, chapter 14.
  - **Reproduce** Replace the `while` around `await()` with `if`, and use one shared condition with `signal()` instead of two conditions. Find the interleavings that lose an item or a wake-up. Your review notes show you already did the first. Record which test caught each variant.
  - **Evaluate** Compare your two-condition single-lock design with `LinkedBlockingQueue`'s two-lock design (`putLock`/`takeLock`). When does a second lock pay off and what invariant becomes harder to state?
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
  - **Reproduce** Before fixing anything, write the T011 stop-flag lab and then a deliberately unsynchronized handoff. Observe that it *usually* works. Explain why that observation proves nothing.
  - **Evaluate** List each happens-before edge your queue relies on (unlock→lock on the same monitor, `Condition.await` re-acquisition) and the JLS clause for each. Record the cases that only the T012 JCStress experiment can examine.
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
  - **Reproduce** Start one platform thread per task in a loop of 100,000 submissions. Record thread creation cost and the failure mode, with the JFR `jdk.ThreadStart` count or the OS thread limit.
  - **Evaluate** Explain what worker reuse saves (thread creation, stack memory, scheduler entries) and what it costs: leaked `ThreadLocal` state and interrupts. T008 handles the interrupt half.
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
  - **Reproduce** Use an unbounded backlog and submit faster than the workers drain. Watch heap growth in JFR or `jcmd GC.heap_info` until latency explodes. That is the failure backpressure prevents.
  - **Evaluate** Compare rejecting, blocking the caller, and caller-runs (`ThreadPoolExecutor.CallerRunsPolicy`) as saturation policies. Which one fits a scheduler loop that must stay responsive?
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
  - **Reproduce** Publish a result through a plain field without synchronization and read it from another thread. Explain why the reader may see `null`, a stale value or a partially constructed object, even if your test never shows it.
  - **Evaluate** Compare your handle with `FutureTask`'s state field and `CompletableFuture`. Which guarantees did you need, and which extra features (composition, callbacks) do they add at what cost?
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
  - **Reproduce** Cancel a queued task with a naive design that only marks the handle. Show that the dead entry still occupies a backlog slot and that repeated cancel-and-resubmit eventually rejects everything.
  - **Evaluate** Compare eager removal from the backlog with lazy skipping at pickup. Which one keeps the FR-010 promise about capacity on return, and what does each cost under heavy cancellation?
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
  - **Reproduce** Let a worker leave its interrupt flag set after a cancelled task. Show the next unrelated task failing immediately with `InterruptedException`. This is the bug FR-013 forbids.
  - **Evaluate** Explain why `Thread.stop` is unavailable and what that means for a task that ignores interruption. SPEC-006 answers this with process supervision, so write down your prediction now.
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
  - **Reproduce** Call shutdown while a submitter is between its admission check and its enqueue. Show a task that is neither rejected nor executed, then fix the check-then-act race.
  - **Evaluate** Compare your termination wait with `ExecutorService.awaitTermination` and `close()` (Java 19+). What does `close()` do that `shutdown()` does not?
  - **Completion checklist**
    - [ ] Account for all accepted work, confirm worker exit, run closure scenarios and request review.

## Phase 6 — Cross-cutting evidence

### T010 — Review integrated safety and progress evidence

- [ ] T010 Review integrated evidence with the tests in `flow-concurrency/src/test/java/io/flowengine/concurrency/`.
  - **Dependencies** T003, T006, T008, T009, and labs T011–T014.
  - **Objective and learning** Validate the feature across boundaries and communicate which concurrency claims are established by reasoning and which are exercised by tests.
  - **Expected behavior and invariants** The integrated queue and pool preserve INV-001 through INV-005. Test runs remain bounded and clean up all participating threads (NFR-001–003).
  - **Acceptance and test scenarios** Re-run the feature tests and the whole reactor. Repeat a bounded mix of producers, submissions, failures, cancellations, and shutdown. Record controlled race demonstrations, worker cleanup, and scope limits of the evidence.
  - **Constraints** Keep validation focused on correctness. Use [SC-001 through SC-004](spec.md#success-criteria) and the Definition of Done as the review basis.
  - **Questions** Which case could still pass because the test itself publishes state? Which required interleaving has no direct test evidence?
  - **Reading** [JLS §17](https://docs.oracle.com/javase/specs/jls/se25/html/jls-17.html) and the [review protocol](../../docs/reviews/README.md).
  - **Reproduce** Revert each fix you made in T002–T009 one at a time and confirm that at least one test fails for each. Record any fix that no test detects.
  - **Evaluate** Write a one-page summary: which claims rest on reasoning, which on controlled tests, which on JCStress, and which remain unproven.
  - **Completion checklist**
    - [ ] Present the evidence and resolve review findings. The maintainer explicitly approves completion.

## Phase 7 — Laboratories (interleaved with the phases above)

These labs make the failures behind the contract visible. Do them at the
positions given in the execution order below. Put lab code under
`flow-concurrency/src/test/java/io/flowengine/concurrency/lab/`, or in a JCStress
source set when T012 activates one. Lab code is learning evidence, not
production API. See the [engineering loop](../../docs/learning/ENGINEERING_LOOP.md).

### T011 — Lab: reproduce races and visibility failures

- [ ] T011 [LAB] Reproduce and explain lost updates and visibility failures (`flow-concurrency/src/test/java/io/flowengine/concurrency/lab/`).
  - **Dependencies** T002. Do it before T003.
  - **Reproduce** (a) Several threads increment a plain `int` counter. Record the
    lost-update rate for 2, 4 and 8 threads. (b) A worker loops on a non-volatile
    `boolean running` flag that another thread clears. Run with the default JIT
    and again with `-Xint`, and record which run never terminates. (c) Discuss,
    without needing to reproduce it, how an object can be observed partially
    constructed through a racy reference.
  - **Understand** Explain (a) as a non-atomic read-modify-write and (b) as a
    legal compiler transformation (loop-invariant hoisting) under JLS §17.4.
    Explain why `-Xint` changes the outcome but not the correctness verdict.
  - **Design** Fix (a) with `synchronized`, `AtomicInteger` and `LongAdder`, and
    (b) with `volatile`. Explain which fix provides atomicity, which visibility,
    and which both.
  - **Prove** Show that the fixed variants never lose updates or hang within a
    bounded run, and state why a bounded run is not a proof.
  - **Evaluate** Use a simple timing loop now, and JMH again in SPEC-003, to compare
    the three counter fixes at 1 and 8 threads. Explain why `LongAdder` wins under
    contention and loses on reads.
  - **Read** [JLS §17.4](https://docs.oracle.com/javase/specs/jls/se25/html/jls-17.html#jls-17.4),
    *Java Concurrency in Practice* ch. 3, Aleksey Shipilёv, [Java Memory Model Pragmatics](https://shipilev.net/blog/2014/jmm-pragmatics/).
  - **Completion checklist**
    - [ ] Record the reproductions, explanations and limits of the evidence. Request review.

### T012 — Lab: first JCStress experiment

- [ ] T012 [LAB] Examine the queue handoff and a racy publication with JCStress (`flow-concurrency` JCStress source set, configured at activation).
  - **Dependencies** T003.
  - **Reproduce** Write a JCStress test for an unsafely published object (a
    non-final field read through a racy reference). Mark the "default value"
    outcome as ACCEPTABLE_INTERESTING and run it. Then write one for your queue's
    `put`/`take` payload visibility.
  - **Understand** Explain JCStress outcome classes (ACCEPTABLE, FORBIDDEN,
    ACCEPTABLE_INTERESTING) and why a FORBIDDEN outcome that never appears is
    still not a proof. Explain why x86's strong memory model hides some reorderings
    that ARM (for example Apple Silicon) can show.
  - **Design** Choose which observable outcomes are forbidden by FR-004.
  - **Prove** Run both experiments and record the outcome histogram, the hardware and the JDK.
  - **Evaluate** Compare what JCStress showed with what your JUnit tests in T003 can show.
  - **Read** [JCStress samples](https://github.com/openjdk/jcstress/tree/master/jcstress-samples/src/main/java/org/openjdk/jcstress/samples),
    especially the JMM `BasicJMM_*` series.
  - **Completion checklist**
    - [ ] Ask the mentor to configure the JCStress build scaffolding (allowed by AGENTS.md), then write the tests yourself and request review.

### T013 — Lab: deadlock and liveness diagnosis

- [ ] T013 [LAB] Reproduce and diagnose deadlocks, including thread-starvation deadlock in your pool (`flow-concurrency/src/test/java/io/flowengine/concurrency/lab/`).
  - **Dependencies** T006. Do it before T007.
  - **Reproduce** (a) Two threads acquire two locks in opposite order. (b) On
    your own pool with one worker, a task submits a subtask and waits for its
    result. (c) A livelock where two threads keep backing off in step with
    `tryLock`, and the randomized backoff that breaks it.
  - **Understand** Capture `jcmd <pid> Thread.print` and a JFR recording for (a)
    and (b). Explain why the JVM reports (a) as a deadlock but not (b). Relate (b)
    to JCiP §8.1.1 and to why a scheduler must never block a worker on another
    task in the same bounded pool.
  - **Design** Fix (a) with global lock ordering or `tryLock` with timeout. For
    (b), decide what your pool's contract says about nested waiting (SPEC-001
    lists it as a non-goal) and document the hazard.
  - **Prove** Write bounded tests that detect the hang through a timeout and
    report the involved threads' states.
  - **Evaluate** Note which diagnosis tool answered which question and the
    overhead of keeping JFR on.
  - **Read** *Java Concurrency in Practice* ch. 10, [jcmd](https://docs.oracle.com/en/java/javase/25/docs/specs/man/jcmd.html).
  - **Completion checklist**
    - [ ] Bring thread dumps, the explanation and the tests to review.

### T014 — Read the JDK: compare with `ArrayBlockingQueue` and `ThreadPoolExecutor`

- [ ] T014 [LAB] Read and compare JDK implementations with yours (notes in `docs/reviews/` or your own notes file).
  - **Dependencies** T009.
  - **Reproduce** Run your SPEC-001 scenario tests, adapted, against
    `ArrayBlockingQueue` and a `ThreadPoolExecutor` with a bounded queue and
    `AbortPolicy`. Find at least one scenario where the JDK behaves differently
    from your contract, for example rejection while a worker is about to pick up,
    or `prestartAllCoreThreads`.
  - **Understand** In `ThreadPoolExecutor`, explain how `ctl` packs run state
    and worker count into one `AtomicInteger`, why `Worker` extends
    `AbstractQueuedSynchronizer`, and what `interruptIdleWorkers` protects
    against. In AQS, explain the CLH-style wait queue and `LockSupport.park`.
  - **Design** List two ideas you would adopt and one you would reject, with reasons.
  - **Prove** Your adapted scenario tests document the behavioral differences.
  - **Evaluate** Estimate the cost of your design choices (one lock, explicit
    handles) against the JDK's lock-free fast paths. SPEC-003 measures this.
  - **Read** JDK 25 sources: `java.util.concurrent.ThreadPoolExecutor`,
    `ArrayBlockingQueue`, `LinkedBlockingQueue`, `locks.AbstractQueuedSynchronizer`
    (in `$JAVA_HOME/lib/src.zip`). Doug Lea, [The java.util.concurrent Synchronizer Framework](https://gee.cs.oswego.edu/dl/papers/aqs.pdf).
  - **Completion checklist**
    - [ ] Present the comparison notes and the differing scenarios for review.

### T015 — Lab: lock-free stack and the ABA problem

- [ ] T015 [LAB] Build a Treiber stack with `VarHandle` or `AtomicReference` and reproduce ABA with recycled nodes (`flow-concurrency/src/test/java/io/flowengine/concurrency/lab/`).
  - **Dependencies** T012. Do it before T014, so the JDK reading can compare
    your CAS loop with the lock-free fast paths in `ThreadPoolExecutor` and AQS.
  - **Reproduce** Recycle nodes through a free list and construct the ABA interleaving.
  - **Understand** Explain why garbage collection normally prevents ABA in Java
    and what `AtomicStampedReference` adds.
  - **Design** Fix ABA with a stamped reference or by never recycling nodes, and
    state the memory cost of each fix.
  - **Prove** A bounded test that drives the ABA interleaving deterministically
    and shows the corrupted stack before the fix and an intact stack after it.
  - **Evaluate** Compare with a lock-based stack using JMH in SPEC-003.
  - **Read** *The Art of Multiprocessor Programming* ch. 10–11, [VarHandle](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/lang/invoke/VarHandle.html).
  - **Completion checklist**
    - [ ] Present the interleaving, the fix and the comparison for review.

## Dependencies & Execution Order

```text
T001 → T002 → T011 → T003 → T012 → T004 → T005 → T006 → T013 → T007 → T008 → T009 → T014 → T010
                                  └→ T015 (any time after T012, finished before T014)
```

The labs sit where the matching problem first matters. Tasks change closely
related behavior. The recommended order keeps reviews small and is designed for
one maintainer. Use task acceptance and its scenarios together as the review unit.

| Requirements | Tasks |
| --- | --- |
| FR-001–004, SC-001 | T001–T003, labs T011–T012 |
| FR-005–009, SC-002 | T004–T006 |
| FR-010–013, SC-003 | T007–T008, lab T013 |
| FR-014–015, SC-004 | T004, T009 |
| LAB-001–005, SC-005 | T011–T015 |
| NFR-001–003, INV-001–005 | T001–T010, with integrated evidence in T010 |

## Implementation Strategy

Deliver US1 as the initial usable slice. Review the three queue increments and
the two memory-model labs before beginning the pool. Demonstrate US2, diagnose
liveness failures, then cancellation, then full shutdown. Read the JDK
implementations last, when you can recognize the problems they solve, and close
the feature with the integrated evidence review.

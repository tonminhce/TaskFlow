# Research — Java Concurrency Primitives

## Queue coordination

**Decision** Treat the queue as a bounded, independently testable transfer
mechanism. The JDK queue contract is reading for interruptible waits and visibility.
The maintainer implements the learning queue.

**Alternatives** Intrinsic monitors have a small API surface. Explicit locks and
conditions express distinct wait conditions and expose more lifecycle choices.
Different storage representations trade memory predictability for flexibility.
The maintainer will justify the choice with the bounds, wait-interruption rules,
and the effect of contention. [JLS §17](https://docs.oracle.com/javase/specs/jls/se25/html/jls-17.html)
and [BlockingQueue](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/concurrent/BlockingQueue.html).

## Saturation and admissible work

**Decision** Use a fixed pool of reusable platform threads and explicit rejection
for a full backlog. This gives the caller a visible backpressure signal and bounds
the work held in memory.

**Alternatives** Blocking the submitter moves waiting into the caller's thread
and can interact badly with nested submission. Caller-runs shifts task lifetime
and isolation into the caller. An unbounded backlog trades apparent admission
success for growing resource consumption. The JDK executor is a semantic
reference. Delegating scheduling to it would bypass the exercise.
[ThreadPoolExecutor](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/concurrent/ThreadPoolExecutor.html).

## Result handling and interruption

**Decision** Cancellation and completion compete for one observable outcome.
Interrupting cancellation is cooperative. A cancelled handle can coexist with
an executing task and a busy worker.

**Alternatives** A familiar JDK result type makes integration easier and brings
additional contract obligations. A focused type keeps the surface small and
requires the caller-facing semantics to be described. The maintainer chooses
the API and how to justify ownership of any interrupt request.
[Future](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/concurrent/Future.html)
and [ExecutorService](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/concurrent/ExecutorService.html).

## Safe closure and validation

**Decision** Close admission, drain accepted work, and expose a bounded wait as
a distinct observation. Exclude forced stops and task execution deadlines.

**Alternatives** Forced shutdown needs a policy for work that never starts and
running tasks that ignore interruption. A bounded lifecycle test can control
participants and force relevant events to contend. A repeated run can expose
additional schedules, with limited coverage of memory model outcomes. Document
the happens-before reasoning and use a harness such as JCStress only when a
later feature calls for it. [JLS §17.4.5](https://docs.oracle.com/javase/specs/jls/se25/html/jls-17.html#jls-17.4.5)
and [JUnit build support](https://docs.junit.org/6.1.3/running-tests/build-support.html).

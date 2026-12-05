# Research — Execution Isolation and Process Supervision

**Feature** `SPEC-006` · **Prepared** 2026-12-03

## Decisions and alternatives

### Platform and virtual threads

**Evidence** Virtual threads allow thread-per-task execution and can relinquish their carrier while blocking. JEP 491 delivered in JDK 24 removes monitor-based pinning in usual synchronized paths. Native and foreign execution can still pin.

**Implication for FlowEngine** A thread-per-task strategy bounds actual scarce resources separately. Compare workload throughput at the same explicit admission and downstream limits. Keep queue wait and service time separate. [JEP 444](https://openjdk.org/jeps/444) · [JEP 491](https://openjdk.org/jeps/491) · [Java 25 virtual threads](https://docs.oracle.com/en/java/javase/25/core/virtual-threads.html).

### ForkJoin, CPU work and async stages

**Evidence** ForkJoinPool uses work stealing and exposes configurable target parallelism. CompletableFuture asynchronous methods without an explicit executor generally use the common pool.

**Implication for FlowEngine** Use a named, owned execution environment for comparable CPU tests. Compare decomposition and locality with the platform reference. Avoid silently shifting work to a shared pool when interpreting data. [ForkJoinPool](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/concurrent/ForkJoinPool.html) · [CompletableFuture](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/concurrent/CompletableFuture.html).

### Stable execution context and preview isolation

**Evidence** Scoped Values were finalized in Java 25. Structured Concurrency remains a fifth preview in Java 25, with API details subject to change.

**Implication for FlowEngine** Compare an explicit context argument with ScopedValue for execution context, and test its lifecycle on the chosen asynchronous boundary. Separately study preview structure without adding preview flags or dependencies to the core reactor. [JEP 506](https://openjdk.org/jeps/506) · [JEP 505](https://openjdk.org/jeps/505).

### Process supervision and termination

**Evidence** The Process API separates exit observation from calling destroy and documents finite pipes that can block child and parent output processing.

**Implication for FlowEngine** A mandatory subprocess strategy provides the only hard termination boundary, since `Thread.stop` is unsupported, with explicit I/O, process and exit ownership. Descendants and OS security boundaries need independent reasoning. [Process](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/lang/Process.html) · [ProcessHandle](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/lang/ProcessHandle.html).

### Focused primitives and evidence

**Evidence** Semaphore documents permits independently of thread creation. Phaser represents phased barriers. StampedLock and VarHandle expose contracts with stronger reasoning obligations than basic locking or atomic access.

**Implication for FlowEngine** Use advanced primitives in bounded comparative experiments only when the selected evidence question justifies them. Use JFR to observe contention, allocation and execution effects after conformance. [Semaphore](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/concurrent/Semaphore.html) · [Phaser](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/concurrent/Phaser.html) · [StampedLock](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/concurrent/locks/StampedLock.html) · [VarHandle](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/lang/invoke/VarHandle.html) · [JFR](https://docs.oracle.com/en/java/javase/25/docs/api/jdk.jfr/module-summary.html).

## Questions to carry into the design review

- Which context and resource facts must outlive a body, and which can be scoped to invocation?
- What explains the performance trade-off under saturation after common resource and output constraints are fixed?
- How can a false JDK-version assumption produce a misleading pinning conclusion?

## Reading sequence

Read *Java Performance* on measurement and threads, *Java Concurrency in Practice* on executor lifecycle and liveness, and *Design Patterns* on Strategy and Adapter. Use the tasks to test each claimed relationship.

# Research — Task Lifecycle and Failure Handling

**Feature** `SPEC-004` · **Prepared** 2026-12-03

## Decisions and alternatives

### Elapsed time and wall time

**Evidence** The Java elapsed-time facility has an arbitrary origin. A Java Clock supplies instants and provides a convenient substitution boundary for calendar/time-of-day observations.

**Implication for FlowEngine** Keep the in-JVM deadline and interruption contract independent of schedule wall time. Test deadline precedence against a controllable source and define what future persistence would need to store separately. [System.nanoTime](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/lang/System.html#nanoTime()) · [Clock](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/time/Clock.html).

### Logical cancellation and physical execution

**Evidence** The JDK's Future and Thread contracts describe attempted interruption and allow computation to continue. CompletableFuture cancellation is a completion state and has no direct control over the source computation.

**Implication for FlowEngine** Preserve attempt observation, interruption intent, and exit as distinct states. Compare useful cancellation outcomes for queued, running and retry-waiting work. Timeouts and cancelled results cannot prove that side effects were rolled back. [Future](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/concurrent/Future.html) · [Thread](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/lang/Thread.html) · [CompletableFuture](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/concurrent/CompletableFuture.html).

### Trigger rules and run outcomes

**Evidence** Airflow documents trigger rules over direct upstream tasks and cautions that a successful cleanup leaf can mask earlier failure under its leaf aggregation.

**Implication for FlowEngine** Use a small declarative rule vocabulary with explicit readiness and impossibility. FlowEngine will keep failed required tasks visible in the run outcome even when a cleanup leaf succeeds. [Airflow trigger rules](https://airflow.apache.org/docs/apache-airflow/3.4.0/core-concepts/dags.html#trigger-rules) · [Airflow Dag Runs](https://airflow.apache.org/docs/apache-airflow/3.4.0/core-concepts/dag-run.html).

## Questions to carry into the design review

- Who is allowed to choose the terminal outcome for an attempt? What is the boundary at a deadline shared by multiple observers?
- What evidence is sufficient to say the body never started or actually exited?
- What terminal facts remain after a report branch is skipped? Can successful cleanup obscure an earlier failure?

## Reading sequence

Read *Java Concurrency in Practice* on cancellation and shutdown, *Release It!* on timeouts and stability, and *Design Patterns* on Strategy and State. Use the readings to challenge the first draft of the ownership proposal.

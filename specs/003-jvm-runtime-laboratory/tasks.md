# Tasks — JVM Runtime Laboratory

**Feature** `SPEC-003`

**Input** [Requirements](spec.md), [plan](plan.md), [research](research.md),
[quickstart](quickstart.md). Each task follows the
[engineering loop](../../docs/learning/ENGINEERING_LOOP.md). Benchmarks go in a
new `flow-bench` module, created at activation (the mentor may add the Maven
scaffolding on request). Reports go in `docs/lab-reports/SPEC-003/` or your own notes.

## Phase 1 — Setup

Ask for the `flow-bench` module scaffolding with JMH and JOL pinned. Check that
`java -XX:+PrintFlagsFinal -version` works and record your machine and JDK.

## Phase 2 — Memory (P1)

### T001 — Predict and measure object footprint

- [ ] T001 [US1] Measure the footprint of SPEC-002 definitions with JOL.
  - **Dependencies** SPEC-002 T004.
  - **Traces** FR-001, INV-001, NFR-001, SC-001.
  - **Reproduce** Build a 1,000,000-task chain and a 1,000,000-task wide graph.
    Record heap after full GC (`jcmd <pid> GC.heap_info`, or JOL `GraphLayout`).
    Compare with the sum of the identifier string lengths.
  - **Understand** Draw the layout of one task: object header (mark word and
    class pointer), fields, padding, references, the `String` and its `byte[]`,
    collection entries, and boxed `Integer`s. Explain compressed oops and object alignment.
  - **Design** Predict bytes per task for your representation and for one
    alternative (for example the index-based representation from SPEC-002 T004) before measuring.
  - **Build** A JOL harness that prints instance layouts and retained graph sizes.
  - **Prove** Compare predictions with measurements under the default flags,
    `-XX:+UseCompactObjectHeaders` (JEP 519) and `-XX:-UseCompressedOops`.
  - **Evaluate** Decide whether SPEC-002's representation needs to change for
    SPEC-015's scale. If it does, change it, keep the tests green, and record the saving.
  - **Read** [JOL](https://github.com/openjdk/jol), [JEP 519](https://openjdk.org/jeps/519),
    Shipilёv, [Java Objects Inside Out](https://shipilev.net/jvm/objects-inside-out/).
  - **Done when** The prediction table, measurements and decision are reviewed.

## Phase 3 — Benchmarking (P2)

### T002 — Write benchmarks that survive the JIT

- [ ] T002 [US2] Benchmark the SPEC-001 counters and queue, and one graph query, with JMH.
  - **Dependencies** T001, SPEC-001 T011.
  - **Traces** FR-002, INV-002, NFR-001, NFR-002, SC-002.
  - **Reproduce** Write the naive versions: a result that is never used, a
    constant input, a single fork with no warm-up, and a `System.nanoTime` loop.
    Show the absurd numbers.
  - **Understand** Explain dead-code elimination, constant folding, on-stack
    replacement, profile pollution across benchmarks in one JVM (why forks
    matter), and what `Blackhole` and `@State` do.
  - **Design** Choose parameters (thread counts, queue capacity, graph size) and
    the JMH modes (throughput, average time, sample time) for each question.
  - **Build** Benchmarks for the `int`/`synchronized`/`AtomicInteger`/`LongAdder`
    counters at 1 and 8 threads, your queue against `ArrayBlockingQueue`, and one SPEC-002 query.
  - **Prove** Each benchmark has its broken variant next to it, and the report explains the difference.
  - **Evaluate** Use `-prof gc` to report allocation per operation. Explain the
    counter results using the T011 reasoning, and your queue against the JDK queue using SPEC-001 T014.
  - **Read** [JMH samples](https://github.com/openjdk/jmh/tree/master/jmh-samples/src/main/java/org/openjdk/jmh/samples) (read all of them),
    Shipilёv, [Nanotrusting the Nanotime](https://shipilev.net/blog/2014/nanotrusting-nanotime/).
  - **Done when** Benchmarks, broken controls and reports with error bars are reviewed.

## Phase 4 — JIT and GC (P3)

### T003 — Observe tiered compilation, inlining and megamorphic dispatch

- [ ] T003 [US3] Correlate performance changes with JIT decisions.
  - **Dependencies** T002, SPEC-002 T005.
  - **Traces** FR-003, INV-002, SC-002, SC-003.
  - **Reproduce** Benchmark task-kind dispatch (from SPEC-002 T005) with one,
    two, and four or more receiver types at one call site. Observe the step change.
  - **Understand** Explain interpreter, C1 and C2 tiers, inline caches
    (monomorphic, bimorphic, megamorphic), why inlining enables other
    optimizations, and how escape analysis can scalar-replace an allocation.
  - **Design** Choose flags: `-XX:+PrintCompilation`, `-XX:+UnlockDiagnosticVMOptions -XX:+PrintInlining`,
    and JFR `jdk.Compilation` events.
  - **Build** The dispatch benchmark and an escape-analysis benchmark (an
    allocation that disappears, then reappears when the object escapes).
  - **Prove** Annotated compilation logs, and `-prof gc` showing zero
    allocation per operation when scalar replacement applies.
  - **Evaluate** Decide whether the dispatch technique from SPEC-002 T005 matters
    at scheduler call rates. Usually it does not, so write down when it would.
  - **Read** [HotSpot glossary](https://openjdk.org/groups/hotspot/docs/HotSpotGlossary.html),
    Shipilёv, [The Black Magic of (Java) Method Dispatch](https://shipilev.net/blog/2015/black-magic-method-dispatch/).
  - **Done when** Annotated logs and benchmark results are reviewed.

### T004 — Compare garbage collectors on your own workload

- [ ] T004 [US3] Generate an allocation workload and compare collectors with logs and JFR.
  - **Dependencies** T001.
  - **Traces** FR-004, NFR-001, SC-003.
  - **Reproduce** Repeatedly build and discard SPEC-002 graphs while a
    "latency probe" thread measures how late it wakes up. Find the pauses with `-Xlog:gc*`.
  - **Understand** Explain generational collection, G1 regions and humongous
    objects, ZGC's concurrent relocation with load barriers, and Shenandoah. Explain
    why pause time, throughput and footprint trade off against each other.
  - **Design** Fix heap size and workload, then vary only the collector: G1,
    Parallel, ZGC, and Generational Shenandoah (JEP 521) if your JDK build includes it.
  - **Build** The workload, the probe, and a script to run each configuration.
  - **Prove** Pause histograms from the probe and the GC log, allocation rate, and total throughput.
  - **Evaluate** Choose a default collector for the scheduler (latency-sensitive)
    and for workers (throughput-sensitive), and state the revisit condition.
  - **Read** [HotSpot GC tuning guide (JDK 25)](https://docs.oracle.com/en/java/javase/25/gctuning/),
    [JEP 439 Generational ZGC](https://openjdk.org/jeps/439), [JEP 521 Generational Shenandoah](https://openjdk.org/jeps/521).
  - **Done when** The comparison table and recommendation are reviewed.

## Phase 5 — Contention and class loading (P4)

### T005 — Reproduce false sharing and lock contention

- [ ] T005 [US4] Diagnose cache-line and monitor contention with profilers.
  - **Dependencies** T002.
  - **Traces** FR-005, INV-002, SC-002, SC-004.
  - **Reproduce** Two threads each increment their own counter field in the same
    object. Compare with padded fields or `@jdk.internal.vm.annotation.Contended`
    (needs `-XX:-RestrictContended`). Then run your SPEC-001 queue with 8 producers and 8 consumers.
  - **Understand** Explain cache lines, MESI-style coherence traffic and why
    independent variables can interfere. Explain monitor inflation and what
    JFR's `jdk.JavaMonitorEnter` and `jdk.ThreadPark` events show.
  - **Design** Pick the profiling method: JFR with the profile settings, or async-profiler in `lock` and `cpu` modes.
  - **Build** The false-sharing benchmark and a contention profiling session.
  - **Prove** Benchmark numbers plus a flame graph or JFR view that shows where threads wait.
  - **Evaluate** Explain why `LongAdder` pads its cells, and whether your queue's single lock is a bottleneck at the scheduler's expected rate.
  - **Read** [async-profiler](https://github.com/async-profiler/async-profiler), the [Java performance toolkit](../../docs/learning/JAVA_PERFORMANCE_TOOLKIT.md).
  - **Done when** Profiles and explanations are reviewed.

### T006 — Load versioned code and leak a class loader

- [ ] T006 [US4] Load two versions of a class side by side and reproduce a metaspace leak.
  - **Dependencies** T001.
  - **Traces** FR-006, SC-004.
  - **Reproduce** Package two versions of a small task class in separate JARs.
    Load each in its own `URLClassLoader` and call both. Then load and discard a
    new loader in a loop while a `static` or `ThreadLocal` reference keeps one
    class reachable, and watch metaspace grow (`jcmd <pid> VM.metaspace`).
  - **Understand** Explain parent delegation, class identity (name plus defining
    loader), why a class loader is unloadable only when every class and instance
    it defined is unreachable, and the role of the thread context class loader.
  - **Design** State the rule that would let FlowEngine run two versions of task
    code (a "bundle" in Airflow terms) without leaks. SPEC-006 uses a process
    boundary instead, so record why.
  - **Build** The loader experiment and the leak reproduction.
  - **Prove** Show the leak fixed by removing the reference, with metaspace and class-unloading logs (`-Xlog:class+unload`).
  - **Evaluate** Compare in-JVM class loader isolation with process isolation for
    task code: startup cost, memory, failure containment and security.
  - **Read** [JLS §12.2 class loading](https://docs.oracle.com/javase/specs/jls/se25/html/jls-12.html#jls-12.2),
    [ClassLoader](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/lang/ClassLoader.html),
    and the Airflow [DAG bundles and versioning docs](https://airflow.apache.org/docs/apache-airflow/stable/administration-and-deployment/dag-bundles.html).
  - **Done when** The experiment, leak evidence and the comparison are reviewed.

## Dependencies & Execution Order

```text
T001 → T002 → T003
  │      └──→ T005
  ├──→ T004
  └──→ T006
```

| Success criterion | Tasks |
| --- | --- |
| SC-001 | T001 |
| SC-002 | T002, T003, T005 |
| SC-003 | T003, T004 |
| SC-004 | T005, T006 |

## Implementation Strategy

T001 and T002 are the foundation. Everything later in the curriculum that
claims a performance property must use the T002 methodology.

# Research — JVM Runtime Laboratory

**Feature** `SPEC-003` · **Prepared** 2026-12-05

## Decisions and alternatives

### Measurement before optimization

**Evidence** JMH exists because the JIT optimizes naive benchmarks away. The JMH samples document each pitfall. [JMH](https://github.com/openjdk/jmh).

**Implication for FlowEngine** Every later performance claim in the curriculum uses this methodology.

### Object layout

**Evidence** HotSpot objects have a header (mark word and class pointer) and alignment padding. JEP 519 makes compact object headers a product option in JDK 25. [JEP 519](https://openjdk.org/jeps/519), [JOL](https://github.com/openjdk/jol).

**Implication for FlowEngine** Predict and measure SPEC-002 footprint before SPEC-015 multiplies it.

### Collectors

**Evidence** JDK 25 ships G1 (default), Parallel, Serial, ZGC (generational only) and, in builds that include it, Generational Shenandoah (JEP 521, product). [GC tuning guide](https://docs.oracle.com/en/java/javase/25/gctuning/).

**Implication for FlowEngine** Choose collectors per process role with evidence.

## Questions to carry into the design review

- Which of your objects dominate heap, and why?
- Which benchmark result would you have believed without a broken-variant control?
- What would make the scheduler latency-sensitive enough to justify ZGC?

## Prior art

See the Prior art section of [spec.md](spec.md), the [Airflow research](../../docs/research/AIRFLOW_ARCHITECTURE.md) and [other systems](../../docs/research/OTHER_SYSTEMS.md).

# Research — Observability and Capacity Engineering

**Feature** `SPEC-017` · **Prepared** 2026-12-03

JFR profiles JVM behavior. JMH benchmarks narrowly scoped Java operations. JCStress explores relevant concurrency outcome classes. PostgreSQL query plans and independent end-to-end measurements answer different questions.

## Added 2026-12-05: capacity-engineering topics

- **Coordinated omission** Closed-loop generators wait for slow responses and stop sending, hiding the tail. Record intended start times (Gil Tene; [HdrHistogram](https://github.com/HdrHistogram/HdrHistogram)).
- **Queueing** Little's law (L = λW) and the 1/(1−ρ) growth of waiting time explain the latency knee; the Universal Scalability Law explains why adding schedulers can reduce throughput.
- **Tracing** OpenTelemetry with W3C Trace Context propagates across HTTP; context must be carried explicitly across the outbox, the triggerer and subprocess tasks ([OpenTelemetry Java](https://opentelemetry.io/docs/languages/java/)).
- **Partitioning** Declarative partitioning with partition pruning makes retention a `DETACH`/`DROP` instead of a large `DELETE` ([PostgreSQL partitioning](https://www.postgresql.org/docs/current/ddl-partitioning.html)).
- JMH and JCStress material below is background from the former SPEC-013; their exercises now live in SPEC-001 T012 and SPEC-003.

## Event boundaries and clock provenance

**Decision** Define timing boundaries in domain terms and export only bounded-dimensional metrics plus useful structured diagnostics.

**Rationale** Counts without an acceptance or rejection denominator, per-instance high-cardinality labels, and mixed clock epochs can all create misleading operational conclusions.

**Alternatives and trade-offs** Process elapsed timing describes a local interval. Authoritative timestamps can reconstruct phases across processes under declared assumptions. Distributed tracing adds context at cost and still requires careful observation.

**Decision retained by maintainer** Choose sampling and instrumentation representation, cardinality policy, evidence retention and latency-provenance approach. [Java 25 elapsed-time contract](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/lang/System.html#nanoTime()) · [Prometheus metric and label naming](https://prometheus.io/docs/practices/naming/).

## Choose tools by question

**Decision** Use JFR, JMH, JCStress and integration load tests for different questions and evidence scopes.

**Rationale** A microbenchmark isolates well-defined operations. It cannot demonstrate database behavior. A targeted stress outcome can challenge a memory model assumption but never proves absence of all faults.

**Alternatives and trade-offs** Simple repeatable integration tests can catch known interleavings and produce narrower workload results. Profiles can classify possible bottlenecks but do not alone establish causality.

**Decision retained by maintainer** Design workload comparisons with warmup, independent samples, repeated trials and an explanation of each tool's limits. [Java 25 JDK Flight Recorder API](https://docs.oracle.com/en/java/javase/25/docs/api/jdk.jfr/module-summary.html) · [Java 25 jcmd](https://docs.oracle.com/en/java/javase/25/docs/specs/man/jcmd.html) · [OpenJDK JCStress](https://github.com/openjdk/jcstress) · [OpenJDK JMH](https://github.com/openjdk/jmh).

## Database experiments and operational risk

**Decision** Compare representative plans and connection, lock, storage and workload pressure while applying correctness oracles.

**Rationale** A faster point query may reduce aggregate throughput through longer transaction locks or consume more I/O and write maintenance under realistic concurrent load.

**Alternatives and trade-offs** Indexing can accelerate reads at write and space cost. Batching can increase throughput and lock duration. More schedulers can improve capacity or increase pressure. Retention and partitioning merit evaluation after identifying actual cost growth.

**Decision retained by maintainer** Choose variants and fault placement. Define assumptions for recovery and guard test data when using execution-performing analysis. [PostgreSQL Using EXPLAIN](https://www.postgresql.org/docs/18/using-explain.html) · [PostgreSQL cumulative statistics](https://www.postgresql.org/docs/18/monitoring-stats.html) · [PostgreSQL routine vacuuming](https://www.postgresql.org/docs/18/routine-vacuuming.html).

## Reading exercise

Read one primary tool guide and the relevant quantitative concept in Java Performance or Designing Data-Intensive Applications. State what observation would falsify an explanation about lock contention, allocation pressure or queueing. The [project bibliography](../../docs/learning/README.md) provides further reading. Publisher-verified topics are sufficient when edition-specific numbering would add ambiguity.

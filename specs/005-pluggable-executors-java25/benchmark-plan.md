# Experiment design — SPEC-005

## Questions and work

| Comparison | Workload and control | Report |
| --- | --- | --- |
| Platform versus virtual | Same controlled file or loopback blocking-I/O workload, useful bytes or successful results verified, and equivalent downstream occupancy, accepted backlog and offered load. | Offered versus completed count, rejection, p50/p95/p99 latency, queue wait, execution latency, CPU, allocation, active resources and observed carrier behavior. |
| Platform versus ForkJoin-backed CPU | Same finite record checksum or settlement calculation, same useful work, same effective worker parallelism policy, separate warm-up and recorded decomposition granularity. | Throughput, latency, CPU saturation, allocation trends and effects of locality or decomposition. |
| Custom versus standard bounded coordination | Same workload and the common behavioral subset. Record differences in rejection, queue, interruption and cancellation before comparing. | Evidence that operations are comparable, correctness, occupancy and variability; describe excluded cases. |

## Reproducible run record

Record hardware, CPU allocation, memory/heap flags, OS, JDK/vendor, data dimensions and seed when applicable, setup, warm-up, process repetitions, order and sample counts, task size/distribution, offered load and rate, and all explicit resource bounds. Record an idle/baseline comparison and explain external noise. Measure queue time and service time separately. Include workload saturation rather than reporting only accepted operations. Report counts alongside percentiles and state whether a tail value is too poorly sampled to interpret. Keep diagnostics bounded and note instrumentation overhead.

Run conformance first, validate outputs in measured runs, then compare distributions with uncertainty. Use JFR for profile evidence and JMH for isolated operations when justified. A system workload driver measures end-to-end behavior; microbenchmark timings cannot establish system capacity. Raw data and recommendation are human-owned deliverables. [Java Flight Recorder APIs](https://docs.oracle.com/en/java/javase/25/docs/api/jdk.jfr/module-summary.html) · [OpenJDK JMH](https://openjdk.org/projects/code-tools/jmh/).

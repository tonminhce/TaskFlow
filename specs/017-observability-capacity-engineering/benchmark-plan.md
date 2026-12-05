# Benchmark Plan — Observability and Capacity Engineering

## Protocol

Predeclare the hypothesis, correctness oracle, workload goal and outcome denominators. Record commit, hardware and topology, JVM flags and build, PostgreSQL version and settings, database seed and state, thread/worker/pool counts, resource limits, and failure schedule. Warm up, capture raw runs after stabilization, repeat, and report variation and observed P50/P95/P99 with sample counts and rejection rates. Mark inferred/unknown values, track offered load independently, and account for the instrument overhead.

| Tier | Comparison | Oracle | Evidence |
| --- | --- | --- | --- |
| Local microbenchmark (revisit SPEC-003) | Re-run SPEC-003 benchmarks only where an end-to-end profile points at them | Equivalent delivery, capacity, outcomes, and logical readiness | JMH metadata, variations, configured warm-up and forks, and applicable predecessor evidence |
| Memory/concurrency (revisit SPEC-001 T012) | JCStress only for a newly identified publication question | Allowed and forbidden outcomes justified with the Java Memory Model | JCStress run details and limits |
| JVM profile | Platform vs virtual threads for CPU and blocking I/O | Equal task outcomes, admission and resource limits | JFR profiles, CPU, heap, GC, contention, and blocked durations |
| Durable scheduler | One versus multiple schedulers, batch and index variants, and admission policies under history pressure | Stable task claiming and sustained weighted reservation cap | Explain plans from disposable data, transaction duration, I/O, waits and peak JDBC connection use |
| Mixed long run | Historical reports, 10,000 maps, deferred waits, and 3 GiB transformation with faults | Authoritative recovery, attempt history and artifact content | End-to-end latencies, queue use, bloat/vacuum observations, utilization, and per-phase recovery |

## Decision rule

Reject a speed comparison with incompatible behavior or insufficient evidence. Accept a proposed optimization only if its agreed correctness and operational criteria hold under comparable load. Keep a baseline, uncertainty, scope and rollback record. These are experiment targets, not results.

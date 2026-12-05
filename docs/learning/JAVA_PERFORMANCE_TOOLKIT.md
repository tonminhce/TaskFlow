# Java performance toolkit on this machine

This guide records the local tools and a safe learning path for measuring Java
performance in TaskFlow. It is a preparation note; it does not activate a
feature, add benchmark code or mark repository tasks complete.

For compilers, debuggers, TypeScript/JSX/TSX setup and the full task-to-tool map,
see the [TaskFlow development toolkit](DEVELOPMENT_TOOLKIT.md).

## Repository stage

The persistent Spec Kit pointer is `specs/001-java-concurrency-primitives`.
Since the 2026-12-05 curriculum revision, measurement starts early: SPEC-001
labs T011–T013 use simple timing, thread dumps, JFR and JCStress, and
**SPEC-003 (JVM Runtime Laboratory)** introduces JMH, JOL, JIT and GC logs and
async-profiler on your own SPEC-001 and SPEC-002 code. SPEC-014 contains the
bounded 3 GiB artifact stream exercise. SPEC-017 is the capacity-engineering
capstone (SLOs, tracing, load models, chaos) and depends on SPEC-012 through
SPEC-016 for its full workloads.

The current app entry point is empty, and the repository has no CSV workload,
JMH module, or JCStress setup. The existing OpenIDEA `Main` run configuration is
useful for learning the IDE workflow, but cannot produce meaningful performance
data until you write a workload. The repo's instructions reserve application
design, implementations, and meaningful tests/benchmarks for the maintainer.

## Installed tools

| Tool | Available version / location | Use |
| --- | --- | --- |
| OpenJDK | 25.0.5.1, Homebrew `openjdk@25` | Compiler and runtime; `JAVA_HOME` is set in login zsh. |
| JFR / `jfr` / `jcmd` | Bundled with JDK 25 | Record JVM events, inspect recordings, and attach to a running JVM. |
| JDK Mission Control | 9.1.2, `~/Applications/JDK Mission Control.app` | GUI analysis of `.jfr` recordings. |
| async-profiler | 4.6; commands `asprof`, `jfrconv` | Sample CPU, allocation, native memory, lock and wall-clock activity; export flame graphs. |
| OpenIDEA | Project configured with JDK 25 and `java-analyzer` | Edit, run and debug the project. Eclipse JDTLS is disabled. |

Open a login zsh if a terminal does not find the Homebrew JDK commands:

```sh
zsh -lic 'java -version; jfr --version; jcmd -l; asprof --version'
```

## First profiling session

Use a workload you wrote and can reproduce. Start it from OpenIDEA or a
terminal, note its PID, and record the same run conditions each time. For a
60-second JFR recording from a running JVM:

```sh
jcmd <pid> JFR.start name=taskflow settings=profile duration=60s filename="$HOME/perf/taskflow/run.jfr"
```

Create the output directory first with `mkdir -p "$HOME/perf/taskflow"`.
Inspect the recording from Terminal:

```sh
jfr summary "$HOME/perf/taskflow/run.jfr"
jfr view hot-methods "$HOME/perf/taskflow/run.jfr"
```

Open the `.jfr` file in JDK Mission Control to explore event timelines,
allocation, garbage collection, thread states and hot methods. JFR data is
sampled/recorded evidence; a profile points to candidates and does not by itself
prove why a change is faster.

For a short async-profiler CPU or allocation flame graph:

```sh
asprof -d 30 -e cpu -f "$HOME/perf/taskflow/cpu.html" <pid>
asprof -d 30 -e alloc -f "$HOME/perf/taskflow/alloc.html" <pid>
```

Replace `<pid>` with the Java process ID. Compare the hot stacks with JFR and
the workload counters. CPU samples concentrated in parsing may justify
investigating that code; allocation and GC activity can point to object churn;
low CPU with long waits can indicate I/O or blocking. These are hypotheses to
check against repeated measurements.

## Make the measurement comparable

Before running, write down:

- Input bytes and logical record count; average, p95 and maximum record size.
- Charset, CSV quoting/escaping rules, columns used, transforms and output work.
- Whether the input is compressed, and whether the timing includes decompression,
  parsing, validation, transformation, and writing.
- Disk type, cold or warm cache, JVM version/flags/heap, machine model, memory,
  and concurrent activity.
- Repetitions and correctness oracle: expected record count and a digest or other
  independent output check.

Measure byte copying separately from CSV parsing plus validation, and measure
the complete pipeline separately again. Report records/second and bytes/second,
including rejected or failed records in the accounting. Keep the input and
correctness constraints identical when comparing variants. Use more than one
run and report the spread, not just the best result.

“One billion rows in five seconds” means 200 million logical records per
second. The raw input bandwidth alone is `200 million × average encoded bytes
per record`: 20 bytes/record implies 4 GB/s; 50 implies 10 GB/s; 100 implies
20 GB/s, before parsing, validation or output. CSV quoted fields may contain
newlines, so a newline count is not necessarily a record count. State whether
the target is a warm-cache parser experiment or end-to-end disk processing;
they are different claims. This target is a hypothesis, not a guarantee for
this MacBook Pro with 16 GB RAM.

## Learning sequence for TaskFlow

1. Learn the existing SPEC-001 task and its correctness contract first. Keep
   measurements tied to code you understand.
2. In SPEC-003, learn JMH, JOL and GC logs on your own code. When the prerequisites for SPEC-014 are complete, study its quickstart,
   failure scenarios and tasks. Its multi-gigabyte streaming exercise is a
   useful first place to reason about bounded memory and throughput.
3. On activation of SPEC-017, establish the workload, timing boundaries,
   correctness oracle and baseline before adding instrumentation.
4. Use JFR/async-profiler to form a specific hypothesis. Change one factor,
   repeat the same workload, and compare both correctness and resource use.
5. Add JMH/JCStress only within an explicitly activated and reviewed task.
   They are not installed as global command-line tools and are not wired into
   this repo's Maven build today. JMH answers isolated JVM microbenchmark
   questions; it does not replace end-to-end workload measurement. JCStress is
   for focused concurrency/memory-model outcomes, not general throughput tests.

## Official references

- [JDK 25 JFR API](https://docs.oracle.com/en/java/javase/25/docs/api/jdk.jfr/module-summary.html)
- [JDK 25 `jcmd`](https://docs.oracle.com/en/java/javase/25/docs/specs/man/jcmd.html)
- [JDK 25 `jfr`](https://docs.oracle.com/en/java/javase/25/docs/specs/man/jfr.html)
- [JDK Mission Control](https://docs.oracle.com/en/java/java-components/jdk-mission-control/)
- [async-profiler](https://github.com/async-profiler/async-profiler)
- [OpenJDK JMH](https://github.com/openjdk/jmh)
- [OpenJDK JCStress](https://github.com/openjdk/jcstress)

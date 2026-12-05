# TaskFlow development toolkit

This note describes the machine-wide tool setup, the OpenIDEA configuration,
and which repository tasks call for additional services. The setup supports you
writing the implementation; it does not activate a feature or generate
application code or tests.

## Current TaskFlow stage

The persistent feature pointer is `specs/001-java-concurrency-primitives`.
There is no `.specify/feature.json`; `docs/PREPARATION_STATUS.md` marks SPEC-001
active. Since the 2026-12-05 curriculum revision it lists 127 manual tasks
across SPEC-001–018 (one complete). The task index
and task documents were reviewed as a dependency chain. Tasks stay unchecked
until you implement, gather their evidence, and approve completion.

## Work items outside the SPEC task lists

The SPEC task index is only one layer of work in this repository. These other
items are documented or prepared separately and should be handled in their own
context:

| Where | What it represents | How to use it |
| --- | --- | --- |
| `README.md` | Three everyday Maven run commands: Main, Verify and Test Concurrency. | Matching OpenIDEA profiles are saved in `.openidea/run.toml`. Use Main for the app, Verify for the full Maven lifecycle, and Test Concurrency for that module plus prerequisites. |
| `docs/reviews/SPEC-001-notes.md` | Follow-up review observations for T001/T002, including unresolved behavior and test/design questions. | Resolve these while working on the related tasks. They are review notes, not separate implementation tasks or completed checkboxes. |
| Three test-side `Main.java` files under `flow-concurrency`, `flow-core` and `flow-domain` | `TODO` comments invite small learning experiments. | Treat them as optional practice prompts. They do not define application behavior or replace SPEC acceptance criteria. |
| `START_HERE.md`, `LOCAL_DATABASE.md`, `docs/ROADMAP.md`, `docs/LEARNING_MATRIX.md`, `docs/SPEC_KIT_GUIDE.md`, ADR and review guides | Onboarding, feature ordering, local service operation and project process. | Follow the relevant guide when reaching that stage. PostgreSQL setup is documented; keep it stopped until a persistence feature needs it. |
| `.specify/` and `.agents/skills/` | Spec Kit templates, scripts and repository-specific guidance. | Use the repo's Spec Kit analysis workflow for planning/review. Do not run its automated implementation workflow; implementation belongs to you. |
| `.github/` | No CI workflow is currently present. | This is a gap to decide on later, not an existing task or a setup prerequisite. |

Task checklists describe scoped deliverables, review notes capture questions and
findings, and TODOs are practice prompts. This preparation does not change their
status or implement them.

| Feature range | Task focus | Tooling / service implication |
| --- | --- | --- |
| SPEC-001 | Bounded queue, worker pool, cancellation, shutdown, plus JMM, deadlock and JDK-source labs | JDK 25, Maven Wrapper, JUnit, `jcmd`, JFR. JCStress for T012 (added on request). |
| SPEC-002 | Immutable definitions, DAG validation, scheduler read model, task kinds | Java 25 only. |
| SPEC-003 | JVM runtime laboratory: JOL, JMH, JIT and GC logs, contention, class loading | New `flow-bench` module with JMH and JOL. async-profiler and JMC are already installed. |
| SPEC-004–006 | Local engine with deterministic simulation, lifecycle state machine, virtual threads, ForkJoin, subprocess supervision | Java 25. Keep the Structured Concurrency preview lab isolated. |
| SPEC-007 | Write-ahead journal laboratory | JDK only (`flow-journal`). |
| SPEC-008–009 | PostgreSQL runtime, MVCC labs, multi-scheduler coordination | PostgreSQL via the existing Compose service, JDBC, HikariCP, Flyway, Testcontainers. Docker needed. |
| SPEC-010 | Spring Boot control plane | Spring Boot (verify Java 25 support), Testcontainers. |
| SPEC-011–012 | Remote workers, fencing, fault injection, ledger service, outbox | Toxiproxy (or your own TCP proxy), a second database or schema for the ledger. |
| SPEC-013–016 | Timetables, task data and artifacts, mapping, deferral | PostgreSQL, Java NIO, shared filesystem (3 GiB artifact exercise). |
| SPEC-017 | SLOs, tracing, load generation, partitioning, chaos | OpenTelemetry, optional local collector and Prometheus via Compose, HdrHistogram. |
| SPEC-018 | Optional partitioning, Kafka or Redis evaluation | Evaluation first. Adoption needs an approved ADR. Kafka and Redis are not installed. |

PostgreSQL, JDBC pools, Spring, Flyway, JMH, JOL, JCStress, OpenTelemetry, Kafka and Redis are
feature-scoped dependencies. The repository constitution says to add them only
when an activated feature requires them. The existing Compose file pins
PostgreSQL 18.7; Docker Desktop is installed but the daemon is currently stopped.

## Installed language and debug tools

| Language | Compiler / runtime | Editor support | Debugger |
| --- | --- | --- | --- |
| Java | OpenJDK/JDK 25.0.5.1 (`javac`, `jdb`), Maven Wrapper 3.10.2 | `java-analyzer` 0.3.7 explicitly selected; Eclipse JDTLS disabled. Project targets Java 25. | Microsoft `java-debug` 0.60.0 installed in OpenIDEA. The `FlowEngine - Main` run configuration uses `java-debug`. |
| Rust | `rustc`/Cargo 1.100.1; rustfmt and Clippy components installed | rust-analyzer 1.100.1 | LLDB plus CodeLLDB 1.12.3 on PATH. |
| JavaScript | Node.js 24.19.0, npm 11.17.0 | OpenIDEA JS language support and ESLint Language Server 4.10.0 | Microsoft `vscode-js-debug` adapter is on PATH and recognized by OpenIDEA. |
| TypeScript, JSX and TSX | TypeScript compiler `tsc` 7.0.2 | typescript-language-server 6.1.0 selected for JS, JSX, TS and TSX; Prettier 3.10.2 installed. | Uses the JavaScript debugger with source maps. |

OpenIDEA's preferences were saved. Java uses the requested analyzer, Rust uses
rust-analyzer/CodeLLDB, and the single TypeScript language-server selection
covers `.js`, `.jsx`, `.ts` and `.tsx`. ESLint is enabled. Biome, oxlint,
Angular language service and Tailwind language service are off to avoid running
multiple optional toolchains before the project needs them.

## Using the debuggers

1. Open a source file and click the gutter beside a line to place a breakpoint.
2. Choose **Debug** for the run configuration. For TaskFlow Java, use
   **FlowEngine - Main**. The Debug tool window shows frames, variables,
   watches and the console.
3. Resume and step with the debugger toolbar. Inspect the call stack and local
   values at the point where the program pauses.
4. In a future Rust Cargo project, use its Cargo run configuration with
   CodeLLDB. Build with debug information (Cargo's normal `dev` profile does
   this). `rust-gdb` is present as a Rust wrapper, but GDB itself is not
   installed; use LLDB/CodeLLDB here.
5. In a future Node or browser project, debug its selected entry point or
   package run configuration with JavaScript Debugger. For TypeScript/TSX,
   enable source maps in that project's compiler/bundler settings so breakpoints
   map to the `.ts`/`.tsx` source.

The project run profiles are:

| Profile | Command |
| --- | --- |
| FlowEngine - Main | Runs `io.flowengine.app.Main` with the Java debugger available. |
| FlowEngine - Verify | `./mvnw verify` from the repository root. |
| FlowEngine - Test Concurrency | `./mvnw -pl flow-concurrency -am test` from the repository root. |

There are no Rust, Node or React sources in this Java repository, so OpenIDEA
cannot create meaningful run configurations for those languages yet. React,
React DOM, their type packages, Vite/another bundler, and package-level ESLint
configuration should be chosen as project dependencies only if a future feature
adds a frontend. `tsc` is the compiler; Node runs JavaScript. JSX/TSX syntax
support does not itself supply React or a browser runtime.

For Java profiling workflows, see [Java performance toolkit](JAVA_PERFORMANCE_TOOLKIT.md).

## Verified local checks

The following version/path checks completed without running the repository test
suite: OpenJDK 25.0.5.1, Maven Wrapper's Maven 3.10.2, Rust/Cargo/rust-analyzer
1.100.1, Node 24.19.0, npm 11.17.0, TypeScript 7.0.2 and LLDB. OpenIDEA
reported Java Debugger 0.60.0 and ESLint Language Server 4.10.0 installed,
Prettier 3.10.2 installed, TypeScript Language Server 6.1.0 selected,
JavaScript Debugger on PATH, and Rust CodeLLDB on PATH. No application code or
meaningful tests were changed or run.

## Primary references

- [OpenIDEA](https://github.com/l0ng-ai/openidea)
- [Microsoft vscode-js-debug](https://github.com/microsoft/vscode-js-debug)
- [Java 25 tools](https://docs.oracle.com/en/java/javase/25/docs/specs/man/index.html)
- [Rust rust-analyzer](https://rust-analyzer.github.io/)
- [Rust debugging with LLDB](https://doc.rust-lang.org/rustc/debugger.html)

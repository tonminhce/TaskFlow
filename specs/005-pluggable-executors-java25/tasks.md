# Tasks — Pluggable Executors and Java 25 Concurrency

**Feature** `SPEC-005`

**Input** [Requirements](spec.md), [plan](plan.md), [research](research.md), and [quickstart](quickstart.md). Task IDs are feature-local. Choose production and test filenames as part of the exercise.

## Phase 1 — Setup and foundations

Verify Java 25 and confirm the plan's prerequisites against the actual preceding implementation. Read the associated requirements before designing a concrete API.

## Phase 2 — User Story 1 (P1)

Run a common conformance workload with each mandatory adapter and compare scheduler-visible outcomes.

### T001 — Extract the portable execution boundary

- [ ] T001 [US1] Extract the portable execution boundary (`flow-core/src/main/java/io/flowengine/core/`).
  - **Dependencies** SPEC-004.
  - **Context and reason** The local scheduler must get the same ownership and outcome facts regardless of how work runs.
  - **Learning objectives** Use Dependency Inversion, Adapter and interface segregation when behavior actually varies.
  - **Constraints and invariants** FR-001, FR-005, INV-001 and INV-003. Preserve the [executor contract](contracts/executor.md) and earlier run/task authority.
  - **Expected behavior and acceptance** Demonstrate a scheduler integration seam under one existing strategy with accountable accept/refuse, identity, result and exit observations.
  - **Required test and failure scenarios** Exercise temporary readiness refusal, permanent startup refusal, early result, duplicate and late report, and adapter shutdown while a body is still alive.
  - **Design questions** Which operations need stable behavioral meaning? Which execution context should remain private to the adapter?
  - **Primary reading** [ExecutorService](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/concurrent/ExecutorService.html).
  - **Review focus** Evaluate whether the chosen port reduces coupling to a real behavior variation and avoids leaking implementation details.
  - **Definition of Done** Provide conformance expectations, show compatibility with prior scheduler behavior, and obtain review.

### T002 — Adopt standard platform execution with explicit limits

- [ ] T002 [US1] Adopt standard platform execution with explicit limits (`flow-core/src/main/java/io/flowengine/core/`).
  - **Dependencies** T001.
  - **Context and reason** The educational pool taught coordination. The production-oriented baseline needs a supported JDK executor without accidentally introducing unbounded admission.
  - **Learning objectives** Compare standard versus educational execution, bounded queue policy, reusable platform threads and shutdown obligations.
  - **Constraints and invariants** FR-002, FR-006, INV-001 and INV-002.
  - **Expected behavior and acceptance** Use a locally owned standard platform strategy with visible capacity, bound and refusal behavior. Record the common comparison subset with SPEC-001.
  - **Required test and failure scenarios** Exercise full admission/backlog, immediate refusal, an exception and subsequent worker reuse, delayed physical exit, and close/reject/drain. Compare original educational behavior at the same boundaries.
  - **Design questions** Which differences are adapter policy rather than executor properties? What outcome if the JDK queue refuses a valid scheduling candidate?
  - **Primary reading** [ThreadPoolExecutor](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/concurrent/ThreadPoolExecutor.html).
  - **Review focus** Check the actual queue and worker limits, separation from educational implementation, and the handling of prestart rejection.
  - **Definition of Done** Show conformance and explain what behavior the JDK facility provides versus what the adapter is accountable for.

## Phase 3 — User Story 2 (P2)

Use controlled fake I/O and competing work to test task and downstream bounds independently.

### T003 — Use virtual threads with explicit downstream admission

- [ ] T003 [US2] Use virtual threads with explicit downstream admission (`flow-core/src/main/java/io/flowengine/core/`).
  - **Dependencies** T002.
  - **Context and reason** Cheap blocking can hide overload at databases, file descriptors, and downstream HTTP services even if few carriers are busy.
  - **Learning objectives** Study virtual threads and carrier behavior, backpressure, explicitly owned quotas, and local saturation evidence.
  - **Constraints and invariants** FR-003, FR-006, INV-002. Use virtual thread per task, with separately enforced bounds.
  - **Expected behavior and acceptance** Expose workload saturation and temporary refusal without exceeding configured admission or resource budgets. Keep cancellation and actual body exit separate.
  - **Required test and failure scenarios** Hold an I/O stub at full quota while increasing simultaneous submitters. Exercise cancellation while waiting for or holding a resource, redundant release evidence and repeat recovery.
  - **Design questions** Which resources continue to be occupied while a virtual thread is parked? Can limiting one resource cause head-of-line blocking for another?
  - **Primary reading** [JEP 444](https://openjdk.org/jeps/444), [JEP 491](https://openjdk.org/jeps/491) and [Semaphore](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/concurrent/Semaphore.html).
  - **Review focus** Check resource ownership and leakage, and distinguish modern monitor behavior from residual pinning.
  - **Definition of Done** Supply conformance and controlled quota evidence before measurement.

### T004 — Compare CPU-focused ForkJoin execution

- [ ] T004 [US2] Compare CPU-focused ForkJoin execution (`flow-core/src/main/java/io/flowengine/core/`).
  - **Dependencies** T002.
  - **Context and reason** The settlement workload needs bounded CPU parallelism and a decomposition trade-off distinct from I/O waiting.
  - **Learning objectives** Study work stealing, task granularity, locality, oversubscription and owned execution resources.
  - **Constraints and invariants** FR-004, FR-006, INV-001 and INV-002.
  - **Expected behavior and acceptance** Run the CPU workload with a configured bound and account for accepted work and exit using the same attempt contract.
  - **Required test and failure scenarios** Compare many small items and a few large items; scoping to the owned executor avoids interference from unrelated common-pool tasks. Inject failed and cancelled CPU tasks and observe accounting.
  - **Design questions** When does decomposition overhead overwhelm useful parallelism? What if a CPU workload starts blocking?
  - **Primary reading** [ForkJoinPool](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/concurrent/ForkJoinPool.html).
  - **Review focus** Check claimed parallelism versus total admitted work, resource scope and isolation.
  - **Definition of Done** Show common conformance and record which workload the adapter is meant for.

### T005 — Verify scoped context and shared adapter conformance

- [ ] T005 [US2] Verify scoped context and shared adapter conformance (`flow-core/src/main/java/io/flowengine/core/`).
  - **Dependencies** T003, T004.
  - **Context and reason** Reusable threads and async callbacks can leak context or interrupts across task boundaries, producing misleading diagnosis and unsafe cancellation.
  - **Learning objectives** Practice explicit context and ScopedValue, safe publication, portability and cancellation ownership.
  - **Constraints and invariants** FR-001, FR-005, NFR-001, INV-001 and INV-003.
  - **Expected behavior and acceptance** Prove that each mandatory adapter reports the same accepted identity and semantics across lifecycle races and protects the next unrelated task from stale context.
  - **Required test and failure scenarios** Compare explicit context and a legitimate ScopedValue experiment. Exercise two overlapping runs, reused workers, callback before submit result, interrupted body followed by unrelated work, and observer cancellation.
  - **Design questions** Can scope move across the selected executor boundary? Which context observation is allowed after the invocation completes?
  - **Primary reading** [JEP 506](https://openjdk.org/jeps/506), [JLS §17](https://docs.oracle.com/javase/specs/jls/se25/html/jls-17.html), and [CompletableFuture](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/concurrent/CompletableFuture.html).
  - **Review focus** Check cleanup, equivalent observations and tests establishing both sides of each interleaving.
  - **Definition of Done** Run common conformance under all strategies and record pass/failure evidence before profiling.

## Phase 4 — User Story 3 (P3)

Use the same defined scenarios and compare platform and virtual I/O, CPU parallelism and standard/custom concurrency under equal contracts.

### T006 — Measure workloads under equivalent correctness constraints

- [ ] T006 [US3] Measure workloads under equivalent correctness constraints (`flow-core/src/main/java/io/flowengine/core/`).
  - **Dependencies** T005.
  - **Context and reason** Compiler warm-up, different acceptance policies or mismatched downstream limits can dominate apparent executor performance.
  - **Learning objectives** Practice experiment design, latency quantiles, profile interpretation, and controlled selection under uncertainty.
  - **Constraints and invariants** FR-007, NFR-002, INV-004 and SC-003. Apply the [benchmark plan](benchmark-plan.md).
  - **Expected behavior and acceptance** Compare platform versus virtual I/O, CPU versus platform, and custom versus standard coordination using equivalent work and intentional control of capacity and offered load.
  - **Required test and failure scenarios** Before timing, prove work identity/output equivalence. Exercise unsaturated and saturated runs, repeated samples, failed tasks and measurement overhead. Check all run participants exit cleanly.
  - **Design questions** What metric would change the decision? How much variability, workload drift or saturation bias can the argument tolerate?
  - **Primary reading** [OpenJDK JMH](https://openjdk.org/projects/code-tools/jmh/) and [JFR APIs](https://docs.oracle.com/en/java/javase/25/docs/api/jdk.jfr/module-summary.html).
  - **Review focus** Check throughput denominator, p95/p99 sample counts, queue/execute timing separation and whether the recommendation matches the measured operating region.
  - **Definition of Done** Produce a reproducibility record, observations and a justified default strategy recommendation. Run `clean verify`.

### T007 — Optional — Explore subprocess supervision

- [ ] T007 [US3] Optional — Explore subprocess supervision (`flow-core/src/main/java/io/flowengine/core/`).
  - **Dependencies** T005.
  - **Context and reason** A bounded child process can increase control over some workloads but brings durable failure windows and finite I/O buffers.
  - **Learning objectives** Study ProcessBuilder, ProcessHandle, IPC streams, exit status and resource ownership.
  - **Constraints and invariants** Optional experiment. Keep production contract, dependencies and security assumptions unchanged. Preserve INV-001 and INV-002 inside the exercise.
  - **Expected behavior and acceptance** Describe a bounded child workload and distinguish spawn failure, normal exit, status failure, cooperative stop and missing exit evidence.
  - **Required test and failure scenarios** Explore large output, blocked streams, early child exit, timeout and a child or descendant that ignores graceful termination.
  - **Design questions** What owns stdin/stdout/stderr and descendant lifecycle? What parts depend on the operating system?
  - **Primary reading** [Process](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/lang/Process.html) and [ProcessHandle](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/lang/ProcessHandle.html).
  - **Review focus** Check log and stream cleanup, exit versus requested stop, and isolation claims.
  - **Definition of Done** Record controlled evidence and limitations in a separate exercise after the maintainer chooses to attempt it.

### T008 — Optional — Explore preview composition and advanced coordination

- [ ] T008 [US3] Optional — Explore preview composition and advanced coordination (`flow-core/src/main/java/io/flowengine/core/`).
  - **Dependencies** T005.
  - **Context and reason** Local task structure and contentions are distinct learning targets. Motivated experiments can show where each abstraction is useful.
  - **Learning objectives** Compare Structured Concurrency to explicit local task lifetimes and explore Phaser, StampedLock or VarHandle semantics in an isolated case.
  - **Constraints and invariants** Optional experiment. NFR-001 prohibits preview in the production reactor. Preserve bounded cases and record memory-ordering assumptions.
  - **Expected behavior and acceptance** Demonstrate a chosen isolated fan-out or low-level coordination case and explain which results are JDK contracts versus laboratory observations.
  - **Required test and failure scenarios** Use controlled failure, cancellation or competing update, and observe scope exit or progress. For memory ordering, explain what the test cannot prove even when repeated.
  - **Design questions** Does the selected abstraction preserve the required ownership and visibility while justifying complexity? Which preview compatibility risk is acceptable in a disposable exercise?
  - **Primary reading** [JEP 505](https://openjdk.org/jeps/505) · [StampedLock](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/concurrent/locks/StampedLock.html) · [VarHandle](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/lang/invoke/VarHandle.html) · [Phaser](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/concurrent/Phaser.html).
  - **Review focus** Verify standalone preview invocation and production source isolation, plus reasoning limits of race experiments.
  - **Definition of Done** Capture an experimental note on the trade-off. Mandatory adapter acceptance is independent of this task.

## Dependencies & Execution Order

Follow the explicitly listed task prerequisites. Runtime tests depend on the relevant ownership, policy and lifetime contracts. Keep each review scoped to a task and its observed evidence.

| Success criterion | Task evidence |
| --- | --- |
| SC-001 | T001–T005 enforce one portable contract and report conformance on platform, virtual and CPU strategies. |
| SC-002 | T002–T005 exercise independent admission and downstream limits, cleanup and execution context under failure or cancellation. |
| SC-003 | T006 reports workload-controlled evidence, assumptions and a measured selection rationale. |

## Implementation Strategy

Deliver the first user story as a narrow local slice, then expand to later stories. Build only the selected task. The maintainer writes the code and tests, requests review, and approves completed task status.

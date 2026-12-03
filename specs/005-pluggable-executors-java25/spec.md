# Feature Specification — Pluggable Executors and Java 25 Concurrency

**Feature** `SPEC-005` · `005-pluggable-executors-java25`

**Prepared** 2026-12-03

**Status** Initial backlog prepared for manual implementation after prerequisite review

**Input** [Roadmap SPEC-005](../../docs/ROADMAP.md#spec-005--pluggable-executors-and-java-25-concurrency)

## Problem and learning objectives

A file-processing workflow spends most time waiting for I/O, while a settlement workload saturates cores computing checksums or reconciling totals. The scheduler needs the same correctness contract regardless of executor mode. Each workload still competes for finite CPU, memory and downstream resources.

Study bounded platform pools, virtual thread-per-task execution, CPU work stealing, context propagation, explicit admission, lifecycle concurrency, resource isolation and comparative measurement.

## Scope

Conformance-tested platform pool, virtual thread-per-task and CPU-bound ForkJoin-backed strategies behind a behavioral port. Use a small isolated JDK comparison laboratory, bounded resources, stable Java 25, and common correctness constraints. [SPEC-004](../004-task-lifecycle-failure-handling/spec.md) provides lifecycle semantics.

### Non-goals

Persistent transports, workflow orchestration via `CompletableFuture` chains, treating subprocesses as a security sandbox, enforceable fairness across arbitrary workloads, and a claim that measurements generalize beyond the environment. Process execution and preview Structured Concurrency are optional laboratories.

## User Scenarios & Testing

### User Story 1 — Change executor strategy without changing scheduler policy (P1)

An operator selects the appropriate execution environment for a report or checksum workflow from the same scheduler.

**Independent test** Run a common conformance workload with each mandatory adapter and compare scheduler-visible outcomes.

1. Install the platform, virtual and CPU strategies independently. A valid accepted attempt has the same scheduler-visible ownership and outcome contract across them.
2. Saturation, startup refusal, early or duplicate result and attempted cancellation obey the same invariants in each run. A selected executor's shutdown does not close an unrelated strategy.

### User Story 2 — Control actual scarce resources under concurrency (P2)

A virtual task waiting on a service uses little carrier time but still risks exhausting remote sockets, memory or worker admission capacity.

**Independent test** Use controlled fake I/O and competing work to test task and downstream bounds independently.

1. Increasing thread concurrency cannot exceed configured resource limits. A temporarily denied resource admission is observable and produces a contract-compatible outcome.
2. Workers and tasks do not inherit stale identity or interrupt state. Retained work is bounded and each claimed resource is released once.

### User Story 3 — Choose strategy with defensible evidence (P3)

A maintainer needs evidence for default executor selection and to know when the educational implementation is worth comparing.

**Independent test** Use the same defined scenarios and compare platform and virtual I/O, CPU parallelism and standard/custom concurrency under equal contracts.

1. Results report workload generator, resource limits, environment, latency distribution and failure outcomes before any throughput claim.
2. Preview experiments stay separately executable. Abnormal exit, saturation or unavailable capabilities are reported distinctly from strategy comparisons.

### Edge cases

- A platform executor, virtual thread executor or ForkJoin-backed adapter can accept and finish before the submitter returns. A rejected attempt must have no task body execution.
- Temporary executor backpressure, logical workflow eligibility, task/work queue capacity, rate caps, and downstream resource bounds are distinct. This feature exercises throughput and occupancy separately; global ownership and pool accounting arrive in SPEC-007.
- A task ignoring interruption may still occupy capacity after a cancellation or timeout outcome. Runtime drain requires confirmed body exit.
- JEP 491 removes ordinary monitor-based pinning as a general concern in Java 25. Native/foreign frames can still hold carriers. A virtual thread is not a unit of CPU parallelism or database capacity.
- One workload cannot supply conformance evidence for a different workload. Separate queue latency, service latency, and total time.

## Requirements

### Functional requirements

- **FR-001** The scheduler MUST use one observable submission and result contract for all mandatory adapters, including explicit accepted, saturated, closed and pre-start permanent-failure outcomes, one attributable terminal report per accepted attempt, and independent body exit observation.
- **FR-002** The platform strategy MUST bound accepted in-process work and expose closure and wait behavior consistent with SPEC-004. An educational SPEC-001 comparison MUST distinguish any incompatible default behavior before using shared figures.
- **FR-003** The virtual strategy MUST use virtual threads per task and separately enforce documented work and downstream resource limits. Reduced waiting cost MUST NOT alter cancellation, timeout or release semantics.
- **FR-004** The CPU strategy MUST permit configured parallelism and show bounded retained work under a CPU-bound fixture. Benchmarking MUST distinguish CPU work from blocking I/O and identify the effect of decomposition granularity.
- **FR-005** Each adapter MUST preserve run and attempt identity through lifecycle observations, declare the ownership and scope of execution context and cleanup, and prevent cross-task leakage. The scheduler MUST remain free of adapter-specific task body or resource accounting behavior that belongs within the adapter.
- **FR-006** Represent each in-scope resource limit by documented ownership and occupancy. Saturation and release MUST be observable. A refusal or repeated completion MUST NOT overcommit resources, retain accidental reservations, or invent a terminal task outcome.
- **FR-007** With mandatory adapters passing identical correctness cases, the maintainer MUST compare platform versus virtual I/O, CPU strategy versus a platform baseline, and custom versus standard bounded execution under the defined workload and constraints. Report limitations and measurement uncertainty.

### Nonfunctional requirements

- **NFR-001** Build core and domain with Java 25 stable APIs only. If attempted, the Structured Concurrency laboratory MUST run outside the production reactor with preview explicitly isolated.
- **NFR-002** Comparative evidence MUST document machine, OS, JDK, workload, offered load, configured quotas, sample counts and variability. Collect correctness evidence before timing. Human-authored tests MUST use finite waits and account for resource exit.

### Key entities and invariants

The [execution port](contracts/executor.md) distinguishes execution intent, acceptance, resource reservation, Execution Attempt, terminal outcome, observed body exit and execution context.

| ID | Property | Validation evidence |
| --- | --- | --- |
| INV-001 | A submission accepted by one adapter has at most one body start and one accepted outcome, independent of callback order. | Run the same conformance cases for all adapters, including early result and duplicate observation. |
| INV-002 | Outstanding admitted work and every separately configured resource stay bounded and release once at their documented boundary. | Hold useful work and permits through saturation and non-cooperative interruption, then verify recovery. |
| INV-003 | No executor details arbitrarily mutate Task Instance or Workflow Run state. Each observation identifies its accepted attempt. | Swap strategies in a controlled two-run workload and audit decision authority and observation identity. |
| INV-004 | Workload equivalence includes comparable useful work and the same correctness/resource constraints. | Review the benchmark manifest and compare the output ledger and quota behavior across measured cases. |

## Success Criteria

- **SC-001** Pass adapter conformance across platform, virtual and CPU execution, proving identical lifecycle and refusal semantics under controlled races.
- **SC-002** Demonstrate real independent bounds, resource cleanup, and controlled context across queued, running and cancelled work.
- **SC-003** Publish a reproducible comparison and evidence-based operating recommendation with an explicit scope and confidence limitations.

## Assumptions and clarifications

- One active strategy per local runtime is sufficient for this feature. Swapping at a defined construction or startup boundary proves scheduler independence without inventing hot reload.
- The actual JDK configuration, executor API signatures, preview support structure and benchmark tools remain maintainer decisions. [Benchmark plan](benchmark-plan.md) defines evidence requirements.
- Optional process supervision and preview/concurrency experiments have no dependency on their successful implementation for mandatory acceptance.

## Definition of Done

Validate common contract behavior for all mandatory adapters, compare workloads under equivalent constraints, record the chosen local default and trade-offs, run the module and reactor checks and obtain maintainer review.

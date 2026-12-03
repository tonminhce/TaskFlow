# FlowEngine master task index

**90 unchecked tasks** across 14 specifications, including 7 optional exercises.

Open the linked task for context, expected behavior, constraints, invariant,
human-authored tests and review evidence. Prerequisites are the incoming
edges of each local task graph. Unqualified task IDs refer to the same feature.
Feature handoffs are in the [dependency graph](SPEC_DEPENDENCIES.md).

## SPEC-001 — Java Concurrency Primitives

[Specification](../specs/001-java-concurrency-primitives/spec.md) · [Plan](../specs/001-java-concurrency-primitives/plan.md) · [Quickstart](../specs/001-java-concurrency-primitives/quickstart.md)

| Task | Prerequisites | Learning objectives |
| --- | --- | --- |
| [T001 — Establish the bounded FIFO contract](../specs/001-java-concurrency-primitives/tasks.md#t001--establish-the-bounded-fifo-contract) | Bootstrap. | Choose the minimal typed queue API and establish item accounting and capacity boundaries. |
| [T002 — Coordinate producers and consumers](../specs/001-java-concurrency-primitives/tasks.md#t002--coordinate-producers-and-consumers) | T001. | Coordinate producers and consumers with state-dependent blocking and atomic transfers. |
| [T003 — Preserve queue interruption and visibility](../specs/001-java-concurrency-primitives/tasks.md#t003--preserve-queue-interruption-and-visibility) | T002. | Identify the happens-before edge and handle an interrupt that races with a transfer. |
| [T004 — Establish worker ownership and reuse](../specs/001-java-concurrency-primitives/tasks.md#t004--establish-worker-ownership-and-reuse) | T003. | Define how work belongs to the pool and when its resource lifetimes begin and end. |
| [T005 — Enforce bounded admission](../specs/001-java-concurrency-primitives/tasks.md#t005--enforce-bounded-admission) | T004. | Make caller-visible backpressure predictable under load. |
| [T006 — Publish results and task failures](../specs/001-java-concurrency-primitives/tasks.md#t006--publish-results-and-task-failures) | T005. | Design ownership and publication of a result across threads. |
| [T007 — Cancel work before execution](../specs/001-java-concurrency-primitives/tasks.md#t007--cancel-work-before-execution) | T006. | Reconcile pending task ownership, result outcomes, and backlog capacity. |
| [T008 — Contain running cancellation and interrupts](../specs/001-java-concurrency-primitives/tasks.md#t008--contain-running-cancellation-and-interrupts) | T007. | Separate task result lifetime from execution lifetime and reason about interrupt ownership. |
| [T009 — Finish graceful closure and bounded termination observation](../specs/001-java-concurrency-primitives/tasks.md#t009--finish-graceful-closure-and-bounded-termination-observation) | T008. | Make admission closure, drain, and stable termination observable under races. |
| [T010 — Review integrated safety and progress evidence](../specs/001-java-concurrency-primitives/tasks.md#t010--review-integrated-safety-and-progress-evidence) | T003, T006, T008, T009. | Validate the feature across boundaries and communicate which concurrency claims are established by reasoning and which are exercised by tests. |

## SPEC-002 — Workflow Definition and DAG Model

[Specification](../specs/002-workflow-definition-dag-model/spec.md) · [Plan](../specs/002-workflow-definition-dag-model/plan.md) · [Quickstart](../specs/002-workflow-definition-dag-model/quickstart.md)

| Task | Prerequisites | Learning objectives |
| --- | --- | --- |
| [T001 — Define identity and freeze a minimal definition](../specs/002-workflow-definition-dag-model/tasks.md#t001--define-identity-and-freeze-a-minimal-definition) | Java 25 bootstrap. SPEC-001 is a learning-order prerequisite only. | Model logical identity, value comparison, nested immutability and version boundaries. |
| [T002 — Reject invalid declarations and edges](../specs/002-workflow-definition-dag-model/tasks.md#t002--reject-invalid-declarations-and-edges) | T001. | Define validation boundaries, collect useful diagnostics, and distinguish repeated declarations from distinct entities. |
| [T003 — Validate acyclicity and inspect stable topology](../specs/002-workflow-definition-dag-model/tasks.md#t003--validate-acyclicity-and-inspect-stable-topology) | T002. | Compare graph representations, cycle detection strategies, partial ordering, deterministic presentation and time/space complexity. |
| [T004 — Design typed authoring and validation boundaries](../specs/002-workflow-definition-dag-model/tasks.md#t004--design-typed-authoring-and-validation-boundaries) | T003. | Practice generics, composition, Builder trade-offs, and validation at the erasure boundary. |
| [T005 — Round-trip versioned declarative snapshots](../specs/002-workflow-definition-dag-model/tasks.md#t005--round-trip-versioned-declarative-snapshots) | T004. | Separate semantic version identity, data compatibility, and manifest validation. |

## SPEC-003 — Local Workflow Execution Engine

[Specification](../specs/003-local-workflow-execution/spec.md) · [Plan](../specs/003-local-workflow-execution/plan.md) · [Quickstart](../specs/003-local-workflow-execution/quickstart.md)

| Task | Prerequisites | Learning objectives |
| --- | --- | --- |
| [T001 — Create isolated runs pinned to accepted versions](../specs/003-local-workflow-execution/tasks.md#t001--create-isolated-runs-pinned-to-accepted-versions) | SPEC-001, SPEC-002. | Model local run identity, Task Instance ownership, state views and version pinning. |
| [T002 — Evaluate dependency readiness and impossible prerequisites](../specs/003-local-workflow-execution/tasks.md#t002--evaluate-dependency-readiness-and-impossible-prerequisites) | T001. | Evaluate three-way eligibility, compare scanning versus completion-driven evaluation, and reason about dependent progress. |
| [T003 — Establish bounded dispatch and explicit refusal](../specs/003-local-workflow-execution/tasks.md#t003--establish-bounded-dispatch-and-explicit-refusal) | T002. | Model backpressure across coordination and execution, and explicit ownership transfer. |
| [T004 — Account for fast and duplicate outcome observations](../specs/003-local-workflow-execution/tasks.md#t004--account-for-fast-and-duplicate-outcome-observations) | T003. | Reason about publication, ownership, duplicate evidence and causal ordering. |
| [T005 — Publish bounded diagnostics and explicit run outcomes](../specs/003-local-workflow-execution/tasks.md#t005--publish-bounded-diagnostics-and-explicit-run-outcomes) | T004. | Practice outcome aggregation, bounded observability, and separating observer from authority. |
| [T006 — Close and drain the local runtime](../specs/003-local-workflow-execution/tasks.md#t006--close-and-drain-the-local-runtime) | T005. | Reason about graceful closure, finite observer waits, actual termination and limits of in-memory recovery. |

## SPEC-004 — Task Lifecycle and Failure Handling

[Specification](../specs/004-task-lifecycle-failure-handling/spec.md) · [Plan](../specs/004-task-lifecycle-failure-handling/plan.md) · [Quickstart](../specs/004-task-lifecycle-failure-handling/quickstart.md)

| Task | Prerequisites | Learning objectives |
| --- | --- | --- |
| [T001 — Define legal lifecycle and immutable attempt history](../specs/004-task-lifecycle-failure-handling/tasks.md#t001--define-legal-lifecycle-and-immutable-attempt-history) | SPEC-003. | Separate attempt records, Task Instance state, elapsed time information, authority and lifetime. |
| [T002 — Bound retries and preserve their timing evidence](../specs/004-task-lifecycle-failure-handling/tasks.md#t002--bound-retries-and-preserve-their-timing-evidence) | T001. | Model policy, bounded retry history, an explicit time boundary and recovery assumptions. |
| [T003 — Decide timeouts against competing completions](../specs/004-task-lifecycle-failure-handling/tasks.md#t003--decide-timeouts-against-competing-completions) | T002. | Distinguish elapsed duration from wall clocks, arbitrate conflicting observations, and reason about delayed events. |
| [T004 — Cancel at task and run boundaries](../specs/004-task-lifecycle-failure-handling/tasks.md#t004--cancel-at-task-and-run-boundaries) | T003. | Specify cancellation linearization, cooperative interruption, and queued versus running resource lifecycles. |
| [T005 — Add branching and distinguish terminal trigger outcomes](../specs/004-task-lifecycle-failure-handling/tasks.md#t005--add-branching-and-distinguish-terminal-trigger-outcomes) | T004. | Practice three-way eligibility, declared branch control, policy compatibility and explicit final evidence. |
| [T006 — Verify run aggregation and trace lifecycle evidence](../specs/004-task-lifecycle-failure-handling/tasks.md#t006--verify-run-aggregation-and-trace-lifecycle-evidence) | T005. | Practice aggregate final-state reasoning and bounded diagnostic design. |

## SPEC-005 — Pluggable Executors and Java 25 Concurrency

[Specification](../specs/005-pluggable-executors-java25/spec.md) · [Plan](../specs/005-pluggable-executors-java25/plan.md) · [Quickstart](../specs/005-pluggable-executors-java25/quickstart.md)

| Task | Prerequisites | Learning objectives |
| --- | --- | --- |
| [T001 — Extract the portable execution boundary](../specs/005-pluggable-executors-java25/tasks.md#t001--extract-the-portable-execution-boundary) | SPEC-004. | Use Dependency Inversion, Adapter and interface segregation when behavior actually varies. |
| [T002 — Adopt standard platform execution with explicit limits](../specs/005-pluggable-executors-java25/tasks.md#t002--adopt-standard-platform-execution-with-explicit-limits) | T001. | Compare standard versus educational execution, bounded queue policy, reusable platform threads and shutdown obligations. |
| [T003 — Use virtual threads with explicit downstream admission](../specs/005-pluggable-executors-java25/tasks.md#t003--use-virtual-threads-with-explicit-downstream-admission) | T002. | Study virtual threads and carrier behavior, backpressure, explicitly owned quotas, and local saturation evidence. |
| [T004 — Compare CPU-focused ForkJoin execution](../specs/005-pluggable-executors-java25/tasks.md#t004--compare-cpu-focused-forkjoin-execution) | T002. | Study work stealing, task granularity, locality, oversubscription and owned execution resources. |
| [T005 — Verify scoped context and shared adapter conformance](../specs/005-pluggable-executors-java25/tasks.md#t005--verify-scoped-context-and-shared-adapter-conformance) | T003, T004. | Practice explicit context and ScopedValue, safe publication, portability and cancellation ownership. |
| [T006 — Measure workloads under equivalent correctness constraints](../specs/005-pluggable-executors-java25/tasks.md#t006--measure-workloads-under-equivalent-correctness-constraints) | T005. | Practice experiment design, latency quantiles, profile interpretation, and controlled selection under uncertainty. |
| [T007 — Optional — Explore subprocess supervision](../specs/005-pluggable-executors-java25/tasks.md#t007--optional--explore-subprocess-supervision) | T005. | Study ProcessBuilder, ProcessHandle, IPC streams, exit status and resource ownership. |
| [T008 — Optional — Explore preview composition and advanced coordination](../specs/005-pluggable-executors-java25/tasks.md#t008--optional--explore-preview-composition-and-advanced-coordination) | T005. | Compare Structured Concurrency to explicit local task lifetimes and explore Phaser, StampedLock or VarHandle semantics in an isolated case. |

## SPEC-006 — Persistent Workflow Runtime

[Specification](../specs/006-persistent-workflow-runtime/spec.md) · [Plan](../specs/006-persistent-workflow-runtime/plan.md) · [Quickstart](../specs/006-persistent-workflow-runtime/quickstart.md)

| Task | Prerequisites | Learning objectives |
| --- | --- | --- |
| [T001 — Reproduce database concurrency anomalies](../specs/006-persistent-workflow-runtime/tasks.md#t001--reproduce-database-concurrency-anomalies) | SPEC-005. | ACID, MVCC, lost updates, non-repeatable reads, write skew and transaction replay. |
| [T002 — Persist workflow identity and history](../specs/006-persistent-workflow-runtime/tasks.md#t002--persist-workflow-identity-and-history) | T001. | Relational modeling, key design, JDBC mapping and backward compatibility. |
| [T003 — Make transitions atomic and replayable](../specs/006-persistent-workflow-runtime/tasks.md#t003--make-transitions-atomic-and-replayable) | T002. | Transaction boundaries, optimistic and pessimistic choices, operation identity. |
| [T004 — Restore schedulable work after process failure](../specs/006-persistent-workflow-runtime/tasks.md#t004--restore-schedulable-work-after-process-failure) | T003. | WAL durability assumptions, reconciliation, external effect uncertainty and the limits of future chains. |
| [T005 — Bound connection ownership](../specs/006-persistent-workflow-runtime/tasks.md#t005--bound-connection-ownership) | T003. | Connection pooling, transaction timeout scope, rollback and resource recovery. |
| [T006 — Measure execution history at representative sizes](../specs/006-persistent-workflow-runtime/tasks.md#t006--measure-execution-history-at-representative-sizes) | T004, T005. | Selectivity, composite and partial indexes, keyset pagination, plans and write amplification. |

## SPEC-007 — High Availability Scheduler

[Specification](../specs/007-high-availability-scheduler/spec.md) · [Plan](../specs/007-high-availability-scheduler/plan.md) · [Quickstart](../specs/007-high-availability-scheduler/quickstart.md)

| Task | Prerequisites | Learning objectives |
| --- | --- | --- |
| [T001 — Reproduce the thread-to-process coordination gap](../specs/007-high-availability-scheduler/tasks.md#t001--reproduce-the-thread-to-process-coordination-gap) | SPEC-006. | Local lock authority, cross-process interleavings, shared-resource invariants. |
| [T002 — Design and validate weighted admission](../specs/007-high-availability-scheduler/tasks.md#t002--design-and-validate-weighted-admission) | T001. | Atomic reservation, weighted multi-pool limits, transaction interleavings and deadlock. |
| [T003 — Claim work through bounded discovery](../specs/007-high-availability-scheduler/tasks.md#t003--claim-work-through-bounded-discovery) | T002. | Queue discovery, delayed eligibility, priority, conflicting claims and delivery gaps. |
| [T004 — Reconcile capacity and abandoned work](../specs/007-high-availability-scheduler/tasks.md#t004--reconcile-capacity-and-abandoned-work) | T003. | Release ownership, bounded retries, operation identity and ambiguous outcomes. |
| [T005 — Explain scheduler contention and progress](../specs/007-high-availability-scheduler/tasks.md#t005--explain-scheduler-contention-and-progress) | T004. | Batching, lock waits, database connection pressure, starvation and experiment controls. |

## SPEC-008 — Distributed Workers and Execution API

[Specification](../specs/008-distributed-workers-execution-api/spec.md) · [Plan](../specs/008-distributed-workers-execution-api/plan.md) · [Quickstart](../specs/008-distributed-workers-execution-api/quickstart.md)

| Task | Prerequisites | Learning objectives |
| --- | --- | --- |
| [T001 — Design the worker authorization and observation contract](../specs/008-distributed-workers-execution-api/tasks.md#t001--design-the-worker-authorization-and-observation-contract) | SPEC-007. | Explicit authority, API identity/versioning, validation and partial failure semantics. |
| [T002 — Compose and operate the Spring adapters](../specs/008-distributed-workers-execution-api/tasks.md#t002--compose-and-operate-the-spring-adapters) | T001. | Constructor injection, typed properties, conditional configuration, HTTP lifecycle, validation, exception translation, health and graceful shutdown. |
| [T003 — Compare Spring and manual JDBC transaction ownership](../specs/008-distributed-workers-execution-api/tasks.md#t003--compare-spring-and-manual-jdbc-transaction-ownership) | T002. | Propagation, physical versus logical transactions, proxy advice, self-invocation, thread hops and connection pressure. |
| [T004 — Exercise durable dispatch from independent workers](../specs/008-distributed-workers-execution-api/tasks.md#t004--exercise-durable-dispatch-from-independent-workers) | T001, T002, T003. | Pull versus push, bounded backpressure, partial acknowledgement and worker supervision. |
| [T005 — Prove lease renewal and stale-owner exclusion](../specs/008-distributed-workers-execution-api/tasks.md#t005--prove-lease-renewal-and-stale-owner-exclusion) | T004. | Leases, epoch scope, pauses, clock assumptions, fenced operations and handoff races. |
| [T006 — Reconcile repeated completion and release reports](../specs/008-distributed-workers-execution-api/tasks.md#t006--reconcile-repeated-completion-and-release-reports) | T005. | Logical request identity, conflicting intent, idempotency and lost commit replies. |
| [T007 — Compare metadata and effect guarantees](../specs/008-distributed-workers-execution-api/tasks.md#t007--compare-metadata-and-effect-guarantees) | T006. | At-least-once attempts, ambiguous effects, downstream idempotency and reconciliation. |

## SPEC-009 — Timetables, Scheduling, and Backfill

[Specification](../specs/009-timetables-scheduling-backfill/spec.md) · [Plan](../specs/009-timetables-scheduling-backfill/plan.md) · [Quickstart](../specs/009-timetables-scheduling-backfill/quickstart.md)

| Task | Prerequisites | Learning objectives |
| --- | --- | --- |
| [T001 — Model deterministic timeline boundaries](../specs/009-timetables-scheduling-backfill/tasks.md#t001--model-deterministic-timeline-boundaries) | SPEC-007 prerequisite gate. | Civil time, offset ambiguity, half-open intervals, controlled clocks. |
| [T002 — Create run identity and pin the definition version](../specs/009-timetables-scheduling-backfill/tasks.md#t002--create-run-identity-and-pin-the-definition-version) | T001. | Transaction visibility, idempotent creation, effective-dated versions. |
| [T003 — Resume discovery according to the catch-up policy](../specs/009-timetables-scheduling-backfill/tasks.md#t003--resume-discovery-according-to-the-catch-up-policy) | T002. | Watermarks, derived progress, reconciliation, measurable liveness. |
| [T004 — Make a historical request replayable](../specs/009-timetables-scheduling-backfill/tasks.md#t004--make-a-historical-request-replayable) | T003. | Stable intent identity, read-only previews, version compatibility, lifecycle history. |
| [T005 — Limit backfill work and retain live service](../specs/009-timetables-scheduling-backfill/tasks.md#t005--limit-backfill-work-and-retain-live-service) | T004. | Backpressure, contention, bounded work and differentiated capacity. |
| [T006 — Validate effective schedule revisions and restricted cron](../specs/009-timetables-scheduling-backfill/tasks.md#t006--validate-effective-schedule-revisions-and-restricted-cron) | T005. | Temporal versioning, compatibility, declarative validation, cron versus calendar semantics. |

## SPEC-010 — Dynamic Task Mapping

[Specification](../specs/010-dynamic-task-mapping/spec.md) · [Plan](../specs/010-dynamic-task-mapping/plan.md) · [Quickstart](../specs/010-dynamic-task-mapping/quickstart.md)

| Task | Prerequisites | Learning objectives |
| --- | --- | --- |
| [T001 — Freeze run-scoped mapping membership](../specs/010-dynamic-task-mapping/tasks.md#t001--freeze-run-scoped-mapping-membership) | SPEC-008, SPEC-009 prerequisite gate. | Deterministic identity, immutability, typed descriptor boundaries, input validation. |
| [T002 — Recover staged expansion and publish exact membership](../specs/010-dynamic-task-mapping/tasks.md#t002--recover-staged-expansion-and-publish-exact-membership) | T001. | Chunked persistence, authoritative progress, uncertain commit, concurrency-safe publication. |
| [T003 — Admit large mappings under existing limits](../specs/010-dynamic-task-mapping/tasks.md#t003--admit-large-mappings-under-existing-limits) | T002. | Backpressure, admission fairness, keyset pagination, bounded runtime overhead. |
| [T004 — Retry mapped items with independent attempt histories](../specs/010-dynamic-task-mapping/tasks.md#t004--retry-mapped-items-with-independent-attempt-histories) | T003. | Attempt lineage, stale ownership, idempotent completion, cancellation propagation. |
| [T005 — Evaluate reduction with bounded result access](../specs/010-dynamic-task-mapping/tasks.md#t005--evaluate-reduction-with-bounded-result-access) | T004. | Fan-in, derived counts, bounded aggregation, deterministic output. |
| [T006 — Verify mapping across historical runs and traceability](../specs/010-dynamic-task-mapping/tasks.md#t006--verify-mapping-across-historical-runs-and-traceability) | T005. | Run isolation, workload observability, diagnostic cardinality, cross-feature validation. |

## SPEC-011 — Deferrable Tasks and Trigger Engine

[Specification](../specs/011-deferrable-tasks-trigger-engine/spec.md) · [Plan](../specs/011-deferrable-tasks-trigger-engine/plan.md) · [Quickstart](../specs/011-deferrable-tasks-trigger-engine/quickstart.md)

| Task | Prerequisites | Learning objectives |
| --- | --- | --- |
| [T001 — Define durable deferral and capacity relinquishment](../specs/011-deferrable-tasks-trigger-engine/tasks.md#t001--define-durable-deferral-and-capacity-relinquishment) | SPEC-008, SPEC-010 prerequisite gate. | Durable intent, resource lifetime, lost acknowledgement, state ownership. |
| [T002 — Recover registrations independently of process lifetime](../specs/011-deferrable-tasks-trigger-engine/tasks.md#t002--recover-registrations-independently-of-process-lifetime) | T001. | Reconciliation, retryable lookup, durable liveness, stale observations. |
| [T003 — Arbitrate wake timeout and cancellation](../specs/011-deferrable-tasks-trigger-engine/tasks.md#t003--arbitrate-wake-timeout-and-cancellation) | T002. | Event correlation, authority, concurrency interleavings, idempotent replay. |
| [T004 — Readmit resumed mapped work](../specs/011-deferrable-tasks-trigger-engine/tasks.md#t004--readmit-resumed-mapped-work) | T003. | Lifecycle lineage, admission versus eligibility, weighted release, independent siblings. |
| [T005 — Bound external observation independently of execution](../specs/011-deferrable-tasks-trigger-engine/tasks.md#t005--bound-external-observation-independently-of-execution) | T004. | Explicit resource admission, virtual threads, request timing, fair progress under saturation. |
| [T006 — Validate two trigger sources and operator visibility](../specs/011-deferrable-tasks-trigger-engine/tasks.md#t006--validate-two-trigger-sources-and-operator-visibility) | T005. | Typed event correlation, provider failure boundaries, latency decomposition, saturation diagnosis. |

## SPEC-012 — Artifact Storage and Data Processing

[Specification](../specs/012-artifact-storage-data-processing/spec.md) · [Plan](../specs/012-artifact-storage-data-processing/plan.md) · [Quickstart](../specs/012-artifact-storage-data-processing/quickstart.md)

| Task | Prerequisites | Learning objectives |
| --- | --- | --- |
| [T001 — Define bounded metadata and scoped references](../specs/012-artifact-storage-data-processing/tasks.md#t001--define-bounded-metadata-and-scoped-references) | SPEC-008 prerequisite gate. | Claim Check, identity and scope, immutability, media and digest semantics. |
| [T002 — Bound streaming transfer and verify integrity](../specs/012-artifact-storage-data-processing/tasks.md#t002--bound-streaming-transfer-and-verify-integrity) | T001. | Java NIO, byte-oriented verification, interruption, file resource ownership. |
| [T003 — Bind immutable bytes to an authorized output](../specs/012-artifact-storage-data-processing/tasks.md#t003--bind-immutable-bytes-to-an-authorized-output) | T002. | Unknown outcomes, release/epoch safety, data publication and transaction boundaries. |
| [T004 — Resolve authorized artifact references across workers](../specs/012-artifact-storage-data-processing/tasks.md#t004--resolve-authorized-artifact-references-across-workers) | T003. | Logical authority versus availability, portable reference semantics, read failure and compatibility. |
| [T005 — Reconcile abandoned storage safely](../specs/012-artifact-storage-data-processing/tasks.md#t005--reconcile-abandoned-storage-safely) | T004. | Retention invariants, reconciliation, reader/writer protection, restartable maintenance. |
| [T006 — Validate large streaming processing and diagnostics](../specs/012-artifact-storage-data-processing/tasks.md#t006--validate-large-streaming-processing-and-diagnostics) | T005. | Streaming transformation, workload equivalence, compression trade-offs, reproducible resource measurement. |

## SPEC-013 — Observability and Performance Engineering

[Specification](../specs/013-observability-performance-engineering/spec.md) · [Plan](../specs/013-observability-performance-engineering/plan.md) · [Quickstart](../specs/013-observability-performance-engineering/quickstart.md)

| Task | Prerequisites | Learning objectives |
| --- | --- | --- |
| [T001 — Define measurement and workload evidence](../specs/013-observability-performance-engineering/tasks.md#t001--define-measurement-and-workload-evidence) | SPEC-008, SPEC-009, SPEC-010, SPEC-011, SPEC-012 prerequisite gate. | Clock domains, offered load, outcome denominators, percentiles, experimental controls. |
| [T002 — Expose observable lifecycle and capacity signals](../specs/013-observability-performance-engineering/tasks.md#t002--expose-observable-lifecycle-and-capacity-signals) | T001. | Structured events, cardinality, observability health, queue delay analysis. |
| [T003 — Measure an equivalent JVM microbenchmark](../specs/013-observability-performance-engineering/tasks.md#t003--measure-an-equivalent-jvm-microbenchmark) | T002. | JMH, warmup, forks, independent samples, contention, semantic equivalence. |
| [T004 — Evaluate a concurrent outcome with JCStress](../specs/013-observability-performance-engineering/tasks.md#t004--evaluate-a-concurrent-outcome-with-jcstress) | T003. | Java Memory Model, happens-before, stress-test outcome classifications and evidence limits. |
| [T005 — Profile execution models under bounded resources](../specs/013-observability-performance-engineering/tasks.md#t005--profile-execution-models-under-bounded-resources) | T002. | JFR, scheduling, allocation, carrier and platform threads, I/O saturation. |
| [T006 — Compare database and multi-scheduler costs](../specs/013-observability-performance-engineering/tasks.md#t006--compare-database-and-multi-scheduler-costs) | T002. | Explain plans, composite or partial indexes, lock waits, connection saturation, bloat, maintenance and transaction duration. |
| [T007 — Exercise mixed workloads and recover from faults](../specs/013-observability-performance-engineering/tasks.md#t007--exercise-mixed-workloads-and-recover-from-faults) | T004, T005, T006. | End-to-end design evidence, fault timing, throughput and tail behavior, recovery measurement. |
| [T008 — Defend an optimization or retain the baseline](../specs/013-observability-performance-engineering/tasks.md#t008--defend-an-optimization-or-retain-the-baseline) | T007. | Evidence-driven ADRs, causal skepticism, regression gates, scope of claims. |

## SPEC-014 — Optional Event Streaming and Caching Evaluation

[Specification](../specs/014-optional-streaming-caching/spec.md) · [Plan](../specs/014-optional-streaming-caching/plan.md) · [Quickstart](../specs/014-optional-streaming-caching/quickstart.md)

| Task | Prerequisites | Learning objectives |
| --- | --- | --- |
| [T001 — Qualify an evidence-backed optional requirement (optional)](../specs/014-optional-streaming-caching/tasks.md#t001--qualify-an-evidence-backed-optional-requirement) | SPEC-013 prerequisite gate. | Outcome definitions, measurement design, requirement falsifiability, cost of change. |
| [T002 — Model lifecycle streaming and non-atomic delivery (optional)](../specs/014-optional-streaming-caching/tasks.md#t002--model-lifecycle-streaming-and-non-atomic-delivery) | T001. | Partitions, order scope, consumer groups, offsets, reassignment, outbox, backpressure and poison events. |
| [T003 — Model bounded dashboard caching and fallback (optional)](../specs/014-optional-streaming-caching/tasks.md#t003--model-bounded-dashboard-caching-and-fallback) | T001. | Cache-aside, TTL and eviction, atomic update scope, invalidation, stampede and degraded fallback. |
| [T004 — Compare operation failure and rollback costs (optional)](../specs/014-optional-streaming-caching/tasks.md#t004--compare-operation-failure-and-rollback-costs) | T002, T003. | Failure modeling, compatibility, independent consumer recovery, progressive engineering decisions. |
| [T005 — Record a defer retain or propose-adoption recommendation (optional)](../specs/014-optional-streaming-caching/tasks.md#t005--record-a-defer-retain-or-propose-adoption-recommendation) | T004. | Evidence-based ADRs, compatibility constraints, operational trade-offs and decision maintenance. |

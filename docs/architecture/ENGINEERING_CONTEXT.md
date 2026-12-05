# FlowEngine engineering context

FlowEngine coordinates synthetic financial reconciliation, daily reporting, ETL and file-processing workloads through a Java-native distributed DAG runtime. The curriculum starts with Java correctness and adds durable authority only after the same lifecycle has been studied in one JVM. See the [master specification](../MASTER_SPEC.md) and [evolution stages](EVOLUTION.md).

## Decisions from the Airflow investigation

The [source trace](../research/AIRFLOW_ARCHITECTURE.md) pins Airflow 3.4.0 at
`619a787ac81e8b7c8a9102fc78e3f0b00625d04e`. It traces an ordinary task from
definition processing to downstream eligibility. These are observations and
FlowEngine proposals with separate evidence:

| Observed in pinned Airflow source | FlowEngine design proposal and trade-off |
| --- | --- |
| A DAG processor produces a serialized representation for scheduler consumption. Version and bundle resolution has version-specific fallbacks. | Bind each accepted run to one immutable definition version. An operator can explain and reproduce historical identity, and must account for retained versions and compatibility. |
| Scheduler evaluation considers run and task state and dependency rules. Admission checks add executor, pool, and other concurrency constraints. | Maintain logical eligibility, capacity reservation, durable dispatch, executor acceptance, body start and durable outcome as distinct events. Independent observations make recovery explainable. |
| Scheduler critical sections protect shared pool rows and independently target candidate task-instance rows. | Preserve global weighted limits across schedulers and unique current ownership across claims. Evaluate both interleavings before selecting locking and isolation. Keep PostgreSQL-first coordination. |
| The scheduler records queued state, the executor intermediates workload dispatch, and supervisor/runtime/API events report execution. Recovery covers missed dispatch, orphaned observations and expired wait windows. | Durable queued work remains discoverable across a restart. Worker assignment and start are distinct. Monotonic ownership epochs and a replayable reporting contract are FlowEngine design choices. |
| Timetables express run timing and logical interval, mapping expands instances during execution, and the triggerer supports deferral. | Preserve interval/definition identity for backfills, freeze each mapping's membership, and recover durable wait registration. Resource obligations change explicitly when a task defers or resumes. |
| XCom and related mechanisms pass task results. External storage can hold payloads behind references. | Keep bounded control-plane metadata, stream artifacts outside the database, and document publication/metadata ambiguity. The maintainer will choose the failure and cleanup protocol. |

Airflow's Python discovery, packaging, process architecture and precise lifecycle
enumeration address its own needs. FlowEngine chooses a Java-native definition
API, a local-first module boundary, and independently derived contracts. Airflow
source does not establish that fencing metadata protects arbitrary external
effects. [Pinned research](../research/AIRFLOW_ARCHITECTURE.md).

## Responsibilities and authority

| Role | Owns | Useful diagnostic question |
| --- | --- | --- |
| Definition authoring | Versioned intent and immutable graph | Which definition is this run executing? |
| Scheduler | Run existence, logical eligibility, admission, and recovery decisions | Is work waiting on policy, capacity, or ownership? |
| Executor | Work submission to a selected execution environment and its outcome observations | Was work accepted, rejected, or left uncertain? |
| Worker | Actual task body and bounded local resources | Did the body start, return, or continue after timeout? |
| Supervisor | Execution observation, cancellation requests, monitoring, and outcome reporting | Who knows whether the body or process has actually stopped? |
| Control-plane transaction | Durable transition, reservation, current ownership, and replay evidence | Which results are committed and which do callers only suspect? |

```mermaid
flowchart LR
    Definitions["Versioned definitions"] --> Scheduler["Scheduler"]
    Scheduler <--> Authority["PostgreSQL authority (SPEC-008+)"]
    Scheduler --> Executor["Executor / execution adapter"]
    Executor --> Worker["Worker JVM or local execution"]
    Worker --> Supervisor["Supervisor and reports"]
    Supervisor --> Scheduler
    Trigger["Triggerer (SPEC-016)"] --> Scheduler
    Worker --> Artifacts["Artifact storage (SPEC-014)"]
```

The arrows show conceptual interactions across planned stages. SPEC-011 worker
operations go through an explicit execution API. The worker does not become a
general metadata database client. PostgreSQL is service and storage authority
for committed metadata. It does not execute task bodies or automatically fence
external effects.

## Independent resource controls

| Control | Measure and example | First relevant exercise |
| --- | --- | --- |
| Queue capacity | Items or bytes awaiting worker pickup | SPEC-001, then online dispatch in SPEC-004 |
| Worker concurrency | Bodies concurrently running on one executor, including work that has been cancelled but is still exiting | SPEC-001 and SPEC-006 |
| Workflow and per-task concurrency | Active runs or active instances for a workflow or task scope | SPEC-004, global reconciliation in SPEC-009 |
| Pool capacity | Logical weighted reservations, for example multiple ledger-work units per job | SPEC-009 |
| Physical I/O and CPU | Connections, file descriptors, heap or CPU budget at the resource that can enforce it | SPEC-006, SPEC-008, SPEC-011 and SPEC-014 |
| Request rate limit | Calls per time interval and permitted burst at a boundary | Downstream admission in SPEC-006, remote pressure in SPEC-011, optional cache evaluation in SPEC-018 |

Measure wait time and overload separately from work service time. Compare
priority and head-of-line blocking under a hot pool before claiming fairness.
When the queue or resource is full, the caller needs an explicit bounded
response or documented deferral. A permission or weighted reservation is
released under its authoritative lifecycle. An actual connection, file or CPU
slot has independent ownership and resource evidence.

## Design reviews by boundary

- **Definition and local runtime** Review immutability, generic type boundaries,
  identity versus equality, graph validation and stable traversal separately
  from runtime branching and trigger rules. Compare scanning, ready queues,
  counters and reconciliation with a repeated-completion counterexample.
- **Java execution** Compare homemade lab components with JDK facilities under
  equivalent correctness. Separate CPU parallelism, waiting concurrency, queue
  footprint, quotas, and resources such as sockets and DB connections. JVM
  interruption is cooperative. Subprocess exit evidence has a different
  boundary and requires a security model if running untrusted workloads.
- **Persistence and failures** Move accepted state from process memory to
  durable authority. Review transactional assertions, RPC uncertainty,
  leases, external side effects and compatibility with already accepted runs.
- **Composition and retention** Use Spring Boot at an adapter boundary. Treat
  work admission, Spring bean lifecycle and transaction scope as separate
  engineering problems. Add observability progressively and benchmark with
  equivalent recovery settings and controlled workload.

For the actual dependency direction, see the [module overview](README.md).
For technology commitments, see the [existing ADRs](../adr/README.md).

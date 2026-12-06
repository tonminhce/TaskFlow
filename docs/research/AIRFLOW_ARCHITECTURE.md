# Apache Airflow 3.4.0 architecture research

## Research baseline

This walkthrough uses the Airflow **3.4.0** release, tag `3.4.0`, peeled Git commit
`619a787ac81e8b7c8a9102fc78e3f0b00625d04e`. The release page and Git tag
resolution agree. I inspected the Python source, SQLAlchemy transaction calls, and
documentation from the official source archive for that commit. The links into
source are commit-pinned. Findings are from static inspection.
[Release and versioned documentation](https://github.com/apache/airflow/releases/tag/3.4.0).

## Components and state ownership

| Component | Responsibility in Airflow | Inspected source |
| --- | --- | --- |
| DAG bundle, processing manager, parser subprocess | The bundle locates task definitions and may identify the executable version. The manager starts bounded per-file processing, collects serialized definitions and diagnostics from child processes, and persists results through the collection layer. | [Architecture overview](https://github.com/apache/airflow/blob/619a787ac81e8b7c8a9102fc78e3f0b00625d04e/airflow-core/docs/core-concepts/overview.rst), [manager](https://github.com/apache/airflow/blob/619a787ac81e8b7c8a9102fc78e3f0b00625d04e/airflow-core/src/airflow/dag_processing/manager.py#L1290), [parser and serializer](https://github.com/apache/airflow/blob/619a787ac81e8b7c8a9102fc78e3f0b00625d04e/airflow-core/src/airflow/dag_processing/processor.py#L230), [collection transaction](https://github.com/apache/airflow/blob/619a787ac81e8b7c8a9102fc78e3f0b00625d04e/airflow-core/src/airflow/dag_processing/collection.py#L602) |
| Serialized DAG and version metadata | The database holds scheduler-readable graph and scheduling policy. Serialization schema, structural DAG version, and executable bundle version serve different purposes. The database DAG bag resolves run metadata to a serialized DAG. | [Serialization docs](https://github.com/apache/airflow/blob/619a787ac81e8b7c8a9102fc78e3f0b00625d04e/airflow-core/docs/administration-and-deployment/dag-serialization.rst), [version write logic](https://github.com/apache/airflow/blob/619a787ac81e8b7c8a9102fc78e3f0b00625d04e/airflow-core/src/airflow/models/serialized_dag.py#L705), [run version resolution](https://github.com/apache/airflow/blob/619a787ac81e8b7c8a9102fc78e3f0b00625d04e/airflow-core/src/airflow/models/dagbag.py#L196) |
| Scheduler job runner and metadata database | The scheduler creates or starts runs, evaluates dependencies, and admits eligible tasks into bounded execution. The database owns run, task, attempt, pool, trigger, and job records. A try has its own task-instance UUID. The working set exposes the current try and history retains prior tries. | [Scheduler pass](https://github.com/apache/airflow/blob/619a787ac81e8b7c8a9102fc78e3f0b00625d04e/airflow-core/src/airflow/jobs/scheduler_job_runner.py#L2157), [run lifecycle](https://github.com/apache/airflow/blob/619a787ac81e8b7c8a9102fc78e3f0b00625d04e/airflow-core/src/airflow/models/dagrun.py#L1279), [working set and history](https://github.com/apache/airflow/blob/619a787ac81e8b7c8a9102fc78e3f0b00625d04e/airflow-core/src/airflow/models/taskinstance.py#L1091) |
| Executor | An executor instance runs with the scheduler and translates workloads to the configured execution environment. Its local queue and event buffer describe dispatch observations. Task-instance state is coordinated through the metadata database. | [Executor documentation](https://airflow.apache.org/docs/apache-airflow/3.4.0/core-concepts/executor/index.html), [executor queue](https://github.com/apache/airflow/blob/619a787ac81e8b7c8a9102fc78e3f0b00625d04e/airflow-core/src/airflow/executors/base_executor.py#L442), [heartbeat](https://github.com/apache/airflow/blob/619a787ac81e8b7c8a9102fc78e3f0b00625d04e/airflow-core/src/airflow/executors/base_executor.py#L509) |
| LocalExecutor, worker, and task supervisor | LocalExecutor uses multiprocessing queues and may start worker processes up to its parallelism limit. A worker takes workloads from the activity queue. The supervisor manages task subprocess startup, logging, heartbeats, exit, and reporting. The task runner invokes user code. A remote executor supplies a different worker dispatch path. | [Local worker loop](https://github.com/apache/airflow/blob/619a787ac81e8b7c8a9102fc78e3f0b00625d04e/airflow-core/src/airflow/executors/local_executor.py#L70), [local worker lifecycle](https://github.com/apache/airflow/blob/619a787ac81e8b7c8a9102fc78e3f0b00625d04e/airflow-core/src/airflow/executors/local_executor.py#L166), [supervisor](https://github.com/apache/airflow/blob/619a787ac81e8b7c8a9102fc78e3f0b00625d04e/task-sdk/src/airflow/sdk/execution_time/supervisor.py#L1660), [task runner](https://github.com/apache/airflow/blob/619a787ac81e8b7c8a9102fc78e3f0b00625d04e/task-sdk/src/airflow/sdk/execution_time/task_runner.py#L1780) |
| Execution API | The supervisor uses a scoped task credential and HTTP API to start, heartbeat, and report state for its task. Workers use this boundary for orchestration metadata. The API validates execution requests and updates the authoritative database state. | [Execution API token handling](https://github.com/apache/airflow/blob/619a787ac81e8b7c8a9102fc78e3f0b00625d04e/airflow-core/src/airflow/api_fastapi/execution_api/security.py#L145), [start and update endpoints](https://github.com/apache/airflow/blob/619a787ac81e8b7c8a9102fc78e3f0b00625d04e/airflow-core/src/airflow/api_fastapi/execution_api/routes/task_instances.py#L152), [architecture documentation](https://github.com/apache/airflow/blob/619a787ac81e8b7c8a9102fc78e3f0b00625d04e/airflow-core/docs/core-concepts/overview.rst#L179) |

## End-to-end task trace

Consider a daily financial report with an extract task, a validation task, and
a publish task. Trace validation after extract returns successfully.

1. **Definition and parsing.** A DAG bundle contains the definition and execution
   code. The processor reads the file into a `BundleDagBag`, serializes the discovered
   definitions, and returns parser errors and successful results independently.
   The manager collects the child result and writes eligible serialized DAGs plus
   metadata. The scheduler can plan using serialized data while the worker
   needs the executable task and associated bundle version. [Parser](https://github.com/apache/airflow/blob/619a787ac81e8b7c8a9102fc78e3f0b00625d04e/airflow-core/src/airflow/dag_processing/processor.py#L230),
   [manager and collection call](https://github.com/apache/airflow/blob/619a787ac81e8b7c8a9102fc78e3f0b00625d04e/airflow-core/src/airflow/dag_processing/manager.py#L1385).
2. **Run creation.** Airflow stores the next eligible creation time on the DAG
   model. The scheduler uses the timetable's run information to create a queued
   DagRun for a logical date and data interval. Run identity and metadata live in
   the database. The DAG creation path associates a created DAG version and
   materializes task-instance state through run integrity verification. The
   scheduler starts queued runs subject to applicable active-run limits. For a
   daily data-interval timetable, the earliest creation time is at the end of the
   data interval, so Tuesday's run can process Monday's records. [Run creation](https://github.com/apache/airflow/blob/619a787ac81e8b7c8a9102fc78e3f0b00625d04e/airflow-core/src/airflow/jobs/scheduler_job_runner.py#L2708),
   [DagRun construction and verification](https://github.com/apache/airflow/blob/619a787ac81e8b7c8a9102fc78e3f0b00625d04e/airflow-core/src/airflow/serialization/definitions/dag.py#L1474),
   [timetable run information](https://github.com/apache/airflow/blob/619a787ac81e8b7c8a9102fc78e3f0b00625d04e/airflow-core/src/airflow/timetables/base.py#L128).
3. **Dependency evaluation.** The scheduler processes locked running DagRuns in
   batches. `DagRun.update_state` uses the run's task states and dependency checks
   to determine readiness and advances run state. In the ordinary path,
   `schedule_tis` takes ready task instances into `SCHEDULED`. Validation with
   `all_success` can advance after successful extract. An impossible condition
   may yield `SKIPPED` or `UPSTREAM_FAILED` according to the rule, avoiding a
   permanently waiting task. Retry timing, mapping state, and rule-specific
   relevant upstreams also matter. [Run scheduler](https://github.com/apache/airflow/blob/619a787ac81e8b7c8a9102fc78e3f0b00625d04e/airflow-core/src/airflow/jobs/scheduler_job_runner.py#L3285),
   [readiness evaluation](https://github.com/apache/airflow/blob/619a787ac81e8b7c8a9102fc78e3f0b00625d04e/airflow-core/src/airflow/models/dagrun.py#L1720),
   [trigger rule evaluation](https://github.com/apache/airflow/blob/619a787ac81e8b7c8a9102fc78e3f0b00625d04e/airflow-core/src/airflow/ti_deps/deps/trigger_rule_dep.py#L399).
4. **Resource admission.** Only after readiness does the scheduler examine
   `SCHEDULED` tasks for executor room, DAG and task concurrency ceilings, and
   weighted pool slots. In the critical section, it locks resource capacity,
   selects task rows, and marks the admitted subset `QUEUED`. If the validator
   needs several pool slots and they are occupied, it stays eligible for a later
   pass. [Capacity acquisition](https://github.com/apache/airflow/blob/619a787ac81e8b7c8a9102fc78e3f0b00625d04e/airflow-core/src/airflow/jobs/scheduler_job_runner.py#L690),
   [critical section](https://github.com/apache/airflow/blob/619a787ac81e8b7c8a9102fc78e3f0b00625d04e/airflow-core/src/airflow/jobs/scheduler_job_runner.py#L1302).
5. **Dispatch and start.** While staging the `QUEUED` transition, the critical
   section hands an `ExecuteTask` workload to the executor. The base implementation
   records it in process-local executor state. The normal scheduler loop then
   commits the admission transaction before running executor heartbeats, which
   drive executor dispatch. With LocalExecutor, a worker process takes the workload
   from a multiprocessing queue and invokes supervision. The supervisor calls the
   Execution API to start the attempt, and the API validates the task-instance state
   and records `RUNNING`. Worker pickup also produces an executor-side event.
   Persisted `QUEUED`, executor dispatch, worker pickup, and API start are distinct
   observations. [Scheduling loop](https://github.com/apache/airflow/blob/619a787ac81e8b7c8a9102fc78e3f0b00625d04e/airflow-core/src/airflow/jobs/scheduler_job_runner.py#L2058),
   [workload contents](https://github.com/apache/airflow/blob/619a787ac81e8b7c8a9102fc78e3f0b00625d04e/airflow-core/src/airflow/executors/workloads/task.py#L68),
   [supervisor start](https://github.com/apache/airflow/blob/619a787ac81e8b7c8a9102fc78e3f0b00625d04e/task-sdk/src/airflow/sdk/execution_time/supervisor.py#L1731),
   [Execution API start](https://github.com/apache/airflow/blob/619a787ac81e8b7c8a9102fc78e3f0b00625d04e/airflow-core/src/airflow/api_fastapi/execution_api/routes/task_instances.py#L228).
6. **User code and completion.** The task subprocess runs validation and reports
   an outcome to its supervisor. The supervisor monitors the child and sends
   task heartbeats and the appropriate success, failure, retry, or deferral request.
   The state update route checks live attempt and expected state, recognizes a
   repeated report of an already persisted state, and commits its update.
   Executors separately report local or remote workload events that the scheduler
   reconciles. A worker exit, an executor event, and a committed result are separate
   facts. [Supervisor reporting](https://github.com/apache/airflow/blob/619a787ac81e8b7c8a9102fc78e3f0b00625d04e/task-sdk/src/airflow/sdk/execution_time/supervisor.py#L1796),
   [state update](https://github.com/apache/airflow/blob/619a787ac81e8b7c8a9102fc78e3f0b00625d04e/airflow-core/src/airflow/api_fastapi/execution_api/routes/task_instances.py#L592),
   [executor event reconciliation](https://github.com/apache/airflow/blob/619a787ac81e8b7c8a9102fc78e3f0b00625d04e/airflow-core/src/airflow/jobs/scheduler_job_runner.py#L1471).
7. **Downstream scheduling.** A later scheduler pass sees committed validation
   success, evaluates publish, and applies the same independent admission rules.
   Completion is a durable observation that later scheduling uses. Airflow also
   accounts for leaf outcomes when deriving run success or failure, so run
   success rules and admission require distinct reasoning. [Run state evaluation](https://github.com/apache/airflow/blob/619a787ac81e8b7c8a9102fc78e3f0b00625d04e/airflow-core/src/airflow/models/dagrun.py#L1196),
   [eligible task state transition](https://github.com/apache/airflow/blob/619a787ac81e8b7c8a9102fc78e3f0b00625d04e/airflow-core/src/airflow/models/dagrun.py#L2659).

Airflow's run-to-version lookup deserves care. It uses the created structural
version when both the bundle version and created version ID are available.
When either value is absent, it can retrieve the latest structural version.
Serialization can also replace an
unused current version or refresh bundle metadata even when the structural hash
is unchanged. Strong, explicit version pinning for each FlowEngine run is a
project contract, with the executable artifact identity a separate question.
[Run version lookup](https://github.com/apache/airflow/blob/619a787ac81e8b7c8a9102fc78e3f0b00625d04e/airflow-core/src/airflow/models/dagbag.py#L196),
[serialization update behavior](https://github.com/apache/airflow/blob/619a787ac81e8b7c8a9102fc78e3f0b00625d04e/airflow-core/src/airflow/models/serialized_dag.py#L705).

## Database coordination, admission, and failures

Airflow documents HA through shared metadata, without a separate scheduler
consensus service. In 3.4.0 on PostgreSQL the admission code first uses a
transaction-scoped advisory try-lock. It then requests row locks on pool rows with
non-waiting behavior where supported, reads weighted occupancy from live task
states, and selects eligible task-instance rows using skip-locked row selection.
Each selected task is charged in the current batch before the next candidate is
considered. On contention the scheduler can back out of admission and other loop
work can proceed. Task-row locks prevent competing schedulers from advancing the
same task, while serializing the pool calculation protects capacity across
different tasks. Airflow counts `RUNNING` and `QUEUED` slots as occupied, with
`DEFERRED` occupancy configurable for each pool. [Scheduler design](https://github.com/apache/airflow/blob/619a787ac81e8b7c8a9102fc78e3f0b00625d04e/airflow-core/docs/administration-and-deployment/scheduler.rst#L78),
[pool locking and selection](https://github.com/apache/airflow/blob/619a787ac81e8b7c8a9102fc78e3f0b00625d04e/airflow-core/src/airflow/jobs/scheduler_job_runner.py#L690),
[weighted accounting](https://github.com/apache/airflow/blob/619a787ac81e8b7c8a9102fc78e3f0b00625d04e/airflow-core/src/airflow/models/pool.py#L185).

Run creation and advancement, admission, executor heartbeats, and API updates use
separate transaction stages. A scheduler can die after committing admission and
before any worker receives the task. The scheduler examines work tied to
unhealthy jobs and asks the corresponding executor to adopt it. Work that cannot
be adopted is reset through a new current try. A separate age-based path examines
tasks stuck queued and can revoke and reschedule them where the executor supports
revocation. Another path examines tasks whose running heartbeats have gone stale.
The API checks current attempt/state and validates heartbeat host and process
identity. After a failed heartbeat, the child may still be
executing. Recovery capacity and external effects require separate validation.
[Orphan adoption and reset](https://github.com/apache/airflow/blob/619a787ac81e8b7c8a9102fc78e3f0b00625d04e/airflow-core/src/airflow/jobs/scheduler_job_runner.py#L3753),
[queued timeout handling](https://github.com/apache/airflow/blob/619a787ac81e8b7c8a9102fc78e3f0b00625d04e/airflow-core/src/airflow/jobs/scheduler_job_runner.py#L3465),
[stale heartbeat handling](https://github.com/apache/airflow/blob/619a787ac81e8b7c8a9102fc78e3f0b00625d04e/airflow-core/src/airflow/jobs/scheduler_job_runner.py#L3986),
[heartbeat API](https://github.com/apache/airflow/blob/619a787ac81e8b7c8a9102fc78e3f0b00625d04e/airflow-core/src/airflow/api_fastapi/execution_api/routes/task_instances.py#L1260).

The release's attempt UUIDs, archived-state checks, and duplicate state handling
illustrate stale-identity rejection at the Execution API. An external system
would need to validate its own idempotency keys or monotonic fencing tokens.
If validation writes a report and its response is lost, the engine can reconcile
its task metadata. Deduplicating a second write depends on the report store's
protocol. FlowEngine's design target is
recoverable at-least-once execution, a single accepted authoritative outcome, and
explicit downstream idempotency or reconciliation where supported. [Execution API state handling](https://github.com/apache/airflow/blob/619a787ac81e8b7c8a9102fc78e3f0b00625d04e/airflow-core/src/airflow/api_fastapi/execution_api/routes/task_instances.py#L565).

### Dependency rule examples

For ordinary direct upstream task instances, `all_success` requires their successful
outcomes and can propagate skips or upstream failure. `all_done` waits for finished
upstreams regardless of outcome. `one_success` and `one_failed` can succeed before
every upstream ends. The latter recognizes relevant upstream failure state as well
as task failure. Rules such as `none_failed_min_one_success` distinguish skipped
upstreams from successful and failed upstreams. Branching, mapping, removed
instances, and setup/teardown rules complicate aggregation. An ordering of vertices
can expose a potential successor. Its runtime eligibility depends on the relevant
outcomes. [Trigger rule source](https://github.com/apache/airflow/blob/619a787ac81e8b7c8a9102fc78e3f0b00625d04e/airflow-core/src/airflow/ti_deps/deps/trigger_rule_dep.py#L479).

## Beyond the straight-line path

| Capability | Verified Airflow behavior | Learning question for FlowEngine |
| --- | --- | --- |
| Timetables and historical backfill | Timetables return interval, earliest scheduling time, logical identity, and optional partition metadata. Backfill uses a historical timetable range, existing-run eligibility, reprocessing policy, and an independent active-run ceiling. The backfill controller record is committed before run materialization. The inspected lock-error path attempts cleanup. | How should a replay identify one report interval across wall-clock and DST changes? How can partial generation resume without duplicating ordinary or explicitly reprocessed runs? [Timetable contract](https://github.com/apache/airflow/blob/619a787ac81e8b7c8a9102fc78e3f0b00625d04e/airflow-core/src/airflow/timetables/base.py#L128), [backfill creation](https://github.com/apache/airflow/blob/619a787ac81e8b7c8a9102fc78e3f0b00625d04e/airflow-core/src/airflow/models/backfill.py#L664), [backfill operations](https://airflow.apache.org/docs/apache-airflow/3.4.0/core-concepts/backfill.html) |
| Dynamic task mapping | An upstream output can supply mapping cardinality. Scheduling can replace an unresolved placeholder with indexed task instances and invalidate cached upstream counts when the graph expands. Empty expansions have a skipped outcome. Airflow 3.4.0 can read mapped length from XCom metadata. Mapping executes as part of runtime decisions. | For 10,000 files, what makes each logical slot stable across retries and crash recovery? What tells an aggregator that expansion finished and all required slot outcomes are present? [Expansion](https://github.com/apache/airflow/blob/619a787ac81e8b7c8a9102fc78e3f0b00625d04e/airflow-core/src/airflow/models/taskinstance.py#L3246), [scheduler's expansion pass](https://github.com/apache/airflow/blob/619a787ac81e8b7c8a9102fc78e3f0b00625d04e/airflow-core/src/airflow/models/dagrun.py#L1720), [XCom mapped length](https://github.com/apache/airflow/blob/619a787ac81e8b7c8a9102fc78e3f0b00625d04e/airflow-core/src/airflow/serialization/definitions/xcom_arg.py#L209) |
| Deferral and triggerer | In the normal deferral API path, creating the trigger record and persisting the task's deferred state and continuation are part of the same state update. A triggerer assigns durable records to healthy jobs within capacity, runs asynchronous triggers, and persists events so deferred tasks can return to scheduling. A trigger can move to another triggerer after missed heartbeats. Runtime coroutine state is transient. A worker slot is released during deferral while pool occupancy follows pool policy. | What commits waiting state and recoverable registration together? What effect wins when an event arrives concurrently with timeout, cancellation, or reassignment? [Deferral transition](https://github.com/apache/airflow/blob/619a787ac81e8b7c8a9102fc78e3f0b00625d04e/airflow-core/src/airflow/api_fastapi/execution_api/routes/task_instances.py#L943), [assignment](https://github.com/apache/airflow/blob/619a787ac81e8b7c8a9102fc78e3f0b00625d04e/airflow-core/src/airflow/models/trigger.py#L408), [triggerer runner and event dispatch](https://github.com/apache/airflow/blob/619a787ac81e8b7c8a9102fc78e3f0b00625d04e/airflow-core/src/airflow/jobs/triggerer_job_runner.py#L793), [task wake-up](https://github.com/apache/airflow/blob/619a787ac81e8b7c8a9102fc78e3f0b00625d04e/airflow-core/src/airflow/models/trigger.py#L594) |
| XCom and artifacts | XCom carries named, serialized cross-task values. In this release the model supports attempt-scoped access and mapped-length metadata. A separate provider offers a threshold-based object store that stores a reference in the database. Airflow documents small data as the intended default use of XCom. | Which small values belong in orchestration metadata? For a multi-gigabyte output, how do streaming bytes, checksum and size, storage visibility, and reference publication combine to prevent consumers from reading an incomplete artifact? [XCom model](https://github.com/apache/airflow/blob/619a787ac81e8b7c8a9102fc78e3f0b00625d04e/airflow-core/src/airflow/models/xcom.py#L120), [object storage backend](https://github.com/apache/airflow/blob/619a787ac81e8b7c8a9102fc78e3f0b00625d04e/providers/common/io/src/airflow/providers/common/io/xcom/backend.py#L82), [XCom documentation](https://airflow.apache.org/docs/apache-airflow/3.4.0/core-concepts/xcoms.html) |

## Limits and design trade-offs

- **Batch size versus scheduler contention.** More candidates per admission
  transaction can improve throughput at low contention, but can increase lock hold
  time, query cost, or delay for other schedulers. Airflow explicitly controls
  DAG creation, run examination, and task query batch sizes. Priority is applied
  within candidates in a batch, with pool and DAG limits affecting which work is
  scheduled first. A second scheduler adds connections and competing transactions
  before it creates a corresponding improvement in capacity. Measure throughput,
  waiting latency, busy critical sections, connections, and query cost together.
  [Scheduler tuning](https://github.com/apache/airflow/blob/619a787ac81e8b7c8a9102fc78e3f0b00625d04e/airflow-core/docs/administration-and-deployment/scheduler.rst#L130),
  [batch scheduling](https://github.com/apache/airflow/blob/619a787ac81e8b7c8a9102fc78e3f0b00625d04e/airflow-core/src/airflow/jobs/scheduler_job_runner.py#L2157).
- **Wide coordination versus finer granularity.** A coarse critical section has a
  simple explanation across pools and overlapping limits. Per-pool locking or
  optimistic accounting may reduce contention when workloads are disjoint.
  Common limits and multi-resource acquisitions complicate proof and ordering. Airflow's
  released PostgreSQL path is an example of the coarse option. For FlowEngine,
  compare both the duplicate-claim invariant and the weighted global pool
  invariant in the same two-scheduler workload before selecting finer granularity.
  [Airflow lock acquisition](https://github.com/apache/airflow/blob/619a787ac81e8b7c8a9102fc78e3f0b00625d04e/airflow-core/src/airflow/jobs/scheduler_job_runner.py#L690).
- **Local execution versus remote transport.** LocalExecutor uses resources on
  the scheduler host. Remote workers can scale separately, at the cost of transport
  latency, more ambiguous outcomes, worker rollout questions, and additional
  failure modes. Process separation makes supervision practical. A complete
  sandbox would require controls beyond the process boundary. FlowEngine's initial in-JVM execution and later
  subprocess and remote experiments can share eligibility tests while varying
  dispatch and termination semantics. [Executor deployment trade-offs](https://airflow.apache.org/docs/apache-airflow/3.4.0/core-concepts/executor/index.html).
- **Graph size versus evaluation cost.** Mapping expands the number of runtime
  instances and can invalidate dependency summaries during scheduling. A scanning
  design makes reconciliation easy to explain. Derived readiness structures can
  save repeated work while requiring duplicate-event, stale-state, and rebuild
  tests. Runtime memory and database cost depend on the workload, so compare on
  wide fan-out and fan-in as well as small graphs. [Mapped readiness pass](https://github.com/apache/airflow/blob/619a787ac81e8b7c8a9102fc78e3f0b00625d04e/airflow-core/src/airflow/models/dagrun.py#L1720).

## Scheduler internals deep dive (added 2026-12-05)

This section was re-read from the same pinned commit for the curriculum review.
Function names are from `scheduler_job_runner.py` ([source](https://github.com/apache/airflow/blob/619a787ac81e8b7c8a9102fc78e3f0b00625d04e/airflow-core/src/airflow/jobs/scheduler_job_runner.py)).

### The loop

`_run_scheduler_loop` repeatedly runs `_do_scheduling`, executor heartbeats,
`_process_executor_events`, and timed housekeeping, then sleeps when idle. The
design is **level-triggered**: each pass re-reads DagRuns and task instances
from the database instead of trusting in-memory events. This is why FlowEngine
asks you to keep a recomputable readiness path in SPEC-004 T002.

### Admission and the starvation loop

`_critical_section_enqueue_task_instances` computes `max_tis` from
`max_tis_per_query` and free executor slots, then calls
`_select_task_instances_to_queue`. On PostgreSQL, `_acquire_pool_capacity`
first takes `pg_try_advisory_xact_lock` and locks pool rows. The selection loop:

1. Build the candidate query (`_build_schedulable_tis_query`), excluding
   everything already in `starved_pools`, `starved_dags`, `starved_tasks` and
   `starved_tasks_task_dagrun_concurrency`. Order by `priority_weight`
   (descending), then logical date, with a per-DagRun row-number cap for
   `max_active_tasks`. Fetch up to `max_tis` rows with `SKIP LOCKED`.
2. For each candidate, check in order: pool exists, pool has open slots (else
   the pool is starved), `pool_slots` fits the pool at all and fits the open
   slots (else the *task* is starved, so lower-priority tasks can still fit),
   DAG `max_active_tasks`, task-level concurrency, and executor slots. Accepted
   candidates decrement local counters immediately.
3. Stop when something was found, when the query returned fewer than `max_tis`
   rows, or when no new starved entries were added. Otherwise re-query with the
   larger exclusion sets.

**Lesson.** Batching with `LIMIT` plus priority ordering starves admissible work
behind inadmissible work. The exclusion-set loop is Airflow's fix. It still does
not guarantee that a heavy task behind a stream of light tasks in the same pool
ever runs. SPEC-004 T006 and SPEC-009 T004 build on this.

### Recovery timers

| Function | Detects | Action |
| --- | --- | --- |
| `adopt_or_reset_orphaned_tasks` | Scheduler jobs whose heartbeat exceeded `scheduler_health_check_threshold` are marked failed. Their queued or running TIs (rows locked with `SKIP LOCKED`) are candidates. | The executor tries to adopt them. The rest get a new try through `prepare_db_for_next_try`. |
| `_handle_tasks_stuck_in_queued` | TIs queued by this scheduler for longer than `task_queued_timeout`. | Revoke from the executor, then reschedule up to a configured count (from task log events), and fail after that. |
| `_find_and_purge_task_instances_without_heartbeats` | Running TIs whose `last_heartbeat_at` is older than the heartbeat timeout (formerly "zombies"). Locks DagRuns and TIs with `SKIP LOCKED` and re-checks state. | Handle as failure, which leads to retry or failed. |

**Lesson.** Three independent, timer-driven, idempotent reconciliation passes,
each re-checking state under lock, are more robust than one clever recovery
path. See SPEC-008 T005 and SPEC-009 T005.

### The removed mini-scheduler

Airflow 2 had `schedule_after_task_execution`: after a task finished, its own
process tried to schedule downstream tasks of the same DagRun immediately (an
edge-triggered fast path). A maintainer explained that Airflow 3 removes it
because it caused excessive database locking when many tasks completed at once,
and because it was only an optimization the main loop already covered
([discussion #45540](https://github.com/apache/airflow/discussions/45540)). It
was also implicated in premature mapped-task expansion (issue #27449).

**Lesson.** An edge-triggered optimization on top of a level-triggered system
must be optional, and its contention cost must be measured. See SPEC-004 T002
and SPEC-015.

### DagRun creation

`_create_dagruns_for_dags` queries `DagModel.dags_needing_dagruns`, skips DAGs
at their maximum active runs, checks for an existing run at `(dag_id,
next_dagrun)`, creates a `QUEUED` run, and advances `next_dagrun` and
`next_dagrun_create_after` through `calculate_dagrun_date_fields`. Uniqueness
of a run per interval is what SPEC-013 T002 asks you to enforce.

### Mapping to the revised curriculum

| Airflow mechanism | FlowEngine task |
| --- | --- |
| Level-triggered loop, removed mini-scheduler | SPEC-004 T002 |
| `priority_weight` ordering and starvation loop | SPEC-004 T006, SPEC-009 T004 |
| Advisory lock plus pool row locks plus `SKIP LOCKED` | SPEC-009 T002, T003 |
| Orphan adoption, stuck queued, heartbeat timeout | SPEC-008 T005, SPEC-009 T005 |
| Supervisor subprocess, Execution API, scoped tokens | SPEC-006 T005, SPEC-011 T001 |
| Serialized DAG, DAG versions, bundles | SPEC-002, SPEC-003 T006, SPEC-008 T003 |
| XCom and object-storage backend | SPEC-014 T001 |
| Triggerer, deferral | SPEC-016 |
| `max_active_runs`, `max_active_tasks`, `depends_on_past` | SPEC-009 T008 |
| Clearing task instances | SPEC-010 T007 |
| Executor queues | SPEC-011 T008 |
| Task callbacks and notifiers | SPEC-012 T008 |
| Assets, pause, manual runs with params | SPEC-013 T007, T008 |
| Task logs per try, log server and remote logging | SPEC-006 T009, SPEC-014 T009 |
| Connections, variables, secrets backends | SPEC-020 T008 |

See [other systems](OTHER_SYSTEMS.md) for complementary designs.

## FlowEngine design takeaways

| Decision for the curriculum | Behavior to investigate by hand |
| --- | --- |
| Keep definition, version, run, instance, attempt, and execution ownership distinct. | Version a definition during a running daily report, retry one task, and explain which identities stay stable and which histories grow. |
| Keep the scheduler authoritative for eligibility and admission, the executor responsible for transport, and workers responsible for execution. | Swap a local execution model for another, then distinguish full backlog, accepted dispatch, actual start, and reported outcome without changing scheduling policy. |
| Start durable coordination with PostgreSQL, using a durable discoverable work obligation. Treat a work notification as a latency hint. | Stop after commit and before dispatch. Compare polling/notification trade-offs and prove that recovery still discovers work. |
| Keep row ownership and resource capacity separate in the design. | Run two schedulers against distinct task rows and the same nearly full pool. Verify weighted safety and single-accounting under duplicate completion. |
| Design recoverable delivery, stale-owner rejection, and guarded external effects. | Simulate a pause or partition, newer ownership, and a late result. Explain the difference between metadata protection and an external service's idempotency support. |
| Add deferred waits, bounded backfill and mapping, and reference-based artifacts where workloads demand them. | Reproduce a deferral recovery, restart partway through a large window or manifest, and validate committed results while keeping memory bounded. |

FlowEngine should defer Airflow's Python import pipeline, language SDK breadth,
provider/plugin surface, global XCom model, and process topology until an active
learning problem needs an equivalent. PostgreSQL-backed coordination and pure
Java boundaries already provide the intended exercises. Airflow's implementation
offers counterexamples and comparative designs. The maintainer chooses Java types,
algorithms, transaction boundaries, and test implementations.
[FlowEngine roadmap](../ROADMAP.md).

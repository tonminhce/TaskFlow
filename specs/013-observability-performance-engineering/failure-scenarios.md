# Failure Scenarios — Observability and Performance Engineering

Scenarios describe proposed behavior and evidence. Use controlled interleavings, record what is observable on each side of the failure, and verify recovery independently. For project-wide assumptions, see the [failure model](../../docs/architecture/FAILURE_MODEL.md).

## FS-001 — Telemetry sink becomes unavailable

| Stage | Scenario |
| --- | --- |
| Initial state | A workload has admitted, rejected and terminal work with normal instrumentation enabled. |
| Failure point | Sink stalls or starts dropping observations. |
| Observable outcome | Workflow semantics remain correct and the loss of observability is stated rather than inferred as zero work. |
| Invariant | INV-001, INV-003 |
| Recovery condition | The observer recovers or operators obtain authoritative diagnostic facts separately. |
| Validation | Repeat a fixture with the sink available and unavailable. Compare durable state and report known omissions. |

## FS-002 — Mismatched clocks or omitted demand

| Stage | Scenario |
| --- | --- |
| Initial state | Distributed workers, schedulers and load drivers have independent clock domains. |
| Failure point | An observer subtracts local elapsed timestamps across processes or reports tail latency for completions alone. |
| Observable outcome | Invalid measurement is visibly classified and rejected; missing or rejected offer counts stay known. |
| Invariant | INV-002, INV-003 |
| Recovery condition | A comparable measurement is collected or remains unavailable with explanation. |
| Validation | Inject skew and controlled load shedding and compare the report’s denominators and clock provenance. |

## FS-003 — Lock contention and database restart under load

| Stage | Scenario |
| --- | --- |
| Initial state | Multiple schedulers compete for weighted resources and database connections. |
| Failure point | Transactions wait, one participant is rolled back or the database restarts. |
| Observable outcome | Safety and authoritative recovery hold while resource and error evidence explain stalled progress. |
| Invariant | INV-002, INV-004, INV-005 |
| Recovery condition | Storage and connections recover and eligible work progresses within measured scenario bounds. |
| Validation | Capture plans, pools and lock states before/during/after, then check uniqueness and capacity directly. |

## FS-004 — Worker partition, stale completion and delayed partner input

| Stage | Scenario |
| --- | --- |
| Initial state | A mapped report has active and deferred work with artifact publication in flight. |
| Failure point | A worker is partitioned, a new owner progresses, the trigger source slows, and old completion arrives later. |
| Observable outcome | Stale work remains fenced at the authoritative boundary; failures remain distinguishable across phases. |
| Invariant | INV-004, INV-005 |
| Recovery condition | Reachable workers, storage and probes recover and a controlled subset resumes or terminates explicitly. |
| Validation | Compare a healthy baseline with targeted faults and record timing and authority timelines. |

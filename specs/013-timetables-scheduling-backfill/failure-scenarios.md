# Failure Scenarios — Timetables, Scheduling, and Backfill

Scenarios describe proposed behavior and evidence. Use controlled interleavings, record what is observable on each side of the failure, and verify recovery independently. For project-wide assumptions, see the [failure model](../../docs/architecture/FAILURE_MODEL.md).

## FS-001 — Daylight-saving boundary

| Stage | Scenario |
| --- | --- |
| Initial state | The reporting zone has spring and fall transitions and a daily boundary near the changed offset. |
| Failure point | A candidate local timestamp is missing or has two valid offsets. |
| Observable outcome | Outputs obey the configured gap and overlap policy, and interval ordering remains observable. |
| Invariant | INV-001 |
| Recovery condition | A valid subsequent boundary is found, or the unsupported configuration is reported for correction. |
| Validation | Compare explicit expected Instants before, during, and after both transitions. |

## FS-002 — Competing creation and lost acknowledgement

| Stage | Scenario |
| --- | --- |
| Initial state | Two scheduler instances see the same due interval. |
| Failure point | One commits a run and its caller loses the response as the other retries. |
| Observable outcome | The durable record has one ordinary identity and one definition pin. |
| Invariant | INV-002, INV-005 |
| Recovery condition | A retried observation finds the committed run and discovery continues. |
| Validation | Inject the failure around commit and inspect persisted identities and histories after both schedulers restart. |

## FS-003 — Historical request interrupted

| Stage | Scenario |
| --- | --- |
| Initial state | A 365-day request has an active ordinary workload and partial progress. |
| Failure point | Process termination occurs after an interval commit before progress acknowledgement. |
| Observable outcome | After restart the interval is neither forgotten nor duplicated. Observed work remains bounded. |
| Invariant | INV-002, INV-004, INV-005 |
| Recovery condition | The same accepted request continues, while available ordinary capacity is usable. |
| Validation | Interrupt at at least two batch boundaries; compare run counts, active limits, and observed ordinary progress. |

## FS-004 — Repair replay and changed version

| Stage | Scenario |
| --- | --- |
| Initial state | An interval has a terminal run and a newer definition revision is active. |
| Failure point | A replay response is lost during the same historical repair, and an operator queries original history. |
| Observable outcome | Exactly one new replay for the accepted request is visible. Previous run pin and history remain unchanged. |
| Invariant | INV-002, INV-003 |
| Recovery condition | Replayed request returns the durable result with a recorded applicable version. |
| Validation | Compare persisted predecessor and new run identities and version pins before and after request retries. |

## FS-005 — Cutover discovered late

| Stage | Scenario |
| --- | --- |
| Initial state | Two schedule revisions meet at an effective boundary with an old run already created. |
| Failure point | Two schedulers evaluate opposite sides of the cutover after downtime or configuration change. |
| Observable outcome | Old created run is immutable. Each new candidate has one documented applicable revision, with excluded candidates observable. |
| Invariant | INV-001, INV-002 |
| Recovery condition | Schedulers converge on the effective history and continue creation after reconciliation. |
| Validation | Use cutovers inside a possible interval, at its boundary, and across a DST transition. |

## FS-006 — Asset update lost or doubled (T007)

| Stage | Scenario |
| --- | --- |
| Initial state | A producer task declares an output asset that one consumer workflow depends on. Two schedulers are running. |
| Failure point | A process is killed between the producer's success commit and the creation of the consumer run, and both schedulers observe the pending update. |
| Observable outcome | The update is durable, and exactly the runs required by the coalescing policy exist, each listing the updates it consumed. |
| Invariant | INV-002, INV-005 |
| Recovery condition | Any surviving scheduler creates the missing consumer run on its next pass. |
| Validation | Inject the kill at each step of the naive and fixed versions and compare update records with consumer runs. |

## FS-007 — Run created after pause, or manual run doubled (T008)

| Stage | Scenario |
| --- | --- |
| Initial state | Two schedulers are creating runs for a workflow. An operator submits a pause, then later a manual run with parameters. |
| Failure point | A scheduler read the workflow as active before the pause committed and commits a run afterwards. The manual run response is lost and the client retries. |
| Observable outcome | No run is created after the committed pause point. One manual run exists, with its validated parameters. |
| Invariant | INV-002, INV-005 |
| Recovery condition | After resume, the catch-up policy creates the eligible runs, and the retried manual request returns the existing run. |
| Validation | Pause between a scheduler's read and its commit, resume across several missed intervals, and replay the manual request. |

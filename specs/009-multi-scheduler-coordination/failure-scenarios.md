# Failure scenarios — Multi-Scheduler Coordination

| Initial state and fault | Expected observation | Invariant | Recovery condition | Human validation |
| --- | --- | --- | --- | --- |
| A JVM-local lock protects a counter, then two scheduler JVMs race on the shared resource. | Reproduce the overcommit in the throwaway baseline. | Motivates INV-005 | Replace local authority for this decision and rerun the same schedule. | Compare identical races with threads versus independent processes. |
| One claimant updates a candidate while another reserves a different candidate from the same pool. | No committed overcommit even with distinct work identities. | INV-005 | Capacity frees or an alternative candidate fits. | Use two connections and independent committed-state observation. |
| Scheduler exits after admission commits, before pickup or notification. | Durable work remains discoverable, with one reservation. | INV-006 | Another scheduler can access PostgreSQL. | Contrast exit before commit and after commit. |
| Local pickup and cancellation race. Completion or timeout is replayed after release. | Winner is attributable and capacity changes once. | INV-004, INV-005 | An authorized transition resolves work and reservation. | Count releases across duplicate and contradictory reports. |
| Contending transactions deadlock or wait past budget, or DB restarts. | Complete commit or rollback, bounded delay and safe recovery. | INV-005, INV-008 | Authority returns and a retry can rerun from current facts. | Exercise lock order, pool pressure and bounded retry while checking capacities. |
| A full pool holds the top `LIMIT n` priority candidates; an idle pool has one lower-priority task. | The lower-priority admissible task is still admitted within the documented bound. | INV-008 | Candidate selection excludes inadmissible work or pages past it. | Regression test from T004 with recorded maximum wait. |
| The elected leader's connection is terminated or its JVM is paused past its lease, then resumes. | At most one term commits scheduling decisions; the old leader's decisions are rejected. | INV-007 | New leader holds a strictly newer term. | Kill the backend with `pg_terminate_backend` and use `SIGSTOP`/`SIGCONT`, then inspect committed decisions by term. |
| Scheduler stops communicating after claim and liveness is uncertain. | Unresolved ownership is visible and safe. | INV-007 | Confirm local exit or defer to the SPEC-011 ownership protocol. | Pause a process and distinguish a pause from a verified kill. |

[Invariant definitions](../../docs/architecture/INVARIANTS.md).

# Failure Scenarios — Deferrable Tasks and Trigger Engine

Scenarios describe proposed behavior and evidence. Use controlled interleavings, record what is observable on each side of the failure, and verify recovery independently. For project-wide assumptions, see the [failure model](../../docs/architecture/FAILURE_MODEL.md).

## FS-001 — Crash in registration window

| Stage | Scenario |
| --- | --- |
| Initial state | The worker submits valid deferral evidence and is still authorized. |
| Failure point | The service or triggerer stops just before or after durable acceptance. The worker loses the result. |
| Observable outcome | The system can distinguish pending acceptance from committed wait by re-observing authority. A committed wait survives. |
| Invariant | INV-001, INV-004, INV-005 |
| Recovery condition | A healthy participant reconciles the registration and old execution resources within the supported lifecycle. |
| Validation | Pause at request, commit, and registration observation points, then restart and inspect durable intent and reservation. |

## FS-002 — Two observers report the same wake

| Stage | Scenario |
| --- | --- |
| Initial state | A current wait has become satisfied and two triggerers perceive evidence. |
| Failure point | Both submit reports; one retries after its acknowledgement is lost. |
| Observable outcome | One authoritative decision and one logical resume intent survive. |
| Invariant | INV-002, INV-005 |
| Recovery condition | A replay finds the committed outcome, and the scheduler rediscovers resume intent. |
| Validation | Use independent participants and replay after restarting the winner. |

## FS-003 — Wake races cancellation and deadline

| Stage | Scenario |
| --- | --- |
| Initial state | An active registration is about to expire or the run is canceled. |
| Failure point | An authorized wake arrives during cancellation or after the deadline, including a previous-generation wake. |
| Observable outcome | Exactly one allowed outcome is visible and superseded or expired waits cannot revive. |
| Invariant | INV-002, INV-003 |
| Recovery condition | The observer learns the recorded decision and terminal state remains consistent. |
| Validation | Drive an authoritative controlled clock across expiry, force both cancellation orders, and vary generation. |

## FS-004 — Resumption is not admission

| Stage | Scenario |
| --- | --- |
| Initial state | An accepted wake has no remaining execution capacity. |
| Failure point | Worker report from the retired owner arrives while the new admission cannot proceed. |
| Observable outcome | The old owner cannot finish the task and the new intent remains eligible for scheduling after resources free. |
| Invariant | INV-003, INV-004, INV-005 |
| Recovery condition | Available capacity and a healthy scheduler allow ordinary re-admission. |
| Validation | Exhaust task weight and execution slots, deliver stale completion, then release capacity. |

## FS-005 — Slow or failed external source

| Stage | Scenario |
| --- | --- |
| Initial state | A backlog of report tasks awaits one dependency. |
| Failure point | Probe latency grows, requests time out or a triggerer restarts with in-flight work. |
| Observable outcome | Probe limits and expiry remain observable. Healthy waits are not erased and unsupported evidence is rejected. |
| Invariant | INV-002, INV-004, INV-005 |
| Recovery condition | Deadline decisions proceed; recoverable probes resume when the provider is healthy. |
| Validation | Use a controlled slow endpoint and count in-flight requests/rate before failure, during overload and after recovery. |

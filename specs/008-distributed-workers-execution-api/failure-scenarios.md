# Failure scenarios — Distributed Workers and Execution API

| Initial state and fault | Observable outcome | Invariant | Recovery condition | Human validation |
| --- | --- | --- | --- | --- |
| Assignment commits; acknowledgement is lost before worker records it. | Replaying the operation reconciles the assignment without admitting another owner. | INV-006, INV-007 | Authority returns or policy expires the old claim. | Distinguish commit and rollback histories with identical missing responses. |
| A holds epoch 41. A pauses, misses renewal; B receives epoch 42. | A cannot mutate state or release B's reservation. A may still execute. | INV-005, INV-007 | B completes or its lease path resolves it. | Delay A's renewal and completion past B's assignment. Race renewal and expiry independently. |
| B's report commits and reply is lost. | Exact replay returns known evidence. Different payload for same logical operation is observable conflict. | INV-004, INV-006 | Caller sees durable report result. | Send repeated, reordered and conflicting reports. Inspect successor count independently. |
| Email/payment stub commits; worker dies before authoritative result. | Logical task recovery sees uncertain effect. Downstream support decides dedupe. | INV-011 | Cooperative idempotency lookup or operator reconciliation. | Run the same histories against cooperative and non-cooperative stubs. |
| DB restarts or connection budget is exhausted mid-request. | Bounded failure or uncertainty. No claim is fabricated and the pool can recover. | INV-006, INV-008 | DB/pool available again and callers reconcile. | Record healthy follow-up requests, pool evidence and durable state. |
| A draining worker has an unresponsive operation. | New claims stop. Waiting is bounded and unobserved exit remains uncertain. | INV-008, INV-011 | Confirm exit or expire authority and reconcile per policy. | Compare normal and interrupted drain with actual process observations. |
| Worker credential is valid for a different worker or assignment. | Unauthorized report leaves state and reservations unchanged. | INV-007 | Authorized caller and scope established. | Exercise wrong identity, scope and version without disclosing live secrets. |

[Invariant definitions](../../docs/architecture/INVARIANTS.md).

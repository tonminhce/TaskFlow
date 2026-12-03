# Behavioral contract — Worker execution

The protocol names are conceptual. Define request/response encoding, version and authentication with a narrowly scoped worker identity. Database authority remains inside the control plane.

| Operation | Expected result | Race or uncertainty |
| --- | --- | --- |
| Claim admitted work | An authorized worker gets an assignment with stable work/attempt context, current ownership epoch and documented lease bounds, or a bounded no-work/refusal response. | Lost acknowledgement is reconciled by operation identity. Historical assignment evidence after revocation or expiry conveys no permission to start. |
| Report start or liveness | Record a start or valid renewal in current ownership scope with documented results for duplicates. | A stale or expired request cannot revive ownership. A committed cancellation before authorization prevents a new start. A start authorized first can race with later cancellation and may require cooperative stop. |
| Report outcome | Acknowledged outcome is durable. The same logical request with the same intent can return previously recorded evidence. | Same identity with different intent conflicts. Stale mutation never overrides newer epoch or releases its capacity. |
| Request drain or observe health | No new assignments for a draining worker, with observable handling of current work and a bounded shutdown wait. | Health, readiness, loss of contact, timeout and observed process exit remain distinct. |

Only the component that validates an ownership epoch is fenced by it. External APIs and artifact storage use explicit idempotency, conditional validation or reconciliation contracts. [Failure model](../../../docs/architecture/FAILURE_MODEL.md) · [Invariants](../../../docs/architecture/INVARIANTS.md).

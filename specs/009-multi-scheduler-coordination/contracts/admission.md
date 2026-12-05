# Behavioral contract — Global admission and claims

| Decision | Authority and observable postcondition | Boundary |
| --- | --- | --- |
| Eligibility | Current dependency and lifecycle facts permit logical work. | A logical decision consumes no capacity. |
| Reservation and publication | A successful commit makes the work discoverable and reserves all required weights. | Rolled-back and deferred admissions publish no executable work or outstanding reservation. |
| Claim | One claimant has current authority to pick up the durable item. Competing claimants can observe refusal or no claim. | Start and completion are separate evidence. |
| Release | One authoritative end of a reservation changes its accounting once. | A duplicate, rejected or stale report has no second release effect. Logical reservations and physical resources are different. |
| Uncertain ownership | A lost report is resolved by authority and policy, and unresolved claims are observable. | Independent JVM disappearance only proves loss of contact. SPEC-011 provides leases and epoch authority for remote workers. |

Shared bounds, work identities, transaction checks, reservation representation and lock ordering are maintainer design. [Invariants](../../../docs/architecture/INVARIANTS.md) · [Failure scenarios](../failure-scenarios.md).

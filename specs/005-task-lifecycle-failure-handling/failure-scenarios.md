# Controlled failure timelines — SPEC-005

Every scenario is a task/test prompt for the maintainer. Record the observed operation order and the evidence that no participant is still pending.

| Initial state | Failure or race point | Observable behavior | Invariant | Recovery condition | Validation method |
| --- | --- | --- | --- | --- | --- |
| Body start pending, operation accepted | Cancel and start compete. | Cancellation first prevents the body. Start first allows interruption request and actual exit observation. | INV-001, INV-002, INV-003 | Other eligible work progresses once the local slot can safely be released. | Control both observed orderings and track body calls and exit. |
| Body started, deadline exists | Completion arrives just before, at, or after expiry. | Early attempt terminal result stands. At the boundary, still-undecided success is late and timeout holds. | INV-001 | Policy either settles or waits for prior body exit and delay to retry. | Use controllable elapsed time and compare timestamp evidence with observed decision. |
| Attempt timeout or cancellation committed | Body ignores interruption and later returns. | Logical result stable, reservation held while activity continues, release once upon exit. | INV-002 | Finite observation can expire until physical progress occurs. | Hold body using a gate, replay prior result and confirm bounded observation plus cleanup. |
| Retry delayed or eligible | Run cancellation races with retry admission. | A new start after the cancellation boundary is prohibited. Earlier terminal records remain. | INV-001, INV-003 | Run settles all instances and actual exits independently. | Execute both race orders with two distinct attempt identities. |
| Split decision selected one report branch | Duplicate result or failed alternate branch signal arrives later. | Accepted route and skipped entries remain stable; join readiness follows final outcomes. | INV-001, INV-004 | Authorized join starts once when its rule is fulfilled. | Replay decision and exercise at least one skip-tolerant and strict join. |

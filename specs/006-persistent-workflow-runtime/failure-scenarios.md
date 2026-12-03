# Failure scenarios — Persistent Workflow Runtime

| Initial state and failure point | Observable result | Invariant | Recovery condition | Human validation |
| --- | --- | --- | --- | --- |
| Attempt exists. JVM exits before issuing the terminal transition's commit. | Prior committed state remains intact. | INV-004 | Runtime rereads and evaluates replay policy. | Independently inspect persisted outcome at a controlled pre-commit barrier. |
| Completion commits. JVM dies before notifying successor. | Completion survives and downstream work is discoverable after restart. | INV-006 | Database available and reconciliation runs. | Compare independently observed commits and successor counts. |
| Database either commits or aborts, and reply is lost. | Both histories initially appear uncertain. Reread or equivalent replay resolves authority. | INV-006 | Original logical transition identifiable. | Contrast the two histories with identical client-visible failure. |
| External payment stub succeeds. Worker JVM dies before recording success. | Engine can flag an unknown effect. | INV-011 | Cooperating system or operator reconciles effect. | Compare operation identities and count logical outcomes versus stub calls. |
| Database restarts with borrowed connections, or pool is exhausted. | Bounded observable wait or fault, followed by a documented recovery. | INV-008 | Authority and capacity available again. | Inspect borrowed connections, durable history and reuse after recovery. |

[Invariant definitions](../../docs/architecture/INVARIANTS.md).

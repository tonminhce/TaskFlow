# FlowEngine failure model

Separate process-local safety, durable metadata correctness and external effect
guarantees. A network response describes a caller's observation. Authority must
be established from committed state, an externally validated operation, or
direct evidence about body/process exit. [Invariants](INVARIANTS.md).

## Assumptions by stage

- A single Java process may stop without an exit hook. Local correctness
  assumes the JVM remains running and participants get execution time. Local
  interruption is cooperative. A timeout can stop a wait before work exits.
- PostgreSQL stages assume one writable authority and declared durable storage
  settings. Database restart, conflict, pool exhaustion and deadlock can
  prevent progress. Backups, replica promotion and replication lag are separate
  experiments. A promotion that loses committed ownership history cannot
  establish safe epoch ordering without reconciliation.
- Distributed stages assume processes are non-Byzantine, requests are scoped
  and authenticated, and the network may delay, reorder, drop or duplicate
  requests and responses. Heartbeat loss may mean pause, overload, process
  failure or partition. Clock jumps and skew affect time-based decisions.
  Document which clock is authoritative for expiry and which elapsed-time
  source bounds local calls.
- Eventually connected, sufficiently resourced participants can reconsider
  eligible recoverable work. A permanent partition, permanently unresponsive
  task or unknown external effect awaiting a decision can block progress.
  Recovery objectives must be stated against a workload and fault.

## Failure windows and validation

| Initial state and injected fault | Observable result | Invariant | Recovery condition and validation |
| --- | --- | --- | --- |
| Local pool full; concurrent submitter and worker stop. | Rejection is visible, and accepted work has the documented fate. | INV-001 | Reopen capacity in a separate run and account for all tasks. Observe actual worker exit. |
| Start/cancel or success/timeout race. | One authoritative outcome, with separately observed execution exit. | INV-004 | Control the interleavings; verify terminal history, capacity and retry classification. |
| JVM exits before issuing commit or immediately after the database commits. | The pre-request case leaves the prior state. The post-commit case retains history and recoverable work. | INV-006, INV-008 | Restart DB/runtime as required; compare from independent authority and drop a local notification. |
| Two schedulers compete over different candidates or same claim; DB deadlock, restart or pool exhaustion occurs. | Safe commit or rollback, bounded and observable waits, no overbooking. | INV-005, INV-007 | Recover when authority and eligible capacity return. Capture both transaction timelines. |
| Assignment or completion reply is lost, or duplicate report arrives late. | Caller sees uncertainty, equivalent replay converges, readiness and release change once. | INV-004–007 | Reconcile operation identity against durable result. Exercise ambiguous commit and divergent intent. |
| A owns epoch 41, pauses or partitions, B gets epoch 42, A resumes. | A's late mutations are rejected, though it may still execute a body. | INV-007, INV-011 | Resolve outcome through current authority. Count actual workload effects separately from metadata. |
| Downtime crosses DST change or a requested backfill spans versions. | Deterministic interval identity and selected immutable version remain visible. | INV-003, INV-009 | Recover bounded missed work. Test both offset alternatives and repeated requests. |
| JVM fails during staged expansion of a large frozen mapping. | Incomplete materialization is visible. Replay creates no duplicate logical membership or early final aggregation. | INV-009 | Resume with a pinned source and distinct membership. Lose replies at more than one progress point. |
| Restart between entering a deferred state and trigger registration; duplicate event after cancellation. | Recoverable wait remains discoverable. An obsolete wake-up cannot reschedule it. | INV-007–009 | Reconcile wait authority. Test registration, wake-up and cancellation in separate orders. |
| Writer publishes or partly writes artifact, then fails before metadata update. | Readers see no partial ready data. A complete unreferenced object is reconcilable. | INV-010 | Verify integrity and cleanup under retention rules while preserving reachable objects. |
| A candidate cache loses data or a broker redelivers old events (SPEC-018). | PostgreSQL remains authoritative. Exposed freshness is within the approved contract. | INV-006, INV-012 | Replay or reconstruct derived state when service returns. Trace it in the SPEC-018 evaluation, and test it in production only if adopted. |

## Effect reconciliation exercises

| Effect | Engine guarantee | Required downstream cooperation | Residual uncertainty and recovery |
| --- | --- | --- | --- |
| Email sent before worker crash | One recorded logical outcome; body can run again. | Stable message identity and delivery lookup, where offered. | If delivery status is unknowable, operator or task policy accepts duplicate risk or stops replay. |
| Payment API times out | Attempt and report history support investigation. | Stable idempotency key, conflict handling for divergent intent, and status lookup. | Reconcile the outcome before issuing a new logical charge when the endpoint cannot deduplicate. |
| Data object written before metadata commit | Ready metadata follows the publication and integrity contract. | Storage integrity and conditional publication behavior, if selected. | Distinguish an orphan from a reachable artifact before cleanup. |
| Completion reply missing | The authoritative transition can be queried or replayed under the same operation identity. | Caller retains request identity; report API compares intent. | Retry may observe a prior result or a conflict. It cannot establish whether arbitrary external effects occurred. |

Use synthetic effects for validation. See SPEC-008, SPEC-011 and SPEC-012 for precise failure tasks and
the [review protocol](../reviews/README.md) for evidence expectations.

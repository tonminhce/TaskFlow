# Failure Scenarios — Task Data Passing and Artifact Storage

Scenarios describe proposed behavior and evidence. Use controlled interleavings, record what is observable on each side of the failure, and verify recovery independently. For project-wide assumptions, see the [failure model](../../docs/architecture/FAILURE_MODEL.md).

## FS-001 — Interrupted large write

| Stage | Scenario |
| --- | --- |
| Initial state | A worker is streaming a multi-gigabyte input to a candidate artifact. |
| Failure point | Cancellation, disk pressure or disconnect interrupts before verification and physical finalization. |
| Observable outcome | A partial object cannot be bound; failure is observable and resource budgets remain enforced. |
| Invariant | INV-001, INV-004, INV-005 |
| Recovery condition | A fresh authorized attempt can proceed and an orphan candidate is reconciled or safely retained. |
| Validation | Interrupt a slow stream while measuring open handles, bytes and staged storage observations. |

## FS-002 — Physical finalization without metadata acknowledgement

| Stage | Scenario |
| --- | --- |
| Initial state | Validated physical bytes have become available but the output binding is uncertain. |
| Failure point | Process stops before metadata commit or after the commit and before the caller sees acknowledgement. |
| Observable outcome | Ordinary access follows committed reference authority. Matching retries recover an accepted reference or observe the absence of one. |
| Invariant | INV-001, INV-002, INV-005 |
| Recovery condition | A later process reconciles bytes with actual authoritative binding and performs bounded cleanup where safe. |
| Validation | Inject stoppage in both orders and compare physical and metadata snapshots, then exercise compatible replay. |

## FS-003 — Stale output clashes with accepted bytes

| Stage | Scenario |
| --- | --- |
| Initial state | A new attempt owns publication and has committed a reference. |
| Failure point | A retired owner attempts to publish different bytes for the same logical output. |
| Observable outcome | Authoritative reference and bytes remain unchanged and stale/conflicting outcome is explicit. |
| Invariant | INV-001, INV-002 |
| Recovery condition | The accepted output remains readable from a compatible worker; old bytes remain orphan candidates. |
| Validation | Race stale and current ownership at both physical and metadata operations and independently verify byte identity. |

## FS-004 — Cleanup competes with active operations

| Stage | Scenario |
| --- | --- |
| Initial state | At least one protected reference/reader or in-flight publication exists and expired candidates are available. |
| Failure point | Retention starts while access is active or maintenance dies halfway through retirement. |
| Observable outcome | Active protected operations remain valid, and uncertain/unreferenced bytes are handled using the declared retention policy. |
| Invariant | INV-001, INV-003, INV-005 |
| Recovery condition | Rerun maintenance against authoritative references and show bounded work and consistent history. |
| Validation | Race retention with guarded readers and publication, and inspect status and storage after restart. |

## FS-005 — Quotas or integrity fail during consumption

| Stage | Scenario |
| --- | --- |
| Initial state | A worker resolves an artifact under a size and storage-scope contract. |
| Failure point | The FS is inaccessible, the stream is corrupted, or a compressed file expands beyond its budget. |
| Observable outcome | Read fails explicitly; partial consumption is never accepted as verified. |
| Invariant | INV-001, INV-003, INV-004 |
| Recovery condition | Operator can diagnose transient storage unavailability, corruption or a permanent incompatibility and decide on retry/recovery. |
| Validation | Include distinct missing data, digest mismatch, cross-scope and compressed oversized fixtures. |

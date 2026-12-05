# Failure Scenarios — Dynamic Task Mapping

Scenarios describe proposed behavior and evidence. Use controlled interleavings, record what is observable on each side of the failure, and verify recovery independently. For project-wide assumptions, see the [failure model](../../docs/architecture/FAILURE_MODEL.md).

## FS-001 — Manifest replay with a conflict

| Stage | Scenario |
| --- | --- |
| Initial state | One authoritative manifest is already accepted. |
| Failure point | An upstream retry proposes descriptors with overlapping stable keys but new content or order. |
| Observable outcome | A compatible replay preserves the same identity and a semantic conflict is explicit. |
| Invariant | INV-001, INV-003 |
| Recovery condition | Operator re-observes stored manifest or starts a separately identified run. |
| Validation | Submit identical, reordered according to declared semantics, and conflicting inputs. |

## FS-002 — Scheduler dies during staging

| Stage | Scenario |
| --- | --- |
| Initial state | The mapper committed some bounded materialization progress. |
| Failure point | The scheduler stops before acknowledging progress or publishing complete membership. |
| Observable outcome | No staged work becomes runnable, and recovered expansion resumes to exact membership. |
| Invariant | INV-002, INV-003, INV-005 |
| Recovery condition | A surviving or restarted scheduler observes authoritative progress and finishes. |
| Validation | Terminate between at least two batch commits and before publication. Inspect eligibility and independently count member identities. |

## FS-003 — Large groups compete near saturation

| Stage | Scenario |
| --- | --- |
| Initial state | Two mapping groups and ordinary work share a pool. |
| Failure point | A large manifest arrives as the pool and worker slot limits are near saturation. |
| Observable outcome | Pending work stays bounded and only valid reservations occupy capacity. |
| Invariant | INV-004, INV-005 |
| Recovery condition | Available capacity is served according to the approved admission policy after relief. |
| Validation | Measure configured per-pass budgets, resource use, and progress, with a saturated worker returning. |

## FS-004 — Stale completion during partial retry

| Stage | Scenario |
| --- | --- |
| Initial state | One mapped Task Instance needs a new attempt while siblings have terminal success. |
| Failure point | The previous epoch reports a result after retry or run cancellation. |
| Observable outcome | Old completion cannot overwrite the new result, rewrite siblings, or double release. |
| Invariant | INV-003, INV-004 |
| Recovery condition | The current attempt follows ordinary lifecycle and the group can reach a final decision. |
| Validation | Replay stale reports, cancel during retry, inspect per-item histories and aggregate readiness. |

## FS-005 — Empty or terminal partial group

| Stage | Scenario |
| --- | --- |
| Initial state | A sealed group has zero members, or a required member cannot succeed. |
| Failure point | Downstream reevaluation receives duplicate events or inconsistent timing. |
| Observable outcome | The defined empty or failed policy is observable without indefinite wait or duplicate logical reduction admission. |
| Invariant | INV-002, INV-005 |
| Recovery condition | Ordinary scheduler re-evaluation realizes the documented downstream decision. |
| Validation | Use empty and permanently failed fixtures, with duplicated and reordered completion observations. |

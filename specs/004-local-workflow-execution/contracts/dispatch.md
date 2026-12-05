# Local execution contract — SPEC-004

| Observation | Scheduler responsibilities | Executor responsibilities |
| --- | --- | --- |
| Logical candidate is ready | Decide eligibility for the in-run task. Keep a candidate attributable while admission is contested. | Report bounded available capacity or explicit refusal. |
| Temporarily refused | Retain eligible state with no accepted Execution Attempt. Make progress when capacity returns subject to runtime progress assumptions. | Invoke no body. Distinguish temporary saturation from closure and permanent refusal. |
| Accepted | Own one accountable Execution Attempt and correlate an outcome that may precede the accepting response. | Execute the body at most once and expose attributable start/outcome evidence. |
| Permanent pre-start failure | Set a visible unsuccessful Task Instance disposition with submission cause. | State that acceptance did not occur. With no ownership transfer, no body may run. |
| Outcome observed | Apply one terminal decision to the identified attempt, settle dependents, and account for body exit before releasing the owned execution slot. | Correlate report and exit evidence with the accepted identity. Repeated observations may arrive and must not commit a second outcome. |
| Runtime begins graceful closure | Close admission for new Workflow Runs. Continue coordinating runs already accepted, including later dispatch within those runs. | Accept internal runnable work of grandfathered runs while draining them, then release resources at final runtime closure. |

The existing feature operates in one JVM with known local publication or refusal. Process death loses this state. See [SPEC-005](../../005-task-lifecycle-failure-handling/spec.md) for timeout and cancellation, [SPEC-006](../../006-execution-isolation-supervision/spec.md) for a portable port, and [requirements](../spec.md#requirements) for the local admission and outcome limits.

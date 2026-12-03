# Observable lifecycle contract — SPEC-004

The table describes permitted observable transitions. The maintainer chooses concrete representations, operation boundaries, and code.

| Scope and starting situation | Observable condition | Permitted disposition and evidence |
| --- | --- | --- |
| Eligible Task Instance, no new attempt accepted | Temporary refusal | Remains eligible until admissible or cancelled. No accepted attempt history entry. |
| Eligible Task Instance, no accepted attempt | Permanent refusal with no possible body | Visible Task Instance failure with refusal evidence. No successful start is inferred. |
| Accepted attempt, body has not yet started | Task or run cancellation wins | Record cancellation and a decision that the body did not start. Release admission once this is justified. |
| Accepted, eligible body | Start wins permission | Observe execution begin. Establish the attempt's elapsed deadline relative to start. |
| Active undecided attempt | Valid outcome commits before deadline | Record success or failure once. A retryable failure can lead to Task Instance retry-wait. |
| Active undecided attempt | Deadline reached before any earlier decision | Record timeout and request cooperative interruption. A qualifying timeout may lead to Task Instance retry-wait. |
| Active undecided attempt | Cancellation wins before a deadline or earlier completion decides outcome | Record cancellation and request cooperative interruption. A body that ignores the request remains occupied and may still perform effects. |
| Terminal attempt result while body may remain active | Late or duplicate result, cancellation, deadline notification | Preserve prior result. Apply body-exit evidence at most once and independently of outcome selection. |
| Task Instance retry-wait | Earliest retry time reached and prior body has exited, with run and task still open | A distinct attempt can go through admission. A cancelled run suppresses it. |
| Pending Task Instance | Branch skip, impossible prerequisites, or accepted cancellation | Observe a terminal no-body disposition scoped to this instance. |

The deadline comparison uses the authoritative elapsed time at decision. A valid terminal decision committed before the deadline stands. At the deadline, an undecided normal completion is late. A cancellation request arriving at or after expiry still closes a cancelled scope to future work, without relabeling an already terminal attempt. Logical Task Instance cancellation suppresses remaining retries; it never reinterprets completed ancestor or attempt records.

A Workflow Run settles after all Task Instances have terminal dispositions. An accepted run cancellation before the run's terminal decision yields a cancelled run result, preserving prior failures and outcomes. Without that decision, any required failed, upstream-blocked or individually cancelled task makes the run unsuccessful. A run whose tasks all succeeded or were deliberately skipped can be successful. Logical run closure may coexist with an active body; runtime drain requires accounted physical exit. [Trigger rules](trigger-rules.md) · [Failure timelines](../failure-scenarios.md).

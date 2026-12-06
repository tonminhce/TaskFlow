# Conceptual Data Model — Timetables, Scheduling, and Backfill

Concepts describe the public design problem, independent of classes or table layout. A stable schedule lane is distinct from each effective-dated version.

| Concept | Role | Identity, constraints, and ownership |
| --- | --- | --- |
| Schedule lane | Stable logical recurring series for a Workflow Definition. | Workflow-scoped identity is stable across schedule revisions. Separate lanes have distinct intentional occurrence streams. |
| Schedule revision | Effective-dated timing policy, with recurrence, zone and cutover semantics. | An occurrence uses one applicable immutable revision and resolved interval. A fixed schedule uses elapsed duration. A local schedule handles valid offsets explicitly. |
| Timed occurrence | Data interval, logical date and earliest due instant. | Ordinary uniqueness uses lane and resolved interval. Logical date is the interval start. Eligibility depends on due time and the documented cutover rule. |
| Workflow Run | One realized timed or explicitly replayed execution. | Pins an immutable definition version at creation. Retains per-run and attempt histories. Ordinary and replay runs have distinct identity semantics. |
| Backfill request | Durable historical intent and its progress. | Request identity scopes replay deduplication, recorded bounds, policy, applicable versions, and active-run limit. Progress is recoverable. |
| Asset and asset update | A named data product, and a durable record that a successful task attempt updated it. | An update is committed with the producer's success. Each consumer run records the updates it consumed under the documented coalescing policy. |
| Pause state | Durable operator intent that suspends run creation for a workflow. | Every run creation is ordered against the committed pause point. Pausing never cancels existing runs. |
| Run parameters | Validated, immutable input of one run. | Declared by a parameter schema on the definition version. Validated before the run exists and never changed afterwards. |

## Relationships and lifecycle

- A Workflow Definition can have multiple intentionally independent schedule lanes. Each timed occurrence is owned by one effective schedule revision.
- A timed ordinary run materializes an occurrence with a durable version pin. A replay preserves the same interval semantics and can produce a distinct run within an explicit backfill request.
- Run sources are the timetable, asset updates, backfill requests and manual operator requests. A paused workflow accepts none of the automatic sources.
- Run admission composes the workflow-wide active-run bound, any active backfill request bound, and later task-level weighted resources.

## Compatibility

Compare the final version model and run uniqueness behavior from SPEC-008 and SPEC-009. Validate that existing runs retain their identity and definition pin after new schedule revisions. Record supported IANA zone and TZDB assumptions and make time-zone data changes an explicit compatibility consideration.

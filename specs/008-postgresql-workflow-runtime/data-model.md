# Conceptual model — PostgreSQL Workflow Runtime

The maintainer chooses storage, identities, cardinality representations and Java API.

| Concept | Relationship and evidence |
| --- | --- |
| Workflow definition version | Published definition is immutable for an accepted run. |
| Workflow run | Independently owned runtime history tied to one version and original inputs. |
| Task instance | Belongs to one run and is attributable to one definition within that version. |
| Execution attempt | A stable, inspectable try, with an outcome retained across retries. |
| Transition request and commit | One logical operation can be compared with an earlier observation after an uncertain response. |
| Work indication | Committed facts sufficient to recover actionable work. Its physical representation is a design exercise. |

Use the [master terminology](../../docs/MASTER_SPEC.md#terminology) and [correctness properties](../../docs/architecture/INVARIANTS.md) during review.

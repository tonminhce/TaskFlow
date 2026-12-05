# Conceptual Data Model — Task Data Passing and Artifact Storage

The following is a conceptual storage model. Reference and physical identity serve different purposes. Physical state alone cannot authorize an output.

| Concept | Role | Identity, constraints, and ownership |
| --- | --- | --- |
| Task output | Small typed value passed to downstream tasks (FR-007). | Identified by run, task instance, attempt and key. Size-limited, attempt-scoped, published only by the current owner. |
| Type descriptor | Declared type of a task input or output (FR-008). | Drawn from a supported vocabulary, stored with the definition, compared at wiring validation and read-back. |
| Artifact Reference | Opaque pointer plus integrity, format and length information. | Associated with a run-scoped output, immutable after binding, and resolvable only in a declared storage scope. |
| Physical artifact | Bytes independently held by a file-backed storage adapter. | Prepared bytes are complete under the documented storage conditions. Identity cannot be reused for different published bytes. |
| Publication intent | Request to associate one validated artifact with an authorized execution outcome. | For a specific Task Instance output and current ownership. Replaying compatible evidence re-observes the binding or rejects stale authority. |
| Staging object | Temporary physical data owned by a write attempt. | Never a successful published reference. Finalized-but-unbound bytes may remain after uncertain acceptance. |
| Retention decision | Operator-visible lifecycle eligibility for cleanup or retirement. | Distinguishes protected reads, writes and live references from objects no longer owed. |

## Relationships and lifecycle

- A Task Instance output can name an Artifact Reference associated with immutable published bytes. Multiple separate output generations require explicit new identities.
- File-backed staging, validation, and physical finalization precede logical visibility under current authorized ownership.
- A byte location can exist without a logical reference, and maintenance protects live metadata and read/write activity in its supported scope.

## Compatibility

Check predecessor task output and authority contracts. Preserve honors of prior references and schema compatibility across version rollouts. Establish filesystem provider behavior and process placement before promising restoration of published bytes.

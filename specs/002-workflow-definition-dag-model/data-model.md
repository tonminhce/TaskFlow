# Conceptual model — SPEC-002

| Concept | Identity and authority | Required distinctions |
| --- | --- | --- |
| Workflow Definition | Author assigns a stable identity within a documented authoring namespace. | Can have multiple versions. Identity equality and content equality answer different questions. |
| Workflow Definition version | Definition identity plus version identify one accepted immutable snapshot. A future catalog decides persistence and registration policy. | Version identity is distinct from manifest format revision and creation order. |
| Task Definition | Task identifier scoped to the frozen definition version. | Configuration is declarative. Accepted versions expose deeply immutable visible content, including supported nested values. |
| Task Dependency | Directed prerequisite relationship between two different members of one version. | Duplicate relationship, self-reference and missing endpoint reject the snapshot. |
| Task kind | Closed set of kinds, each with its own configuration and validation rules. | Adding a kind must be detectable at every place that handles kinds (T005). |
| Read model | Precomputed or on-demand structural indexes of a frozen version. | Internal representation, invisible to callers. Answers FR-005 queries. |

A draft may be mutable; an accepted snapshot remains observationally stable. The maintainer designs the equality contract, immutability representation, identifier normalization and supported types before implementation. Record which operations can distinguish two versions with equal structural content.

See [requirements](spec.md#requirements) and [graph and identity evidence](tasks.md).

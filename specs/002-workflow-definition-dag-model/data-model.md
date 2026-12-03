# Conceptual model — SPEC-002

| Concept | Identity and authority | Required distinctions |
| --- | --- | --- |
| Workflow Definition | Author assigns a stable identity within a documented authoring namespace. | Can have multiple versions. Identity equality and content equality answer different questions. |
| Workflow Definition version | Definition identity plus version identify one accepted immutable snapshot. A future catalog decides persistence and registration policy. | Version identity is distinct from manifest format revision and creation order. |
| Task Definition | Task identifier scoped to the frozen definition version. | Configuration is declarative. Accepted versions expose deeply immutable visible content, including supported nested values. |
| Task Dependency | Directed prerequisite relationship between two different members of one version. | Duplicate relationship, self-reference and missing endpoint reject the snapshot. A typed wire may also bind a compatible producer output. |
| Manifest | Exchange representation with a supported format revision and definition version. | Carries reconstructible declarative values. Import may validate content and wiring. Loading a manifest does not run a task. |

A draft may be mutable; an accepted snapshot remains observationally stable. The maintainer designs the equality contract, immutability representation, identifier normalization and supported types before implementation. Record which operations can distinguish two versions with equal structural content.

See [requirements](spec.md#requirements) and [graph and identity evidence](tasks.md).

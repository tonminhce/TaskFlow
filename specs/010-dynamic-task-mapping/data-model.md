# Conceptual Data Model — Dynamic Task Mapping

The model describes conceptual identity and authorization. Definition-time mapping and runtime membership have different owners.

| Concept | Role | Identity, constraints, and ownership |
| --- | --- | --- |
| Mapping node | Definition-time placeholder for one supported expansion level. | Scoped to a Workflow Definition Version and mapped runtime group. |
| Frozen manifest | Stable input descriptor membership, verified order, and descriptor revision or identity. | Scoped to a run and mapping node. Deliberate re-expansion with contradictory content is a conflict. |
| Expansion group | Durable progress, expected membership and publication outcome. | One group per Workflow Run and mapping node. The seal is the visibility boundary. |
| Mapped Task Instance | Execution identity for one member of the group. | Scoped by Workflow Run, mapping node, and stable member identity. It owns independent attempt history. |
| Reduction input | Summary or paginated observations over published mapped results. | Scoped to one group and its output policy. Readiness depends on the committed membership, not an estimated final count. |

## Relationships and lifecycle

- A Workflow Run pins the Workflow Definition Version containing a mapping node. The expansion group exists only for that run and node.
- Membership publication authorizes ordinary readiness evaluation for child Task Instances. Execution Attempt and worker ownership follow the existing lifecycle.
- The reduction consumes only its own group's published membership and the outcomes allowed by its declared reduction policy.

## Compatibility

Confirm how predecessor Workflow Runs resolve retryability, cancellation and downstream failure. Align mapped identifiers with the existing API’s backward compatibility and preserve non-mapped run behavior unchanged.

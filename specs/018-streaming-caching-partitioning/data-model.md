# Conceptual Data Model — Partitioning, Streaming and Caching Evaluation

These concepts support evaluation and ADR boundaries. A candidate is evidence and a potential observable contract, with no implied schema or configuration.

| Concept | Role | Identity, constraints, and ownership |
| --- | --- | --- |
| Evidence intake | One measurable bottleneck or testable unmet capability. | Records baseline, workload, target/required semantics, ownership and explicit option to stop. |
| Lifecycle event candidate | Conceptual durable fact for downstream consumers to replay. | Identity originates from an authoritative transition and is independent of delivery and consumer progress. |
| Cache projection candidate | Non-authoritative read-only view for diagnostics or dashboard access. | Staleness and fallback are explicit and the source remains authoritative. Recreated state may omit uncertain or expired entries. |
| Non-authoritative consumer or projection observer | Independent participant reading external or derived state. | Replays, credentials, visibility and progress semantics are outside task execution authority. |
| Decision record | Proposed adoption, deferral or retention of baseline. | Insufficient evidence does not authorize deployment. Accepted ADR and future specification would govern an adoption. |

## Relationships and lifecycle

- A candidate event can represent a committed authoritative transition. Broker, relay and consumer states may diverge from that transition.
- A cache projection has bounded, declared freshness and can be rebuilt from approved sources when data remain accessible.
- Decision records tie proposed technology to the evidence and failure analysis. Maintainer approval and later scope are separate from a recommendation.

## Compatibility

Use exact currently deployed versions and actual traffic/functional need when considering an isolated evaluation. Preserve APIs and authoritative Workflow Run/Task Instance behavior. Document rollout and rollback only for an adopted scope.

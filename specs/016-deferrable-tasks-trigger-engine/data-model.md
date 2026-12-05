# Conceptual Data Model — Deferrable Tasks and Trigger Engine

Deferral captures intent and lifecycle ownership without preserving the old execution stack. Deadline and generation arbitrate independent observations.

| Concept | Role | Identity, constraints, and ownership |
| --- | --- | --- |
| Wait registration | Durable intent for a particular Task Instance to await a condition. | Scoped by task and generation. Carries trigger definition/correlation, a deadline, resume intent and its authoritative decision ownership. |
| Trigger description | Validated request for a known small observation operation. | Allowed kinds and authorized source parameters are bounded. Retries must be able to re-observe or replay evidence. |
| Trigger observation | A claim about external evidence or a due-time condition. | Origin, registration generation, decision context, and evidence can be checked. May duplicate, reorder, or arrive after expiry. |
| Resume intent | Durable outcome of a successful wake. | References the same Task Instance and pinned workflow version. Resumed execution follows normal resource and current ownership checks. |
| Probe ownership | Temporary permission to perform or report a bounded trigger probe. | Lifetime is distinct from execution ownership. Duplicate probes are tolerable only within declared safety and resource constraints. |

## Relationships and lifecycle

- A Task Instance can have successive wait registrations. A wait refers to its current generation and records the preceding execution lifecycle boundary.
- A successful wake yields a recoverable resume intent, then ordinary scheduling checks and new execution ownership. A wake alone is not worker admission.
- Timeout and cancellation terminate or transition the logical task according to selected predecessor policies. A later observation cannot revive a prior wait.

## Compatibility

Compare SPEC-011’s execution completion, release and ownership timing and SPEC-015’s run-scoped mapped identity. A new deferral capability must preserve existing task transitions and never silently reinterpret older history.

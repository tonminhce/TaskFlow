# Conceptual model — SPEC-004

| Concept | Identity and owner | Required distinctions |
| --- | --- | --- |
| Workflow Run | Runtime-issued local run identity pinned to an accepted Workflow Definition version. | Each run owns a separate set of Task Instances and its own final disposition. |
| Task Instance | Task Definition applied in one Workflow Run. The scheduler/runtime owns eligibility and disposition. | Logical readiness is distinct from admitted execution. Prerequisite failure can settle a Task Instance without a body. |
| Execution Attempt | One accountable accepted dispatch in this scope. Use an identity that associates a potentially early observation with the later acceptance result. | Temporary and permanent pre-start refusal never produce an accepted Execution Attempt. An admitted attempt can settle exactly once. The accepted attempt identity boundary is extended to history and retries in SPEC-005. |
| Local admission | A run-scoped or execution-scoped resource claim owned by the runtime or declared executor port. | Configured run bound, accepted work limit and executor queue length are independent numbers. |
| Observation | A bounded view of lifecycle progress, related to run, version, task and attempt where applicable. | Diagnostic consumers receive observations without becoming coordination authority. |

Runtime Scheduling decides eligibility and admission. Execution owns body invocation and supplies outcome or exit evidence. The runtime decides which evidence changes Task Instance and Workflow Run state. [Dispatch contract](contracts/dispatch.md).

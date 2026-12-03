# Execution port — SPEC-005

| Observable event | Contract across execution strategies |
| --- | --- |
| Submit | Accept or reject with a distinct closed, saturated, or permanent pre-start reason. Rejecting transfers neither execution ownership nor an implicit task body start. A fast accepted attempt may publish completion before acceptance is observed by the caller. |
| Ownership | One accepted Execution Attempt has at most one body start. Executor and scheduler record which resources each controls. Release of any one reservation is attributable and occurs once under the owning contract. |
| Observe | Correlate result, cause, cancellation request and body exit with the accepted attempt. A repeated observation has no extra authority. The control plane interprets execution evidence and applies logical run and task state. |
| Cancel | Cancellation before start can prevent a body. Cancellation of an active body is cooperative. The result observation and resource/worker lifecycles remain distinct. Acceptance and timeout rules follow SPEC-004. |
| Capacity | Enforce admitted-work, backlog and downstream resource bounds separately. An instance may hold capacity even when its logical result is terminal. Keep temporary resource refusal visible to the scheduler policy through the contract. |
| Execution context | Document the context identifying run and attempt which is valid to read while the workload runs. Data valid only within a scope, context cleanup and interrupt ownership must be preserved on worker reuse. |
| Shutdown or executor failure | Close new acceptance when the runtime's strategy enters final drain. Distinguish completed drain and still-running/dependent resources. Report attributable refusal or failure rather than an unexplained disappearance of accepted work. |

Task code consumes a normal execution context rather than the scheduler's coordination state. In-process outcomes are not recoverable across JVM death. A scheduler configuration can choose a strategy at runtime construction or startup. The exact type signatures, ownership mechanism and instrumentation remain human design decisions. [Local dispatch](../../003-local-workflow-execution/contracts/dispatch.md) · [Lifecycle](../../004-task-lifecycle-failure-handling/contracts/lifecycle.md).

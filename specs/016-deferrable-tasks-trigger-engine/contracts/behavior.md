# Behavioral Contracts — Deferrable Tasks and Trigger Engine

These are observable interactions for SPEC-016. The maintainer will choose public interfaces and storage representation.

## Defer and record intent

**Inputs and authority** Authenticated current execution owner, task/generation identity, authorized trigger description, deadline and resume intent.

**Observable outcomes** Success reflects a committed registration and lifecycle outcome that can be read after acknowledgement loss.

**Failure, replay, or conflict** Retrying the same request returns its accepted semantics or conflict. Competing cancellation and deferral yield a valid committed order.

**Traceability** FR-001, FR-002, FR-005.

## Observe and decide

**Inputs and authority** Authorized provider or trigger ownership with correlated evidence, wait generation and deadline.

**Observable outcomes** One current accepted outcome can trigger resume, cancellation or reported expiry.

**Failure, replay, or conflict** Invalid, stale, duplicated, nonmatching, and too-late observations cannot create extra resume intents.

**Traceability** FR-002, FR-003, FR-006.

## Resume eligible work

**Inputs and authority** A durable accepted resume intent and the same Task Instance identity.

**Observable outcomes** Normal scheduler admission and a current execution ownership precede continuation.

**Failure, replay, or conflict** Repeated dispatch and stale execution reports follow existing SPEC-011 rules. Missing capacity keeps a pending resume discoverable.

**Traceability** FR-004, FR-005.

Read the [functional requirements](../spec.md) and [failure scenarios](../failure-scenarios.md) alongside these contracts.

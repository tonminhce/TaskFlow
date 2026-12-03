# Behavioral Contracts — Timetables, Scheduling, and Backfill

These are observable interactions for SPEC-009. The maintainer will choose public interfaces and storage representation.

## Evaluate timetable

**Inputs and authority** Immutable rule and revision, declared zone, lower bound and controlled observation time.

**Observable outcomes** Return deterministic interval bounds, logical date, due date, and an operator-visible reason for invalid input or unsupported syntax.

**Failure, replay, or conflict** Handle calendar ambiguities explicitly. Repeating the evaluation at the same inputs is stable under an equivalent zone database.

**Traceability** FR-001, FR-006.

## Record ordinary run

**Inputs and authority** Time-due occurrence, active revision, resolved definition version and stable schedule lane.

**Observable outcomes** One committed logical run becomes eligible to progress, with a definition pin and ordinary identity.

**Failure, replay, or conflict** A competing or repeated request observes the existing run. A previous result is never overwritten by a different current version.

**Traceability** FR-002, FR-003.

## Preview and accept backfill

**Inputs and authority** Bounded historical interval request, request identity on accept, requested policy and documented authorization.

**Observable outcomes** Preview is read-only and labels its observation point. Apply records policy, progress and limits durably.

**Failure, replay, or conflict** Duplicate acceptance with matching semantics is idempotent. Conflicting request contents are rejected. Historical replay preserves prior runs.

**Traceability** FR-004, FR-005.

Read the [functional requirements](../spec.md) and [failure scenarios](../failure-scenarios.md) alongside these contracts.

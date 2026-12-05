# Feature Specification — Dynamic Task Mapping

**Feature** `SPEC-015` · `015-dynamic-task-mapping`

**Created** 2026-12-03

**Revised** 2026-12-05 — Was SPEC-010. Now depends on SPEC-014, which defines how a task produces the output that mapping expands over.
**Status** Prepared for manual work after prerequisite review

**Input** [Roadmap SPEC-015](../../docs/ROADMAP.md#spec-015--dynamic-task-mapping). Materialize run-scoped tasks from runtime inputs, then coordinate bounded mapped execution and downstream reduction.

## Problem and learning objectives

An ETL run discovers 10,000 file inputs only after it starts. Discovery, expansion, retries, and aggregation must agree on membership even through lost responses and scheduler restarts. A later historical run can discover different inputs without changing an earlier run.

- Distinguish definition-time topology from run-scoped runtime membership.
- Reason about stable mapping identity, chunked persistence, and reconciliation after partial expansion.
- Preserve per-item attempt history, independent retry, and bounded scheduling under large fan-out.
- Prove aggregation correctness and study database and heap costs at representative scale.

## Reproduce first

1. Expand an upstream collection by position, retry the upstream with a reordered result, and watch mapped indexes refer to different inputs.
2. Insert 10,000 mapped instances one row at a time, kill the scheduler halfway, and dispatch from the partial set.
3. Let a reduction become ready before expansion is sealed.

## Scope

One level of bounded expansion from an immutable manifest of small input descriptors, the mapping identity for a Task Instance, retry of failed items, and one bounded reduction per original task group. Support current and historical runs.

### Non-goals

General recursive graph rewriting, distributed data processing, bulk file bytes in workflow metadata, unlimited mappings, and a required artifact-storage service.

## User Scenarios & Testing

### User Story 1 — Expand an ETL manifest as run-scoped work (P1)

A workflow author discovers input partitions at runtime and expects stable work items for a particular Workflow Run.

**Why this priority** Identity and membership must stabilize before scheduling can safely expose readiness.

**Independent test** Use a small manifest fixture, reorder input enumeration, and compare membership before and after replay.

**Acceptance scenarios**

1. Given a valid manifest, when the operator retries the same expansion, then the same identities and ordering are observed without additional children.
2. Given the workflow is run for a different historical interval, when its manifest is frozen, then its membership is independent of the first run.

### User Story 2 — Keep mapping bounded and recoverable (P2)

An operator runs 10,000 inputs with constrained pool capacity and needs the run to recover during expansion or item execution.

**Why this priority** A partial expansion or retry can leak capacity, duplicate work, or silently skip inputs.

**Independent test** Interrupt materialization and one mapped attempt independently; verify durable staged count, final exact membership, and attempt histories.

**Acceptance scenarios**

1. Given expansion is incomplete, when a scheduler examines tasks, then it cannot dispatch a staged child or falsely complete the reduction.
2. Given one mapped task fails and is retried, when its newer attempt succeeds, then successful siblings are preserved and stale write authority stays rejected.

### User Story 3 — Reduce a completed group (P3)

A report requests a summary over the terminal mapped results under an explicit accepted-success policy.

**Why this priority** Downstream readiness must depend on known membership and usable results.

**Independent test** Compare empty, fully successful, and terminal partial-failure manifests with a reference oracle for expected readiness and output.

**Acceptance scenarios**

1. Given a sealed zero-member group, when the reduction is evaluated, then it produces the documented empty outcome without waiting for a nonexistent child.
2. Given a required child has terminally failed, when all prerequisites are evaluated, then the reduction reaches its documented failed or policy-accepted state without waiting indefinitely.

### Edge cases and failure scenarios

- Empty manifest, invalid descriptor, duplicate stable key, oversized manifest, and repeated input revision with conflicting content.
- Commit uncertainty, concurrent scheduler materialization, and process restart before publication.
- Partial successes, retryable and permanent failure, cancellation, stale attempts, and large fan-in without unbounded aggregate materialization.

See the [failure scenarios](failure-scenarios.md) for the initial state, failure point, expected outcome, recovery condition, and validation.

## Prior art

Airflow expands mapped tasks at scheduling time from the upstream's XCom length (`TaskMap`), creates indexed task instances (`map_index`), and marks an empty expansion skipped. Airflow 2's mini-scheduler once expanded mappings too early and wrongly marked tasks `upstream_failed` (issue #27449), which is one reason it was removed ([research](../../docs/research/AIRFLOW_ARCHITECTURE.md)).

## Requirements

### Functional requirements

- **FR-001** Expansion MUST derive all mapped identities from a frozen, validated, bounded manifest scoped to the Workflow Run and logical map node. Stable keys and deterministic order MUST survive retries. A conflicting manifest for an already accepted mapping identity MUST be an explicit conflict.
- **FR-002** Expansion MUST expose a recoverable preparation stage and a one-time publication boundary for complete membership. Staged children MUST be ineligible for dispatch and downstream satisfaction. Repeated materialization MUST reconcile partial progress without losing or duplicating children.
- **FR-003** Mapped children MUST follow existing dependency, workflow, worker, and weighted resource limits. Large expansion MUST avoid one unbounded scheduler pass and make load visible to operators.
- **FR-004** Retries MUST preserve each mapped Task Instance identity and append Execution Attempt history. Sibling results MUST remain unchanged, cancellation MUST follow the inherited lifecycle, and stale attempt reports MUST be rejected.
- **FR-005** Reduction MUST define outcomes for empty and failed groups and become eligible only against published membership and the selected result policy. The maintainer MUST demonstrate one bounded-summary reduction that also preserves output ordering when output order is declared.
- **FR-006** Expansion, retry and reduction MUST behave independently across two Workflow Runs, including when they share a Workflow Definition Version. Published membership and results MUST be diagnosable with structured identity and counts.

### Non-functional requirements

- **NFR-001** Materialization, result reading, and aggregation MUST have configurable bounds on work and data retained per pass. Exercise a 10,000-item synthetic run under stated heap and batch limits.
- **NFR-002** Record materialization count, duration and backlog, mapped retry count, and reduction lag on bounded dimensions. Trace individual inputs via logs or diagnostic queries.

### Key entities

- **Mapping node** Definition-time placeholder for one supported expansion level.
- **Frozen manifest** Stable input descriptor membership, verified order, and descriptor revision or identity.
- **Expansion group** Durable progress, expected membership and publication outcome.
- **Mapped Task Instance** Execution identity for one member of the group.
- **Reduction input** Summary or paginated observations over published mapped results.

See the [conceptual model](data-model.md) and [behavioral contracts](contracts/behavior.md).

### Correctness invariants

| ID | Type | Property | Evidence |
| --- | --- | --- | --- |
| INV-001 | Safety | Manifest membership and distribution of stable keys within a Workflow Run remain unchanged after acceptance. | Reject conflicting submissions and verify ordering over repeated expansion and independent runs. |
| INV-002 | Safety | Only a fully published group contributes runnable tasks or a satisfiable reduction. | Abort materialization at group boundaries and check eligible work before and after publication. |
| INV-003 | Safety | Exactly one logical Task Instance exists for each published member. Retry changes attempt history only. | Reconcile parallel materialization and repeated completion without duplicate children or changed siblings. |
| INV-004 | Safety | Mapped work consumes and releases the same independent workflow and weighted pool limits as ordinary work. | Concurrent large mappings, cancellation, delayed completion, and independent ordinary workload. |
| INV-005 | Liveness | A valid incomplete expansion can resume. A sealed group reaches a reduction decision when every needed upstream outcome becomes definitive and resources are available. | Crash/restart, empty set, partial failure, and delayed admitted reduction. |

### Project invariant mapping

- **INV-001** Run-scoped mapping identity. [Project invariant 003](../../docs/architecture/INVARIANTS.md#inv-003) · [Project invariant 009](../../docs/architecture/INVARIANTS.md#inv-009).
- **INV-002** Published membership and downstream eligibility. [Project invariant 002](../../docs/architecture/INVARIANTS.md#inv-002) · [Project invariant 006](../../docs/architecture/INVARIANTS.md#inv-006) · [Project invariant 009](../../docs/architecture/INVARIANTS.md#inv-009).
- **INV-003** Per-member attempt history. [Project invariant 004](../../docs/architecture/INVARIANTS.md#inv-004) · [Project invariant 007](../../docs/architecture/INVARIANTS.md#inv-007) · [Project invariant 009](../../docs/architecture/INVARIANTS.md#inv-009).
- **INV-004** Independent resource accounting. [Project invariant 005](../../docs/architecture/INVARIANTS.md#inv-005).
- **INV-005** Conditional progress and resumable expansion. [Project invariant 006](../../docs/architecture/INVARIANTS.md#inv-006) · [Project invariant 008](../../docs/architecture/INVARIANTS.md#inv-008).

## Success Criteria

### Measurable outcomes

- **SC-001** Reconcile and publish one 10,000-member mapping after interruption and concurrent replay with zero duplicated or missing members.
- **SC-002** Enforce declared discovery, persistence, scheduling, and heap limits while ordinary work remains admissible subject to its capacity limits.
- **SC-003** Retry one failed member with retained attempt history, unchanged siblings, and stale completion rejected.
- **SC-004** Obtain the documented reduction outcome for empty, fully successful, terminal failure, and cancellation cases.
- **SC-005** Demonstrate two historical runs pinned to the same definition version with independent mapping membership and diagnostic counts.

## Assumptions and dependencies

**Dependencies** [SPEC-014](../014-task-data-artifact-storage/spec.md) (task outputs), [SPEC-011](../011-remote-workers-leases-fencing/spec.md), [SPEC-013](../013-timetables-scheduling-backfill/spec.md).

- Use the existing SPEC-011 ownership and resource contracts. Verify worker protocol support for mapped identities and SPEC-013 historical run isolation before activation.
- Store only bounded structured descriptors and small results using the existing persistence baseline. The mapped collection is a SPEC-014 task output: a small typed value or an artifact reference to a manifest.
- One manifest revision is accepted for a group. Invalid or excess membership has an explicit rejected result and no partial published work.

## Clarifications

### Session 2026-12-03

- The ordering of an expansion is part of its frozen manifest. The stable key strategy and storage representation belong to the maintainer.
- Published membership is a visibility contract. It does not require persisting the entire group in one physical database transaction.
- For the baseline reduction, bound data reads and choose a summary that can be validated independently. Completion follows the selected and documented terminal-result policy.

## Testing expectations and Definition of Done

Use predecessor integration infrastructure, two schedulers, deterministic manifests, controlled interruption at storage boundaries, and a recorded heap budget. Separate count correctness, scheduling boundedness, and heap evidence. The maintainer authors the evidence and submits the design reasoning, failure outcomes, and applicable compatibility decisions for review. Only the maintainer approves completion.

## Prerequisites and reading

Know run pinning, concurrency limits, partial retry, and fixed DAG dependency satisfaction. Use the reference sources to compare partition identity, enrollment, fan-in, and resource implications. [Airflow mapped tasks](https://airflow.apache.org/docs/apache-airflow/stable/authoring-and-scheduling/dynamic-task-mapping.html) · [MapReduce original paper](https://research.google/pubs/mapreduce-simplified-data-processing-on-large-clusters/) · [PostgreSQL transaction isolation](https://www.postgresql.org/docs/18/transaction-iso.html) · [PostgreSQL query plans](https://www.postgresql.org/docs/18/using-explain.html) · [Designing Data-Intensive Applications](https://dataintensive.net/).

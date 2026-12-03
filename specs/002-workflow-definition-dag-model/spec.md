# Feature Specification — Workflow Definition and DAG Model

**Feature** `SPEC-002` · `002-workflow-definition-dag-model`

**Prepared** 2026-12-03

**Status** Initial backlog prepared for manual implementation after prerequisite review

**Input** [Roadmap SPEC-002](../../docs/ROADMAP.md#spec-002--workflow-definition-and-dag-model)

## Problem and learning objectives

A financial reporting workflow can have independently validated ledgers and exchange-rate data, both required before publishing a report. Authors need a definition they can inspect and safely reuse without depending on runtime objects or declaration accidents.

Practice identity versus equality, immutable snapshots, API composition, graph representations and complexity, deterministic validation, and explicit compatibility decisions.

## Scope

Author and freeze a static Workflow Definition version, validate its directed acyclic graph, inspect stable structural views, and round-trip a versioned declarative manifest for the exercise. Implementations decide the manifest format and Java API. Runtime behavior begins in [SPEC-003](../003-local-workflow-execution/spec.md).

### Non-goals

Execution, task discovery through arbitrary code loading, migration of stored runtime state, a public plugin ABI, dynamic task mapping, and a promise of universal static typing across separately deployed applications.

## User Scenarios & Testing

### User Story 1 — Author and freeze a report definition (P1)

A workflow author describes `read-ledger`, `rates`, `reconcile`, and `publish`. Multiple drafts or versions can carry the same workflow identity.

**Independent test** Freeze two versions from equivalent authored content, then mutate caller-owned inputs while inspecting both snapshots.

1. Given an accepted draft, a caller can later inspect workflow identity, version identity, task identities, configurations, and dependencies.
2. Given two versions sharing a task identifier, each snapshot retains its own task definition and edits to one draft cannot affect an accepted version.

### User Story 2 — Diagnose graph mistakes and inspect the DAG (P2)

A reviewer needs precise diagnostics about a malformed daily report and reproducible graph inspection for review.

**Independent test** Build independent graphs containing disconnected components, a diamond, self and multi-node cycles, and dangling edges.

1. Given an invalid edge or task identity, the freeze is visibly rejected with the responsible identifier and no executable definition is produced.
2. Given two equivalent drafts with different declaration ordering, their documented topology inspection is reproducible and orders all prerequisites before dependents.

### User Story 3 — Exchange a declarative definition snapshot (P3)

A maintainer needs to reload the validated report definition for another run and detect an unsupported manifest version.

**Independent test** Round-trip a validated small graph and compare the semantic identity, configuration, and dependency content.

1. Given a supported exported snapshot, importing validates the same authoring invariants and preserves the semantic definition.
2. Given an unsupported or malformed snapshot, import fails visibly without a partial definition or arbitrary task execution.

### Edge cases

- A graph with one task is valid. A graph with zero tasks is invalid. A disconnected component and an isolated task are valid in a nonempty graph.
- Task identifiers are unique within a definition version. Separate definitions or versions may reuse identifiers. The identity policy must document whitespace and case treatment.
- A duplicate directed edge is an input error. Self-edges and references to undeclared tasks are errors, including when supplied by import.
- A required input wired to a producer with an incompatible type is rejected at the earliest supported validation boundary. External data and generic erasure may require explicit import diagnostics.
- Deep, wide, and sparse synthetic definitions exercise representation trade-offs. Fixture size is chosen and recorded before measuring.

## Requirements

### Functional requirements

- **FR-001** An author MUST be able to define a workflow identity, version identity, named tasks, their declarative configuration, and prerequisite relationships. An invalid draft MUST expose actionable, deterministic diagnostics.
- **FR-002** An accepted Workflow Definition version MUST be immutable, including reachable configuration and returned views. Revisions MUST produce separate snapshots without reinterpreting a version already accepted by a caller.
- **FR-003** Validation MUST reject an empty graph, invalid or duplicate task identity, missing endpoints, duplicate edges, self-dependencies, and direct or indirect cycles.
- **FR-004** Graph inspection MUST enumerate tasks and direct relationships completely and return a deterministic topological view for equivalent definitions under a documented tie-break. Disconnected components MUST survive inspection.
- **FR-005** The authoring boundary MUST document typed input and output compatibility and reject mismatched wires within the supported subset. Manifest data that requires runtime validation MUST be rejected before producing an accepted definition if it is incompatible.
- **FR-006** Export and import MUST preserve the supported snapshot semantics and distinguish manifest format revision from workflow version identity. Unsupported revisions, malformed payloads, and invalid graphs MUST fail without executing task bodies.

### Nonfunctional requirements

- **NFR-001** For deep, wide, and sparse inputs the maintainer MUST document expected time and space complexity, fixture dimensions, and observed limitations. Capacity claims require data.
- **NFR-002** User-authored tests MUST cover malformed inputs, aliasing, declaration permutations, and a supported manifest round-trip. The feature MUST use Java 25 stable functionality and leave runtime and infrastructure out of its production dependency surface.

### Key entities and invariants

[Conceptual model](data-model.md) distinguishes Workflow Definition and Workflow Definition version, Task Definition, Task Dependency, and a declarative manifest. No runtime identity is created here.

| ID | Property | Validation evidence |
| --- | --- | --- |
| INV-001 | For a frozen version, an edit to a draft or caller-owned input cannot change any accepted observation. | Mutate nested values and draft collections after freezing. Compare old and new snapshots. |
| INV-002 | Every accepted dependency names distinct members of the same graph and satisfies acyclicity. | Use cycles, self-dependencies, duplicate/dangling edges, and disconnected components. |
| INV-003 | Every task appears once in the stable topological view and prerequisites precede dependents. | Permute declaration order and check every edge against the emitted positions. |
| INV-004 | Export/import preserves identity and normalized structural content across a supported round-trip. | Round-trip equivalent drafts and attempt an unsupported manifest revision. |

## Success Criteria

- **SC-001** Freeze a valid reporting DAG and reject every invalid fixture with attributable diagnostics.
- **SC-002** For equivalent definitions, obtain the same documented graph inspection under declaration permutations and preserve a prior version through a later revision.
- **SC-003** Round-trip a supported snapshot with configuration and typed wiring, and reject incompatible, malformed, and unsupported data without a partial result.

## Assumptions and clarifications

- The declared graph is static. A definition identity and its version identify each accepted snapshot; a future catalog owns any cross-call uniqueness or registration policy.
- Typed wiring begins as a deliberately small compatibility contract. Choice of wrapper types, construction API, equality, traversal and manifest representation is a human design decision.
- SPEC-001 precedes this feature in the learning sequence. The Java 25 bootstrap suffices for implementation and the domain must not depend on `flow-concurrency`.

## Definition of Done

The maintainer documents identity and diagnostic policy, graph trade-offs and compatibility boundaries, completes the authoring and validation evidence in [tasks.md](tasks.md), runs the Java 25 module and reactor checks, and explicitly approves completion.

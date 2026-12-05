# Feature Specification — Workflow Definition and DAG Model

**Feature** `SPEC-002` · `002-workflow-definition-dag-model`

**Prepared** 2026-12-03 · **Revised** 2026-12-05 ([curriculum review](../../docs/CURRICULUM_REVIEW.md))

**Status** Prepared for manual implementation after SPEC-001

**Input** [Roadmap SPEC-002](../../docs/ROADMAP.md#spec-002--workflow-definition-and-dag-model)

## Problem and learning objectives

A financial reporting workflow reads ledgers and exchange rates, reconciles
them, and publishes a report. Authors need a definition they can inspect and
reuse, which no caller can change after acceptance, and which the scheduler can
query efficiently. Graph mistakes must be rejected with precise diagnostics
before anything runs.

Practice object-oriented modeling (identity versus value, encapsulation,
immutability), records and sealed types where they solve a real problem,
defensive copying, deterministic diagnostics, graph algorithms and their
complexity, and the expression problem (sealed `switch` versus Visitor versus
polymorphism).

## Reproduce first

1. Accept a definition built from a caller's `List` and mutate the list
   afterward. Watch the "immutable" definition change.
2. Validate a 100,000-task chain with a recursive depth-first search and observe
   `StackOverflowError`.
3. Produce diagnostics or a topological order by iterating a `HashMap` or
   `HashSet`. Rename a task and observe the output order change.

## Scope

Author and freeze a static Workflow Definition version, validate it as a
directed acyclic graph, expose deterministic structural views and the graph
queries a scheduler needs, and model task kinds with kind-specific validation.

### Non-goals

Execution (SPEC-004), serialized storage format (SPEC-008), typed task inputs
and outputs (SPEC-014), dynamic mapping (SPEC-015), schedule policy (SPEC-013),
loading task code from arbitrary sources, and a public plugin ABI.

## User Scenarios & Testing

### User Story 1 — Author and freeze a report definition (P1)

A workflow author describes `read-ledger`, `rates`, `reconcile` and `publish`.
Several versions can carry the same workflow identity.

**Independent test** Freeze two versions from equivalent content, then mutate
every caller-owned input and returned view while inspecting both snapshots.

1. Given an accepted draft, a caller can later inspect workflow identity,
   version identity, task identities, configuration and dependencies.
2. Given two versions sharing a task identifier, each snapshot retains its own
   task definition. Edits to a draft cannot affect an accepted version.

### User Story 2 — Diagnose graph mistakes deterministically (P2)

A reviewer needs every graph mistake reported precisely and reproducibly.

**Independent test** Build graphs containing disconnected components, a diamond,
self and multi-node cycles, dangling and duplicate edges, and permutations of
declaration order.

1. Given an invalid graph, freezing is rejected with every detected problem,
   each naming the responsible identifiers. No executable definition is produced.
2. Given equivalent drafts declared in different orders, diagnostics and the
   topological view are identical and every prerequisite precedes its dependents.

### User Story 3 — Answer the scheduler's graph questions efficiently (P3)

The scheduler in SPEC-004 must repeatedly ask for upstreams, downstreams, roots
and all descendants of a failed task, on graphs up to 100,000 tasks.

**Independent test** Generate deep, wide and sparse synthetic graphs. Compare
query results with a brute-force oracle and record complexity and timings.

1. Each query returns complete, deterministic results and agrees with the oracle.
2. Deep graphs do not exhaust the thread stack, and wide graphs do not make
   neighbour queries quadratic.

### User Story 4 — Validate kind-specific task configuration (P4)

Report tasks come in a few kinds (for example a shell command, an HTTP call and
an in-process Java callable). Each kind has its own configuration rules.

**Independent test** Add one new task kind after the others exist, and observe
what the compiler forces you to update.

1. Each kind's invalid configuration is rejected with an attributable diagnostic.
2. Adding a kind produces compile-time guidance at every place that must handle it,
   or the design documents why it does not.

### Edge cases

- One task is a valid graph, zero tasks is invalid, and disconnected components
  in a nonempty graph are valid.
- Task identifiers are unique within a version. Document whitespace and case policy.
- A duplicate edge, a self-edge and a reference to an undeclared task are errors.
- Very deep chains, very wide fan-outs and fan-ins, and sparse random DAGs are
  representative fixtures. Record fixture sizes before measuring.

## Requirements

### Functional requirements

- **FR-001** An author MUST be able to define a workflow identity, version
  identity, named tasks with kind-specific configuration, and prerequisite relationships.
- **FR-002** An accepted version MUST be deeply immutable, including reachable
  configuration and returned views. Revisions MUST produce separate snapshots.
- **FR-003** Validation MUST reject an empty graph, invalid or duplicate task
  identity, missing endpoints, duplicate edges, self-dependencies and cycles.
  It MUST report every detected problem in a deterministic order.
- **FR-004** Graph inspection MUST enumerate tasks and direct relationships
  completely, and MUST return a deterministic topological view under a
  documented tie-break.
- **FR-005** The model MUST answer direct upstream, direct downstream, roots,
  leaves and transitive descendants with documented complexity, and without
  recursion depth proportional to graph depth.
- **FR-006** Each task kind MUST validate its own configuration. The design
  MUST make an unhandled new kind detectable, at compile time or by a documented test.

### Nonfunctional requirements

- **NFR-001** Record expected time and space complexity for validation,
  topological ordering and each query, plus measured timings for deep, wide and
  sparse fixtures of at least 100,000 tasks. Use SPEC-003 methods when available.
- **NFR-002** Production code is pure Java 25 in `flow-domain` with no
  dependency on `flow-concurrency` or any framework.

### Invariants

| ID | Property | Validation evidence |
| --- | --- | --- |
| INV-001 | For a frozen version, no edit to a draft, caller-owned input or returned view can change any observation. | Mutate nested values, draft collections and returned views after freezing. |
| INV-002 | Every accepted dependency names distinct members of the same graph, and the graph is acyclic. | Cycles, self-edges, duplicate and dangling edges, disconnected components. |
| INV-003 | Every task appears once in the topological view and prerequisites precede dependents. | Permute declarations and check every edge against emitted positions. |
| INV-004 | Graph queries agree with a brute-force oracle on every generated fixture. | Property-style generated graphs compared with the oracle. |

## Success Criteria

- **SC-001** Freeze a valid reporting DAG and reject every invalid fixture with
  complete, attributable, deterministic diagnostics.
- **SC-002** Obtain identical inspection output under declaration permutations
  and preserve a prior version through a later revision.
- **SC-003** Answer scheduler queries on 100,000-task deep and wide graphs
  without stack overflow and with recorded complexity and timings.
- **SC-004** Demonstrate what happens when a task kind is added, and justify the
  chosen dispatch technique.

## Prior art

Airflow's `DAG` and operator objects are mutable Python objects. The scheduler
never uses them directly. It uses a *serialized* DAG stored in the database
([research](../../docs/research/AIRFLOW_ARCHITECTURE.md)). FlowEngine's frozen
snapshot plays the role of that serialized form from day one. Airflow's
`BaseOperator` subclasses represent task kinds through inheritance. Compare that
with a sealed hierarchy in T005.

## Assumptions

- The graph is static. Runtime expansion belongs to SPEC-015.
- Identity, equality, copying, representation, task kinds and the authoring API
  are the maintainer's design decisions.

## Definition of Done

All tasks in [tasks.md](tasks.md) are demonstrated, the Java 25 reactor passes
`clean verify`, and the maintainer reviews identity, diagnostic, representation
and dispatch decisions and explicitly approves completion.

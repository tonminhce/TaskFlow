# Tasks — Workflow Definition and DAG Model

**Feature** `SPEC-002`

**Input** [Requirements](spec.md), [plan](plan.md), [research](research.md),
[data model](data-model.md), [quickstart](quickstart.md). Task IDs are
feature-local. Choose production and test filenames as part of the exercise.
Each task follows the [engineering loop](../../docs/learning/ENGINEERING_LOOP.md).

Production code goes in `flow-domain/src/main/java/io/flowengine/domain/` and
tests in `flow-domain/src/test/java/io/flowengine/domain/`.

**Track tasks activated with this feature** ([ADR 0010](../../docs/adr/0010-cross-cutting-tracks.md)): SPEC-019 T002 (quality gates).

## Phase 1 — Setup

Verify Java 25 with the [quickstart](quickstart.md). Re-read SPEC-001 T011 on
safe publication: an immutable snapshot is also how you will share definitions
across scheduler threads.

## Phase 2 — User Story 1 (P1)

### T001 — Define identity and freeze a definition

- [ ] T001 [US1] Model workflow, version and task identity and freeze an immutable definition.
  - **Dependencies** Java 25 bootstrap. SPEC-001 precedes this in learning order.
  - **Reproduce** Build a definition from a caller's mutable list or map, freeze
    it, mutate the caller's collection, and observe the change. Repeat with a
    record whose component is a `List`, and with a getter that returns an internal collection.
  - **Understand** Explain the difference between an unmodifiable *view* and an
    immutable *copy*. Explain why `final` fields give safe publication (JLS §17.5)
    only if the referenced objects are never mutated.
  - **Design** Decide which types have logical identity (workflow, version) and
    which are values (configuration). Decide what `equals` means for each, and
    whether two versions with identical content are equal. Write it down before coding.
  - **Build** Freeze a nonempty definition and expose identities, tasks,
    configuration and dependencies (FR-001, FR-002, INV-001).
  - **Prove** Mutate every caller-owned input and every returned view after
    freezing. Compare equal content under different identities, and different content under one identity.
  - **Evaluate** Count the copies you make per freeze, and note the cost for a
    100,000-task graph. SPEC-003 measures it.
  - **Read** *Effective Java* items on minimizing mutability, defensive copies
    and `equals`/`hashCode`. [JLS §8.10 records](https://docs.oracle.com/javase/specs/jls/se25/html/jls-8.html#jls-8.10),
    [JLS §17.5 final fields](https://docs.oracle.com/javase/specs/jls/se25/html/jls-17.html#jls-17.5).
  - **Done when** Identity and copying decisions are documented, the tests pass, and review is requested.

## Phase 3 — User Story 2 (P2)

### T002 — Report every structural error deterministically

- [ ] T002 [US2] Reject malformed declarations with complete, ordered diagnostics.
  - **Dependencies** T001.
  - **Reproduce** Write a fail-fast validator that throws on the first problem.
    Feed it a draft with three independent errors and count how many fix-and-retry
    cycles a user needs. Then iterate a `HashMap` to report errors and rename one
    task to change the order.
  - **Understand** Explain why hash iteration order is unspecified, and why
    nondeterministic diagnostics make tests and reviews unreliable.
  - **Design** Choose the diagnostic model (identifiers, kind, ordering) and the
    boundary between a mutable draft and an accepted version. Decide whether partial results are ever observable.
  - **Build** Reject an empty graph, a duplicate task ID, a missing endpoint, a
    duplicate edge and a self-edge, reporting all problems (FR-003, INV-002).
  - **Prove** One fixture per error, one with several errors, and declaration
    permutations that must yield identical diagnostics.
  - **Evaluate** Compare exception-per-error, a result object and an error
    collector for ergonomics and testability.
  - **Read** [Collections Framework](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/doc-files/coll-overview.html), *Effective Java* on exceptions.
  - **Done when** Diagnostics are complete and stable under permutation, and review is requested.

### T003 — Detect cycles and produce a stable topological order

- [ ] T003 [US2] Validate acyclicity and expose a deterministic topological view.
  - **Dependencies** T002.
  - **Reproduce** Implement cycle detection with recursive DFS. Run it on a
    100,000-task chain and capture the `StackOverflowError`. Try `-Xss` and explain
    why raising it is not a fix.
  - **Understand** Compare Kahn's algorithm with iterative DFS: which reports
    *where* the cycle is, which gives a natural tie-break, and what each costs in memory.
  - **Design** Choose a tie-break that makes the order reproducible (for example
    lexical by task ID among ready nodes) and the cycle diagnostic content.
  - **Build** Reject every cycle with the cycle path. List each task once with
    prerequisites first (FR-003, FR-004, INV-002, INV-003).
  - **Prove** Diamond, deep chain, wide fan-out, disconnected root, a cycle
    hidden in a disconnected component, and permutations.
  - **Evaluate** Record time and memory for deep, wide and sparse fixtures.
  - **Read** [MIT 6.006 lecture 14](https://ocw.mit.edu/courses/6-006-introduction-to-algorithms-fall-2011/resources/lecture-14-depth-first-search-dfs-topological-sort/),
    Kahn (1962) via the [NASA report](https://ntrs.nasa.gov/api/citations/19660001272/downloads/19660001272.pdf#page=80).
  - **Done when** Structural evidence and measurements are recorded, and review is requested.

## Phase 4 — User Story 3 (P3)

### T004 — Design the scheduler's read model

- [ ] T004 [US3] Answer upstream, downstream, roots, leaves and descendants efficiently.
  - **Dependencies** T003.
  - **Reproduce** Answer "direct downstreams of X" by scanning the edge list. On
    a 100,000-task fan-out, call it for every task as a scheduler would and observe quadratic time.
  - **Understand** Explain adjacency lists, edge lists and index-based compact
    representations (task IDs mapped to `int` indices, neighbours in arrays).
    Explain what each does for memory, cache locality and query cost.
  - **Design** Decide which indexes the frozen snapshot precomputes and which are
    computed on demand. Keep the public model independent of the internal representation.
  - **Build** The queries in FR-005, with no recursion proportional to depth.
  - **Prove** Generate random DAGs and compare every query with a brute-force oracle (INV-004).
  - **Evaluate** Record memory per task for two representations. SPEC-003 T001
    revisits this with JOL.
  - **Read** *Algorithms* (Sedgewick & Wayne) on digraphs. Airflow's
    [`DAG` task relationship methods](https://github.com/apache/airflow/blob/619a787ac81e8b7c8a9102fc78e3f0b00625d04e/airflow-core/src/airflow/serialization/definitions/dag.py) for comparison.
  - **Done when** Oracle agreement, complexity notes and measurements are recorded, and review is requested.

## Phase 5 — User Story 4 (P4)

### T005 — Model task kinds and confront the expression problem

- [ ] T005 [US4] Represent task kinds with kind-specific validation and evaluate dispatch techniques.
  - **Dependencies** T002.
  - **Reproduce** Implement kind-specific validation with `instanceof` chains or
    string type tags. Add a new kind and list every place you had to change, and
    which of them the compiler pointed out.
  - **Understand** Explain the expression problem: object-oriented polymorphism
    makes new kinds easy and new operations hard, while sealed types with
    exhaustive `switch` (JEP 441) or a Visitor do the reverse.
  - **Design** Choose between a sealed hierarchy with pattern matching,
    polymorphic methods on each kind, and a Visitor. Expect more operations later
    (validation, serialization in SPEC-008, execution in SPEC-006). Record why.
  - **Build** Kind-specific configuration and validation (FR-006).
  - **Prove** Invalid configuration for each kind. Add a throwaway kind on a branch
    and show the compiler errors or the failing test that guards exhaustiveness.
  - **Evaluate** Note which future operations will be easy or hard with your choice.
  - **Read** [JEP 409 sealed classes](https://openjdk.org/jeps/409), [JEP 441 pattern matching for switch](https://openjdk.org/jeps/441),
    *Design Patterns* on Visitor.
  - **Done when** The dispatch choice is justified with the add-a-kind experiment, and review is requested.

## Dependencies & Execution Order

```text
T001 → T002 → T003 → T004
          └──→ T005
```

| Success criterion | Task evidence |
| --- | --- |
| SC-001 | T002, T003 |
| SC-002 | T001, T003 |
| SC-003 | T003, T004 |
| SC-004 | T005 |

## Implementation Strategy

NFR-001 is evidenced in T003 and T004 (complexity notes and measurements). NFR-002 is checked at every review: `flow-domain` has no project or framework dependencies.

Deliver US1 as a narrow slice, then validation, then the read model. T005 can run
after T002 if you want a change of pace. The maintainer writes the code and
tests, requests review, and approves task status.

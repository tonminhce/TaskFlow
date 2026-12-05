# Research — Workflow Definition and DAG Model

**Feature** `SPEC-002` · **Prepared** 2026-12-03

## Decisions and alternatives

### Graph representation

**Evidence** A topological view is a partial-order-compatible view. Graphs with multiple valid orders require an extra presentation tie-break for reproducibility.

**Implication for FlowEngine** Compare adjacency lists, edge collections and dense representations for traversal, memory and declarations. Consider depth-sensitive validation separately from the canonical output policy. [NASA's account of using Kahn's technique](https://ntrs.nasa.gov/api/citations/19660001272/downloads/19660001272.pdf#page=80) · [MIT depth-first search and topological sort lecture](https://ocw.mit.edu/courses/6-006-introduction-to-algorithms-fall-2011/resources/lecture-14-depth-first-search-dfs-topological-sort/).

### Snapshots and identity

**Evidence** Java records provide component accessors and generated value-oriented members. Mutability of objects referenced by those components remains a separate concern.

**Implication for FlowEngine** Compare a record with a purpose-specific class, document logical workflow/version identity versus structural equality, and choose where copying and validation belong. [JLS 8.10](https://docs.oracle.com/javase/specs/jls/se25/html/jls-8.html#jls-8.10) · [Map](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/Map.html).

### Task kinds and the expression problem

**Evidence** Sealed interfaces (JEP 409) with exhaustive `switch` patterns (JEP 441)
make the compiler report unhandled kinds. A Visitor achieves the same for
operations at the cost of double dispatch boilerplate. Polymorphic methods make
adding a kind local and adding an operation global.

**Implication for FlowEngine** Expect several operations over kinds (validation,
SPEC-008 serialization, SPEC-006 execution). Choose deliberately in T005.

### Moved out of this feature

Typed input/output wiring now belongs to [SPEC-014](../014-task-data-artifact-storage/spec.md),
where outputs exist. The serialized definition format now belongs to
[SPEC-008](../008-postgresql-workflow-runtime/spec.md), where the database stores it.

## Questions to carry into the design review

- What makes an edit a new definition version, and who has authority to register that identity later?
- What are the cheapest graph queries under each candidate representation? Where does the design make its ordering choices explicit?
- Which errors are caught during authoring, during import, and before execution?

## Reading sequence

Read *Effective Java* on minimizing mutability, defensive copies, generics and builders. Use *Design Patterns* on Builder and Composition to evaluate whether either simplifies one real authoring scenario.

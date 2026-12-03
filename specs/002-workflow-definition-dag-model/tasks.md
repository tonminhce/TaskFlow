# Tasks — Workflow Definition and DAG Model

**Feature** `SPEC-002`

**Input** [Requirements](spec.md), [plan](plan.md), [research](research.md), and [quickstart](quickstart.md). Task IDs are feature-local. Choose production and test filenames as part of the exercise.

## Phase 1 — Setup and foundations

Verify Java 25 and confirm the plan's prerequisites against the actual preceding implementation. Read the associated requirements before designing a concrete API.

## Phase 2 — User Story 1 (P1)

Freeze two versions from equivalent authored content, then mutate caller-owned inputs while inspecting both snapshots.

### T001 — Define identity and freeze a minimal definition

- [ ] T001 [US1] Define identity and freeze a minimal definition (`flow-domain/src/main/java/io/flowengine/domain/`).
  - **Dependencies** Java 25 bootstrap. SPEC-001 is a learning-order prerequisite only.
  - **Context and reason** Two report versions share names but need distinct stable identities when passed to a caller.
  - **Learning objectives** Model logical identity, value comparison, nested immutability and version boundaries.
  - **Constraints and invariants** FR-001, FR-002, INV-001. Observe the definitions in [data-model.md](data-model.md).
  - **Expected behavior and acceptance** Freeze a nonempty definition with one or more tasks. Revisions leave accepted snapshots intact, and invalid identifiers produce attributable errors.
  - **Required test and failure scenarios** Inspect a prior snapshot after revising the draft, changing nested caller-owned values, and retrieving views. Compare equal content under different identities and distinct content under different versions.
  - **Design questions** Which operations compare logical identity and which compare structure? Which nested values can escape the snapshot? Would records, sealed interfaces or pattern matching solve a concrete representation or handling problem?
  - **Primary reading** [JLS records](https://docs.oracle.com/javase/specs/jls/se25/html/jls-8.html#jls-8.10) and [Map](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/Map.html).
  - **Review focus** Check observable immutability rather than a read-only outer collection. Check explicit normalization and version semantics.
  - **Definition of Done** Explain identity and copying decisions, show the human tests, and obtain review.

## Phase 3 — User Story 2 (P2)

Build independent graphs containing disconnected components, a diamond, self and multi-node cycles, and dangling edges.

### T002 — Reject invalid declarations and edges

- [ ] T002 [US2] Reject invalid declarations and edges (`flow-domain/src/main/java/io/flowengine/domain/`).
  - **Dependencies** T001.
  - **Context and reason** A draft with schema mistakes should be rejected for the actual graph error before it is submitted as an executable definition.
  - **Learning objectives** Define validation boundaries, collect useful diagnostics, and distinguish repeated declarations from distinct entities.
  - **Constraints and invariants** FR-001, FR-003, INV-002. Observe Task Definition and Task Dependency identity rules in [data-model.md](data-model.md).
  - **Expected behavior and acceptance** Expose deterministic diagnostics and no accepted graph for malformed task or dependency declarations.
  - **Required test and failure scenarios** Try an empty graph, duplicate task ID, edge to a missing node, repeated directed edge, and self-edge. Show that valid disconnected pieces still survive inspection.
  - **Design questions** Is partial creation observable? Where is the error boundary between a draft, an import, and a published version?
  - **Primary reading** [Java Collections](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/Collection.html).
  - **Review focus** Review failures for attribution, declaration-order variability and loopholes that admit invalid references.
  - **Definition of Done** Report malformed data outcomes for all fixtures and obtain review.

### T003 — Validate acyclicity and inspect stable topology

- [ ] T003 [US2] Validate acyclicity and inspect stable topology (`flow-domain/src/main/java/io/flowengine/domain/`).
  - **Dependencies** T002.
  - **Context and reason** The scheduler needs an accepted graph with meaningful direct relationships. A reviewer needs reproducible order for comparisons and diagnostics.
  - **Learning objectives** Compare graph representations, cycle detection strategies, partial ordering, deterministic presentation and time/space complexity.
  - **Constraints and invariants** FR-003, FR-004, NFR-001, INV-002 and INV-003.
  - **Expected behavior and acceptance** Reject every cycle; list each valid task exactly once with every prerequisite earlier than its dependent. Equivalent declarations follow the stated ordering policy.
  - **Required test and failure scenarios** Use diamond, deep chain, wide fan-out, disconnected root, cycle in a disconnected component, and declaration permutations. Compare storage and traversal assumptions before measuring.
  - **Design questions** How are two valid orders resolved? Can a deep DAG exhaust a stack? Which query shape dominates later scheduler use?
  - **Primary reading** [NASA's account of using Kahn's technique](https://ntrs.nasa.gov/api/citations/19660001272/downloads/19660001272.pdf#page=80) and [MIT depth-first search and topological sort lecture](https://ocw.mit.edu/courses/6-006-introduction-to-algorithms-fall-2011/resources/lecture-14-depth-first-search-dfs-topological-sort/). Read the problem and discussion before selecting a representation.
  - **Review focus** Inspect graph diagnostics and ordering claims, with small counterexamples and recorded dimensions for larger cases.
  - **Definition of Done** Show structural test evidence and compare representation costs. Obtain review.

## Phase 4 — User Story 3 (P3)

Round-trip a validated small graph and compare the semantic identity, configuration, and dependency content.

### T004 — Design typed authoring and validation boundaries

- [ ] T004 [US3] Design typed authoring and validation boundaries (`flow-domain/src/main/java/io/flowengine/domain/`).
  - **Dependencies** T003.
  - **Context and reason** A reconciliation task cannot consume an incompatible upstream result simply because both tasks can be connected structurally.
  - **Learning objectives** Practice generics, composition, Builder trade-offs, and validation at the erasure boundary.
  - **Constraints and invariants** FR-005, NFR-002, INV-001. Preserve Task Dependency membership in [data-model.md](data-model.md).
  - **Expected behavior and acceptance** Define the supported typed wiring subset and surface incompatible pairs before producing the accepted definition. Keep the declaration and execution surfaces separate.
  - **Required test and failure scenarios** Compare compatible wires, an incompatible scalar/collection wire, missing declared output, and a bad manifest descriptor. Identify which checks occur at authoring rather than compile time assumptions.
  - **Design questions** What can the compiler enforce? When is a descriptor needed? What information would make a reflective typing abstraction unnecessary?
  - **Primary reading** [JLS type variables and erasure](https://docs.oracle.com/javase/specs/jls/se25/html/jls-4.html#jls-4.6).
  - **Review focus** Verify no unchecked cast masquerades as a verified authored contract. Compare simple construction with a fluent draft.
  - **Definition of Done** Present the supported/unsupported wiring boundary and human test evidence.

### T005 — Round-trip versioned declarative snapshots

- [ ] T005 [US3] Round-trip versioned declarative snapshots (`flow-domain/src/main/java/io/flowengine/domain/`).
  - **Dependencies** T004.
  - **Context and reason** A later run needs to consume a definition captured earlier. Incompatible format revisions and malformed imports should fail predictably.
  - **Learning objectives** Separate semantic version identity, data compatibility, and manifest validation.
  - **Constraints and invariants** FR-006, NFR-002, INV-004. Observe the Manifest revision boundary in [data-model.md](data-model.md).
  - **Expected behavior and acceptance** A supported round-trip preserves identity, configuration, graph and typed declarations. Unsupported revisions and malformed data never produce a partly validated definition.
  - **Required test and failure scenarios** Round-trip from the report and a disconnected graph. Try invalid graph data disguised as a manifest, unknown format revision, and a necessarily unsupported type descriptor.
  - **Design questions** Which information is canonical in exchange form? How can later optional metadata evolve without silently reinterpreting old snapshots?
  - **Primary reading** [JLS type erasure](https://docs.oracle.com/javase/specs/jls/se25/html/jls-4.html#jls-4.6) and [Airflow research](../../docs/research/AIRFLOW_ARCHITECTURE.md).
  - **Review focus** Check round-trip equivalence rather than serialized bytes, explicit failure policy, and absence of execution effects during import.
  - **Definition of Done** Provide examples and validation results, run targeted and reactor checks, and obtain review.

## Dependencies & Execution Order

Follow the explicitly listed task prerequisites. Runtime tests depend on the relevant ownership, policy and lifetime contracts. Keep each review scoped to a task and its observed evidence.

| Success criterion | Task evidence |
| --- | --- |
| SC-001 | T001–T003 freeze the report graph and document attributable diagnostics for malformed declarations and cycles. |
| SC-002 | T001 and T003 prove prior-version preservation and deterministic topology across declaration permutations. |
| SC-003 | T004 and T005 demonstrate typed compatibility, a semantic manifest round-trip, and malformed and unsupported inputs. |

## Implementation Strategy

Deliver the first user story as a narrow local slice, then expand to later stories. Build only the selected task. The maintainer writes the code and tests, requests review, and approves completed task status.

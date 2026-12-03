# Tasks — Local Workflow Execution Engine

**Feature** `SPEC-003`

**Input** [Requirements](spec.md), [plan](plan.md), [research](research.md), and [quickstart](quickstart.md). Task IDs are feature-local. Choose production and test filenames as part of the exercise.

## Phase 1 — Setup and foundations

Verify Java 25 and confirm the plan's prerequisites against the actual preceding implementation. Read the associated requirements before designing a concrete API.

## Phase 2 — User Story 1 (P1)

Compare the invocation ledger and observation views for two runs of a small diamond DAG.

### T001 — Create isolated runs pinned to accepted versions

- [ ] T001 [US1] Create isolated runs pinned to accepted versions (`flow-core/src/main/java/io/flowengine/core/`).
  - **Dependencies** SPEC-001, SPEC-002.
  - **Context and reason** A daily and replayed report can share task keys. One run's completion must never activate the other's task.
  - **Learning objectives** Model local run identity, Task Instance ownership, state views and version pinning.
  - **Constraints and invariants** FR-001, INV-001. Use [data-model.md](data-model.md) for identity boundaries.
  - **Expected behavior and acceptance** Create one independently observable run per accepted request within the run admission limit. A later definition version cannot reinterpret an existing run.
  - **Required test and failure scenarios** Overlap two report runs with equal task IDs and distinct versions. Exercise admission denial and an invalid run input.
  - **Design questions** Who owns run identity? May two caller identifiers collide? When do mutable and immutable observations diverge?
  - **Primary reading** [JLS final field semantics](https://docs.oracle.com/javase/specs/jls/se25/html/jls-17.html#jls-17.5).
  - **Review focus** Check identity dimensions and monitor whether data from the newer version leaks into an older run.
  - **Definition of Done** Demonstrate isolation and admission behavior with targeted human tests and review.

### T002 — Evaluate dependency readiness and impossible prerequisites

- [ ] T002 [US1] Evaluate dependency readiness and impossible prerequisites (`flow-core/src/main/java/io/flowengine/core/`).
  - **Dependencies** T001.
  - **Context and reason** A graph's topology alone cannot decide whether a join can run after failure or skipped execution.
  - **Learning objectives** Evaluate three-way eligibility, compare scanning versus completion-driven evaluation, and reason about dependent progress.
  - **Constraints and invariants** FR-002, FR-005, INV-002. Follow the all-upstream-success rule for the initial slice.
  - **Expected behavior and acceptance** Expose readiness, waiting and upstream-blocked states with attributable reasons. A disconnected ready task remains independent of blocked ancestors elsewhere.
  - **Required test and failure scenarios** Use diamond, independent branches, a failed required upstream, multiple ready roots, and a join with only one completed prerequisite. Replay the eligibility query without mutation.
  - **Design questions** Which facts are authoritative and which could be derived? How can a join that will never be ready become observable?
  - **Primary reading** [MIT topological sort lecture](https://ocw.mit.edu/courses/6-006-introduction-to-algorithms-fall-2011/resources/lecture-14-depth-first-search-dfs-topological-sort/) and [Airflow task dependencies](https://airflow.apache.org/docs/apache-airflow/3.4.0/core-concepts/tasks.html).
  - **Review focus** Look for confusion between a topological ordering, logical readiness and admission.
  - **Definition of Done** Demonstrate fixture outcomes and justify a human-chosen readiness design.

## Phase 3 — User Story 2 (P2)

Use a controlled executor boundary to stop capacity returning and then free it.

### T003 — Establish bounded dispatch and explicit refusal

- [ ] T003 [US2] Establish bounded dispatch and explicit refusal (`flow-core/src/main/java/io/flowengine/core/`).
  - **Dependencies** T002.
  - **Context and reason** Eligible reporting tasks can outnumber executor slots. Dropping refusal or turning it into a fake body failure hides overload.
  - **Learning objectives** Model backpressure across coordination and execution, and explicit ownership transfer.
  - **Constraints and invariants** FR-003, FR-004, NFR-002, INV-002. Apply the [dispatch contract](contracts/dispatch.md) and the local admission bound in [data-model.md](data-model.md). Keep graph and executor implementation dependencies outside the domain.
  - **Expected behavior and acceptance** Concurrent admissions respect limits. A valid saturating request is explicitly refused with no body or attempt entry and can progress when capacity returns. A permanent start refusal settles with cause.
  - **Required test and failure scenarios** Hold workers and fill the configured budget. Race candidate submissions, then release a body. Inject permanent pre-start refusal and verify distinct consequences.
  - **Design questions** Where does acceptance become authoritative? Does temporary refusal retain an extra backlog? Can it cause a busy loop?
  - **Primary reading** [ThreadPoolExecutor](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/concurrent/ThreadPoolExecutor.html).
  - **Review focus** Check queue, run and total accepted-work limits independently and inspect no-body evidence.
  - **Definition of Done** Run refusal, progress and capacity scenarios and obtain review.

### T004 — Account for fast and duplicate outcome observations

- [ ] T004 [US2] Account for fast and duplicate outcome observations (`flow-core/src/main/java/io/flowengine/core/`).
  - **Dependencies** T003.
  - **Context and reason** An executor can finish while the scheduler is still receiving the submission result. Repeated reports or concurrent parents can incorrectly release a slot or schedule one join twice.
  - **Learning objectives** Reason about publication, ownership, duplicate evidence and causal ordering.
  - **Constraints and invariants** FR-004, NFR-001, INV-003. Preserve attributable Execution Attempt identity in [data-model.md](data-model.md).
  - **Expected behavior and acceptance** Accept at most one outcome and release per attempt. A join starts once despite fast completion, duplicate input or two parents becoming terminal concurrently.
  - **Required test and failure scenarios** Control acceptance/report crossover, simultaneous final parents, repeated reports, and false reports with another run's identity. Include one terminal cause at each observed result.
  - **Design questions** Which operation can apply final evidence? What makes the proof independent of callback thread and result ordering?
  - **Primary reading** [JLS §17.4](https://docs.oracle.com/javase/specs/jls/se25/html/jls-17.html#jls-17.4) and [CompletableFuture](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/concurrent/CompletableFuture.html).
  - **Review focus** Check ownership and duplicate protection rather than relying on a single measured schedule.
  - **Definition of Done** Provide controlled interleaving evidence and an argument for safe publication.

## Phase 4 — User Story 3 (P3)

Run a failure branch beside a successful branch, then race a fresh run submission with closure.

### T005 — Publish bounded diagnostics and explicit run outcomes

- [ ] T005 [US3] Publish bounded diagnostics and explicit run outcomes (`flow-core/src/main/java/io/flowengine/core/`).
  - **Dependencies** T004.
  - **Context and reason** Successful cleanup and a separate failed branch can coexist; operators need the actual cause and identity without allowing a slow observer to stall coordination.
  - **Learning objectives** Practice outcome aggregation, bounded observability, and separating observer from authority.
  - **Constraints and invariants** FR-005, FR-007, INV-001, INV-004. Follow the Observation model in [data-model.md](data-model.md).
  - **Expected behavior and acceptance** Expose independent task outcomes, failures, and stable run results only after all tasks settle. Report diagnostic identity and bounded retention behavior.
  - **Required test and failure scenarios** Use a failed parent, successful independent branch, downstream blocked task and slow/interrupted observer. Ensure observation behavior never changes the run outcome.
  - **Design questions** What data must remain directly observable? Can a diagnostic caller block progress or hold unbounded memory?
  - **Primary reading** [Java Flight Recorder module](https://docs.oracle.com/en/java/javase/25/docs/api/jdk.jfr/module-summary.html) for structured runtime evidence and [ExecutorService](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/concurrent/ExecutorService.html) for observation boundaries.
  - **Review focus** Check run aggregations and whether observer handling affects worker progress.
  - **Definition of Done** Show bounded observations, attribution and aggregation tests and request review.

### T006 — Close and drain the local runtime

- [ ] T006 [US3] Close and drain the local runtime (`flow-core/src/main/java/io/flowengine/core/`).
  - **Dependencies** T005.
  - **Context and reason** An operator must stop new runs while the last stages of admitted runs still need access to execution resources.
  - **Learning objectives** Reason about graceful closure, finite observer waits, actual termination and limits of in-memory recovery.
  - **Constraints and invariants** FR-006, INV-004, NFR-001. Internal task admission continues for accepted runs until normal drain.
  - **Expected behavior and acceptance** A racing new run either joins the drain or is rejected. Closure and observed drain are stable and distinguish finite wait expiry and interruption.
  - **Required test and failure scenarios** Race close and run admission in both orders, drain a waiting DAG after its last upstream completes, hold a body past an observation budget, and demonstrate no remaining owned workers after terminal drain.
  - **Design questions** What survives a fresh JVM? Which accepted run facts would be needed after loss of CompletableFuture state?
  - **Primary reading** [ExecutorService](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/concurrent/ExecutorService.html) and [CompletionStage](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/concurrent/CompletionStage.html).
  - **Review focus** Look for prematurely closing the work adapter, lost accepted runs, and resource leakage after failing observations.
  - **Definition of Done** Run the targeted and reactor checks, record the recovery thought experiment for SPEC-006, and obtain review.

## Dependencies & Execution Order

Follow the explicitly listed task prerequisites. Runtime tests depend on the relevant ownership, policy and lifetime contracts. Keep each review scoped to a task and its observed evidence.

| Success criterion | Task evidence |
| --- | --- |
| SC-001 | T001 and T002 exercise overlapping versioned runs and a join waiting on its own prerequisites. |
| SC-002 | T003 and T004 demonstrate explicit saturation, resumed eligibility, and one body and release under repeated and concurrent evidence. |
| SC-003 | T005 and T006 demonstrate attributable upstream failure and distinct expiry, closure and drain observations. |

## Implementation Strategy

Deliver the first user story as a narrow local slice, then expand to later stories. Build only the selected task. The maintainer writes the code and tests, requests review, and approves completed task status.

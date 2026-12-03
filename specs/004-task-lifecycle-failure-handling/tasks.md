# Tasks — Task Lifecycle and Failure Handling

**Feature** `SPEC-004`

**Input** [Requirements](spec.md), [plan](plan.md), [research](research.md), and [quickstart](quickstart.md). Task IDs are feature-local. Choose production and test filenames as part of the exercise.

## Phase 1 — Setup and foundations

Verify Java 25 and confirm the plan's prerequisites against the actual preceding implementation. Read the associated requirements before designing a concrete API.

## Phase 2 — User Story 1 (P1)

Advance authoritative elapsed time manually while comparing each retained execution outcome and the next-attempt eligibility.

### T001 — Define legal lifecycle and immutable attempt history

- [ ] T001 [US1] Define legal lifecycle and immutable attempt history (`flow-core/src/main/java/io/flowengine/core/`).
  - **Dependencies** SPEC-003.
  - **Context and reason** An operator needs to distinguish a failed physical invocation from the logical state of a task that will retry.
  - **Learning objectives** Separate attempt records, Task Instance state, elapsed time information, authority and lifetime.
  - **Constraints and invariants** FR-001, NFR-001, INV-001. Follow the conceptual transition and compatibility boundaries in [lifecycle](contracts/lifecycle.md). Keep rules separate from executor-specific types and preview APIs.
  - **Expected behavior and acceptance** Observe a stable execution history with identities and attributable sources. One attempt decision cannot be reopened by a later failure or success signal.
  - **Required test and failure scenarios** Exercise success, ordinary failure, illegal transition, repeated completion, and mismatched attempt identity. Read history from an earlier observation after a later attempt becomes visible.
  - **Design questions** What evidence grants the right to change an outcome? Where does a generic mutation API permit invalid history?
  - **Primary reading** [JLS §17.4](https://docs.oracle.com/javase/specs/jls/se25/html/jls-17.html#jls-17.4) on publication and [Airflow tasks](https://airflow.apache.org/docs/apache-airflow/stable/concepts/tasks.html) for reference terminology.
  - **Review focus** Check state authority, legal transitions, and representation-independent immutability.
  - **Definition of Done** Provide a transition argument plus human tests and obtain review.

### T002 — Bound retries and preserve their timing evidence

- [ ] T002 [US1] Bound retries and preserve their timing evidence (`flow-core/src/main/java/io/flowengine/core/`).
  - **Dependencies** T001.
  - **Context and reason** A transient ledger failure may recover. Retrying a permanent error unnecessarily consumes capacity and may repeat side effects.
  - **Learning objectives** Model policy, bounded retry history, an explicit time boundary and recovery assumptions.
  - **Constraints and invariants** FR-002, NFR-002, INV-001. Retry construction and classifiers remain design decisions.
  - **Expected behavior and acceptance** Demonstrate a next attempt only after retry classification, earliest eligible time and prior body exit. Retain failure history through success or exhaustion.
  - **Required test and failure scenarios** Vary transient versus permanent failure, limits equal to one and greater, deadline prior to retry time, and prior-body-exit arriving late. Replay old failure evidence after the retry starts.
  - **Design questions** What distinguishes policy from execution? What if a failure class is ambiguous because an external effect may have succeeded?
  - **Primary reading** [Java 25 Clock](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/time/Clock.html) and [Future](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/concurrent/Future.html).
  - **Review focus** Check retry delay and body-exit preconditions, distinct attempt identities, and bounded attempt counting.
  - **Definition of Done** Use controllable time and demonstrate both a successful retry and an exhausted policy.

## Phase 3 — User Story 2 (P2)

Schedule events in both observable orders for start/cancel, completion/cancel, and completion/expiry.

### T003 — Decide timeouts against competing completions

- [ ] T003 [US2] Decide timeouts against competing completions (`flow-core/src/main/java/io/flowengine/core/`).
  - **Dependencies** T002.
  - **Context and reason** A deadline can pass while another participant reports success. Local evidence needs an unambiguous cutoff.
  - **Learning objectives** Distinguish elapsed duration from wall clocks, arbitrate conflicting observations, and reason about delayed events.
  - **Constraints and invariants** FR-003, FR-005, INV-001 and INV-002. At elapsed deadline, normal completion loses if no earlier decision stands.
  - **Expected behavior and acceptance** Publish one stable terminal result and separate interruption/exit evidence. An execution that continues holding its resource remains visible.
  - **Required test and failure scenarios** Reorder completion just before, at and after deadline. Delay deadline notification, shift wall clock independently, let a late success arrive after timeout, and hold a body beyond the accepted outcome.
  - **Design questions** At what event is observed time authoritative? What if the observer is delayed? Does cancelling a result imply a worker stopped?
  - **Primary reading** [System.nanoTime](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/lang/System.html#nanoTime()) and [CompletableFuture](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/concurrent/CompletableFuture.html).
  - **Review focus** Inspect exact boundary behavior and the proof that no early release occurs.
  - **Definition of Done** Demonstrate controlled time, cutoff and resource-hold scenarios and obtain review.

### T004 — Cancel at task and run boundaries

- [ ] T004 [US2] Cancel at task and run boundaries (`flow-core/src/main/java/io/flowengine/core/`).
  - **Dependencies** T003.
  - **Context and reason** An operator may cancel a task before it starts or cancel the whole workflow with retries pending.
  - **Learning objectives** Specify cancellation linearization, cooperative interruption, and queued versus running resource lifecycles.
  - **Constraints and invariants** FR-004, FR-005, INV-002, INV-003. Preserve existing terminal history and the body exit requirement.
  - **Expected behavior and acceptance** A cancelled scope admits no future starts or retries. Repeated cancellation is harmless and a running uncooperative task retains its execution slot until exit.
  - **Required test and failure scenarios** Race prestart and cancellation, completion and cancellation, retry wait and run cancellation, and shutdown observation against ignored interruption. Establish both real no-start and actual eventual exit evidence.
  - **Design questions** Which boundary orders cancellation against body start? How do cancellation of one task and cancellation of its run relate to descendants?
  - **Primary reading** [Thread interruption](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/lang/Thread.html) and [Future](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/concurrent/Future.html).
  - **Review focus** Check scope authority, stale signals, capacity isolation, and cleanup under every observed ordering.
  - **Definition of Done** Provide race timelines and tests mapped to [failure scenarios](failure-scenarios.md), with no claim of forced stop.

## Phase 4 — User Story 3 (P3)

Drive parent outcome combinations and independently verify the trigger classification and run outcome.

### T005 — Add branching and distinguish terminal trigger outcomes

- [ ] T005 [US3] Add branching and distinguish terminal trigger outcomes (`flow-core/src/main/java/io/flowengine/core/`).
  - **Dependencies** T004.
  - **Context and reason** A report branch can be intentionally skipped, and a downstream task must decide readiness without confusing skip and failure.
  - **Learning objectives** Practice three-way eligibility, declared branch control, policy compatibility and explicit final evidence.
  - **Constraints and invariants** FR-006, INV-004. Preserve the initial all-success behavior for older definitions. Follow [trigger rules](contracts/trigger-rules.md).
  - **Expected behavior and acceptance** Support roots, selected branch entries, all-success, all-done, one-success, one-failed and skip-tolerant decisions. Late or repeated branch evidence cannot select a different path.
  - **Required test and failure scenarios** Cover mixed final and retrying parents, all-skipped, direct failure and upstream-blocked, cancellation and a witness before other parents finish. Attempt branch metadata that violates exclusivity.
  - **Design questions** What direct-parent outcomes are admissible for each rule? Can an early ready decision coexist with pending upstream work and a closed run?
  - **Primary reading** [Airflow DAG trigger rules](https://airflow.apache.org/docs/apache-airflow/stable/core-concepts/dags.html#trigger-rules) and [Airflow task concepts](https://airflow.apache.org/docs/apache-airflow/stable/core-concepts/tasks.html).
  - **Review focus** Trace topology independence, branch version compatibility, and impossible outcomes that must settle.
  - **Definition of Done** Provide policy matrix evidence and review, including old definition semantics.

### T006 — Verify run aggregation and trace lifecycle evidence

- [ ] T006 [US3] Verify run aggregation and trace lifecycle evidence (`flow-core/src/main/java/io/flowengine/core/`).
  - **Dependencies** T005.
  - **Context and reason** An audit path can succeed after a critical report task fails. Operators need to see actual failure and body-loitering evidence.
  - **Learning objectives** Practice aggregate final-state reasoning and bounded diagnostic design.
  - **Constraints and invariants** FR-007, NFR-002, INV-001–004.
  - **Expected behavior and acceptance** Show stable run outcomes for success, failure and cancellation. A later completed cleanup or body cannot erase earlier failure evidence.
  - **Required test and failure scenarios** End-to-end fixture with exhausted retry and successful cleanup, workflow cancellation after earlier failure, a late body exit and repeated result reporting. Run all scenario-specific tests plus reactor checks.
  - **Design questions** What facts need retention for later recovery? Which summary is derived and how is its consistency verified?
  - **Primary reading** [Airflow Dag Runs](https://airflow.apache.org/docs/apache-airflow/stable/core-concepts/dag-run.html) and [JFR module](https://docs.oracle.com/en/java/javase/25/docs/api/jdk.jfr/module-summary.html).
  - **Review focus** Inspect diagnostic capacity, failure aggregation, and the difference between attempts, logical tasks and worker drain.
  - **Definition of Done** Record a reviewer-readable event timeline and verification outcomes.

## Dependencies & Execution Order

Follow the explicitly listed task prerequisites. Runtime tests depend on the relevant ownership, policy and lifetime contracts. Keep each review scoped to a task and its observed evidence.

| Success criterion | Task evidence |
| --- | --- |
| SC-001 | T001 and T002 retain attempts through a future retry, terminal failure, or success and keep unsettled parent evidence separate. |
| SC-002 | T003 and T004 exercise event orderings at deadline and cancellation and account for occupancy until a genuine body exit. |
| SC-003 | T005 and T006 exercise intentional skip, alternative trigger rules, and preserved run failure after cleanup succeeds. |

## Implementation Strategy

Deliver the first user story as a narrow local slice, then expand to later stories. Build only the selected task. The maintainer writes the code and tests, requests review, and approves completed task status.

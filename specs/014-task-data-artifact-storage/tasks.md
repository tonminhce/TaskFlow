# Tasks — Task Data Passing and Artifact Storage

**Feature** `SPEC-014`

**Inputs** [Specification](spec.md), [plan](plan.md), [research](research.md), [behavioral contracts](contracts/behavior.md), and [quickstart](quickstart.md).

**Paths** Use existing core/worker and persistence boundaries selected by SPEC-011. Keep file-specific behavior in the reviewed storage adapter boundary. Evidence belongs with the task review. Existing module boundaries and filenames are revalidated upon activation.

**Engineering loop** These tasks keep their original field names. Read them as: **Reproduce** → *Problem and context*; **Understand** → *Learning objectives* and *Design questions*; **Design** → *Constraints and invariants*; **Build** → *Expected behavior*; **Prove** → *Acceptance criteria* and *Required test scenarios*; **Evaluate** → the *Evaluate* bullet. See the [engineering loop](../../docs/learning/ENGINEERING_LOOP.md).

## Phase 1 — Setup and foundation

Confirm [SPEC-011](../011-remote-workers-leases-fencing/spec.md) against actual contracts. Verify JDK 25 and the current wrapper. The implementation task list starts with T003.

## Phase 1b — Small typed outputs (US1, US2)

Each new task follows the [engineering loop](../../docs/learning/ENGINEERING_LOOP.md).

### T001 — Pass small outputs between tasks

- [ ] T001 [US1] Let a task publish a small output and a downstream task read it, XCom-style.
  - **Dependencies** SPEC-011 prerequisite gate.
  - **Reproduce** Store a 50 MB output in a metadata row. Measure scheduler query latency, table size, WAL volume and heap while the scheduler loads task rows.
  - **Understand** Explain why Airflow documents XCom for small values only, how a
    large row is stored out of line by TOAST, and why output size must not affect scheduling cost.
  - **Design** Choose the output identity (run, task, attempt, key), which attempt's output a reader sees
    after a retry, a size limit, and where the limit is enforced.
  - **Build** Small output publication and reading through the execution API (FR-007).
  - **Prove** Retry overwriting versus attempt-scoped outputs, oversized rejection, a stale worker publishing (fencing from SPEC-011), and cross-run isolation.
  - **Evaluate** Measure scheduler query cost with and without outputs stored in the hot table.
  - **Read** [Airflow XCom](https://airflow.apache.org/docs/apache-airflow/stable/core-concepts/xcoms.html), [PostgreSQL TOAST](https://www.postgresql.org/docs/current/storage-toast.html).
  - **Done when** Output semantics and measurements are reviewed.

### T002 — Type the wiring at the erasure boundary

- [ ] T002 [US2] Declare typed task inputs and outputs and reject incompatible wiring before a run starts.
  - **Dependencies** T001, SPEC-002 T005.
  - **Reproduce** Wire a task that produces `List<String>` into one that expects `Map<String, BigDecimal>`. Observe the failure at runtime, deep inside the consumer, after upstream work was wasted.
  - **Understand** Explain generics and type erasure (JLS §4.6), why `Class<T>` tokens cannot
    express `List<String>`, super-type tokens, and what must be checked when values cross a serialized boundary.
  - **Design** Choose a small supported type vocabulary and descriptor, and the validation boundary
    (definition freeze or run start). Moved here from the original SPEC-002 because only now does a consumer exist.
  - **Build** Typed declarations and wiring validation (FR-008).
  - **Prove** Compatible wires, scalar-versus-collection mismatch, a missing declared output, and a
    descriptor read back from SPEC-008's stored definition format.
  - **Evaluate** State what the compiler checks, what your validator checks, and what remains a runtime risk.
  - **Read** [JLS §4.6](https://docs.oracle.com/javase/specs/jls/se25/html/jls-4.html#jls-4.6), Neal Gafter, "Super Type Tokens", *Effective Java* on typesafe heterogeneous containers.
  - **Done when** The supported and unsupported wiring boundary is reviewed.

## Phase 2 — User Story 3 (P3)

Transfer a known synthetic multi-gigabyte fixture under a measured bounded heap, then independently compare expected byte count and digest.

### T003 — Define bounded metadata and scoped references
- [ ] T003 [US3] Design the reference and small metadata contract for one run-level task output and its authorized consumers.
  - **Dependencies** T002.
  - **Reproduce** Pass a file path string as a task output, then move or overwrite the file before the consumer reads it. The consumer silently reads the wrong bytes or fails with no attributable cause.
  - **Evaluate** Compare location-addressed and content-addressed references for identity, deduplication and cleanup.
  - **Problem and context** The scheduler should move output identities without moving large application bytes.
  - **Learning objectives** Claim Check, identity and scope, immutability, media and digest semantics.
  - **Constraints and invariants** Reference identity retains unique visibility and small metadata bounds. (INV-001, INV-003, INV-004).
  - **Expected behavior** Consumers can state which bytes they expect before resolving a reference.
  - **Acceptance criteria** Independent workers agree on accepted metadata and reject invalid scope or oversized metadata.
  - **Required test scenarios** Supported type, invalid identifier, cross-run access, large inlined value, changed format metadata. Failure cases FS-005.
  - **Design questions** Which identity keys the public reference, and which establish storage placement? How do compatibility and scope affect resolution?
  - **Primary sources** [Airflow XCom](https://airflow.apache.org/docs/apache-airflow/stable/core-concepts/xcoms.html) · [Enterprise Integration Patterns Claim Check](https://www.enterpriseintegrationpatterns.com/patterns/messaging/StoreInLibrary.html) · [Java 25 MessageDigest](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/security/MessageDigest.html).
  - **Review focus** Check metadata limits, content leakage and reference immutability.
  - **Definition of Done** Provide behavioral examples and storage/Epoch boundary assumptions.
  - **Traceability** FR-001, NFR-001.

### T004 — Bound streaming transfer and verify integrity
- [ ] T004 [US3] Implement streaming ingestion and retrieval with explicit integrity and buffered resource limits.
  - **Dependencies** T003.
  - **Reproduce** Read a 2 GiB input with `Files.readAllBytes` under `-Xmx512m` and capture the `OutOfMemoryError`. Then forget to close streams in a loop and hit the file-descriptor limit (`ulimit -n`).
  - **Evaluate** Sweep buffer sizes and compare stream copy with `FileChannel.transferTo`, using SPEC-003 methods. Record heap, throughput and open descriptors.
  - **Problem and context** Large files and compressed inputs can exhaust heap, disk or descriptors while leaving incomplete bytes.
  - **Learning objectives** Java NIO, byte-oriented verification, interruption, file resource ownership.
  - **Constraints and invariants** Advertise the difference between bytes transferred, validated bytes and logical publication. (INV-001, INV-004).
  - **Expected behavior** Complete valid streams report consistent size and digest, and interrupted or malformed streams fail without publishing.
  - **Acceptance criteria** Transfer a 3 GiB fixture under a smaller declared heap budget and independently verify its content and budget claims.
  - **Required test scenarios** Short reads, interrupted transfer, disk unavailable, digest mismatch, undersized output and decoded-size limit. Failure cases FS-001, FS-005.
  - **Design questions** What does one verified representation mean with compression? How will you measure memory and open resources without changing the workload?
  - **Primary sources** [Java 25 Files](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/nio/file/Files.html) · [Java 25 FileChannel](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/nio/channels/FileChannel.html) · [Java 25 MessageDigest](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/security/MessageDigest.html).
  - **Review focus** Inspect bounded buffering, interruption cleanup and how integrity failure is reported before success.
  - **Definition of Done** Supply the independent digest, storage evidence and measured resource bounds.
  - **Traceability** FR-002, NFR-001, SC-001.

## Phase 3 — User Story 4 (P4)

Publish a small artifact from one worker and resolve from another sharing the declared filesystem access, then test unavailable and stale cases.

### T005 — Bind immutable bytes to an authorized output
- [ ] T005 [US4] Establish separate physical and logical publication with current ownership and repeat-request handling.
  - **Dependencies** T004.
  - **Reproduce** Write the artifact directly at its final path, kill the writer halfway, and let a consumer read the partial file.
  - **Evaluate** Compare temp file + `force` + atomic rename + directory `force` (SPEC-007 T005) with content-addressed naming, for crash safety and stale-writer protection.
  - **Problem and context** A writer can finalize bytes then lose its metadata response, or an old worker can outlive its authority.
  - **Learning objectives** Unknown outcomes, release/epoch safety, data publication and transaction boundaries.
  - **Constraints and invariants** Logical commit requires validated available physical bytes and current owner. Binding remains immutable. (INV-001, INV-002, INV-005).
  - **Expected behavior** Compatible replays re-observe the result. Conflicting or stale writes cannot alter a prior reference or its content.
  - **Acceptance criteria** Exercise failures in all three publication windows without resolving orphan or partial bytes as accepted.
  - **Required test scenarios** Cancel before finalization, crash after finalization, commit before acknowledgement loss, stale attempt finishing late. Failure cases FS-001, FS-002, FS-003.
  - **Design questions** What evidence separates physical validity, commitment and user acknowledgement? How can physical namespace design protect immutable bytes against stale activity?
  - **Primary sources** [Enterprise Integration Patterns Claim Check](https://www.enterpriseintegrationpatterns.com/patterns/messaging/StoreInLibrary.html) · [Java 25 Files](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/nio/file/Files.html) · [Java 25 FileChannel](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/nio/channels/FileChannel.html) · [PostgreSQL transaction isolation](https://www.postgresql.org/docs/18/transaction-iso.html).
  - **Review focus** Check stale authority at logical commit and the persistent effects an old writer can still cause.
  - **Definition of Done** Provide before/after failure timelines and an immutability argument.
  - **Traceability** FR-003, SC-002, SC-003.

### T006 — Resolve authorized artifact references across workers
- [ ] T006 [US4] Make published references accessible via authorized streaming and explicit storage-scope rules.
  - **Dependencies** T005.
  - **Reproduce** Resolve a reference from a second worker that mounts the storage root at a different path or not at all, and observe a missing or wrong file reported as success.
  - **Evaluate** Write down what your shared filesystem actually guarantees (for NFS, close-to-open consistency), and when an object store would change the contract.
  - **Problem and context** Different worker JVMs may see different storage or lose access after a reference commits.
  - **Learning objectives** Logical authority versus availability, portable reference semantics, read failure and compatibility.
  - **Constraints and invariants** Authorized resolution uses an allowed scope and never grants access to staging or mutable identities. (INV-001, INV-002, INV-003).
  - **Expected behavior** A compatible second worker reads the accepted bytes, and incompatible or degraded reads are explicit.
  - **Acceptance criteria** Prove resolution from a second JVM sharing the declared root and document inaccessible, retired or corrupt results separately.
  - **Required test scenarios** Path unavailable, protected existing reference, invalid cross-scope reference, identical replay, stale result request. Failure cases FS-002, FS-003, FS-005.
  - **Design questions** What does your storage adapter actually guarantee across these hosts? When is a streaming read safe to treat as a complete success?
  - **Primary sources** [Airflow XCom](https://airflow.apache.org/docs/apache-airflow/stable/core-concepts/xcoms.html) · [Enterprise Integration Patterns Claim Check](https://www.enterpriseintegrationpatterns.com/patterns/messaging/StoreInLibrary.html) · [Java 25 Files](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/nio/file/Files.html) · [Java 25 MessageDigest](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/security/MessageDigest.html).
  - **Review focus** Check authorization and independence from process-local storage assumptions.
  - **Definition of Done** Show both compatible and incompatible worker topologies and evidence for reference identity through failures.
  - **Traceability** FR-004, SC-002.

## Phase 4 — User Story 5 (P5)

Stop the writer at storage and metadata boundaries, reopen artifact access and inspect a deterministic retention run.

### T007 — Reconcile abandoned storage safely
- [ ] T007 [US5] Differentiate partial, unbound, active and retired artifact states and validate bounded cleanup.
  - **Dependencies** T006.
  - **Reproduce** Delete files older than N minutes and run it while a slow publication is still committing its binding and a reader is streaming an old artifact.
  - **Evaluate** Compare grace-period mark-and-sweep with reference tracking for safety, cost and restart behaviour.
  - **Problem and context** Concurrent retirements, readers and uncertain publication outcomes can otherwise delete live bytes.
  - **Learning objectives** Retention invariants, reconciliation, reader/writer protection, restartable maintenance.
  - **Constraints and invariants** Cleanup cannot treat physical old age alone as proof of no protected use. (INV-001, INV-003, INV-005).
  - **Expected behavior** Recoverable candidates are classified, eligible orphans eventually retire, and live references remain sound.
  - **Acceptance criteria** Inject maintenance restart and a read/publish race and show that attempts and live references remain protected.
  - **Required test scenarios** Crash during retire, body still writing without authority, unbound bytes after lost commit, active reader, permanent missing storage. Failure cases FS-002, FS-004, FS-005.
  - **Design questions** How does maintenance distinguish eligibility for deletion from inability to confirm a binding? What is safe if shared storage temporarily disappears?
  - **Primary sources** [Enterprise Integration Patterns Claim Check](https://www.enterpriseintegrationpatterns.com/patterns/messaging/StoreInLibrary.html) · [Java 25 Files](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/nio/file/Files.html) · [PostgreSQL transaction isolation](https://www.postgresql.org/docs/18/transaction-iso.html).
  - **Review focus** Inspect stale observations and windows in which read access becomes protected.
  - **Definition of Done** Document retention rules and produce a recovery trace with live objects and abandoned candidates.
  - **Traceability** FR-005, NFR-001, NFR-002, SC-003, SC-004.

### T008 — Validate large streaming processing and diagnostics
- [ ] T008 [US5] Run a representative transform against successfully published inputs and compare resource and integrity evidence.
  - **Dependencies** T007.
  - **Reproduce** Implement the transform by collecting lines into a `List<String>`, and feed it a highly compressible input (a small "zip bomb") with no decoded-size limit.
  - **Evaluate** Measure throughput, heap and CPU for buffer sizes and compression levels, and record the compression ratio versus CPU trade-off.
  - **Problem and context** Small fixtures can hide whole-file buffering, compression amplification and slow consumer resource leaks.
  - **Learning objectives** Streaming transformation, workload equivalence, compression trade-offs, reproducible resource measurement.
  - **Constraints and invariants** Report input/output byte sizes, limits and status; keep event content and raw storage identifiers out of metrics. (INV-001, INV-003, INV-004).
  - **Expected behavior** A large bounded processing run produces a small verified outcome with reproducible diagnostics and explicit failure results.
  - **Acceptance criteria** Demonstrate 3 GiB processing and one compressed input that violates a declared decoded limit. Contrast resource usage with the accepted smaller fixture.
  - **Required test scenarios** Slow reader, read cancellation, truncated compressed stream, unavailable storage, intentional conversion error. Failure cases FS-001, FS-005.
  - **Design questions** Which budgets reflect system safety and which reflect a chosen experiment? What is the evidence that the transform reads incrementally?
  - **Primary sources** [Java 25 Files](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/nio/file/Files.html) · [Java 25 FileChannel](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/nio/channels/FileChannel.html) · [Java 25 MessageDigest](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/security/MessageDigest.html) · [PostgreSQL transaction isolation](https://www.postgresql.org/docs/18/transaction-iso.html).
  - **Review focus** Inspect metrics for separate phases and correctness between successful and interrupted outcomes.
  - **Definition of Done** Submit reproducible workload and diagnostics, integrity comparisons, and scope of throughput/leak observations.
  - **Traceability** FR-006, NFR-001, NFR-002, SC-001, SC-004.

## Phase 5 — User Story 6 (P6)

Read finished and live task logs through the control plane, independent of the worker that ran the attempt.

### T009 — Ship and serve task logs from remote workers
- [ ] T009 [US6] Publish each attempt's log as an artifact and serve live logs by offset through the control plane.
  - **Dependencies** T006, SPEC-006 T009.
  - **Reproduce** Leave logs on the worker's disk only. Kill the worker after the task finishes and show the log is gone. Then serve a live log by re-reading the whole file on every request and measure the cost on a 1 GiB log.
  - **Evaluate** Compare your design with Airflow's two paths (worker log server while running, remote logging after the attempt) and record what an operator sees in the gap between them.
  - **Problem and context** Operators debug failures from logs, but the worker that wrote them may be gone, and a running attempt's log keeps growing.
  - **Learning objectives** Reusing a publication path for a new artifact kind, offset-based streaming reads, live versus published sources of truth, authorization on diagnostic data.
  - **Constraints and invariants** A published log is immutable and attempt-scoped. Live reads never block the attempt's writer. Secrets masked at capture stay masked. (INV-001, INV-002, INV-004).
  - **Expected behavior** Finished logs are served from published artifacts, running logs from the owning worker by offset, and missing logs as incomplete with a reason.
  - **Acceptance criteria** Read a finished log after the worker is killed, follow a live log across a log rotation or truncation marker, and see an incomplete log reported after a worker crash before publication.
  - **Required test scenarios** Worker gone after publication, worker crash before publication, reader faster than writer, reader slower than writer, unauthorized reader, very large log. Failure cases FS-001, FS-002, FS-005.
  - **Design questions** Who owns the live log while the attempt runs, and when does ownership move to the published artifact? What does an offset mean once a truncation marker is inserted?
  - **Primary sources** [Airflow logging for tasks](https://airflow.apache.org/docs/apache-airflow/stable/administration-and-deployment/logging-monitoring/logging-tasks.html) · [Java 25 FileChannel](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/nio/channels/FileChannel.html).
  - **Review focus** Check that live and published reads agree on content and offsets, and that the writer never waits for a reader.
  - **Definition of Done** Submit the three log-source scenarios with evidence and the comparison with Airflow.
  - **Traceability** FR-009, SC-005.

## Dependencies & Execution Order

| Task | Prerequisites | Coverage |
| --- | --- | --- |
| T001 | SPEC-011 | FR-007 |
| T002 | T001, SPEC-002 T005 | FR-008 |
| T003 | T002 | FR-001, NFR-001, INV-001, INV-003, INV-004, FS-005 |
| T004 | T003 | FR-002, NFR-001, INV-001, INV-004, SC-001, FS-001, FS-005 |
| T005 | T004 | FR-003, INV-001, INV-002, INV-005, SC-002, SC-003, FS-001, FS-002, FS-003 |
| T006 | T005 | FR-004, INV-001, INV-002, INV-003, SC-002, FS-002, FS-003, FS-005 |
| T007 | T006 | FR-005, NFR-001, NFR-002, INV-001, INV-003, INV-005, SC-003, SC-004, FS-002, FS-004, FS-005 |
| T008 | T007 | FR-006, NFR-001, NFR-002, INV-001, INV-003, INV-004, SC-001, SC-004, FS-001, FS-005 |
| T009 | T006, SPEC-006 T009 | FR-009, INV-001, INV-002, INV-004, SC-005, FS-001, FS-002, FS-005 |

## Implementation Strategy

Start with small typed outputs (T001–T002), which SPEC-015 needs. Then validate small-stream correctness, then exercise cross-worker publication and retention before running the large transfer and compression laboratory. Run the feature evidence and review before the maintainer approves the task. Report hypotheses and measurements separately.

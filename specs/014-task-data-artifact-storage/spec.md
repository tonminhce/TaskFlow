# Feature Specification — Task Data Passing and Artifact Storage

**Feature** `SPEC-014` · `014-task-data-artifact-storage`

**Created** 2026-12-03

**Revised** 2026-12-05 — Was SPEC-012. Moved before mapping and extended with small typed outputs (from the old SPEC-002 typed wiring), because mapping needs task outputs.

**Revised** 2026-12-06 — Adds shipping and serving per-attempt task logs from remote workers (User Story 6, T009).

**Status** Prepared for manual work after prerequisite review

**Input** [Roadmap SPEC-014](../../docs/ROADMAP.md#spec-014--task-data-passing-and-artifact-storage). Publish and consume immutable Artifact References while transferring large bytes through bounded streams and recovering interrupted storage work.

## Problem and learning objectives

Tasks need to hand results to their successors. A count or a file path is small. A transformed ledger is gigabytes. A worker transforms a multi-gigabyte transaction file and another worker aggregates its result. Putting the byte stream in Workflow Run metadata would tie scheduler contention, database growth and heap use to payload size. A durable reference gives the control plane a bounded contract and lets storage expose its independent failure boundary.

- Pass small typed outputs between tasks (XCom-style) and validate wiring at the erasure boundary.
- Separate control-plane data from payload storage using the Claim Check pattern.
- Reason about file streams, channels, bounded buffers, checksums, compression, interruption and cancellation.
- Coordinate durable visibility across filesystem and PostgreSQL without assuming atomic cross-system commit.
- Make reference integrity, cleanup, and retention observable within a declared storage topology.

## Reproduce first

1. Store a 50 MB task output in a metadata row and measure the effect on scheduler queries.
2. Read a 2 GiB output with `Files.readAllBytes` under `-Xmx512m`.
3. Publish an artifact by writing it in place, kill the writer halfway, and let a reader consume the partial file.

## Scope

Small structured metadata and opaque Artifact References, file-backed streaming staging and publication, bounded transfer and one streaming transform, checksum-tracked verification, and restart-aware orphan reconciliation. Task logs captured on workers (SPEC-006 T009) are published as attempt-scoped artifacts and served to operators, including while the attempt runs. Exhibit two worker JVMs that share compatible access to the same storage root.

### Non-goals

Full object-store integration, a distributed filesystem, resumable transfer protocol with multipart upload, universal host or disk-loss durability, deduplication across workflows, and byte payloads in orchestration metadata.

## User Scenarios & Testing

### User Story 1 — Pass a small output downstream (P1)

A `count-rows` task publishes a row count that `validate` reads.

1. A downstream task reads the output of the upstream's successful attempt. Oversized values are rejected.

### User Story 2 — Reject incompatible wiring before running (P2)

1. A typed input wired to an incompatible output is rejected before the run starts, with an attributable diagnostic.

### User Story 3 — Stream large data into a publishable artifact (P3)

A worker reads and transforms a large ledger export incrementally and registers a small Artifact Reference.

**Why this priority** Bounded transfer and integrity are prerequisites for safe publication.

**Independent test** Transfer a known synthetic multi-gigabyte fixture under a measured bounded heap, then independently compare expected byte count and digest.

**Acceptance scenarios**

1. Given a valid source and current execution ownership, when a large bounded transfer completes, then immutable verified bytes become eligible for reference publication without requiring an in-memory copy.
2. Given a transfer is canceled or corrupted, when publication is requested, then no successful logical artifact binding becomes visible.

### User Story 4 — Resolve a small reference after publication (P4)

A downstream worker reads published output without direct mutation of orchestration tables.

**Why this priority** An authoritative reference and authorized resolver protect consistency and isolation across workers.

**Independent test** Publish a small artifact from one worker and resolve from another sharing the declared filesystem access, then test unavailable and stale cases.

**Acceptance scenarios**

1. Given bytes are durable within the declared storage assumptions, when the current execution owner publishes a binding, then downstream authorized reads can resolve the expected artifact via its immutable reference.
2. Given a worker loses acknowledgement or ownership, when it retries identical or conflicting publication, then the earlier committed observation is stable or the stale/conflicting operation is rejected.

### User Story 5 — Recover publication failures and apply retention (P5)

An operator needs interrupted bytes cleaned up while references and active readers remain sound.

**Why this priority** A process crash or storage outage creates orphan candidates and uncertain liveness; cleanup must protect known valid bindings.

**Independent test** Stop the writer at storage and metadata boundaries, reopen artifact access and inspect a deterministic retention run.

**Acceptance scenarios**

1. Given physical bytes exist without a confirmed metadata binding, when reconciliation runs, then the bytes remain invisible to ordinary resolution and are eligible for cleanup only under the approved safe policy.
2. Given a published reference or active reader is protected by policy, when cleanup runs or is interrupted, then it cannot leave a misleading successful resolution.

### User Story 6 — Read a task's log from anywhere (P6)

An operator reads the log of attempt 2 of a failed task through the control
plane, after the worker that ran it is gone, and follows the live log of a task
that is still running on another worker.

**Why this priority** It reuses streaming transfer, publication and authorized
resolution for the data operators read most.

**Independent test** Run a task on one worker, kill the worker after the task
finishes, then read the log from the control plane. Follow a running task's log
from the control plane while it writes.

**Acceptance scenarios**

1. Given an attempt has finished and its log was published, when its worker is gone, then the log is readable through the control plane with its integrity verified.
2. Given an attempt is running, when an operator follows its log from an offset, then new lines arrive without reading the whole log again, and the stream ends when the attempt's final log is published.
3. Given the worker dies before publishing, then the log is reported as incomplete with the last known offset, never as missing without explanation.

### Edge cases and failure scenarios

- Interrupted or failed copy, storage exhausted or unavailable, and excessive uncompressed output.
- Crash between physical finalization and authoritative metadata binding or before publisher acknowledgement.
- Stale worker publishing conflicting bytes for the same output, and simultaneous cleanup with publication or authorized read.
- Mismatched digest, incompatible storage locality, invalid reference and expired retention.

See the [failure scenarios](failure-scenarios.md) for the initial state, failure point, expected outcome, recovery condition, and validation.

## Prior art

Airflow passes small values as XCom rows keyed by DAG, run, task and map index, and documents XCom for small data only. A provider offers an object-storage XCom backend that stores large values externally behind a reference, which is a Claim Check ([research](../../docs/research/AIRFLOW_ARCHITECTURE.md)). Its TaskFlow API infers wiring from Python function calls, without static types.

## Requirements

### Functional requirements

- **FR-001** Task and workflow metadata MUST carry only bounded small metadata or an Artifact Reference. A reference MUST identify immutable bytes within a declared storage scope and enough integrity and media-type information for authorized consumers to interpret outcomes.
- **FR-002** Artifact ingestion and retrieval MUST stream with bounded buffers from a declared storage root and expose measured byte count and integrity status. Partial or mismatched bytes MUST be distinguishable from success.
- **FR-003** Publication MUST expose a logical reference only after a validated physical artifact is available within the supported durability model and the current authorized owner commits the binding. A published binding MUST remain immutable and repeated matching publication MUST be idempotent.
- **FR-004** Resolving a published reference MUST verify scope and authorization and produce an explicit outcome for missing, inaccessible, retired, corrupt or incompatible storage. Unsafe, stale, incomplete, and cross-run references MUST NOT yield a successful authorized resolution.
- **FR-005** Recovery MUST distinguish incomplete writes, unbound completed objects, published bindings, and retired objects. Bounded reconciliation and retention MUST preserve protected references and operations. A policy-based retirement MUST preserve binding history, mark it retired explicitly for future resolves, and leave any protected reads safe.
- **FR-006** Process a synthetic multi-gigabyte ledger with streaming transform and optional lossless compression controlled by declared resource budgets. Publish small outcome metadata and measure bytes, memory and failure behavior; oversized or interrupted work MUST produce a stable failure result.

- **FR-007** Tasks MUST be able to publish small outputs identified by run, task and attempt, within a documented size limit, readable by downstream tasks through the execution API. Stale owners MUST NOT publish.
- **FR-008** Task inputs and outputs MUST be declarable with a supported type vocabulary. Incompatible wiring MUST be rejected before the run starts.
- **FR-009** Each attempt's log MUST be published as an attempt-scoped artifact after the attempt ends, through the same bounded streaming and publication path. While the attempt runs, the control plane MUST serve the live log from the owning worker by offset, with authorization. A log that was never published MUST be reported as incomplete with its last known offset.

### Non-functional requirements

- **NFR-001** Bound heap, buffering, concurrent streams, staging disk budget, and decompressed byte length independently. Publish assumptions about filesystem topology, failure coverage, and reader/writer process placement.
- **NFR-002** Emit bounded-dimension counters and timing for bytes transferred, publication results, integrity failures and orphan cleanup. Keep content, complete storage paths, tokens and unbounded identity out of metric labels.

### Key entities

- **Task output** A small typed value identified by run, task instance, attempt and key, with a documented size limit and attempt-scoped visibility. Only the current owner can publish it (FR-007).
- **Type descriptor** A value from the supported type vocabulary, stored with the definition in the SPEC-008 format and compared at wiring validation and when a value is read back (FR-008).
- **Artifact Reference** Opaque pointer plus integrity, format and length information.
- **Physical artifact** Bytes independently held by a file-backed storage adapter.
- **Publication intent** Request to associate one validated artifact with an authorized execution outcome.
- **Staging object** Temporary physical data owned by a write attempt.
- **Retention decision** Operator-visible lifecycle eligibility for cleanup or retirement.
- **Attempt log** The output of one attempt: live on its worker while running, then an immutable published artifact.

See the [conceptual model](data-model.md) and [behavioral contracts](contracts/behavior.md).

### Correctness invariants

| ID | Type | Property | Evidence |
| --- | --- | --- | --- |
| INV-001 | Safety | Public references never resolve to staging or partially validated objects, and immutable published identity never aliases different bytes. | Inject failures in stream, finalization, metadata binding and repeated publication. |
| INV-002 | Safety | Only an authorized current publisher can commit a logical output, with repeated compatible requests preserving immutable prior acceptance. | Race different owners, retry after lost response, and verify accepted reference and bytes. |
| INV-003 | Safety | Logical references and active protected operations remain safe during cleanup. Missing, inaccessible or stale artifacts yield explicit errors. | Race cleanup with publication and reader acquisition and observe states, then verify missing or corrupted bytes never silently succeed. |
| INV-004 | Safety | Transfers do not exceed configured stream, disk staging, decoded-byte or buffer/heap constraints, and metadata carries bounded data only. | Process a dataset larger than the declared heap budget with limited concurrent streams and fail oversized compressed input. |
| INV-005 | Liveness | Discovered orphan candidates eventually can be retired if no protected references/operations persist and storage is available. | Restart during write and after finalization, progress bounded reconciliation, and verify live output remains resolvable. |

### Project invariant mapping

- **INV-001** Immutable artifact identity and visibility. [Project invariant 010](../../docs/architecture/INVARIANTS.md#inv-010).
- **INV-002** Current publication authority and external bytes. [Project invariant 006](../../docs/architecture/INVARIANTS.md#inv-006) · [Project invariant 007](../../docs/architecture/INVARIANTS.md#inv-007) · [Project invariant 010](../../docs/architecture/INVARIANTS.md#inv-010) · [Project invariant 011](../../docs/architecture/INVARIANTS.md#inv-011).
- **INV-003** Retention and protected access. [Project invariant 010](../../docs/architecture/INVARIANTS.md#inv-010).
- **INV-004** Streaming and staging budgets. [Project invariant 001](../../docs/architecture/INVARIANTS.md#inv-001) · [Project invariant 010](../../docs/architecture/INVARIANTS.md#inv-010).
- **INV-005** Conditional orphan recovery. [Project invariant 008](../../docs/architecture/INVARIANTS.md#inv-008) · [Project invariant 010](../../docs/architecture/INVARIANTS.md#inv-010).

## Success Criteria

### Measurable outcomes

- **SC-001** Transfer and verify at least a 3 GiB synthetic fixture with a smaller recorded heap budget and independent digest while concurrent stream and staging budgets hold.
- **SC-002** After a lost publication response and stale retry, observe one stable authorized output binding and exact original bytes resolved across two worker JVMs in the supported topology.
- **SC-003** For interruption before completion, after finalization before bind, and after binding before acknowledgement, enumerate recoverable observed states and never resolve staging data or orphan bytes as successful output.
- **SC-004** Exercise bounded reconciliation and declared retention with protected readers, incompatible storage locality, and a corrupt artifact. After recovery return the documented result for each.
- **SC-005** A finished attempt's log is readable through the control plane after its worker is gone, a running attempt's log can be followed by offset from another process, and an unpublished log is reported as incomplete.

## Assumptions and dependencies

**Dependencies** [SPEC-011](../011-remote-workers-leases-fencing/spec.md).

- SPEC-011 provides authorization and epoch checks for current publication authority. The baseline uses shared visibility of a declared file storage root across the two worker JVMs or explicit incompatible topology.
- Baseline durability covers process failure/restart while the underlying supported volume remains available. Claims about hardware or power loss require separate filesystem and device evidence.
- The size and digest refer to the declared stored representation. Any compressed input has a distinct decoded size budget. Content verification can fail while reading, and a partial transfer is never accepted as a successful verified result.
- Byte storage and authoritative metadata commits are separate. Byte finalization without a binding is a recoverable orphan risk, and a missing published object's bytes is explicit degradation even if metadata history is intact.

## Clarifications

### Session 2026-12-03

- Reference identity and accepted task outcome must agree even if mechanical finalization is possible from stale workers. Storage adapters enforce immutability independently of the metadata check.
- Object storage can be evaluated later using an equivalent observability and failure contract. The baseline exercises Java NIO and a documented file topology.
- Verification and retention details remain maintainer decisions. Ordinary reads use an authorized reference and observable completion integrity.

## Testing expectations and Definition of Done

Use independent content digests, deterministic process interruptions, a large synthetic stream, and measured memory/disk/resource budgets. Exercise one supported cross-worker storage topology and one incompatible topology. The maintainer authors the evidence and submits the design reasoning, failure outcomes, and applicable compatibility decisions for review. Only the maintainer approves completion.

## Prerequisites and reading

Know JDK I/O and NIO stream lifecycle, transaction boundaries, idempotent publication, and why an external effect precedes or follows a durable acknowledgement. [Airflow XCom](https://airflow.apache.org/docs/apache-airflow/stable/core-concepts/xcoms.html) · [Enterprise Integration Patterns Claim Check](https://www.enterpriseintegrationpatterns.com/patterns/messaging/StoreInLibrary.html) · [Java 25 Files](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/nio/file/Files.html) · [Java 25 FileChannel](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/nio/channels/FileChannel.html) · [Java 25 MessageDigest](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/security/MessageDigest.html) · [PostgreSQL transaction isolation](https://www.postgresql.org/docs/18/transaction-iso.html).

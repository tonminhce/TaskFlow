# Feature Specification — Artifact Storage and Data Processing

**Feature** `SPEC-012` · `012-artifact-storage-data-processing`

**Created** 2026-12-03

**Status** Prepared for manual work after prerequisite review

**Input** [Roadmap SPEC-012](../../docs/ROADMAP.md#spec-012--artifact-storage-and-data-processing). Publish and consume immutable Artifact References while transferring large bytes through bounded streams and recovering interrupted storage work.

## Problem and learning objectives

A worker transforms a multi-gigabyte transaction file and another worker aggregates its result. Putting the byte stream in Workflow Run metadata would tie scheduler contention, database growth and heap use to payload size. A durable reference gives the control plane a bounded contract and lets storage expose its independent failure boundary.

- Separate control-plane data from payload storage using the Claim Check pattern.
- Reason about file streams, channels, bounded buffers, checksums, compression, interruption and cancellation.
- Coordinate durable visibility across filesystem and PostgreSQL without assuming atomic cross-system commit.
- Make reference integrity, cleanup, and retention observable within a declared storage topology.

## Scope

Small structured metadata and opaque Artifact References, file-backed streaming staging and publication, bounded transfer and one streaming transform, checksum-tracked verification, and restart-aware orphan reconciliation. Exhibit two worker JVMs that share compatible access to the same storage root.

### Non-goals

Full object-store integration, a distributed filesystem, resumable transfer protocol with multipart upload, universal host or disk-loss durability, deduplication across workflows, and byte payloads in orchestration metadata.

## User Scenarios & Testing

### User Story 1 — Stream large data into a publishable artifact (P1)

A worker reads and transforms a large ledger export incrementally and registers a small Artifact Reference.

**Why this priority** Bounded transfer and integrity are prerequisites for safe publication.

**Independent test** Transfer a known synthetic multi-gigabyte fixture under a measured bounded heap, then independently compare expected byte count and digest.

**Acceptance scenarios**

1. Given a valid source and current execution ownership, when a large bounded transfer completes, then immutable verified bytes become eligible for reference publication without requiring an in-memory copy.
2. Given a transfer is canceled or corrupted, when publication is requested, then no successful logical artifact binding becomes visible.

### User Story 2 — Resolve a small reference after publication (P2)

A downstream worker reads published output without direct mutation of orchestration tables.

**Why this priority** An authoritative reference and authorized resolver protect consistency and isolation across workers.

**Independent test** Publish a small artifact from one worker and resolve from another sharing the declared filesystem access, then test unavailable and stale cases.

**Acceptance scenarios**

1. Given bytes are durable within the declared storage assumptions, when the current execution owner publishes a binding, then downstream authorized reads can resolve the expected artifact via its immutable reference.
2. Given a worker loses acknowledgement or ownership, when it retries identical or conflicting publication, then the earlier committed observation is stable or the stale/conflicting operation is rejected.

### User Story 3 — Recover publication failures and apply retention (P3)

An operator needs interrupted bytes cleaned up while references and active readers remain sound.

**Why this priority** A process crash or storage outage creates orphan candidates and uncertain liveness; cleanup must protect known valid bindings.

**Independent test** Stop the writer at storage and metadata boundaries, reopen artifact access and inspect a deterministic retention run.

**Acceptance scenarios**

1. Given physical bytes exist without a confirmed metadata binding, when reconciliation runs, then the bytes remain invisible to ordinary resolution and are eligible for cleanup only under the approved safe policy.
2. Given a published reference or active reader is protected by policy, when cleanup runs or is interrupted, then it cannot leave a misleading successful resolution.

### Edge cases and failure scenarios

- Interrupted or failed copy, storage exhausted or unavailable, and excessive uncompressed output.
- Crash between physical finalization and authoritative metadata binding or before publisher acknowledgement.
- Stale worker publishing conflicting bytes for the same output, and simultaneous cleanup with publication or authorized read.
- Mismatched digest, incompatible storage locality, invalid reference and expired retention.

See the [failure scenarios](failure-scenarios.md) for the initial state, failure point, expected outcome, recovery condition, and validation.

## Requirements

### Functional requirements

- **FR-001** Task and workflow metadata MUST carry only bounded small metadata or an Artifact Reference. A reference MUST identify immutable bytes within a declared storage scope and enough integrity and media-type information for authorized consumers to interpret outcomes.
- **FR-002** Artifact ingestion and retrieval MUST stream with bounded buffers from a declared storage root and expose measured byte count and integrity status. Partial or mismatched bytes MUST be distinguishable from success.
- **FR-003** Publication MUST expose a logical reference only after a validated physical artifact is available within the supported durability model and the current authorized owner commits the binding. A published binding MUST remain immutable and repeated matching publication MUST be idempotent.
- **FR-004** Resolving a published reference MUST verify scope and authorization and produce an explicit outcome for missing, inaccessible, retired, corrupt or incompatible storage. Unsafe, stale, incomplete, and cross-run references MUST NOT yield a successful authorized resolution.
- **FR-005** Recovery MUST distinguish incomplete writes, unbound completed objects, published bindings, and retired objects. Bounded reconciliation and retention MUST preserve protected references and operations. A policy-based retirement MUST preserve binding history, mark it retired explicitly for future resolves, and leave any protected reads safe.
- **FR-006** Process a synthetic multi-gigabyte ledger with streaming transform and optional lossless compression controlled by declared resource budgets. Publish small outcome metadata and measure bytes, memory and failure behavior; oversized or interrupted work MUST produce a stable failure result.

### Non-functional requirements

- **NFR-001** Bound heap, buffering, concurrent streams, staging disk budget, and decompressed byte length independently. Publish assumptions about filesystem topology, failure coverage, and reader/writer process placement.
- **NFR-002** Emit bounded-dimension counters and timing for bytes transferred, publication results, integrity failures and orphan cleanup. Keep content, complete storage paths, tokens and unbounded identity out of metric labels.

### Key entities

- **Artifact Reference** Opaque pointer plus integrity, format and length information.
- **Physical artifact** Bytes independently held by a file-backed storage adapter.
- **Publication intent** Request to associate one validated artifact with an authorized execution outcome.
- **Staging object** Temporary physical data owned by a write attempt.
- **Retention decision** Operator-visible lifecycle eligibility for cleanup or retirement.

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

## Assumptions and dependencies

**Dependencies** [SPEC-008](../008-distributed-workers-execution-api/spec.md).

- SPEC-008 provides authorization and epoch checks for current publication authority. The baseline uses shared visibility of a declared file storage root across the two worker JVMs or explicit incompatible topology.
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

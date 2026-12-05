# Feature Specification — Durability Laboratory: a Write-Ahead Journal

**Feature** `SPEC-007` · `007-durability-write-ahead-journal`

**Prepared** 2026-12-05

**Status** Prepared for manual work after SPEC-006. Requires acceptance of [ADR 0007](../../docs/adr/0007-durability-laboratory-before-postgresql.md) at activation.

**Input** [Roadmap SPEC-007](../../docs/ROADMAP.md#spec-007--durability-laboratory-a-write-ahead-journal-new). Added by the [curriculum review](../../docs/CURRICULUM_REVIEW.md).

## Problem and learning objectives

The local engine forgets everything when its JVM dies. Before handing durability
to PostgreSQL, build the smallest thing that provides it: an append-only journal
of lifecycle events that can rebuild run state after a crash. Doing so teaches
what PostgreSQL's WAL, `fsync`, checkpoints and `synchronous_commit` actually
do, and why they cost what they cost.

Learn write-ahead logging, the difference between process crash and OS crash,
the page cache, `FileChannel.force`, record framing and checksums, torn writes,
recovery by replay (event sourcing), snapshots and log compaction, atomic
rename and directory `fsync`, and group commit as a concurrency design.

## Reproduce first

1. Write events through a `BufferedOutputStream`, acknowledge them, and
   `kill -9` the process (using the SPEC-006 supervisor). Count acknowledged but missing events.
2. Write without `force()`, then simulate an OS crash with a fault-injecting
   file layer that discards unforced writes. Count losses again, and explain why
   step 1 alone could not show them.
3. Truncate the journal in the middle of the last record and watch a naive reader crash or misread.
4. Call `force()` after every event and measure events per second.

## Scope

A standalone `flow-journal` module: an append-only segment file of framed,
checksummed records, a recovery scan, a replay that rebuilds SPEC-005 run state,
group commit, snapshots with compaction, and a crash-test harness. The journal
is a **laboratory and comparator**. It is not the system's durable authority:
PostgreSQL takes that role in SPEC-008 ([ADR 0005](../../docs/adr/0005-postgresql-first.md),
[Constitution VI](../../.specify/memory/constitution.md)).

### Non-goals

Replication, multi-writer journals, indexing, a query language, a general
storage engine, and production use.

## User Scenarios & Testing

### User Story 1 — Never lose an acknowledged event (P1)

**Independent test** The crash harness kills the writer at random points and checks recovery against the acknowledgement log.

1. Every event acknowledged before a crash is recovered.
2. Recovery returns a prefix of the written events. Nothing appears that was never written, and a torn tail is detected and discarded.

### User Story 2 — Rebuild run state by replay (P2)

**Independent test** Run a workflow, crash the process, recover, and compare rebuilt state with a reference.

1. Replaying the journal reproduces the same run, task instance and attempt states.
2. Replaying twice gives the same state (replay is deterministic and idempotent).

### User Story 3 — Make durability affordable (P3)

**Independent test** Measure throughput and latency with per-event `force()` and with group commit at several concurrency levels.

1. Group commit increases throughput under concurrency without acknowledging any event before it is durable.

### User Story 4 — Bound the journal's size (P4)

**Independent test** Run until the log exceeds a threshold, snapshot, compact, crash at every step, and recover.

1. Recovery after compaction gives the same state as without it.
2. A crash at any point in snapshot or compaction leaves a recoverable state.

### Edge cases

- A crash during the length prefix, during the payload, and during the checksum.
- A zero-filled tail, which some file systems produce after a crash.
- A crash after rename but before the directory is forced.
- A disk-full error during append. The writer must fail closed.
- Writers interrupted while waiting for group commit.

## Requirements

### Functional requirements

- **FR-001** An append MUST be acknowledged only after its bytes are durable under the declared durability model (`force` semantics on the target OS and file system).
- **FR-002** Each record MUST be framed and checksummed so that recovery detects torn, truncated, zero-filled and corrupted records, and stops at the first invalid record.
- **FR-003** Recovery MUST rebuild SPEC-005 run, task and attempt state by replaying valid records in order. Replay MUST be deterministic and idempotent.
- **FR-004** Group commit MUST let concurrent writers share one `force` while acknowledging each writer only after a `force` that covers its record.
- **FR-005** Snapshot and compaction MUST bound journal size and remain crash-safe at every step, using atomic rename and directory durability.
- **FR-006** A crash-test harness MUST kill the writer process and simulate OS crashes through a fault-injecting file layer, and MUST check FR-001 and FR-002 automatically.
- **FR-007** The group-commit design MUST document (Constitution III): which thread owns the append position and the set of waiting writers; the happens-before edge from `force` completion to acknowledgement; interruption of a waiting writer, whose record may still become durable and is therefore reported as *outcome unknown*, not failed; `force` failure, in which every covered waiter fails and the journal fails closed; and shutdown, which resolves pending waiters before the file closes.

### Nonfunctional requirements

- **NFR-001** `flow-journal` is pure JDK. It depends on domain and core types only through an event format the maintainer designs.
- **NFR-002** Record the OS, file system and disk, and what `force` guarantees on each, including the macOS `fsync` caveat (investigate `F_FULLFSYNC`). Durability claims are scoped to them.

### Invariants

| ID | Property | Evidence |
| --- | --- | --- |
| INV-001 | Acknowledged implies recovered. | Crash harness with an acknowledgement log. |
| INV-002 | Recovered events are a prefix of written events. No invented or reordered event appears. | Crash harness and fault-injected corruption. |
| INV-003 | Replay(state) is deterministic. Replaying twice equals replaying once. | Replay comparison tests. |
| INV-004 | Compaction preserves the recovered state. | Crash at each compaction step. |

## Success Criteria

- **SC-001** Thousands of randomized crash points with zero acknowledged-event losses and zero invalid recoveries.
- **SC-002** A crashed workflow resumes from rebuilt state.
- **SC-003** A latency/throughput table for per-event `force` versus group commit at 1, 4, 16 and 64 writers.
- **SC-004** Compaction with crash safety demonstrated at every step.

## Prior art

- PostgreSQL's WAL writes, then forces, the log before acknowledging commit. `commit_delay` and `commit_siblings` implement group commit, and `synchronous_commit = off` trades durability for latency. Compare in SPEC-008.
- Temporal stores each workflow's **event history** and rebuilds state by
  replaying it, the same idea as FR-003 ([other systems](../../docs/research/OTHER_SYSTEMS.md)).
- Kafka segments and log compaction, LevelDB/RocksDB WAL plus SSTables, and
  SQLite's rollback journal and WAL modes are variations on this design.
- "All File Systems Are Not Created Equal" (OSDI 2014) and the 2018 PostgreSQL
  "fsyncgate" incident show how `fsync` error handling breaks durability assumptions.

## Definition of Done

All tasks demonstrated, the crash harness passes, the durability model is
documented, and the maintainer approves completion.

# Tasks — Durability Laboratory: a Write-Ahead Journal

**Feature** `SPEC-007`

**Input** [Requirements](spec.md), [plan](plan.md), [research](research.md),
[quickstart](quickstart.md). Code goes in a new `flow-journal` module created at
activation. Each task follows the [engineering loop](../../docs/learning/ENGINEERING_LOOP.md).

## Phase 1 — Setup

Accept or reject [ADR 0007](../../docs/adr/0007-durability-laboratory-before-postgresql.md).
Ask for the `flow-journal` module scaffolding. Reuse SPEC-005 T006's list of lifecycle events.

## Phase 2 — User Story 1 (P1)

### T001 — Separate process crashes from OS crashes

- [ ] T001 [US1] Append events durably and prove what each crash type loses.
  - **Dependencies** SPEC-006 T005, SPEC-005 T006.
  - **Reproduce** (a) Buffer writes in user space, acknowledge, `kill -9` the
    child process: acknowledged events vanish. (b) Use plain `FileChannel.write`
    without `force`, `kill -9`: nothing is lost. Explain why. (c) Build a
    fault-injecting file layer that keeps unforced writes in a "volatile" buffer and
    drops them on a simulated OS crash, and show the loss.
  - **Understand** Explain user-space buffers, the kernel page cache, `write`
    versus `fsync`/`fdatasync`, `FileChannel.force(boolean metadata)`, disk write
    caches, and what macOS `fsync` does and does not guarantee.
  - **Design** Define "acknowledged" (FR-001) and the durability model you claim.
  - **Build** An append API that acknowledges only after `force`.
  - **Prove** Crash tests with the real `kill -9` and the simulated OS crash, both checked against an acknowledgement log (INV-001).
  - **Evaluate** Measure the `force` latency distribution on your machine.
  - **Read** [FileChannel.force](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/nio/channels/FileChannel.html#force(boolean)),
    *Database Internals* ch. 5 (WAL), *DDIA* ch. 3, Pillai et al., "All File Systems Are Not Created Equal" (OSDI 2014),
    [PostgreSQL WAL reliability](https://www.postgresql.org/docs/current/wal-reliability.html).
  - **Done when** Both crash types are reproduced and explained, and the durability model is written.

### T002 — Frame and checksum records, survive torn writes

- [ ] T002 [US1] Detect torn, truncated, zero-filled and corrupted records during recovery.
  - **Dependencies** T001.
  - **Reproduce** Write records as raw bytes with a length prefix only. Truncate
    mid-record, zero-fill the tail, and flip one byte. Show the naive reader
    crashing, looping, or returning garbage.
  - **Understand** Explain why sector writes are atomic only up to some size,
    why a length prefix alone is unsafe, and what CRC32C detects and does not detect.
  - **Design** Choose the record format (length, checksum, type, payload,
    perhaps a sequence number) and the recovery rule: stop at the first invalid record and truncate.
  - **Build** Framing and the recovery scan (FR-002, INV-002).
  - **Prove** Fault-injected corruption at every byte offset of the last record, and a corrupted middle record.
  - **Evaluate** Decide what recovery should do with a corrupt *middle* record. Stop, skip, or refuse to start? Justify.
  - **Read** [CRC32C](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/zip/CRC32C.html),
    the [LevelDB log format](https://github.com/google/leveldb/blob/main/doc/log_format.md).
  - **Done when** All corruption cases are detected and review is requested.

## Phase 3 — User Story 2 (P2)

### T003 — Rebuild run state by replay

- [ ] T003 [US2] Recover SPEC-005 run state from the journal.
  - **Dependencies** T002.
  - **Reproduce** Record only "current state" snapshots instead of events, crash
    between two updates of different tasks, and show a state that never existed.
  - **Understand** Explain event sourcing, why replay must be deterministic
    (no wall clock, randomness or iteration-order dependence during apply), and why Temporal requires deterministic workflow code.
  - **Design** Decide the event schema, its versioning, and how replay reuses the SPEC-005 state machine.
  - **Build** Replay that rebuilds runs, task instances and attempts (FR-003, INV-003).
  - **Prove** Crash a running workflow, recover, compare with a reference, and replay twice.
  - **Evaluate** Note what a restart does with attempts that were RUNNING at the crash. SPEC-008 and SPEC-011 refine this.
  - **Read** Martin Fowler, [Event Sourcing](https://martinfowler.com/eaaDev/EventSourcing.html),
    [Temporal history service](https://github.com/temporalio/temporal/blob/main/docs/architecture/history-service.md).
  - **Done when** Replay is proven deterministic and review is requested.

## Phase 4 — User Story 3 (P3)

### T004 — Group commit

- [ ] T004 [US3] Share `force` calls among concurrent writers without early acknowledgement.
  - **Dependencies** T001.
  - **Reproduce** Run 64 concurrent writers that each `force` their own record, and measure throughput collapsing to roughly 1 / fsync latency.
  - **Understand** Explain the leader/follower group-commit design: one thread forces
    on behalf of all writes appended so far, and each writer waits until the forced
    position covers its record. Relate it to PostgreSQL `commit_delay`.
  - **Design** Choose the coordination mechanism (your SPEC-001 primitives, `Condition`, or a dedicated flusher thread) and the batching trigger (size, time, or "whenever the previous force finishes").
  - **Build** Group commit and its documented concurrency semantics (FR-004, FR-007).
  - **Prove** No writer is acknowledged before a covering force (fault-injection test),
    interruption while waiting, and the force failing (all waiters must fail).
  - **Evaluate** A latency/throughput table at 1, 4, 16 and 64 writers (SC-003), using SPEC-003 methods.
  - **Read** [PostgreSQL WAL configuration](https://www.postgresql.org/docs/current/wal-configuration.html), the 2018 PostgreSQL "fsyncgate" mailing-list thread.
  - **Done when** Correctness tests and the measurement table are reviewed.

## Phase 5 — User Story 4 (P4)

### T005 — Snapshot and compact safely

- [ ] T005 [US4] Bound journal size with crash-safe snapshots.
  - **Dependencies** T003.
  - **Reproduce** Write a snapshot in place and crash halfway. Then write to a temporary file and rename without forcing the directory, and simulate an OS crash.
  - **Understand** Explain atomic rename, why the directory entry needs its own
    `force`, and the snapshot-then-truncate ordering.
  - **Design** Define the snapshot format, the point at which old segments may be deleted, and the recovery rule when both exist.
  - **Build** Snapshot and compaction (FR-005, INV-004).
  - **Prove** Crash at every step of the procedure, and compare recovered state with an uncompacted replay.
  - **Evaluate** Compare snapshot frequency against recovery time and write amplification.
  - **Read** [Files.move ATOMIC_MOVE](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/nio/file/StandardCopyOption.html#ATOMIC_MOVE),
    Kafka [log compaction](https://kafka.apache.org/documentation/#compaction).
  - **Done when** Crash safety at every step is demonstrated.

### T006 — Run the crash harness and compare with a database

- [ ] T006 [US1] Validate the journal under randomized crashes and write the comparison for SPEC-008.
  - **Dependencies** T004, T005.
  - **Reproduce** Run the harness against the T001 buffered variant and confirm that it fails.
  - **Understand** Explain why random crash points find bugs that hand-picked points miss, and the limits of a simulated disk.
  - **Design** Choose crash point distribution, workload, and the invariant checks.
  - **Build** The harness (FR-006).
  - **Prove** Thousands of runs with zero violations (SC-001), plus the seeds of any failures fixed along the way.
  - **Evaluate** Write a one-page note: what PostgreSQL will give you that your journal does not
    (concurrent transactions, indexes, MVCC, replication, tooling), and what it will cost.
  - **Read** [SQLite testing](https://www.sqlite.org/testing.html) (crash testing section).
  - **Done when** The harness results and the comparison note are reviewed.

## Dependencies & Execution Order

```text
T001 → T002 → T003 → T005 ─┐
  └──→ T004 ───────────────┴→ T006
```

## Traceability

| Success criterion | Tasks |
| --- | --- |
| SC-001 | T001, T002, T006 |
| SC-002 | T003 |
| SC-003 | T004 |
| SC-004 | T005 |

NFR-001 is checked at module setup and in T003 (event format boundary). NFR-002 is evidenced in T001 and T004.

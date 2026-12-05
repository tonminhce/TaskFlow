# Research — Durability Laboratory: a Write-Ahead Journal

**Feature** `SPEC-007` · **Prepared** 2026-12-05

## Decisions and alternatives

### Process crash versus OS crash

**Evidence** Data written with `write` survives a process crash in the page cache. Only `fsync` (`FileChannel.force`) makes it survive an OS crash or power loss, subject to the device. [PostgreSQL WAL reliability](https://www.postgresql.org/docs/current/wal-reliability.html).

**Implication for FlowEngine** The crash harness needs a simulated disk to show OS-crash loss.

### Torn writes and framing

**Evidence** LevelDB frames log records with length, type and CRC in fixed blocks. [LevelDB log format](https://github.com/google/leveldb/blob/main/doc/log_format.md).

**Implication for FlowEngine** Recovery stops at the first invalid record.

### Group commit

**Evidence** PostgreSQL `commit_delay` lets concurrent commits share one WAL flush. [WAL configuration](https://www.postgresql.org/docs/current/wal-configuration.html).

**Implication for FlowEngine** A concurrency design exercise that reuses SPEC-001 skills.

## Questions to carry into the design review

- What exactly have you promised when you acknowledge an append?
- What does your recovery do with a corrupt record in the middle?
- What would PostgreSQL give you that this journal never will?

## Prior art

See the Prior art section of [spec.md](spec.md), the [Airflow research](../../docs/research/AIRFLOW_ARCHITECTURE.md) and [other systems](../../docs/research/OTHER_SYSTEMS.md).

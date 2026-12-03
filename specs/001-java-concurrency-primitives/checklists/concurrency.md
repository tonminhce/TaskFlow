# Concurrency Requirements Checklist — SPEC-001

**Purpose** Check that the written queue and executor contracts can be reviewed
and tested before manual implementation.

**Created** 2026-12-03

**Feature** [Specification](../spec.md) · [Plan](../plan.md)

Checked items record a requirements-quality review.

## Queue safety and progress

- [x] CHK001 Do the requirements define capacity, item validity, FIFO ordering, and duplicate item accounting? (FR-001, INV-001)
- [x] CHK002 Do they specify both full and empty waits, interruption before entry, and the allowed race outcomes? (FR-002, FR-003)
- [x] CHK003 Do they state the producer-to-consumer visibility guarantee and progress assumptions? (FR-004, NFR-001)

## Admission and results

- [x] CHK004 Is the backlog boundary distinct from the worker bound, and is a full-backlog submission outcome explicit? (FR-005, FR-006, INV-002)
- [x] CHK005 Do requirements distinguish null success, failure, cancellation, and observer interruption? (FR-007, FR-008, FR-011)
- [x] CHK006 Are the publication guarantees for task inputs and outcomes distinct from cancellation of a still-running task? (FR-009)

## Cancellation and shutdown

- [x] CHK007 Is queued cancellation defined in terms of both execution and available capacity, including repeated cancellation? (FR-010, NFR-002)
- [x] CHK008 Are running cancellation, terminal outcome races, and interrupt isolation across worker reuse testable? (FR-011–013)
- [x] CHK009 Is an admission race during shutdown accounted for and is graceful shutdown repeatable? (FR-014, INV-005)
- [x] CHK010 Are actual worker exit, termination timing, wait interruption, and invalid budgets specified? (FR-015)
- [x] CHK011 Does the specification require controlled interleavings, bounded tests, and cleanup evidence? (NFR-003)

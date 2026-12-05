# Requirements Quality Checklist — Task Lifecycle and Failure Handling

**Feature** `SPEC-005` · **Prepared** 2026-12-03

## Requirement clarity

- [ ] CHK001 Does permitted transition wording distinguish Task Instance history, attempt outcome and body activity? [FR-001, FR-005]
- [ ] CHK002 Do retry and deadline rules state the boundary, negative controls, limit, backoff cap and jitter? [FR-002, FR-003]
- [ ] CHK003 Does run cancellation bar new starts and retries without rewriting earlier decisions? [FR-004, INV-003]
- [ ] CHK004 Is release tied to actual exit or proven never-started? [FR-005, INV-002]
- [ ] CHK005 Are skip, failure, cancellation and a nonterminal retry distinguishable in trigger cases? [FR-006, contracts/trigger-rules.md]
- [ ] CHK006 Does run aggregation retain required failure evidence? [FR-007, SC-003]
- [ ] CHK007 Is an uncooperative body and resulting progress limit explicit? [Assumptions, INV-002]
- [ ] CHK008 Are tests specified as observable timelines without prescribing concurrency mechanisms? [NFR-002, failure-scenarios.md]

## Review scope

Each item assesses the wording of the specification and its linked contracts. Evidence of working software belongs to the human implementation review.

# Requirements Quality Checklist — Workflow Definition and DAG Model

**Feature** `SPEC-002` · **Prepared** 2026-12-03

## Requirement clarity

- [ ] CHK001 Are logical workflow identity and version immutability stated separately from structural equality? [FR-001, FR-002]
- [ ] CHK002 Are graph input errors, component membership and root conditions enumerated? [FR-003, FR-004]
- [ ] CHK003 Is deterministic presentation separate from graph validity? [FR-004]
- [ ] CHK004 Are scheduler graph queries and their complexity obligations stated without choosing a representation? [FR-005]
- [ ] CHK005 Is detection of an unhandled task kind stated as an observable obligation? [FR-006]
- [ ] CHK006 Does every invariant name observable evidence and an admissible negative case? [INV-001–004]
- [ ] CHK007 Are representation comparisons bounded to declared fixtures and evidence? [NFR-001]
- [ ] CHK008 Do success criteria describe outcomes without choosing code or graph algorithms? [SC-001–004]

## Review scope

Each item assesses the wording of the specification and its linked contracts. Evidence of working software belongs to the human implementation review.

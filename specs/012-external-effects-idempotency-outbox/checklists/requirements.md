# Requirements Quality Checklist — External Effects, Idempotency and the Outbox

**Feature** `SPEC-012` · **Prepared** 2026-12-05

- [ ] CHK001 Does every functional requirement state an observable outcome without prescribing classes, signatures or SQL?
- [ ] CHK002 Does every task begin with a reproducible failure and name the evidence it produces?
- [ ] CHK003 Are invariants paired with a counterexample that tests must be able to detect?
- [ ] CHK004 Are new modules and dependencies justified by a requirement in this feature?
- [ ] CHK005 Are measurement claims scoped to a recorded environment and method?
- [ ] CHK006 Are prerequisites from earlier features named and checkable at activation?

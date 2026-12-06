# Specification and task dependencies

The graph concerns manual delivery. A prepared document may depend on an
unimplemented predecessor. At activation, compare the delivered prerequisites
with the stated handoff before starting the dependent tasks. Revised
2026-12-05 ([curriculum review](CURRICULUM_REVIEW.md)) and 2026-12-06 (optional
tasks made required, Airflow operator features added).

```mermaid
flowchart LR
    B["Java 25 build"] --> S1["001 Concurrency"]
    B --> S2["002 DAG model"]
    S1 -. "learning order" .-> S2
    S1 --> S3["003 JVM lab"]
    S2 --> S3
    S1 --> S4["004 Local engine"]
    S2 --> S4
    S3 -. "methods" .-> S4
    S4 --> S5["005 Lifecycle"]
    S5 --> S6["006 Isolation"]
    S5 --> S7["007 Journal lab"]
    S6 --> S7
    S7 --> S8["008 PostgreSQL"]
    S8 --> S9["009 Multi-scheduler"]
    S9 --> S10["010 Spring control plane"]
    S10 --> S11["011 Workers & fencing"]
    S11 --> S12["012 Effects & outbox"]
    S9 --> S13["013 Timetables"]
    S12 -. "learning order" .-> S13
    S11 --> S14["014 Data & artifacts"]
    S14 --> S15["015 Mapping"]
    S13 --> S15
    S11 --> S16["016 Deferral"]
    S15 --> S16
    S12 --> S17["017 Capacity"]
    S13 --> S17
    S14 --> S17
    S15 --> S17
    S16 --> S17
    S17 -. "evidence" .-> S18["018 Evaluation"]
```

| Feature | Direct prerequisites | Handoff to verify at activation |
| --- | --- | --- |
| SPEC-001 | Java 25 build | Maven Wrapper, JUnit. JCStress scaffolding for T012. |
| SPEC-002 | Java 25 build | Pure Java domain module. SPEC-001 T011 for safe publication. |
| SPEC-003 | SPEC-001, SPEC-002 | Your queue, counters, graph model and task-kind dispatch exist to measure. |
| SPEC-004 | SPEC-001, SPEC-002 | Immutable versions and the read model. SPEC-003 T002 methodology. |
| SPEC-005 | SPEC-004 | Attempt identity, simulation seams, drain contract. |
| SPEC-006 | SPEC-005 | Lifecycle state machine and the reproduced uncancellable task. |
| SPEC-007 | SPEC-005, SPEC-006 | Lifecycle event list (SPEC-005 T006), subprocess supervisor for `kill -9`. |
| SPEC-008 | SPEC-007 | Journal comparison note. Level-triggered readiness from SPEC-004 T002. |
| SPEC-009 | SPEC-008 | Conditional transitions, recovery pass, pool and timeout settings. |
| SPEC-010 | SPEC-009 | Framework-free core and persistence. Transaction boundaries from SPEC-008. |
| SPEC-011 | SPEC-010 | `flow-server`, transaction rules, admission and recovery from SPEC-009. |
| SPEC-012 | SPEC-011 | Fencing epochs, idempotent operations, fault-injection setup. |
| SPEC-013 | SPEC-009 (technical), after SPEC-012 (learning) | Durable run creation and multi-scheduler uniqueness. SPEC-010 T004 if T008's pause and manual runs are exposed through the operator API. |
| SPEC-014 | SPEC-011 | Execution API, fencing, persistence. SPEC-002 T005 task kinds. SPEC-006 T009 per-attempt logs for T009. |
| SPEC-015 | SPEC-014, SPEC-013 | Typed outputs (SPEC-014 T002), historical run identity. |
| SPEC-016 | SPEC-011, SPEC-015 | Worker ownership, mapped identities. |
| SPEC-017 | SPEC-012–SPEC-016 for the full workload | Earlier slices can be measured as soon as they exist. |
| SPEC-018 | SPEC-017 evidence (or the raised load of T001), SPEC-009 T007 for T006 | Required evaluation. Adoption requires a separately approved ADR. |
| SPEC-019 (track) | Each task's anchor feature | Activated with SPEC-001, 002, 004+, 010, 011–013 and 017 (ADR 0010). |
| SPEC-020 (track) | Each task's anchor feature | Activated with SPEC-008, 010, 011, 012, 016 and SPEC-019 T001 (ADR 0010). |

The [master task index](MASTER_TASK_INDEX.md) lists every task with its
prerequisites. Within a feature, task IDs are local. An unqualified `Tnnn`
refers to the same feature. Since 2026-12-06 every task is required: there are
no `[OPTIONAL]` tasks. The [core path](ROADMAP.md#core-path) is an ordering
choice, not a scope reduction.

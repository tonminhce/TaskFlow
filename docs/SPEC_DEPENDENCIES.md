# Specification and task dependencies

The dependency graph concerns manual delivery. A prepared document may depend on
an unimplemented predecessor. At activation, compare delivered prerequisites to
the stated handoff before starting the dependent tasks.

```mermaid
flowchart LR
    B["Java 25 build"] --> S1["001 Concurrency"]
    B --> S2["002 DAG definition"]
    S1 -. "learning order" .-> S2
    S1 --> S3["003 Local runtime"]
    S2 --> S3
    S3 --> S4["004 Lifecycle"]
    S4 --> S5["005 Executors"]
    S5 --> S6["006 Persistence"]
    S6 --> S7["007 HA scheduler"]
    S7 --> S8["008 Workers"]
    S7 --> S9["009 Timetables"]
    S8 --> S10["010 Dynamic mapping"]
    S9 --> S10
    S8 --> S11["011 Deferral"]
    S10 --> S11
    S8 --> S12["012 Artifacts"]
    S8 --> S13["013 Performance"]
    S9 --> S13
    S10 --> S13
    S11 --> S13
    S12 --> S13
    S13 -. "evidence, or earlier concrete need" .-> S14["014 Optional decision"]
```

| Feature | Direct prerequisites | Handoff to verify at activation |
| --- | --- | --- |
| SPEC-001 | Java 25 build | Maven Wrapper, JUnit smoke check. |
| SPEC-002 | Java 25 build | Pure Java authoring boundary. SPEC-001 is earlier in the learning sequence. |
| SPEC-003 | SPEC-001, SPEC-002 | Local submission and outcome vocabulary, immutable DAG and version identities. |
| SPEC-004 | SPEC-003 | Run lifecycle and once-only dependency admission. |
| SPEC-005 | SPEC-004 | Local attempt, cancellation, timeout and drain contracts. |
| SPEC-006 | SPEC-005 | Portable execution boundary and validated lifecycle without memory as durable authority. |
| SPEC-007 | SPEC-006 | Recoverable state, transaction and commit evidence, attempt history. |
| SPEC-008 | SPEC-007 | Separate global reservations, claim identity and durable work discovery. |
| SPEC-009 | SPEC-007 | Database authority and bounded admission for run creation. |
| SPEC-010 | SPEC-008 and SPEC-009 | Distributed execution boundaries, run identity and version-pinned historical input. |
| SPEC-011 | SPEC-008 and SPEC-010 | Durable work ownership and distinct expanded task identities. |
| SPEC-012 | SPEC-008 | Worker execution and durable metadata authority. |
| SPEC-013 | SPEC-008–012 for the full workload | Metric baselines and feature contracts. Individual experiments can use earlier completed workload slices. |
| SPEC-014 (optional) | SPEC-013 evidence, or earlier concrete need and a measurable baseline | Candidate problem exists. Adoption requires separate approved ADR and maintains PostgreSQL authority. |

The [master task index](MASTER_TASK_INDEX.md) is the task-level adjacency list.
Within a feature the IDs are local. An unqualified `Tnnn` cites that feature's
predecessor. A `SPEC-nnn` dependency cites the feature's required evidence, with
optional experiments outside the required path. Parallelizable measurements
still share a baseline and must preserve expected behavior. The optional
subprocess and preview tasks of SPEC-005 unlock no mandatory feature.

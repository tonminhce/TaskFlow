# FlowEngine preparation status

**As of** 2026-12-06 (curriculum revision of 2026-12-05, see [curriculum review](CURRICULUM_REVIEW.md); on 2026-12-06 all optional tasks became required and eight tasks were added for Airflow features that had no task)

| Feature | Documentation status | Tasks (complete / total) |
| --- | --- | --- |
| SPEC-001 · Java Concurrency Primitives | **Active.** T001 complete, T002 under review. Labs T011–T015 added. | 1 / 15 |
| SPEC-002 · Workflow Definition and DAG Model | Revised: typed wiring and manifest moved out, read model and task kinds added | 0 / 5 |
| SPEC-003 · JVM Runtime Laboratory | **New** | 0 / 6 |
| SPEC-004 · Local Workflow Execution Engine | Revised (was 003): simulation, priority, starvation | 0 / 8 |
| SPEC-005 · Task Lifecycle and Failure Handling | Revised (was 004): state machine, backoff, jitter | 0 / 6 |
| SPEC-006 · Execution Isolation and Process Supervision | Reframed (was 005): supervision mandatory. Structured Concurrency lab required, per-attempt task logs added (T009) | 0 / 9 |
| SPEC-007 · Durability Laboratory: Write-Ahead Journal | **New**, needs ADR 0007 | 0 / 6 |
| SPEC-008 · PostgreSQL Workflow Runtime | Revised (was 006) | 0 / 7 |
| SPEC-009 · Multi-Scheduler Coordination | Revised (was 007). Per-workflow limits and `depends_on_past` added (T008) | 0 / 8 |
| SPEC-010 · Spring Boot Control Plane | **New** (split from old 008), needs ADR 0009. Clear and rerun added (T007) | 0 / 7 |
| SPEC-011 · Remote Workers, Leases and Fencing | Revised (was 008). Worker queues added (T008) | 0 / 8 |
| SPEC-012 · External Effects, Idempotency and the Outbox | **New** (from old 008 T007 and 014), needs ADR 0009. Callbacks and notifications added (T008) | 0 / 8 |
| SPEC-013 · Timetables, Scheduling and Backfill | Renumbered (was 009), reproduction steps added. Asset scheduling (T007) required, pause and manual runs with parameters added (T008) | 0 / 8 |
| SPEC-014 · Task Data Passing and Artifact Storage | Revised (was 012): small typed outputs added. Remote task logs added (T009) | 0 / 9 |
| SPEC-015 · Dynamic Task Mapping | Renumbered (was 010), now depends on SPEC-014 | 0 / 6 |
| SPEC-016 · Deferrable Tasks and Trigger Engine | Renumbered (was 011), reproduction steps added | 0 / 6 |
| SPEC-017 · Observability and Capacity Engineering | Revised (was 013): capacity capstone | 0 / 7 |
| SPEC-018 · Partitioning, Streaming and Caching Evaluation | Revised (was 014). Required evaluation, adoption gated by ADR 0006 | 0 / 6 |
| SPEC-019 · Delivery Engineering (track) | **New** track, activated with anchors, needs ADR 0010 | 0 / 7 |
| SPEC-020 · Security Fundamentals (track) | **New** track, activated with anchors, needs ADR 0010. Connections and variables added (T008) | 0 / 8 |

**Total** 150 tasks, 1 complete, including 15 track tasks. None is optional. The [core path](ROADMAP.md#core-path) covers 85 of them. Interview preparation lives in the [career track](career/README.md). See the [task index](MASTER_TASK_INDEX.md).

## Evidence collected during preparation

- Airflow 3.4.0 at commit `619a787ac81e8b7c8a9102fc78e3f0b00625d04e` was
  re-read for the scheduler loop, the starvation loop in
  `_select_task_instances_to_queue`, the three recovery timers, and DagRun
  creation ([research](research/AIRFLOW_ARCHITECTURE.md#scheduler-internals-deep-dive-added-2026-12-05)).
- Temporal, Quartz, db-scheduler, Kubernetes controllers, FoundationDB,
  Chubby/Kleppmann, Jepsen, Stripe and Celery were reviewed for complementary
  designs ([other systems](research/OTHER_SYSTEMS.md)).
- The JDK 25 feature set used by the specs was checked: JEP 506 ScopedValue
  (final), JEP 519 compact object headers (product, off by default), JEP 505
  structured concurrency (fifth preview), JEP 521 Generational Shenandoah, and
  the AOT JEPs 483, 514 and 515.
- Local Markdown links and heading anchors were checked by script after the
  restructuring. The Maven reactor build was re-run, and the renaming touched no Java sources.

## Assumptions to revalidate on activation

- Pin and verify every new dependency's Java 25 compatibility at activation:
  JCStress, JMH, JOL, PostgreSQL JDBC, HikariCP, Flyway, Testcontainers,
  Spring Boot, OpenTelemetry, and optionally Toxiproxy and Resilience4j.
- ADRs 0007–0010 are **Proposed**. Accept or reject each one when activating the feature that needs it.
- Load numbers in documents are exercise sizes, not results.

There are no documentation prerequisites blocking the next SPEC-001 task.

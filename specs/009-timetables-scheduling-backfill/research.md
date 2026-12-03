# Research — Timetables, Scheduling, and Backfill

**Feature** `SPEC-009` · **Prepared** 2026-12-03

Airflow timetables distinguish run timing and processed intervals, and its backfill exposes reprocessing and backfill concurrency controls. FlowEngine’s scope and policy choices below are independent proposals.

## Intervals and due instants

**Decision** Keep a closed-open data interval and explicit earliest due instant for recurring batch work.

**Rationale** A late financial report still describes a previous business interval. A calendar day and 24 elapsed hours diverge at zone transitions.

**Alternatives and trade-offs** A single cron tick can work for wall-clock tasks and loses useful data provenance for batch or historical recovery. A complete calendar DSL broadens the validation surface.

**Decision retained by maintainer** Choose the API and how versioned zone expectations are preserved across deployments. [Airflow Timetables](https://airflow.apache.org/docs/apache-airflow/stable/authoring-and-scheduling/timetable.html) · [Airflow DAG Runs and catch-up](https://airflow.apache.org/docs/apache-airflow/stable/core-concepts/dag-run.html) · [Java 25 Clock](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/time/Clock.html) · [Java 25 ZoneRules](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/time/zone/ZoneRules.html).

## Discovery and uniqueness

**Decision** Use durable ordinary run identity at the scheduling transaction boundary with version selection recorded at creation.

**Rationale** A process-local lock cannot prevent duplicate ordinary runs in another scheduler JVM, and a transport timeout does not prove rollback.

**Alternatives and trade-offs** Compare storing durable progress with reconciling discoverable missing intervals from existing runs. A cursor can make scanning cheaper and must be safe around commit acknowledgements.

**Decision retained by maintainer** Analyze which constraints and transitions participate in the transaction and how a restart repairs progress. [Airflow DAG Runs and catch-up](https://airflow.apache.org/docs/apache-airflow/stable/core-concepts/dag-run.html) · [PostgreSQL transaction isolation](https://www.postgresql.org/docs/18/transaction-iso.html).

## Bounded backfill admission

**Decision** Use a durable historical request with an observable preview, reprocessing policy, and limit that composes with global capacity.

**Rationale** Submitting hundreds of historical intervals immediately would compete with current business work and complicate failure recovery.

**Alternatives and trade-offs** Compare incremental materialization, a durable cursor, or a restartable eligibility scan. Separate history capacity from weighted task slots and estimate their independent costs.

**Decision retained by maintainer** Choose how to implement bounded pagination and service differentiation and define measurement against concurrent ordinary scheduling. [Airflow Backfill](https://airflow.apache.org/docs/apache-airflow/stable/core-concepts/backfill.html) · [PostgreSQL transaction isolation](https://www.postgresql.org/docs/18/transaction-iso.html).

## Reading exercise

Explain how two schedulers can discover the same interval while each independently satisfies all calendar rules, and identify the evidence that one durable run was accepted. Compare the outcome when a request explicitly asks to replay terminal history. The [project bibliography](../../docs/learning/README.md) provides further reading. Publisher-verified topics are sufficient when edition-specific numbering would add ambiguity.

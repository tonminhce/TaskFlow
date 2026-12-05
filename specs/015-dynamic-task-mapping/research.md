# Research — Dynamic Task Mapping

**Feature** `SPEC-015` · **Prepared** 2026-12-03

Airflow's mapping reference describes scheduler-driven expansion from runtime inputs and downstream reduction. FlowEngine narrows the exercise to one bounded mapping level with explicit staged versus visible membership.

## Membership and identity

**Decision** Freeze membership once within a Workflow Run.

**Rationale** Upstream providers may return input keys in different orders, and reconstructing an old run from current discovery can silently change its work.

**Alternatives and trade-offs** Stable domain keys can support durable correlation. Positional keys are easier to enumerate but depend on stable source ordering. Both require explicit duplicates and conflict semantics.

**Decision retained by maintainer** Choose and justify canonical ordering, key identity, and descriptor conflict rules. [Airflow mapped tasks](https://airflow.apache.org/docs/apache-airflow/stable/authoring-and-scheduling/dynamic-task-mapping.html) · [MapReduce original paper](https://research.google/pubs/mapreduce-simplified-data-processing-on-large-clusters/).

## Recoverable publication

**Decision** Prepare in bounded units and reveal complete membership at an explicit boundary.

**Rationale** One large transaction can simplify visibility but may retain locks, memory, and WAL resources too long. Uncontrolled early visibility can make downstream counts unreliable.

**Alternatives and trade-offs** Compare one transaction for small mappings with chunked staging and a seal. For each, describe what restart knows about committed versus merely observed progress.

**Decision retained by maintainer** Choose persistence and reconciliation boundaries using two-scheduler failure evidence. [Airflow mapped tasks](https://airflow.apache.org/docs/apache-airflow/stable/authoring-and-scheduling/dynamic-task-mapping.html) · [PostgreSQL transaction isolation](https://www.postgresql.org/docs/18/transaction-iso.html) · [PostgreSQL query plans](https://www.postgresql.org/docs/18/using-explain.html).

## Reduction policy

**Decision** Use bounded discovery and result reads and include a declared outcome for a failed or empty group.

**Rationale** A materialized aggregate of all inputs grows with fan-out. A terminal failure must be translated into an explicit downstream eligibility decision.

**Alternatives and trade-offs** Compare stable ordered fold, associative partial summaries, and materialized views for this workload. Non-associative output needs stronger ordering assumptions.

**Decision retained by maintainer** Choose result policy and prove exact membership and resource bounds for both successes and failure. [Airflow mapped tasks](https://airflow.apache.org/docs/apache-airflow/stable/authoring-and-scheduling/dynamic-task-mapping.html) · [MapReduce original paper](https://research.google/pubs/mapreduce-simplified-data-processing-on-large-clusters/) · [PostgreSQL query plans](https://www.postgresql.org/docs/18/using-explain.html).

## Reading exercise

Use the map and reduce paper to identify the logic that belongs to application data processing, then show which limited obligations remain FlowEngine’s orchestration responsibility. The [project bibliography](../../docs/learning/README.md) provides further reading. Publisher-verified topics are sufficient when edition-specific numbering would add ambiguity.

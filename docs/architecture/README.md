# FlowEngine architecture

FlowEngine starts as a modular monolith. Maven module boundaries let the
maintainer study concurrency, domain modeling, and orchestration independently
before choosing process and storage boundaries.

| Boundary | Responsibility | Dependency direction |
| --- | --- | --- |
| `flow-concurrency` | Standalone learning primitives for bounded work and worker lifecycle. | JDK only. |
| `flow-domain` | Workflow definitions, graph validation, and domain rules when SPEC-002 is active. | JDK only. |
| `flow-core` | Dependency readiness, local execution orchestration, and lifecycle policy when SPEC-003 and SPEC-004 are active. | Core may depend on domain. Executor reuse is a decision for the active execution specification. |
| `flow-app` | Java entry point and future assembly of the runtime as features are activated. | Depends on concurrency, domain, and core. |
| Future adapters | Expose execution or storage through boundaries demanded by approved features. | Adapters point toward core and domain. |

```mermaid
flowchart LR
    App["flow-app (Main)"] --> Core["flow-core"]
    App --> Domain["flow-domain"]
    App --> Concurrency["flow-concurrency"]
    Adapters["Future adapters"] --> Core["flow-core"]
    Core --> Domain["flow-domain"]
    Core -. "reuse evaluated in SPEC-003" .-> Concurrency["flow-concurrency"]
```

The app-to-library dependencies are declared in Maven. The core-to-domain and
adapter dependencies are planned. The dotted arrow marks a reuse decision
for SPEC-003.

Airflow separates workflow preparation from scheduling and execution. It also
uses its metadata database for coordination among schedulers. FlowEngine will
evaluate those boundaries after validating local execution, then use PostgreSQL
as the first durable source of truth and database-backed work queue. Storage,
worker communication, and failure recovery enter through their own
specifications. [Airflow architecture](https://airflow.apache.org/docs/apache-airflow/stable/concepts/overview.html) ·
[Airflow scheduler](https://airflow.apache.org/docs/apache-airflow/stable/scheduler.html) ·
[Airflow source](https://github.com/apache/airflow).

Application code should express a problem's constraints directly. Choose a
strategy, adapter, or other established pattern only when the currently observed
variation or dependency warrants it. See the [initial ADRs](../adr/README.md).

The [engineering context](ENGINEERING_CONTEXT.md) compares the pinned Airflow
source findings with FlowEngine decisions. Use [evolution](EVOLUTION.md),
[invariants](INVARIANTS.md), and the [failure model](FAILURE_MODEL.md) when
reviewing a stage transition.

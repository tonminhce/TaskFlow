# FlowEngine architecture

FlowEngine starts as a modular monolith. Maven module boundaries let the
maintainer study concurrency, domain modeling, and orchestration independently
before choosing process and storage boundaries.

| Boundary | Responsibility | Dependency direction |
| --- | --- | --- |
| `flow-concurrency` | Standalone learning primitives for bounded work and worker lifecycle. | JDK only. |
| `flow-domain` | Workflow definitions, graph validation, and domain rules when SPEC-002 is active. | JDK only. |
| `flow-core` | Dependency readiness, local execution orchestration, and lifecycle policy when SPEC-004 and SPEC-005 are active. | Core may depend on domain. Executor reuse is a decision for the active execution specification. |
| `flow-app` | Java entry point and future assembly of the runtime as features are activated. | Depends on concurrency, domain, and core. |
| Future adapters | Expose execution or storage through boundaries demanded by approved features. | Adapters point toward core and domain. |

### Planned modules (created at activation of the named feature)

| Module | Feature | Role | Allowed dependencies |
| --- | --- | --- | --- |
| `flow-bench` | SPEC-003 | JMH benchmarks and JOL measurements | Any project module. Nothing depends on it. |
| `flow-journal` | SPEC-007 | Write-ahead journal laboratory (ADR 0007) | JDK, domain and core event types |
| `flow-persistence` | SPEC-008 | JDBC adapter, SQL, migrations, definition codec | Domain, core, JDBC, HikariCP, Flyway. No Spring. |
| `flow-server` | SPEC-010 | Spring Boot control plane: operator API, scheduler host, execution API (SPEC-011) | Core, persistence, Spring Boot |
| `flow-worker` | SPEC-011 | Worker process with the SPEC-006 supervisor | Core execution port, HTTP client. Spring optional. |
| `ledger-service` | SPEC-012 | Downstream service with its own database (ADR 0009) | Spring Boot, its own persistence. No FlowEngine modules. |

```mermaid
flowchart LR
    App["flow-app (Main)"] --> Core["flow-core"]
    App --> Domain["flow-domain"]
    App --> Concurrency["flow-concurrency"]
    Adapters["Future adapters"] --> Core["flow-core"]
    Core --> Domain["flow-domain"]
    Core -. "reuse evaluated in SPEC-004" .-> Concurrency["flow-concurrency"]
```

The app-to-library dependencies are declared in Maven. The core-to-domain and
adapter dependencies are planned. The dotted arrow marks a reuse decision
for SPEC-004.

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

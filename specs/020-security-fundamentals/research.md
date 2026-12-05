# Research — Security Fundamentals (cross-cutting track)

**Feature** `SPEC-020` · **Prepared** 2026-12-05

## Decisions and alternatives

### Injection

**Evidence** Bound parameters separate code from data; identifiers need allow-lists. [OWASP SQL Injection Prevention](https://cheatsheetseries.owasp.org/cheatsheets/SQL_Injection_Prevention_Cheat_Sheet.html).

**Implication for FlowEngine** Hand-written JDBC in SPEC-008 makes this a real risk, not a theoretical one.

### Access control

**Evidence** Broken object-level authorization is the top API risk. [OWASP API Security Top 10](https://owasp.org/API-Security/editions/2023/en/0x11-t10/).

**Implication for FlowEngine** Check run ownership on every operator operation.

### Machine identity

**Evidence** Airflow 3 gives each task a short-lived JWT scoped to that task instance. [Airflow security model](https://airflow.apache.org/docs/apache-airflow/stable/security/security_model.html).

**Implication for FlowEngine** Worker tokens complement fencing epochs: one limits who can call, the other limits stale authority.

## Questions to carry into the design review

- What can a stolen worker token do, and for how long?
- Which input in FlowEngine reaches a network call or a query?
- Which risks do you accept, and why?

## Prior art

See the Prior art section of [spec.md](spec.md), the [Airflow research](../../docs/research/AIRFLOW_ARCHITECTURE.md) and [other systems](../../docs/research/OTHER_SYSTEMS.md).

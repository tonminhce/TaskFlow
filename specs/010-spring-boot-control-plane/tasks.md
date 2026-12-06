# Tasks — Spring Boot Control Plane

**Feature** `SPEC-010`

**Input** [Requirements](spec.md), [plan](plan.md), [research](research.md),
[quickstart](quickstart.md). Labs go in the test tree of a module you choose. The
service goes in a new `flow-server` module created at activation. Each task
follows the [engineering loop](../../docs/learning/ENGINEERING_LOOP.md).

**Track tasks activated with this feature** ([ADR 0010](../../docs/adr/0010-cross-cutting-tracks.md)): SPEC-019 T004 (container image), SPEC-020 T002 for the operator API, T003 (authentication and authorization).

## Phase 1 — Setup

Accept or reject [ADR 0009](../../docs/adr/0009-service-decomposition-and-spring-boot-adapters.md).
Verify the Spring Boot release's Java 25 support in its official system requirements and pin it.

## Phase 2 — Build the mechanism first (US1)

### T001 — Build a miniature dependency-injection container

- [ ] T001 [US1] Wire FlowEngine's components with a hand-made container (laboratory).
  - **Dependencies** SPEC-009.
  - **Reproduce** Count and classify the wiring code in `Main`. Introduce a constructor change and record the ripple.
  - **Understand** Explain inversion of control, constructor injection, the
    dependency graph (and its cycle detection, as in SPEC-002 T003), singleton
    versus prototype scope, and start-in-dependency-order / stop-in-reverse.
  - **Design** Decide how components are registered (explicit registration or reflection) and how lifecycle callbacks are discovered.
  - **Build** The container (FR-001).
  - **Prove** Resolution, cycle detection with a useful message, and ordered start and stop.
  - **Evaluate** List what Spring adds beyond your container: configuration binding, conditions, profiles, events, AOP. Note which of these you need.
  - **Read** Martin Fowler, [Inversion of Control Containers and the Dependency Injection pattern](https://martinfowler.com/articles/injection.html),
    [Spring IoC container](https://docs.spring.io/spring-framework/reference/core/beans.html).
  - **Done when** The lab and comparison are reviewed.

### T002 — Build a transaction proxy and break it

- [ ] T002 [US1] Apply JDBC transactions through `java.lang.reflect.Proxy` (laboratory).
  - **Dependencies** T001, SPEC-008 T004.
  - **Reproduce** Call a proxied method from another method of the same target and show no transaction around the inner call.
  - **Understand** Explain JDK dynamic proxies (interfaces only) versus subclass
    proxies (CGLIB/ByteBuddy, used by Spring for classes), why `this` calls bypass
    both, and how the connection is bound to the thread so nested calls share it.
  - **Design** Decide rollback rules and how the connection is bound (a `ThreadLocal`, or a `ScopedValue` as in SPEC-006 T004).
  - **Build** The proxy (FR-002).
  - **Prove** Commit, rollback, self-invocation bypass, and a thread hop that loses the bound connection.
  - **Evaluate** Explain why Spring's `TransactionSynchronizationManager` uses thread-bound resources, and what that implies for virtual threads and async code.
  - **Read** [Proxy](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/lang/reflect/Proxy.html),
    [Spring AOP proxying](https://docs.spring.io/spring-framework/reference/core/aop/proxying.html).
  - **Done when** The lab, including the bypass, is reviewed.

## Phase 3 — Adopt Spring Boot (US2)

### T003 — Compose the control plane on Spring Boot

- [ ] T003 [US2] Create `flow-server` and host the scheduler and persistence on Spring Boot.
  - **Dependencies** T002.
  - **Reproduce** Start the scheduler loop from a `@PostConstruct` method and show it running before the context is ready, or blocking startup.
  - **Understand** Explain the application context lifecycle, `SmartLifecycle`
    phases, `@ConfigurationProperties` binding and validation, and auto-configuration with conditions.
  - **Design** Decide which beans `flow-server` defines around framework-free core objects, and the start and stop phases.
  - **Build** The module and lifecycle-managed scheduler (FR-003, FR-005).
  - **Prove** Startup order, invalid configuration rejected at startup, and graceful shutdown during a pass.
  - **Evaluate** Compare with your T001 container. What did auto-configuration decide for you?
  - **Read** [Spring Boot reference](https://docs.spring.io/spring-boot/reference/), [SmartLifecycle](https://docs.spring.io/spring-framework/docs/current/javadoc-api/org/springframework/context/SmartLifecycle.html),
    [graceful shutdown](https://docs.spring.io/spring-boot/reference/web/graceful-shutdown.html).
  - **Done when** Lifecycle tests pass and review is requested.

### T004 — Design the operator REST API

- [ ] T004 [US2] Expose run control and inspection through a versioned HTTP API.
  - **Dependencies** T003.
  - **Reproduce** Return raw exceptions and `500` for a missing run and an illegal transition, and list what a client cannot tell apart.
  - **Understand** Explain resource modeling, idempotent versus non-idempotent HTTP methods,
    status codes for conflicts and validation, Problem Details, pagination with keyset cursors, and API versioning options.
  - **Design** Choose resources, versioning policy, error model and a client-supplied idempotency key for "start run".
  - **Build** The API (FR-004).
  - **Prove** Slice tests for validation and errors, and Testcontainers tests for the full path, including a repeated "start run" with the same key.
  - **Evaluate** Record what the API promises clients and what it does not.
  - **Read** [RFC 9457](https://www.rfc-editor.org/rfc/rfc9457), [RFC 9110 method semantics](https://www.rfc-editor.org/rfc/rfc9110#name-method-definitions),
    [Airflow REST API](https://airflow.apache.org/docs/apache-airflow/stable/stable-rest-api-ref.html) for comparison.
  - **Done when** API tests pass and the contract is documented.

## Phase 4 — Pitfalls and operations (US3, US4)

### T005 — Reproduce Spring's transaction pitfalls

- [ ] T005 [US3] Turn each classic pitfall into a failing test, an explanation and a fix.
  - **Dependencies** T004.
  - **Reproduce** Self-invocation, checked exception commit, `REQUIRES_NEW` pool
    deadlock, `@Async` or virtual-thread hop losing the transaction, and a long
    transaction holding locks while doing remote I/O.
  - **Understand** Explain physical versus logical transactions, propagation behaviors,
    default rollback rules, and why transaction scope should not include network calls.
  - **Design** Write the project's transaction rules: where boundaries go, what may run inside one.
  - **Build** Regression tests and fixes (FR-006).
  - **Prove** Each test fails before its fix and passes after.
  - **Evaluate** Compare Spring-managed and SPEC-008 manual JDBC boundaries on one transition, and confirm equivalent database outcomes.
  - **Read** [Declarative transaction management](https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative.html),
    [Transaction propagation](https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative/tx-propagation.html).
  - **Done when** All pitfalls are guarded and the rules are written.

### T006 — Make the service operable

- [ ] T006 [US4] Expose health, readiness and metrics, and decide process topology.
  - **Dependencies** T005.
  - **Reproduce** Stop the database and observe a "healthy" service that cannot schedule. Add a metric labelled by run ID, create many runs, and watch memory grow.
  - **Understand** Explain liveness versus readiness, why a liveness check must not depend on the database, and metric cardinality.
  - **Design** Choose health indicators and metrics (pass duration, admitted per pass, pool usage). Decide whether the API and scheduler stay in one process.
  - **Build** Actuator and Micrometer configuration (FR-007).
  - **Prove** Health transitions during a database outage, and bounded metric series.
  - **Evaluate** Record the topology decision and its revisit condition.
  - **Read** [Actuator](https://docs.spring.io/spring-boot/reference/actuator/), [Micrometer concepts](https://docs.micrometer.io/micrometer/reference/concepts.html).
  - **Done when** The operational evidence is reviewed.

### T007 — Clear and rerun task instances

- [ ] T007 [US5] Let operators clear task instances and rerun them with their downstream through the API.
  - **Dependencies** T004. SPEC-005's lifecycle state machine and SPEC-008 T004's conditional transitions.
  - **Reproduce** On a throwaway branch, implement clear as "delete the task
    instance rows and let the scheduler recreate them". Show the lost attempt
    history. Then implement it as a plain `UPDATE ... SET state = NULL` and race it
    with a scheduler pass and with a second clear: show a task that is both
    running and eligible, or two new attempts.
  - **Understand** Explain why clearing is a new transition into your lifecycle
    state machine (a terminal state is no longer final), why the attempt number
    must keep growing, how a run's final state becomes non-final again, and how
    Airflow's clear selects upstream, downstream, failed-only and past or future instances.
  - **Design** Choose the transitions you add to the state machine, the policy for
    a running instance (reject, or cancel then clear), the closure options, the
    preview response and the request identity.
  - **Build** Clear with preview through the operator API (FR-008).
  - **Prove** Both reproductions fail against the fixed version, including a clear
    racing a scheduler pass and two concurrent clears (SC-005).
  - **Evaluate** List which invariants from SPEC-005 and SPEC-008 changed meaning
    once terminal states can reopen, and how a history checker would have to change.
  - **Read** [Airflow clearing task instances](https://airflow.apache.org/docs/apache-airflow/stable/core-concepts/dag-run.html#re-run-tasks),
    [Airflow REST API `clearTaskInstances`](https://airflow.apache.org/docs/apache-airflow/stable/stable-rest-api-ref.html).
  - **Done when** Reproductions, fix and evaluation are reviewed.

## Dependencies & Execution Order

```text
T001 → T002 → T003 → T004 → T005 → T006
                          └──→ T007
```

## Traceability

| Success criterion | Tasks |
| --- | --- |
| SC-001 | T001, T002 |
| SC-002 | T003, T004 |
| SC-003 | T005 |
| SC-004 | T003 |
| SC-005 | T007 |

NFR-001 is checked in Phase 1 and T003 (pinned, verified versions). NFR-002 is evidenced in T004 and T005.

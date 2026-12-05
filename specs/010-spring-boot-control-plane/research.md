# Research — Spring Boot Control Plane

**Feature** `SPEC-010` · **Prepared** 2026-12-05

## Decisions and alternatives

### Proxies

**Evidence** Spring AOP uses JDK dynamic proxies for interfaces and CGLIB subclass proxies otherwise. Calls through `this` bypass both. [Spring AOP proxying](https://docs.spring.io/spring-framework/reference/core/aop/proxying.html).

**Implication for FlowEngine** Reproduce self-invocation in your own proxy before seeing it in Spring.

### Transactions

**Evidence** Declarative transactions bind a connection to the thread and roll back on unchecked exceptions by default. [Declarative transactions](https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative.html).

**Implication for FlowEngine** Thread hops and checked exceptions are the pitfalls to guard.

### Errors

**Evidence** RFC 9457 defines Problem Details for HTTP APIs, and Spring supports it. [RFC 9457](https://www.rfc-editor.org/rfc/rfc9457).

**Implication for FlowEngine** One error model for the operator API.

## Background carried over from the former SPEC-008 research (2026-12-03)

### Spring learning at the boundary

**Unverified as of 2026-12-05; check the official system requirements at activation.** Spring Boot 4.2.0 lists Java 17 as a minimum and Java 27 as its upper documented compatible version. Java 25 is in that range. Verify the exact version at activation. Design constructor injection, typed configuration, conditional adapters and explicit lifecycle ownership. Observe startup, failed configuration, HTTP validation, error translation, integration tests and shutdown phases. Spring Boot's HTTP grace period and worker drain are separate behaviors. [Requirements](https://docs.spring.io/spring-boot/system-requirements.html) · [External configuration](https://docs.spring.io/spring-boot/reference/features/external-config.html) · [Graceful shutdown](https://docs.spring.io/spring-boot/reference/web/graceful-shutdown.html).

Imperative Spring transaction resources are thread-bound. Default proxy mode intercepts calls through the proxy, so self-invocation does not trigger that advice. Compare programmatic versus proxy boundaries, propagation under contention, and an executor thread hop. Observe which setting actually owns each physical connection and verify rollback when exception translation occurs. [TransactionSynchronizationManager](https://docs.spring.io/spring-framework/docs/current/javadoc-api/org/springframework/transaction/support/TransactionSynchronizationManager.html) · [Declarative transactions](https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative/annotations.html) · [Propagation](https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative/tx-propagation.html).

Read *Designing Data-Intensive Applications* on partial failures and consistency and *Release It!* on timeouts, bulkheads and recovery. Explain when connection or request limits matter more than thread counts.

## Questions to carry into the design review

- What does Spring decide for you that you would otherwise write in `Main`?
- Where exactly does a transaction begin and end in each operator request?
- Should the API and the scheduler share a process, and until when?

## Prior art

See the Prior art section of [spec.md](spec.md), the [Airflow research](../../docs/research/AIRFLOW_ARCHITECTURE.md) and [other systems](../../docs/research/OTHER_SYSTEMS.md).

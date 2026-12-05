# Research — Delivery Engineering (cross-cutting track)

**Feature** `SPEC-019` · **Prepared** 2026-12-05

## Decisions and alternatives

### Continuous integration

**Evidence** CI verifies each change on a clean machine. Pinning actions and toolchains keeps it reproducible. [Fowler, Continuous Integration](https://martinfowler.com/articles/continuousIntegration.html).

**Implication for FlowEngine** Introduce CI during SPEC-001 so every later feature benefits.

### JVMs in containers

**Evidence** The JVM sizes its heap from the container limit. Non-heap memory (metaspace, thread stacks, direct buffers) also counts against the limit. [Spring Boot container images](https://docs.spring.io/spring-boot/reference/packaging/container-images/index.html).

**Implication for FlowEngine** Measure with SPEC-003 methods before choosing flags.

### Zero-downtime change

**Evidence** Expand/contract (parallel change) lets two versions share a schema or API during a rollout. [Parallel Change](https://martinfowler.com/bliki/ParallelChange.html).

**Implication for FlowEngine** Combine with SPEC-011 worker drain for rolling upgrades.

## Questions to carry into the design review

- Which check would have caught your last real bug?
- What makes a rollback impossible after a deploy?
- How do workers of version N and N+1 coexist during a rollout?

## Prior art

See the Prior art section of [spec.md](spec.md), the [Airflow research](../../docs/research/AIRFLOW_ARCHITECTURE.md) and [other systems](../../docs/research/OTHER_SYSTEMS.md).

<!--
Sync Impact Report
Version change: unratified template → 1.0.0
Principles added: I–XII
Sections added: Technology Constraints, Spec-Driven Development and Review, Governance
Sections removed: none from a prior ratified version
Deferred items: none
-->

# FlowEngine Constitution

## Core Principles

### I. Human-Owned Implementation

The maintainer MUST design application APIs, classes, interfaces, method signatures,
and models and write the application code and meaningful tests. AI assistance MAY
research, specify, plan, review, explain, and configure the build. Application-level
skeletons require prior explicit approval and MUST contain no working implementation.

### II. Correctness Before Performance

Each feature MUST establish correct behavior, failure semantics, and reproducible
verification before optimization. A performance change MUST state its hypothesis,
workload, baseline, and correctness evidence.

### III. Explicit Concurrency Semantics

Concurrent features MUST document ownership of shared state, atomic operations,
happens-before guarantees, resource bounds, progress assumptions, interruption, and
shutdown. Reviews MUST examine relevant races and resource lifetimes.

### IV. Domain Independence from Frameworks

`flow-domain` and `flow-core` MUST use pure Java in production. Framework and
infrastructure dependencies MUST stay in adapters. Dependencies MUST point toward
the domain and core. Domain types MUST express workflow rules independently of
storage, transport, and executor details.

### V. Evidence-Driven Architecture Decisions

Material architecture decisions MUST have an ADR that identifies the problem,
constraints, alternatives, consequences, verification method, and revisit conditions.
Use primary sources for compatibility and measured evidence for capacity claims.

### VI. Minimal Infrastructure

Introduce modules, dependencies, and services only when an activated specification
requires them. PostgreSQL is the initial durable source of truth and coordination
queue. Redis or Kafka requires an explicit approved ADR with evidence, alternatives,
consistency implications, operational costs, and validation methodology.

### VII. Testable Requirements and Engineering Invariants

Specifications MUST give requirements observable acceptance criteria, invariants,
failure cases, and testing expectations. Tests MUST cover counterexamples to critical
invariants as well as normal behavior. Concurrency evidence MUST describe the
interleaving exercised and the limits of the test.

### VIII. Incremental Development and Backward Compatibility

Activate detailed specifications individually. Each increment MUST be reviewable on
its own and document effects on callers, persisted data, and recovery, as applicable.
Contract changes require an explicit compatibility decision and migration strategy
when existing callers or data are affected.

### IX. Failure-Aware Distributed Systems Design

Distributed specifications MUST define ownership, delivery guarantees, partial
failure, replay, duplicate effects, and recovery. Acknowledgement and durability
boundaries MUST be explicit. Claims about execution guarantees require evidence
covering network faults and crashes.

### X. Review-Driven Learning

Reviews MUST use the active specification and task, inspect the maintainer's changes,
and prioritize correctness. Findings MUST distinguish defects, risks, and preferences
and provide conceptual hints and test scenarios. Only the maintainer may approve
completion of implementation tasks.

### XI. No Premature Abstraction

A pattern, interface, or abstraction MUST solve a concrete problem in the active
scope. Keep API and implementation choices open until the relevant decision has
evidence. Preserve the smallest useful boundary between modules.

### XII. No AI-Generated Application Implementations

AI MUST NOT generate or apply complete exercise solutions, business logic, data
structures, concurrency or scheduling algorithms, DAG resolution, state machines,
retry, timeout or cancellation mechanisms, database repositories, SQL or domain
schemas, distributed locks, leases or fencing, REST business logic, Kafka consumers,
Redis integrations, or meaningful unit, integration, concurrency, or benchmark tests.
AI MUST NOT run `speckit.implement` or an equivalent implementation workflow,
modify application code during reviews, or delegate prohibited work to agents,
scripts, or other automation. A complete solution requires an explicit,
scope-specific waiver from the maintainer. High-level pseudocode requires an explicit
request.

## Technology Constraints

- Use Java 25, the Maven Wrapper, pinned dependencies and plugins, JUnit, and Git.
  Keep preview features out of the core build. Isolate optional preview experiments.
- Prefer the JDK for the learning scope. Introduce Spring Boot, PostgreSQL, JDBC,
  Flyway, HikariCP, Testcontainers, Docker Compose, JCStress, JMH, or observability
  tools only when the active feature needs them. Verify Java 25 compatibility in
  official documentation before introducing dependencies.
- Defer Lombok. Workflow frameworks and Spring concurrency abstractions that
  perform the learning exercises are outside the core design.

## Spec-Driven Development and Review

The roadmap gives later features lightweight briefs. For each activated feature,
use Spec Kit to specify, clarify, plan, check requirements, decompose tasks, and
analyze consistency before the maintainer implements. Plans describe constraints
and trade-offs. Tasks state observable behavior and preserve design decisions.
Every human implementation task starts unchecked.

Use the protocols in [AGENTS.md](../../AGENTS.md) and
[Code Reviews](../../docs/reviews/README.md). Start help with a guiding question
or conceptual explanation. Discuss alternatives when more depth is requested.
Build scaffolding, empty packages, configuration, and smoke tests that exercise
only the build environment are permitted without application skeleton approval.

## Governance

This constitution governs repository practices and takes precedence over local
workflow defaults. The maintainer approves amendments and explicit task completion.
Propose amendments with rationale, affected specifications, and transition steps.
Use a major bump for incompatible changes, a minor bump for new or materially
expanded principles, and a patch bump for non-semantic corrections. Record
ratification and amendment dates. Plans and reviews MUST check compliance and
surface any deviation for the maintainer's decision.

**Version**: 1.0.0 | **Ratified**: 2026-12-03 | **Last Amended**: 2026-12-03

# Feature Specification — Spring Boot Control Plane

**Feature** `SPEC-010` · `010-spring-boot-control-plane`

**Prepared** 2026-12-05 · **Revised** 2026-12-06 (adds clearing and rerunning task instances, User Story 5, T007)

**Status** Prepared for manual work after SPEC-009. Requires acceptance of [ADR 0009](../../docs/adr/0009-service-decomposition-and-spring-boot-adapters.md) at activation.

**Input** [Roadmap SPEC-010](../../docs/ROADMAP.md#spec-010--spring-boot-control-plane-new). Split out of the former SPEC-008 by the [curriculum review](../../docs/CURRICULUM_REVIEW.md) so that Spring is learned in depth, not in one task.

## Problem and learning objectives

By now `flow-app`'s `Main` wires a scheduler loop, a connection pool, a
persistence adapter, executors, heartbeats and shutdown hooks by hand. Ordering
those lifecycles, passing configuration, and wrapping every repository call in a
transaction is tedious and error-prone. Spring Boot solves these problems. It
also hides how, so its failure modes surprise people: proxies that do not apply,
transactions that do not roll back, and pools that deadlock. This feature has
you build a miniature of the mechanism first, then adopt Spring Boot at the
adapter boundary and reproduce its classic pitfalls.

Learn inversion of control and dependency injection, bean scopes and lifecycle,
JDK dynamic proxies versus subclass (CGLIB) proxies, AOP advice, declarative
transactions and propagation, `SmartLifecycle` and graceful shutdown, typed
configuration properties, REST API design with Problem Details (RFC 9457),
Actuator health and Micrometer metrics, and testing with slices and Testcontainers.

## Reproduce first

1. Count the lines in `Main` that only create, wire and close objects. Change one constructor and count the edits.
2. Call a `@Transactional` method from another method of the same bean, throw, and observe no rollback.
3. Throw a checked exception from a `@Transactional` method and observe a commit.
4. With a pool of 2, call a `REQUIRES_NEW` method from inside a transaction on 2 threads and observe the deadlock (SPEC-008 T006 in Spring form).
5. Stop the application while the scheduler loop is mid-pass and observe an interrupted transaction or a lost heartbeat.

## Scope

A laboratory mini container and transaction proxy in plain Java, then a
Spring Boot `flow-server` module that hosts the scheduler loop and an operator
REST API (start a run, cancel, clear and rerun tasks, inspect runs, tasks and
attempts) on top of
`flow-core` and `flow-persistence`. Domain and core remain framework-free
(Constitution IV).

### Non-goals

The worker execution API (SPEC-011), authentication beyond a documented
placeholder, a web UI, reactive programming (WebFlux), and JPA for the
authoritative tables. An optional JPA read model is allowed for comparison.

## User Scenarios & Testing

### User Story 1 — Understand the container by building one (P1)

**Independent test** Wire the existing components with a hand-made container and
apply transactions through a JDK dynamic proxy, then reproduce self-invocation.

1. The mini container resolves constructor dependencies, detects cycles, and closes components in reverse order.
2. The proxy opens and commits or rolls back a JDBC transaction, and self-invocation visibly bypasses it.

### User Story 2 — Host the control plane on Spring Boot (P2)

**Independent test** Start `flow-server` against Testcontainers PostgreSQL and drive a run through the REST API.

1. Starting, inspecting and cancelling runs works through versioned endpoints with Problem Details errors.
2. The scheduler loop starts after the context is ready and stops gracefully before the pool closes.

### User Story 3 — Reproduce and explain Spring's transaction pitfalls (P3)

**Independent test** Each reproduce-first pitfall has a failing test and an explained fix.

1. Self-invocation, checked-exception rollback, propagation and thread hops are each demonstrated and documented.

### User Story 4 — Operate the service (P4)

**Independent test** Query health and metrics while the scheduler runs, then stop the database.

1. Liveness and readiness reflect scheduler and database state. Metrics expose scheduler pass duration and pool usage with bounded labels.

### User Story 5 — Clear a failed task and rerun it with its downstream (P5)

An operator fixes a bad input and clears a failed task in yesterday's run. The
task and its downstream tasks run again as new attempts, the run reopens, and
the earlier attempts remain in history. This is Airflow's "Clear".

**Independent test** Clear a failed task with downstream while a scheduler pass
is running, then clear the same task twice concurrently.

1. Clearing creates exactly one new eligible attempt per cleared task instance, keeps all earlier attempts, and moves a finished run back to running.
2. Clearing a task that is currently running is rejected or handled by a documented policy, never by silently losing the running attempt's result.

## Requirements

- **FR-001** A laboratory container MUST resolve constructor injection, detect dependency cycles, and manage start and stop order. It MUST NOT become production code.
- **FR-002** A laboratory JDK dynamic proxy MUST demarcate JDBC transactions around interface calls and demonstrate self-invocation bypass.
- **FR-003** `flow-server` MUST depend on `flow-core` and `flow-persistence`. Neither may depend on Spring.
- **FR-004** The operator API MUST start runs, cancel runs and tasks, and query runs, task instances and attempts with pagination. It MUST use a documented versioning policy and RFC 9457 Problem Details for errors.
- **FR-005** The scheduler loop and heartbeat MUST be lifecycle-managed: they start after the context is ready and stop, draining the current pass, before the datasource closes.
- **FR-006** Transaction boundaries MUST match SPEC-008's transition boundaries. Each pitfall in "Reproduce first" MUST have a regression test.
- **FR-007** Health and readiness endpoints MUST reflect database connectivity and scheduler heartbeat. Metrics MUST avoid unbounded labels such as run IDs.
- **FR-008** The operator API MUST clear task instances, optionally with their downstream or upstream closure and only failed ones, through one conditional transaction per request. Clearing MUST preserve attempt history, reopen a final run, be idempotent for a repeated request identity, and apply a documented policy to running instances. A preview MUST list the instances a clear would affect.
- **NFR-001** Spring Boot and dependency versions are pinned and verified compatible with Java 25 at activation.
- **NFR-002** Integration tests use Testcontainers. Slice tests are used where they shorten feedback without hiding behavior.

## Success Criteria

- **SC-001** The mini container and proxy work and the self-invocation bypass is explained.
- **SC-002** A run completes end to end through the REST API on Spring Boot with unchanged SPEC-008/009 invariants.
- **SC-003** All five pitfalls are reproduced, explained and guarded by tests.
- **SC-004** Graceful shutdown completes a scheduler pass and releases the pool without errors.
- **SC-005** A cleared failed task and its downstream rerun to success with complete attempt history, concurrent clears of the same task create one new attempt each, and a clear racing a scheduler pass leaves no task both running and eligible.

## Prior art

Airflow 3 serves its public REST API and its Execution API with FastAPI, as a
separate API server component, and keeps the scheduler a separate process
([research](../../docs/research/AIRFLOW_ARCHITECTURE.md)). Temporal's frontend
service fronts the history and matching services. Decide in T006 whether
FlowEngine's API and scheduler share a process now, and record the revisit condition.

## Definition of Done

Labs and service tasks are demonstrated, pitfalls are guarded, domain and core
remain framework-free, and the maintainer approves completion.

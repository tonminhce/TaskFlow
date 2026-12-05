# Implementation Plan — Remote Workers, Leases and Fencing

**Feature** SPEC-011 · **Spec** [spec.md](spec.md) · **Date** 2026-12-03

## Summary

Keep durable authority in PostgreSQL and teach network coordination through the SPEC-010 `flow-server` execution API and separate `flow-worker` processes. Reproduce the paused-worker timeline, then prove leases, fencing, idempotent operations and history checking under injected faults (revised 2026-12-05: Spring moved to SPEC-010, external effects to SPEC-012).

## Technical Context

Java 25, PostgreSQL/JDBC baseline from SPEC-008/009, the SPEC-010 Spring Boot server, and a worker built with plain Java `HttpClient` or Spring (decide and justify). Toxiproxy or a hand-written TCP proxy for fault injection. Single database authority under stated durability assumptions, multiple worker JVMs and testable network/clock fault boundaries. [Spring Boot system requirements](https://docs.spring.io/spring-boot/system-requirements.html).

## Constitution Check

Domain/core remain framework-independent. The maintainer defines ownership, version/transaction compatibility, schemas, report handling, application code and all meaningful tests. Correctness requires evidence for reordering, simultaneous renewal and expiry, side effects and stale workers. Redis, Kafka and external coordinators are outside this scope.

## Project Structure

The control plane (`flow-server`) hosts identity validation and authoritative state. Workers own workload execution, cooperative cleanup and observations. The [execution contract](contracts/execution.md) describes outcomes, independent of exact routes or Java types. Separately document vetted scaffolding when this feature is activated.

## Phase 0 — Research

Trace the existing claim, release and transaction contracts. Compare local proof of exit with remote lease authority, including stale workers. External effects are SPEC-012. Read [research](research.md) and inspect the [fault cases](failure-scenarios.md).

## Phase 1 — Design and validation

Review protocol and authority first, then the pull-based worker, leases, fencing, idempotency, injected network faults and history checking. Downstream effects belong to SPEC-012. Report uncertain histories and compatibility limits.

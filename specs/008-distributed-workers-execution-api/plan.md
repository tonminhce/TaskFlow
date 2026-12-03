# Implementation Plan — Distributed Workers and Execution API

**Feature** SPEC-008 · **Spec** [spec.md](spec.md) · **Date** 2026-12-03

## Summary

Keep durable authority in PostgreSQL and teach network coordination through a Spring Boot control-plane adapter and worker processes. Prove metadata fencing and replay semantics under fault before measuring efficiency.

## Technical Context

Java 25, PostgreSQL/JDBC baseline from SPEC-006/007, Spring Boot web/application adapters and plain Java execution boundaries. Spring Boot 4.2.0 is a documented compatible candidate. Verify and pin the exact release and transitive components at activation. Single database authority under stated durability assumptions, multiple worker JVMs and testable network/clock fault boundaries. [Spring Boot system requirements](https://docs.spring.io/spring-boot/system-requirements.html).

## Constitution Check

Domain/core remain framework-independent. The maintainer defines ownership, version/transaction compatibility, schemas, report handling, application code and all meaningful tests. Correctness requires evidence for reordering, simultaneous renewal and expiry, side effects and stale workers. Redis, Kafka and external coordinators are outside this scope.

## Project Structure

The control plane hosts identity validation, authoritative state and Spring composition. Workers own workload execution, cooperative cleanup and observations. The [execution contract](contracts/execution.md) describes outcomes, independent of exact routes or Java types. Separately document vetted scaffolding when this feature is activated.

## Phase 0 — Research

Trace the existing claim, release and transaction contracts. Compare local proof of exit with remote lease authority, including stale workers and external effects. Read [research](research.md) and inspect the [fault cases](failure-scenarios.md).

## Phase 1 — Design and validation

Review protocol and authority first, then a Spring composition and transaction laboratory, the supervised worker lifecycle and finally injected network and downstream failures. Report uncertain histories and compatibility limits.

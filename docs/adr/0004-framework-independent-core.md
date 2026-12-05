# ADR 0004 — Framework-independent domain and core

**Status** Accepted · **Date** 2026-12-03

## Context

Workflow semantics should survive changes in executors, transport, and persistence.

## Problem

Adopting a framework in the core would couple lifecycle and graph rules to
container APIs and could hide the concurrency mechanisms being studied.

## Constraints

Domain and core production code use pure Java. Spring Boot is a candidate for
the control plane in SPEC-010 and the execution API in SPEC-011, subject to Java 25
compatibility verification (renumbered 2026-12-05; see ADR 0009).

## Considered alternatives

A framework-centered core would simplify composition in the first adapter.
An independent core puts explicit composition and lifecycle at the boundary.

## Decision

Keep domain and core framework-independent. Add adapters for concrete external
needs and select internal interfaces after identifying the variation they serve.

## Rationale

Workflow semantics remain directly verifiable and common to future adapters.

## Consequences

Adapters will need explicit translation and configuration when introduced.
Core API decisions remain part of the active feature's design work.

## Validation methodology

Inspect Maven dependencies and imports. Run domain and core tests with the JDK
and test dependencies alone as those tests are added.

## Revisit conditions

If a stable boundary cannot express a required behavior, bring a specific case
and compare composition or adapter designs before amending the decision.

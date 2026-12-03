# ADR 0003 — Modular monolith before separate services

**Status** Accepted · **Date** 2026-12-03

## Context

The initial milestones study concurrency, immutable workflow modeling, and local execution.

## Problem

Code needs boundaries early. Deployment and coordination boundaries require
evidence from a working runtime.

## Constraints

The bootstrap has three Maven modules, a single learning workstation, and
local JVM execution.

## Considered alternatives

One undivided module reduces build configuration. Separate services introduce
independent deployment and network failure modes immediately.

## Decision

Start with a Maven modular monolith. Give concurrency, domain, and core
orchestration their own roles. Add deployable modules when active specs justify
their boundaries.

## Rationale

Module boundaries establish ownership while keeping the initial tests and
debugging inside one process.

## Consequences

There is one early process boundary. Worker identity, remote dispatch, and
network recovery are specified after local behavior is understood.

## Validation methodology

Verify the standalone concurrency build, review dependency direction, and
document any proposed cross-module contract during SPEC-002 or SPEC-003.

## Revisit conditions

Durability, scheduler availability, or independent worker scaling requires a
new deployment boundary with observable validation criteria.

# ADR 0009 — Service decomposition and Spring Boot at the adapter boundary

**Status** Proposed (accept or reject when activating SPEC-010) · **Date** 2026-12-05

## Context

ADR 0003 starts with a modular monolith and defers deployment boundaries until
evidence demands them. By SPEC-010, the control plane needs an HTTP API,
lifecycle management and configuration. SPEC-011 adds remote workers, and SPEC-012
needs a downstream service that owns its own data to make external effects real.

## Problem

Choose the deployable units and where Spring Boot is allowed.

## Constraints

Constitution IV: `flow-domain` and `flow-core` remain framework-free. Spring
Boot's Java 25 support must be verified for the selected release.

## Considered alternatives

1. Keep one process for everything. This gives no network failure modes for workers, and no data ownership boundary.
2. Split scheduler, API, worker, triggerer and ledger into separate services immediately. That is too many moving parts before the evidence exists.
3. Introduce deployables one feature at a time: `flow-server` (API plus scheduler, SPEC-010), `flow-worker` (SPEC-011), `ledger-service` with its own database (SPEC-012), and a triggerer process when SPEC-016 shows the need.

## Decision

Adopt alternative 3. Spring Boot is allowed in `flow-server` and `ledger-service`.
`flow-worker` may use plain Java or Spring, with the choice recorded in SPEC-011.
Whether the API and scheduler share a process is decided in SPEC-010 T006.

## Rationale

Each boundary arrives with the failure it teaches: network partial failure for
workers, and data ownership and dual writes for the ledger.

## Consequences

More processes in local Compose. Contracts between services need versioning.
Each service owns its schema and migrations.

## Validation methodology

Dependency checks (no Spring in domain or core), contract tests between
services, and the SPEC-011 and SPEC-012 fault experiments.

## Revisit conditions

SPEC-017 shows the API and scheduler interfering (separate them), or worker
fleet scaling needs a different transport (evaluate in SPEC-018).

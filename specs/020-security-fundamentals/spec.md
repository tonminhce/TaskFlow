# Feature Specification — Security Fundamentals (cross-cutting track)

**Feature** `SPEC-020` · `020-security-fundamentals`

**Prepared** 2026-12-05 · **Revised** 2026-12-06 (adds connections and variables behind a secrets backend, T008)

**Status** Prepared. A **track**: each task is activated together with its anchor feature ([ADR 0010](../../docs/adr/0010-cross-cutting-tracks.md), Proposed).

**Input** [Roadmap: parallel tracks](../../docs/ROADMAP.md#parallel-tracks). Added on request to cover security basics for a software engineer role.

## Problem and learning objectives

FlowEngine runs code, stores credentials, exposes an operator API, hands out
work to remote processes, calls external URLs, and deserializes stored
definitions. Each of these is a classic attack surface, and each appears in the
curriculum anyway. This track makes you attack your own system first, then
defend it: the same reproduce-then-fix loop as every other feature.

Learn secrets management, SQL injection and input validation, authentication
and authorization (password hashing, sessions versus tokens, JWT pitfalls),
broken access control, scoped short-lived machine credentials, unsafe
deserialization, server-side request forgery, dependency and supply-chain
risk, and threat modeling against the OWASP Top 10 and OWASP API Security Top 10.

**Safety rule.** Every attack in this track targets only your own local
FlowEngine services and throwaway data. Never test against systems you do not own.

## Reproduce first

1. Commit a database password to a throwaway repository, delete it in the next commit, and find it again in history with a secret scanner.
2. Build an operator query by string concatenation and extract other runs' data with a crafted filter.
3. Cancel another team's run through the operator API by changing an ID in the URL.
4. Point an HTTP trigger at `http://localhost` admin endpoints and read their responses.

## Scope and anchors

| Task | Anchor feature (activate with) | Topic |
| --- | --- | --- |
| T001 | SPEC-008 | Secrets hygiene and least-privilege database roles |
| T002 | SPEC-008 / SPEC-010 | SQL injection and input validation |
| T003 | SPEC-010 | Authentication and authorization for the operator API |
| T004 | SPEC-011 | Scoped, short-lived worker credentials |
| T005 | SPEC-008 (codec) and SPEC-016 (HTTP probes) | Unsafe deserialization and SSRF |
| T006 | SPEC-019 T001 | Dependency and supply-chain security |
| T007 | SPEC-012 | Threat model and OWASP review |
| T008 | SPEC-011 | Connections and variables behind a secrets backend |

### Non-goals

Penetration testing of external systems, building a cryptographic library,
running a production identity provider, compliance frameworks, and sandboxing
untrusted task code (see ADR 0008).

## User Scenarios & Testing

### User Story 1 — No secret is ever in the repository (P1)

Credentials come from the environment or a local secret store, CI scans for
leaks, and each service uses a database role with only the privileges it needs.

### User Story 2 — Inputs cannot change what a query or request does (P2)

Operator filters, sort fields, trigger URLs and stored definitions are validated,
parameterized or allow-listed.

### User Story 3 — Every caller is authenticated and authorized (P3)

Operators authenticate and can act only on runs they are allowed to manage.
Workers hold credentials scoped to their current assignment, which expire.

### User Story 5 — Tasks reach external systems without seeing more secrets than they need (P5)

A task reads the ledger connection and a reporting variable at run time. The
secret is encrypted at rest, fetched through the worker's scoped token, and
masked if the task prints it.

### User Story 4 — Risks are known and reviewed (P4)

A threat model and an OWASP review list risks, mitigations and accepted residual risk.

## Requirements

- **FR-001** No credential MAY appear in tracked files. CI MUST scan for secrets. Each service MUST use a database role limited to the privileges it needs.
- **FR-002** All SQL MUST use bound parameters. Identifiers that cannot be bound (sort columns) MUST come from an allow-list. Request input MUST be validated at the API boundary.
- **FR-003** The operator API MUST authenticate every request, store passwords only as slow salted hashes if it stores them, and enforce object-level authorization on every run and task operation.
- **FR-004** Worker credentials MUST be scoped to a worker and its current assignments, expire, and be rejected after revocation. Signing keys MUST be rotatable.
- **FR-005** Definition decoding MUST NOT use unrestricted Java deserialization. Outbound HTTP from triggers MUST be restricted by an allow-list and MUST NOT reach loopback, link-local or private addresses unless explicitly allowed.
- **FR-006** Dependencies MUST be scanned for known vulnerabilities in CI, and an SBOM MUST be produced for released images.
- **FR-007** A STRIDE threat model and an OWASP Top 10 / API Security Top 10 review MUST be recorded, with each risk mitigated or explicitly accepted.
- **FR-008** Connections and variables MUST be resolvable by tasks at run time through the execution API with the worker's scoped credential, from an ordered list of backends (an external secrets backend, then the environment, then the database). Secret fields stored in the database MUST be encrypted with a rotatable key. Known secret values MUST be masked in task logs.
- **NFR-001** Attack reproductions run only against local services and throwaway data, and are deleted or disabled after the fix is proven.
- **NFR-002** Security logs record who did what without recording secrets, tokens or payloads.

## Success Criteria

- **SC-001** Every reproduce-first attack works against the naive version and fails against the fixed one, with a regression test.
- **SC-002** A leaked or expired worker token cannot report on any assignment.
- **SC-003** CI blocks a committed secret and a dependency with a known critical vulnerability.
- **SC-004** The threat model and OWASP review are complete and reviewed.
- **SC-005** A task reads a connection through its scoped token, a database dump shows only ciphertext, key rotation keeps old secrets readable, and a printed secret appears masked in the task log.

## Prior art

Airflow 3's Execution API authenticates each task with a short-lived JWT scoped to
that task instance. Airflow stores connections and variables with optional
encryption (Fernet) and supports external secrets backends. Its security model
document explains which roles are trusted with what ([Airflow security model](https://airflow.apache.org/docs/apache-airflow/stable/security/security_model.html)).

## Definition of Done

Each task is demonstrated with its attack reproduction, fix and regression test
when its anchor feature is active, and the maintainer approves completion.

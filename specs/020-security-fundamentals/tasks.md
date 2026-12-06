# Tasks — Security Fundamentals (cross-cutting track)

**Feature** `SPEC-020`

**Input** [Requirements](spec.md), [plan](plan.md), [research](research.md),
[quickstart](quickstart.md). Activate each task together with its anchor
feature ([ADR 0010](../../docs/adr/0010-cross-cutting-tracks.md)). Each task
follows the [engineering loop](../../docs/learning/ENGINEERING_LOOP.md). Attack
only your own local services and throwaway data (NFR-001).

## Phase 1 — Secrets and inputs (US1, US2)

### T001 — Keep secrets out of the repository

- [ ] T001 [US1] Manage credentials safely and apply least privilege.
  - **Anchor** SPEC-008.
  - **Dependencies** SPEC-019 T001 (for the CI scan).
  - **Reproduce** In a **throwaway** repository, commit a password, remove it in
    the next commit, and find it in history with a secret scanner such as gitleaks.
    Then connect `flow-server` as the database owner and drop a table from application code.
  - **Understand** Explain why deleting a secret does not remove it from history,
    what rotation means, the difference between configuration and secrets, and
    the least-privilege role split already in the [local database guide](../../docs/LOCAL_DATABASE.md).
  - **Design** Choose how each service receives secrets (environment variables,
    files mounted at runtime, or a secret store) and the privileges of each role.
  - **Build** Secret handling, role grants, and a CI secret scan (FR-001).
  - **Prove** The scan fails on a planted fake secret. The runtime role cannot run DDL.
  - **Evaluate** Write the rotation procedure and how long it takes.
  - **Read** [OWASP Secrets Management Cheat Sheet](https://cheatsheetseries.owasp.org/cheatsheets/Secrets_Management_Cheat_Sheet.html),
    [gitleaks](https://github.com/gitleaks/gitleaks), [PostgreSQL privileges](https://www.postgresql.org/docs/current/ddl-priv.html).
  - **Done when** The scan, roles and rotation note are reviewed.

### T002 — Stop injection at every boundary

- [ ] T002 [US2] Parameterize SQL, allow-list identifiers and validate API input.
  - **Anchor** SPEC-008 (repositories), then SPEC-010 (operator API).
  - **Dependencies** SPEC-008 T003.
  - **Reproduce** On a throwaway branch, build a run-history filter by string
    concatenation and read another run's data with a crafted value. Then try the
    same through a sort parameter, which cannot be bound as a parameter.
  - **Understand** Explain how prepared statements separate code from data, why
    identifiers need allow-lists, and why validation belongs at the boundary while
    parameterization belongs at the query.
  - **Design** Define validation rules for each operator API input and the sort allow-list.
  - **Build** Parameterized queries everywhere and boundary validation with Problem Details errors (FR-002).
  - **Prove** Both injection attempts fail, with regression tests.
  - **Evaluate** Search your code for any remaining string-built SQL and record the result.
  - **Read** [OWASP SQL Injection Prevention Cheat Sheet](https://cheatsheetseries.owasp.org/cheatsheets/SQL_Injection_Prevention_Cheat_Sheet.html),
    [PreparedStatement](https://docs.oracle.com/en/java/javase/25/docs/api/java.sql/java/sql/PreparedStatement.html).
  - **Done when** Attacks, fixes and the search result are reviewed.

## Phase 2 — Identity and access (US3)

### T003 — Authenticate operators and enforce object-level authorization

- [ ] T003 [US3] Secure the operator API with Spring Security.
  - **Anchor** SPEC-010.
  - **Dependencies** T002, SPEC-010 T004.
  - **Reproduce** (a) Cancel a run with no credentials. (b) As user A, cancel
    team B's run by changing the run ID in the URL (broken object-level
    authorization, OWASP API1).
  - **Understand** Explain authentication versus authorization, password hashing
    (bcrypt or Argon2, salts, work factors), sessions versus bearer tokens, JWT
    pitfalls (algorithm confusion, missing expiry or audience checks), and why
    authorization must be checked per object, not only per endpoint.
  - **Design** Choose the authentication mechanism (start with HTTP Basic or API
    keys plus roles, then optionally an OAuth2 resource server) and how run
    ownership is modeled.
  - **Build** Authentication and per-object authorization (FR-003).
  - **Prove** Both reproductions fail with the correct status code, and role tests cover every endpoint.
  - **Evaluate** Note what a stolen operator credential can still do, and how to limit it.
  - **Read** [Spring Security reference](https://docs.spring.io/spring-security/reference/),
    [OWASP API Security Top 10 (2023)](https://owasp.org/API-Security/editions/2023/en/0x11-t10/),
    [OWASP Password Storage Cheat Sheet](https://cheatsheetseries.owasp.org/cheatsheets/Password_Storage_Cheat_Sheet.html).
  - **Done when** Access-control tests pass and the residual-risk note is reviewed.

### T004 — Give workers scoped, short-lived credentials

- [ ] T004 [US3] Issue per-assignment tokens and rotate signing keys.
  - **Anchor** SPEC-011.
  - **Dependencies** T003, SPEC-011 T001.
  - **Reproduce** Use one shared worker secret. Copy it to a rogue process and report completion for an assignment it never received.
  - **Understand** Explain scoped tokens (subject, audience, expiry, assignment
    claims), signature verification, key rotation with key IDs, and how Airflow 3
    issues a short-lived token per task instance.
  - **Design** Define token claims, lifetime relative to the lease (SPEC-011 T003), renewal, revocation and rotation.
  - **Build** Token issuing and verification in the execution API (FR-004).
  - **Prove** Expired, wrong-scope, revoked and old-key tokens are rejected, and a rotation succeeds without stopping workers (SC-002).
  - **Evaluate** Compare token scope with fencing epochs: which attacks does each stop?
  - **Read** [RFC 7519 JWT](https://www.rfc-editor.org/rfc/rfc7519), [RFC 8725 JWT best practices](https://www.rfc-editor.org/rfc/rfc8725),
    [Airflow security model](https://airflow.apache.org/docs/apache-airflow/stable/security/security_model.html).
  - **Done when** Token tests and the comparison are reviewed.

### T008 — Store connections and variables behind a secrets backend

- [ ] T008 [US5] Resolve connections and variables for tasks without exposing secrets at rest, in transit or in logs.
  - **Anchor** SPEC-011.
  - **Dependencies** T001, T004. SPEC-006 T009 for log masking.
  - **Reproduce** Store a connection password in plain text in a table and in an
    environment variable. Show it in a `pg_dump`, in `/proc/<pid>/environ` (or
    `ps eww` on macOS) and in a task log that prints its configuration.
  - **Understand** Explain envelope encryption (data key encrypted by a key
    encryption key), why Airflow's Fernet key needs rotation support, how a
    secrets backend lookup order works, why caching a secret trades freshness for
    load, and why masking only works for values the system knows.
  - **Design** Choose the connection model, the backend order, the encryption and
    rotation scheme, the cache lifetime, and how a task asks for a connection
    through the execution API with its scoped token.
  - **Build** Connection and variable resolution with encryption at rest and log
    masking (FR-008). Use a local file or Vault dev server as the external backend.
  - **Prove** The reproduction fails against the fixed version: ciphertext in the
    dump, masked log output, a rotation that keeps old values readable, and a
    token for another assignment that is refused (SC-005).
  - **Evaluate** List what masking cannot catch (encoded, split or derived values)
    and what that means for the threat model in T007.
  - **Read** [Airflow connections](https://airflow.apache.org/docs/apache-airflow/stable/authoring-and-scheduling/connections.html),
    [Airflow secrets backends](https://airflow.apache.org/docs/apache-airflow/stable/security/secrets/secrets-backend/index.html),
    [OWASP Secrets Management Cheat Sheet](https://cheatsheetseries.owasp.org/cheatsheets/Secrets_Management_Cheat_Sheet.html).
  - **Done when** Reproduction, fix and evaluation are reviewed.

## Phase 3 — Dangerous inputs and dependencies (US2, US1)

### T005 — Refuse unsafe deserialization and server-side request forgery

- [ ] T005 [US2] Harden the definition codec and outbound trigger requests.
  - **Anchor** SPEC-008 (definition codec), then SPEC-016 (HTTP trigger probes).
  - **Dependencies** SPEC-008 T003.
  - **Reproduce** (a) Show that `ObjectInputStream` instantiates any serializable
    class named in the stream, by deserializing a harmless class you did not
    expect. Do not build a real exploit chain. (b) Point an HTTP trigger at
    `http://127.0.0.1` admin or actuator endpoints and read the response through the trigger result.
  - **Understand** Explain why Java deserialization of untrusted data is
    dangerous (gadget chains), what serialization filters (JEP 290, JEP 415)
    provide, and how SSRF abuses a server's network position, including redirects and DNS tricks.
  - **Design** Confirm the codec never uses Java serialization. Define the trigger URL allow-list and address checks after DNS resolution and on redirects.
  - **Build** The hardened codec path and outbound request policy (FR-005).
  - **Prove** Both reproductions fail, including a redirect to a blocked address.
  - **Evaluate** List remaining outbound risks and how a network policy would back up the code check.
  - **Read** [OWASP Deserialization Cheat Sheet](https://cheatsheetseries.owasp.org/cheatsheets/Deserialization_Cheat_Sheet.html),
    [JEP 415](https://openjdk.org/jeps/415), [OWASP SSRF Prevention Cheat Sheet](https://cheatsheetseries.owasp.org/cheatsheets/Server_Side_Request_Forgery_Prevention_Cheat_Sheet.html).
  - **Done when** Reproductions, fixes and tests are reviewed.

### T006 — Scan dependencies and produce an SBOM

- [ ] T006 [US1] Detect vulnerable dependencies and describe what you ship.
  - **Anchor** SPEC-019 T001, extended with SPEC-019 T007.
  - **Dependencies** SPEC-019 T001.
  - **Reproduce** On a throwaway branch, pin a dependency version with a published critical CVE and confirm nothing in your build notices.
  - **Understand** Explain transitive dependencies, CVE databases, false positives, and what an SBOM (CycloneDX) is for.
  - **Design** Choose a scanner (OWASP Dependency-Check or GitHub Dependabot) and the failure policy.
  - **Build** The scan in CI and SBOM generation for images (FR-006).
  - **Prove** The planted vulnerable version fails CI (SC-003).
  - **Evaluate** Record scan time, noise, and your triage rule for findings.
  - **Read** [OWASP Dependency-Check](https://owasp.org/www-project-dependency-check/), [CycloneDX](https://cyclonedx.org/).
  - **Done when** The scan and SBOM are in CI and reviewed.

## Phase 4 — Review (US4)

### T007 — Threat-model FlowEngine and review it against OWASP

- [ ] T007 [US4] Write a STRIDE threat model and an OWASP review.
  - **Anchor** SPEC-012.
  - **Dependencies** T001–T005, T008.
  - **Reproduce** Pick one data flow (operator → server → worker → ledger) and list every way it could be abused before reading any checklist.
  - **Understand** Explain trust boundaries, data-flow diagrams and STRIDE
    (spoofing, tampering, repudiation, information disclosure, denial of service,
    elevation of privilege).
  - **Design** Draw the data-flow diagram with trust boundaries for all services.
  - **Build** The threat model and an OWASP Top 10 (2021) and API Security Top 10
    (2023) review, each risk mitigated, linked to a task, or accepted with reasoning (FR-007).
  - **Prove** Every high risk maps to a test or a recorded acceptance (SC-004).
  - **Evaluate** Record the top three residual risks and what would reduce them.
  - **Read** [OWASP Top 10](https://owasp.org/Top10/), [OWASP Threat Modeling Cheat Sheet](https://cheatsheetseries.owasp.org/cheatsheets/Threat_Modeling_Cheat_Sheet.html),
    Adam Shostack, *Threat Modeling: Designing for Security*.
  - **Done when** The threat model and review are approved.

## Traceability

| Success criterion | Tasks |
| --- | --- |
| SC-001 | T001, T002, T003, T005 |
| SC-002 | T004 |
| SC-003 | T001, T006 |
| SC-004 | T007 |
| SC-005 | T008 |

NFR-001 applies to every reproduction. NFR-002 is evidenced in T003 and T004.

## Dependencies & Execution Order

```text
SPEC-019 T001 → T006
T002 → T003 → T004
T002 → T005
T001–T005, T008 → T007
T001, T004 → T008
```

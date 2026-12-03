# Tasks — Distributed Workers and Execution API

**Input** [Specification](spec.md), [plan](plan.md), [execution contract](contracts/execution.md), [research](research.md), and [faults](failure-scenarios.md).

Use approved application, worker and infrastructure adapter boundaries. Core and domain stay pure Java. The maintainer selects exact paths, types, SQL, protocol and tests.

## Phase 1 — User Story 1 · Protocol and Spring boundaries (P1)

### T001 — Design the worker authorization and observation contract

- [ ] T001 [US1] Define the versioned execution contract before choosing HTTP types or routes.
  - **Dependencies** SPEC-007.
  - **Learning objectives** Explicit authority, API identity/versioning, validation and partial failure semantics.
  - **Problem and expected behavior** Dispatch, pickup, execution and durable acknowledgement have distinct owners and evidence. Unauthorized work and reports are refused (FR-001, FR-002).
  - **Invariants and constraints** INV-006, INV-007, NFR-001. Workers have no direct authority over control-plane tables.
  - **Acceptance and required tests** Describe and exercise legitimate and rejected operations, bad assignment scope, old/unknown protocol revision, malformed input and lost claim reply.
  - **Failure scenario and design questions** The network loses an acknowledgement. How does the worker find out whether it has authority to start? What does a caller need to distinguish unavailable from conflicting?
  - **Primary source** [Airflow source trace](../../docs/research/AIRFLOW_ARCHITECTURE.md) · [Idempotent APIs](https://aws.amazon.com/builders-library/making-retries-safe-with-idempotent-APIs/).
  - **Review focus and done** Review operation identity, compatibility and failure categories with counterexamples.

### T002 — Compose and operate the Spring adapters

- [ ] T002 [US1] Give approved Spring Boot adapters explicit composition, lifecycle and request boundaries.
  - **Dependencies** T001.
  - **Learning objectives** Constructor injection, typed properties, conditional configuration, HTTP lifecycle, validation, exception translation, health and graceful shutdown.
  - **Problem and expected behavior** Deploy and observe a control plane and independent workers with explicit adapter selection. Invalid configurations fail early, invalid requests are classified, and request shutdown and worker drain are separately observable (FR-001, FR-007, FR-008, NFR-001, NFR-002).
  - **Invariants and constraints** Keep Spring out of core/domain. Ensure credentials and sensitive payloads stay out of diagnostic context.
  - **Acceptance and required tests** Verify Java 25 dependency support, create human-authored integration tests with two configurations, invalid configuration/security scope and a request during controlled shutdown. Validate health/readiness observations against actual work intake.
  - **Failure scenario and design questions** HTTP intake stops while local workers remain alive. Which bean owns each resource and how do shutdown phases interact?
  - **Primary source** [Spring Boot requirements](https://docs.spring.io/spring-boot/system-requirements.html) · [Graceful shutdown](https://docs.spring.io/spring-boot/reference/web/graceful-shutdown.html) · [Container lifecycle](https://docs.spring.io/spring-framework/reference/core/beans/factory-nature.html).
  - **Review focus and done** Exercise approved composition and quantify drain observations in SC-001.

### T003 — Compare Spring and manual JDBC transaction ownership

- [ ] T003 [US1] Evaluate transaction boundaries through the approved Spring/JDBC adapter.
  - **Dependencies** T002.
  - **Learning objectives** Propagation, physical versus logical transactions, proxy advice, self-invocation, thread hops and connection pressure.
  - **Problem and expected behavior** Demonstrate when Spring manages the same ownership boundary as manual JDBC and when a call bypasses expected advice (FR-008).
  - **Invariants and constraints** Preserve INV-004, INV-006 and NFR-001. Independently submitted work owns its transaction boundary.
  - **Acceptance and required tests** Compare manual JDBC and declarative behavior, rollback and exception translation, nested propagation with pool limits, proxy versus self-call, and an independently scheduled call with observations of physical commit.
  - **Failure scenario and design questions** An inner scope commits or borrows a second connection unexpectedly. Which call intercepted the request and what happens if several outer calls retain connections?
  - **Primary source** [Spring propagation](https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative/tx-propagation.html) · [Annotation behavior](https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative/annotations.html).
  - **Review focus and done** Demonstrate SC-004 with connection and commit evidence, then document the selected boundary and trade-offs.

## Phase 2 — User Story 2 · Leased authority (P2)

### T004 — Exercise durable dispatch from independent workers

- [ ] T004 [US2] Use the execution contract for actual pickup, bounded intake and worker drain.
  - **Dependencies** T001, T002, T003.
  - **Learning objectives** Pull versus push, bounded backpressure, partial acknowledgement and worker supervision.
  - **Problem and expected behavior** Durable admitted work survives local submission failure and remote pickup is distinguishable from the workload's start. Drain stops new claim requests (FR-002, FR-007).
  - **Invariants and constraints** INV-005, INV-006, INV-008. Maintain separate limits for observation waits, work and backend connections.
  - **Acceptance and required tests** Run two worker JVMs, then interrupt one before pickup, after a lost assignment reply, and during drain with an unresponsive test task.
  - **Failure scenario and design questions** Control plane accepts a claim while a worker is about to shut down. Which records represent undispatched, accepted and running work?
  - **Primary source** [Airflow source trace](../../docs/research/AIRFLOW_ARCHITECTURE.md) · [Spring Boot graceful shutdown](https://docs.spring.io/spring-boot/reference/web/graceful-shutdown.html).
  - **Review focus and done** Explain pressure propagation and produce two-worker and drain evidence for SC-001.

### T005 — Prove lease renewal and stale-owner exclusion

- [ ] T005 [US2] Design and verify monotonic ownership authority in the persistence and execution boundaries.
  - **Dependencies** T004.
  - **Learning objectives** Leases, epoch scope, pauses, clock assumptions, fenced operations and handoff races.
  - **Problem and expected behavior** A suspected old worker can resume and report after ownership has moved. Only current ownership can change attempt, reservation and progress (FR-003, FR-004).
  - **Invariants and constraints** INV-004, INV-005, INV-007. Test the time source and expiry assumptions. Physical work may survive lease expiry.
  - **Acceptance and required tests** Exercise epoch 41→42 with delayed old renewal/start/completion, renewal versus expiry, pause versus process death, time movement, and recovery after database unavailability. Replay an assignment with a lost reply after expiry and distinguish historical evidence from active authority. Count logical reservations and physical workload activity separately while bodies overlap.
  - **Failure scenario and design questions** Worker A wakes at the old epoch when the successor becomes active. Where must epoch validation occur? Can storage failover preserve the epoch ordering assumed by the design?
  - **Primary source** [Chubby paper](https://research.google/pubs/the-chubby-lock-service-for-loosely-coupled-distributed-systems/) · [PostgreSQL clock functions](https://www.postgresql.org/docs/18/functions-datetime.html).
  - **Review focus and done** Present permitted and rejected histories under the same fault timeline, including logical versus physical capacity (SC-002).

## Phase 3 — User Story 3 · Replay and external effects (P3)

### T006 — Reconcile repeated completion and release reports

- [ ] T006 [US3] Make report replay and downstream effects consistent at the control-plane boundary.
  - **Dependencies** T005.
  - **Learning objectives** Logical request identity, conflicting intent, idempotency and lost commit replies.
  - **Problem and expected behavior** Repeated or reordered reports produce one logical transition, one release and no duplicate downstream readiness (FR-004, FR-005).
  - **Invariants and constraints** INV-004–007, NFR-002. Observing a prior recorded result must not reopen ownership.
  - **Acceptance and required tests** Lose the accepted reply, send exact and conflicting replays, reverse order of delayed messages, and race reporting with cancellation and replacement. Compare current-epoch completion on both sides of task deadline resolution and accepted run cancellation before a delayed remote start. Observe independently committed state, reservation units, attempt budgets and readiness.
  - **Failure scenario and design questions** A formerly legitimate report is replayed after authority moves. Does returning a prior known result mutate newer state? How is conflicting intent identified?
  - **Primary source** [Making retries safe with idempotent APIs](https://aws.amazon.com/builders-library/making-retries-safe-with-idempotent-APIs/).
  - **Review focus and done** Verify reports across restart and compare accounting with SC-002.

### T007 — Compare metadata and effect guarantees

- [ ] T007 [US3] Exercise a cooperating and non-cooperating external dependency in the distributed lab.
  - **Dependencies** T006.
  - **Learning objectives** At-least-once attempts, ambiguous effects, downstream idempotency and reconciliation.
  - **Problem and expected behavior** Metadata fencing prevents stale state updates. A payment, email or file effect still follows the external resource's contract (FR-006).
  - **Invariants and constraints** INV-011 and replay assumptions of INV-008. Use synthetic effects and explicit retry classification.
  - **Acceptance and required tests** Record external success followed by worker exit, response lost after processing, duplicate request with different intent, and late owner attempting an update. Compare controlled timelines with and without downstream cooperation.
  - **Failure scenario and design questions** Only the external endpoint knows whether it processed an operation. Which evidence admits retry, and when must an operator reconcile?
  - **Primary source** [Idempotent API case study](https://aws.amazon.com/builders-library/making-retries-safe-with-idempotent-APIs/) · [Chubby paper](https://research.google/pubs/the-chubby-lock-service-for-loosely-coupled-distributed-systems/).
  - **Review focus and done** Demonstrate SC-003 and document effect boundaries and any residual ambiguity.

## Dependencies & Execution Order

T001 → T002 → T003 → T004 → T005 → T006 → T007.

| Requirements | Tasks |
| --- | --- |
| FR-001, NFR-001, SC-001 | T001, T002, T004 |
| FR-002 | T001, T004 |
| FR-003, FR-004, SC-002 | T005, T006 |
| FR-005, NFR-002 | T002, T006 |
| FR-006, SC-003 | T007 |
| FR-007 | T002, T004 |
| FR-008, SC-004 | T002, T003 |

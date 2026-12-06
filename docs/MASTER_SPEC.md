# FlowEngine master specification

## Purpose and deliverable

FlowEngine is a Java-native distributed DAG orchestration curriculum. Every task follows the [engineering loop](learning/ENGINEERING_LOOP.md): reproduce, understand, design, build, prove, evaluate. A
maintainer starts with concurrency primitives, develops a local runtime, and
adds durable recovery, multiple schedulers and workers, time-based and deferred
work, artifact handling and measured capacity. The [roadmap](ROADMAP.md) enumerates
each independently testable slice. The [constitution](../.specify/memory/constitution.md)
governs implementation and review.

## Representative workloads

| Workload | Useful acceptance and performance evidence | Features |
| --- | --- | --- |
| Daily reconciliation of synthetic transactions | Partition an input set, validate partitions, aggregate and publish a report. Scale to millions of input records while work and memory stay bounded. Repeat a historical run across a changed graph and a daylight-saving transition. | SPEC-002, SPEC-004–009, SPEC-013, SPEC-014, SPEC-017 |
| ETL with 10,000 discovered files | Dynamic fan-out with replay of partial expansion, independently retried partitions, fan-in over frozen membership, and a multi-gigabyte streaming result. | SPEC-004–006, SPEC-014, SPEC-015, SPEC-017 |
| An asynchronously approved report | Defer a task during external waiting, restart the trigger evaluator, receive duplicate approvals and resume only the active wait occurrence. | SPEC-011, SPEC-016, SPEC-017 |
| Interrupted payment simulation | A response is lost after a synthetic external effect. Distinguish unknown side effect, durable task history, stale owner, and safe retry with a cooperative endpoint. | SPEC-005, SPEC-008, SPEC-011, SPEC-012 |
| Operational read model or independent consumer (evaluated) | Compare backlog, event lag and cache staleness under representative pressure. Demonstrate authority and baseline recovery if a candidate service fails. | SPEC-017–018 |

Sample record counts are exercise inputs. Use machine-appropriate sizes and record
the settings and measured distributions. There are no measured performance claims
in this preparation.

## Terminology

| Concept | Meaning |
| --- | --- |
| Workflow identity | Stable identity across published revisions of a workflow. |
| Workflow definition and version | Immutable authored task and dependency graph and configuration accepted as one revision. |
| Task definition and dependency | Authored unit of work and a directed prerequisite relation inside a version. Logical dependency evaluation is a runtime decision over observed outcomes. |
| Workflow run | Runtime interpretation of one version and its original inputs, with independent run state and optional scheduling intent. |
| Task instance | Runtime identity scoped to a run, a task definition and, when mapped, an occurrence within a frozen expansion. |
| Execution attempt | Attributable try with retained outcome history. An ownership epoch authorizes a claimant and can change independently of the recorded outcome. A resume has a documented segment/attempt policy. |
| Eligibility | Logical permission to proceed, still waiting, or unable to satisfy prerequisites under the rule. |
| Admission and reservation | A bounded decision to use declared resources. Weight and reservation lifetime are separate from work identity and physical use. |
| Claim and assignment | Current authority over a work item and the observation of that grant by an execution participant. Neither is evidence of task body start. |
| Ownership epoch and lease | Durably ordered grant generation for a work scope and its time-bounded authority. Expiry does not prove process or body exit. |
| Schedule, interval and backfill | Policy shaping future run intent, the input data range as applicable, and a bounded request to reconstruct explicitly selected historical intent. |
| Trigger and wait occurrence | Durable correlation between a deferrable task and an awaited condition. Delivery and resume are separately observable. |
| Artifact reference | Bounded metadata giving access to complete, validated content within a storage contract. |

## Cross-specification contracts

1. **Definition boundary.** An author publishes a validated immutable definition.
   A run pins its version. Generic API, graph representation, and serialization
   choices belong to SPEC-002. The stored format and its compatibility belong to SPEC-008.
2. **Scheduling boundary.** A scheduler decides eligibility, admission, and
   recovery. Executor adapters handle submission and observation. Supervisors
   report what a worker body actually did. Preserve independent limits and
   explain saturated, impossible, rejected, and uncertain work.
3. **Lifecycle boundary.** Each accepted outcome has a legal predecessor and
   authority. Retry leaves prior attempt history and preserves eligibility and
   resource bounds. Logical terminal outcome, cooperative cancellation, and
   physical exit are separate. Local retry waits for prior body exit. SPEC-011
   allows separately justified leased remote recovery with newer authority,
   preserved history and explicit external-effect policy.
4. **Durability boundary.** From SPEC-008, PostgreSQL is authoritative for
   committed workflow, lifecycle and work records. Authoritative acknowledgement
   and delivery have independent evidence. Reconcile uncertain commits and any
   derived scheduling data. SPEC-007's journal is a laboratory comparator, not the authority.
5. **Distributed authority.** SPEC-009 introduces global reservation and work
   claim invariants. SPEC-011 validates worker identity and current assignment
   through an execution API and monotonic ownership. SPEC-012 extends fencing and
   idempotency to a cooperating service and adds the outbox for notifications.
   Effects on non-cooperating systems require reconciliation.
6. **Time, shape and content.** Historical selection pins definitions. Expansion
   and wake-ups recover stable identity across duplicates. Metadata carries
   references and integrity evidence rather than unbounded payloads.
7. **Evidence and compatibility.** Each feature adds structured evidence
   appropriate to its stage. Optimization or additional infrastructure must
   preserve baseline contracts, record affected callers/data and state
   migration or fallback behavior.

See the [canonical invariants](architecture/INVARIANTS.md), [failure model](architecture/FAILURE_MODEL.md)
and [engineering context](architecture/ENGINEERING_CONTEXT.md) for scope and validation.

## Boundaries and non-goals

Keep the local core and domain pure Java, the early shape a modular monolith,
and the PostgreSQL-coordinated system the durable baseline. The system orchestrates
workloads and delegates computation. General-purpose distributed data
processing, cluster management, arbitrary-code sandboxing and general
exactly-once external execution are outside the curriculum. Kafka and Redis
are a required evaluation (SPEC-018), and their adoption is gated by [ADR 0006](adr/0006-defer-redis-and-kafka.md).

## Completion evidence

Each slice has its own requirements, design questions, human-authored test
scenarios, review and compatibility checks. Completed preparation means those
artifacts are actionable and consistent. Completed implementation requires the
maintainer's demonstrations and explicit approval. [Preparation status](PREPARATION_STATUS.md)
· [Review protocol](reviews/README.md).

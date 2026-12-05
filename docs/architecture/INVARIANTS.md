# FlowEngine correctness invariants

These are review properties for successive features. Safety specifies states and
histories that must be excluded. Liveness states the progress expected when its
assumptions hold. Task-level validation is in the [feature task index](../MASTER_TASK_INDEX.md)
and [failure model](FAILURE_MODEL.md).

### INV-001

**Safety · Bounded transfer and execution.** At each declared resource boundary
occupancy is nonnegative and no greater than its configured capacity. Confirmed
rejection authorizes zero execution. Accepted queue items account for FIFO and
duplicate values per SPEC-001. Local task body lifetime and result-handle lifetime
are independent. Validate with barriers at capacity one and under multiple
workers, blocked producer/consumer interruption and followed-up acceptance after
release. **Applies** SPEC-001, SPEC-004, SPEC-006, and later bounded intake.

### INV-002

**Safety · Eligibility and logical progress.** Execute a task only when its
dependency rule permits it and admission is valid. A duplicate or competing
notification cannot authorize a second logical release. When dependencies
become irreversibly unsatisfied, expose that outcome under the chosen rule.
Validate with branching, fan-in, duplicate/reordered completion and cancellation
races. **Applies** SPEC-004 onward.

### INV-003

**Safety · Version and run isolation.** A published workflow version is immutable,
acyclic and stable for accepted runs. Different runs of one workflow have
independent task-instance histories. Validate graph invalid inputs, independent
runs, publication of a replacement version and historical reconstruction after
restart. **Applies** SPEC-002 onward, persistence from SPEC-008.

### INV-004

**Safety · Explicit lifecycle and preserved attempts.** Every transition has a
documented authority and legal prior state. Terminal attempts remain inspectable
and unchanged by retry or replay. Validate competing completion/timeout/cancel,
retry, rollback and contradictory repeated results using independent observations.
**Applies** SPEC-005 onward.

### INV-005

**Safety · Weighted reservation and one release.** For each pool, the sum of live
authoritative reservation weights stays within the effective configured limit.
Consumption of several pools must be consistent. Only the authorized lifecycle
can release its reservation, once. Claim exclusion for one work item never proves
this global bound. Validate different-item contenders, several pools, release
replay, lower-limit policy and rollback. This invariant limits logical
reservations across the database and cannot bound physical work by stale or
uncooperative processes after loss of authority. **Applies** local limits in
SPEC-004/005, global coordination in SPEC-009 onward.

### INV-006

**Safety · Durable acknowledgement and logical replay.** Durable acceptance
has committed evidence under stated storage assumptions. An exact repeat can
recover that evidence, and divergent intent cannot produce a second outcome.
Work indicated by a commit remains discoverable through restart. Connection loss
is uncertainty, and physical delivery, claim, start and outcome each require
their own evidence. Validate crash before commit and after commit before reply
or dispatch, conflicting replay and independent database observations.
**Applies** SPEC-008 onward.

### INV-007

**Safety · Current authority.** Each contested work scope has at most one current
claim. From SPEC-011, replacement authority has a strictly newer epoch within a
durably ordered scope. Stale or revoked authority cannot mutate the current
outcome, renewal, reservation or downstream progress. An exact replay may return
known prior evidence without new mutation. A database failover policy must
retain monotonic authority or stop until reconciled. Validate a paused owner,
late request, renewal versus expiry, and recovery with uncertain commit.
**Applies** claim exclusion in SPEC-009 and fenced remote ownership in SPEC-011 onward.

### INV-008

**Conditional liveness · Progress and cleanup.** If the authority and required
resources recover, eligible work is eventually reconsidered under the stated
fairness, replay, scheduling and finite-execution assumptions. Work awaiting
duplicate resolution, human reconciliation, a required event or safe release
can remain unresolved and must be visible. An observation timeout bounds waiting,
and actual exit governs physical resource reclamation. Validate resumed work
after JVM and database failure, dropped notifications, overload relief, and
worker exit versus a cancelled handle. **Applies** all features with explicit
stage-specific assumptions.

### INV-009

**Safety · Deterministic durable identity across time and expansion.** Within
each declared identity scope, the same scheduling interval or backfill intent,
mapping membership, or deferred wait occurrence has one authoritative
interpretation across replay. A calendar policy can permit repeated wall labels
with distinct offsets. Resume must respect the active wait occurrence. Validate
DST folds and gaps, repeated backfill requests, partial expansion and duplicate
wake-ups after restart. **Applies** SPEC-013, SPEC-015 and SPEC-016.

### INV-010

**Safety · Artifact integrity and visibility.** A ready reference denotes
complete validated content under its storage contract. Readers see no partial
publish. Retrying a governing operation preserves reference identity rules, and
cleanup preserves reachable data. Validate writer interruption, corrupt content,
publication/metadata gaps and cleanup during read. **Applies** SPEC-014 onward (artifacts and small task outputs).

### INV-011

**Safety and limitation · External effects.** A metadata fence protects resources
that validate it. At-least-once recovery permits multiple executions and requires
an explicit retry/reconciliation policy for uncertain effects. A cooperating
destination can enforce its own idempotency contract. Validate idempotent and
non-idempotent synthetic payment or email cases and distinguish logical outcomes
from body invocations. **Applies** SPEC-005 cancellation limits, SPEC-008 onward
for durable uncertainty, SPEC-011 for metadata fencing, and SPEC-012 for fencing,
idempotency keys and reconciliation at a cooperating external service.

### INV-012

**Safety · Equivalent guarantees after optimization.** Executor choices,
benchmark optimization, caches and derived data cannot silently change
authoritative state or observably accepted contracts. Cache/stream failure
preserves the PostgreSQL baseline and recovery. Validate alternative variants
on identical traces, and restore authority after optional service loss or stale
observations. **Applies** SPEC-006, SPEC-017 and optional SPEC-018.

# Architecture evolution

Each row names a problem that justifies the next boundary. Status and dependencies
live in the [roadmap](../ROADMAP.md) and [dependency graph](../SPEC_DEPENDENCIES.md).
Promotion requires evidence from the relevant manual exercises.

| Stage | Starting limitation | Introduce and demonstrate | Keep the boundary clear |
| --- | --- | --- | --- |
| SPEC-001 · Java laboratory | Visibility, capacity and shutdown are hard to reason about under contention. | Bounded FIFO transfer, reusable worker pool, result and interrupt contracts. | Queue waiting and executor rejection have separate contracts. |
| SPEC-002–003 · Single JVM | Work has graph identity, dependency rules and bounded admission. | Validated immutable definitions, run isolation and observable scheduling decisions. | A graph order gives structure. Runtime eligibility needs live outcomes. |
| SPEC-004–005 · Local reliability | Races among outcomes and unsuitable execution strategies make a local runtime unreliable. | Lifecycle proof, retries, limited execution choices, supervision and equivalent JDK comparison. | Task outcome versus task body termination. Laboratory primitives are a comparator, with JDK facilities the production candidate. |
| SPEC-006 · Persistence | A process exit erases memory and future chains. | Durable history, transaction boundaries, restart and uncertain effects. | One scheduler JVM to demonstrate storage guarantees before distributed coordination. |
| SPEC-007 · Shared database coordination | Multiple schedulers can race for work and overbook shared capacity. | Separate claim uniqueness and weighted admission with database authority. | A scheduler stopping creates uncertainty about a claimed execution. |
| SPEC-008 · Remote execution | Worker timing and failures are independent from control plane processes. | Versioned worker operations, lease authority, heartbeat, fencing and replay. | A stale worker may continue. External resources decide which fences to validate. |
| SPEC-009–011 · Durable work over time | Historical intervals, runtime graph changes and external waits outlive processes. | Catch-up, bounded backfills, restart-safe mapping and durable trigger registration. | Calendar intent, mapped identity and wait occurrence each have independent semantics. |
| SPEC-012–013 · Large payloads and evidence | Metadata becomes pressure-sensitive and bottlenecks need measurement. | Streaming integrity and retention, comparable profiling, realistic loads, isolation and recovery budgets. | Keep large payloads outside metadata. Apply optimizations with equivalent safety. |
| SPEC-014 · Optional | A concrete unmet workload requires more delivery or read capacity. | Compare measured PostgreSQL baseline with queue, stream or cache candidates. | Optional and conditional on an approved ADR. Retain authoritative PostgreSQL recovery. |

## Rationale for the retained sequence

The 14 identifiers are stable. The detailed backlog clarifies that SPEC-002
requires the Java build technically, with SPEC-001 prior in learning order.
SPEC-009 builds on database-level coordination from SPEC-007. It does not
need remote workers to construct historical run identities. SPEC-010 uses
SPEC-008's distributed execution and SPEC-009's historical version identity.
Trigger and artifact examples cross paths without a hard artifact dependency for
SPEC-011. SPEC-013 consolidates observability rather than introducing it from
scratch. SPEC-014 remains a decision exercise, with adoption a separate decision.

When activating a future feature, compare its assumptions to the actual APIs,
stored data, measured constraints and review findings from its prerequisites.
Amend the roadmap first when scope changes, then update dependent specs and
transition evidence. [GitHub Spec Kit spec of specs](https://github.com/github/spec-kit/blob/v1.4.7/docs/how-to/spec-of-specs.md).

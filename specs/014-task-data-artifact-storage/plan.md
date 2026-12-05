# Implementation Plan — Task Data Passing and Artifact Storage

**Feature** `SPEC-014` · **Date** 2026-12-03 · **Spec** [spec.md](spec.md)

## Summary

Start with small typed task outputs and wiring validation (T001–T002), then bounded metadata and streaming transfer. Keep physical availability and authority to publish distinct, then prove recovery and cleanup while reading through immutable references.

## Technical Context

| Area | Constraint |
| --- | --- |
| Language | Java 25 where code is in scope. The domain and core remain framework-independent. |
| System boundary | The domain/core owns an opaque reference and lifecycle meaning. A storage adapter owns bytes. Only the control plane can bind an artifact to a valid run-scoped output. |
| Prerequisites | [SPEC-011](../011-remote-workers-leases-fencing/spec.md) |
| Storage and authority | PostgreSQL owns authoritative logical references, attempt authorization, and lifecycle observations. The supported filesystem owns byte existence. Reference success is conditional on both declared boundaries. |
| Testing | Use independent content digests, deterministic process interruptions, a large synthetic stream, and measured memory/disk/resource budgets. Exercise one supported cross-worker storage topology and one incompatible topology. |
| Workload and limits | A 3 GiB synthetic transaction stream, two worker JVMs sharing a supported filesystem, an interruptible transform, compressed input expansion and a small downstream summary. |
| Project stage | Manual implementation increment |

## Constitution Check

| Principles | Planning gate and review evidence |
| --- | --- |
| I, X, XII | The maintainer authors implementation and tests and approves completion. Artifacts specify behavior and open design questions. |
| II, III, VII | Demonstrate race outcomes, limits, failure and recovery before optimizing. Trace FR, NFR, INV, SC, and FS identifiers into tasks. |
| IV, VI, XI | Keep current boundaries and introduce infrastructure only after an approved scope and evidence justify it. |
| V, VIII, IX | Demonstrate non-success for partial data and identity conflicts before normal downstream consumption. Record explicit storage assumptions and cleanup crash behavior. |

## Project Structure

### Documentation

[Research](research.md) · [Conceptual data model](data-model.md) · [Behavioral contracts](contracts/behavior.md) · [Failure scenarios](failure-scenarios.md) · [Quickstart](quickstart.md) · [Tasks](tasks.md) · [Requirements checklist](checklists/requirements.md).

### Source Code

Use existing core/worker and persistence boundaries selected by SPEC-011. Keep file-specific behavior in the reviewed storage adapter boundary. Revalidate existing package and adapter boundaries after prerequisite implementations. The maintainer chooses exact classes, APIs, persistence representation, and filenames.

## Phase 0 — Outline and Research

Airflow XCom is intended for small cross-task values and documents an object-storage option. Claim Check suggests storing larger data separately. FlowEngine proposes a file-backed baseline with explicit authority and consistency evidence. See [research.md](research.md).

## Phase 1 — Design and Contracts

1. Describe the format, identity, size and authorization contract of an Artifact Reference and how the actual worker topology resolves it.
2. Compare byte-streaming and channel approaches under declared budgets, including compressed input, integrity and interruption.
3. Define the allowed publication, read and failure outcomes across the separate filesystem and authoritative metadata boundary.
4. Validate safe cleanup, mixed reader/producer failures, and multi-gigabyte transformation evidence.

Review [failures](failure-scenarios.md) and [requirements quality](checklists/requirements.md) before starting the [manual backlog](tasks.md).

## Activation and compatibility

Check predecessor task output and authority contracts. Preserve honors of prior references and schema compatibility across version rollouts. Establish filesystem provider behavior and process placement before promising restoration of published bytes.

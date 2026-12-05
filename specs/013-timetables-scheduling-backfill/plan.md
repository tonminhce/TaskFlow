# Implementation Plan — Timetables, Scheduling, and Backfill

**Feature** `SPEC-013` · **Date** 2026-12-03 · **Spec** [spec.md](spec.md)

## Summary

Begin with timeless, deterministic candidate enumeration against a controlled clock. Then give ordinary discovery durable uniqueness, add bounded historical intent, and validate policy changes on two schedulers.

## Technical Context

| Area | Constraint |
| --- | --- |
| Language | Java 25 where code is in scope. The domain and core remain framework-independent. |
| System boundary | Timetable evaluation is pure Java. Operator requests and durable scheduling stay with the existing scheduling/persistence boundary from SPEC-009. |
| Prerequisites | [SPEC-009](../009-multi-scheduler-coordination/spec.md) |
| Storage and authority | PostgreSQL remains the authoritative record of timed occurrences, Workflow Run version pins, accepted historical requests, and shared capacity decisions. |
| Testing | Validate time rules without sleeps, then exercise actual database commit boundaries, concurrent schedulers, and bounded history processing with disposable data. |
| Workload and limits | Daily financial reporting over 365 historical intervals, America/New_York DST fixtures, a fixed-duration UTC feed, and two schedulers with concurrent live and history submissions. |
| Project stage | Manual implementation increment |

## Constitution Check

| Principles | Planning gate and review evidence |
| --- | --- |
| I, X, XII | The maintainer authors implementation and tests and approves completion. Artifacts specify behavior and open design questions. |
| II, III, VII | Demonstrate race outcomes, limits, failure and recovery before optimizing. Trace FR, NFR, INV, SC, and FS identifiers into tasks. |
| IV, VI, XI | Keep current boundaries and introduce infrastructure only after an approved scope and evidence justify it. |
| V, VIII, IX | Resolve effective dating and cross-scheduler uniqueness before enabling automatic catch-up. Record compatibility behavior for existing Workflow Runs and reprocessing policies. |

## Project Structure

### Documentation

[Research](research.md) · [Conceptual data model](data-model.md) · [Behavioral contracts](contracts/behavior.md) · [Failure scenarios](failure-scenarios.md) · [Quickstart](quickstart.md) · [Tasks](tasks.md) · [Requirements checklist](checklists/requirements.md).

### Source Code

Work in the existing FlowEngine domain/core paths and the scheduler/persistence boundary selected by SPEC-009. Revalidate existing package and adapter boundaries after prerequisite implementations. The maintainer chooses exact classes, APIs, persistence representation, and filenames.

## Phase 0 — Outline and Research

Airflow timetables distinguish run timing and processed intervals, and its backfill exposes reprocessing and backfill concurrency controls. FlowEngine’s scope and policy choices below are independent proposals. See [research.md](research.md).

## Phase 1 — Design and Contracts

1. Specify the interval and cutover contract and validate fixed, calendar, and later restricted cron cases against controlled time.
2. Record the durable reconciliation boundary where a due candidate becomes an ordinary run with a pinned definition.
3. Preserve backfill request identity and policy through preview, bounded discovery, replay, restart, and admission decisions.
4. Run the live/history and cutover failure matrix, report boundedness evidence and identify further scheduling policy ideas.

Review [failures](failure-scenarios.md) and [requirements quality](checklists/requirements.md) before starting the [manual backlog](tasks.md).

## Activation and compatibility

Compare the final version model and run uniqueness behavior from SPEC-008 and SPEC-009. Validate that existing runs retain their identity and definition pin after new schedule revisions. Record supported IANA zone and TZDB assumptions and make time-zone data changes an explicit compatibility consideration.

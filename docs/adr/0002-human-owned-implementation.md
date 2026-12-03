# ADR 0002 — Human-owned implementation and tests

**Status** Accepted · **Date** 2026-12-03

## Context

The maintainer is building FlowEngine to practice design, debugging, and verification.

## Problem

Turning a specification into working code and useful tests is itself the learning exercise.

## Constraints

The constitution and agent policy govern code, tests, hints, and review. The
maintainer approves application skeletons and task completion explicitly.

## Considered alternatives

Full generation would speed delivery. Generating test suites alone would still
make important correctness and coverage decisions for the maintainer.

## Decision

The maintainer authors application design, implementation, and meaningful tests.
AI contributes research, build scaffolding, specification, mentorship, and
read-only application review.

## Rationale

The person writing the code and tests encounters the API trade-offs and failure
cases directly and can explain the final behavior.

## Consequences

The specification names the evidence required and the maintainer controls when
each task proceeds. Reviews cite defects, risks, and scenarios.

## Validation methodology

Check that bootstrap changes are limited to scaffolding and documentation.
Confirm task work starts unchecked and review diffs against the active task.

## Revisit conditions

The maintainer may explicitly waive the restriction for a particular complete
solution or propose an amendment through the constitution.

# Implementation Plan — PostgreSQL Workflow Runtime

**Feature** SPEC-008 · **Spec** [spec.md](spec.md) · **Date** 2026-12-03

## Summary

Reproduce isolation anomalies and MVCC behavior first, then preserve local lifecycle behavior while adding durable history, a versioned definition format, migrations and restart recovery via PostgreSQL. Compare with the SPEC-007 journal (revised 2026-12-05).

## Technical Context

Java 25, PostgreSQL 18 documentation as the research baseline, JDBC adapter and one JVM. Select and pin exact database and driver versions at activation. Use synthetic reconciliation metadata. Initial experiments use bounded histories, with larger and skewed datasets for query evidence.

## Constitution Check

Domain and core stay pure Java. The maintainer designs APIs, migrations, schema, SQL, isolation and verification. Document authority, compatibility, resource ownership and recovery before benchmarking. Review evidence before adding infrastructure.

## Project Structure

Place persistence and transaction ownership in an approved infrastructure adapter. Keep transition meaning in the existing core/domain. [Conceptual model](data-model.md) · [Failure scenarios](failure-scenarios.md) · [Research](research.md).

## Phase 0 — Research

Read the actual lifecycle and executor contracts from SPEC-005 and SPEC-006 and the SPEC-007 comparison note. Reproduce database anomalies in a throwaway database to distinguish constraints, isolation and application behavior.

## Phase 1 — Design and validation

Review stable identifiers, commit evidence, unknown results and recovery, followed by bounded history and pool measurements. Rerun existing local verification and record any migration consequences.

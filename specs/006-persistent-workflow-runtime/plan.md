# Implementation Plan — Persistent Workflow Runtime

**Feature** SPEC-006 · **Spec** [spec.md](spec.md) · **Date** 2026-12-03

## Summary

Preserve local lifecycle behavior while adding durable history and restart via PostgreSQL. Validate identity and transitions before altering the access path.

## Technical Context

Java 25, PostgreSQL 18 documentation as the research baseline, JDBC adapter and one JVM. Select and pin exact database and driver versions at activation. Use synthetic reconciliation metadata. Initial experiments use bounded histories, with larger and skewed datasets for query evidence.

## Constitution Check

Domain and core stay pure Java. The maintainer designs APIs, migrations, schema, SQL, isolation and verification. Document authority, compatibility, resource ownership and recovery before benchmarking. Review evidence before adding infrastructure.

## Project Structure

Place persistence and transaction ownership in an approved infrastructure adapter. Keep transition meaning in the existing core/domain. [Conceptual model](data-model.md) · [Failure scenarios](failure-scenarios.md) · [Research](research.md).

## Phase 0 — Research

Read the actual lifecycle and executor contracts from SPEC-004–005. Reproduce database anomalies in a throwaway database to distinguish constraints, isolation and application behavior.

## Phase 1 — Design and validation

Review stable identifiers, commit evidence, unknown results and recovery, followed by bounded history and pool measurements. Rerun existing local verification and record any migration consequences.

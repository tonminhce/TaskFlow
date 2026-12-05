# Failure Scenarios — Optional: Partitioning, Streaming and Caching Evaluation

Scenarios describe proposed behavior and evidence. Use controlled interleavings, record what is observable on each side of the failure, and verify recovery independently. For project-wide assumptions, see the [failure model](../../docs/architecture/FAILURE_MODEL.md).

## FS-001 — Database transition commits and broker acknowledgement is lost

| Stage | Scenario |
| --- | --- |
| Initial state | A durable lifecycle event is under evaluation for an audit consumer. |
| Failure point | The publisher is interrupted between state commit, send, and confirmation. |
| Observable outcome | Authoritative transition remains the source of truth. The decision model exposes duplicate, missing and retry possibilities. |
| Invariant | INV-001, INV-002, INV-004 |
| Recovery condition | A justified relay reports replay and dedupe requirements in its supported scope. |
| Validation | Draw timelines around DB rollback/commit and send/ack; distinguish Kafka-scope and external effects. |

## FS-002 — Consumer reassignment and a poison event

| Stage | Scenario |
| --- | --- |
| Initial state | The hypothetical stream has lagging subscribers and partition ordering requirements. |
| Failure point | A partition is reassigned during processing, or a consumer reaches an event it cannot process. |
| Observable outcome | The evaluator records ordering scope, duplicate/effect risks, backpressure and disposition policy. |
| Invariant | INV-001, INV-002, INV-004 |
| Recovery condition | Another consumer, retry, quarantine or replay behaves according to the proposed owner and retention assumptions. |
| Validation | Compare offset and side-effect timelines before and after reassignment and invalid input. |

## FS-003 — Cache loses a projection during peak reads

| Stage | Scenario |
| --- | --- |
| Initial state | A candidate dashboard cache answers repeated reads and resources are near saturation. |
| Failure point | Entries expire or evict together while invalidation is delayed, or cache becomes unreachable. |
| Observable outcome | Stale or unavailable view is explicit. Primary fallback follows stated limits and cannot change authoritative scheduling. |
| Invariant | INV-001, INV-002, INV-004 |
| Recovery condition | Rebuild or refresh from authorized state, with safe operator fallback or load shedding. |
| Validation | Trace primary demand and freshness after synchronized expiry, stale invalidation, or restart. |

## FS-004 — No equivalent comparative evidence

| Stage | Scenario |
| --- | --- |
| Initial state | One candidate is favored from a quick benchmark or received advice. |
| Failure point | Its workload, correctness, or failure costs differ from the baseline conditions. |
| Observable outcome | The recommendation separates measured facts from risks and remains retain/defer if the gate is unmet. |
| Invariant | INV-001, INV-003 |
| Recovery condition | A new experiment or concrete written functional requirement can reopen evaluation. |
| Validation | Require same load and indicators in a tabletop review of proposed evidence and stated uncertainty. |

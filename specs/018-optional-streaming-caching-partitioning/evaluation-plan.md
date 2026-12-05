# Optional Evaluation Plan

| Option | When worth considering | Evidence to collect | Recovery and cost questions |
| --- | --- | --- | --- |
| PostgreSQL baseline | Always the comparator | Baseline outcomes under the same workload, observed query/lock pressure or semantics gap | Can schema, query, admission or read-flow changes solve the issue without a new service? |
| Independent audit feed candidate | Named readers need reproducible replay or isolation | Volume, lag, ordering scope, retention time, and duplicate effect risks | How is the gap after commit reconciled? Who operates topics, partitions and schema compatibility? |
| Dashboard cache candidate | Measured read pressure or explicit latency requirement | Hit-rate model, measured read load, allowed staleness and fallback bounds | What happens during miss storms, complete eviction, or authorization changes? |

A retain or defer decision covers the evaluation. A proposal identifies the problem, baseline evidence, alternatives, expected benefits, failure model, consistency, privacy, operational costs and validation. No proposal approves adoption by itself. Use the repository convention in [ADR 0006](../../docs/adr/0006-defer-redis-and-kafka.md).

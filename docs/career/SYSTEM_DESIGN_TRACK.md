# System design interview track

A system design interview asks you to design a large system in about 45
minutes, out loud, on a whiteboard. It tests requirements gathering, estimation,
trade-off reasoning and communication more than any single right answer.
FlowEngine teaches the substance. This track teaches the format.

## The 45-minute structure

| Minutes | Step | What to produce |
| --- | --- | --- |
| 0–5 | Clarify requirements | Functional requirements, non-functional requirements (latency, availability, consistency, scale), and what is out of scope |
| 5–10 | Estimate | Requests per second, storage per day, bandwidth, number of machines, all as rough numbers |
| 10–15 | API and data model | Main endpoints or messages, main entities and keys |
| 15–30 | High-level design | Boxes and arrows: clients, services, data stores, queues, caches |
| 30–40 | Deep dive | One or two hard parts chosen with the interviewer: consistency, failure, hot spots |
| 40–45 | Wrap up | Bottlenecks, failure modes, what you would do next |

## Estimation toolkit

- **Time:** 1 day ≈ 86,400 s ≈ 10⁵ s. 1 million requests/day ≈ 12 per second average; assume peaks of 2–10× average.
- **Sizes:** 1 KB × 1 million = 1 GB. 1 KB × 1 billion = 1 TB.
- **Latency orders of magnitude:** memory reference ~100 ns, SSD random read ~100 µs, same-datacenter round trip ~0.5 ms, disk seek ~10 ms, cross-continent round trip ~100 ms. See Jeff Dean's "Latency numbers every programmer should know".
- **Your own numbers:** use what you measured. For example PostgreSQL commits per second with and without group commit (SPEC-007 T004, SPEC-008), scheduler pass throughput (SPEC-009 T007), and container startup (SPEC-019 T004). Measured numbers you can defend are stronger than memorized ones.

## Practice prompts, unlocked by FlowEngine features

| Prompt | Unlocks after | FlowEngine material to draw on |
| --- | --- | --- |
| Design a rate limiter | SPEC-012 | Retry budgets, token bucket, distributed counters |
| Design a distributed job scheduler (cron at scale) | SPEC-009, SPEC-013 | Claims, leases, misfire and catch-up policies, starvation |
| Design a payment system | SPEC-012 | Idempotency keys, ledger, outbox, reconciliation |
| Design a notification or webhook system | SPEC-012 | Outbox, at-least-once delivery, idempotent consumers, retries |
| Design a file upload and processing service | SPEC-014 | Claim check, streaming, checksums, atomic publication |
| Design a metrics and monitoring system | SPEC-017 | Cardinality, histograms, retention, partitioning |
| Design a workflow orchestrator like Airflow | Capstone, after SPEC-016 | The whole project |
| Design a key-value store | SPEC-007, SPEC-018 | WAL, compaction, partitioning, replication trade-offs |
| Design a URL shortener, chat system, news feed | Any time (generic) | DDIA chapters 5–6 and 11 |

## How to run a mock

1. Pick a prompt whose "unlocks after" feature you have completed.
2. Set a 45-minute timer. Talk aloud and draw on paper or a whiteboard tool. Record yourself if no partner is available.
3. Afterwards, score yourself with the rubric below and compare with a reference design (for example from Alex Xu's books).
4. Ask the mentor to play interviewer: it will ask clarifying questions, push on one deep dive, and give feedback. It will not hand you a design.

## Self-assessment rubric

| Dimension | Strong signal |
| --- | --- |
| Requirements | Asked about scale, consistency and failure before drawing |
| Estimation | Numbers drove at least one design choice |
| Design | Each component has a stated reason to exist (the same rule as Constitution XI) |
| Trade-offs | Named at least two alternatives and when each wins |
| Failure | Explained what happens when a node, network or dependency fails |
| Communication | Checked in with the interviewer and kept to time |

## Reading

Alex Xu, *System Design Interview* volumes 1 and 2; Martin Kleppmann,
*Designing Data-Intensive Applications* (already the backbone of this
curriculum); [The System Design Primer](https://github.com/donnemartin/system-design-primer).

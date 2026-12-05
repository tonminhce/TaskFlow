# Research — PostgreSQL Workflow Runtime

## Isolation and relational constraints

In PostgreSQL, Read Committed can present a different snapshot to a later statement. Serializable protects against serialization anomalies by allowing aborts. Whole-transaction replay requires a safe retry boundary. Reproduce lost client updates, non-repeatable reads and write skew to distinguish database guarantees from faulty read–modify–write. Compare database keys, checks and uniqueness with application validation, optimistic checks and pessimistic locks. [Isolation](https://www.postgresql.org/docs/18/transaction-iso.html) · [Constraints](https://www.postgresql.org/docs/18/ddl-constraints.html) · [Locks](https://www.postgresql.org/docs/18/explicit-locking.html).

## Durable versus observed effects

A client losing contact observes an uncertain result. Compare a durable indication of work with recovery by deriving work from committed lifecycle facts. Evaluate replay and failure windows using declared WAL and storage assumptions, and compare commit evidence with caller observations. [WAL reliability](https://www.postgresql.org/docs/18/wal-reliability.html) · [JDBC Connection](https://docs.oracle.com/en/java/javase/25/docs/api/java.sql/java/sql/Connection.html).

## Representative database workload

Vary run age, graph width, active rows and outcome skew. Compare offset and keyset continuation, composite/partial indexes and batch sizes using actual versus estimated rows, buffer activity, duration, connection waits and write costs. Use isolated data when `EXPLAIN ANALYZE` would execute a mutating statement. Read *Designing Data-Intensive Applications* on storage engines and transactions and *Database Internals* on B-trees and recovery. Explain which observables distinguish an index benefit from cache warmth. [Using EXPLAIN](https://www.postgresql.org/docs/18/using-explain.html) · [Indexes](https://www.postgresql.org/docs/18/indexes.html) · [Monitoring](https://www.postgresql.org/docs/18/monitoring-stats.html).

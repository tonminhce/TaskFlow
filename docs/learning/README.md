# Learning references

See the [TaskFlow development toolkit](DEVELOPMENT_TOOLKIT.md) for the local
compiler, debugger, editor setup, and task-gated infrastructure map. The
[Java performance toolkit](JAVA_PERFORMANCE_TOOLKIT.md) covers profiling and
benchmark methodology.

Every task follows the [engineering loop](ENGINEERING_LOOP.md): reproduce,
understand, design, build, prove, evaluate.

Read the prerequisites for the active task first. Use primary documentation to
check guarantees, then record assumptions and competing designs in your own words.
The [roadmap](../ROADMAP.md) links reading for each feature.
The [learning matrix](../LEARNING_MATRIX.md) maps topics to exercises and
questions to bring to review.
The [concurrency learning guide](../../specs/006-execution-isolation-supervision/learning-guide.md)
maps SPEC-001 observations to the later JDK comparison exercises.

| Study area | Starting material |
| --- | --- |
| Java language and API design | *Effective Java* on object creation, generics, exceptions, and immutability. [Java 25 API](https://docs.oracle.com/en/java/javase/25/docs/api/index.html) and [OpenJDK JEP index](https://openjdk.org/jeps/0). |
| Concurrency | *Java Concurrency in Practice* on sharing, composition, task execution, cancellation, liveness, and testing. [JLS §17](https://docs.oracle.com/javase/specs/jls/se25/html/jls-17.html). |
| Architecture | *Design Patterns* as a reference after identifying a concrete design problem. [Airflow architecture and source](https://github.com/apache/airflow). |
| Database engineering | *Database Internals* on B-trees, storage engines, and replication. [PostgreSQL concurrency control](https://www.postgresql.org/docs/current/mvcc.html). |
| Distributed systems | *Designing Data-Intensive Applications* on transactions, replication, and distributed failure. *Release It!* on stability and failure modes. |
| Runtime behavior | *Java Performance* (Scott Oaks) on GC, allocation, tuning, and measurement. [Java Flight Recorder](https://docs.oracle.com/en/java/javase/25/docs/api/jdk.jfr/module-summary.html). Aleksey Shipilёv's [JVM Anatomy Quarks](https://shipilev.net/jvm/anatomy-quarks/). Exercised in SPEC-003. |
| Spring | Spring Framework and Boot reference documentation. Exercised in SPEC-010 after building a mini container. |
| Microservices | Chris Richardson's [pattern catalog](https://microservices.io/patterns/), *Release It!*. Exercised in SPEC-012. |
| Other systems | [Research on Temporal, Quartz, db-scheduler and others](../research/OTHER_SYSTEMS.md). |

Useful review evidence includes the invariant you chose, one failure you can
reproduce, and a note about the evidence that would change your design decision.

# Architecture decision records

| ADR | Decision |
| --- | --- |
| [0001](0001-java-25.md) | Java 25 and a pinned Maven build |
| [0002](0002-human-owned-implementation.md) | Human-owned implementation and tests |
| [0003](0003-modular-monolith-first.md) | Modular monolith before separate services |
| [0004](0004-framework-independent-core.md) | Framework-independent domain and core |
| [0005](0005-postgresql-first.md) | PostgreSQL-first persistence and coordination |
| [0006](0006-defer-redis-and-kafka.md) | Evidence before introducing Redis or Kafka |
| [0007](0007-durability-laboratory-before-postgresql.md) | Proposed: durability laboratory (journal) before PostgreSQL, never the authority |
| [0008](0008-process-isolated-task-execution.md) | Proposed: process-isolated task execution under a supervisor |
| [0009](0009-service-decomposition-and-spring-boot-adapters.md) | Proposed: incremental service decomposition, Spring Boot only in adapters |
| [0010](0010-cross-cutting-tracks.md) | Proposed: delivery and security tracks activated with anchor features |
| [0010](0010-cross-cutting-tracks.md) | Proposed: delivery and security tracks activated with anchor features |

Use the [ADR template](template.md) for material decisions. Record the evidence
available at the time and the condition that would justify a change. Keep
superseded ADRs and link them to their replacements.

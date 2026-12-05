# Research — Remote Workers, Leases and Fencing

## Owner uncertainty and effect boundaries

The Chubby paper's sequencer example illustrates why the resource receiving an operation must validate the evidence. Use this as an analogy for metadata fencing, with PostgreSQL as FlowEngine's authority. Compare durable pull with push and a worker receipt. Check what would have to be retried or reconciled after a send, after reception, or after an effect with a lost reply. Use the author account of replay-safe APIs to compare caller-supplied identity, exact replay and divergent intent. [Chubby paper](https://research.google/pubs/the-chubby-lock-service-for-loosely-coupled-distributed-systems/) · [Making retries safe with idempotent APIs](https://aws.amazon.com/builders-library/making-retries-safe-with-idempotent-APIs/) · [Airflow source research](../../docs/research/AIRFLOW_ARCHITECTURE.md).

For time authority, compare PostgreSQL transaction start, statement start and current time semantics. Specify freshness of the lease decision and effects of clock movement. Compare timeout as a waiting budget with expiry as protocol authority. Safety depends on validating ownership in the database and can survive a pause even when a time disturbance delays recovery. [PostgreSQL time functions](https://www.postgresql.org/docs/18/functions-datetime.html).

## Moved to SPEC-010

Spring Boot composition and transaction research moved to [SPEC-010 research](../010-spring-boot-control-plane/research.md) on 2026-12-05.

## Leases, fencing and history checking

See the [other systems research](../../docs/research/OTHER_SYSTEMS.md#fencing-tokens-chubby-and-kleppmann) on Chubby sequencers, Kleppmann's fencing tokens and Jepsen histories. Airflow 3's Execution API validates the current try and heartbeat host/PID but does not fence external resources.


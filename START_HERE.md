# Start here — FlowEngine

Open [SPEC-001 T001](specs/001-java-concurrency-primitives/tasks.md#t001--establish-the-bounded-fifo-contract)
to begin. Your first exercise is designing and implementing the uncontended
bounded FIFO contract, then testing capacity, FIFO order, duplicates and invalid
input. Define the API and storage yourself. Its blocking and interruption
behavior are separate tasks.

Use the empty [queue class](flow-concurrency/src/main/java/io/flowengine/concurrency/BoundedFifoQueue.java)
and [test class](flow-concurrency/src/test/java/io/flowengine/concurrency/BoundedFifoQueueTest.java)
as starting files for T001.

## Get oriented

1. Read the [constitution](.specify/memory/constitution.md) and [review protocol](docs/reviews/README.md).
   You own the design, application code, tests, measurements and task completion.
2. Verify JDK 25 and the wrapper with the [build instructions](README.md#build-with-java-25).
   On this checkout the active feature is SPEC-001.
3. Use the [master specification](docs/MASTER_SPEC.md) for workloads and vocabulary,
   the [architecture context](docs/architecture/ENGINEERING_CONTEXT.md) and
   [Airflow source trace](docs/research/AIRFLOW_ARCHITECTURE.md) for motivation,
   and the [invariants](docs/architecture/INVARIANTS.md) for what to prove.
4. Follow the [roadmap](docs/ROADMAP.md) and [dependencies](docs/SPEC_DEPENDENCIES.md).
   The [task index](docs/MASTER_TASK_INDEX.md) links every manual task, and the
   [learning matrix](docs/LEARNING_MATRIX.md) points to reading questions.
   Before activating a later feature, recheck it against the implementation and
   evidence from its prerequisites.
5. For setup after cloning and Codex prompts, see the [Vietnamese Spec Kit guide](docs/SPEC_KIT_GUIDE.md).
   The [local database guide](docs/LOCAL_DATABASE.md) is available for PostgreSQL exercises.

## Work through each task

Read the requirement and primary reference. Reproduce a failure in an isolated
exercise when the task calls for it. Write your invariant and candidate design in
your own words, implement and test manually, and bring the result plus test and
failure evidence to review. The [mentor prompts](docs/reviews/MENTOR_PROMPTS.md)
support conceptual help, task design reviews and read-only code reviews.

From the repository root, request the first implementation review with:

```powershell
codex "Review SPEC-001 T001 in my current Git changes. Follow AGENTS.md and the FlowEngine code review protocol."
```

For Codex chat, send the prompt inside the quotes. Use the [feature quickstart](specs/001-java-concurrency-primitives/quickstart.md)
for the existing build and task workflow.

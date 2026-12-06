# Start here — FlowEngine

You are in **SPEC-001**. T001 is complete and T002 (`put`/`take`) is under
review. The finishing items are in [SPEC-001 review notes](docs/reviews/SPEC-001-notes.md).
After T002, do the new lab [T011 — reproduce races and visibility failures](specs/001-java-concurrency-primitives/tasks.md#t011--lab-reproduce-races-and-visibility-failures)
before T003. The full order is in the [SPEC-001 task list](specs/001-java-concurrency-primitives/tasks.md#dependencies--execution-order).

The curriculum was restructured on 2026-12-05 into 18 features. Read the
[curriculum review](docs/CURRICULUM_REVIEW.md) once, and the
[engineering loop](docs/learning/ENGINEERING_LOOP.md) that every task now follows:
**reproduce → understand → design → build → prove → evaluate**.

Follow the [core path](docs/ROADMAP.md#core-path) first: 77 tasks across 12
features that end in a working distributed mini-Airflow. Treat the other
features as extensions chosen after that.

For role readiness, two cross-cutting tracks (delivery engineering and
security) run with their anchor features, and a [career track](docs/career/README.md)
covers algorithms, system design interviews and your story bank. Your first
track task is SPEC-019 T001 (a CI pipeline), any time after SPEC-001 T003.

## Get oriented

1. Read the [constitution](.specify/memory/constitution.md) and [review protocol](docs/reviews/README.md).
   You own the design, application code, tests, measurements and task completion.
2. Verify JDK 25 and the wrapper with the [build instructions](README.md#build-with-java-25).
   On this checkout the active feature is SPEC-001.
3. Use the [master specification](docs/MASTER_SPEC.md) for workloads and vocabulary,
   the [architecture context](docs/architecture/ENGINEERING_CONTEXT.md),
   [Airflow source trace](docs/research/AIRFLOW_ARCHITECTURE.md) and
   [other systems](docs/research/OTHER_SYSTEMS.md) for motivation,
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

# Tasks — Delivery Engineering (cross-cutting track)

**Feature** `SPEC-019`

**Input** [Requirements](spec.md), [plan](plan.md), [research](research.md),
[quickstart](quickstart.md). Activate each task together with its anchor
feature ([ADR 0010](../../docs/adr/0010-cross-cutting-tracks.md)). Each task follows
the [engineering loop](../../docs/learning/ENGINEERING_LOOP.md). You write the
pipeline, Dockerfiles and manifests. The mentor reviews them.

## Phase 1 — Continuous integration (US1)

### T001 — Build a CI pipeline

- [ ] T001 [US1] Run the build, tests and link check on every push.
  - **Anchor** SPEC-001, any time after T003.
  - **Dependencies** None.
  - **Reproduce** Commit a change that passes locally but fails on a clean
    checkout: a file you forgot to add, or code that needs a newer JDK than the
    shell's `java`. Watch it reach `main` unnoticed.
  - **Understand** Explain what CI guarantees (a clean, reproducible build per
    change) and what it does not. Explain dependency caching, why actions should
    be pinned to a version or commit, and branch protection.
  - **Design** Choose triggers, the JDK distribution, caching of the Maven
    repository, and which checks are required for merge.
  - **Build** A GitHub Actions workflow (FR-001, NFR-001, NFR-002).
  - **Prove** The reproduce-first commit fails in CI. A clean commit passes.
  - **Evaluate** Record pipeline duration with and without caching.
  - **Read** [GitHub Actions for Java with Maven](https://docs.github.com/en/actions/use-cases-and-examples/building-and-testing/building-and-testing-java-with-maven),
    [setup-java](https://github.com/actions/setup-java), Martin Fowler, [Continuous Integration](https://martinfowler.com/articles/continuousIntegration.html).
  - **Done when** The workflow is green on `main` and the broken commit is shown failing.

### T002 — Add quality gates

- [ ] T002 [US1] Enforce formatting and static analysis, and report coverage.
  - **Anchor** SPEC-002.
  - **Dependencies** T001.
  - **Reproduce** Write a small bug that compiles and passes a weak test, for
    example ignoring the return value of `Map.putIfAbsent` or comparing boxed
    `Integer`s with `==`. Confirm your tests miss it.
  - **Understand** Explain what formatters, linters and bug-pattern analyzers
    (Error Prone, SpotBugs) each catch. Explain why a coverage target encourages
    weak tests, while coverage as information finds untested branches.
  - **Design** Choose one formatter and one analyzer. Decide which findings fail the build.
  - **Build** Gates wired into Maven and CI (FR-002).
  - **Prove** The analyzer flags the reproduced bug. A formatting violation fails CI.
  - **Evaluate** Record false positives, and the build-time cost of each gate.
  - **Read** [Error Prone](https://errorprone.info/), [SpotBugs](https://spotbugs.github.io/), [JaCoCo](https://www.jacoco.org/jacoco/).
  - **Done when** Gates run in CI and their configuration is justified.

## Phase 2 — Code review (US2)

### T003 — Review other people's code and ship small pull requests

- [ ] T003 [US2] Practice code review on real changes, recurring from SPEC-004 onward.
  - **Anchor** SPEC-004, then once per feature until six reviews exist.
  - **Dependencies** None.
  - **Reproduce** Review your own code from two features ago without the task
    text. Note what was unclear, and the defects you missed at the time.
  - **Understand** Explain what good review looks for (correctness first, then
    design, tests, readability), how to phrase findings kindly and specifically,
    and why small pull requests get better reviews.
  - **Design** Choose merged pull requests in areas you have studied: the Airflow
    scheduler, db-scheduler claiming, or `java.util.concurrent` in OpenJDK.
  - **Build** Six written reviews using the [review protocol](../../docs/reviews/README.md),
    and your own work submitted as small pull requests with clear descriptions (FR-003).
  - **Prove** For each external review, compare your findings with the real reviewers' comments and the follow-up commits.
  - **Evaluate** Track which kinds of defects you find and which you miss.
  - **Read** [Google engineering practices: code review](https://google.github.io/eng-practices/review/).
  - **Done when** Six reviews and their comparisons are recorded.

## Phase 3 — Containers and deployment (US3)

### T004 — Build container images for the JVM services

- [ ] T004 [US3] Package `flow-server` as a small, non-root, memory-aware image.
  - **Anchor** SPEC-010.
  - **Dependencies** T001.
  - **Reproduce** (a) Build a naive single-stage image and record its size.
    (b) Run it with `--memory=512m` and `-Xmx1g`, load it, and observe the
    container killed with exit code 137.
  - **Understand** Explain container memory limits and cgroups, how the JVM
    detects them, heap versus non-heap memory (metaspace, thread stacks, direct
    buffers, code cache), and `-XX:MaxRAMPercentage`.
  - **Design** Choose the base image, multi-stage build, layering (Spring Boot
    layered jars or buildpacks), and whether `jlink` is worth it.
  - **Build** The image and its health check (FR-004).
  - **Prove** The image runs as non-root, survives the memory limit under load, and reports healthy.
  - **Evaluate** Compare image size and startup time for two approaches, and with the AOT cache (SPEC-006 T005).
  - **Read** [Spring Boot container images](https://docs.spring.io/spring-boot/reference/packaging/container-images/index.html),
    [jlink](https://docs.oracle.com/en/java/javase/25/docs/specs/man/jlink.html), [Docker multi-stage builds](https://docs.docker.com/build/building/multi-stage/).
  - **Done when** Image size, startup and memory evidence are reviewed.

### T005 — Run the whole system locally

- [ ] T005 [US3] Compose `flow-server`, workers, `ledger-service` and PostgreSQL.
  - **Anchor** SPEC-011, extended in SPEC-012.
  - **Dependencies** T004.
  - **Reproduce** Start everything at once without health checks and watch workers fail before the database or server is ready.
  - **Understand** Explain `depends_on` with health conditions, why services must still retry on startup, and readiness versus liveness.
  - **Design** Choose networks, volumes, configuration via environment variables, and scaling of workers.
  - **Build** The Compose environment (FR-005).
  - **Prove** A cold start succeeds, and restarting any one service recovers without manual steps.
  - **Evaluate** Record startup time and what still needs manual intervention.
  - **Read** [Compose startup order](https://docs.docker.com/compose/how-tos/startup-order/).
  - **Done when** The environment and restart evidence are reviewed.

### T006 — Deploy with rolling upgrades and zero-downtime migrations

- [ ] T006 [US3] Upgrade server and workers one version at a time while runs continue.
  - **Anchor** SPEC-012 or SPEC-013.
  - **Dependencies** T005, SPEC-008 T003 (migrations), SPEC-011 T002 (worker drain).
  - **Reproduce** Rename a column in one migration and deploy while version-N workers are still running. Watch them fail.
  - **Understand** Explain rolling, blue-green and canary deployments, and the
    expand/contract pattern (add new, dual-write or backfill, switch readers,
    remove old) for schemas and APIs that must serve two versions at once.
  - **Design** Choose a target: a local Kubernetes cluster (kind) or a single VM.
    Define readiness, drain on shutdown, and the migration step's position in the rollout.
  - **Build** Manifests or scripts and an expand/contract migration (FR-006).
  - **Prove** A rolling upgrade under load with zero failed runs, and a worker drained mid-task.
  - **Evaluate** Record rollout duration and failure modes you could not avoid.
  - **Read** [Kubernetes deployments](https://kubernetes.io/docs/concepts/workloads/controllers/deployment/),
    Martin Fowler, [Parallel Change](https://martinfowler.com/bliki/ParallelChange.html), [kind](https://kind.sigs.k8s.io/).
  - **Done when** The rollout evidence is reviewed.

## Phase 4 — Delivery (US4)

### T007 — Release, deliver and roll back

- [ ] T007 [US4] Build versioned images from tags and measure rollback.
  - **Anchor** SPEC-017.
  - **Dependencies** T006.
  - **Reproduce** Release a version with a deliberate regression detected by a SPEC-017 SLO alert.
  - **Understand** Explain semantic versioning, immutable image tags, image provenance and SBOMs, and why rollback is harder after a contract migration step.
  - **Design** Define the release workflow and rollback procedure.
  - **Build** The release pipeline (FR-007).
  - **Prove** The regression is rolled back, with time measured from alert to recovery.
  - **Evaluate** List what would make rollback impossible, and how expand/contract prevents it.
  - **Read** [Semantic Versioning](https://semver.org/), Google SRE book, [Release Engineering](https://sre.google/sre-book/release-engineering/).
  - **Done when** The release and rollback evidence are reviewed.

## Traceability

| Success criterion | Tasks |
| --- | --- |
| SC-001 | T001, T002 |
| SC-002 | T003 |
| SC-003 | T004, T005, T006 |
| SC-004 | T007 |

NFR-001 applies to T001, T004 and T007. NFR-002 is evidenced in T001 and T002.

## Dependencies & Execution Order

```text
T001 → T002
T001 → T004 → T005 → T006 → T007
T003 (recurring, independent)
```

# Feature Specification — Delivery Engineering (cross-cutting track)

**Feature** `SPEC-019` · `019-delivery-engineering`

**Prepared** 2026-12-05

**Status** Prepared. A **track**: each task is activated together with its anchor feature, not as a standalone feature ([ADR 0010](../../docs/adr/0010-cross-cutting-tracks.md), Proposed).

**Input** [Roadmap: parallel tracks](../../docs/ROADMAP.md#parallel-tracks). Added on request to cover shipping practices for a software engineer role.

## Problem and learning objectives

Working software that only runs on your laptop is not shipped software. Teams
expect every change to pass an automated pipeline, to be reviewed, to run in a
container with sensible resource limits, and to be deployed without downtime
while old and new versions coexist. FlowEngine reaches each of these problems
naturally: a broken build that "works on my machine", a JVM killed inside a
container, a schema migration that breaks workers mid-rollout.

Learn continuous integration, quality gates, code review (giving and
receiving), container images for the JVM, multi-service local environments,
deployment strategies with zero-downtime schema changes, and continuous
delivery with rollback.

## Reproduce first

1. Push a change that compiles in your IDE but fails on a clean checkout, for example because the shell's `java` is JDK 17.
2. Run `flow-server` in a container with a 512 MB memory limit and a large heap setting, and watch the kernel kill it (exit 137).
3. Rename a column in one migration while old workers are still running, and watch them fail mid-rollout.

## Scope and anchors

| Task | Anchor feature (activate with) | Topic |
| --- | --- | --- |
| T001 | SPEC-001 (any time after T003) | CI pipeline |
| T002 | SPEC-002 | Quality gates: formatting, static analysis, coverage as information |
| T003 | SPEC-004 onward (recurring) | Code review of other people's code, and PR hygiene |
| T004 | SPEC-010 | JVM container images |
| T005 | SPEC-011 / SPEC-012 | Multi-service local environment |
| T006 | SPEC-012 / SPEC-013 | Deployment with rolling updates and expand/contract migrations |
| T007 | SPEC-017 | Continuous delivery, releases and rollback |

### Non-goals

Paid cloud infrastructure as a requirement (a local Kubernetes cluster such as
kind is sufficient; a cloud free tier is optional), multi-region deployment,
service meshes, and Infrastructure-as-Code beyond what one deployment needs.

## User Scenarios & Testing

### User Story 1 — Every change is verified automatically (P1)

A push to any branch runs the build, tests and documentation checks on a clean
machine, and a failing check blocks merging.

### User Story 2 — Code is reviewed like on a team (P2)

The maintainer reviews real changes in other codebases with the project's
review protocol, and opens small, well-described pull requests for their own work.

### User Story 3 — Services run in containers and deploy without downtime (P3)

`flow-server`, `flow-worker` and `ledger-service` run as containers with
resource limits, start in the right order, and can be upgraded one version at a
time while work continues.

### User Story 4 — Releases are reproducible and reversible (P4)

A tagged release produces versioned images, and a bad release can be rolled back within a measured time.

## Requirements

- **FR-001** A CI pipeline MUST run `./mvnw clean verify` on Java 25 and the Markdown link check on every push and pull request, and MUST report failures before merge.
- **FR-002** Quality gates MUST include formatting and at least one static analyzer whose findings are reviewed. Coverage MUST be reported, not used as a target.
- **FR-003** The maintainer MUST write at least six reviews of external changes (for example merged Airflow, db-scheduler or OpenJDK concurrency pull requests) using the [review protocol](../../docs/reviews/README.md), and compare them with the actual maintainers' review comments.
- **FR-004** Container images MUST be multi-stage builds that run as a non-root user, with JVM memory sized relative to the container limit and a documented image size and startup time.
- **FR-005** A local multi-service environment MUST start all services with health-based ordering and survive the restart of any single service.
- **FR-006** A deployment MUST perform a rolling upgrade of workers and the server while runs continue, using expand/contract schema migrations so that versions N and N+1 coexist.
- **FR-007** A release pipeline MUST build versioned images from a tag and document a rollback procedure with a measured rollback time.
- **NFR-001** Pin all tool and action versions. Never put secrets in pipeline files (see SPEC-020 T001).
- **NFR-002** Keep the pipeline fast enough to be used: record its duration and justify anything over ten minutes.

## Success Criteria

- **SC-001** A deliberately broken commit is caught by CI before merge.
- **SC-002** Six external reviews are written and compared with what the real reviewers said.
- **SC-003** A container survives its memory limit under load, and a rolling upgrade completes with zero failed runs.
- **SC-004** A bad release is rolled back within the documented time.

## Prior art

Airflow's repository runs an extensive GitHub Actions CI, publishes official
container images, and documents a Helm chart for Kubernetes. Its database
migrations use Alembic and an `airflow db migrate` step. Read its CI configuration and
upgrade notes when you design yours ([Airflow repository](https://github.com/apache/airflow)).

## Definition of Done

Each task is demonstrated with its reproduction and evidence when its anchor
feature is active, and the maintainer approves completion.

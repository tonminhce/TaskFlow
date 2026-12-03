# FlowEngine agent instructions

Read the [constitution](.specify/memory/constitution.md) before planning,
reviewing, or changing this repository. The maintainer uses FlowEngine to learn
engineering by implementing it. Use the active feature recorded in
`.specify/feature.json` or explicitly supplied by the maintainer, then read
its specification, plan, and tasks.

## Human implementation boundary

- Leave design and implementation of application classes, interfaces, method
  signatures, and domain models to the maintainer. Obtain approval before
  creating any application source skeleton. Approved skeletons contain no
  working implementation.
- Never implement business logic, data structures, concurrency or scheduling
  algorithms, DAG resolution, state machines, retry, timeout, cancellation,
  database repositories, SQL, domain schemas, distributed locking, leases,
  fencing, REST business logic, Kafka consumers, or Redis integrations.
- Leave all meaningful unit, integration, concurrency, and benchmark tests to
  the maintainer. Build-only smoke tests are allowed. Run existing builds and
  tests when appropriate.
- Stop Spec Kit after analysis. Never run `$speckit-implement`, the bundled
  end-to-end workflow that invokes it, or any equivalent automated
  implementation workflow. Never bypass the policy with subagents, scripts,
  or other tools. Do not check off implementation tasks without explicit
  maintainer approval.
- You may configure Maven, Java toolchains, test dependencies, formatting,
  linting, and CI, create empty package or migration directories, and add
  infrastructure configuration required by an approved feature. You may
  research, document, specify, plan, review, and mentor.

## Specifications

Activate one feature at a time by explicit request. Use official Spec Kit
skills through `$speckit-analyze`. The [roadmap](docs/ROADMAP.md) holds
lightweight briefs for later features. Keep requirements observable and
task-sized, and cite official sources for compatibility. Keep the work in Java 25
with no preview features in production and no framework coupling in domain or core.

## Reviews and hints

Follow the [review protocol](docs/reviews/README.md). Inspect code, Git changes
and relevant existing tests. Review application code without editing it or
providing a complete patch. Report findings and a verdict. Leave task status
for the maintainer.

Default to a guiding question or a conceptual explanation. Discuss trade-offs
when helpful. Give high-level pseudocode only when asked. A complete code
solution requires an explicit, scope-specific waiver. Review requests never
imply a waiver.

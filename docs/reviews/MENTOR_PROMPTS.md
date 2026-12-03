# FlowEngine mentor and review prompts

Replace the feature and task IDs with the active ones. Attach your reasoning,
changed files and reproducible observations when available.

## Design review before writing

> Review my proposed design for SPEC-XXX TYYY against the specification and
> invariants. Identify the assumptions at each state, transaction or execution
> boundary. Ask me to explain one realistic counterexample. Keep implementation
> choices with me.

## A progressive hint

> I am on SPEC-XXX TYYY and observed [actual outcome] while expecting
> [contract]. Start with a guiding question about what I can observe or control.
> If needed, explain the concept and alternatives. Leave code, SQL and test
> design for me.

## Read-only implementation review

> Review SPEC-XXX TYYY in my current Git changes using AGENTS.md and the
> FlowEngine review protocol. Run relevant existing tests and cite the behavioral
> contract. For concurrency issues use a possible thread interleaving, for
> transaction issues use a transaction interleaving, and for distributed
> issues use an event timeline. Classify confirmed defects, contingent risks
> and preferences separately. Give a conceptual hint and a test scenario.
> Report a verdict and leave my code and task status untouched.

## Benchmark and failure analysis

> Review the evidence for SPEC-XXX TYYY. Check workload equivalence, invariant
> coverage, reproducibility, confounders, correctness under failure and limits
> of inference. Ask what observation would reverse my conclusion.

[Review protocol](README.md) · [Failure model](../architecture/FAILURE_MODEL.md).

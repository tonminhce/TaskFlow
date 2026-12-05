# The engineering loop

Every FlowEngine task follows the same six steps. They are written into each
task as labelled bullets, so a task document doubles as a lab sheet.

| Step | What you do | Evidence to bring to review |
| --- | --- | --- |
| **Reproduce** | Provoke the failure or limitation that motivates the task. Use the naive design, a deliberately broken variant, or a controlled fault. | A failing test, a log, a thread dump, a query plan or a measurement that shows the problem happening. |
| **Understand** | Explain *why* it happens in terms of the mechanism: the JMM rule, the lock, the MVCC snapshot, the network timeline. | A short written explanation, ideally with an interleaving, transaction timeline or event timeline. |
| **Design** | Choose the invariant to protect and the smallest design that protects it. Name the rejected alternatives. | Invariant statement, design sketch, and the alternatives you rejected with reasons. |
| **Build** | Implement the observable behavior. You own every class, signature and line. | Your code. |
| **Prove** | Write tests that would fail on the broken variant from step 1. For concurrency, control the interleaving. For distribution, control the fault. | Tests, plus a note on what they cannot prove. |
| **Evaluate** | Measure or reason about the cost: latency, throughput, memory, operational complexity. Record when you would revisit the decision. | Numbers with environment and method, or a written trade-off. |

## Rules of thumb

- **The reproduction is not optional.** If you cannot make the problem happen,
  you do not yet understand it well enough to fix it. If you cannot reproduce it
  reliably, document the probability, the conditions and the limit of your evidence.
- **Keep the broken variant.** A test suite that never failed against a broken
  implementation has not been shown to detect anything. "Mutation" your own code
  by reverting the fix and confirm the tests fail. Record that in review notes.
- **Prefer explanation over volume.** One controlled interleaving with an
  explanation teaches more than a thousand random stress iterations.
- **Measure only after it is correct.** A benchmark of incorrect code measures nothing.
- **Write down the revisit condition.** Every trade-off has a point at which the
  other option becomes better. Name it.

## Where the mentor helps

Ask for a guiding question when stuck at **Understand** or **Design**. Ask for
a review after **Prove**. Ask for help interpreting numbers at **Evaluate**. The
mentor does not write the code or the tests ([AGENTS.md](../../AGENTS.md)).

## Prior art pattern

Most specifications include a **Prior art** section. Read it *after* your own
first design attempt. Compare your design with Airflow and the other systems in
[research](../research/), then decide what to keep. Copying a mature system's
design before feeling the problem defeats the purpose.

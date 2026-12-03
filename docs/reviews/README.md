# FlowEngine code review protocol

1. Confirm the specification and task ID. Read the constitution and the
   feature's spec, plan, and task acceptance criteria.
2. Inspect source and Git changes, including new files and both staged and
   unstaged changes. For a first commit, inspect the working tree directly.
3. Run the relevant existing tests when practical. Record the command and outcome.
4. Check correctness before style. Trace requirements, edge cases, failure
   scenarios, thread safety, transaction boundaries, and resource lifetimes
   where applicable. Check that each abstraction solves an active problem.
5. Report findings without editing application code, supplying complete
   implementations, or checking off tasks.

Use a thread interleaving for a concurrency finding, a transaction interleaving
for a consistency finding, and an event timeline for a distributed finding.
See [mentor prompts](MENTOR_PROMPTS.md) for repeatable review requests.

| Severity | Meaning |
| --- | --- |
| BLOCKER | A fundamental correctness or contract violation that prevents acceptance. |
| MAJOR | A substantive defect, missing requirement, or high-impact risk to address. |
| MINOR | A contained issue with limited impact. |
| SUGGESTION | An optional improvement or design preference. |

For each finding, give a file and line, severity, and whether it is a confirmed
defect, potential risk, or preference. Describe the issue, its impact, a concrete
scenario, a conceptual hint, and a test scenario the maintainer can write.
End with exactly one verdict from **APPROVED**, **APPROVED WITH MINOR COMMENTS**,
or **CHANGES REQUIRED**. Approval is a review result. The maintainer explicitly
approves task completion.

Request the first review from the repository root.

```powershell
codex "Review SPEC-001 T001 in my current Git changes. Follow AGENTS.md and the FlowEngine code review protocol."
```

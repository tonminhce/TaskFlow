# SPEC-001 quickstart

From the repository root in PowerShell, use the Java 25 build in
[README.md](../../README.md#build-with-java-25).

```powershell
.\mvnw.cmd --version
.\mvnw.cmd -pl flow-concurrency -am test
```

On a POSIX shell with `unzip` and a SHA-256 utility, use
`./mvnw -pl flow-concurrency -am test`. The bootstrap suite runs one test of the
build JVM. As you add behavior, add the corresponding tests described in
[tasks.md](tasks.md) and cap waits and test cleanup.

Start at **T001**. Design the queue API with the eventual blocking requirements
in view, then implement and test the uncontended contract for this task.
Bring your API decisions, queue invariant, and test evidence to review.

From the repository root, request the review in Codex CLI with this command.

```powershell
codex "Review SPEC-001 T001 in my current Git changes. Follow AGENTS.md and the FlowEngine code review protocol."
```

In an existing Codex chat, send the text inside the quotes. Before asking for
feature completion, run `.\mvnw.cmd clean verify` (or `./mvnw clean verify`).

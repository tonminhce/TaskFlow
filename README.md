# FlowEngine

FlowEngine is a human-implemented Java 25 project for learning how to build a
workflow orchestration engine. It starts with single-JVM concurrency primitives
and evolves toward durable DAG execution and distributed workers. Apache Airflow
is a reference for component responsibilities. [Airflow architecture](https://airflow.apache.org/docs/apache-airflow/stable/concepts/overview.html).

## Build with Java 25

Install a JDK 25 distribution and make `JAVA_HOME` point to it. The wrapper
downloads the pinned Maven 3.10.2 distribution and verifies its SHA-256 on the
first download. PowerShell uses the Windows wrapper. On a POSIX shell, install
`unzip` and either `sha256sum` or `shasum`.

```powershell
.\mvnw.cmd --version
.\mvnw.cmd clean verify
```

```sh
./mvnw --version
./mvnw clean verify
```

The Maven compiler targets release 25. Enforcer checks the Maven runtime's Java
major version and the toolchains plugin accepts the running JDK when it is Java
25. Check the Java line in the wrapper's version output if the shell's `java`
resolves to a different JDK. The one bootstrap smoke test confirms that JUnit runs
under Java 25. [Maven Wrapper](https://maven.apache.org/tools/wrapper/) ·
[Maven Toolchains](https://maven.apache.org/plugins/maven-toolchains-plugin/select-jdk-toolchain-mojo.html) ·
[JUnit build support](https://docs.junit.org/6.1.3/running-tests/build-support.html).

## Modules

| Module | Role |
| --- | --- |
| `flow-concurrency` | Standalone Java concurrency learning module and build smoke test |
| `flow-domain` | Future immutable workflow definitions and DAG rules |
| `flow-core` | Future local orchestration and execution policy |
| `flow-app` | Java main entry point and assembly module that depends on the three libraries |

Later features add `flow-bench`, `flow-journal`, `flow-persistence`, `flow-server`,
`flow-worker` and `ledger-service` when activated ([planned modules](docs/architecture/README.md#planned-modules-created-at-activation-of-the-named-feature)).

Production packages start under `io.flowengine`. Domain and core have no production
framework dependencies. Launch the current bootstrap using `io.flowengine.app.Main`.

## IntelliJ IDEA

Open the root `pom.xml` as a Maven project with JDK 25. The root POM imports
`flow-app`, `flow-concurrency`, `flow-domain`, and `flow-core` together.
The shared Run configurations in `.run/` are available from the Run menu.

| Configuration | Action |
| --- | --- |
| [FlowEngine - Main](.run/FlowEngine_Main.run.xml) | Runs `Main` on the `flow-app` classpath, which includes the three libraries. |
| [FlowEngine - Verify](.run/FlowEngine_Verify.run.xml) | Runs Maven Wrapper `verify` for the whole reactor. |
| [FlowEngine - Test Concurrency](.run/FlowEngine_Test_Concurrency.run.xml) | Runs the concurrency module's tests with Maven Wrapper. |

`Main` is an empty assembly entry point and exits successfully without writing
output. The current bootstrap can also be launched from the JAR created by
`clean verify`. [IntelliJ Application configuration](https://www.jetbrains.com/help/idea/run-debug-configuration-java-application.html) ·
[IntelliJ Maven configuration](https://www.jetbrains.com/help/idea/run-debug-configuration-maven.html).

## Specification workflow

Start with [START_HERE.md](START_HERE.md). The [roadmap](docs/ROADMAP.md) describes
the 18-feature learning sequence (revised 2026-12-05, see the
[curriculum review](docs/CURRICULUM_REVIEW.md)), and the
[master task index](docs/MASTER_TASK_INDEX.md) links to each manual exercise.
Every task follows the [engineering loop](docs/learning/ENGINEERING_LOOP.md).
Activate the features in dependency order. See the [Vietnamese Spec Kit guide](docs/SPEC_KIT_GUIDE.md)
for the workflow after cloning, selecting a feature, and requesting a review.

GitHub Spec Kit 1.4.7 is configured for Codex skills in `.agents/skills/` and
PowerShell scripts in `.specify/scripts/powershell/`. On a new checkout, set the
local active feature before running a Spec Kit step that resolves feature state.

```powershell
$env:SPECIFY_FEATURE_DIRECTORY = 'specs/001-java-concurrency-primitives'
```

On Windows use PowerShell 7 for Spec Kit. Install the pinned CLI from the
[official release](https://github.com/github/spec-kit/releases/tag/v1.4.7) if
you need the CLI on another machine. The checked-in skills, scripts, and templates
are enough to read and follow the feature documents. The project workflow ends at
`$speckit-analyze` so the maintainer can implement the tasks by hand.

## Local PostgreSQL

The [local database guide](docs/LOCAL_DATABASE.md) covers the Alpine Compose
environment, separate database roles, and JDBC/Hikari configuration. The same
`docker compose up -d --wait` works on Windows, macOS and Linux.

## Project conventions

- [Constitution](.specify/memory/constitution.md) and [agent policy](AGENTS.md)
- [Architecture boundaries](docs/architecture/README.md) and [ADRs](docs/adr/README.md)
- [Learning references](docs/learning/README.md) and [code review protocol](docs/reviews/README.md)

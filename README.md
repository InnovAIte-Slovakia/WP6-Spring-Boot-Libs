# Spring Boot Libraries (GDF3)

`spring-boot-libs` is a standalone Gradle multi-module repository with the shared Spring Boot
libraries of the **GDF3 application framework**. The libraries provide the runtime, persistence,
REST/JSON, workflow, batch, security, document, reporting and testing layers used to build
workflow-oriented business applications on Spring Boot.

The repository can be consumed directly as a source dependency (for example as a Git submodule) or
through its published Maven artifacts.

| | |
|---|---|
| **Project** | [InnovAIte](https://www.innovaite.sk/), InnovAIte Slovakia |
| **Framework version** | `1.2.3` (`com.gratex.bl.boot`) |
| **License** | Apache 2.0, see [LICENSE](LICENSE) |
| **Funding** | Developed as part of the InnovAIte project funded by the European Union NextGenerationEU |
| **Build** | Gradle 9.6.0 wrapper, JDK 21 |
| **Runtime stack** | Spring Boot 4.1.1, Spring Framework 7.0.4, Groovy 5.0.8 |

> **Research prototype.** This repository is a research result of the InnovAIte project. All data
> in the repository and in its tests are synthetic. Do not commit real keys, passwords or internal
> addresses.

## What GDF3 provides

GDF3 is built around declarative **entity and workflow models** written with custom Groovy builders.
The models are the single source of metadata for the application, and the framework derives the
technical layers from them:

- **REST/JSON API** with runtime-generated JSON Schema validation and OpenAPI/Swagger documentation.
- **Database model** with object-relational mapping, generated queries and constraint enforcement.
- **Authorization** applied to entities, sub-entities, properties, workflow states and actions.
- **Workflow engine** with states, transitions, predicates, permissions and rules, including
  multiple parallel lifecycles on a single entity.
- **Batch and asynchronous processing** with Pekko-based paging and cluster coordination.
- **DMS integration** with stream-based upload/download and optional full-text indexing.
- **Reporting and printouts** for streamed XLSX, Word templates and PDF output.
- **Testing support** with database snapshots, nested authentication scopes and simplified REST calls.

The main concepts are declarative configuration, strict separation between business metadata and
technical implementation, and metadata as living documentation. See
[docs/GDF3_Framework.md](docs/GDF3_Framework.md) for the full description.

## Repository layout

Active Gradle subprojects are listed in [settings.gradle](settings.gradle). The directories are
grouped below by responsibility.

| Area | Modules |
|---|---|
| Core runtime | `interfaces`, `core`, `core-utils`, `core-json`, `config`, `generic-resolver`, `metaCompiler11` |
| RQL | `rql`, `rql-db`, `gratex-rql-parser`, `gratex-rql-mongo` |
| Persistence | `driver-base`, `driver-postgresql`, `mongo-base`, `mongo-sql`, `mongo-postgresql`, `mongo-repository`, `sql-repository` |
| HTTP and REST | `http-json`, `http-json-mongo`, `http-json-dms`, `http-json-user`, `http-report`, `http-recaptcha`, `http-client5` |
| Workflow, batch and events | `core-workflow`, `core-workflow-task`, `core-batch`, `events`, `cache` |
| Documents and reporting | `dms-fs`, `stream-xlsx`, `xlsx-import`, `sql-xlsx`, `docx-eval`, `jodconverter`, `core-report` |
| Security | `openid-security` |
| Integration and support | `mail`, `holiday-calendar`, `telemetry`, `logbook-spring`, `logbook-cxf`, `logbook-loki`, `logbook-opensearch`, `logbook-spring-boot-autoconfigure`, `tools-doc` |
| Testing | `core-test`, `test-support` |

Build tooling sources for the native Java compiler live in `metaCompiler11plugin`. The directory
`otel-extension` (an OpenTelemetry Java agent extension) is not part of this Gradle build; it is
built by the applications that include it, such as WP7-GNOTHEIA-Polycontext-Processor.

## Build

Requirements:

- JDK 21 for compilation. The root [build.gradle](build.gradle) sets source and target
  compatibility to Java 21.
- Network access to the Maven repositories declared in [build.gradle](build.gradle).

Common commands, run from the repository root:

```bash
./gradlew projects
./gradlew build
./gradlew test
./gradlew :core:build
./gradlew :core:test
./gradlew :core:dependencies
```

Some modules contain integration tests that need an external database, mail server or other
service. Run a single module when the whole build is not practical.

The wrapper downloads Gradle 9.6.0 as declared in
[gradle/wrapper/gradle-wrapper.properties](gradle/wrapper/gradle-wrapper.properties).

## Published artifacts

Framework artifacts are published with the group `com.gratex.bl.boot`, the module name as artifact
ID and the framework version. For example:

```groovy
dependencies {
    implementation 'com.gratex.bl.boot:core:1.2.3'
    implementation 'com.gratex.bl.boot:interfaces:1.2.3'
    implementation 'com.gratex.bl.boot:http-json-mongo:1.2.3'
    implementation 'com.gratex.bl.boot:mongo-postgresql:1.2.3'
}
```

## Using the repository as a submodule

An application can pin this repository as a Git submodule and include the required modules in its
own Gradle build:

```bash
git submodule add "<repository-url>" shared/spring-boot-libs
git submodule update --init shared/spring-boot-libs
```

Declare the repository in the consuming build and depend on the subprojects that the application
needs. The exact repository URL and the module set are application-specific.

## Documentation

| Document | Content |
|---|---|
| [docs/GDF3_Framework.md](docs/GDF3_Framework.md) | Full framework guide: models, architecture, security, DMS, batch, reporting, open telemetry and testing |
| [docs/GDF3_Framework_Summary.md](docs/GDF3_Framework_Summary.md) | Condensed feature and module overview |
| [docs/GDF3_Metadata.md](docs/GDF3_Metadata.md) | Metadata export and structure reference |
| [docs/GDF3_RQL.md](docs/GDF3_RQL.md) | Resource Query Language reference |
| [docs/media/](docs/media/) | Architecture, DSL and model diagrams |

## Security

Report vulnerabilities as described in [SECURITY.md](SECURITY.md). Do not open public issues or
merge requests for security problems.

## License and funding

The project is licensed under the Apache License 2.0, see [LICENSE](LICENSE). Third-party
components and funding information are listed in [NOTICE](NOTICE).

This product was developed as part of the InnovAIte project, InnovAIte Slovakia, funded by the
European Union NextGenerationEU.

## Use and responsibility

The materials are provided "AS IS", without warranties or conditions of any kind, to the extent permitted by applicable law. They do not constitute legal advice, certification or assurance of compliance.

Users are responsible for their own due diligence, assessing suitability, validating any adaptations and ensuring that their use complies with applicable laws and third-party rights.

The warranty disclaimer and limitation of liability in Sections 7 and 8 of the Apache License 2.0 apply. This guidance does not modify the licence or impose additional restrictions.

## Funding

Funded by the EU NextGenerationEU through the Recovery and Resilience Plan for Slovakia under the project No. 09I02-03-V01-00029.

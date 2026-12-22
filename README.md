# Java QA automation training

Two independent Maven projects:

- `qa-training-app`: Spring Boot demo application with a books API, an invoices API and a small bookstore web page (`/bookstore/index.html`). Books are kept in H2 memory and invoices in a concurrent map, so both reset on restart.
- `java-qa-automation`: the test framework. It combines REST Assured API tests, Playwright UI tests and Cucumber scenarios on the JUnit Platform, with Allure reporting.

This is a training environment, not a real service. The tests create and delete data, so do not point them at production.

## Prerequisites
- Java 21 (the build enforces `[21,22)`).
- Maven is not needed: use the Maven Wrapper (`mvnw.cmd` on Windows, `./mvnw` on Linux/macOS). The build requires Maven 3.9.16+.
- Optional: [Task](https://taskfile.dev) to run the shortcuts in `Taskfile.yml`.
- UI tests only: Playwright Chromium (see below).

## Quick start
```powershell
# 1. Start the application (keep it running), from the repository root
cd qa-training-app
./mvnw.cmd spring-boot:run          # or: task app (from java-qa-automation)

# 2. In another terminal, run the tests
cd java-qa-automation
./mvnw.cmd clean test "-Dgroups=(api | framework) & !ui"
```
The default API base URL is `http://localhost:8080`. A quick manual check: `Invoke-RestMethod http://localhost:8080/books`.

## Running tests
Run everything from `java-qa-automation`. Tests are selected by JUnit tags (`-Dgroups`); Cucumber feature tags work the same way.

| Tag | Meaning |
|---|---|
| `api` | REST API tests, Jupiter plus `features/api` scenarios |
| `ui` | Playwright tests plus `features/ui` scenarios. Hybrid API/UI scenarios belong here |
| `framework` | Tests of the framework itself (cleanup, polling, sharding) |
| `books`, `invoices`, `smoke` | Domain and smoke filters, combined with the above |

```powershell
# API + framework tests (what CI calls the "full" API suite)
./mvnw.cmd clean test -Pparallel "-Dworkers=4" "-Dgroups=(api | framework) & !ui"

# UI tests
./mvnw.cmd clean test -Pparallel "-Dworkers=2" "-Dgroups=ui"

# API smoke tests only
./mvnw.cmd clean test "-Dgroups=api & smoke"
```

- **Parallel execution:** without a profile everything runs sequentially. `-Pparallel -Dworkers=N` (default 4) turns on parallel execution for both Jupiter and Cucumber.
- **Sharding:** `-Dshard.count=2 -Dshard.index=1` runs one shard. A post-discovery filter assigns each Jupiter class and each Cucumber scenario to exactly one shard by hashing its identity. Shards do not overlap and together cover the full set.
- **Retries:** `-Dsurefire.rerunFailingTestsCount=1` reruns failures. Add `-Dsurefire.failOnFlakeCount=1` to make a test that passed only on retry fail the build (flaky detection).
- **CI:** the GitHub workflows `api-tests.yml` and `ui-tests.yml` call `scripts/ci/run-tests.sh` (suites, shards, workers, retries) and aggregate Allure results across shards and run attempts.

## Task shortcuts
`task <name>` runs the command in `java-qa-automation`. Extra Maven arguments go after `--`, for example `task parallel -- "-Dgroups=ui"`.

| Task | Command |
|---|---|
| `app` | Start the training application |
| `test` | `clean test`, sequential |
| `parallel` | `clean test -Pparallel -Dworkers=4` (override with `WORKERS=2`) |
| `regression` | API tests in parallel (`-Dgroups=api`) |
| `smoke` | `-Dgroups=api & smoke` |
| `verify` | `clean verify -Pparallel`, which includes the Spotless check |
| `format` | `spotless:apply` |
| `browsers` | Install Playwright Chromium |
| `report` / `allure` | Generate / open the Allure report |

## Playwright browsers
UI tests need Chromium installed once per machine: `task browsers`, or
```powershell
./mvnw.cmd exec:java "-Dexec.mainClass=com.microsoft.playwright.CLI" "-Dexec.classpathScope=test" "-Dexec.args=install chromium"
```
UI tests run headless by default. UI test classes use `@UiTest` and receive `UiPages` as a method parameter (`pages.bookstore().open()`); navigation is relative to the context `baseURL`, so a base URL with a path prefix works. On failure they attach a screenshot and a Playwright trace (a video if `ui.video.enabled=true`).

## Reports
- Allure raw results: `target/allure-results`. After a run: `./mvnw.cmd allure:report` (static report) or `allure:serve` (opens a browser).
- Surefire reports: `target/surefire-reports`. Cucumber: `target/cucumber.json` and `target/cucumber-report.html`.
- `clean` removes the previous run's reports, so copy them first if you need to compare runs.
- API calls are attached to Allure as a short summary. `-Dapi.reporting.full=true` attaches full request/response exchanges (sensitive headers redacted).

## Configuration
Precedence: JVM property > environment variable > properties file > default. The file is `src/test/resources/config/<env>.properties`; select it with `-Denv=qa` or `TEST_ENV` (default `local`).

| Setting | JVM property / environment variable |
|---|---|
| API base URL | `-DbaseUrl` / `API_BASE_URL` |
| API timeouts | `-DconnectionTimeout`, `-DreadTimeout` / `API_CONNECTION_TIMEOUT`, `API_READ_TIMEOUT` |
| UI base URL, browser, headless | `-Dui.baseUrl`, `-Dui.browser`, `-Dui.headless` / `UI_BASE_URL`, `UI_BROWSER`, `UI_HEADLESS` |
| UI timeout, viewport, video | `-Dui.timeout`, `-Dui.viewport.width/height`, `-Dui.video.enabled` (env: `UI_TIMEOUT`, `UI_VIEWPORT_WIDTH/HEIGHT`, `UI_VIDEO_ENABLED`) |

There are no secrets and no `.env` loader in this project.

## Package structure
Under `java-qa-automation/src/test/java/com/qa`:

| Package | Purpose |
|---|---|
| `core/{config,cleanup}` | Configuration loading and LIFO `CleanupRegistry`, independent of any test engine |
| `api/{clients,models,specifications,filters,assertions,workflows}` | REST API building blocks |
| `ui/{browser,pages}` | Playwright `BrowserSession` (sets the context `baseURL`), page objects and `UiPages`, which creates them lazily |
| `execution/jupiter/{annotations,extensions}` | `@ApiTest` / `@UiTest` composed annotations and the parameter resolvers behind them (`FrameworkComponents`, `CleanupRegistry`, `BrowserSession`, `UiPages`) |
| `execution/platform/{sharding,reporting}` | Launcher integrations registered through `META-INF/services` (`ShardFilter`, `AllureEnvironmentListener`) |
| `bdd/{context,hooks,steps,runners}` | Cucumber glue, scenario state (PicoContainer, one per scenario) and the suite runner |
| `support` | Composition root that wires clients, workflows and UI components |
| `testdata` | Test data builders |
| `tests/{api,ui,framework}` | Jupiter tests; API tests are in `tests/api/books` and `tests/api/invoices` |

Resources: `features/{api,ui}`, `config`, `schemas`, `META-INF/services`, plus `junit-platform.properties` and `allure.properties` at the root. See [`java-qa-automation/docs/architecture.md`](java-qa-automation/docs/architecture.md) for the design.

## Notes
- Validation rules and status codes of the demo application are training assumptions. `DELETE` endpoints exist only to support test cleanup.
- Tests use unique data and independent cleanup, but shared environments still need their own data isolation.

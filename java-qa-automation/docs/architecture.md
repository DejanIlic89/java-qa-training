# Framework architecture

```
Jupiter tests ─┐
               ├─> workflows (optional) -> API clients -> RequestSpecFactory -> REST Assured -> application
Cucumber steps ┘            └────────────> UI page objects -> BrowserSession -> Playwright -> application
```

## Layers (`com.qa`)
- **`core`**: `ConfigLoader` resolves JVM properties, environment variables and classpath properties into immutable config records (`EnvironmentConfig`, `UiConfig`). `CleanupRegistry` runs registered cleanup actions in reverse order and keeps going if one fails.
- **`api`**: stateless clients receive a fresh request specification. DTO records use Jackson. Raw client methods return responses, so negative tests can assert on them. Workflows assert only that setup operations succeeded; business assertions stay in tests. `HttpReportingFilters` attaches API diagnostics to Allure.
- **`ui`**: `BrowserSession` owns one Playwright instance, browser, context and page, created lazily, and sets the context `baseURL` (with a trailing slash, so path prefixes survive relative navigation). It captures screenshots, traces and optional videos for failures. Page objects (`BookstorePage`) wrap locators and actions; `UiPages` creates them lazily from the session's page and is reused by Jupiter and Cucumber. UI code reuses the API request DTOs for test data.
- **`support`**: composition root (`FrameworkComponents`, `UiScenarioComponents`). Constructor injection wires everything; nothing here depends on a test engine.
- **`execution`**: engine integration only. Jupiter parameter resolvers (similar to Playwright fixtures) create `FrameworkComponents`, `CleanupRegistry`, `BrowserSession` and `UiPages` lazily per test, using the per-test Store. `@ApiTest` and `@UiTest` bundle the right extensions and the `api`/`ui` tag. Failure diagnostics run in `BrowserSessionExtension.afterEach`, which only reads an existing session. Launcher integrations are loaded through `META-INF/services`: `ShardFilter` (a `PostDiscoveryFilter`) and `AllureEnvironmentListener` (a `TestExecutionListener`).
- **`bdd`**: Cucumber glue (`steps`, `hooks`), `ScenarioContext` for scenario state, and `RunCucumberTest`, a JUnit Platform suite that selects the `features` package. PicoContainer creates one container per scenario, so state is never shared between scenarios.
- **`tests`**: direct Jupiter tests in `api` (`books`, `invoices`), `ui` and `framework`.

## Isolation and scale
- Every test creates unique data and registers its own cleanup. No mutable state, Playwright handle or request/response is shared across threads.
- Tags (`api`, `ui`, `framework`) keep the workflows separate. Hybrid API/UI scenarios live in `features/ui` and carry the `ui` tag.
- **Parallelism:** the `parallel` Maven profile switches on Jupiter and Cucumber parallel execution with `-Dworkers=N`.
- **Sharding:** `ShardFilter` hashes the class name for Jupiter tests (so all methods of a class stay together) and the scenario identity for Cucumber. Renaming or moving a class or feature file therefore changes which shard runs it.
- **Retries:** Surefire reruns failures (`rerunFailingTestsCount`); `failOnFlakeCount` turns a pass-on-retry into a failed build.
- **Allure:** results from all shards and run attempts are aggregated in CI (`scripts/ci/collect-allure-results.sh`). History IDs derive from the class name or feature path plus the test name, so moving tests resets their history once.

## Demo application contract (assumptions)
- Books: `GET /books`, `GET /books/{id}`, `POST /books`, plus `DELETE` for cleanup. Invoices: create, read, patch and delete.
- POST returns 201 with a generated id, GET returns 200, a missing id returns 404, invalid input returns 400, and the price is positive with two decimal places.
- No authentication. The local Spring Boot application is a training service, not an official one. Confirm the real contract before testing anything else.

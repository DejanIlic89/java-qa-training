# Java QA Automation

## Project context
- Learning-focused, reusable QA automation framework. Explain architectural decisions and trade-offs clearly.
- Repository modules: `qa-training-app` (Spring Boot demo application) and `java-qa-automation` (automation tests).
- Stack: Java 21, Maven Wrapper, JUnit Jupiter / Platform, REST Assured, Playwright Java, Cucumber + PicoContainer, Allure, Spotless (Google Java Format AOSP), GitHub Actions.
- Use the repository's existing dependency versions, conventions and scripts. Do not introduce dependencies or modules without approval.

## Architecture
Package layout under `java-qa-automation/src/test/java/com/qa`:
- `core/config`, `core/cleanup`: engine-independent configuration and resource cleanup.
- `api/{clients,models,specifications,filters,assertions,workflows}`: REST API components.
- `ui/{browser,pages}`: Playwright `BrowserSession` and Page Objects. `UiPages` creates Page Objects lazily from the session's Page and is shared by Jupiter and Cucumber.
- `execution/jupiter/{annotations,extensions}`, `execution/platform/{sharding,reporting}`: engine and launcher integrations. `@ApiTest` (tag `api`) and `@UiTest` (tag `ui`) register the Jupiter extensions; framework tests use `@Tag("framework")` and are not API tests.
- `bdd/{context,hooks,steps,runners}`: Cucumber integration and scenario state.
- `support`: composition root and component wiring.
- `testdata`: shared test data builders.
- `tests/{api,ui,framework}`: direct Jupiter tests; API tests are grouped by domain in `tests/api/books` and `tests/api/invoices`.

Resources: `features/{api,ui}`, `config`, `schemas`, `META-INF/services`. Keep engine configuration and Allure configuration at the resources root.

## Non-negotiable conventions
- Prefer composition and constructor injection; keep API/UI components independent of test engines. Jupiter tests receive `FrameworkComponents`, `UiPages`, `BrowserSession` and `CleanupRegistry` as test method parameters (after any source-provided arguments), resolved lazily from the per-test Store; Cucumber steps use PicoContainer constructor injection. `BrowserSessionExtension.afterEach` must never create a session. Playwright `baseURL` is set on the BrowserContext and Page Objects navigate with relative URLs.
- Preserve per-test Jupiter Store scope and per-scenario PicoContainer scope. Do not share mutable test state or Playwright handles across threads; avoid static mutable state and ThreadLocal unless justified.
- Preserve CleanupRegistry LIFO cleanup, browser isolation, failure screenshots/traces/videos, API diagnostics and retry behavior.
- Use unique test data and independent cleanup. Preserve existing test names, assertions, tags and coverage.
- API and UI workflows must remain isolated by tags (`api`, `ui`, `framework`); hybrid API/UI scenarios belong to UI.
- Preserve sharding, retry/flaky detection, metadata schema, and Allure aggregation across GitHub run attempts.

## Working rules
- Inspect actual code and git status before editing; never assume a file or class exists.
- For structural changes, propose a concise mapping and migration plan before editing. Make small, reviewable changes; do not modify unrelated code or the demo application.
- When moving packages, update imports, Cucumber glue/selectors, META-INF service-provider entries, explicit class references in scripts/config/docs, and verify test discovery. Report potential effects on shard distribution and Allure history IDs.
- Use the existing formatter. Do not suppress failures, weaken assertions, or change retry/CI settings to make tests pass.
- Never commit, push, merge, or delete branches without explicit approval. Never expose secrets. Do not touch unrelated local changes.
- Report changed files, validation results, assumptions and any remaining risks. Explain important concepts in Serbian when asked; write code and test names in English.

## Validation
Run from `java-qa-automation` (Windows PowerShell; use `./mvnw` on Linux):
- `./mvnw.cmd test-compile`
- `./mvnw.cmd spotless:apply` and `./mvnw.cmd spotless:check`
- With the training app running: `./mvnw.cmd clean test -Pparallel "-Dworkers=4" "-Dgroups=(api | framework) & !ui"`
- With the training app running: `./mvnw.cmd clean test -Pparallel "-Dworkers=2" "-Dgroups=ui"`
- Compare discovered/executed test cases against the pre-change baseline. Check both Jupiter and Cucumber; note that clean removes the previous run's reports.
- If a required service or browser is unavailable, report the limitation rather than claiming tests passed.

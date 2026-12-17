# Java API automation training — interview fast track

Two independent Maven projects. This is an educational API based on the sample assignment, not the real bexio API or a final submission. Java 17+ and Maven 3.9.x recommended.

1. Open `qa-training-app/pom.xml` in IntelliJ. Terminal: `mvn spring-boot:run` (keep running). Book data is stored in H2 memory; invoices are stored in a concurrent map for the first iteration. Both reset on restart.
2. Open `java-qa-automation/pom.xml` in a separate IntelliJ window. Run `mvn clean test` (core suite: books, invoices, polling). For a smaller first step: `mvn test "-DsuiteFile=src/test/resources/suites/books.xml"`.
3. Factory: `mvn test "-DsuiteFile=src/test/resources/suites/factory.xml"`.
4. BDD: `mvn test "-DsuiteFile=src/test/resources/suites/bdd.xml"`.
5. WireMock only, no backend needed: `mvn test "-DsuiteFile=src/test/resources/suites/mock.xml"`.
6. Reports: `java-qa-automation/target/surefire-reports`; Cucumber JSON: `target/cucumber.json`. Save earlier reports before running another suite if needed.

Windows PowerShell: `Invoke-RestMethod http://localhost:8080/books` (empty array initially). For a POST:
```powershell
$book = @{title='Clean Code';author='Robert Martin';price=35.50} | ConvertTo-Json
$created = Invoke-RestMethod -Method Post -Uri http://localhost:8080/books -ContentType 'application/json' -Body $book
Invoke-RestMethod "http://localhost:8080/books/$($created.id)"
```

Configuration precedence: JVM property > OS environment variable > selected properties file > explicit fallback. `-Denv=local`, `-DbaseUrl=http://localhost:8080`, or `$env:API_BASE_URL=...`. No secrets or .env loader in this version. Do not point the tests at production: they create and delete data.

Read in order: `EnvironmentConfig`, `ConfigLoader`, `RequestSpecFactory`, `BookRequest`/`BookResponse`, `BookClient`, `FrameworkComponents`, `BookWorkflow`, `BookApiTest`, `BookAssertions`, `BookTestFactory`, `ScenarioContext` and step definitions, then `PollingTest`.

Known limitations: Maven and network dependency access were unavailable in the generation environment, so compilation/execution was not verified. No production authentication, persistent invoice DB, CI, Allure, retry policy, or dynamic sharding yet. Validation rules and status codes are training assumptions. The cleanup endpoint DELETE /books/{id} is an extension to the homework's three named endpoints. Test cleanup is local-training-only unless the target contract permits deletion. Cleanup errors can mask an earlier failure in the compact examples; a robust lifecycle should preserve both errors. Tests use unique data and fresh specs; external data isolation is still required on shared environments.

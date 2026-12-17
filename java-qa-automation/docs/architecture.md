# Homework 1 — proposed high-level design (practice)

TestNG/Cucumber → workflow (optional) → API client → RequestSpecFactory → REST Assured → Bookstore API.

ConfigLoader loads JVM properties, environment variables and classpath properties into a validated immutable record.
Constructor injection connects stateless clients and fresh request specifications. DTO records use Jackson for
serialization/deserialization. Tests own business assertions; workflow helpers assert expected successful setup
operations. Raw client methods return responses for negative tests as well.

Required scope: GET /books, GET /books/{id}, POST /books. Scenario: POST valid book, extract generated ID, GET that ID,
validate all fields and numeric price. Assert status and response schema. Keep the scenario in one test with local state
and unique data. Negative cases and data-driven checks are useful extensions. DELETE is a training-only cleanup
extension.

Scale: TestNG method parallelism, independent data, no mutable global request/response state; Factory for multiple test
object configurations; Cucumber PicoContainer for scenario-scoped state. Future CI: independent shards, duration-based
balancing, raw result aggregation with completeness checks, selective reruns. Don't add these to the timed deliverable
unless necessary.

Assumptions: POST returns 201 and generated id, GET returns 200, missing id 404, invalid input 400, price positive with
two decimal places, list is a JSON array, no auth in training. Confirm actual contract before execution. The local
Spring Boot implementation is not an official bexio service.

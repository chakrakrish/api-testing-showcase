# API testing showcase: Postman + REST Assured

[![api-tests](https://github.com/chakrakrish/api-testing-showcase/actions/workflows/api-tests.yml/badge.svg)](https://github.com/chakrakrish/api-testing-showcase/actions/workflows/api-tests.yml)

API tests for the public [RealWorld (Conduit)](https://github.com/realworld-apps/realworld) API, written twice: as a **Postman collection with JavaScript tests**, run by Newman, and as a **REST Assured suite in Java**. Both run in GitHub Actions on every push and once a day.

Each run registers its own users, so runs never depend on shared data. The hosted demo also isolates every account: reads send the owner's token, and another user's attempt to change an article returns 404, after which the suite checks the article is unchanged.

## What it shows

**Postman (`postman/`)**
- 16 requests in four folders: users and auth, articles, comments, cleanup
- JavaScript tests with status, body and JSON-schema checks, and a response-time budget on every request
- Requests chained through collection variables: token, article slug, comment id
- Unique test data generated once per run in a collection-level pre-request script
- Negative cases: wrong password, missing token, empty title, deleted article
- Newman runs it in CI with HTML (htmlextra) and JUnit reports

**REST Assured (`rest-assured/`)**
- Java 17, JUnit 5, Maven
- An API client built on `RequestSpecBuilder`, so tests read as steps
- Request bodies as Java records (POJOs) serialised by Jackson
- JSON-schema validation of user and article responses
- Parameterised tests for required fields, setup and cleanup per test, and an authorization test with a second user

## Run it

Postman with Newman (Node 18+):

```bash
npm install
npm run test:postman          # report: reports/postman/report.html
```

You can also import `postman/conduit.postman_collection.json` and the environment file into the Postman app and use the Collection Runner.

REST Assured (Java 17+, Maven):

```bash
cd rest-assured
mvn test                      # reports: target/surefire-reports/
```

To test another Conduit deployment, change `baseUrl` in the Postman environment, or set `CONDUIT_API_URL` for REST Assured.

## Test cases

Both suites trace to the same IDs: see [docs/test-cases.md](docs/test-cases.md).

## Tech

Postman · Newman · newman-reporter-htmlextra · JavaScript · Java 17 · REST Assured · JUnit 5 · Jackson · JSON Schema · Maven · GitHub Actions

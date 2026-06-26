# SDET Practical Assignment — JSONPlaceholder

**API under test:** [JSONPlaceholder](https://jsonplaceholder.typicode.com) — a free fake REST API
for testing/prototyping, covering `/posts`, `/comments`, `/users`, etc.
**Base URL:** `https://jsonplaceholder.typicode.com`

> **Important note on JSONPlaceholder's behavior:** This API simulates full CRUD but does not
> actually persist writes server-side. POST always echoes back the payload with a hardcoded
> `id: 101`; PUT/PATCH/DELETE return realistic success responses but a subsequent GET will not
> reflect the change. This is documented, intentional behavior of the API (see
> [typicode/jsonplaceholder](https://github.com/typicode/jsonplaceholder)), not a defect in the
> tests below. Every test that exercises a write operation asserts against this simulated-response
> contract and calls it out inline rather than asserting true persistence.

---

## 1. Repository Structure

```
.
├── src/test/java/com/sdet/
│   ├── pages/            # Page Object Model (HomePage, GuidePage, BasePage)
│   ├── stepdefs/         # Cucumber step definitions + Hooks (screenshot-on-failure)
│   ├── runners/          # TestNG-Cucumber runner
│   ├── api/
│   │   ├── models/       # POJOs (Post)
│   │   └── tests/        # Rest Assured test suite (BaseApiTest, PostsApiTest)
│   └── utils/            # DriverFactory, CsvDataReader
├── src/test/resources/
│   ├── features/         # Gherkin .feature files
│   └── testdata/         # CSV data + JSON schema for data-driven / schema tests
├── postman/               # Postman collection + environment
├── wiremock/              # WireMock stub mappings (__files + mappings)
├── jmeter/                 # JMeter .jmx plan, README with run instructions, results/
├── monitoring/            # UptimeRobot setup guide
├── .github/workflows/      # CI pipeline (GitHub Actions)
├── pom.xml
└── testng.xml
```

## 2. Task Area Coverage

| Area | Status | Notes |
|---|---|---|
| Web UI Automation | Done | 5 Gherkin scenarios, POM, screenshot-on-failure, Cucumber+TestNG runner. Reports: Cucumber HTML report + TestNG/Surefire HTML report (satisfies the "TestNG HTML report" option of the deliverable; ExtentReports was evaluated but skipped in favor of the built-in reports to avoid an unused dependency). JSONPlaceholder has no CRUD front-end of its own (it's a headless fake API) — the suite automates its real documentation site (`/` and `/guide/`) to demonstrate Selenium fundamentals honestly. CRUD itself is covered end-to-end in the API automation suite below. |
| Manual API Testing | Done | Postman collection with GET/POST/PUT/PATCH/DELETE folders, pre-request scripts, assertions, env variables. |
| API Mock Setup | Done | WireMock stubs for 4 endpoints; tests can be pointed at the mock via `-Dapi.target=mock`. |
| API Automation Testing | Done | 15 Rest Assured tests covering all HTTP methods, status/body/header/response-time assertions, data-driven via CSV, JSON schema validation. |
| API Health Monitoring | Done | UptimeRobot free-tier monitor — see `monitoring/README.md`. |
| Load Testing (JMeter) | Done | `.jmx` plan with baseline (10 users) and stress (50 users) thread groups — see `jmeter/README.md` for run instructions and results template. |

## 3. Setup & Run Instructions

### Prerequisites
- Java 17+
- Maven 3.8+
- Chrome browser installed (WebDriverManager handles the driver binary automatically)

### Run everything
```bash
mvn test
```
This runs both the Cucumber Web UI suite and the Rest Assured API suite via `testng.xml`.

### Run only the API suite
```bash
mvn test -Dtest=PostsApiTest
```

### Run the API suite against the WireMock mock instead of the live API
```bash
# Terminal 1 - download WireMock standalone (one-time) and start it with the stub mappings in this repo
curl -L -o wiremock-standalone.jar https://repo1.maven.org/maven2/org/wiremock/wiremock-standalone/3.5.4/wiremock-standalone-3.5.4.jar
java -jar wiremock-standalone.jar --port 8089 --root-dir wiremock

# Terminal 2 - run tests pointed at the mock
mvn test -Dtest=PostsApiTest -Dapi.target=mock
```

### Run only the Web UI suite
```bash
mvn test -Dtest=com.sdet.runners.WebUiTestRunner
```
Add `-Dheadless=false` to watch the browser locally instead of running headless.

### Reports
- Cucumber HTML report: `target/cucumber-reports/cucumber.html`
- TestNG/Surefire reports: `target/surefire-reports/`
- Screenshots on failure: `target/screenshots/`

### Load testing
See `jmeter/README.md` — requires JMeter installed locally; not bundled in this repo.

### Monitoring
See `monitoring/README.md` for the UptimeRobot setup walkthrough.

## 4. CI/CD
`.github/workflows/ci.yml` runs the full Maven test suite headless on every push/PR to `main`,
and uploads TestNG/Cucumber reports and failure screenshots as build artifacts.

## 5. Known Limitations
- JSONPlaceholder's fake-persistence behavior (see note above) means write-operation tests
  validate the simulated response contract, not actual server-side state changes.
- JMeter HTML report and UptimeRobot dashboard screenshot require local tools/account setup not
  available in the environment that generated this repo — run instructions are documented in
  `jmeter/README.md` and `monitoring/README.md` respectively; results should be committed before
  final submission.
- WireMock here runs standalone via JAR for simplicity; for CI-embedded mock testing it could
  alternatively be wired in as a Maven plugin or Testcontainers service.

## 6. Video Walkthrough
[Link to be added after recording]

---
**Submitted by:** [Your Name]

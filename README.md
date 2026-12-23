# HRM Hybrid Test Framework

> **One suite, two layers: Selenium drives the OrangeHRM UI, Rest Assured checks the same records through the API, and hybrid scenarios cross between them.**

[![CI - Hybrid Automation Suite](https://github.com/GeekingDEVIL/hrm-hybrid-test-framework/actions/workflows/ci.yml/badge.svg)](https://github.com/GeekingDEVIL/hrm-hybrid-test-framework/actions/workflows/ci.yml)
[![Allure Report](https://img.shields.io/badge/Allure-report-orange?logo=qameta)](https://geekingdevil.github.io/hrm-hybrid-test-framework/)
![Java](https://img.shields.io/badge/Java-21-blue?logo=openjdk)
![Selenium](https://img.shields.io/badge/Selenium-4.27-43B02A?logo=selenium&logoColor=white)
![Rest Assured](https://img.shields.io/badge/Rest%20Assured-5.5-green)
![Cucumber](https://img.shields.io/badge/Cucumber-7.20-23D96C?logo=cucumber&logoColor=white)
![TestNG](https://img.shields.io/badge/TestNG-7.10-red)

<p align="center">
  <img src="docs/images/allure-overview.png" alt="Allure overview: 25 test cases, 100% passed, six suites, environment block" width="920">
</p>
<p align="center"><em>Allure overview from a full run against the live demo: 25 cases, 6 suites, environment captured</em></p>

<table>
  <tr>
    <td align="center"><img src="docs/images/allure-suites.png" alt="Allure suites view listing Admin Users API, Dashboard, Hybrid employee lifecycle, Login, PIM suites" width="920"><br><em>Suites: UI, API and hybrid features side by side</em></td>
  </tr>
</table>

A **hybrid UI + API test automation framework** for the [OrangeHRM open-source demo](https://opensource-demo.orangehrmlive.com/web/index.php/auth/login), built to show a production-style setup end to end:

- **Selenium WebDriver 4** with a Page Object Model and Selenium Manager (no driver binaries to manage)
- **Rest Assured 5** client that authenticates against the OrangeHRM v2 API with the real login flow (CSRF token + session cookie), plus JSON-schema validation
- **Cucumber 7 / Gherkin** BDD scenarios, tagged `@ui`, `@api`, `@hybrid`, `@smoke`, `@regression`, `@negative`
- **TestNG** runner with parallel scenario execution (thread-safe `ThreadLocal` driver)
- **Allure** reporting with step annotations, request/response attachments, screenshots on failure, environment info and failure categories
- **GitHub Actions** pipeline: smoke on pull requests, full regression on `main` and nightly, Allure report with history published to GitHub Pages

## At a glance

| | |
| --- | --- |
| **What** | Hybrid UI + API regression suite for the OrangeHRM open-source demo, written in Gherkin and run by TestNG |
| **Key numbers** | 17 scenarios (9 UI, 6 API, 2 hybrid), 25 Allure test cases across 6 suites, 100% green on the nightly run |
| **Stack** | Java 21 · Selenium 4.27 · Rest Assured 5.5 · Cucumber 7.20 · TestNG 7.10 · Allure · GitHub Actions |
| **What it proves** | Page objects with explicit waits, typed API clients, data built through the API and verified in the UI, reports with history |
| **Run it** | `mvn clean test` then `mvn allure:serve` |

## Contents

- [Project layout](#project-layout)
- [What is covered](#what-is-covered)
- [Running locally](#running-locally)
- [CI/CD](#cicd)
- [Design notes](#design-notes)
- [Author](#author)
- [Part of the QA engineering portfolio](#part-of-the-qa-engineering-portfolio)

## Project layout

```
.
├── .github/workflows/ci.yml            # CI pipeline (test -> Allure -> GitHub Pages)
├── pom.xml                             # Dependencies, Surefire + AspectJ, allure-maven
└── src
    ├── main/java/com/orangehrm
    │   ├── api                         # Rest Assured layer
    │   │   ├── ApiClient.java          # Session-cookie auth, Allure filter, verbs
    │   │   ├── Endpoints.java          # All routes in one place
    │   │   ├── EmployeeService.java    # PIM employees endpoints
    │   │   ├── UserService.java        # Admin users endpoints
    │   │   └── models/                 # Request / response records
    │   ├── config/ConfigReader.java    # system property > env var > config.properties
    │   ├── driver/DriverFactory.java   # ThreadLocal WebDriver (chrome/firefox/edge, grid)
    │   ├── pages/                      # BasePage, LoginPage, DashboardPage, PimPage
    │   └── utils/                      # Waits, screenshots, test-data generator
    └── test
        ├── java/com/orangehrm
        │   ├── context/TestContext.java    # Scenario state shared via PicoContainer
        │   ├── hooks/Hooks.java            # Browser lifecycle, screenshots, data cleanup
        │   ├── runners/TestRunner.java     # Cucumber + TestNG (parallel data provider)
        │   └── stepdefinitions/            # Login, Dashboard, PIM, API steps
        └── resources
            ├── features/{ui,api,hybrid}    # Gherkin scenarios
            ├── schemas/                    # JSON schemas used by the API tests
            ├── config/config.properties
            ├── testng.xml · log4j2.xml · allure.properties · categories.json
```

## What is covered

| Layer  | Feature                                | Scenarios |
|--------|----------------------------------------|-----------|
| UI     | Login (valid, invalid, empty, logout)  | 4 (+ outline rows) |
| UI     | Dashboard widgets, side-menu navigation, menu search | 3 (+ outline rows) |
| UI     | PIM: add employee, search by id        | 2 |
| API    | PIM employees: list, CRUD, validation, invalid parameter | 4 |
| API    | Admin users: list + schema, unauthenticated | 2 |
| Hybrid | Create via API → verify in UI; add via UI → verify via API | 2 |

## Running locally

Prerequisites: JDK 21, Maven 3.9+, Chrome (or Firefox/Edge).

```bash
# Full regression, headless Chrome, 2 parallel threads
mvn clean test

# Only smoke tests
mvn clean test -Dcucumber.tags="@smoke"

# API tests only, or UI only
mvn clean test -Dcucumber.tags="@api"
mvn clean test -Dcucumber.tags="@ui and not @pim"

# Different browser, headed, more threads
mvn clean test -Dbrowser=firefox -Dheadless=false -Dthreads=4

# Point at a Selenium Grid
mvn clean test -Dremote.url=http://localhost:4444
```

Every key in `src/test/resources/config/config.properties` can be overridden with `-Dkey=value` or an environment variable (`BASE_URL`, `ADMIN_PASSWORD`, ...).

### Allure report

```bash
mvn allure:serve        # generate + open in browser
mvn allure:report       # static report in target/site/allure-maven-plugin
```

## CI/CD

`.github/workflows/ci.yml` runs on every push and pull request to `main`, nightly at 02:30 UTC, and on demand (`workflow_dispatch`) with a custom tag expression and browser.

1. **test** – JDK 21 + Chrome, `mvn clean test`, uploads Allure results, Cucumber HTML/JSON/JUnit reports and logs, and publishes a JUnit summary on the run.
2. **allure-report** – merges history from the `gh-pages` branch, generates the Allure report and deploys it to GitHub Pages.

After the first run on `main`, enable **Settings → Pages → Deploy from branch → `gh-pages`** to make the live report available at the badge link above.

## Design notes

- **One place per concern**: locators live only in page objects, routes only in `Endpoints`, configuration only in `ConfigReader`.
- **No implicit waits** – every interaction goes through explicit, condition-based waits (`WaitUtils`), including OrangeHRM's loading spinner.
- **Isolation on a shared demo** – test data is generated per scenario (unique employee ids) and removed in an `@After` hook (`api.cleanup=true`).
- **Parallel-safe** – driver and scenario state are per thread; the API client keeps its own cookie jar per scenario.
- **Readable reports** – `@Step` annotations on page/API methods, Rest Assured requests/responses attached automatically, screenshots on failed steps, environment and categories metadata.

## Author

**Akash Jadon** · SDET / QA Automation Engineer · Greater Noida (Delhi NCR), India

[![LinkedIn](https://img.shields.io/badge/LinkedIn-akash--jadon-0A66C2?logo=linkedin&logoColor=white)](https://www.linkedin.com/in/akash-jadon-708aa3144)
[![GitHub](https://img.shields.io/badge/GitHub-GeekingDEVIL-181717?logo=github&logoColor=white)](https://github.com/GeekingDEVIL)

Four-plus years owning end-to-end quality for fintech and crypto payment platforms (a self-hosted stablecoin payments
product, a crypto and NFT marketplace), five-plus in tech: UI, API, mobile and webhook automation with Playwright,
Selenium, Appium and Rest Assured, the CI pipelines and reports around them, and lately LLM safety evaluation. This
portfolio is how I work: every suite targets a real system, finds real defects, and ships with its pipeline and its report.

## Part of the QA engineering portfolio

Fifteen repositories, one system under test, one way of working. Each suite is built to find real defects and ships with its pipeline and its report.

| Area | Repository | What it shows |
| --- | --- | --- |
| UI & BDD | **hrm-hybrid-test-framework** (this repo) | Selenium 4 + Rest Assured + Cucumber/TestNG hybrid suite on OrangeHRM, Allure with history in CI |
| UI & BDD | [hrm-playwright-bdd-framework](https://github.com/GeekingDEVIL/hrm-playwright-bdd-framework) | Playwright + TypeScript + Cucumber BDD suite: UI, API and hybrid flows, traces on failure |
| UI & BDD | [mobile-appium-framework](https://github.com/GeekingDEVIL/mobile-appium-framework) | One screen model, two drivers: Android emulator, iOS simulator and device farms from one suite |
| UI & BDD | [selenium-grid-k8s-pipeline](https://github.com/GeekingDEVIL/selenium-grid-k8s-pipeline) | Selenium Grid on Kubernetes, nodes from zero with KEDA, timing-balanced shards, merged Allure |
| UI & BDD | [accessibility-visual-regression](https://github.com/GeekingDEVIL/accessibility-visual-regression) | axe + keyboard + ARIA + visual baselines, every check paired with a broken twin that must fail |
| System under test | [fintech-payments-sandbox](https://github.com/GeekingDEVIL/fintech-payments-sandbox) | Payments backend built to be tested: ledger, idempotency keys, signed webhooks, fault injection |
| API & integration | [payments-api-automation](https://github.com/GeekingDEVIL/payments-api-automation) | 143 pytest tests, in-process webhook receiver, contract checks against the live OpenAPI document |
| API & integration | [contract-testing-pact](https://github.com/GeekingDEVIL/contract-testing-pact) | Consumer-driven contracts with Pact, a broker and can-i-deploy in CI, WireMock for the vendor |
| API & integration | [webhook-testing-toolkit](https://github.com/GeekingDEVIL/webhook-testing-toolkit) | TypeScript library + CLI that tests both sides of a webhook: Stripe, GitHub and Standard Webhooks signatures |
| API & integration | [api-security-testing](https://github.com/GeekingDEVIL/api-security-testing) | OWASP API Top 10 checks against a hardened target and a vulnerable twin, Schemathesis fuzzing |
| Performance & data | [k6-performance-testing](https://github.com/GeekingDEVIL/k6-performance-testing) | Seven workload models, SLOs as thresholds, baseline regression gate, Grafana dashboard |
| Performance & data | [database-testing-testcontainers](https://github.com/GeekingDEVIL/database-testing-testcontainers) | PostgreSQL ledger tests on three majors: migrations, constraints, races, query plans, reconciliation |
| AI quality | [llm-eval-harness](https://github.com/GeekingDEVIL/llm-eval-harness) | 61-case safety and accuracy eval with a regression gate, run offline in CI with fake personas |
| Process & tooling | [qa-engineering-playbook](https://github.com/GeekingDEVIL/qa-engineering-playbook) | Strategy, risk-based plan, traceability, bug reports and metrics, generated from one CSV source |
| Process & tooling | [test-automation-toolkit](https://github.com/GeekingDEVIL/test-automation-toolkit) | The same test helpers in TypeScript and Python, held equal by a golden parity file |

All repositories: <https://github.com/GeekingDEVIL?tab=repositories>

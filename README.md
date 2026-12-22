# OrangeHRM Hybrid Automation Framework

[![CI - Hybrid Automation Suite](https://github.com/geekingdevil/orangehrm-hybrid-automation-framework/actions/workflows/ci.yml/badge.svg)](https://github.com/geekingdevil/orangehrm-hybrid-automation-framework/actions/workflows/ci.yml)
[![Allure Report](https://img.shields.io/badge/Allure-report-orange?logo=qameta)](https://geekingdevil.github.io/orangehrm-hybrid-automation-framework/)
![Java](https://img.shields.io/badge/Java-21-blue?logo=openjdk)
![Selenium](https://img.shields.io/badge/Selenium-4.27-43B02A?logo=selenium&logoColor=white)
![Rest Assured](https://img.shields.io/badge/Rest%20Assured-5.5-green)
![Cucumber](https://img.shields.io/badge/Cucumber-7.20-23D96C?logo=cucumber&logoColor=white)
![TestNG](https://img.shields.io/badge/TestNG-7.10-red)

A **hybrid UI + API test automation framework** for the [OrangeHRM open-source demo](https://opensource-demo.orangehrmlive.com/web/index.php/auth/login), built to show a production-style setup end to end:

- **Selenium WebDriver 4** with a Page Object Model and Selenium Manager (no driver binaries to manage)
- **Rest Assured 5** client that authenticates against the OrangeHRM v2 API with the real login flow (CSRF token + session cookie), plus JSON-schema validation
- **Cucumber 7 / Gherkin** BDD scenarios, tagged `@ui`, `@api`, `@hybrid`, `@smoke`, `@regression`, `@negative`
- **TestNG** runner with parallel scenario execution (thread-safe `ThreadLocal` driver)
- **Allure** reporting with step annotations, request/response attachments, screenshots on failure, environment info and failure categories
- **GitHub Actions** pipeline: smoke on pull requests, full regression on `main` and nightly, Allure report with history published to GitHub Pages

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

# Drug Management API Automation (REST Assured + Java, Cucumber BDD, AI-assisted)

[![API tests](https://github.com/ThatsAjit/drug-management-restassured-java/actions/workflows/api-tests.yml/badge.svg)](https://github.com/ThatsAjit/drug-management-restassured-java/actions/workflows/api-tests.yml)

REST Assured / Cucumber-JVM / TestNG framework (Java 17, Maven) for the public **openFDA drug APIs**
(https://open.fda.gov/apis/drug/): the drug label endpoint (structured product labels searched by brand or
generic name, paging metadata, counts by route of administration) and the National Drug Code directory
(products looked up by brand, generic name or exact product NDC). No API key is needed at test-suite
request rates; responses are validated against JSON schemas.

The framework carries the same AI layer as [ai-assisted-restassured-java](https://github.com/ThatsAjit/ai-assisted-restassured-java),
built on the Anthropic Java SDK: self-healing response field paths (when an expected JSON path no longer
resolves, the value's intent, the broken path and the response body go to Claude, the proposal is verified,
cached and logged), failure triage written from the HTTP transcript, and a scenario drafter that writes
Gherkin from a plain-English requirement using only existing steps. Without an `ANTHROPIC_API_KEY` it runs
offline with a name-matching heuristic, so CI stays green.

Scenarios are written in Gherkin under `src/test/resources/features`. Step definitions call a service class
per resource and share a per-scenario `ScenarioContext` through PicoContainer. Every scenario's HTTP
transcript is attached to the Cucumber report.

Matching UI frameworks for the drug-management domain: `drug-management-selenium-java` and `drug-management-playwright-dotnet`.

## Features and scenarios (26)

| Feature (tag) | Scenario |
|---|---|
| labels (`@labels`) | Searching labels by brand name returns matching labels |
| labels | The paging metadata describes the result window |
| labels | A label carries the regulatory sections a pharmacist needs |
| labels | Searching labels by generic name works as well |
| labels | An unknown brand returns a 404 with a NOT_FOUND error |
| labels | Labels can be counted by route of administration |
| labels | The label endpoint answers within ten seconds |
| ndc (`@ndc`) | Products in the NDC directory carry well-formed codes, a dosage form and a route |
| ndc | A product can be looked up by its exact product NDC |
| ndc | Searching the NDC directory by generic name returns that ingredient |
| ndc | An unknown product NDC returns 404 |
| events (`@events`) | Reports for a drug name that drug and carry reactions |
| events | Serious reports can be filtered |
| events | Reports can be counted by reaction, most frequent first |
| events | An unknown drug has no reports |
| ai-assisted (`@ai`) | A brand name read through a legacy path is healed from the intent |
| ai-assisted | Two legacy metadata paths are healed and the values still make sense |
| ai-assisted | A healed path is cached and reused instead of being healed again |
| recalls (`@recalls`) | Class I recalls are all Class I and carry a recall number |
| recalls | Recalls can be counted by classification |
| recalls | Recalls can be counted by status |
| recalls | Recalls reported in a date window fall inside it |
| recalls | Classification and status filters combine |
| recalls | The newest recalls come first when sorted by report date |
| recalls | A recall can be fetched by its recall number |
| recalls | A recalling firm with no recalls returns 404 |

Offline, the legacy paths heal to `results[0].openfda.brand_name`, `meta.results.limit`,
`meta.results.total` and `results[0].openfda.manufacturer_name`.

## Running

Requirements: JDK 17 or newer and Maven 3.9.

```powershell
mvn test
```

By tag, with Claude, or drafting a scenario:

```powershell
mvn test "-Dcucumber.filter.tags=@ndc"
$env:ANTHROPIC_API_KEY = "<your key>"; mvn test "-Dcucumber.filter.tags=@ai"
mvn -q compile exec:java "-Dai.requirement=Labels for amoxicillin list a warnings section and an oral route"
```

| Setting | Property / env var | Default |
|---|---|---|
| Base URL | `-Dbase.url` / `BASE_URL` | `https://api.fda.gov` |
| Timeout | `-Dtimeout.seconds` / `TIMEOUT_SECONDS` | `30` |
| AI on/off, model, effort | `-Dai.enabled`, `-Dai.model`, `-Dai.effort` | `true`, `claude-opus-5-5`, `low` |

Reports: `target/cucumber-reports/cucumber.html` (transcript, self-healing log, triage and AI usage per
scenario) and `target/ai/field-heals.json`.

## Continuous integration

`.github/workflows/api-tests.yml` runs the suite on every push and pull request to `main`, passes the
`ANTHROPIC_API_KEY` secret when configured, and uploads the reports.

## Layout

```
pom.xml
src/main/java/com/pharmacy/api/
  ai/                              AiAssistant, SelfHealingFields, FailureTriage, ScenarioDrafter
  config/ConfigReader.java         config.properties + system property / env overrides
  client/ApiClient.java            base request specification (base URL, JSON, timeouts, log filter)
  client/TrafficLogFilter.java     records requests and responses for the report
  services/DrugLabelService.java   /drug/label.json searches and counts
  services/NdcService.java         /drug/ndc.json lookups
src/test/java/com/pharmacy/api/bdd/
  hooks/Hooks.java                 transcript, heal log, triage on failure, AI usage line
  steps/                           CommonSteps, DrugSteps, AiSteps
  support/ScenarioContext.java     services, last response, remembered NDC
  runners/TestRunner.java          Cucumber + TestNG runner
src/test/resources/
  features/                        labels, ndc, events, ai-assisted
  schemas/                         label-search, ndc-search
  config.properties
```

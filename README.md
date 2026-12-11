# teacher-api

Backend API for **Teacher** (https://sai359.github.io/daily-journal/). Java 21, Spring Boot 3.

## Endpoints

| Method | Path | What it does |
|---|---|---|
| GET | `/v1/welcome?lat=&lon=&tz=` | Local time, current weather (Open-Meteo) and a casual suggestion. Defaults to Edinburgh / Europe/London. |
| GET | `/v1/investments/types` | Investment kinds that have a calculator |
| POST | `/v1/investments/projections` | Project growth for one investment (returns **501** until its calculator is written) |
| GET | `/actuator/health` | Health check |

Try everything in the browser at **http://localhost:8080/swagger-ui.html** while the app runs.

Example:

```bash
curl "http://localhost:8080/v1/welcome?lat=55.95&lon=-3.19&tz=Europe/London"
```

```json
{
  "date": "2026-12-07",
  "localTime": "13:45",
  "timezone": "Europe/London",
  "partOfDay": "MIDDAY",
  "weather": { "temperatureC": 7.4, "feelsLikeC": 3.9, "condition": "RAIN", "description": "Rain",
               "isDay": true, "windKmh": 21.3, "precipitationMm": 0.6 },
  "summary": "Good afternoon. It's 13:45, raining and 7°C (feels like 4°C). Rainy afternoon. Grab some hot snacks and get one solid task done indoors."
}
```

Errors use RFC 9457 Problem Details (`application/problem+json`).

## Run locally

Needs Java 21 and Maven (or open the project in IntelliJ).

```bash
mvn spring-boot:run      # http://localhost:8080
mvn verify               # build + tests
```

Or with Docker:

```bash
docker build -t teacher-api .
docker run -p 8080:8080 teacher-api
```

## Developing

1. Install **JDK 21** and **IntelliJ IDEA Community** (Maven comes bundled).
2. Open the folder in IntelliJ → it imports `pom.xml` automatically.
3. Run `TeacherApiApplication` (green ▶) → http://localhost:8080/swagger-ui.html
4. DevTools restarts the app when you rebuild (Ctrl/Cmd+F9).
5. Before every push: `mvn verify` (or the Maven tool window → Lifecycle → verify). CI runs the same thing.

Workflow: one branch per feature → push → open a PR → CI must be green → merge.

## Investments: where your code goes

```
investments/
├── InvestmentType.java          enum of kinds: add new ones here
├── ProjectionRequest.java       validated input (BigDecimal money)
├── ProjectionResult.java        output + YearRow breakdown
├── InvestmentCalculator.java    interface each kind implements
├── InvestmentService.java       picks the calculator by type (strategy pattern)
├── InvestmentController.java    HTTP only, no maths
├── Money.java                   rounding + percent helpers
└── calculators/
    ├── LumpSumCalculator.java            TODO(you)
    ├── MonthlyContributionCalculator.java  TODO(you)
    └── FixedDepositCalculator.java       TODO(you)
```

For each calculator:
1. Work one example out by hand or in a spreadsheet.
2. Put the numbers in its test (`src/test/.../calculators/*CalculatorTest.java`) and remove `@Disabled`.
3. Write `project()` until the test passes. Stubs return HTTP 501 until then.

To add a new kind: add an enum constant + a new `@Component` class implementing `InvestmentCalculator`. The service and endpoints pick it up automatically.

Search the code for `TODO(you)` to see everything that's yours.

## Layout

```
src/main/java/io/github/sai359/teacher/
├── TeacherApiApplication.java   app + Clock bean
├── common/                        app-wide error handling (Problem Details, 501 for stubs)
├── config/CorsConfig.java        only the Teacher site + localhost may call it
├── investments/                  investment projections (see above)
├── weather/                      WeatherClient port, Open-Meteo adapter, WMO code mapping
└── welcome/                      controller → service → SuggestionEngine (pure rules)
```

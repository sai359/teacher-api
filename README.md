# teacher-api

Backend API for **Teacher** (https://sai359.github.io/daily-journal/). Java 21, Spring Boot 3.

## Endpoints

| Method | Path | What it does |
|---|---|---|
| GET | `/v1/welcome?lat=&lon=&tz=` | Local time, current weather (Open-Meteo) and a casual suggestion. Defaults to Edinburgh / Europe/London. |
| GET | `/v1/investments/types` | Investment kinds that have a calculator |
| POST | `/v1/investments/projections` | Project growth for one investment (returns **501** until its calculator is written) |
| POST | `/v1/memories` | Create a memory (note and place encrypted per user) · **auth** |
| GET | `/v1/memories?before=&limit=` | Your memories, newest first, paginated · **auth** |
| GET / DELETE | `/v1/memories/{id}` | One memory / delete it and its files · **auth** |
| POST | `/v1/memories/{id}/media` | Presigned S3 upload link (5 min) for one photo/video · **auth** |
| POST | `/v1/memories/{id}/media/{mediaId}/complete` | Verify the file arrived in S3 · **auth** |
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

## Security in one paragraph

Supabase Auth logs people in; this API verifies their JWT on every **auth** request (signature via Supabase's JWKS,
expiry, issuer, audience) and takes the user id only from the token. Every SQL query is scoped by that id, and
another user's data answers 404. Notes and places are encrypted with AES-256-GCM using a per-user data key
(envelope encryption: keys wrapped by AWS KMS, bound to the user). Media goes browser → S3 directly via presigned
URLs (type and size are signed), into a private, KMS-encrypted bucket; views use 15-minute presigned links.
Tables live in a separate `teacher` schema that Supabase's public REST API does not expose.

## Configuration (environment variables)

| Variable | What |
|---|---|
| `DATABASE_URL`, `DATABASE_USER`, `DATABASE_PASSWORD` | Postgres (the Supabase database, a dedicated role) |
| `SUPABASE_ISSUER`, `SUPABASE_JWKS_URI` | Token verification (defaults point at the Teacher project) |
| `SUPABASE_JWT_SECRET` | Only if the project still signs tokens with the legacy HS256 secret |
| `AWS_REGION`, `MEDIA_BUCKET`, `KMS_KEY_ID` | S3 bucket and KMS key |
| `CRYPTO_PROVIDER` | `kms` (default, required in production) or `local` for development |
| `LOCAL_MASTER_KEY` | base64 32-byte key, only with `CRYPTO_PROVIDER=local` |

AWS credentials come from the default chain (an IAM role on AWS, your AWS profile locally), never from config.

## Developing

1. Install **JDK 21** and **IntelliJ IDEA Community** (Maven comes bundled).
2. Open the folder in IntelliJ → it imports `pom.xml` automatically.
3. Run `TeacherApiApplication` (green ▶) → http://localhost:8080/swagger-ui.html
4. DevTools restarts the app when you rebuild (Ctrl/Cmd+F9).
5. Tests need Docker running (Testcontainers starts a real Postgres).
6. Before every push: `mvn verify` (or the Maven tool window → Lifecycle → verify). CI runs the same thing.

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

# teacher-api

Backend API for **Teacher** (https://sai359.github.io/daily-journal/). Java 21, Spring Boot 3.

## Endpoints

| Method | Path | What it does |
|---|---|---|
| GET | `/v1/welcome?lat=&lon=&tz=` | Local time, current weather (Open-Meteo) and a casual suggestion. Defaults to Edinburgh / Europe/London. |
| GET | `/actuator/health` | Health check |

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

## Layout

```
src/main/java/io/github/sai359/teacher/
├── TeacherApiApplication.java   app + Clock bean
├── config/CorsConfig.java        only the Teacher site + localhost may call it
├── weather/                      WeatherClient port, Open-Meteo adapter, WMO code mapping
└── welcome/                      controller → service → SuggestionEngine (pure rules)
```

# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

A Spring Boot 3.2.2 weather forecast API (Java 21, Maven) that aggregates data from Open-Meteo Geocoding and Infoclimat APIs. Despite the repo name "bxl-traffic-api", the actual functionality is weather/meteo forecasting.

## Build & Run Commands

```bash
# Build
mvn clean package

# Run (starts on port 8080)
mvn spring-boot:run
```

No test suite or linter is currently configured.

## Architecture

The app follows a standard Spring Boot layered architecture under `src/main/java/org/example/`:

- **`client/HttpJsonClient`** — Static HTTP client wrapper (Apache HttpClient5) with SSL bypass for dev. All external API calls go through `HttpJsonClient.get(url)`.
- **`service/MeteoService`** — Core business logic: geocodes a city name via Open-Meteo API, then fetches weather forecast from Infoclimat API. Converts Kelvin→Celsius, sorts by date.
- **`models/MeteoPoint`** — Java record: `date`, `temperatureC`, `humidite`.
- **`controller/MeteoController`** — REST endpoint: `GET /api/weather/city/{city}` (returns pre-formatted text).
- **`controller/MeteoPageController`** — Thymeleaf web UI: `GET /weather/city/` (form) and `GET /weather/city/{city}` (results).

## Key Endpoints

- REST API: `http://localhost:8080/api/weather/city/{cityName}`
- Web UI: `http://localhost:8080/weather/city/{cityName}`

## Notable Details

- `HttpJsonClient.UNSAFE_SSL_DEV = true` disables SSL certificate validation (dev-only flag).
- Infoclimat API credentials are hardcoded in `MeteoService`.
- No `application.properties` or `application.yml` exists; all config is in code.
- Thymeleaf template at `src/main/resources/templates/meteos.html`.
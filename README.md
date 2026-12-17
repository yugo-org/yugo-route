# yugo-route

Routes, stops and fares for Kathmandu bus lines.

![Java 21](https://img.shields.io/badge/Java-21-orange)
![Spring Boot 3.5](https://img.shields.io/badge/Spring_Boot-3.5-6DB33F?logo=springboot&logoColor=white)
![PostGIS](https://img.shields.io/badge/PostGIS-4169E1?logo=postgresql&logoColor=white)
![License: MIT](https://img.shields.io/badge/License-MIT-green)

`yugo-route` is the source of truth for Yugo's transit network. [yugo-trip](https://github.com/yugo-org/yugo-trip), [yugo-journey-planner](https://github.com/yugo-org/yugo-journey-planner) and [yugo-tracking](https://github.com/yugo-org/yugo-tracking) read stops and routes from it, and fares are calculated here. Flyway migrations include Kathmandu route seed data.

[Yugo overview](https://github.com/yugo-org) · [Architecture](https://github.com/yugo-org#architecture) · [Run the platform](https://github.com/yugo-org/yugo-infra)

## Architecture

```mermaid
flowchart LR
    U[Client apps] --> R[yugo-route]
    T[yugo-trip] -->|stops, fares| R
    G[yugo-routing] -->|route stops, geometry, fares| R
    K[yugo-tracking] -->|route stops| R
    R --> DB[(PostGIS)]
```

## Features

- Route, stop and route-stop management (writes require the `ADMIN` role)
- Nearest stop and nearby route lookups with PostGIS
- Flat or distance-based fares, using per-stop-pair fare segments with a per-km fallback
- 45% discount for `STUDENT`, `SENIOR` and `DISABLED` rider types
- Stop import from CSV (`routes.csv` is a sample with the expected columns)

## Tech stack

Java 21, Spring Boot 3.5, Spring Data JPA, Hibernate Spatial, PostGIS, Flyway, Spring Security, Eureka, springdoc-openapi.

## Getting started

### Prerequisites

- JDK 21 and Maven (for `yugo-commons`)
- PostgreSQL with PostGIS

### Configuration

| Variable | Default | Purpose |
|---|---|---|
| `DB_URL` | `jdbc:postgresql://.../yugodb?currentSchema=yugo_route,public` (see config) | JDBC URL |
| `DB_USERNAME` | required | Database user |
| `DB_PASSWORD` | required | Database password |
| `EUREKA_HOST` | `yugo-eureka` | Eureka host |
| `EUREKA_USER / EUREKA_PASSWORD` | set your own | Eureka credentials |

### Run

```bash
git clone https://github.com/yugo-org/yugo-commons
git clone https://github.com/yugo-org/yugo-route
(cd yugo-commons && mvn install -DskipTests)
cd yugo-route
./mvnw spring-boot:run
```

The service listens on port `8086`; Swagger UI is at `/docs`.

The Dockerfile expects the parent directory as build context, with `yugo-commons` and `yugo-route` side by side:

```bash
docker build -f yugo-route/Dockerfile -t yugo-route .
```

## API

| Method | Path | Purpose |
|---|---|---|
| GET | `/api/v1/routes`, `/api/v1/routes/{routeId}` | List and view routes |
| GET | `/api/v1/routes/nearby` | Active routes near a coordinate |
| POST/PATCH | `/api/v1/routes` | Create, update, activate, deactivate |
| GET/POST/PATCH/DELETE | `/api/v1/routes/{routeId}/stops` | Stops on a route |
| GET/POST/PATCH/DELETE | `/api/v1/stops` | Stops (`/nearest` for lookup) |
| GET | `/api/v1/fares/calculate?routeId=&fromStopId=&toStopId=&userType=` | Fare quote |
| POST | `/api/v1/import/stops` | CSV stop import (admin) |

## Project layout

```
src/main/java/com/yugo/route/
  controller/  service/  repository/  model/
  dto/  mapper/  spec/
  config/  security/
src/main/resources/
  application.yml
  db/migration/
```

## Part of Yugo

Yugo is a smart public transit platform for Kathmandu: NFC/QR fare payment and live bus tracking. See all repositories at [github.com/yugo-org](https://github.com/yugo-org).

## License

[MIT](LICENSE)

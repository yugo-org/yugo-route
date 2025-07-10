# yugo-route

Route management service for Yugo, built with Spring Boot.

## Features

- Manage and query routes, stops, and fares
- PostgreSQL database integration
- RESTful API

## Requirements

- Java 17+
- Maven 3.8+
- PostgreSQL

## Setup

1. Clone the repository:
```
git clone https://github.com/your-org/yugo-route.git
cd yugo-route
```

2. Configure your database in `src/main/resources/application.properties`:
   ```
spring.datasource.url=jdbc:postgresql://localhost:5432/yugo
spring.datasource.username=youruser
spring.datasource.password=yourpassword
   ```

3. Build and run:
```
mvn clean install
mvn spring-boot:run
```

## API Endpoints

### Route Controller
| Method | Endpoint           | Description                | Request Body           | Response         |
|--------|--------------------|----------------------------|-----------------------|------------------|
| GET    | `/api/routes`      | List all routes            | -                     | List<Route>      |
| POST   | `/api/routes`      | Create a new route         | CreateRouteRequest    | Route            |

### Stop Controller
| Method | Endpoint                   | Description                        | Request Params / Body         | Response         |
|--------|----------------------------|------------------------------------|------------------------------|------------------|
| GET    | `/api/stops`               | List all stops                     | -                            | List<Stop>       |
| GET    | `/api/stops/nearest`       | Find nearest stop                  | lat, lon, [routeId] (query)  | Stop             |

### Route Stop Controller
| Method | Endpoint                              | Description                        | Request Body                | Response         |
|--------|---------------------------------------|------------------------------------|-----------------------------|------------------|
| GET    | `/api/routes/{routeId}/stops`         | List stops for a route             | -                           | List<RouteStop>  |
| POST   | `/api/routes/{routeId}/stops`         | Add stop to a route                | AddStopToRouteRequest       | RouteStop        |

### Fare Controller
| Method | Endpoint                   | Description                        | Request Params (query)       | Response         |
|--------|----------------------------|------------------------------------|------------------------------|------------------|
| GET    | `/api/fares/calculate`     | Calculate fare between two stops   | routeId, fromStopId, toStopId| FareCalculation  |

### Import Controller
| Method | Endpoint                   | Description                        | Request Body                 | Response         |
|--------|----------------------------|------------------------------------|------------------------------|------------------|
| POST   | `/api/admin/import/stops`  | Import stops from CSV              | CSV data (raw string)        | ImportResult     |

_Replace DTO/model names with your actual classes as needed._

### Example Request

```bash
curl -X POST http://localhost:8080/api/routes \
  -H "Content-Type: application/json" \
  -d '{"name": "Route 1", "start": "A", "end": "B"}'
```

## Development

- Use `mvn test` to run tests.
- Use `mvn spring-boot:run` to start the application.

## License

MIT

---

_This README is now updated to reflect the actual API endpoints. For further details, review your controller classes._

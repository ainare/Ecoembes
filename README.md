# Ecoembes — Teamwork 2

Software Design · Team E10

## Requirements

- JDK 21
- Eclipse IDE with Buildship (Gradle Integration)
- Gradle Wrapper 9.8.2
- Spring Boot 4.1.2
- Springdoc 3.2.0

## Project Structure

The repository contains three independent Gradle projects:

| Project | Main class | Port | Storage |
|---|---|---|---|
| EcoembesServer | `com.ecoembes.EcoembesApplication` | 8080 (HTTP) | H2 |
| PlasSBServer | `com.plassb.PlasSbApplication` | 8082 (HTTP) | H2 |
| ContSocketServer | `com.contsocket.ContSocketApplication` | 8081 (TCP) | In memory |

Each project has its own source code, dependencies and Gradle configuration.

## Installation and Execution

1. Clone or download the repository.
2. Configure JDK 21 in Eclipse.
3. Import each server using **File > Import > Gradle > Existing Gradle Project**.
4. Run the main classes in the following order:
   - PlasSBServer
   - ContSocketServer
   - EcoembesServer

Keep all three servers running during testing.

## Build

Run the following command from each server's directory:

`.\gradlew.bat clean build --warning-mode all`

Alternatively, the servers can be started using the Gradle `bootRun` task for EcoembesServer and PlasSBServer, and the `run` task for ContSocketServer.

## REST API

- Base URL: http://localhost:8080
- Swagger UI: http://localhost:8080/swagger-ui/index.html

| Method | Endpoint | Description |
|---|---|---|
| POST | `/login` | Authenticate an employee |
| POST | `/logout` | Invalidate the session |
| POST | `/dumpsters` | Register a dumpster |
| PUT | `/dumpsters/{id}` | Register or update a reading |
| GET | `/dumpsters/{id}/usage` | Retrieve reading history |
| GET | `/dumpsters/status` | Retrieve dumpster status by postcode |
| GET | `/plants/{id}/capacity` | Check plant capacity |
| POST | `/assignments` | Assign dumpsters to a plant |
| POST | `/assignments/{id}/confirm` | Retry a pending assignment |

### Test Credentials

- Email: `empleado@ecoembes.com`
- Password: `123456`

Protected endpoints require an `Authorization: Bearer <token>` header containing the token returned by the login operation.

## Persistence

EcoembesServer and PlasSBServer use H2 databases stored in their respective `data/` directories. ContSocketServer stores its data in memory.

## Design Patterns

- Data Access Object (DAO)
- Service Gateway
- Factory

## Documentation

The TW2 documentation includes the external API specifications, UML class diagram, sequence diagram and functional validation performed using Postman.

GitHub repository: https://github.com/ainare/Ecoembes

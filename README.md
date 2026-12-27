# Order Management — Java DevOps Training

Demo Spring Boot REST API for managing customer orders. This is the starter
baseline for Day 2 (Git and GitHub), designed to be reused for Docker, CI/CD,
Kubernetes and Helm labs.

## Technology

- JDK 17 (or compatible newer JDK)
- Spring Boot 3.5.16
- Maven 3.6.3+
- Spring Data JPA, embedded H2 database, Actuator
- PostgreSQL JDBC driver included for later Docker Compose labs

H2 stores data in memory. Orders disappear when the application stops. No
external database is needed for Git labs. Authentication and production order
state transitions are intentionally omitted; use locally with synthetic data.

## Architecture

Client -> REST Controller -> OrderService -> OrderRepository -> H2 database

## Start

Install Java and Maven, extract this folder, and open a terminal in it.
Use the same commands on macOS, Windows PowerShell or WSL2:

    java -version
    mvn -version
    mvn clean test
    mvn clean package
    java -jar target/order-management.jar

Or run directly with:

    mvn spring-boot:run

Keep the server running and use another terminal for requests.
Open http://localhost:8080/actuator/health (expected: UP).
If port 8080 is occupied, stop the other process or run
`java -jar target/order-management.jar --server.port=8081` and adjust the URLs.

## REST API

| Method | Path | Result |
|---|---|---|
| POST | /api/orders | Create order (201) |
| GET | /api/orders | List orders (200) |
| GET | /api/orders/{id} | Get a single order (200/404) |
| PATCH | /api/orders/{id}/status | Change status (200/404) |
| DELETE | /api/orders/{id} | Delete order (204/404) |
| GET | /actuator/health | Health check (200) |

Status values: PLACED, CONFIRMED, SHIPPED, CANCELLED.

### Test using curl (Mac/WSL2)

    curl http://localhost:8080/actuator/health
    curl -i -X POST http://localhost:8080/api/orders -H 'Content-Type: application/json' -d @examples/create-order.json
    curl http://localhost:8080/api/orders
    curl http://localhost:8080/api/orders/1
    curl -i -X PATCH http://localhost:8080/api/orders/1/status -H 'Content-Type: application/json' -d @examples/update-status.json
    curl -i -X DELETE http://localhost:8080/api/orders/1

### Windows PowerShell

    curl.exe http://localhost:8080/actuator/health
    curl.exe -i -X POST http://localhost:8080/api/orders -H "Content-Type: application/json" --data-binary "@examples/create-order.json"
    curl.exe http://localhost:8080/api/orders
    curl.exe http://localhost:8080/api/orders/1
    curl.exe -i -X PATCH http://localhost:8080/api/orders/1/status -H "Content-Type: application/json" --data-binary "@examples/update-status.json"
    curl.exe -i -X DELETE http://localhost:8080/api/orders/1

Substitute the returned ID for 1 if this is not the first order.
Expected creation response (example):

    {"id":1,"customerName":"Ravi","productName":"Keyboard","quantity":2,"unitPrice":750.00,"status":"PLACED","totalAmount":1500.00}

## Git training

The archive intentionally has no .git directory or commit history.
See [Day 2 Git lab](docs/GIT-LAB.md) for initial commits, branching, conflicts,
remote operations, pull requests, GitFlow, trunk-based development and assignments.

## Next training days

Day 3: Build the JAR into a Docker image and run it on port 8080.
Day 4: Introduce PostgreSQL with external configuration and persistent volume.
Day 5: Add GitHub Actions for Maven tests, JAR packaging and image builds.
Days 8–12: Reuse the same containerized application in Kubernetes and Helm.

Official build prerequisites: https://docs.spring.io/spring-boot/3.5/system-requirements.html
This is an educational project, not a production-ready service.
printf '\nThe service supports customer order tracking.\n' >> README.md
printf '\nThe application provides REST APIs for customer orders.\n' >> README.md

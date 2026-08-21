# Employee Management System

A layered CRUD REST API built with **Spring Boot 3, Spring Data JPA (Hibernate), and MySQL**.
This is Phase 2 of a portfolio roadmap — a monolith that demonstrates production-style
architecture (DTOs, service layer, global exception handling, validation, pagination, tests,
API docs) before splitting it into microservices in Phase 3.

## Tech Stack

- Java 21
- Spring Boot 3.3 (Web, Data JPA, Validation, Actuator)
- Hibernate (via Spring Data JPA)
- MySQL 8
- Lombok
- springdoc-openapi (Swagger UI)
- JUnit 5 + Mockito + AssertJ (unit tests)
- H2 (in-memory DB, used only for integration tests)
- Docker Compose (for local MySQL)

## Architecture

```
Client
  │
  ▼
Controller  (REST endpoints, input validation)
  │
  ▼
Service     (business logic, transactions)
  │
  ▼
Repository  (Spring Data JPA)
  │
  ▼
MySQL (Hibernate-managed schema)
```

Entities are never exposed directly through the API — Controllers only ever see DTOs
(`EmployeeRequestDTO`, `EmployeeResponseDTO`, `DepartmentDTO`). This is deliberate:
it decouples your API contract from your database schema.

**Relationship:** `Department` (1) → (many) `Employee`, modeled with `@OneToMany` /
`@ManyToOne` and lazy fetching to avoid the N+1 query problem.

## How to run locally

### 1. Start MySQL
```bash
docker compose up -d
```
This starts MySQL 8 on `localhost:3306` and auto-creates the `employee_management_db` schema.

### 2. Run the app
Open the project in IntelliJ (File → Open → select this folder) and run
`EmployeeManagementApplication`, **or** from the command line (requires Maven installed):
```bash
mvn spring-boot:run
```
On startup, Hibernate (`ddl-auto: update`) will create the `employees` and `departments`
tables automatically. The app starts on **http://localhost:8080**.

### 3. Explore the API
- Swagger UI: http://localhost:8080/swagger-ui.html
- Health check: http://localhost:8080/actuator/health

### 4. Run the tests
```bash
mvn test
```
Tests run against an **in-memory H2 database** (see `application-test.yml`) — no MySQL
required to run the test suite. Includes:
- `EmployeeServiceImplTest` — pure unit tests with mocked repositories (Mockito)
- `EmployeeControllerIntegrationTest` — full-stack tests via `@SpringBootTest` + `MockMvc`

## API Endpoints

### Departments
| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/v1/departments` | Create a department |
| GET | `/api/v1/departments` | List all departments |
| GET | `/api/v1/departments/{id}` | Get one department |
| PUT | `/api/v1/departments/{id}` | Update a department |
| DELETE | `/api/v1/departments/{id}` | Delete a department (fails if it has employees) |

### Employees
| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/v1/employees` | Create an employee |
| GET | `/api/v1/employees?page=0&size=10&sort=lastName,asc` | List employees, paginated & sortable |
| GET | `/api/v1/employees/{id}` | Get one employee |
| GET | `/api/v1/employees/department/{departmentId}` | List employees in a department |
| GET | `/api/v1/employees/search?lastName=rao` | Search by last name (partial match) |
| PUT | `/api/v1/employees/{id}` | Update an employee |
| DELETE | `/api/v1/employees/{id}` | Delete an employee |

### Sample request — create a department
```bash
curl -X POST http://localhost:8080/api/v1/departments \
  -H "Content-Type: application/json" \
  -d '{"name": "Engineering", "description": "Builds the product"}'
```

### Sample request — create an employee
```bash
curl -X POST http://localhost:8080/api/v1/employees \
  -H "Content-Type: application/json" \
  -d '{
        "firstName": "Asha",
        "lastName": "Rao",
        "email": "asha.rao@example.com",
        "phoneNumber": "9876543210",
        "dateOfJoining": "2023-06-01",
        "salary": 75000.00,
        "departmentId": 1
      }'
```

### Error response shape
Every error returns a consistent JSON body:
```json
{
  "timestamp": "2026-08-13T10:15:30",
  "status": 404,
  "error": "Not Found",
  "message": "Employee not found with id: 999",
  "path": "/api/v1/employees/999"
}
```

## Production notes (what's deliberately simplified here)

- `ddl-auto: update` is fine for local dev, but a real production service should use
  **Flyway or Liquibase** migrations instead — planned for the Phase 4 polish step.
- No authentication yet — Spring Security + JWT is added at the API Gateway level once
  this evolves into the microservices version (Phase 3).
- Mapping between entities and DTOs is done manually for clarity; MapStruct is a good
  upgrade once the DTOs grow.

## What I learned building this
*(Fill this in yourself before publishing — recruiters specifically look for this.
A couple of sentences on a real bug you hit and how you fixed it is worth more than
a perfect-looking repo with no story.)*

## Next step in the roadmap
This monolith becomes the seed for **Phase 3: E-Commerce Microservices System** — the
`Employee`/`Department` domain gets replaced with `Product`/`Order`/`Inventory` services
that talk to each other via REST + Kafka, behind an API Gateway with service discovery.

# Employee Management System - Protfolio

A layered CRUD REST API built with Spring Boot 3, Spring Data JPA (Hibernate) and MySQL.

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
- `EmployeeServiceIntegrationTest` — unit tests with mocked repositories (Mockito)
- `EmployeeControllerIntegrationTest` — `@SpringBootTest` + `MockMvc`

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


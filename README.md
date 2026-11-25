# Job Application Tracker API

A REST API for tracking job applications through the hiring pipeline. Users register, log in, and manage their own applications, with filtering, search, pagination and a status dashboard.

## Features

- User registration and login with JWT authentication (passwords stored as BCrypt hashes)
- Full CRUD for job applications, with each user seeing only their own data
- Status pipeline: `SAVED`, `APPLIED`, `ONLINE_ASSESSMENT`, `INTERVIEW`, `OFFER`, `REJECTED`
- Search by company or role, filter by status, sorting and pagination
- Dashboard endpoint with totals, counts per status and applications in the last 7 days
- Request validation with clear error messages, and a global exception handler
- Interactive API docs with Swagger UI
- Unit tests with JUnit 5 and Mockito

## Tech stack

- Java 17, Spring Boot 4
- Spring Web, Spring Data JPA (Hibernate), Spring Security, Bean Validation
- MySQL
- JWT with jjwt
- springdoc-openapi (Swagger UI)
- Lombok, Maven
- JUnit 5, Mockito, AssertJ

## Getting started

### Prerequisites

- JDK 17 or newer
- MySQL 8.0 or newer, running on port 3306

### Setup

1. Clone the repository.
2. Copy `.env.example` to `.env` and fill in your values:
   ```
   DB_URL=jdbc:mysql://localhost:3306/jobtracker?createDatabaseIfNotExist=true
   DB_USERNAME=root
   DB_PASSWORD=your-mysql-password
   JWT_SECRET=a-random-string-of-at-least-40-characters
   ```
3. Start the app:
   ```
   ./mvnw spring-boot:run
   ```
   On Windows use `mvnw.cmd spring-boot:run`.
4. Open Swagger UI at http://localhost:8080/swagger-ui/index.html

The database tables are created automatically on first start.

### Using the API

1. Register with `POST /auth/register`.
2. Log in with `POST /auth/login` and copy the `token` from the response.
3. In Swagger UI, click **Authorize** and paste the token. All other endpoints need it.

## Endpoints

| Method | Path | Description |
| --- | --- | --- |
| POST | `/auth/register` | Create an account |
| POST | `/auth/login` | Log in and receive a JWT |
| GET | `/applications` | List your applications. Query params: `status`, `search`, `page`, `size`, `sortBy`, `direction` |
| GET | `/applications/{id}` | Get one application |
| POST | `/applications` | Create an application |
| PUT | `/applications/{id}` | Update an application |
| DELETE | `/applications/{id}` | Delete an application |
| GET | `/dashboard` | Totals, counts per status, applications in the last 7 days |

Example request body for creating an application:

```json
{
  "company": "TCS",
  "role": "Developer",
  "status": "APPLIED",
  "appliedDate": "2026-10-20"
}
```

## Running the tests

```
./mvnw test
```

The service and JWT tests run without a database. The Spring context test needs MySQL running and a valid `.env`.

## Project structure

```
controller   REST endpoints
service      business logic
repository   Spring Data JPA repositories
entity       JPA entities
dto          request and response objects
security     JWT service and authentication filter
config       security and OpenAPI configuration
exception    custom exceptions and global error handler
```

## Roadmap

- Docker setup and cloud deployment
- Status change history
- Frontend
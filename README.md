# Hotel Management System (HMS)

Enterprise-grade Hotel Management System built with Spring Boot 3 and Java 21.

## Tech Stack

- **Java 21**
- **Spring Boot 3.2.0**
- **Spring Security** (JWT-based stateless authentication)
- **Spring Data JPA**
- **PostgreSQL**
- **Flyway** (database migrations)
- **Maven**

## Project Structure

```
com.hms
├── api/              # REST Controllers
├── domain/           # JPA Entities (User, Role)
├── repository/       # Spring Data JPA Repositories
├── service/          # Business logic layer
├── security/         # JWT authentication & UserDetailsService
├── config/           # Security & application configuration
└── dto/              # Data Transfer Objects
```

## Getting Started

### Prerequisites

- Java 21
- Maven 3.8+
- PostgreSQL 14+

### Running the Application

```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

### Health Check

```bash
curl http://localhost:8080/api/health
```

### Authentication

**Login:**
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email": "user@example.com", "password": "password"}'
```

**Authenticated Request:**
```bash
curl http://localhost:8080/api/protected \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

## Development Progress

### Day 1 ✅
- Spring Boot project initialized
- Domain-based package structure created
- Health endpoint implemented (`/api/health`)
- PostgreSQL configuration prepared

### Day 2 ✅
- User and Role JPA entities with many-to-many relationship
- JPA repositories (UserRepository, RoleRepository)
- Flyway migration (`V1__create_user_and_role_tables.sql`)
- Basic service layer for User and Role

### Day 3 ✅
- Spring Security configuration (stateless JWT)
- JWT utility class (token generation & validation)
- Custom UserDetailsService
- JWT authentication filter
- Login endpoint (`/api/auth/login`)
- BCrypt password hashing

## Next Steps

- Role-based authorization (@PreAuthorize)
- User registration endpoint
- JWT refresh token mechanism
- Department-specific modules (Front Desk, Housekeeping, etc.)

# Hotel Management System (HMS)

Enterprise-grade Hotel Management System built with Spring Boot 3 and Java 21.

## Tech Stack

- **Java 21**
- **Spring Boot 3.2.0**
- **Maven**
- **PostgreSQL** (configured, not yet connected)

## Project Structure

```
com.hms
├── api/              # REST Controllers
├── domain/           # Domain models and entities (future)
├── service/          # Business logic layer (future)
├── repository/       # Data access layer (future)
├── config/           # Configuration classes (future)
└── dto/              # Data Transfer Objects (future)
```

## Getting Started

### Prerequisites

- Java 21
- Maven 3.8+
- PostgreSQL (optional for Day 1)

### Running the Application

```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

### Health Check

```bash
curl http://localhost:8080/api/health
```

## Day 1 Status

✅ Spring Boot project initialized  
✅ Domain-based package structure created  
✅ Health endpoint implemented (`/api/health`)  
✅ PostgreSQL configuration prepared in `application.yml`

## Next Steps

- Database connection setup
- Domain model design
- API endpoints for core hotel operations
- Authentication and authorization

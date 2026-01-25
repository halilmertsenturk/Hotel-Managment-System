# Hotel Management System (HMS)

Enterprise-grade Hotel Management System built with Spring Boot 3 and Java 21. A comprehensive backend solution for managing hotels, rooms, guests, and reservations with role-based access control and JWT authentication.

## 🎯 Project Overview

This is a production-ready, portfolio-quality backend application that demonstrates enterprise-level software development practices. The system provides a complete REST API for hotel management operations including:

- **Hotel Management**: Create, read, update, and delete hotel properties
- **Room Management**: Manage hotel rooms with availability tracking
- **Guest Management**: Maintain guest profiles and information
- **Reservation Management**: Handle bookings with overlap prevention and date validation
- **Authentication & Authorization**: JWT-based stateless authentication with role-based access control

## 🛠️ Tech Stack

- **Java 21** - Modern Java features and performance
- **Spring Boot 3.2.0** - Enterprise application framework
- **Spring Security** - JWT-based stateless authentication
- **Spring Data JPA** - Database abstraction layer
- **PostgreSQL** - Relational database
- **Flyway** - Database migration tool
- **Swagger/OpenAPI** - API documentation
- **Maven** - Dependency management and build tool

## 📐 Architecture

The project follows **Clean Architecture** principles with clear separation of concerns:

```
com.hms
├── api/              # REST Controllers (Presentation Layer)
├── service/          # Business Logic Layer
├── repository/       # Data Access Layer (Spring Data JPA)
├── domain/           # Domain Models (Entities)
├── dto/              # Data Transfer Objects
├── security/         # Security Configuration (JWT, UserDetailsService)
├── config/           # Application Configuration
└── exception/        # Exception Handling
```

### Key Architectural Decisions

1. **Layered Architecture**: Clear separation between API, Service, and Repository layers
2. **DTO Pattern**: Entities are never exposed directly; DTOs handle all API communication
3. **Exception Handling**: Global exception handler provides consistent error responses
4. **Stateless Authentication**: JWT tokens for scalable, stateless authentication
5. **Database Migrations**: Flyway ensures version-controlled database schema

## 🔐 Security & Authorization

### Authentication
- JWT-based stateless authentication
- BCrypt password hashing
- Token expiration: 24 hours (configurable)

### Role-Based Access Control

| Role | Permissions |
|------|------------|
| **ADMIN** | Full access to all endpoints |
| **STAFF** | Room & reservation management, read access to all resources |
| **USER** | Create/view own reservations, read access to hotels/rooms |

### Endpoint Security

- **Public**: `/api/health`, `/api/auth/login`
- **Authenticated**: All other endpoints require valid JWT token
- **Role-Specific**: Use `@PreAuthorize` annotations for fine-grained control

## 📚 Main API Endpoints

### Authentication
- `POST /api/auth/login` - Login and receive JWT token

### Hotels
- `GET /api/hotels` - List all hotels (paginated)
- `GET /api/hotels/{id}` - Get hotel by ID
- `POST /api/hotels` - Create hotel (ADMIN, STAFF)
- `PUT /api/hotels/{id}` - Update hotel (ADMIN, STAFF)
- `DELETE /api/hotels/{id}` - Delete hotel (ADMIN, STAFF)

### Rooms
- `GET /api/rooms` - List all rooms (paginated)
- `GET /api/rooms/{id}` - Get room by ID
- `GET /api/rooms/hotel/{hotelId}` - Get rooms by hotel (paginated)
- `GET /api/rooms/available?hotelId=&checkIn=&checkOut=` - Find available rooms
- `POST /api/rooms` - Create room (ADMIN, STAFF)
- `PUT /api/rooms/{id}` - Update room (ADMIN, STAFF)
- `DELETE /api/rooms/{id}` - Delete room (ADMIN, STAFF)

### Guests
- `GET /api/guests` - List all guests (paginated, searchable)
- `GET /api/guests/{id}` - Get guest by ID
- `GET /api/guests/email/{email}` - Get guest by email
- `POST /api/guests` - Create guest (ADMIN, STAFF)
- `PUT /api/guests/{id}` - Update guest (ADMIN, STAFF)
- `DELETE /api/guests/{id}` - Delete guest (ADMIN, STAFF)

### Reservations
- `GET /api/reservations` - List all reservations (ADMIN, STAFF, paginated)
- `GET /api/reservations/{id}` - Get reservation by ID
- `GET /api/reservations/guest/{guestId}` - Get reservations by guest
- `GET /api/reservations/hotel/{hotelId}` - Get reservations by hotel (ADMIN, STAFF)
- `POST /api/reservations` - Create reservation (all authenticated users)
- `PUT /api/reservations/{id}` - Update reservation (ADMIN, STAFF)
- `PUT /api/reservations/{id}/confirm` - Confirm reservation (ADMIN, STAFF)
- `PUT /api/reservations/{id}/cancel` - Cancel reservation
- `DELETE /api/reservations/{id}` - Delete reservation (ADMIN, STAFF)

## 🚀 Getting Started

### Prerequisites

- **Java 21** or higher
- **Maven 3.8+**
- **PostgreSQL 14+**
- **IDE** (IntelliJ IDEA, Eclipse, or VS Code recommended)

### Database Setup

1. Create PostgreSQL database:
```sql
CREATE DATABASE hms_db;
CREATE USER hms_user WITH PASSWORD 'hms_password';
GRANT ALL PRIVILEGES ON DATABASE hms_db TO hms_user;
```

2. Update `application.yml` with your database credentials if needed:
```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/hms_db
    username: hms_user
    password: hms_password
```

### Running the Application

1. **Clone the repository** (if applicable)

2. **Build the project**:
```bash
mvn clean install
```

3. **Run the application**:
```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

### Verify Installation

1. **Health Check**:
```bash
curl http://localhost:8080/api/health
```

2. **API Documentation**:
   - Swagger UI: `http://localhost:8080/swagger-ui.html`
   - OpenAPI JSON: `http://localhost:8080/api-docs`

## 📖 Usage Examples

### 1. Login
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "admin@hms.com",
    "password": "password123"
  }'
```

Response:
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "email": "admin@hms.com",
  "type": "Bearer"
}
```

### 2. Create Hotel (with JWT)
```bash
curl -X POST http://localhost:8080/api/hotels \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Grand Hotel",
    "address": "123 Main Street",
    "city": "Istanbul",
    "country": "Turkey",
    "phone": "+90-212-555-1234",
    "email": "info@grandhotel.com"
  }'
```

### 3. Find Available Rooms
```bash
curl "http://localhost:8080/api/rooms/available?hotelId=1&checkIn=2024-06-01&checkOut=2024-06-05" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

### 4. Create Reservation
```bash
curl -X POST http://localhost:8080/api/reservations \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "roomId": 1,
    "guestId": 1,
    "checkInDate": "2024-06-01",
    "checkOutDate": "2024-06-05"
  }'
```

## 🗄️ Database Schema

The application uses Flyway for database migrations. Key tables:

- **users** - System users (staff/admin)
- **roles** - User roles (ADMIN, STAFF, USER)
- **hotels** - Hotel properties
- **rooms** - Hotel rooms
- **guests** - Guest profiles
- **reservations** - Room reservations

All migrations are located in `src/main/resources/db/migration/`

## 🔧 Configuration

### Environment Variables

- `DB_USERNAME` - PostgreSQL username (default: hms_user)
- `DB_PASSWORD` - PostgreSQL password (default: hms_password)
- `JWT_SECRET` - JWT signing secret (default: development secret)
- `JWT_EXPIRATION_MS` - Token expiration in milliseconds (default: 86400000 = 24 hours)

### Application Properties

Key configurations in `application.yml`:
- Database connection settings
- JPA/Hibernate settings
- JWT configuration
- Swagger/OpenAPI settings

## 🧪 Testing

Run tests with:
```bash
mvn test
```

## 📝 API Documentation

Interactive API documentation is available via Swagger UI:
- **URL**: `http://localhost:8080/swagger-ui.html`
- **Features**: 
  - Try out endpoints directly
  - View request/response schemas
  - JWT token authentication support

## 🏗️ Development Progress

### ✅ Completed Features

- [x] User authentication with JWT
- [x] Role-based authorization (ADMIN, STAFF, USER)
- [x] Hotel management (CRUD)
- [x] Room management (CRUD)
- [x] Guest management (CRUD)
- [x] Reservation management (CRUD)
- [x] Room availability checking
- [x] Overlap prevention for reservations
- [x] Date validation
- [x] Pagination and sorting
- [x] Global exception handling
- [x] DTO-based API
- [x] Swagger/OpenAPI documentation
- [x] Database migrations with Flyway

### 🔮 Future Enhancements

- [ ] Refresh token mechanism
- [ ] Email notifications
- [ ] Payment processing integration
- [ ] Reporting and analytics
- [ ] Multi-hotel support with tenant isolation
- [ ] Room amenities and features
- [ ] Guest loyalty programs
- [ ] Advanced search and filtering

## 📄 License

This project is licensed under the MIT License.

## 👤 Author

Built as a portfolio project demonstrating enterprise-level backend development skills.

## 🙏 Acknowledgments

- Spring Boot team for the excellent framework
- PostgreSQL community
- All open-source contributors

---

**Note**: This is a portfolio project. For production use, ensure proper security configurations, environment variable management, and comprehensive testing.

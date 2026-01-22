# Package Structure Explanation

## Domain-Based Architecture

The project follows a **domain-driven design** approach with clear separation of concerns, suitable for enterprise hotel management systems.

### Package Structure

```
com.hms
├── api/              # REST Controllers
│   └── HealthController.java
│
├── domain/           # Domain models and entities
│   └── (Future: Guest, Room, Reservation, etc.)
│
├── service/          # Business logic layer
│   └── (Future: GuestService, RoomService, ReservationService, etc.)
│
├── repository/       # Data access layer (JPA repositories)
│   └── (Future: GuestRepository, RoomRepository, etc.)
│
├── config/           # Configuration classes
│   └── (Future: DatabaseConfig, SecurityConfig, etc.)
│
└── dto/              # Data Transfer Objects
    └── (Future: GuestDTO, RoomDTO, ReservationDTO, etc.)
```

### Design Principles

1. **Separation of Concerns**: Each layer has a single responsibility
2. **Scalability**: Easy to add new domains (e.g., `domain.guest`, `domain.room`)
3. **Testability**: Clear boundaries make unit and integration testing easier
4. **Enterprise-Ready**: Structure mirrors industry standards (Opera/Electra patterns)

### Future Domain Modules

As the system grows, domains can be organized as:
- `domain.guest` - Guest management
- `domain.room` - Room inventory and types
- `domain.reservation` - Booking management
- `domain.payment` - Payment processing
- `domain.reporting` - Reports and analytics

This structure allows for:
- Independent development of features
- Clear ownership boundaries
- Easy navigation for new developers
- Gradual feature addition through small commits

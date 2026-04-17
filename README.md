# EventHub

Secure Event Management System built with Spring Boot, Spring Security, Spring Data JPA, and JWT.

## Features

- Role-based access control: `USER` and `ADMIN`
- JWT authentication for stateless REST APIs
- Event creation, update, deletion for admins
- Event browsing and ticket booking for authenticated users
- H2 in-memory database for development
- Data seeding with sample admin and initial events

## Run

1. Open the project in your IDE.
2. Build with Maven:
   ```bash
   mvn clean install
   ```
3. Run the application:
   ```bash
   mvn spring-boot:run
   ```

## Default credentials

- Username: `admin`
- Password: `admin123`

## API Endpoints

- `POST /api/auth/signup` - register a user
- `POST /api/auth/signin` - login and get JWT token
- `GET /api/events` - list events
- `GET /api/events/{id}` - get event details
- `POST /api/bookings` - book tickets for an event
- `GET /api/bookings` - view user bookings
- `POST /api/admin/events` - create event (admin only)
- `PUT /api/admin/events/{id}` - update event (admin only)
- `DELETE /api/admin/events/{id}` - delete event (admin only)

## Notes

- Open `http://localhost:8080/h2-console` to inspect the in-memory database.
- Use the `Authorization: Bearer <token>` header for protected routes.

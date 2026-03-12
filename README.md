# Airlines Backend (Java + MySQL)

## 1) Create database and table
Current backend expects your existing database:

- Database: `flight_booking_db`
- Admin login comes from table `admins`

Run this SQL in MySQL only for the extra contact table:

```sql
SOURCE db/schema.sql;
```

For full demo/testing data, also run:

```sql
SOURCE db/seed.sql;
```

Or copy-paste the file content from `db/schema.sql`.

## 2) Configure DB credentials
Edit `src/main/resources/application.properties`:

- `spring.datasource.url`
- `spring.datasource.username`
- `spring.datasource.password`

Current configured values:

- DB username: `root`
- DB password: `9876`
- Admin portal login username: `admin`
- Admin portal login password: `admin123`

## 3) Run backend
From `backend/`:

```bash
mvn spring-boot:run
```

After startup, frontend pages are also served by Spring Boot:

- `http://localhost:8080/`
- `http://localhost:8080/home.html`
- `http://localhost:8080/flight.html`
- `http://localhost:8080/admin.html`
- `http://localhost:8080/login.html`
- `http://localhost:8080/dashboard.html`

API endpoint:

- `POST http://localhost:8080/api/contact`
- JSON body:

```json
{
  "name": "Kajal",
  "email": "kajal@example.com",
  "phone": "9876543210",
  "message": "Need fare details"
}
```

## 4) Frontend
`home.html` is already connected to this API with `fetch()` on contact form submit.

`admin.html` works as admin portal:

- `POST http://localhost:8080/api/admin/login`
- `GET http://localhost:8080/api/admin/messages` (Bearer token required)
- `GET http://localhost:8080/api/admin/bookings` (Bearer token required)
- `GET http://localhost:8080/api/admin/flights` (Bearer token required)
- `GET http://localhost:8080/api/admin/stats` (Bearer token required)
- `POST http://localhost:8080/api/admin/flights` (Bearer token required)

User auth APIs:

- `POST http://localhost:8080/api/users/signup`
- `POST http://localhost:8080/api/users/login`
- `GET http://localhost:8080/api/users/me` (Bearer token required)
- `GET http://localhost:8080/api/users/my-bookings` (Bearer token required)

Demo credentials/data after `seed.sql`:

- Admin login: `admin / admin123`
- User login 1: `kajal@example.com / 1234`
- User login 2: `rahul@example.com / 1234`
- Sample routes:
  - `Delhi -> Mumbai` on `2026-03-20`
  - `Bengaluru -> Kolkata` on `2026-03-22`
  - `Lucknow -> Goa` on `2026-03-25`

New flight booking API:

- `GET http://localhost:8080/api/flights?source=Delhi&destination=Mumbai&date=2026-02-20`
- `POST http://localhost:8080/api/bookings`
- `POST http://localhost:8080/api/flight-requests`
- JSON body:

```json
{
  "flightId": 1,
  "passengerName": "Kajal Sharma",
  "passengerEmail": "kajal@example.com",
  "passengerPhone": "9876543210",
  "seatClass": "Economy"
}
```

Important: your current schema already has `users`, `admins`, `flights`, `bookings`. This backend uses those tables directly and only adds `contact_messages`.

If a user searches a route/date and no flight exists, they can send a flight request. Super admin can view it in the `Flight Requests` tab and create a matching flight.

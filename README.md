# LabLedger

A medium-sized, portfolio-quality full-stack **Laboratory Management and Sample Tracking System**.
Lab staff register patients, track specimens from collection through result approval, manage the
test catalog, and keep an eye on reagent stock — all behind role-based access control.

## Tech stack

| Layer          | Technology                                              |
|----------------|----------------------------------------------------------|
| Frontend       | Dart + Flutter Web                                        |
| Backend        | Java 21 + Spring Boot 3.3                                  |
| Database       | PostgreSQL 16                                              |
| ORM            | Spring Data JPA / Hibernate, Flyway migrations             |
| Auth           | Spring Security + JWT (stateless)                           |
| Testing        | JUnit 5, Mockito, AssertJ, Flutter `flutter_test`            |
| API docs       | springdoc-openapi (Swagger UI)                               |
| Reports        | OpenPDF (PDF lab reports with Code128 barcode)                |
| Deployment     | Docker Compose (Postgres + Spring Boot + Nginx/Flutter Web)     |

## Architecture

```
┌─────────────────┐        REST/JSON + JWT        ┌───────────────────────┐        ┌──────────────┐
│ Flutter Web SPA │ <───────────────────────────> │ Spring Boot REST API  │ <────> │ PostgreSQL   │
│ (nginx, :8081)  │                                │ (:8080)               │        │ (:5432)      │
└─────────────────┘                                └───────────────────────┘        └──────────────┘
```

The frontend is a single-page Flutter Web app that talks only to the backend's REST API (no server
rendering). The backend is a layered Spring Boot application:

```
controller  -> REST endpoints, request validation, @PreAuthorize role checks
service     -> business rules (status transitions, result flagging, stock movement)
repository  -> Spring Data JPA repositories
entity      -> JPA entities (BaseEntity adds id/createdAt/updatedAt via auditing)
security    -> JWT filter, UserDetailsService, SecurityConfig
dto         -> request/response records, kept separate from entities
```

Database schema is version-controlled with Flyway (`V1__init_schema.sql`). Demo data is seeded at
application startup by `DataSeeder` the first time the `users` table is empty — this avoids
hand-encoding bcrypt hashes in SQL and keeps a from-scratch `docker compose up` usable immediately.

## Roles

| Role              | Can do |
|-------------------|--------|
| **Administrator** | Everything: manage users, patients, samples, catalog, inventory, delete records |
| **Lab Manager**   | Manage patients/samples/catalog/inventory, assign technicians, review & approve/reject results |
| **Lab Technician**| Register patients/samples, collect/receive/process samples, record test results |

## Core functionality

- Secure login (JWT) and role-based authorization (`@PreAuthorize` on every mutating endpoint)
- Patient registration & management, with search and pagination
- Sample registration with a generated unique sample code (also rendered as a Code128 barcode
  on the PDF report) and a guarded status lifecycle:
  `REGISTERED → COLLECTED → RECEIVED → PROCESSING → COMPLETED` (or `REJECTED` at any point)
- Test catalog (CRUD, active/inactive) with reference ranges, units, and price
- Test request workflow: create a request for a sample + test type, assign to a technician,
  track status
- Result entry with automatic flagging (`NORMAL` / `LOW` / `HIGH` / `CRITICAL`) against the test
  type's reference range, followed by manager review (`approve`/`reject`)
- PDF laboratory report generation for a recorded result (patient, sample, result, reference
  range, flag, who performed/approved it, barcode)
- Reagent/consumable inventory: stock levels, reorder threshold, stock-in/out transactions,
  low-stock listing
- Dashboard with sample counts by status, test request counts by status, pending result reviews,
  approved results, and low-stock item count
- Search, filtering, pagination (Spring `Pageable`) and centralized validation/error handling
  (`GlobalExceptionHandler` → consistent `ApiError` JSON)

## Running locally with Docker Compose

```bash
cp .env.example .env     # edit values, especially JWT_SECRET and DB_PASSWORD
docker compose up --build
```

- Frontend: http://localhost:8081
- Backend API: http://localhost:8080/api
- Swagger UI: http://localhost:8080/swagger-ui.html

### Demo credentials (seeded automatically on first run)

| Username  | Password     | Role              |
|-----------|--------------|-------------------|
| admin     | Admin123!    | Administrator     |
| manager   | Manager123!  | Lab Manager       |
| tech      | Tech123!     | Lab Technician    |

Change or remove these before any real deployment.

## Running the backend without Docker

Requires JDK 21, Maven 3.9+, and a local PostgreSQL instance.

```bash
cd backend
createdb labledger   # or let Flyway/Hibernate create it against an empty database you made
export DB_HOST=localhost DB_USER=labledger DB_PASSWORD=labledger DB_NAME=labledger
export JWT_SECRET=dev-secret-change-me-32-chars-minimum
mvn spring-boot:run
```

Run the test suite:

```bash
mvn test
```

## Running the frontend without Docker

Requires the Flutter SDK (stable channel).

```bash
cd frontend
flutter pub get
flutter run -d chrome --dart-define=API_BASE_URL=http://localhost:8080/api
```

Run widget tests:

```bash
flutter test
```

## Project layout

```
73_LabLedger/
├── backend/                 Spring Boot API (Maven project)
│   ├── src/main/java/com/labledger/
│   │   ├── config/          Security/CORS/OpenAPI config, JPA auditing, demo data seeder
│   │   ├── controller/      REST controllers
│   │   ├── dto/             Request/response records
│   │   ├── entity/          JPA entities + enums
│   │   ├── exception/       Custom exceptions + global handler
│   │   ├── repository/      Spring Data JPA repositories
│   │   ├── security/        JWT filter/service, UserDetails
│   │   ├── service/         Business logic
│   │   └── util/            Code/barcode generation helper
│   ├── src/main/resources/db/migration/   Flyway SQL migrations
│   ├── src/test/java/...    JUnit 5 + Mockito unit tests
│   └── Dockerfile
├── frontend/                 Flutter Web app
│   ├── lib/
│   │   ├── models/           Dart data models
│   │   ├── services/         HTTP API client + per-resource services
│   │   ├── screens/           Login, dashboard, patients, samples, catalog, requests, results, inventory
│   │   └── widgets/           Shared widgets (stat card, status chip)
│   ├── test/                  flutter_test widget test
│   └── Dockerfile
├── docker-compose.yml
├── .env.example
├── README.md
└── PROJECT_REPORT.md
```

## Known limitations / out of scope (by design)

This is a focused portfolio project, not a production LIMS: no microservices, no AI features, no
payment processing, no message queues. Barcode scanning is simulated via the generated sample
code (typed/pasted) rather than camera/hardware scanner integration. Email/SMS notifications are
not implemented.

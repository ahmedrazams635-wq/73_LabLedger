# PROJECT_REPORT — LabLedger

## Summary

LabLedger is a full-stack Laboratory Management and Sample Tracking System built as portfolio
project #73 (Full Stack Development #04). It implements the requested scope: three roles
(Administrator, Lab Technician, Lab Manager), patient and sample management, a test catalog,
test-request assignment, result entry with reference-range flagging and manager approval, PDF
report generation, reagent/inventory tracking with stock transactions, and a statistics dashboard.

## Architecture decisions

- **Layered Spring Boot backend** (controller → service → repository → entity) with DTOs kept
  separate from JPA entities, so API contracts can evolve independently of the persistence model.
- **Stateless JWT auth**: `Spring Security` with a custom `OncePerRequestFilter`
  (`JwtAuthenticationFilter`) validates the bearer token on every request; no server-side session.
  Role checks are declared with `@PreAuthorize` at the controller method level, which keeps
  authorization rules visible next to the endpoint they protect.
- **Guarded status machines**: both `Sample` and `TestRequest`/`TestResult` move through a fixed
  set of states. `SampleService` enforces allowed transitions via an explicit transition map rather
  than scattering `if` checks, so adding a new state later is a one-line change.
- **Flyway for schema, a `CommandLineRunner` for demo data**: putting demo users in SQL would mean
  hand-computing bcrypt hashes outside the running application. Instead, `DataSeeder` runs once
  (guarded by `userRepository.count() == 0`) and uses the real `PasswordEncoder` bean, so seeded
  passwords are always correctly hashed and the seeding logic is just normal, testable Java.
- **Result flagging**: `TestResultService.calculateFlag` compares a recorded numeric value against
  the test type's reference range and classifies it `NORMAL` / `LOW` / `HIGH` / `CRITICAL` (>50%
  outside the range). Non-numeric result values (e.g. "Positive"/"Negative") degrade gracefully to
  `NORMAL` rather than throwing, since many lab tests are qualitative.
- **PDF reports via OpenPDF**: chosen over iText because of its LGPL/MPL licensing (iText's newer
  versions are AGPL, which is a poor fit for a reusable portfolio artifact). The report embeds a
  Code128 barcode of the sample code using OpenPDF's built-in `Barcode128`, satisfying the
  "unique sample IDs and barcodes" requirement without a separate barcode library.
- **Flutter Web frontend** uses `go_router` for declarative routing with an auth redirect guard,
  `provider` for the single `AuthService` ChangeNotifier, and a thin `ApiClient` wrapper around
  `package:http` that attaches the JWT and centralizes error handling into `ApiException`.

## What was built

- Backend: 68 Java source files across config/controller/dto/entity/exception/repository/
  security/service/util, one Flyway migration, `application.yml` + `application-docker.yml`,
  a multi-stage `Dockerfile`.
- Backend tests: `SampleServiceTest`, `TestResultServiceTest`, `AuthServiceTest` (JUnit 5 +
  Mockito + AssertJ), covering status-transition guards, result flagging (normal/high/critical),
  the in-progress transition on result entry, and duplicate-username rejection.
- Frontend: 28 Dart files — models, an `ApiClient` + 7 resource services, a login screen, an
  `AppShell` with role-aware navigation, and screens for the dashboard, patients, samples, test
  catalog, test requests, results (including PDF download), and inventory. One widget test.
- `docker-compose.yml` wiring Postgres + backend + Nginx-served Flutter Web build, `.env.example`,
  `README.md`, and this report.

## Verification actually performed

This session's container has **no outbound network access for package managers** (Maven Central,
pub.dev, and Flutter's download host are all unreachable — DNS resolution fails under the
sandbox's proxy allowlist), and the Flutter SDK is not installed in the container. Per the task's
instructions not to repeatedly retry blocked installs, the following was done instead:

- **Static structural checks** (executed): every `.java` and `.dart` file was checked for balanced
  braces (none found unbalanced); every relative Dart `import` was verified to resolve to a file
  that actually exists in the project. Both checks passed with zero issues.
- **Not executed / could not be verified in this session**: `mvn clean package` / `mvn test`
  (needs Maven Central), `flutter pub get` / `flutter analyze` / `flutter test` / `flutter build
  web` (needs the Flutter SDK and pub.dev), and `docker compose up` (needs to pull base images and
  resolve dependencies at build time).

**Recommended next step for the user**: on a machine with normal internet access, run
`mvn clean verify` in `backend/` and `flutter pub get && flutter analyze && flutter test` in
`frontend/`, then `docker compose up --build` from the project root. The code was written and
reviewed carefully against the Spring Boot 3.3 / Spring Security 6 / Jakarta EE API surface and
the Flutter/`go_router`/`provider` APIs as of their stable releases, but only an actual compile
run can catch any remaining typo or API-signature mismatch.

## Deliverables

- Project folder: `Software_Engineering_Portfolio/Full_Stack_projects/73_LabLedger/`
- ZIP backup: `Software_Engineering_Portfolio/Full_Stack_projects/73_LabLedger.zip`
- Tracker: one new row added to the `Full Stack Development` sheet of
  `Software_Engineering_Portfolio_Tracker.xlsx` (Project ID 73, Category Project No.
  "Full Stack Development 04"), formatted per `TRACKER_FORMATTING_STANDARD.md`.

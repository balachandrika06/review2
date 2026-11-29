# AcademiaX — Run and Demonstration Guide

This is the updated version of the existing Higher Education Course Enrollment & Tuition Processing System. Existing React UI and service layout are retained; the system completes the demo tuition-payment status callback, validates enrollment ownership, uses course tuition, protects internal seat/payment endpoints, enforces role checks at the Gateway, reserves seats atomically, and allocates open seats to a staff-prioritized waitlist.

## Requirements
- Docker Desktop running on Windows/macOS/Linux
- At least 6 GB free memory recommended for the full stack
- Ports 5173, 5432, 8080, and 8761 available

## Start the whole project
1. Extract the ZIP.
2. Open a terminal in the `soa_project` folder (same folder as `docker-compose.yml`).
3. Run:

   ```powershell
   docker compose up --build -d
   ```

4. Watch startup:

   ```powershell
   docker compose ps
   docker compose logs -f eureka-server auth-service course-service enrollment-service payment-service api-gateway
   ```

5. Open the Eureka dashboard at http://localhost:8761. Wait for `AUTH-SERVICE`, `COURSE-SERVICE`, `ENROLLMENT-SERVICE`, `PAYMENT-SERVICE`, and `API-GATEWAY` to register.
6. Open the frontend at http://localhost:5173.

The Gateway is the public API entry point on port 8080. Backend service ports are intentionally not published to the host; service-to-service calls still work on the Docker network. PostgreSQL is published on port 5432 for local inspection.

When a course has no open seats, students can join its waitlist. Instructors and administrators can set a priority score from 0 to 100; higher scores are allocated first, with signup time breaking ties. Staff can manually allocate an available seat from the waitlist panel. When a student cancels a seat-holding enrollment, the highest-priority eligible waitlisted student is moved automatically to `PENDING_PAYMENT`. The student can then complete payment from the dashboard.

## Demo credentials
- Instructor: `instructor@academiax.local` / `ChangeMe!Instructor2026`
- Admin: `admin@academiax.local` / `ChangeMe!Admin2026`
- Student: register from the frontend, or use the automated demo script below.

These are local demonstration credentials only. Change secrets/passwords before any shared or production deployment.

## Automated end-to-end demonstration (Windows PowerShell)
From the extracted project root, run:

```powershell
Set-ExecutionPolicy -Scope Process Bypass
.\scripts\demo.ps1
```

The script uses the Gateway and performs the following sequence: instructor login, course creation (capacity 1 and tuition 1250), student registration, catalog listing, enrollment, successful simulated payment, verification that enrollment becomes `PAID`, duplicate enrollment rejection, full-capacity rejection for a second student, and unauthenticated access rejection. It prints the generated course/enrollment IDs and student login details.

If your PowerShell policy permits scripts already, the first command is unnecessary. If the demo script reports that the Gateway is not ready, wait another 30–60 seconds and run it again.

## Manual demonstration using the frontend
1. Sign in as the demo instructor.
2. Create a course with a unique code, capacity `1`, tuition `1250`, a deadline in the future, and start/end dates in the future (end after start).
3. Sign out and register/sign in as a student.
4. Open the catalog and enroll in that course. The enrollment should initially show `PENDING_PAYMENT`; available seats should drop to zero.
5. Use the payment action in the student enrollment view to simulate payment. A successful payment should have amount `1250.00`, and enrollment status should become `PAID`.
6. Try enrolling in the same course again as the same student (duplicate should be rejected), then as a second student (full course should be rejected).
7. Sign out and open a protected route or use the API without a token; the Gateway should return `401`.
8. Sign in as the instructor and try creating a course; as a student, course creation should return `403`.
9. Sign in as admin and open the admin payment monitor.

## Useful URLs
- Frontend: http://localhost:5173
- API Gateway: http://localhost:8080
- Eureka: http://localhost:8761

## Useful commands
```powershell
# Status and health via container list
 docker compose ps
# Logs for one service
 docker compose logs -f enrollment-service
# Stop while retaining the database volume
 docker compose down
# Reset the demo database completely (deletes all saved demo users/courses/enrollments/payments)
 docker compose down -v
```

## Key APIs (use the Gateway at localhost:8080/api)
- `POST /auth/register` — create student account
- `POST /auth/login` — receive JWT
- `GET /courses` — public catalog
- `POST /courses` — instructor/admin course creation
- `POST /enrollments` — student enrollment
- `GET /enrollments/me` — current student's enrollments
- `POST /enrollments/{id}/cancel` — cancel unpaid enrollment and release seat
- `GET /enrollments/waitlist?courseId=...` — staff view of waitlisted students, ordered by priority and signup time
- `PUT /enrollments/{id}/priority` — staff set `{ "priority": 0 }` through `{ "priority": 100 }` for a waitlisted student
- `POST /enrollments/courses/{courseId}/allocate-next` — staff allocate an open seat to the next eligible student
- `POST /payments` — simulated payment body `{ "enrollmentId": "...", "demoOutcome": "SUCCESS" }`; use `FAILURE` to demonstrate a declined payment
- `GET /payments/me` — current student's payments
- `GET /payments/all` — admin-only payment list

## Notes / demo boundaries
- Payments are deliberately simulated; no real bank/payment provider is connected.
- Database schema uses Hibernate `ddl-auto: update` for this academic demo.
- Seat allocation is an atomic database update so separate Course Service replicas cannot reserve the same last seat.
- Internal service endpoints require `INTERNAL_SERVICE_TOKEN`; do not expose that token to a browser/client.
- The ZIP includes a source project and Docker build definitions. A successful local build/runtime still depends on Docker availability, port availability, and your machine's environment. Verify service logs if any container exits.

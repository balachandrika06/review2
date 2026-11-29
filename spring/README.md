# Spring services

| Service | Port | Responsibility |
|---|---:|---|
| eureka-server | 8761 | Service discovery |
| api-gateway | 8080 | Gateway routing and CORS |
| auth-service | 8081 | Registration, login, JWT |
| course-service | 8082 | Catalog and atomic seat reservation |
| enrollment-service | 8083 | Enrollment ownership and state |
| payment-service | 8084 | Idempotent simulated payments |

All service projects are independent Maven applications. The gateway uses `lb://SERVICE-NAME` routes after Eureka registration. For a simple local run, the services also expose their ports directly.

Important API routes are `/api/auth/**`, `/api/courses/**`, `/api/enrollments/**`, and `/api/payments/**`. Use the API gateway at `http://localhost:8080` for REST Client requests; port `8081` is the auth service and does not serve course routes. Authenticate through the gateway with `POST /api/auth/login` and use the returned JWT as a bearer token. Course listing and retrieval are public, instructors and administrators can create or update courses, and only administrators can delete them. JWTs are demo credentials; production deployments should move tokens to secure HttpOnly cookies.

Course CRUD endpoints:

| Method | Path | Access |
|---|---|---|
| GET | `/api/courses` or `/api/courses/{id}` | Public |
| POST | `/api/courses` | Instructor or administrator |
| PUT | `/api/courses/{id}` | Instructor or administrator |
| DELETE | `/api/courses/{id}` | Administrator |

Use the following JSON body for both `POST` and `PUT` (all dates must be in the future):

```json
{
  "code": "CS-201",
  "title": "Data Structures",
  "description": "Core data structures and algorithms.",
  "instructor": "Demo Instructor",
  "capacity": 30,
  "tuition": 499.00,
  "deadline": "2027-01-15",
  "startDate": "2027-02-01",
  "endDate": "2027-05-30"
}
```

In REST Client, set the request URL to `http://localhost:8080/api/courses`. Add `Authorization: Bearer <token>` for `POST`, `PUT`, and `DELETE`; send the JSON body with `Content-Type: application/json` for `POST` and `PUT`. `POST` returns `201`, `PUT` returns the updated course, and `DELETE` returns `204`.

## Backend package structure

Each business service follows the same layered layout:

```text
src/main/java/com/academiax/<service>/
├── <Service>Application.java
├── config/
├── controller/       # REST endpoints and HTTP request mapping
├── dto/              # Request and response contracts
├── entity/           # Service-owned domain models
├── repository/       # Persistence boundary
└── service/          # Business rules and orchestration
```

Current service packages:

```text
auth-service/
└── com.academiax.auth/
    ├── config/       # SecurityConfig, LocalEnvLoader
    ├── controller/   # AuthController
    ├── dto/          # RegisterRequest, LoginRequest, AuthResponse
    ├── entity/       # UserAccount
    ├── repository/   # UserRepository
    └── service/      # AuthService, JwtService

course-service/
└── com.academiax.course/
    ├── controller/   # CourseController
    ├── dto/          # CreateCourseRequest
    ├── entity/       # Course
    ├── repository/   # CourseRepository
    └── service/      # CourseService

enrollment-service/
└── com.academiax.enrollment/
    ├── config/       # CourseClientConfig
    ├── controller/   # EnrollmentController
    ├── dto/          # CreateEnrollmentRequest
    ├── entity/       # Enrollment
    ├── repository/   # EnrollmentRepository
    └── service/      # EnrollmentService

payment-service/
└── com.academiax.payment/
    ├── controller/   # PaymentController
    ├── dto/          # PaymentRequest
    ├── entity/       # Payment
    ├── repository/   # PaymentRepository
    └── service/      # PaymentService

api-gateway/
└── com.academiax.gateway/
    ├── config/       # JwtIdentityFilter
    └── GatewayApplication.java
```

Eureka is an infrastructure service and only needs its application bootstrap class. The Gateway is also infrastructure-oriented, so its request filter is under `config/` rather than a business-service controller.

The auth, course, enrollment, and payment services persist their service-owned data in PostgreSQL. Docker Compose uses the `academiax` database and credentials from `.env` (`admin` / `admin` by default); Hibernate creates or updates the tables automatically for local development.

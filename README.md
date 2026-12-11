# account-ms

Java 21 · Spring Boot 3.4.5 · Gradle 8.12.1 · PostgreSQL 16 · Spring Security · JJWT · Swagger

Manages users and bank accounts. This application is independent of payment-ms. It uses only accountdb.

## Start with Docker

Install Docker Desktop (and ensure it is running). From this directory:

```bash
cp .env.example .env
# Replace JWT_SECRET in .env with a long random secret.
# Example: openssl rand -hex 32 (copy the output into .env).
docker compose up --build -d
docker compose logs -f account-ms
```

On Windows PowerShell, use `Copy-Item .env.example .env` instead of cp. Wait until the log says Started AccountApplication. Press Ctrl+C to stop following logs (the containers keep running).

- Swagger UI: http://localhost:8081/swagger-ui.html
- OpenAPI: http://localhost:8081/v3/api-docs
- PostgreSQL: localhost:5432, accountdb; default username/password postgres/postgres.
- Stop without deleting data: `docker compose down`.

## Demo login accounts

All five use the demo password `Password123!` (BCrypt hashes in data.sql).

| Email | Role |
|---|---|
| aylin@example.com | USER |
| murad@example.com | USER |
| leyla@example.com | USER |
| nigar@example.com | USER |
| admin@example.com | ADMIN |

Demo credentials are deliberately public for local assessment only. Do not use seed data or default database credentials in a real deployment.

## Seed accounts

| Number | Currency | Status | Owner |
|---|---|---|---|
| AZ0000000000000001 | AZN | ACTIVE | aylin |
| AZ0000000000000002 | USD | ACTIVE | aylin |
| AZ0000000000000003 | AZN | BLOCKED | murad |
| AZ0000000000000004 | EUR | ACTIVE | murad |
| AZ0000000000000005 | AZN | ACTIVE | leyla |
| AZ0000000000000006 | USD | CLOSED | leyla |
| AZ0000000000000007 | EUR | ACTIVE | nigar |
| AZ0000000000000008 | AZN | ACTIVE | admin |

## Swagger demonstration

1. POST /api/auth/register with `{"firstName":"Demo","lastName":"Student","email":"student@example.com","password":"Password123!"}`. Expect 201 and role USER; no password in the response.
2. POST /api/auth/login with `{"email":"aylin@example.com","password":"Password123!"}`. Expect 200 and accessToken. Copy only the token.
3. Without authorizing, GET /api/accounts/my -> 401.
4. Click Authorize; paste the token (Swagger prepends Bearer).
5. GET /api/users/me -> 200; GET /api/accounts/my -> 200.
6. GET /api/users -> 403 as USER. Login as admin@example.com, replace token via Authorize -> 200.
7. POST /api/accounts with `{"currency":"AZN"}` -> 201. Account number is generated, balance 0, ACTIVE.
8. GET /api/accounts/by-number/AZ0000000000000001 -> 200.

Inspect BCrypt storage:
```bash
docker exec account-db psql -U postgres -d accountdb -c "SELECT id,email,password,role FROM users;"
```

## Implementation

- controller -> service -> repository -> entity; records for request/response DTOs.
- JwtService signs and validates HS256 JWTs with email subject, userId and role, 3600-second expiry. The secret comes from the environment; never commit .env.
- JwtAuthenticationFilter extracts authenticated principal and role. SecurityConfig is stateless; auth and Swagger are public, GET /api/users is ADMIN-only.
- SecurityErrorHandler implements AuthenticationEntryPoint and AccessDeniedHandler. All handled errors share status/message/timestamp/path.
- RequestIdFilter logs/propagates X-Request-Id and generates one if absent.
- Hibernate creates/updates the tables and data.sql seeds idempotently.
- No ownership restriction on by-number (mandatory behavior); payment records do not debit an account balance. Both are optional extensions.

## Tests and local development

```bash
./gradlew test
./gradlew bootJar
```

Windows: `gradlew.bat test`. Tests use H2 in-memory (no PostgreSQL required), MockMvc, real JWT/BCrypt. If running outside Docker, start the DB first using `docker compose up -d account-db`, export JWT_SECRET, and run `./gradlew bootRun`. Set DB_URL, DB_USERNAME, DB_PASSWORD as needed.

This project is intended for its own GitHub repository. Initialize git here, commit all tracked project files including the wrapper, and push to the repository you create.

## Verification performed

Built successfully using Gradle 8.12.1 and Java 21. The AccountSecurityTest passed. The packaged application was also started against a real PostgreSQL 16.8 instance; seeded USER and ADMIN logins, registration, account creation, protected routes, role checks, Swagger and Feign requests were exercised successfully. Docker Compose could not be executed in the build environment because Docker was unavailable; complete the container startup check on your machine.

# Jobboard: Project Workflow and End-to-End Test Plan

**Assessment date:** 22 July 2026  
**Assessment scope:** source/configuration review plus environment-capability checks.  
**Result:** the application is **not ready to be called error-free or cloud-ready yet**. The source has a coherent REST/domain design, but this workspace cannot compile, start, or run its E2E tests: Java 17, Maven, Docker, PostgreSQL, Azure credentials, and automated test sources are unavailable. Runtime behaviour therefore remains unverified.

## What is implemented well

- Spring Boot 3.3.2 / Java 17 dependency baseline is appropriate.
- Controllers validate the main create/update request bodies and return sensible success statuses (`201`, `200`, and `204`).
- The core recruitment lifecycle is explicitly enforced: `APPLIED -> SCREENING -> INTERVIEW -> OFFERED -> HIRED`, with rejection permitted at each non-terminal stage.
- Interview creation is guarded until an application reaches `INTERVIEW`.
- Applicant emails and job/applicant pairs have database-level uniqueness constraints.
- Business exceptions have consistent JSON responses for not-found, duplicate, invalid transition, validation, file-storage, and oversized-file cases.
- PostgreSQL configuration matches the supplied Compose service, and resume replacement/deletion attempts to clean up Azure blobs.

## Findings that must be addressed before public cloud deployment

| Priority | Finding | Impact / required action |
|---|---|---|
| Critical | No authentication or authorization is implemented. | Anyone with network access can create, alter, delete, and upload data. Add Spring Security, JWT/OIDC, role and ownership checks before internet exposure. |
| High | No tests exist under `src/test`; none ran. | Add the automated unit, integration, and E2E tests in this plan before relying on the service. |
| High | Startup requires a valid Azure connection string/container. The default placeholders cause startup failure. | Supply secrets from a managed secret store and test the startup path with a real private container. |
| High | `spring.jpa.hibernate.ddl-auto=update` is unsafe for production schema changes. | Use Flyway or Liquibase migrations; production should use `validate` rather than `update`. |
| High | Job search accepts arbitrary `sortBy`, negative page values, and unrestricted page sizes. Invalid values can reach generic `500` errors or create expensive queries. | Allow-list sortable fields; validate `page >= 0`, and cap `size` (for example 100). |
| High | A closed job can still receive applications. | In `ApplicationServiceImpl.apply`, reject applications unless the job is `OPEN`, if that is the intended business rule. |
| Medium | Salary bounds allow `minSalary > maxSalary`. | Add a cross-field validation rule and test it. |
| Medium | Blob operations and database writes are not atomic. Replacing a resume deletes the old blob before the new upload; DB failures can orphan a new blob. | Use compensating cleanup/transaction synchronization, and test all failure paths. |
| Medium | Upload accepts any content/type and returns a permanent raw blob URL. | Enforce allowed content types/extensions, malware scan uploads, keep the container private, and issue time-limited SAS/downloads through an authorized endpoint. |
| Medium | The catch-all error handler exposes exception messages to clients. | Log the detailed cause server-side with a correlation ID and return a generic message for unexpected errors. |
| Medium | Duplicate-email checking has a concurrent-request race; the database constraint may become a generic `500`. | Catch/translate `DataIntegrityViolationException` to `409 Conflict`; add a concurrency test. |
| Medium | No health/readiness endpoint, structured observability, rate limiting, CORS policy, or production profile. | Add Actuator health probes, structured logs/metrics/tracing, explicit CORS, throttling, and separate `dev`/`test`/`prod` profiles. |

## Actual checks performed in this assessment

| Check | Result |
|---|---|
| Repository/source inventory | Passed: Spring Boot source, Compose file, and configuration are present. |
| Static API/domain review | Completed: endpoint, validation, exception, persistence, Azure, and workflow logic reviewed. Findings above were identified. |
| Automated-test inventory | No `src/test` files found. |
| Java toolchain (`java -version`) | Blocked: Java is not installed/on `PATH`. |
| Maven build/test (`mvn test`) | Blocked: Maven is not installed/on `PATH`. |
| Docker Compose/PostgreSQL | Blocked: Docker is not installed/on `PATH`. |
| Application startup / Swagger smoke test | Not run: dependent on the unavailable toolchain, PostgreSQL, and Azure settings. |
| Azure upload/download/delete | Not run: credentials and Azure connectivity were not supplied. |

This is why there is no valid basis to claim that the application has no errors. No source-level compile error was apparent in the reviewed code, but compilation is still a required gate.

## System workflow

```text
Client / Swagger / Postman
          |
          v
Spring REST controllers -> request validation -> service transaction
          |                                      |
          |                                      +--> PostgreSQL (companies, jobs, applicants,
          |                                                   applications, interviews)
          |
          +--> resume upload/delete -> Azure Blob Storage
          |
          +--> JSON response / GlobalExceptionHandler error response
```

Business flow:

1. Create a company.
2. Create an `OPEN` job for the company.
3. Register an applicant and optionally upload a resume.
4. Submit an application; the initial status is `APPLIED`.
5. Advance it one valid state at a time: `APPLIED -> SCREENING -> INTERVIEW -> OFFERED -> HIRED`. `REJECTED` is allowed from each non-terminal state; `HIRED` and `REJECTED` are terminal.
6. Create and update an interview only after status is `INTERVIEW`.
7. Search jobs, retrieve applications, then delete resources only after confirming intended cascade and blob-cleanup behaviour.

## Test strategy and release gates

| Layer | Required tests | Pass condition |
|---|---|---|
| Compile/package | `mvn -B clean verify` | Exit code 0; a runnable JAR is produced. |
| Unit | JUnit 5 + Mockito for each service and storage failure branch | All status transitions, missing entities, duplicate rules, validation, search normalization, and cleanup logic pass. |
| Repository | `@DataJpaTest` against PostgreSQL/Testcontainers | Mappings, uniqueness constraints, cascades, pagination, search filters, and sort handling work. |
| API integration | `@SpringBootTest` + MockMvc/RestAssured, PostgreSQL Testcontainers, Azurite/Testcontainers or a mocked blob client | Every endpoint has success, validation, not-found, conflict, and error-shape coverage. |
| E2E | Docker Compose plus isolated Azure test container | The complete happy path and negative scenarios below pass through HTTP. |
| Security | AuthN/AuthZ, ownership, CORS, rate-limit, secret scanning, dependency scan | Unauthenticated/mis-authorized mutation is impossible; no secret is committed. |
| Performance/reliability | k6/Gatling plus failure injection | Meets agreed latency/error/SLO targets; DB/Azure failures return safe errors and recover. |
| Deployment | Image scan, IaC plan, staging smoke/rollback | Health checks, migrations, secret injection, logs, alarms, and rollback work. |

## Detailed E2E scenario

Use a disposable database and a separate Azure test container. Record returned IDs as `COMPANY_ID`, `JOB_ID`, `APPLICANT_ID`, `APPLICATION_ID`, and `INTERVIEW_ID`.

1. `POST /api/companies` with a valid name; expect `201` and a company ID.
2. `POST /api/jobs` referencing `COMPANY_ID`; expect `201`, status `OPEN`, and a job ID.
3. `GET /api/jobs?title=...&location=...&status=OPEN&page=0&size=10&sortBy=postedDate&sortDir=desc`; expect the created job in the paged response.
4. `POST /api/applicants` with a unique valid email; expect `201` and an applicant ID.
5. `POST /api/applicants/{APPLICANT_ID}/resume` as `multipart/form-data` with a permitted small document; expect `200`, then confirm the private blob exists and metadata/content type are correct.
6. `POST /api/applications` with `JOB_ID` and `APPLICANT_ID`; expect `201`, status `APPLIED`.
7. Submit the same application again; expect `409`.
8. Try scheduling an interview while `APPLIED`; expect `400`.
9. Patch the application to `SCREENING`, then `INTERVIEW`; expect `200` each time.
10. `POST /api/interviews`; expect `201`. Patch its feedback and list interviews by application; expect the recorded interview and feedback.
11. Patch the application to `OFFERED`, then `HIRED`; expect `200`. Attempt a further transition; expect `400`.
12. Verify invalid requests: blank company/title/name, malformed email, negative salary, missing IDs, invalid enum, oversized upload, unknown IDs, invalid pagination/sort, and `minSalary > maxSalary`. Each must return the documented client error (never `500`).
13. Upload a replacement resume and delete the applicant; confirm the previous/current blobs are removed and associated applications/interviews behave according to the chosen deletion policy.
14. Run the same scenario with Azure temporarily unavailable; confirm a safe `502`, no database/blob orphaning, and usable logs/correlation IDs.

## Local execution procedure

Install Java 17, Maven 3.9+, and Docker Desktop, then use PowerShell from the `jobboard` directory:

```powershell
$env:AZURE_STORAGE_CONNECTION_STRING = "<test-storage-connection-string>"
$env:AZURE_STORAGE_CONTAINER_NAME = "jobboard-e2e-test"
docker compose up -d
mvn -B clean verify
mvn spring-boot:run
```

Then verify:

```powershell
Invoke-WebRequest http://localhost:8080/swagger-ui.html
Invoke-WebRequest http://localhost:8080/v3/api-docs
```

Run the HTTP E2E collection/script only after the automated test suite exists. Tear down test infrastructure when finished:

```powershell
docker compose down
```

## Cloud deployment workflow

1. Implement and pass the test suite; resolve every Critical/High finding above.
2. Create versioned database migrations and a production configuration profile.
3. Provision least-privilege PostgreSQL, private Azure Blob Storage, a managed identity, secret store, networking, DNS/TLS, monitoring, and alerting through Terraform/IaC.
4. Build an immutable container image, generate an SBOM, scan dependencies/image, and publish it to a private registry.
5. CI runs formatting, compile, unit/integration/E2E tests, security checks, and image scanning. Only tagged, passing builds can deploy.
6. CD deploys migrations, then the application to staging with environment secrets injected at runtime; run smoke tests against health, OpenAPI, and the E2E happy path.
7. Promote to production using rolling/canary deployment, readiness/liveness probes, explicit resource limits, and a tested rollback to the prior image/migration-compatible release.
8. Monitor latency, errors, database saturation, Azure failures, authorization failures, and audit events. Regularly run restore/rollback and security-access reviews.

## Definition of done

The project can be considered deployment-ready only when all of the following are true: the build and test suite pass in CI; all Critical/High findings are fixed; a staging E2E run passes using real PostgreSQL and Azure-compatible storage; security and secret handling have been verified; migrations and rollback work; observability/alerts are live; and production deployment has a successful smoke test.

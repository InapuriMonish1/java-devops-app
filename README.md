# Job Board / Recruitment Platform — Backend

Spring Boot REST API. No frontend — use Swagger UI or Postman to interact with it.

## Stack
- Java 17, Spring Boot 3.3.2
- Spring Data JPA + PostgreSQL
- Azure Blob Storage (resume uploads)
- springdoc-openapi (Swagger UI)
- Lombok

## Scope note
Auth is **not implemented** in this version (deferred by request). Company/Applicant/Job
records are not access-controlled — anyone hitting the API can act as any role. Don't
deploy this publicly as-is; add Spring Security + JWT before it's internet-facing.

## Running locally

### 1. Start PostgreSQL
```bash
docker compose up -d
```
This starts Postgres on `localhost:5432` with db `jobboard`, user `jobboard_user`, password `jobboard_pass` (matches `application.yml` — change both together if you edit one).

### 2. Configure Azure Blob Storage
Set these environment variables before starting the app (get the values from your Terraform outputs):
```bash
export AZURE_STORAGE_CONNECTION_STRING="<your connection string>"
export AZURE_STORAGE_CONTAINER_NAME="<your container name>"
```
**Important:** the app calls Azure on startup (`AzureStorageConfig.blobContainerClient()` checks/creates the container). If these aren't set correctly, the app will fail to start — it does not fall back to local storage.

If your Terraform-provisioned container has **private** access (the default), uploaded resume URLs returned by the API won't be directly downloadable outside the app — they're stored as blob URLs, not SAS-signed links. Ask if you want SAS token generation added for that use case.

### 3. Build and run
```bash
mvn clean install
mvn spring-boot:run
```

### 4. Explore the API
Swagger UI: http://localhost:8080/swagger-ui.html

## Endpoints overview

| Resource | Endpoints |
|---|---|
| Companies | `POST/GET/PUT/DELETE /api/companies` |
| Jobs | `POST/GET/PUT/DELETE /api/jobs`, `GET /api/jobs` (search/filter/paginate by title, location, status, salary range), `PATCH /api/jobs/{id}/close` |
| Applicants | `POST/GET/DELETE /api/applicants`, `POST /api/applicants/{id}/resume` (multipart upload → Azure Blob) |
| Applications | `POST /api/applications` (apply), `GET /api/applications/job/{jobId}`, `GET /api/applications/applicant/{applicantId}`, `PATCH /api/applications/{id}/status` |
| Interviews | `POST /api/interviews` (only allowed once application is in `INTERVIEW` status), `GET /api/interviews/application/{id}`, `PATCH /api/interviews/{id}/feedback` |

## Application status workflow
```
APPLIED → SCREENING → INTERVIEW → OFFERED → HIRED
            ↓             ↓           ↓
         REJECTED     REJECTED    REJECTED
```
`HIRED` and `REJECTED` are terminal — no further transitions allowed. Enforced in `ApplicationServiceImpl`, not just at the DB level, so invalid transitions return `400` with a clear message rather than silently succeeding.

## Known gaps / things not built (flagging so they're a choice, not a surprise)
- No authentication/authorization (see Scope note above)
- No SAS token generation for resume URLs
- No email/in-app notifications on status change (explicitly deferred)
- Not compiled/tested in this environment — this sandbox has no Maven Central access and no Maven installed, so run `mvn clean install` locally before assuming it's error-free

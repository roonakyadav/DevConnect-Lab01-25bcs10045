# DevConnect — Spring Boot Lab 01

Group C · Roll number: 25bcs10045

Based on [DevConnectGroupC](https://github.com/ayushsharmasst/DevConnectGroupC), starter commit `6d05ed3`.
This lab completes the Developer and Project APIs using request/response DTOs, service-layer mapping, and PostgreSQL-backed Spring Data JPA.

## Run locally

Requirements: Java 17+, PostgreSQL, and the included Maven wrapper.

Create an empty database and a PostgreSQL user with access to it. Set your local values (do not commit credentials):

```bash
export DB_URL=jdbc:postgresql://localhost:5432/devconnectc
export DB_USER=devconnect_c
export DB_PASSWORD='<your local password>'
./mvnw spring-boot:run
```

Hibernate creates the schema on startup (`ddl-auto=update`). The server listens on port 8080 by default; override with `SERVER_PORT`. Check `GET /health`.

Skills are catalog records, not free-form developer skills. The lab does not require a skill management API. After first startup, populate the catalog in your database as needed:

```sql
INSERT INTO skills (name, category) VALUES ('Java', 'Language'), ('Spring Boot', 'Framework')
ON CONFLICT (name) DO NOTHING;
SELECT id, name FROM skills;
```

Use the resulting IDs in `skillIds` and `techStackIds`.

## Endpoints

All routes are under `/api/v1`.

| Method | Path | Success |
| --- | --- | --- |
| POST | /developers | 201 |
| GET | /developers | 200 |
| GET | /developers/{id} | 200 |
| PUT | /developers/{id} | 200 |
| PATCH | /developers/{id} | 200 |
| GET | /developers/search?skill=Java | 200 |
| POST | /projects | 201 |
| GET | /projects | 200 |
| GET | /projects/{id} | 200 |
| PUT | /projects/{id} | 200 |
| PATCH | /projects/{id} | 200 |
| GET | /projects/search?skill=Java | 200 |
| GET | /projects/developer/{developerId} | 200 |

Lists/searches return arrays, including an empty array if nothing matches. An unknown resource or referenced ID returns 404; an invalid required field returns 400; conflicting developer email/phone returns 409 on create or update.

## DTO contracts

### Developer

Create and PUT use the same complete writable representation:

| Field | Type | Description |
| --- | --- | --- |
| name | string | Required, max 100 |
| email | string | Required, unique |
| phoneNumber | string | Required, unique |
| bio | string | Required, max 1000 |
| city | string | Optional |
| githubUrl | string | Optional |
| linkedInUrl | string | Optional |
| yearsOfExperience | number | Optional, nonnegative |
| skillIds | array of integers | Existing skill catalog IDs |

Example:

```json
{"name":"Sample Developer","email":"dev@example.com","phoneNumber":"+91-1234567890","bio":"Java developer","city":"Bengaluru","yearsOfExperience":1.5,"skillIds":[1]}
```

Developer responses include the same fields plus server-controlled `id`, `createdAt`, and `updatedAt`. Skill IDs are returned instead of nested skill entities.

### Project

| Field | Type | Description |
| --- | --- | --- |
| projectTitle | string | Required |
| projectDescription | string | Required |
| projectOwnerId | integer | Required, existing developer |
| gitHubUrl | string | Optional |
| skills | array of strings | Project skill requirements |
| techStackIds | array of integers | Existing skill catalog IDs |
| memberIds | array of integers | Existing developer IDs |

Example (replace IDs with existing records):

```json
{"projectTitle":"DevConnect API","projectDescription":"Spring Boot lab","projectOwnerId":1,"skills":["REST"],"techStackIds":[1],"memberIds":[2]}
```

Project responses include those fields plus `projectId` and `projectCreatedAt`. Membership is stored using the starter's ProjectMember entity. New members receive the MEMBER role; existing member roles and join timestamps are preserved when retained. Duplicate IDs are deduplicated. Project search checks both textual requirements and catalog tech-stack names, case-insensitively. Projects-by-developer returns owned and joined projects without duplicates.

### PUT and PATCH behavior

- PUT replaces every writable field. Required fields must be present; omitted optional scalars become null and omitted collections become empty. Generated IDs and creation timestamps never change.
- PATCH uses separate typed request DTOs. Omitted fields and explicit null values both mean **leave unchanged**. Send an empty array to clear a collection; use PUT to clear a nullable scalar.
- Relationships are resolved through repositories before persistence. No controller accepts or returns an entity.

The original model used two conflicting mappings for the `project_members` table. This implementation retains the actual ProjectMember relationship and removes the redundant persisted member-ID collection; the API still exposes member IDs.

## Verification

Build and run the Spring context test against your configured PostgreSQL database:

```bash
./mvnw test
./mvnw -DskipTests package
```

The included `scripts/verify_api.py` is a reproducible API-client checklist using Python's standard library and psql. Use a disposable database; the script inserts uniquely named test records and starts/stops its own application process.

```bash
export TEST_PG_DSN='postgresql://your_user@localhost:5432/your_test_database'
# DB_URL and DB_USER must point to that same test database.
# If required, configure psql authentication locally (e.g. .pgpass).
python3 scripts/verify_api.py
```

Checks cover all 13 endpoints, matching and nonmatching skill searches, duplicate and unknown IDs, related ID resolution, full/partial updates, nonrecursive DTOs, direct SQL persistence and application restart.

Verified locally: Maven context test (1 passed), 37 HTTP checks passed, SQL assertions and application restart passed. No known incomplete lab requirements.

# DevConnect — Lab 01

Spring Boot REST API for **Developer** and **Project** management using layered architecture (Controller → Service → Repository → PostgreSQL), JPA entities, and DTO contracts at the API boundary.

---

## Setup & Database Configuration

1. **Create a local PostgreSQL database**:
   ```sql
   CREATE DATABASE devconnect;
   ```
2. **Set environment variables** (do not commit credentials to `application.properties`):
   * `DB_URL` (default: `jdbc:postgresql://localhost:5432/devconnect`)
   * `DB_USERNAME` (default: `postgres`)
   * `DB_PASSWORD` (your local PostgreSQL password)
3. **Run the application**:
   ```powershell
   $env:DB_PASSWORD="your_password"
   .\mvnw.cmd spring-boot:run
   ```

---

## API Endpoints

### Developer Module (`/api/v1/developers`)

| Method | Endpoint | Description | Status Codes |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/v1/developers` | Create a new developer | `201 Created`, `400 Bad Request`, `409 Conflict` |
| `GET` | `/api/v1/developers` | List all developers | `200 OK` |
| `GET` | `/api/v1/developers/{id}` | Retrieve developer by ID | `200 OK`, `404 Not Found` |
| `PUT` | `/api/v1/developers/{id}` | Full update of a developer | `200 OK`, `400 Bad Request`, `404 Not Found`, `409 Conflict` |
| `PATCH` | `/api/v1/developers/{id}` | Partial update of a developer | `200 OK`, `404 Not Found`, `409 Conflict` |
| `GET` | `/api/v1/developers/search?skill=...` | Search developers by skill (case-insensitive) | `200 OK` |

### Project Module (`/api/v1/projects`)

| Method | Endpoint | Description | Status Codes |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/v1/projects` | Create a new project | `201 Created`, `400 Bad Request`, `404 Not Found` |
| `GET` | `/api/v1/projects` | List all projects | `200 OK` |
| `GET` | `/api/v1/projects/{id}` | Retrieve project by ID | `200 OK`, `404 Not Found` |
| `PUT` | `/api/v1/projects/{id}` | Full update of a project | `200 OK`, `400 Bad Request`, `404 Not Found` |
| `PATCH` | `/api/v1/projects/{id}` | Partial update of a project | `200 OK`, `404 Not Found` |
| `GET` | `/api/v1/projects/search?skill=...` | Search projects by skill (case-insensitive) | `200 OK` |
| `GET` | `/api/v1/projects/developer/{developerId}` | List projects owned by or including a developer | `200 OK`, `404 Not Found` |

---

## DTO Contracts & Update Behavior

* **Server-controlled fields**: `id`, `projectId`, and `createdAt` are generated/managed by the server and excluded from all request DTOs.
* **Relationship representation**: `ProjectResponse` uses `DeveloperSummaryDTO` (`id`, `name`, `email`) for `owner` and `members` instead of nested entity graphs.
* **Full Update (`PUT`)**: Replaces all mutable fields on the target resource. Missing fields in a `PUT` payload are set to `null` (or empty list for `members`/`skills`), except required fields (`name`, `email`, `phoneNumber` for Developer; `projectTitle`, `ownerId` for Project) which return `400 Bad Request` if omitted.
* **Partial Update (`PATCH`)**: Omitted or explicit `null` fields in `DeveloperPatchRequest` / `ProjectPatchRequest` leave the existing database values unchanged. Only non-null fields are applied.

### Request / Response Fields

* **Developer Request (`DeveloperCreateRequest`, `DeveloperPutRequest`, `DeveloperPatchRequest`)**:
  `name`, `phoneNumber`, `email`, `bio`, `city`, `skills` (`List<String>`), `linkedInURL`, `githubInURL`, `yearsOfExperience`
* **Developer Response (`DeveloperResponse`)**:
  `id`, `name`, `phoneNumber`, `email`, `bio`, `city`, `skills`, `linkedInURL`, `githubInURL`, `yearsOfExperience`, `createdAt`
* **Project Request (`ProjectCreateRequest`, `ProjectPutRequest`, `ProjectPatchRequest`)**:
  `projectTitle`, `projectDescription`, `skills` (`List<String>`), `ownerId` (`Long`), `githubUrl`, `memberIds` (`List<Long>`)
* **Project Response (`ProjectResponse`)**:
  `projectId`, `projectTitle`, `projectDescription`, `skills`, `owner` (`DeveloperSummaryDTO`), `githubUrl`, `members` (`List<DeveloperSummaryDTO>`), `createdAt`

---

## Verification Checklist

Import [DevConnect.postman_collection.json](./DevConnect.postman_collection.json) into Postman and verify:

- [ ] Create developer (`201`) and duplicate email/phone (`409`)
- [ ] List all developers (`200`) and get by ID (`200`) / unknown ID (`404`)
- [ ] Full update (`PUT`) and partial update (`PATCH`, confirming untouched fields remain unchanged)
- [ ] Search developers by matching and non-matching skill
- [ ] Create project with valid `ownerId` & `memberIds` (`201`) and invalid ID (`404`)
- [ ] List all projects (`200`), get by ID (`200`), unknown ID (`404`), `PUT`, and `PATCH`
- [ ] Search projects by matching and non-matching skill
- [ ] Retrieve projects by developer ID (`GET /api/v1/projects/developer/{developerId}`)
- [ ] Restart the application and re-query `GET` endpoints to confirm PostgreSQL persistence

# DevConnect — Spring Boot Lab 01

REST API for **Developer** and **Project** management built with Spring Boot (`4.1.2`), Spring Data JPA, Java `17`, and PostgreSQL.

- **Assignment:** Spring Boot Lab 01 (`Complete the DevConnect API`)
- **Student:** Harsh Srivastava (`25BCS10182`)
- **Group:** A

---

## Database Setup & Running Locally

`DevConnect/src/main/resources/application.properties` connects to local PostgreSQL using the `DB_PASSWORD` environment variable (no plaintext credentials are committed):

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/devconnect
spring.datasource.username=devconnect_harsh
spring.datasource.password=${DB_PASSWORD}
spring.jpa.hibernate.ddl-auto=update
```

1. **Create the PostgreSQL user and database:**
   ```sql
   CREATE USER devconnect_harsh WITH PASSWORD '<your_password>';
   CREATE DATABASE devconnect OWNER devconnect_harsh;
   ```
2. **Set `DB_PASSWORD` in Windows PowerShell:**
   ```powershell
   $env:DB_PASSWORD = "<your_password>"
   ```
3. **Compile, test, and run from the `DevConnect/` directory:**
   ```powershell
   cd DevConnect
   ./mvnw.cmd clean compile
   ./mvnw.cmd test
   ./mvnw.cmd spring-boot:run
   ```
4. **Seed sample `skills` (after first startup):** On a fresh database, start the app once first (`./mvnw.cmd spring-boot:run`) so Hibernate creates the tables before running this SQL (the starter `Skill` entity has no `UNIQUE` constraint on `name`):
   ```sql
   INSERT INTO skills (name, category)
   SELECT v.name, v.category
   FROM (VALUES ('Java', 'Language'), ('Spring Boot', 'Framework'), ('PostgreSQL', 'Database'), ('Docker', 'DevOps')) AS v(name, category)
   WHERE NOT EXISTS (SELECT 1 FROM skills s WHERE s.name = v.name);

   SELECT skill_id, name, category FROM skills ORDER BY skill_id;
   ```

---

## API Endpoints

Base URL: `http://localhost:8080` (health checks: `GET /health` and `GET /api/v1/status`).

| Module | Method & Path | Success | Errors | Description |
|---|---|---|---|---|
| **Developer** | `POST /api/v1/developers` | `201` | `400`, `409` | Create developer and assign `skillIds` |
| **Developer** | `GET /api/v1/developers` | `200` | — | List all developers (`[]` if empty) |
| **Developer** | `GET /api/v1/developers/{id}` | `200` | `404` | Retrieve developer DTO by ID |
| **Developer** | `PUT /api/v1/developers/{id}` | `200` | `400`, `404`, `409` | Full replacement of developer fields |
| **Developer** | `PATCH /api/v1/developers/{id}` | `200` | `400`, `404`, `409` | Partial update preserving omitted fields |
| **Developer** | `GET /api/v1/developers/search?skill={s}` | `200` | `400` | Case-insensitive distinct skill search (`[]` if none) |
| **Project** | `POST /api/v1/projects` | `201` | `400` | Create project with `ownerId` and `techStackIds` |
| **Project** | `GET /api/v1/projects` | `200` | — | List all projects (`[]` if empty) |
| **Project** | `GET /api/v1/projects/{id}` | `200` | `404` | Retrieve project DTO by ID |
| **Project** | `PUT /api/v1/projects/{id}` | `200` | `400`, `404` | Full replacement of project fields |
| **Project** | `PATCH /api/v1/projects/{id}` | `200` | `400`, `404` | Partial update preserving omitted fields |
| **Project** | `GET /api/v1/projects/search?skill={s}` | `200` | `400` | Case-insensitive distinct tech-stack search (`[]` if none) |
| **Project** | `GET /api/v1/projects/developers/{id}` | `200` | `404` | Distinct projects owned by or enrolled by developer ID |

---

## DTO Contracts & Update Semantics

- **Developer `POST` / `PUT` (`CreateDeveloperRequestDTO`, `UpdateDeveloperRequestDTO`):**
  - Required fields: `name`, `email`, `phoneNumber`, `bio`, `yearsOfExperience`.
  - Optional fields: `githubUrl`, `linkedInUrl`, `skillIds`.
- **Developer `PATCH` (`PatchDeveloperRequestDTO`):** All fields are optional when omitted; omitted fields stay unchanged (an empty `{}` request also leaves `updatedAt` unchanged). Explicit `null` clears optional fields (`githubUrl`, `linkedInUrl`, `skillIds`), while `null` or blank values on required fields return `400`.
- **Developer Response (`DeveloperResponseDTO`):** Returns `id`, `name`, `email`, `bio`, `yearsOfExperience`, `githubUrl`, `linkedinUrl`, `skills`, `activeProjectCount`, `createdAt`, and `updatedAt` (`phoneNumber` is omitted).
- **Project `POST` / `PUT` (`CreateProjectRequestDTO`, `UpdateProjectRequestDTO`):**
  - Required fields: `projectTitle`, `description`, `ownerId`.
  - Optional fields: `githubUrl`, `techStackIds`.
- **Project `PATCH` (`PatchProjectRequestDTO`):** All fields are optional when omitted; omitted fields stay unchanged. Explicit `null` clears optional fields (`githubUrl`, `techStackIds`), while `null` or blank values on required fields return `400`.
- **Project Response (`ProjectResponseDTO`):** Returns `id`, `projectTitle`, `description`, `githubUrl`, `techStack`, `ownerId`, and `createdAt`.
- **Server-Controlled Fields & Rules:** `id`, `createdAt`, and `updatedAt` are managed by the server and never accepted from requests (`PUT` replaces permitted fields while keeping `id` and `createdAt`). Duplicate Developer `email` or `phoneNumber` returns `409` (`PUT`/`PATCH` ignore the developer's own record). Missing relationship IDs (`skillIds`, `ownerId`, `techStackIds`) or invalid inputs return `400`. `GET /api/v1/projects/developers/{id}` returns `404` for unknown developers, or all distinct owned and enrolled projects for existing developers.

---

## Testing & Postman Collection

- **Automated Tests:** `./mvnw.cmd test` passed all `8` tests (`4` Developer, `3` Project, `1` Application context) against both the local PostgreSQL schema and an isolated fresh test schema.
- **Live HTTP & Restart Verification:** Verified all 13 endpoints, health checks, error/conflict cases (`400`/`404`/`409`), `PATCH` omitted-field preservation, and PostgreSQL persistence after stopping and restarting the server (`curl`).
- **Postman Collection:** [postman/DevConnect-Lab01.postman_collection.json](postman/DevConnect-Lab01.postman_collection.json) (`19` requests across `3` folders: `Developers`, `Projects`, `Error and Edge Cases`). Set `javaSkillId` and `springBootSkillId` from your `skills` table before running. For repeated runs, use fresh `email` and `phoneNumber` values in `Create Developer` along with matching values in `Full Update Developer`, `Duplicate Email Conflict`, and `Duplicate Phone Conflict`.

---

## Known Limitations & Attribution

- **Out of Scope for Lab 01:** `DELETE` endpoints, global exception formatting, inline project-member management endpoints, pagination, authentication, and public Skill endpoints are not included.
- **Testing Note:** Postman Desktop / Newman CLI was not executed directly (`curl` and integration tests were used instead).
- **Attribution:** Built on the Group A starter repository [ayushsharmasst/DevConnect-2](https://github.com/ayushsharmasst/DevConnect-2) (commit `99d291a`) with fixes for starter build, entity mapping, query, and null-handling bugs.

# DevConnect – Lab 01

- **Group:** C
- **Starter:** [ayushsharmasst/DevConnectGroupC](https://github.com/ayushsharmasst/DevConnectGroupC)
- **Stack:** Java 17+, Spring Boot 4, Spring Data JPA, PostgreSQL
- **Modules:** Developer and Project, both complete

## Setup

1. Create a PostgreSQL database:
   ```bash
   createdb devconnectc
   ```
2. Copy the config template. The real file is git-ignored because it holds credentials.
   ```bash
   cp src/main/resources/application.properties.example src/main/resources/application.properties
   ```
3. In the copy, replace `YOUR_DATABASE_NAME`, `YOUR_DB_USERNAME` and `YOUR_DB_PASSWORD`.
4. Start the app. Tables are created on the first run, and the API runs on `http://localhost:8080`.
   ```bash
   ./mvnw spring-boot:run
   ```
5. Add some skills. There is no endpoint for creating them, so use SQL:
   ```sql
   INSERT INTO skills (name, category)
   VALUES ('Java', 'Language'), ('Docker', 'Tool'), ('React', 'Frontend');
   ```

## Endpoints

### Developers – `/api/v1/developers`

| Method | Path | Purpose | Success | Errors |
|---|---|---|---|---|
| POST | `/` | Create | 201 | 400, 404 (skill), 409 |
| GET | `/` | List all | 200 | |
| GET | `/{id}` | Get by ID | 200 | 404 |
| GET | `/search?skill=java` | Search by skill | 200 | |
| PUT | `/{id}` | Full update | 200 | 400, 404, 409 |
| PATCH | `/{id}` | Partial update | 200 | 400, 404, 409 |

### Projects – `/api/v1/projects`

| Method | Path | Purpose | Success | Errors |
|---|---|---|---|---|
| POST | `/` | Create | 201 | 400, 404 (owner or skill) |
| GET | `/` | List all | 200 | |
| GET | `/{projectId}` | Get by ID | 200 | 404 |
| GET | `/search?skill=java` | Search by skill | 200 | |
| GET | `/developer/{developerId}` | Projects owned by a developer | 200 | 404 |
| PUT | `/{projectId}` | Full update | 200 | 400, 404 |
| PATCH | `/{projectId}` | Partial update | 200 | 400, 404 |

- The `/` in the tables is the base path itself, without a trailing slash.
- Skill search ignores upper and lower case and matches the full skill name.
- Lists and searches with no results return `200` with `[]`.

## Request and response fields

### Developer

Create and PUT use `CreateDeveloperRequest`, PATCH uses `PatchDeveloperRequest`, and every response is a `DeveloperResponse`.

| Field | Type | Create / PUT | PATCH | Response | Rules |
|---|---|---|---|---|---|
| `id` | number | – | – | Yes | Set by the server |
| `name` | string | Required | Optional | Yes | 2–100 characters |
| `email` | string | Required | Optional | Yes | Valid email, max 100, unique |
| `phoneNumber` | string | Required | Optional | Yes | Exactly 10 digits, unique |
| `bio` | string | Required | Optional | Yes | Max 1000 characters |
| `yearsOfExperience` | number | Required | Optional | Yes | 0–60 |
| `city` | string | Optional | Optional | Yes | Max 30 characters |
| `githubUrl` | string | Optional | Optional | Yes | Max 255 characters |
| `linkedInUrl` | string | Optional | Optional | Yes | Max 255 characters |
| `skillIds` | list of numbers | Optional | Optional | Yes | IDs must exist |

### Project

Create and PUT use `CreateProjectRequest`, PATCH uses `PatchProjectRequest`, and every response is a `ProjectResponse`.

| Field | Type | Create / PUT | PATCH | Response | Rules |
|---|---|---|---|---|---|
| `projectId` | number | – | – | Yes | Set by the server |
| `projectTitle` | string | Required | Optional | Yes | Max 255 characters |
| `projectDescription` | string | Required | Optional | Yes | Max 255 characters |
| `ownerId` | number | Required | Optional | Yes | Must be an existing developer |
| `githubUrl` | string | Optional | Optional | Yes | Max 255 characters |
| `skillIds` | list of numbers | Optional | Optional | Yes | IDs must exist |

- Related records are sent and returned as IDs, so responses never contain nested entities.
- Creation and update timestamps are set by the server. They are not accepted in requests or returned in responses.

### PUT and PATCH behaviour

| Field in the request | PUT | PATCH |
|---|---|---|
| Missing or `null`, required field | 400 | Unchanged |
| Missing or `null`, optional field | Set to `null` | Unchanged |
| `skillIds` missing or `null` | All skills removed | Unchanged |
| `skillIds: []` | All skills removed | All skills removed |

- Create and PUT share one DTO because their fields and rules are the same.

## Checks performed

All requests were sent over HTTP to the running app, using a local PostgreSQL database that started empty, apart from the three skills above. Run them in this order to repeat them.

Request bodies used:

```json
// DEV_1
{"name": "Asha", "email": "asha@example.com", "phoneNumber": "9876543210", "bio": "Backend developer", "yearsOfExperience": 2, "city": "Pune", "skillIds": [1, 2]}

// DEV_2
{"name": "Ravi", "email": "ravi@example.com", "phoneNumber": "9876543211", "bio": "Frontend developer", "yearsOfExperience": 1}

// PROJECT_1
{"projectTitle": "DevConnect", "projectDescription": "Developer network", "ownerId": 1, "githubUrl": "https://github.com/example/devconnect", "skillIds": [1]}
```

### Developers

| # | Request | Expected result |
|---|---|---|
| 1 | `POST /api/v1/developers` with DEV_1 | 201, `id` is 1 |
| 2 | `POST /api/v1/developers` with DEV_2 | 201, `id` is 2 |
| 3 | `POST /api/v1/developers` with DEV_1 again | 409, duplicate |
| 4 | `POST /api/v1/developers` with `{"name": "A"}` | 400 |
| 5 | `GET /api/v1/developers` | 200, two developers |
| 6 | `GET /api/v1/developers/1` | 200 |
| 7 | `GET /api/v1/developers/999` | 404 |
| 8 | `GET /api/v1/developers/search?skill=java` | 200, only developer 1 |
| 9 | `GET /api/v1/developers/search?skill=cobol` | 200, `[]` |
| 10 | `PATCH /api/v1/developers/1` with `{"city": "Delhi"}` | 200, only `city` changes |
| 11 | `PATCH /api/v1/developers/1` with `{"email": null}` | 200, nothing changes |
| 12 | `PATCH /api/v1/developers/1` with `{"email": "ravi@example.com"}` | 409, used by developer 2 |
| 13 | `PUT /api/v1/developers/2` with DEV_2 and `"name": "Ravi K"` | 200, keeping the same email is allowed |
| 14 | `PUT /api/v1/developers/999` with DEV_2 | 404 |

### Projects

| # | Request | Expected result |
|---|---|---|
| 15 | `POST /api/v1/projects` with PROJECT_1 | 201, `projectId` is 1 |
| 16 | `POST /api/v1/projects` with PROJECT_1 and `"ownerId": 999` | 404 |
| 17 | `POST /api/v1/projects` with PROJECT_1 and `"skillIds": [999]` | 404 |
| 18 | `GET /api/v1/projects` | 200, one project |
| 19 | `GET /api/v1/projects/1` | 200 |
| 20 | `GET /api/v1/projects/999` | 404 |
| 21 | `GET /api/v1/projects/search?skill=JAVA` | 200, project 1 |
| 22 | `GET /api/v1/projects/search?skill=cobol` | 200, `[]` |
| 23 | `GET /api/v1/projects/developer/1` | 200, project 1 |
| 24 | `GET /api/v1/projects/developer/2` | 200, `[]` |
| 25 | `GET /api/v1/projects/developer/999` | 404 |
| 26 | `PATCH /api/v1/projects/1` with `{"projectTitle": "DevConnect 2"}` | 200, only the title changes |
| 27 | `PUT /api/v1/projects/1` with `{"projectTitle": "New", "projectDescription": "New", "ownerId": 2}` | 200, `githubUrl` is `null`, `skillIds` is `[]` |
| 28 | `PUT /api/v1/projects/1` with `{"projectTitle": "New"}` | 400 |
| 29 | Restart the app, then `GET /api/v1/projects/1` | 200, same data as check 27 |

## Known limits

- **Skills:** there are no endpoints to create or list skills, so they are added with SQL.
- **Project members:** the `ProjectMember` entity exists, but has no endpoints. "Projects by developer" returns the projects they own.
- **PATCH:** it cannot set an optional field back to `null`. Use PUT for that.

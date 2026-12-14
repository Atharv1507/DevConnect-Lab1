# DevConnect – Lab 01 (Group C)

## Database configuration (local setup)

- `src/main/resources/application.properties` is git-ignored because it holds local DB credentials.
- A template is provided at `src/main/resources/application.properties.example`.
- To run the project after cloning:
  1. Create a PostgreSQL database, e.g. `createdb devconnectc`
  2. Copy the template:
     ```bash
     cp src/main/resources/application.properties.example src/main/resources/application.properties
     ```
  3. In the copy, replace `YOUR_DATABASE_NAME`, `YOUR_DB_USERNAME`, `YOUR_DB_PASSWORD` with your local values
  4. Start the app: `./mvnw spring-boot:run`

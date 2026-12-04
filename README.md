# LinkVault

LinkVault is a Java 21 and Spring Boot URL shortener with PostgreSQL-backed
user signup and signin endpoints.

## Run locally

1. Copy `.env.example` to `.env` and set `POSTGRES_PASSWORD` to a local
   development password. The same `.env` file is read by Docker Compose and
   Spring Boot.
2. Start PostgreSQL:

   ```powershell
   docker compose up -d
   ```

3. Set the JVM timezone for PostgreSQL compatibility, then start the app:

   ```powershell
   $env:JAVA_TOOL_OPTIONS = "-Duser.timezone=UTC"
   .\mvnw.cmd spring-boot:run
   ```

## Auth endpoints

### Signup

`POST http://localhost:8080/api/auth/signup`

```json
{
  "username": "harshini",
  "password": "Harshini@123"
}
```

Returns `201 Created`.

### Signin

`POST http://localhost:8080/api/auth/signin`

Use the same JSON body. Returns `200 OK` for valid credentials.



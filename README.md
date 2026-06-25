# Todo Management

A complete educational full-stack To-Do List Web Application built with Java 17, Spring Boot, Clean Architecture, Spring Security JWT, Spring Data JPA, Hibernate, MySQL, Maven, MapStruct, Lombok, HTML, CSS, and vanilla JavaScript.

## Project Structure

```text
src/main/java/com/example/todo
├── domain
│   ├── model
│   ├── enums
│   ├── exception
│   └── repository
├── application
│   ├── port/input
│   ├── port/output
│   ├── usecase
│   ├── dto/request
│   ├── dto/response
│   └── mapper
├── infrastructure
│   ├── persistence/entity
│   ├── persistence/repository
│   ├── persistence/adapter
│   ├── persistence/mapper
│   ├── security
│   ├── config
│   └── exception
├── web
│   ├── controller
│   ├── request
│   ├── response
│   └── mapper
└── TodoApplication.java

frontend
├── login.html
├── signup.html
├── dashboard.html
├── css
└── js
```

## Request Flow

```text
HTTP Request
→ REST Controller
→ Input Port
→ Use-Case Implementation
→ Repository Output Port
→ Persistence Adapter
→ Spring Data JPA Repository
→ MySQL Database
```

Read responses return through:

```text
MySQL Database
→ JPA Entity
→ Persistence Mapper
→ Domain Model
→ Response DTO
→ REST Controller
→ JSON Response
```

## Features

- Signup and login with BCrypt password hashing.
- JWT-protected task APIs.
- Users can access only their own tasks.
- Task CRUD, status updates, search, filters, sorting, and pagination.
- Dashboard statistics for total, pending, in-progress, completed, overdue, due-today, upcoming, and completion percentage.
- Vanilla HTML/CSS/JS frontend with responsive glassmorphism UI.
- Swagger UI at `http://localhost:8080/swagger-ui/index.html`.
- Postman collection at `postman/todo-management.postman_collection.json`.

## Database Setup

Install MySQL, then run:

```sql
SOURCE src/main/resources/database/schema.sql;
```

Or paste the SQL from `src/main/resources/database/schema.sql` into MySQL Workbench.

Users should normally be created through `POST /api/auth/signup` so passwords are stored as BCrypt hashes. The optional `data.sql` file intentionally does not insert a plain-text password user.

## Configuration

Set environment variables when needed:

```powershell
$env:DB_USERNAME="root"
$env:DB_PASSWORD="your-password"
$env:JWT_SECRET="replace-with-a-long-random-secret-at-least-32-characters"
```

The final configuration uses:

```properties
spring.jpa.hibernate.ddl-auto=validate
spring.sql.init.mode=never
```

Run the SQL schema manually before starting the application.

### Hibernate `ddl-auto` modes

- `create`: drops and recreates tables on startup; useful only for disposable local data.
- `create-drop`: creates tables on startup and drops them on shutdown; common for tests.
- `update`: updates the schema automatically; convenient during development but risky for production.
- `validate`: checks that tables match JPA mappings without changing the database; safest for this project.
- `none`: disables Hibernate schema management entirely.

During early local development you may temporarily use `spring.jpa.hibernate.ddl-auto=update`, but switch back to `validate` after applying `schema.sql`.

## Running

1. Install Java 17 or later.
2. Install Maven 3.9 or later.
3. Install MySQL 8 or later.
4. Create and initialize the database by running `src/main/resources/database/schema.sql`.
5. Configure `DB_USERNAME`, `DB_PASSWORD`, and `JWT_SECRET`.
6. Start the backend:

```powershell
mvn spring-boot:run
```

7. Open `frontend/signup.html` in a browser.
8. Create a user.
9. Log in and manage tasks from `frontend/dashboard.html`.
10. Open Swagger at `http://localhost:8080/swagger-ui/index.html`.
11. Import `postman/todo-management.postman_collection.json` into Postman.

## Build and Test

```powershell
mvn clean test
mvn clean package
```

For a quick local smoke run without MySQL, use the bundled in-memory profile:

```powershell
java -jar target/todo-management-1.0.0.jar --spring.profiles.active=smoke --server.port=18080
```

The default profile remains configured for MySQL and `todo_management_db`.

## API Summary

### Authentication

```text
POST /api/auth/signup
POST /api/auth/login
```

### Tasks

```text
POST   /api/tasks
GET    /api/tasks
GET    /api/tasks/{taskId}
PUT    /api/tasks/{taskId}
DELETE /api/tasks/{taskId}
PATCH  /api/tasks/{taskId}/status
GET    /api/tasks/search
GET    /api/tasks/filter
GET    /api/tasks/statistics
```

Protected requests require:

```text
Authorization: Bearer <JWT_TOKEN>
```

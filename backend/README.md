# Portfolio API (Java 17 / Spring Boot 3)

Sample backend accompanying the portfolio site at the repository root. It highlights core patterns from Chetan Banakar's engineering work:

- **Profile & Projects REST API** (`/api/v1/profile`, `/api/v1/projects`)
- **Offline-first batch sync engine** (`POST /api/v1/sync/batch`) with optimistic version-based conflict detection
- **Multithreaded processing** using a managed `ExecutorService` thread pool and `CompletableFuture`
- **Pagination & filtering** (`GET /api/v1/sync/tasks?page=0&size=20&site=BLR-CAMPUS`)
- **HTTP response compression**, input validation, centralized exception handling, and Spring Actuator health checks

## Run locally

```bash
cd backend
mvn spring-boot:run
```

## Run tests

```bash
cd backend
mvn test
```

## Endpoints

| Method | Path | Description |
|--------|------|-------------|
| `GET` | `/api/v1/profile` | Engineer profile summary |
| `GET` | `/api/v1/projects` | Portfolio projects list |
| `GET` | `/api/v1/projects/{id}` | Single project details (`ezy-day`, `ismart`, `ezy-forms`) |
| `POST` | `/api/v1/sync/batch` | Process a batch of field task updates asynchronously |
| `GET` | `/api/v1/sync/tasks` | Paginated task listing with optional `site` filter |
| `GET` | `/actuator/health` | Service health status |

# collaborative-whiteboard

Real-time collaborative whiteboard backend: **Spring Boot 3.3**, **JWT**, **MySQL**, **Redis**, **WebSocket + STOMP**, layered architecture (controller → service → repository → entity).

## Prerequisites

- **JDK 21**
- **Maven 3.9+**
- **MySQL 8** and **Redis 7** (or use Docker Compose below)

## Quick start (Docker)

From the project root:

```bash
docker compose up --build
```

The API listens on **http://localhost:8080**. MySQL and Redis are wired via `docker-compose.yml`.

**Port 3306 already in use?** Compose maps MySQL to host **`localhost:3307`** so it does not clash with a local MySQL on 3306. Connect from tools like DBeaver with `localhost:3307`, user `root`, password `root`.

## Local run (without Docker app container)

1. Start MySQL and Redis (defaults match `application.yml`).
2. Create database `whiteboard` (or rely on `createDatabaseIfNotExist=true` in the JDBC URL).
3. Set env vars if needed: `SPRING_DATASOURCE_*`, `SPRING_DATA_REDIS_*`, `JWT_SECRET` (use a long random secret in production).
4. Run:

```bash
mvn spring-boot:run
```

## First admin user

Registration creates `USER` accounts only. Promote a user to admin in MySQL:

```sql
UPDATE users SET role = 'ADMIN' WHERE email = 'you@example.com';
```

## Main HTTP endpoints

| Area | Base path |
|------|-----------|
| Auth | `POST /api/auth/register`, `POST /api/auth/login` |
| Boards | `/api/boards` (CRUD, join, members, invite preview `GET /api/boards/invite/{token}`) |
| Public feed | `GET /api/boards/feed/public` |
| Whiteboard | `/api/whiteboard/boards/{boardId}` — `PUT /canvas`, `POST /images`, `GET /exports/pdf`, `GET /exports/png`, presence |
| Chat | `GET/POST /api/boards/{boardId}/chat` |
| Files | `GET /api/files/{filename}` (uploaded images) |
| Admin | `GET /api/admin/stats`, `GET /api/admin/users` (`ROLE_ADMIN`) |

## WebSocket (STOMP)

- Endpoint: `ws://host:port/ws`
- Connect with header: `Authorization: Bearer <jwt>`
- Subscribe: `/topic/board.{boardId}`
- Send: `/app/board/{boardId}/action` with body `{ "type": "DRAW|CURSOR|CHAT|...", "payload": { } }`
- **DRAW / UNDO_REDO / SYNC** require **edit** rights (owner or member with `EDITOR`/`OWNER`). **CURSOR / CHAT / PRESENCE** require **access** only.

## Configuration

See `src/main/resources/application.yml` for datasource, Redis, JWT, and `app.upload-dir` / `app.invite-base-url`.

## License

Proprietary / your choice.

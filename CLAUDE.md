# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Stack

- Spring Boot 3.2.0, Java 17, Maven (no wrapper — use `mvn`)
- MyBatis-Plus 3.5.9 + MySQL 9.7.0 (`mysql-connector-j`)
- Flyway for DB migrations, JJWT 0.12.5 for JWT (dependency present but not yet wired into auth)
- JUnit 5 + Mockito (no test classes exist yet)

## Commands

```bash
mvn compile              # build
mvn test                 # run tests
mvn spring-boot:run      # start dev server on :8080
```

The app connects to MySQL at `localhost:3306/test` (user `root`/`root`). No test DB profile or in-memory DB is configured — a running MySQL instance is required for both dev and tests.

## Architecture

Entrypoint: `com.example.demo.DemoApplication` — `@SpringBootApplication` with `@MapperScan("com.example.demo.database.mapper")`.

### Data layer (MyBatis-Plus)

Each DB table maps to: an entity class in `database/entity/`, a mapper interface in `database/mapper/` extending `BaseMapper<T>`, and a Flyway migration in `resources/db/migration/`.

Five tables, deployed via Flyway in order:
- `user` — user accounts (username, password stored as plaintext)
- `user_login_info` — tracks consecutive failed login attempts per user, with optional `locked_until`
- `user_login_history` — audit log of every login attempt (SUCCESS/FAILED, IP, reason)
- `image` — uploaded images (URL, title)
- `tag` + `image_tag_rel` — tags with many-to-many relationship to images

Custom mapper SQL lives on the mapper interfaces via `@Select`/`@Delete` annotations. `ImageMapper.findByTags` supports AND/OR tag filtering with pagination via a dynamic `<script>` SQL block. `TagMapper.findHotTags` returns tags ranked by usage count.

MyBatis-Plus is configured with `map-underscore-to-camel-case: true` and MySQL pagination interceptor (`MybatisPlusConfig`). SQL logging is enabled via `StdOutImpl`.

### Controllers

- `HelloController` (`@RestController`) — `GET /hello` → `"hello spring"`
- `AuthController` (`@Controller`) — session-based auth with captcha:
  - `GET /captcha` — generates a 4-char CAPTCHA image, stores code in `HttpSession`
  - `POST /login` — validates username/password/captcha, logs attempt to `user_login_history`, tracks failures in `user_login_info`
  - `POST /register` — creates user (min 6-char password), checks uniqueness
  - `GET /dashboard` — forwards to `/index.html`
  - Passwords are stored and compared as **plaintext** (no hashing)
- `ImageController` (`@RestController`, `/api`) — CRUD for images + tag browsing:
  - `POST /api/images` — upload image with optional title and tags
  - `GET /api/images` — search/filter by tags with pagination (`?tags=a,b&mode=and|or`)
  - `GET /api/images/{id}` / `DELETE /api/images/{id}` — get/delete single image
  - `GET /api/tags` — all tags; `GET /api/tags/hot` — top N tags by usage

### Static assets

`src/main/resources/static/` contains `index.html` and `login.html` — served directly by Spring Boot as static resources.

### DTOs

`ImageDto` wraps an `Image` entity plus its associated `Tag` list. `UploadImageRequest` is the POST body for image uploads.

## Key things to know

- **No password hashing**: passwords are stored and compared as plaintext in `AuthController`. The `jjwt` dependency is available but JWT-based auth is not implemented.
- **No test classes exist**: `src/test/` is empty. The `spring-boot-starter-test` and Mockito dependencies are declared but unused.
- **Three Flyway migrations** are already applied (V0.0.1–V0.0.3). New schema changes should follow the `V<version>__<description>.sql` naming convention.

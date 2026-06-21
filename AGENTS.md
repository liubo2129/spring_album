# AGENTS.md — spring_test

## Stack

- Spring Boot 3.2.0, Java 17, Maven (no wrapper — use `mvn`)
- MyBatis-Plus 3.5.9 + MySQL (`mysql-connector-j` 9.7.0)

## Entrypoint

`com.example.demo.DemoApplication` — standard `@SpringBootApplication`

## Commands

```bash
mvn compile          # build
mvn test             # run tests (see Note)
mvn spring-boot:run  # start dev server on :8080
```

**Note:** No test files exist yet. Tests requiring the MySQL datasource (configured at `localhost:3306/test`, user `root`/`root`) will fail without a running MySQL instance — no test DB profile or in-memory DB is configured.

## Structure

```
src/main/java/com/example/demo/
  DemoApplication.java
  controller/
    HelloController.java   # GET /hello → "hello spring"
    AuthController.java    # POST /login (JSON), GET /dashboard (forward)
src/main/resources/
  application.yml          # server.port=8080, MySQL datasource
```

## Files to update when adding real credentials

`src/main/resources/application.yml:8-11` — datasource URL, username, password

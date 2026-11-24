# Video 4: Postgres, Flyway and Spring Data JDBC

Give the app a real database: Postgres from Docker Compose, tables from Flyway, and Spring Data JDBC repositories.

**Start:** `04-start` · **Answer:** `04-end` · **Needs:** JDK 27 and Docker

Each step below is one commit on `04-end`. To copy a step, run its command from your clone.

## New in Spring Boot 4

- Flyway has its own starter, `spring-boot-starter-flyway`. Without it, migrations quietly don't run.
- Each starter has a test starter, like `spring-boot-starter-data-jdbc-test`.

## 1. Add the starters

```bash
git restore --source=origin/04-end~4 -- pom.xml src
```

Data JDBC, Flyway, the PostgreSQL driver, Docker Compose, and Testcontainers. Docker Compose is off in tests, so Testcontainers gives the tests their own Postgres.

## 2. Start Postgres with Docker Compose

```bash
git restore --source=origin/04-end~3 -- compose.yaml src
```

Run the app. Boot starts Postgres 18 for you.

## 3. Create the tables

```bash
git restore --source=origin/04-end~2 -- src
```

The log says Flyway applied 1 migration.

## 4. Add the records

Type `Speaker` in `src/main/java/dev/danvega/vegacon/speaker/Speaker.java`:

```java
package dev.danvega.vegacon.speaker;

import org.springframework.data.annotation.Id;

public record Speaker(
        @Id Long id,
        String name,
        String email,
        String jobTitle,
        String company,
        String bio,
        String githubUsername,
        String avatarUrl) {
}
```

Then copy `Conference` and `Submission`:

```bash
git restore --source=origin/04-end~1 -- src
```

## 5. Add the repositories

Type `SpeakerRepository` in the same package:

```java
package dev.danvega.vegacon.speaker;

import java.util.Optional;

import org.springframework.data.repository.ListCrudRepository;

public interface SpeakerRepository extends ListCrudRepository<Speaker, Long> {

    Optional<Speaker> findByGithubUsername(String githubUsername);

}
```

Then copy the other two:

```bash
git restore --source=origin/04-end -- src
```

## Check your work

```bash
./mvnw test
```

```bash
docker compose exec postgres psql -U vegacon -c '\dt'
```

You see five tables, plus `flyway_schema_history`.

## Using a coding agent?

```text
Add PostgreSQL with Spring Data JDBC to this Spring Boot 4 app: the Data JDBC, Flyway,
PostgreSQL, Docker Compose and Testcontainers dependencies, a compose.yaml with postgres:18
and a named volume, and lifecycle-management start-only. Add a Flyway migration for the tables
conference, speaker, submission, session and schedule_break. Add @Id records for Conference,
Speaker and Submission, and a ListCrudRepository for each, with findByGithubUsername on
SpeakerRepository. Make sure ./mvnw test passes.
```

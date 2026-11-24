# Video 10: Configuration

Tour VegaCon's typed settings, then turn on lazy JDBC connections with one setting from Spring Boot 4.1.

**Start:** `10-start` · **Answer:** `10-end` · **Needs:** JDK 27 and Docker

## New in Spring Boot 4

- `spring.datasource.connection-fetch: lazy` (Boot 4.1) borrows a JDBC connection only when SQL runs.

## 1. Tour the settings

The settings are already done on `10-start`. Nothing to type here.

They used to be constants in code, like `CfpRules.MAX_SUBMISSIONS_PER_SPEAKER = 3` and a hard-coded list of rooms. Now they live in `application.yaml`:

```yaml
vegacon:
  today: 2026-10-01
  cfp:
    max-submissions-per-speaker: 3
    closing-soon-days: 7
  rooms:
    - name: Main Hall
      seats: 1200
    - name: Cuyahoga
      seats: 400
    - name: Erie
      seats: 250
```

And bind to a record in `VegaconProperties.java`:

```java
@Validated
@ConfigurationProperties("vegacon")
public record VegaconProperties(@NotNull @Valid Cfp cfp, @NotEmpty List<@Valid Room> rooms,
        LocalDate today) {

    public record Cfp(@Min(1) int maxSubmissionsPerSpeaker, @Min(0) int closingSoonDays) {
    }
```

- `max-submissions-per-speaker` in YAML binds to `maxSubmissionsPerSpeaker` in Java.
- `@Validated` checks the values on startup. Set `max-submissions-per-speaker: 0` and the app stops with a clear message.
- The configuration processor in the `pom.xml` lets the IDE complete and explain each `vegacon.*` setting.
- `vegacon.today` sets the date the app treats as today, so the call for papers stays open in the demo.

## 2. Add a performance profile

Create `src/main/resources/application-performance.yaml`:

```yaml
spring:
  datasource:
    connection-fetch: lazy
```

A profile file only overrides what it lists. Everything else still comes from `application.yaml`.

Normally a transaction takes a connection from the pool as soon as it starts. With `lazy`, it waits for the first SQL statement. A transaction that never runs SQL never takes one.

## 3. Prove it with a test

```bash
git restore --source=origin/10-end -- src
```

Open `LazyJdbcConnectionTests`. The first test starts a transaction, runs no SQL, and expects the pool to have zero active connections.

First, see the default. Comment out `@ActiveProfiles("performance")` and run it:

```bash
./mvnw test -Dtest=LazyJdbcConnectionTests
```

Both tests fail:

```text
expected: 0
 but was: 1
```

The transaction took a connection the moment it started, before any SQL ran.

Now put `@ActiveProfiles("performance")` back and run it again. Both tests pass:

- A transaction with no SQL never takes a connection.
- The first statement takes one, and the end of the transaction gives it back.

Hikari's pool holds 10 connections by default. Without `lazy`, every `@Transactional` method that returns early or answers from a cache still holds one of them.

## Check your work

```bash
./mvnw test
```

All 46 tests pass.

## Using a coding agent?

```text
Add a "performance" profile to this Spring Boot 4 app that sets
spring.datasource.connection-fetch: lazy, and a test that counts Hikari's active connections to
show a transaction with no SQL borrows none. Make sure ./mvnw test passes.
```

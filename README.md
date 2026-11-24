# Video 5: Sample data and a real schedule

Load VegaCon 2027 from a JSON file, and serve `GET /api/schedule` from Postgres.

**Start:** `05-start` · **Answer:** `05-end` · **Needs:** JDK 27 and Docker

Each step below is one commit on `05-end`. To copy a step, run its command from your clone.

## New in Spring Boot 4

- Jackson 3 lives in the `tools.jackson` packages.
- Boot gives you a `JsonMapper` that already knows `LocalDate` and `LocalTime`. No modules to register.

## 1. Add the sample data file

```bash
git restore --source=origin/05-end~4 -- src
```

35 speakers, 54 talks, and 7 breaks.

## 2. Load it with the JsonMapper

```bash
git restore --source=origin/05-end~3 -- src
```

The line to type, in `SampleDataLoader`:

```java
SampleData data = jsonMapper.readValue(file.getInputStream(), SampleData.class);
```

The loader skips a database that already has a conference.

## 3. Put the talks on the schedule

```bash
git restore --source=origin/05-end~2 -- src
```

## 4. Join sessions, talks and speakers in Program

```bash
git restore --source=origin/05-end~1 -- src
```

## 5. Serve the schedule from Postgres

```bash
git restore --source=origin/05-end -- src
```

## Check your work

```bash
./mvnw spring-boot:run
```

```bash
curl localhost:8080/api/schedule
```

You see 39 sessions. Restart the app: the log says the data is already loaded.

Changed the JSON file? Run `docker compose down -v` to start fresh.

## Using a coding agent?

```text
In this Spring Boot 4 app, load src/main/resources/data/vegacon-2027.json into Postgres on
startup, only when the conference table is empty, with the auto-configured Jackson 3 JsonMapper.
Add Session and ScheduleBreak records and repositories, and a Program service that returns the
scheduled talks with their speakers. Serve GET /api/schedule from Program, keeping the
Schedule and Session records. Make sure ./mvnw test passes.
```

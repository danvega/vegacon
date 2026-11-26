# Video 17: Spring Data AOT

Generate VegaCon's repository queries at build time, so they're code you can read and debug. Then start the app about 3 times faster with the JDK's AOT cache.

**Start:** `17-start` · **Answer:** `17-end` · **Needs:** JDK 27 and Docker

## New in Spring Boot 4

- Spring Data AOT repositories write each repository query as Java source at build time.

## 1. Add an AOT build

```bash
git restore --source=origin/17-end -- pom.xml src
```

This adds two things:

- An `aot` profile in `pom.xml` that runs Spring's AOT step on the regular JDK. No GraalVM needed.
- A `JdbcDialect` bean in `VegaconApplication`. AOT runs at build time, before there's a database to ask, so we tell it we use Postgres.

Build the jar:

```bash
./mvnw -Paot clean package -DskipTests
```

## 2. Read the generated queries

`SessionRepository` has one query, written as a method name:

```java
List<Session> findByConferenceIdOrderByStartsAt(Long conferenceId);
```

Without AOT, Spring Data reads that name when the app starts and builds the query in memory. Now open `target/spring-aot/main/sources/dev/danvega/vegacon/schedule/SessionRepositoryImpl__AotRepository.java`:

```java
public List<Session> findByConferenceIdOrderByStartsAt(Long conferenceId) {
    Criteria criteria = Criteria.where("conferenceId").is(conferenceId);
    StatementFactory.SelectionBuilder builder = getStatementFactory().select(Session.class)
            .orderBy(Sort.by(Sort.Order.asc("startsAt"))).filter(criteria);
    ...
}
```

Each of the 10 queries in VegaCon's 6 repositories gets a method like this. It also shows up in stack traces. When this query fails, the trace without AOT ends in Spring Data:

```text
at org.springframework.data.jdbc.repository.query.PartTreeJdbcQuery.execute(PartTreeJdbcQuery.java:188)
```

With AOT, it points at a line you can open:

```text
at dev.danvega.vegacon.schedule.SessionRepositoryImpl__AotRepository.findByConferenceIdOrderByStartsAt(SessionRepositoryImpl__AotRepository.java:35)
```

## 3. Start faster

Docker Compose support isn't in the jar, so point the jar at Postgres yourself:

```bash
docker compose up -d postgres
```

```bash
export SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:$(docker compose port postgres 5432 | sed 's/.*://')/vegacon SPRING_DATASOURCE_USERNAME=vegacon SPRING_DATASOURCE_PASSWORD=vegacon
```

Start the jar the normal way, and note the time in `Started VegaconApplication in ... seconds`. Stop it with Ctrl+C.

```bash
java -jar target/vegacon-0.0.1-SNAPSHOT.jar
```

Now build the JDK's AOT cache. The cache needs plain jars, so unpack the app first:

```bash
java -Djarmode=tools -jar target/vegacon-0.0.1-SNAPSHOT.jar extract --destination target/app
```

Do a training run. It starts the app with the code from step 1, stops once it's up, and saves what the JVM loaded to `app.aot`:

```bash
java -XX:AOTCacheOutput=target/app/app.aot -Dspring.aot.enabled=true -Dspring.context.exit=onRefresh -jar target/app/vegacon-0.0.1-SNAPSHOT.jar
```

Start from the cache:

```bash
java -XX:AOTCache=target/app/app.aot -Dspring.aot.enabled=true -jar target/app/vegacon-0.0.1-SNAPSHOT.jar
```

On an Apple silicon Mac with JDK 27:

| Start | Started in |
|---|---|
| `java -jar` | 2.0 s |
| Spring AOT (`-Dspring.aot.enabled=true`) | 1.7 s |
| JDK AOT cache (`-XX:AOTCache`) | 0.9 s |
| Both | 0.7 s |

## Check your work

```bash
./mvnw test
```

All 90 tests pass.

## Good to know

- Build the cache again after every new jar. The JDK won't use a cache that doesn't match the jar.
- Telemetry doesn't reach Grafana when you run the jar, because Docker Compose support is off.
- With the cache, Tomcat logs a warning that `ParallelWebappClassLoader` couldn't register as parallel capable. The app still works.
- If IntelliJ can't build after an AOT build, run `./mvnw clean`, then Build → Rebuild Project.

## Using a coding agent?

```text
Add an "aot" Maven profile to this Spring Boot 4 app that runs process-aot on the regular JVM,
so Spring Data generates the repository queries at build time. Then show me how to start the
jar with a JDK AOT cache. Make sure ./mvnw test passes.
```

# VegaCon

VegaCon is the website for a made-up developer conference, built to teach Spring Boot 4. It's the demo app for the **Getting Started with Spring Boot 4** course.

The conference isn't real, but the app is. It has a schedule, speaker pages, a call for papers (CFP), an organizer dashboard, a versioned API, and an optional AI chat. Sample data and demo logins are included. There are no real tickets or payments.

Tested with Java 27, Spring Boot 4.2.0, and Spring AI 2.0.2.

## What's inside

**The stack:** Spring Boot 4.2 on Java 27, Spring MVC with JTE templates, Spring Data JDBC, PostgreSQL 18, Flyway, Spring Security, Spring AI, and OpenTelemetry with Grafana. Pages render on the server with plain CSS and a little JavaScript.

**Spring Boot 4 features you can see working:**

- **Modular starters**, such as `spring-boot-starter-webmvc` and `spring-boot-starter-restclient`
- **Jackson 3** loads the sample data from JSON
- **Null safety** with JSpecify, checked at compile time by NullAway
- **API versioning** for the schedule API, by path or header
- **HTTP interface clients** that call a fake GitHub
- **`@Retryable` and `@ConcurrencyLimit`**, built into Spring Framework 7
- **Virtual threads**, with a side-by-side timing demo
- **Spring Security**, with three roles and a custom login page
- **Docker Compose support**, which starts Postgres and Grafana for you
- **The OpenTelemetry starter**, which sends traces, logs, and metrics to Grafana
- **Spring AI**, for a chat that answers from the real schedule
- **Testing** with `MockMvcTester` and Testcontainers

## What you need

- **JDK 27**
- **Docker**, running

You don't need to install Maven. The project includes the Maven wrapper (`./mvnw`).

## Run it

1. Make sure Maven runs on JDK 27. The `java.version` in the pom only sets the version the code compiles for. It doesn't pick the JDK that runs Maven.

   With [SDKMAN!](https://sdkman.io), run this in the project folder. The `.sdkmanrc` file picks Oracle JDK 27, and `sdk env install` downloads it if you don't have it yet:

   ```sh
   sdk env install
   sdk env
   ```

   Without SDKMAN!, point `JAVA_HOME` at JDK 27. On macOS:

   ```sh
   export JAVA_HOME=$(/usr/libexec/java_home -v 27)
   ```

   Run `./mvnw -v` to check which Java version Maven uses. If it's older than 27, the build fails with `release version 27 not supported`.

2. From the project folder, start the app:

   ```sh
   ./mvnw spring-boot:run
   ```

   On Windows, use `mvnw.cmd` instead of `./mvnw`.

3. Open [localhost:8090](http://localhost:8090).

On the first run, Spring Boot starts PostgreSQL and Grafana in Docker, creates the tables, and loads the sample data. You don't set up a database yourself. The first run also downloads the Grafana image, which is close to 1 GB.

The finished app runs on port 8090, so your own course app can use the usual 8080 at the same time. If 8090 is taken, pick another port:

```sh
./mvnw spring-boot:run -Dspring-boot.run.arguments=--server.port=8091
```

### Demo logins

| Username | Password | Role |
|---|---|---|
| `dvega` | `dvega` | Organizer (can also do everything a speaker can) |
| `lenak` | `lenak` | Speaker |
| `jordan` | `jordan` | Attendee |

The app treats October 1, 2026 as today (`vegacon.today` in `application.yaml`), so the call for papers is always open. Remove that line to use the real date.

Anyone can browse the schedule and speakers without logging in. Speakers submit talks. Organizers accept or reject talks and run the GitHub refresh demo.

## Things to try

### Submit a talk

Log in as `lenak` and open **Call for papers**. Try a description that's too short to see the validation messages. A speaker can submit up to 3 talks.

### Refresh speakers from GitHub

Log in as `dvega`. The dashboard has two buttons that refresh every speaker from a fake GitHub that runs inside the app. It's slow on purpose, and every 5th call fails.

- **One at a time** calls GitHub for each speaker in turn.
- **Virtual threads** gives each speaker its own thread. `@ConcurrencyLimit` keeps it to 10 calls at once.

The dashboard shows how long each run took, the retries, the failures, and the most calls at once.

### Watch it in Grafana

The app sends traces, logs, and metrics to Grafana with OpenTelemetry. Open [localhost:3000](http://localhost:3000). There's no login.

1. Run one of the GitHub refreshes above.
2. In Grafana, open **Explore** and pick **Tempo**. Search for the `vegacon` service and open the `http post /organizer/github/refresh` trace.
3. One at a time looks like a staircase. Virtual threads run in waves of 10. A 503 from the fake GitHub, and its retry, show up as extra spans.
4. Pick **Loki** to read the logs. Each log line has a trace ID that links back to its trace.
5. Pick **Prometheus** for metrics. Try `vegacon_submissions_pending` (talks that need a decision), or `vegacon_submissions_total` after you submit a talk.

### Call the API

```sh
curl -i http://localhost:8090/api/schedule
curl -i -H 'API-Version: 2' http://localhost:8090/api/schedule
curl -i http://localhost:8090/api/v2/schedule
curl -i http://localhost:8090/api/versions
```

- **Version 1** is the default. It shows one speaker per talk and sends headers saying it's going away.
- **Version 2** shows every speaker on a talk, including co-speakers.
- A version in the URL wins over the `API-Version` header.

### Ask VegaCon (optional)

The chat in the lower right corner of every page needs an OpenAI key. Set it, then restart the app:

```sh
export OPENAI_API_KEY=your-key
```

Without a key, the app still works, and the chat says it isn't set up. Calls go to your OpenAI account. The model is set in `application.yaml`.

## Run the tests

Make sure Docker is running, then:

```sh
./mvnw test
```

The tests start their own PostgreSQL, so your local data is safe. They don't need an OpenAI key. `GitHubSyncTests` runs the app on port 18181, so keep that port free.

## Stop or reset

PostgreSQL and Grafana keep running after you stop the app. To stop them:

```sh
docker compose stop
```

To wipe the database and start fresh, run the commands below. This deletes any talks you submitted.

```sh
docker compose down -v
./mvnw spring-boot:run
```

## Project layout

The code is organized by feature, under `src/main/java/dev/danvega/vegacon`:

| Package | What it does |
|---|---|
| `conference` | The conference, its dates, and the CFP window |
| `speaker` | Speaker profiles |
| `submission` | The call for papers form and submissions |
| `schedule` | The schedule, speaker pages, and talk pages |
| `organizer` | The organizer dashboard |
| `github` | The GitHub client, the fake GitHub, and the refresh |
| `api` | The versioned schedule API |
| `ask` | The Ask VegaCon chat |
| `security` | Logins and roles |
| `observability` | Sends logs to OpenTelemetry |
| `seed` | Loads the sample data |
| `home`, `ticket` | The home page, info pages, and tickets page |

Templates are in `src/main/jte`. Database migrations are in `src/main/resources/db/migration`.

## The course

This branch, `main`, is the finished app. The course builds it from an empty start.spring.io project, one feature per video, adding each starter only when a video needs it.

The finished app runs on port 8090, so you can keep it open while your own course app runs on 8080.

The slides from the videos are in [slides/spring-boot-4-crash-course.pdf](slides/spring-boot-4-crash-course.pdf).

## Going further

These are optional lessons that build on the regular app.

### Sample data

The sample data lives in `src/main/resources/data/vegacon-2027.json`. The app loads it only into an empty database. After you edit it, [reset the database](#stop-or-reset) to see your changes.

There's also a SQL copy of the same data, for a lesson on seeding with Flyway. After editing the JSON, rebuild the SQL copy:

```sh
./mvnw -Pgenerate-sql-seed test-compile
```

### Lazy JDBC connections with a Spring profile

The `performance` profile turns on lazy JDBC connections, new in Boot 4.1:

```sh
./mvnw spring-boot:run -Dspring-boot.run.profiles=performance
```

Spring loads `application.yaml`, then applies the overrides in `application-performance.yaml`. That file sets `spring.datasource.connection-fetch: lazy`. A transaction then borrows a pooled connection only when it runs its first SQL statement. `LazyJdbcConnectionTests` shows the difference.

### Spring Data AOT repositories

Generate repository query implementations at build time:

```sh
./mvnw -Paot clean package
```

This runs Spring's AOT processing on the regular JDK. No GraalVM is needed. Look at `target/spring-aot/main/sources/dev/danvega/vegacon/speaker/SpeakerRepositoryImpl__AotRepository.java` to see the generated code for `SpeakerRepository`.

To run the generated code, start Postgres and look up its port:

```sh
docker compose up -d postgres
docker compose port postgres 5432
```

AOT fixes the beans at build time, including how the app finds the database. So pass the database settings yourself. Replace `PORT` with the port from the last step:

```sh
./mvnw -Paot spring-boot:run \
  -Dspring-boot.run.jvmArguments=-Dspring.aot.enabled=true \
  -Dspring-boot.run.arguments="--spring.docker.compose.enabled=false --spring.datasource.url=jdbc:postgresql://localhost:PORT/vegacon --spring.datasource.username=vegacon --spring.datasource.password=vegacon"
```

Look for `Starting AOT-processed VegaconApplication` in the log, then open `/speakers`. Telemetry doesn't reach Grafana in this mode, because Docker Compose support is off.

When you're done, go back to normal with `./mvnw clean spring-boot:run`.

## Troubleshooting

- **Maven uses the wrong Java** (`release version 27 not supported`). Run `sdk env`, or check `JAVA_HOME`, then run `./mvnw -v`.
- **Port 3000 is taken.** Grafana needs it. Stop whatever uses it, or change `3000:3000` in `compose.yaml` to another port, such as `3001:3000`.
- **The app won't start from your IDE after `./mvnw spring-boot:run`.** Run `./mvnw process-resources`, or rebuild the project in your IDE.
- **IntelliJ can't build after an AOT build.** It reports missing classes such as `OtelCurrentTraceContext` in a `__BeanDefinitions.java` file. IntelliJ compiles the generated AOT code without the runtime-only jars. Run `./mvnw clean`, then Build → Rebuild Project.
- **A file you deleted or renamed still seems to be there.** Run `./mvnw clean test`.

Template and CSS changes show up when you refresh the page, as long as you run with `./mvnw spring-boot:run`.

## Speaker photos

VegaCon is made up, but some of its speakers are real people. Their talks and time slots are invented for the demo. Their photos come from public profiles and are shown in black and white:

| Speaker | Photo source |
|---|---|
| Alina Yurenko | [Spring I/O](https://2026.springio.net/speakers/) |
| Chris DeMars | [Sessionize](https://sessionize.com/) |
| Chris Judd | [Sessionize](https://sessionize.com/) |
| Cora Iberkleid | [Sessionize](https://sessionize.com/), via Devnexus |
| Craig Walls | [ÜberConf](https://uberconf.com/conference/denver/2026/07/speakers/craig_walls) |
| Dan Vega | His own photo |
| Daniel Garnier-Moiroux | [Spring I/O](https://2026.springio.net/speakers/) |
| DaShaun Carter | [Sessionize](https://sessionize.com/dashaun/) |
| James Ward | [Spring I/O](https://2026.springio.net/speakers/) |
| Josh Long | [Spring I/O](https://2026.springio.net/speakers/josh-long/) |
| Nate Schutta | [ntschutta.io](https://ntschutta.io/), edited with AI to match the black and white lineup |
| Paul Bakker | JavaOne 2026 |
| Spencer Gibb | [Sessionize](https://sessionize.com/) |
| Venkat Subramaniam | [agiledeveloper.com](https://agiledeveloper.com/web) |

Every other speaker is fictional, and their portraits are AI-generated.

## Deploying the live site

The course doesn't cover deployment. If you're curious how the public site runs, see [DEPLOY.md](DEPLOY.md).

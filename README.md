# Video 16: Observability

See traces, logs, and metrics for VegaCon in Grafana.

**Start:** `16-start` · **Answer:** `16-end` · **Needs:** JDK 27 and Docker, and port 3000 free

## New in Spring Boot 4

- `spring-boot-starter-opentelemetry` brings traces, metrics, and logs over OTLP in one starter.

## 1. Copy the finished code

There's nothing to type in this video. Copy it all:

```bash
git restore --source=origin/16-end -- pom.xml compose.yaml src
```

Reload Maven and restart the app.

## 2. The starter

One dependency in `pom.xml`:

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-opentelemetry</artifactId>
</dependency>
```

## 3. Grafana in Docker Compose

One service in `compose.yaml`:

```yaml
grafana-lgtm:
  image: 'grafana/otel-lgtm:0.33.1'
  ports:
    - '3000:3000'
    - '4317'
    - '4318'
```

That container runs Grafana with Tempo (traces), Loki (logs), and Prometheus (metrics). Boot's Docker Compose support finds its OTLP ports, so there's no endpoint to set.

## 4. See it in Grafana

Open [localhost:3000](http://localhost:3000), then go to **Explore**.

- **Tempo:** run a GitHub refresh as `dvega`. Its trace holds every GitHub call.
- **Loki:** the app's logs, each with its trace ID.
- **Prometheus:** query `vegacon_submissions_pending`, the talks that still need a decision.

## What else the code adds

- `management.tracing.sampling.probability: 1.0` keeps every trace. Boot keeps 1 in 10 by default.
- `ContextExecutorService.wrap(...)` in `GitHubSync` carries the trace into each virtual thread from video 13.
- The OpenTelemetry Logback appender sends logs. Boot exports logs, but it doesn't collect them.
- `SubmissionMetrics` adds the pending gauge and a `vegacon.submissions` counter.
- `management.observations.enable.spring.security: false` drops a span for each security filter.
- `spring.docker.compose.start.skip: never` makes Boot start Grafana even when Postgres is already running.

## Check your work

```bash
./mvnw test
```

All 90 tests pass.

## Good to know

- The Logback appender's version has to match the OpenTelemetry version Boot manages. The comment in `pom.xml` says which. Move them together when you upgrade Boot.

## Using a coding agent?

```text
Add observability to this Spring Boot 4 app: spring-boot-starter-opentelemetry, grafana/otel-lgtm
in compose.yaml, every trace kept, the trace carried into GitHubSync's virtual threads, logs sent
with the OpenTelemetry Logback appender, a vegacon.submissions counter, and no Spring Security
spans. Make sure ./mvnw test passes.
```

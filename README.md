# Video 14: API versioning

Add co-speakers in version 2 of the schedule API, and keep version 1 working.

**Start:** `14-start` · **Answer:** `14-end` · **Needs:** JDK 27 and Docker

Each step below copies the code from a commit on `14-end`. Run its command from your clone.

## New in Spring Boot 4

- API versioning is built into Spring Framework 7: `version = "2"` on a mapping.
- `spring.mvc.apiversion.default` sets the version for clients that send none.
- `RestClient` and `RestTestClient` can send a version on every request.

## 1. Add co-speakers to the database

A talk can now have more than one speaker. This adds a `co_speaker` table (`V2__add_co_speakers.sql`), a `CoSpeaker` entity, and two talks with co-speakers in the sample data.

```bash
git restore --source=origin/14-end~6 -- src
```

Reset the database once, so the loader runs again:

```bash
docker compose down -v
```

## 2. Show every speaker on a talk

`ScheduledTalk` gets a `speakers()` list, and the talk page shows all of them. Open the talk "Fundamentals of Software Engineering in the age of AI" to see two speakers.

```bash
git restore --source=origin/14-end~5 -- src
```

The mobile app still gets one speaker per talk from `GET /api/schedule`. Changing that JSON would break the app people already have. So we add a version 2 instead.

## 3. Add version 2, asked for with a header

The parts to type. In `application.yaml`, under `spring`:

```yaml
mvc:
  apiversion:
    default: 1
```

The first mobile app never sends a version. Without a default, its requests get a 400.

In `ScheduleApiController`, mark the endpoint you have as version 1:

```java
@GetMapping(path = "/api/schedule", version = "1")
```

Create `ApiVersioningConfig` in the `api` package, to say how clients ask for a version:

```java
@Configuration(proxyBeanMethods = false)
class ApiVersioningConfig implements WebMvcConfigurer {

    @Override
    public void configureApiVersioning(ApiVersionConfigurer configurer) {
        configurer.useRequestHeader("API-Version");
    }

}
```

Then copy the rest of the step. It adds the version 2 endpoint, which lists every speaker:

```bash
git restore --source=origin/14-end~4 -- src
```

Both endpoints share a path. Only the version is different:

```java
@GetMapping(path = "/schedule", version = "1")
ScheduleV1 scheduleV1() {

@GetMapping(path = "/schedule", version = "2")
ScheduleV2 scheduleV2() {
```

Try both:

```bash
curl localhost:8080/api/schedule
```

```bash
curl -H 'API-Version: 2' localhost:8080/api/schedule
```

The same talk in each:

```text
v1: {"title":"Fundamentals of Software Engineering in the age of AI","speaker":"Nate Schutta",...}
v2: {"title":"Fundamentals of Software Engineering in the age of AI","speakers":[{"name":"Nate Schutta","github":"ntschutta"},{"name":"Dan Vega","github":"danvega"}],...}
```

## 4. Ask for a version in the path too

Some clients can't set headers, so `/api/v2/schedule` works too. In `ApiVersioningConfig`, add the path before the header. The first one to find a version wins:

```java
configurer
    .usePathSegment(1, path -> path.value().matches("/api/v\\d+/.*"))
    .useRequestHeader("API-Version");
```

The check keeps the path resolver off pages like `/talks/3`. Each mapping also gets a second path, `"/{version}/schedule"`.

```bash
git restore --source=origin/14-end~3 -- src
```

```bash
curl localhost:8080/api/v2/schedule
```

## 5. Tell clients version 1 is going away

A `StandardApiVersionDeprecationHandler` adds three headers to every version 1 response. It also adds `GET /api/versions`, which the `Link` header points to.

```bash
git restore --source=origin/14-end~2 -- src
```

```bash
curl -i localhost:8080/api/schedule
```

```text
HTTP/1.1 200
Deprecation: @1790222400
Link: </api/versions>; rel="deprecation"; type="application/json"
Sunset: Sun, 31 Jan 2027 05:00:00 GMT
```

Version 1 still works. The headers only warn.

## 6. Call the API from a client

The client side is new too. `MobileAppClientTests` sets the version once, and every request sends it:

```java
RestTestClient newApp = client.mutate()
    .apiVersionInserter(ApiVersionInserter.useHeader("API-Version"))
    .defaultApiVersion(2)
    .build();
```

`RestClient` has the same two methods.

```bash
git restore --source=origin/14-end -- src
```

## Check your work

```bash
./mvnw test
```

All 64 tests pass.

## Good to know

- The sample data only loads into an empty database. That's why step 1 needs `docker compose down -v`.

## Using a coding agent?

```text
Add co-speakers and a version 2 of GET /api/schedule to this Spring Boot 4 app. Keep version 1
as it is. Version 2 lists every speaker. Use Spring Framework 7 API versioning: the API-Version
header or /api/v2/schedule, path first, default version 1, and deprecation headers on version 1.
Make sure ./mvnw test passes.
```

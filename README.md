# Video 12: Calling GitHub

Refresh speaker profiles from GitHub with an HTTP interface client, and retry when GitHub fails.

**Start:** `12-start` · **Answer:** `12-end` · **Needs:** JDK 27 and Docker

Each step below is one commit on `12-end`. To copy a step, run its command from your clone.

## New in Spring Boot 4

- HTTP interface clients need `spring-boot-starter-restclient`.
- `@ImportHttpServices` registers a client, and `spring.http.serviceclient.*` configures it.
- Retries are built into Spring Framework 7: `RetryTemplate` and `@Retryable`.

## 1. Add the RestClient starter

```bash
git restore --source=origin/12-end~5 -- pom.xml
```

Restart the app.

## 2. Add a fake GitHub inside the app

```bash
git restore --source=origin/12-end~4 -- src
```

```bash
curl localhost:8080/fake-github/users/danvega
```

## 3. Describe the GitHub API as an interface

Type `src/main/java/dev/danvega/vegacon/github/GitHub.java`:

```java
@HttpExchange(accept = "application/vnd.github+json")
public interface GitHub {

    @GetExchange("/users/{username}")
    GitHubUser user(@PathVariable String username);

}
```

Then copy the rest of the step:

```bash
git restore --source=origin/12-end~3 -- src
```

## 4. Refresh every speaker, one at a time

```bash
git restore --source=origin/12-end~2 -- src
```

Log in as `dvega` and click "Refresh one at a time". A few calls fail.

## 5. Retry with RetryTemplate

```bash
git restore --source=origin/12-end~1 -- src
```

## 6. Swap it for @Retryable

Type on `GitHubProfiles.fetch`:

```java
@Retryable(includes = HttpServerErrorException.class, maxRetries = 3, delay = 100, multiplier = 2)
```

Then copy the rest:

```bash
git restore --source=origin/12-end -- src
```

## Check your work

```bash
./mvnw test
```

All 50 tests pass. Run the refresh again: retries, and no failures.

## Using a coding agent?

```text
Add a GitHub client to this Spring Boot 4 app with spring-boot-starter-restclient. Use the
existing FakeGitHubController at /fake-github. Write a GitHub HTTP interface with one
@GetExchange for /users/{username}, registered with @ImportHttpServices. Add a "Refresh one at
a time" button on the organizer dashboard, and retry 5xx errors 3 times with @Retryable.
Make sure ./mvnw test passes.
```

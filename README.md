# Video 13: Virtual threads and performance

Run every request on a virtual thread with one setting, then make the GitHub refresh fast.

**Start:** `13-start` · **Answer:** `13-end` · **Needs:** JDK 27 and Docker

## 1. Run every request on a virtual thread

Add one setting to `application.yaml`:

```yaml
spring:
  threads:
    virtual:
      enabled: true
```

Restart the app. Log in as `dvega` and click **Refresh one at a time**. Watch the thread name in the log.

Before:

```text
WARN ... [nio-8080-exec-4] .w.s.m.a.ResponseStatusExceptionResolver : Resolved [...503...]
```

After:

```text
WARN ... [mcat-handler-13] .w.s.m.a.ResponseStatusExceptionResolver : Resolved [...503...]
```

Tomcat stops using its pool of 200 threads. Each request gets its own virtual thread, named `tomcat-handler-13` and so on. The log cuts names to 15 characters.

But the refresh still takes about 23 seconds.

## 2. Give each speaker its own virtual thread

Spring runs each request on a virtual thread. Inside that request, `GitHubSync` still calls GitHub one speaker at a time. Virtual threads make waiting cheap, but they don't split up the work. That part is our code.

The part to type, in `GitHubSync.refresh`:

```java
try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
    futures = onGitHub.stream().map(s -> executor.submit(() -> refresh(s, stats))).toList();
}
```

Then copy the rest of the step. It adds a second button to the dashboard:

```bash
git restore --source=origin/13-end -- src
```

Click both buttons. One at a time takes about 23 seconds. With virtual threads, about 3.

## Check your work

```bash
./mvnw test
```

All 52 tests pass.

## Using a coding agent?

```text
Make the GitHub refresh in this Spring Boot 4 app faster. Turn on
spring.threads.virtual.enabled, then add a VIRTUAL_THREADS mode that runs each speaker on its
own virtual thread, with at most 10 GitHub calls at once, and a second button on the
dashboard. Make sure ./mvnw test passes.
```

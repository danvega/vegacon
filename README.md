# Video 3: Your first endpoint

Add `GET /api/schedule`, which returns the conference and three talks as JSON.

**Start:** `03-start` · **Answer:** `03-end` · **Needs:** JDK 27

Type along. Each step is one commit on `03-end`.

## 1. Add two records

`src/main/java/dev/danvega/vegacon/api/Session.java`:

```java
package dev.danvega.vegacon.api;

import java.time.LocalDateTime;

public record Session(String title, String speaker, String room, LocalDateTime startsAt) {
}
```

`src/main/java/dev/danvega/vegacon/api/Schedule.java`:

```java
package dev.danvega.vegacon.api;

import java.util.List;

public record Schedule(String conference, List<Session> sessions) {
}
```

## 2. Add the controller

`src/main/java/dev/danvega/vegacon/api/ScheduleApiController.java`:

```java
package dev.danvega.vegacon.api;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
class ScheduleApiController {

    @GetMapping("/api/schedule")
    Schedule schedule() {
        return new Schedule("VegaCon 2027", List.of());
    }

}
```

## 3. Return three sessions

Replace `List.of()` with three talks:

```java
return new Schedule("VegaCon 2027", List.of(
        new Session("Fundamentals of Software Engineering in the age of AI", "Nate Schutta and Dan Vega",
                "Main Hall", LocalDateTime.of(2027, 6, 9, 9, 0)),
        new Session("Keynote: Spring Boot 4 in production", "Maren Albrecht", "Main Hall",
                LocalDateTime.of(2027, 6, 9, 16, 15)),
        new Session("Closing keynote: the next ten years of Java at work", "Yuki Sato", "Main Hall",
                LocalDateTime.of(2027, 6, 10, 16, 15))));
```

Add `import java.time.LocalDateTime;`.

## Check your work

```bash
./mvnw spring-boot:run
```

```bash
curl localhost:8080/api/schedule
```

You see `"conference": "VegaCon 2027"` and three sessions.

## Using a coding agent?

```text
In this Spring Boot 4 app, add GET /api/schedule in the package dev.danvega.vegacon.api.
Add records Session(String title, String speaker, String room, LocalDateTime startsAt) and
Schedule(String conference, List<Session> sessions), and a @RestController that returns
"VegaCon 2027" with three hard-coded sessions. Don't add dependencies.
```

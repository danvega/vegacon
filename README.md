# Video 6: Web pages with JTE

Show the schedule, the speakers, and each talk as pages in the browser.

**Start:** `06-start` · **Answer:** `06-end` · **Needs:** JDK 27 and Docker

The templates, CSS, JTE and DevTools are already here. Every page is a 404 until a controller feeds it.

Each step below is one commit on `06-end`. To copy a step, run its command from your clone.

## 1. Add the home page

`landing.jte` asks for a `Conference conference` and a `List<TrackSummary> tracks`.

Type `src/main/java/dev/danvega/vegacon/home/TrackSummary.java`:

```java
package dev.danvega.vegacon.home;

import dev.danvega.vegacon.submission.Track;

public record TrackSummary(Track track, long sessions) {
}
```

Then `LandingController.java` in the same package:

```java
@Controller
class LandingController {

    private final Conferences conferences;

    private final Program program;

    LandingController(Conferences conferences, Program program) {
        this.conferences = conferences;
        this.program = program;
    }

    @GetMapping("/")
    String landing(Model model) {
        Conference conference = conferences.current();
        List<ScheduledTalk> talks = program.talks(conference);
        List<TrackSummary> tracks = Arrays.stream(Track.values())
            .map(track -> new TrackSummary(track, talks.stream().filter(t -> t.submission().track() == track).count()))
            .toList();
        model.addAttribute("conference", conference);
        model.addAttribute("tracks", tracks);
        return "pages/landing";
    }

}
```

Open [localhost:8080](http://localhost:8080). Or copy the step:

```bash
git restore --source=origin/06-end~3 -- src
```

## 2. Show the schedule page

```bash
git restore --source=origin/06-end~2 -- src
```

## 3. Show the speakers page and a page per speaker

```bash
git restore --source=origin/06-end~1 -- src
```

## 4. Show the talk page

```bash
git restore --source=origin/06-end -- src
```

## Check your work

Click through the schedule, a talk, and a speaker. [/talks/99999](http://localhost:8080/talks/99999) is a 404 page. Edit a template and refresh: no restart needed.

## Using a coding agent?

```text
This Spring Boot 4 app has finished JTE templates in src/main/jte. Don't change them. Write
the controllers and view models their @param lines need: GET /, /schedule (day, track and
format filters), /speakers, /speakers/{id} and /talks/{id}, using the existing Program service.
A talk or speaker that isn't on the schedule is a 404. Make sure ./mvnw test passes.
```

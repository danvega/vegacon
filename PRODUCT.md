# VegaCon

Dan is starting his own conference. VegaCon is the app that runs it: the conference, the call for papers (CFP), speaker submissions, reviews, and the schedule.

It is also the demo app for the Spring Boot 4 Crash Course. Dan builds it on camera with a coding agent, working from this file.

## Purpose

- **Viewers** learn Spring Boot 4 by building a real app the way people build now. The agent types. You learn to read what it wrote and make the calls.
- **In the story,** Dan needs one place to open a CFP, collect talks, review them, and publish a schedule.

## The app in one story

1. Dan creates VegaCon 2027 with its dates and CFP window.
2. A speaker signs up. VegaCon pulls their avatar and bio from GitHub.
3. The speaker submits a talk: title, description, level, format, and track.
4. VegaCon rejects a 10-word description, and any talk sent after the CFP closes.
5. Reviewers score each submission from 1 to 5.
6. Dan accepts the best talks and gives each one a room and a time slot.
7. Anyone can read the published schedule.

Bonus: a speaker pastes a rough talk idea, and AI turns it into a proper submission.

```http
POST /conferences                      # Dan creates VegaCon 2027
POST /speakers                         # a speaker signs up
POST /conferences/1/submissions        # the speaker submits a talk
POST /submissions/7/reviews            # a reviewer scores it
POST /submissions/7/accept             # Dan accepts it
POST /conferences/1/sessions           # Dan schedules it
GET  /conferences/1/schedule           # anyone reads the schedule
```

## Data model (first draft)

Start with three tables. The rest arrive when the story needs them.

```mermaid
erDiagram
    CONFERENCE ||--o{ SUBMISSION : receives
    CONFERENCE ||--o{ SESSION : schedules
    SPEAKER ||--o{ SUBMISSION_SPEAKER : gives
    SUBMISSION ||--|{ SUBMISSION_SPEAKER : "is given by"
    SUBMISSION ||--o{ REVIEW : gets
    SUBMISSION ||--o| SESSION : "becomes"
    USERS ||--o| SPEAKER : "signs in as"
    USERS ||--o{ REVIEW : writes

    CONFERENCE {
        bigint id PK
        text name
        text city
        date starts_on
        date ends_on
        timestamptz cfp_opens_at
        timestamptz cfp_closes_at
    }
    SPEAKER {
        bigint id PK
        text name
        text email UK
        text bio
        text company "optional"
        text github_username "optional"
        text avatar_url "optional, from GitHub"
    }
    SUBMISSION {
        bigint id PK
        bigint conference_id FK
        text title
        text description "the abstract"
        text level "BEGINNER, INTERMEDIATE, ADVANCED"
        text format "TALK, WORKSHOP, LIGHTNING"
        text track "SPRING, JAVA, AI, ..."
        text status "SUBMITTED, ACCEPTED, REJECTED, WITHDRAWN"
        timestamptz submitted_at
    }
    SUBMISSION_SPEAKER {
        bigint submission_id FK
        bigint speaker_id FK
    }
    REVIEW {
        bigint id PK
        bigint submission_id FK
        text reviewer FK "username"
        int score "1 to 5"
        text comment
    }
    SESSION {
        bigint id PK
        bigint conference_id FK
        bigint submission_id FK "one session per talk"
        text room
        timestamptz starts_at
        timestamptz ends_at
    }
    USERS {
        text username PK "a speaker's email"
        text password
        text role "ORGANIZER, REVIEWER, SPEAKER"
    }
```

When each table shows up:

- **First:** `conference`, `speaker`, and `submission`. A submission starts with a single `speaker_id`.
- **Reviews and decisions:** `review`, plus the submission's `status`.
- **Schedule:** `session`. Rooms stay a text field for now.
- **Co-speakers (API v2):** `submission_speaker` replaces `speaker_id`, through a Flyway migration.
- **Security:** `users`.

The abstract is stored as `description` because `abstract` is a reserved word in Java.

## Where the Spring Boot 4 topics land

| VegaCon moment | Spring Boot topic |
|---|---|
| Create the project and a first endpoint | start.spring.io, the webmvc starter, modular starters |
| Conferences, speakers, and submissions as records, in memory | records, REST controllers, Jackson 3 |
| A 10-word description, or a talk sent after the CFP closes | Bean Validation, ProblemDetail |
| CFP rules as settings, such as 3 talks per speaker | @ConfigurationProperties, profiles |
| Submissions survive a restart | Spring Data JDBC, Flyway, Docker Compose, type-safe sorting |
| A speaker lookup by email that returns null | JSpecify null safety |
| Avatar and bio from GitHub | HTTP interface clients, @Retryable, @ConcurrencyLimit, SSRF filter |
| Co-speakers without breaking old clients | API versioning |
| Speakers edit only their own talks, and only Dan accepts | Spring Security (new) |
| Tests for all of it | MockMvcTester, RestTestClient, @MockitoBean, Testcontainers |
| The night the CFP closes | virtual threads, lazy JDBC connections, Spring Data AOT |
| Ask VegaCon, a chat on every page | Spring AI ChatClient, tools, advisors, chat memory |
| A rough idea becomes a proper submission | Spring AI structured output (bonus) |
| Watch the whole app: traces, logs, submission counts | OpenTelemetry, Actuator, metrics (expanded) |

## First useful result

Dan can create VegaCon 2027 and take a talk submission. Data lives in memory at this point.

- `POST /conferences` creates VegaCon 2027 with its dates and CFP window.
- `POST /conferences/{id}/submissions` saves a talk while the CFP is open.
- `GET /conferences/{id}/submissions` lists it.

## Non-goals

- **Tickets and payments:** not now. The app stays free of payment keys and safe for beginners.
- **Email notifications:** not now.
- **Tickets and sponsors as data:** the landing page shows them as static content.
- **Many organizers running many conferences:** outside this project's purpose.
- **Messaging, microservices, GraphQL, gRPC, native image, cloud deploy, deep Spring AI:** outside this course, carried over from the July plan.

## Decisions

Carried over from the July plan for the course. Reopen any of them if VegaCon changes the picture.

- Spring Boot 4.1 on Java 25, with Maven. (Changed on 2026-09-24: JDK 27.)
- Spring Data JDBC, no JPA. Records as entities. Aggregates point at each other by id.
- Postgres through Docker Compose. Flyway from the first table.
- Package by feature: conference, speaker, submission, review, schedule.
- Start minimal. Only the webmvc starter at first. Every other starter arrives when the app needs it.

New on 2026-09-23:

- VegaCon replaces BeanCounter as the course app.
- Built on camera with a coding agent working from this file. The agent types. Dan explains the code and decides.
- Security and observability each get their own section.

New on 2026-09-24:

- VegaCon gets a web UI, built from the design in `design/vegacon-screens.html` ("direction 3a"). This replaces the "API only" non-goal.
- Spring Boot 4.1.1 on JDK 27. JTE (`jte-spring-boot-starter-4`) works with Boot 4.1, so no need to drop to 4.0.
- Server-rendered JTE templates in `src/main/jte`, plain CSS, no JavaScript.
- Postgres 18 through Docker Compose. Testcontainers for tests.
- Sample data for VegaCon 2027 loads from `data/vegacon-2027.json` through a `CommandLineRunner` and Boot's `JsonMapper` (Jackson 3), when the database is empty. No profile or extra config file. The same data as SQL stays in `db/seed`, unused for now. The course shows JSON first, then the Flyway seed as a second approach.
- Null safety: every package is `@NullMarked` (JSpecify), and NullAway fails the build on null mistakes in main code. Tests are excluded.
- The CFP rules follow the design: a description of 280 to 2,000 characters (not 10 words), up to 3 talks per speaker.
- Keynote is a format, but speakers can't pick it. Keynotes are invited.
- VegaCon 2027 is in Cleveland, OH (Lakeside Hall, fictional), June 8 to 10, on Eastern time. Prices in USD. US date and time formats.
- Postgres data lives in a named Docker volume, `postgres-data`.
- Configuration is YAML (`application.yaml`), not properties.
- Use virtual threads wherever they help. The switch (`spring.threads.virtual.enabled`) is saved for "The night the CFP closes", so the course can show the before and after.
- Speaker and talk pages are public only for scheduled talks. Talks in review stay private.
- Security (2026-09-24): secure by default with Spring Security. Three roles: SPEAKER (call for papers), ATTENDEE (tickets), ORGANIZER (`/organizer`). A role hierarchy lets an ORGANIZER do everything a SPEAKER and an ATTENDEE can. The organizer login `dvega` maps to Dan's speaker profile (`danvega`). Demo users in memory, and no real accounts are planned: `dvega`/`dvega` (organizer), `lenak`/`lenak` (speaker, Lena Kowalski), `jordan`/`jordan` (attendee). Speakers log in with their GitHub username. A VegaCon-styled login page lists the demo logins. It's a demo, so no heavy security requirements.
- GitHub refresh (2026-09-24): the fake GitHub lives inside VegaCon, not in a separate app. The organizer gets two buttons (one at a time, virtual threads) so viewers compare the time. Retries are taught with `RetryTemplate` first, then refactored to `@Retryable`. The `RetryTemplate` version is kept in course-notes.md.
- Ask VegaCon (2026-09-24): a chat widget in the lower right of every page, in plain JavaScript. OpenAI (`gpt-6-luna`, with reasoning off so tools work) through Spring AI 2.0.1. Only questions about the conference: `OnTopicGuard` refuses off-topic questions and prompt tricks without calling OpenAI, and the system prompt backs it up. Anyone can ask, with a CSRF token. Without `OPENAI_API_KEY`, the app still starts and the chat says it isn't set up.
- The course has no "Ship it" section (2026-09-24). Dan will deploy VegaCon, but the course won't cover packaging or deployment.
- Schedule: both conference days run 9:00 AM to 5:00 PM Eastern, with a keynote to open and close each day. Tuesday is the full-day workshop day. The JSON seed is the source of truth. `db/seed/R__seed_vegacon_2027.sql` is the same data as SQL, generated by `tools/generate-sql-seed.py`, and `SqlSeedTests` fails if they drift. It's ready for the Flyway seed lesson.
- Tickets: VegaCon is fictional, so "Get a ticket" leads to `/tickets` (ATTENDEE only). It explains the event isn't real and links to the course, the repo, and Spring docs.
- Errors: the JSON API answers with RFC 9457 problem details. Web pages use `error.jte`. Settings and the seed file are checked with Bean Validation.
- API versioning: `GET /api/schedule` has version 1 (`speaker`) and version 2 (`speakers` array). Clients send the version in the path (`/api/v2/schedule`) or the `API-Version` header, and the path wins. No version means 1. Version 1 is deprecated with a sunset of Jan 31, 2027. The co-speaker data model change is not done: version 2 lists one speaker for now.
- Data model additions for the screens: `conference.venue`, `conference.time_zone`, `speaker.job_title`, and a `schedule_break` table for coffee and lunch. `review` and `users` still wait for their sections.

## Open questions

1. **Outside API:** decided on 2026-09-24. GitHub, through a fake GitHub inside VegaCon. See Current state.
2. **Login:** form login for now (see Decisions). "Sign in with GitHub" is still an option later.
3. **Versioning story:** decided on 2026-09-24. See Decisions.
4. **The REST API:** the screens work today, but the JSON endpoints in "The app in one story" are not built yet. The code panels on each page show them as if they were.
5. **One conference or yearly editions?** Lean: allow many (VegaCon 2027, 2028). It costs nothing extra.

## Current state

- Built on 2026-09-24: the landing page, schedule, speakers, speaker detail, talk detail, submit a talk, and my submissions. The designed screens match the mockups at 1440 and 390 wide. Speaker and talk detail follow the same design system.
- The submit form checks description length, missing fields, the 3-talk limit, and the CFP window. A closed CFP returns 409.
- No login yet. The app acts as the speaker in `vegacon.signed-in-as` (maren-albrecht).
- Organizer dashboard (`/organizer`): counts by status and the talks that need a decision, with Accept and Reject. Organizers land there after logging in. Scoring talks 1 to 5 and scheduling accepted talks come later.
- Refresh speakers from GitHub (2026-09-24): two buttons on the dashboard, one at a time or with virtual threads, with the time, retries, failures, and most calls at once. It calls a fake GitHub inside VegaCon (`/fake-github`) through an HTTP interface client, with `@Retryable` and `@ConcurrencyLimit(10)`. The fake's latency and failure dials are in `vegacon.fake-github`.
- Ask VegaCon (2026-09-24): the chat widget answers from the real schedule and speaker list through four tools. Tested with a stand-in model, and checked by hand against OpenAI in the browser.
- Not designed or built yet: reviewer scores, scheduling accepted talks, and most of the REST API. Only `GET /api/schedule` (versions 1 and 2) and `GET /api/versions` exist.
- Run it: `export JAVA_HOME=$(/usr/libexec/java_home -v 27)`, then `./mvnw spring-boot:run`. Docker Compose starts Postgres. `./mvnw test` needs Docker too.
- The BeanCounter repo at `/Users/vega/dev/projects/bean-counter` is retired and stays on disk.
- Open items that must survive between sessions live in `.shipit/open.md` (for example, the downloadable static HTML for viewers).
- Next: Dan reviews the screens. Then sign-up, or the REST API.

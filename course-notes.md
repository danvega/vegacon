# Course notes

Things worth showing viewers while building VegaCon. Each note says what happened, why it matters, and how to show it.
Newest notes go at the bottom of each section.

## Project setup

### JTE works on Spring Boot 4.1. You don't need 4.0.

- **What:** it's easy to assume JTE lags behind Boot and pin to 4.0.x. It doesn't. JTE ships a starter per Boot generation.
- **Show:** `gg.jte:jte-spring-boot-starter-4` (version 3.2.4) in `pom.xml`. The `-3` starter is for Boot 3.
- **Why it matters:** picking the wrong starter is the most common reason JTE "doesn't work" on a new Boot version.

### Maven can't find JDK 27 on its own

- **What:** JDK 27 lives outside sdkman on this machine, so `./mvnw` compiles with the wrong JDK and fails.
- **Show:** `export JAVA_HOME=$(/usr/libexec/java_home -v 27)` before `./mvnw`.
- **Why it matters:** `java.version` in the pom only sets the target. It doesn't pick the JDK that runs Maven.

### YAML instead of properties

- **What:** we moved `application.properties` to `application.yaml`. Same keys, grouped by prefix, and lists (like the rooms) read much better.
- **Watch out:** Maven doesn't delete old build output. The stale `target/classes/application.properties` was still on the classpath next to the new YAML, so Spring would load both. Delete it, or run `./mvnw clean`.

### IntelliJ shows errors, but Maven compiles

- **What:** after the coding agent edited `Conference` and `Submission` a few times in quick succession, IntelliJ flagged `new Conference(...)` with "cannot be applied to" errors. Maven compiled and every test passed. IntelliJ had kept stale index data for those files.
- **Fix:** File → Invalidate Caches… → Invalidate and Restart.
- **Rule of thumb:** when the IDE and `./mvnw compile` disagree, trust Maven, then clear the IDE's caches.

## Fast feedback while developing

### JTE dev mode: edit a template, refresh, done

- **What:** `gg.jte.development-mode: true` makes JTE read templates from `src/main/jte` and recompile one when it changes. No restart.
- **Show:** change some text in `pages/speakers.jte`, refresh the browser.
- **Watch out:** dev mode finds templates relative to the working directory, so run the app from the project folder. It also writes compiled templates to `jte-classes/`, which is in `.gitignore`. A packaged jar needs precompiled templates instead (`gg.jte.use-precompiled-templates`). You can't turn on both.

### CSS changes need `addResources`

- **What:** templates reloaded, but CSS didn't. Spring served `static/` from `target/classes`, so a CSS edit needed a rebuild.
- **Show:** `<addResources>true</addResources>` on `spring-boot-maven-plugin`. Now `./mvnw spring-boot:run` serves `src/main/resources` directly.
- **Why it matters:** a nice before/after moment. Edit CSS, refresh, nothing. Add one line, and it works.
- **Gotcha (it bit us):** `addResources` also *deletes* the copied resources from `target/classes`, so they aren't on the classpath twice. IntelliJ runs from `target/classes`. After a `./mvnw spring-boot:run`, starting the app from IntelliJ failed with "Property: vegacon.rooms ... must not be empty" and Flyway's "no migration could be resolved". `application.yaml` and the migrations were gone.
- **Fix:** Build > Rebuild Project in IntelliJ, or `./mvnw process-resources`. Passing `-Dspring-boot.run.addResources=false` doesn't help, because the value in the pom wins.
- **Another way to get live CSS:** `--spring.web.resources.static-locations=file:src/main/resources/static/` serves static files straight from `src` and leaves `target/classes` alone. The coding agent's preview uses this now.

### DevTools restarts the app when Java changes

- **What:** `spring-boot-devtools` watches the classpath and restarts in about half a second (the logs show "Started ... in 0.368 seconds").
- **Show:** change a controller, compile (or build in IntelliJ), watch the log say "Restarting due to class path changes".
- **Worry that didn't happen:** DevTools loads your classes in a separate class loader, and JTE compiles templates against its own. That can clash with a ClassCastException. We tested pages before and after restarts, and it was fine.
- **Surprise:** with `addResources` on, `src/main/resources` is on the classpath too. So a new Flyway migration file triggers a restart, and Flyway applies it right away. Good for a demo. Bad if you save a half-written migration.

### DevTools warning: "Failed to determine a suitable driver class"

- **What:** every DevTools restart logged a WARN about `inMemoryDatabaseShutdownExecutor`. DevTools checks whether the database is in-memory (like H2) so it can shut it down. With Docker Compose there's no `spring.datasource.url`, so the check can't work out a driver.
- **Fix:** `spring.datasource.driver-class-name: org.postgresql.Driver`. Docker Compose still supplies the URL, user, and password.
- **Why it matters:** it looks like a real error in the console. It's harmless, but viewers will see it and worry.

## Data

### Seed data from JSON with Jackson 3's `JsonMapper`

- **What:** a Spring Boot 4 feature to show off. `SampleDataLoader` is a `CommandLineRunner`. On startup it reads `data/vegacon-2027.json` into records (`SampleData`) and saves them through the repositories. It skips when the database already has data.
- **Show:**
  - The import is `tools.jackson.databind.json.JsonMapper`. Jackson 3 moved from `com.fasterxml.jackson` to `tools.jackson`. Annotations like `@JsonView` kept their old package.
  - Inject the `JsonMapper` Boot configures. Don't `new` one, or you skip Spring's settings.
  - `LocalDate`, `LocalTime`, and `LocalDateTime` just work. Jackson 2 needed the `JavaTimeModule` registered by hand.
  - `readValue` throws an unchecked `JacksonException`, so there's no try/catch around it.
- **Design choice:** times in the JSON are local, like `"starts": "09:00"` on `"day": "2027-06-09"`, because that's how a person writes a schedule. The loader converts them with the conference's time zone.

### Keep sample data apart from the schema

- **What:** Flyway only runs the schema in `db/migration` (the default location). The same sample data as SQL sits in `db/seed/R__seed_vegacon_2027.sql`, which nothing loads yet.
- **Show later:** seeding with Flyway as a second approach. Add `db/seed` to `spring.flyway.locations` and turn off the JSON loader.
- **Why `R__` and not `V3__`:** version numbers are shared across every location. The old seed was `V2`, and when co-speakers added schema `V2__add_co_speakers.sql`, turning on the seed would have failed with "Found more than one migration with version 2". A repeatable migration has no version. Flyway runs it after all the versioned ones, and again whenever the file changes, so it starts with `truncate ... restart identity cascade`.
- **Keeping two copies honest:** the JSON is the source of truth. `tools/generate-sql-seed.py` writes the SQL from it, and `SqlSeedTests` starts the app with `db/seed` turned on and compares every speaker, talk, session, co-speaker, and break with the JSON. Change one room in the SQL and the test names the talk and both rooms.
- **Gotcha, again:** Maven doesn't delete old files from `target/classes`. The deleted `V2__seed_vegacon_2027.sql` was still there, and Flyway found two version 2s. `./mvnw clean` fixes it.
- **Watch out when you do:** both approaches insert the same speakers, so switching on a database that already has data fails on duplicate emails. Switch on a fresh database: `docker compose down -v`, then start the app. Going the other way, Flyway only warns that the database is "newer than the latest available migration", and the JSON loader skips because data exists.

### Setting Flyway locations replaces the default

- **What:** Flyway's default location is `classpath:db/migration`. Setting `spring.flyway.locations` replaces it. It doesn't add to it.
- **Show:** list only `classpath:db/seed`, and the seed fails on missing tables. Remove the setting, and you get the tables but no sample data. You need both in the list.

### Never edit a migration after it ran

- **What:** Flyway stores a checksum for every applied migration. Edit `V2` after it ran, and the app won't start ("Migration checksum mismatch").
- **Show:** write a new `V3__...sql` instead.
- **The exception:** before anything is shared, you can edit a migration and rebuild your local database. We did this to move VegaCon from Rotterdam to Cleveland: edit `V2`, run `docker compose down -v`, start the app. Only do this while the data is throwaway.

### A migration can point at files that aren't there yet

- **What:** `V3__speaker_portraits.sql` set every speaker's `avatar_url` to `/images/speakers/<name>.jpg`. The images hadn't landed yet, so every avatar was a broken image.
- **Why it matters:** data and files can get out of sync. The avatar template could fall back to initials when an image is missing.

### One app stopping shouldn't stop the database for everyone

- **What happened:** Dan's app in IntelliJ found Postgres already running and shared it. Seconds later another copy of the app shut down, and Boot's Docker Compose support ran `docker compose stop`, which is its default. Dan's app failed on startup with `FATAL: terminating connection due to administrator command`.
- **Fix:** `spring.docker.compose.lifecycle-management: start-only`. Boot still starts Postgres if it isn't running, but never stops it. Stop it yourself with `docker compose stop` when you're done.
- **Why it matters:** with DevTools, tests, and more than one app running, "start and stop" is the wrong default for a shared dev database.

### Give Postgres a named volume

- **What:** without a volume in `compose.yaml`, the data lives in an anonymous volume tied to the container. `docker compose down` removes the container, and the data goes with it.
- **Fix:** a named volume, `postgres-data`. Now `docker compose down` keeps the data. Only `docker compose down -v` deletes it.
- **Postgres 18 gotcha:** mount the volume at `/var/lib/postgresql`, not `/var/lib/postgresql/data` like older versions. The 18 image keeps its data in `/var/lib/postgresql/18/docker`, and it refuses to start if you mount the old path.
- **Show:** submit a talk, run `docker compose down`, start the app, and the talk is still there.

## Performance

### Use virtual threads where they help

- **What:** Dan wants virtual threads wherever they make sense. In Spring Boot 4 it's one setting, `spring.threads.virtual.enabled: true`. Tomcat, `@Async`, and scheduled tasks then run on virtual threads.
- **Plan:** it's saved for the section "The night the CFP closes" in PRODUCT.md, so viewers see the before and after. Load-test the submit form with platform threads, flip the switch, and run it again.
- **Where it pays off:** blocking I/O, such as JDBC calls and the GitHub API lookup for avatars and bios. It won't speed up CPU-bound work. The GitHub refresh shows it first (see "Calling other services").
- **Watch out:** the connection pool still limits database concurrency. Thousands of virtual threads will queue on Hikari's default of 10 connections. Show that in the load test.

## Calling other services

### An HTTP interface client, set up the Boot 4 way

- **What:** `GitHub` is a plain Java interface with `@GetExchange("/users/{username}")`. `@ImportHttpServices(group = "github", types = GitHub.class)` in `GitHubConfig` turns it into a bean. No factory code.
- **Why it matters:** in Boot 3 you built a `RestClient`, then an `HttpServiceProxyFactory`, then the proxy, by hand. Now the group name ties the interface to YAML under `spring.http.serviceclient.github`: `base-url`, `default-header`, `read-timeout`.
- **Gotcha:** it needs `spring-boot-starter-restclient`. With Boot 4's modular starters, `webmvc` doesn't bring it along.
- **Gotcha:** DevTools restarts on code changes, not new dependencies. After adding the starter, stop the app and start it again.
- **How to show:** point `base-url` at `https://api.github.com` and fetch `danvega`. Then point it back at the fake.

### Why a fake GitHub, and why inside the app

- **What:** `FakeGitHubController` answers `/fake-github/users/{username}` from the seed file. Two YAML dials: `vegacon.fake-github.latency` (500ms) and `fail-every` (every 5th request gets a 503).
- **Why:** the speakers are fictional, and their usernames might belong to real strangers. The real API also allows only 60 calls an hour without a token.
- **Counting beats dice:** failing every Nth request instead of a random 20% keeps demos and tests repeatable. One at a time with `fail-every: 2`, exactly 23 of 24 speakers need one retry, and the test says so.

### Virtual threads: 15 seconds becomes 2

- **What:** the organizer dashboard has two buttons. "Refresh one at a time" calls GitHub for each speaker in turn. "Refresh with virtual threads" gives each speaker its own virtual thread with `Executors.newVirtualThreadPerTaskExecutor()`.
- **Numbers from a real run:** 24 speakers at 500ms each. One at a time took 15.4 s. Virtual threads took 2.1 s.
- **Why:** the work is almost all waiting on the network. A virtual thread that waits costs almost nothing, so we can have one per call.
- **Tip:** closing the executor (try-with-resources) waits for every task. After that, `Future.resultNow()` never blocks.

### `@ConcurrencyLimit`: cheap threads, polite client

- **What:** `@ConcurrencyLimit(10)` on `GitHubProfiles.fetch` lets 10 calls in at once. The rest wait their turn. It's new in Spring Framework 7 and needs `@EnableResilientMethods`.
- **Why:** virtual threads make it easy to fire 10,000 calls at once. GitHub would rate-limit us, so we cap it.
- **How to show:** the dashboard shows "Most at once". It's 1 one at a time and 10 with virtual threads. Comment out the annotation and run the tests: the peak goes past 10 and `virtualThreadsRefreshMuchFasterThanOneAtATime` fails.

### Retries: `RetryTemplate` first, then `@Retryable`

- **What:** Spring Retry is no longer needed. Spring Framework 7 has retries built in, in two styles.
- **Step 1, `RetryTemplate` (org.springframework.core.retry).** Good for showing each piece:

  ```java
  private final RetryTemplate retryTemplate = new RetryTemplate(RetryPolicy.builder()
      .includes(HttpServerErrorException.class)
      .maxRetries(3)
      .delay(Duration.ofMillis(100))
      .multiplier(2)
      .build());

  @ConcurrencyLimit(10)
  public GitHubUser fetch(String username, SyncStats stats) {
      try {
          return retryTemplate.execute(() -> stats.call(() -> gitHub.user(username)));
      }
      catch (RetryException ex) {  // checked: thrown when the retries run out
          throw new GitHubUnavailable(username, ex.getLastException());
      }
  }
  ```

- **Step 2, `@Retryable` (org.springframework.resilience.annotation).** Same policy, one line:

  ```java
  @ConcurrencyLimit(10)
  @Retryable(includes = HttpServerErrorException.class, maxRetries = 3, delay = 100, multiplier = 2)
  public GitHubUser fetch(String username, SyncStats stats) {
      return stats.call(() -> gitHub.user(username));
  }
  ```

- **Why only 5xx:** a 503 might work in a moment. A 404 won't, so it fails right away.
- **How to show:** set `fail-every: 5` and click a refresh button. The dashboard shows the retries and zero failures. Then set `fail-every: 1`: every speaker fails, and every speaker keeps their old profile.
- **Same tests, both versions:** `GitHubSyncTests` passed before and after the switch. That's the point of the refactor.

### Testing a client that calls the app itself

- **Gotcha:** the GitHub client reads its base URL on startup, before a random test port is known. `GitHubSyncTests` uses `WebEnvironment.DEFINED_PORT` with `server.port=18181`.
- **Tip:** the fake has a package-private `reset(latency, failEvery)`, so each test turns the dials it needs.

## Spring AI: Ask VegaCon

### The plan: a chat bubble that knows the conference

- **What:** a chat button in the lower right of every page. Visitors ask about the schedule, speakers, rooms, and the CFP. OpenAI answers with Spring AI 2.0.1 and `gpt-6-luna`.
- **Pieces:** `ConferenceGuide` (the `@Tool` methods), `OnTopicGuard` (an advisor), `AskVegaCon` (the `ChatClient`), `AskController` (`POST /ask`), `prompts/ask-vegacon.md` (the system prompt), `tags/ask.jte`, and `js/ask-vegacon.js`.

### Tools: the model never sees the database

- **What:** `ConferenceGuide` has four `@Tool` methods: `conference()`, `schedule(date)`, `findSessions(query)`, and `findSpeakers(name)`. The model decides which to call. Spring AI runs them and hands back the results as JSON.
- **Why it matters:** answers come from the real data, not the model's imagination. Ask "When does the CFP close?" and it calls `conference()` first.
- **Tip:** return small records with plain strings like "10:00 AM to 10:45 AM". The model copies what it gets, so format it the way you want visitors to see it.
- **How to show:** ask "Any talks on virtual threads?" The answer lists both talks with times, rooms, and links.

### The starter turns on six models

- **Gotcha:** `spring-ai-starter-model-openai` sets up chat, embeddings, images, speech, transcription, and moderation. We only chat. Turn the rest off with `spring.ai.model.embedding: none` and friends.
- **Gotcha:** with no API key, every one of those fails at startup, and the whole app is down. We use `api-key: ${OPENAI_API_KEY:missing}`, and `AskVegaCon` answers "set OPENAI_API_KEY" when it sees `missing`. The rest of the site works without a key.
- **Note:** Spring AI 2.0 uses OpenAI's official Java SDK. Properties moved up a level: `spring.ai.openai.chat.model`, not `spring.ai.openai.chat.options.model`.

### Switching models can break tool calling

- **What happened:** Dan switched from `gpt-5-mini` to `gpt-6-luna`, and every question failed with a 400: "Function tools with reasoning_effort are not supported for gpt-6-luna in /v1/chat/completions. To use function tools, use /v1/responses or set reasoning_effort to 'none'."
- **Why:** Spring AI 2.0.1's `OpenAiChatModel` only uses the Chat Completions API. It has no Responses API client. On that API, `gpt-6-luna` can reason or call tools, but not both.
- **Fix:** `spring.ai.openai.chat.reasoning-effort: none`. Answers to schedule questions don't need reasoning. The tools do the work.
- **How to show:** it's a good "read the error message" moment. The model name is one line of YAML, but the model's abilities come with it.

### Guardrails: don't send off-topic questions to OpenAI

- **What:** Dan asked for "only questions about the conference, and if not, don't even send it". A system prompt alone can't do that, because the question has already gone to OpenAI by the time the prompt works.
- **How:** `OnTopicGuard` is a `CallAdvisor` that runs first (`Ordered.HIGHEST_PRECEDENCE`). When a question is off topic, it builds the reply itself and never calls `chain.nextCall(...)`. No model call, no cost.
- **The check:** refuse prompt tricks ("ignore previous instructions", "system prompt"). Then pass a question only if it mentions a conference word or a word from our data (speaker names, talk titles, rooms, tracks).
- **Defense in depth:** the system prompt is the second layer. "Write me a Java program" passes the guard because Java is a track, and then the model politely declines.
- **Order matters:** the guard runs before the chat memory advisor, so a blocked question isn't remembered either.
- **Built-in option:** Spring AI's `SafeGuardAdvisor` blocks a fixed list of words. It's the same idea, but it can't know our speakers and talks.

### Two guardrail bugs worth showing

- **"of" is on topic:** "What's the capital of France?" got through. "of" came from a talk title, "Fundamentals of Software Engineering in the age of AI". Fix: words from our data need 3+ letters (plus "AI").
- **One good question opened the door:** follow-ups like "and after that?" have no conference words, so any short question after an on-topic one passed. In the browser, "Write me a poem about the ocean" reached OpenAI, and the model offered a VegaCon poem instead. Fix: a follow-up must point back with a word like "that", "it", "after", or "there". A test now covers it.
- **Lesson:** a word check is cheap and blocks most junk. It's not perfect. That's why the system prompt stays.

### Calling POST endpoints from JavaScript with CSRF on

- **What:** the layout puts the token in `<meta name="_csrf">` and the header name (`X-CSRF-TOKEN`) in `<meta name="_csrf_header">`. The script sends it as a header on `fetch`.
- **Why:** secure by default means `/ask` needs a CSRF token, like every form. `SecurityConfig` permits anyone to POST to `/ask`, but not without the token.
- **Tip:** the conversation lives in `sessionStorage`, so it survives clicking "See the talk". On the server, `MessageChatMemoryAdvisor` remembers it per HTTP session.
- **Two memories to clear:** restarting the app wipes the server's chat memory, but the browser still shows the old messages. The "New chat" button clears both: the page forgets its messages, and `DELETE /ask` calls `ChatMemory.clear(conversationId)`.

### NullAway catches Spring AI too

- **What:** `request.prompt().getUserMessage().getText()` failed to compile in `OnTopicGuard`. Spring AI 2.0 is null-marked, and `getText()` can return null.
- **Why it matters:** null safety pays off across libraries, not just in our code.

### Testing without OpenAI

- **What:** `AskVegaConTests` swaps in a stand-in `ChatModel` that returns a fixed answer and counts its calls. Set `spring.ai.model.chat=none` so the real OpenAI one isn't created.
- **Why:** free, fast, never flaky. The call count proves an off-topic question never left the app.
- **Gotcha:** a `@TestConfiguration` class is a bean itself. Ours implements `ChatModel`, so adding a `@Bean` that returns `this` made two models.
- **Gotcha:** `MockMvcTester` only runs a request when you assert on it or call `exchange()`. The first follow-up test passed without sending anything.

## Web layer

### Spring Boot's error page picks HTML or JSON

- **What:** `src/main/jte/error.jte` is the error page. Browsers get it. `curl` gets JSON, because Boot looks at the `Accept` header.
- **Show:** open `/nope` in the browser, then `curl localhost:8080/nope`.

### Dates and times follow the conference, not the server

- **What:** the conference row stores its time zone (`America/New_York`). Every time on the page is converted to that zone, and formatted with `Locale.US` ("June 8–10", "Feb 15, 2027, 11:59 PM EST", "9:00 AM").
- **Show:** the schedule says "All times are EDT". That comes from the zone, not a hard-coded string. The CFP deadline says EST because February is winter time.
- **Why it matters:** timestamps are stored as `timestamptz`, which is an instant. Formatting is where the zone and locale come in.

### A 404 from a controller

- **What:** `/speakers/{id}` throws `new ResponseStatusException(HttpStatus.NOT_FOUND)` when there's no public page. Spring renders `error.jte` with status 404.
- **Privacy rule:** a speaker only gets a public page once a talk is on the schedule. Talks still in review never show. The tests check both, using Noah, whose talks aren't scheduled.

### Form controls with no JavaScript

- **What:** the track chips, format cards, and level toggle are plain radio buttons. CSS `:has(input:checked)` styles the selected one.
- **Why it matters:** the whole UI works with no JavaScript, so the course stays about Spring.

### Validation errors a person can act on

- **What:** `@Valid` fills a `BindingResult`. `CfpController` turns it into `Problem` records with a summary and a message, like "Description is too short (142 of 280 characters)".
- **Show:** the page comes back with status 400. A closed CFP comes back with 409, using `new ModelAndView(view, model, HttpStatus.CONFLICT)`.

### JTE templates are typed Java

- **What:** templates declare `@param` types and can use Java pattern matching. The schedule rows are a sealed interface, and the template does `@if(row instanceof Plenary plenary)`.
- **Also:** an attribute whose value is `null` is left out, which makes `aria-current` easy. A boolean `checked="${...}"` renders only when true.

## Null safety

### Turning it on: JSpecify plus NullAway

- **What:** Spring Framework 7 and Boot 4 annotate their APIs with JSpecify, and the JSpecify jar comes with Spring. `@NullMarked` in each `package-info.java` makes "not null" the default, so you only mark what can be null with `@Nullable`.
- **The checker:** annotations alone only give IDE warnings. NullAway, an Error Prone plugin, makes them compile errors. The pom adds Error Prone 2.50.0 and NullAway 0.14.1 to `maven-compiler-plugin`, and `.mvn/jvm.config` opens the javac internals Error Prone needs. It works on JDK 27.
- **Scope:** `OnlyNullMarked=true` checks only marked packages. Tests are excluded (`-XepExcludedPaths`), since null-checking test code is mostly noise.
- **Show:** the first compile after adding `@NullMarked` failed in nine places. Every one was a real question: can this be null?

### The aha: a typo in the JSON file

- **What:** the loader looked up each talk's speaker with `byUsername.get(t.speaker()).requireId()`. `Map.get` returns null for a key that isn't there. So a typo like `"jonas-devris"` in the hand-edited JSON would crash startup with a bare NullPointerException that doesn't say which talk.
- **Show:** put that one-liner back and compile. NullAway stops the build: `dereferenced expression 'byUsername.get(t.speaker())' is @Nullable`. The fix checks for null and throws "Talk "What's actually new in Spring Boot 4" names speaker "jonas-devris", but vegacon-2027.json has no speaker with that GitHub username". `SampleDataLoaderTests` proves it.
- **Why it matters:** the compiler found the bug before anyone ran the app. This is the moment to film.

### An id is null until you save

- **What:** Spring Data JDBC records use `new Speaker(null, ...)` for a new row, so the id is honestly `@Id @Nullable Long id`. NullAway then flags every `speaker.id()` call, around 20 of them.
- **Fix:** one `requireId()` method on each entity states the assumption in one place: a saved row always has an id. It fails with "Speaker isn't saved yet, so it has no id" if that's ever wrong.

### Validation happens at runtime. NullAway works at compile time.

- **What:** `TalkForm` fields are `@Nullable`, because a submitted form can leave them empty. `@NotBlank` and `@NotNull` guarantee values, but only when the request runs. The compiler can't see that.
- **Fix:** `TalkForm.toSubmission(...)` is the one bridge. It's called only after validation passed, and `requireNonNull` tells the compiler what Bean Validation already checked.

### Smaller places worth a mention

- `@RequestParam(required = false)` doesn't tell the compiler anything. Add `@Nullable` too (the schedule's day, track, and format filters).
- JSpecify annotations are type-use, so they work inside generics: `List<@Nullable Card>` is a schedule row where some rooms are empty.
- Spring's own APIs are annotated. `BindingResult.getFieldError()` and `Resource.getFilename()` both return `@Nullable`, so NullAway checks how you use them.
- Overriding a Spring method brings its nullness with it. `OrganizerLandsOnDashboard` overrides Spring Security's `determineTargetUrl`, whose `Authentication` parameter is `@Nullable`. Declaring it non-null failed the build: "parameter authentication is @NonNull, but parameter in superclass method ... is @Nullable".
- `Program` looks up talks and speakers by id. Foreign keys make that safe, but the compiler can't see the database, so it asks for an explicit check with a clear error.

## API versioning

### The scenario

- **Story:** VegaCon ships an attendee mobile app that reads `GET /api/schedule`. Version 1 gives each session one `"speaker": "Maren Albrecht"`. Version 2 gives `"speakers": [{"name": ..., "github": ...}]`, ready for co-speakers. Old app versions stay on phones for months, so both versions run side by side on the same URL.
- **Code:** `ScheduleApiController` has two methods with the same path and `version = "1"` or `version = "2"` on `@GetMapping`. Spring picks the method from the version.

### Two ways to send a version: header first, then path

- **Header:** `curl -H "API-Version: 2" localhost:8080/api/schedule`. Set up with `useRequestHeader("API-Version")`.
- **Path:** `curl localhost:8080/api/v2/schedule`. Set up with `usePathSegment(1, predicate)`. The predicate (`/api/v\d+/.*`) keeps it to versioned URLs, so `/api/schedule` and `/api/versions` aren't read as versions. The mapping lists both paths: `{"/schedule", "/{version}/schedule"}`.
- **Order matters:** resolvers run in the order you add them, and the first one to find a version wins. Path goes first, so `/api/v2/schedule` with `API-Version: 1` returns version 2.
- **Gotcha we hit:** Boot has a property for the header (`spring.mvc.apiversion.use.header`). With the header in YAML and the path in Java, Boot registered the header first, so the header won. The fix was to set up both in `ApiVersioningConfig`, in the order we want.

### Old apps that never sent a version

- **What:** the first mobile app predates versioning, so it sends nothing. `spring.mvc.apiversion.default: 1` treats a missing version as 1, and those phones keep working.
- **Also:** a version the app doesn't support, like `API-Version: 3`, gets a 400.

### Telling clients version 1 is going away

- **What:** `StandardApiVersionDeprecationHandler` adds three headers to every version 1 response:
  - `Deprecation: @1790222400` (deprecated since Sept 24, 2026)
  - `Sunset: Sun, 31 Jan 2027 05:00:00 GMT`
  - `Link: </api/versions>; rel="deprecation"; type="application/json"`
- **Plain words:** the link points to `/api/versions`, which says "Version 1 goes away on January 31, 2027. Switch to version 2, which lists every speaker on a session."
- **Watch out:** the web pages also get the default version, 1. `setRequestPredicate` limits the headers to `/api/` calls. HTTP dates must be GMT, so the sunset date is converted to UTC before it's set.
- **Show:** `curl -i localhost:8080/api/schedule` and point at the three headers.

### The client side

- **What:** `RestClient.builder().apiVersionInserter(ApiVersionInserter.useHeader("API-Version")).defaultApiVersion(2)` sets the version once. Every request sends it. `MobileAppClientTests` runs a new app (version 2) and an old app (no version, gets the Sunset header) against the real server.

## Security

### Secure by default

- **What:** add `spring-boot-starter-security` and nothing else. Every request now needs a login, even the CSS. Boot logs `Using generated security password: ...` for a user called `user`.
- **Show:** in a browser, every page redirects to Spring's built-in "Please sign in" page. With curl you get a `401` instead, because curl doesn't ask for HTML, so Spring answers with HTTP Basic.

### Open it up, one rule at a time

- **What:** `SecurityConfig` has one `SecurityFilterChain`. It opens the public site (pages, CSS, images, the schedule API), then locks the rest by role, and ends with `anyRequest().authenticated()`, so anything new is locked until you open it.
- **Roles:** `SPEAKER` for the call for papers, `ATTENDEE` for tickets, `ORGANIZER` for `/organizer`.
- **Role hierarchy:** a `RoleHierarchy` bean, `RoleHierarchyImpl.withDefaultRolePrefix().role("ORGANIZER").implies("SPEAKER", "ATTENDEE")`, lets an organizer through every `hasRole("SPEAKER")` and `hasRole("ATTENDEE")` rule with no other changes. Show `dvega` getting a 403 on `/cfp`, add the bean, and the page opens.
- **Demo users:** in memory, one per role: `dvega` / `dvega` (organizer), `lenak` / `lenak` (speaker, Lena Kowalski), `jordan` / `jordan` (attendee). Passwords go through `PasswordEncoderFactories.createDelegatingPasswordEncoder()`, so they're stored as `{bcrypt}...` even in a demo.
- **Who is logged in:** a speaker logs in with their GitHub username. `SignedInSpeaker` reads it from the `SecurityContext` and finds the speaker profile. The `vegacon.signed-in-as` placeholder is gone.

### CSRF and "who's logged in" with JTE

- **What:** Spring Security checks a CSRF token on every POST. Thymeleaf adds the hidden field to forms and knows who's logged in on its own. JTE doesn't.
- **First try:** a `@ControllerAdvice` put the token in the model, and every page passed it to the layout as a param. That's a lot of plumbing for one hidden field.
- **Fix:** JTE templates are plain Java, so `CurrentRequest` is a small helper they can call: `CurrentRequest.username()` and `CurrentRequest.csrf()`. A `tags/csrf.jte` tag renders the hidden field, and the layout shows "Log in" or "Log out" on every page with no params. Logging out is a POST too, so the button is a small form.
- **Then the nav jumped:** the avatar and "My submissions" only showed on pages that passed the speaker to the layout. Now `CurrentUserInterceptor`, a `HandlerInterceptor`, looks up the logged-in user's speaker profile once per request and stores it as a request attribute, and `CurrentRequest.user()` reads it. Every page gets the same nav with no params. `SecurityTests.theNavIsTheSameOnEveryPage` keeps it that way.
- **Show:** submit the form without the token and get a 403.

### Our own login page

- **What:** `formLogin(form -> form.loginPage("/login").permitAll())` swaps Spring's default page for ours. A plain controller shows `pages/login.jte`. Spring Security still does the login itself: the form posts to `/login`, and a failure comes back as `/login?error`.
- **Show:** click "Get a ticket" while logged out. You land on the login page, and after logging in as `jordan` you're sent back to `/tickets`. The `?continue` in that URL is Spring Security returning you to the saved request.
- **Test gotcha:** MockMvc doesn't turn a bare `?error` into a request parameter, so the test sends `.param("error", "")`.

### Secure by default includes your JavaScript

- **What:** the home page's animated code card lives in `static/js/vegacon-code-card.js`. The security rules opened `/css/**` and `/images/**`, but not `/js/**`, so the script would have needed a login.
- **Show:** every new kind of static file needs its own `permitAll()` line. That's secure by default working as intended.
- **Also:** the card wraps the old plain `<pre>`, so the page still shows the code if the script doesn't load. The card reads the city, dates, and CFP state from attributes the template fills in from the database, so it never shows OPEN next to a closed CFP.

### Send each role where it belongs after login

- **What:** organizers land on `/organizer`, everyone else on the home page. `OrganizerLandsOnDashboard` extends Spring Security's `SavedRequestAwareAuthenticationSuccessHandler` and overrides `determineTargetUrl`. Plug it in with `formLogin(form -> form.successHandler(...))`.
- **Why extend that class:** it keeps the saved request. Click "Get a ticket" while logged out, log in, and you still land on `/tickets`, organizer or not.
- **Accept and Reject are POSTs:** each button is its own small form with the CSRF tag. A decision is a change, so it never happens on a GET.

### Testing security

- `spring-boot-starter-security-test` adds `user("maren-albrecht").roles("SPEAKER")` and `csrf()` for MockMvc requests, and `formLogin().user(...).password(...)` to test a real login. `SecurityTests` checks each role against each area.

## Validation and error handling

### Problem details, but only for the API

- **What:** Boot's switch `spring.mvc.problemdetails.enabled: true` turns errors into RFC 9457 problem details. It's global, so a browser asking for a missing speaker got `application/problem+json` instead of the 404 page.
- **Fix:** `ApiExceptionHandler` extends `ResponseEntityExceptionHandler` with `@RestControllerAdvice(basePackageClasses = ...)`, so only the `api` package answers with problem details. Web pages keep `error.jte`.
- **Gotcha:** a bad API version fails before Spring picks a controller, so a package-scoped advice never sees it. `ApiVersionErrors` is a global advice that handles only the API version exceptions: `{"detail": "Invalid API version: '3.0.0'. Supported versions are 1 and 2. See /api/versions.", "status": 400, ...}`.

### Validate settings on startup

- **What:** `@Validated` on `VegaconProperties`, with `@Min(1)` on `max-submissions-per-speaker`, `@NotEmpty` rooms, and `@Positive` seats. A bad value stops the app with a message that names the setting.
- **Show:** `VegaconPropertiesTests` uses `ApplicationContextRunner` to start just the properties with `max-submissions-per-speaker=0` and checks the failure. It's fast, because no server or database starts.

### Validate the seed file

- **What:** the JSON records carry Bean Validation annotations (`@NotBlank`, `@Email`, `@NotNull`, `@Valid` on nested lists). The loader runs the `Validator` before saving anything, and throws a `ConstraintViolationException` that lists every problem.
- **Show:** blank out a talk's title in the JSON. The load fails before a single row is written.

### Friendlier error pages

- **What:** `error.jte` picks a title by status: 400 "That request didn't look right", 403 "You don't have access to this page", 404 "Page not found". The schedule now returns a 404 for a day that isn't part of the conference, instead of an empty page.

## Testing

### A fixed Clock for time rules

- **What:** whether the CFP is open depends on "now". The app gets a `Clock` bean, and the tests swap in `Clock.fixed(...)` with `@Primary`.
- **Show:** `talkSentAfterTheCfpClosesIsRejected` moves the close date into the past and expects a 409.

### MockMvcTester and Testcontainers

- **What:** the web tests use AssertJ-style `MockMvcTester` against a real Postgres from Testcontainers (`@ServiceConnection`).
- **Why it matters:** the same Flyway migrations run in tests, so the seed data is test data too.

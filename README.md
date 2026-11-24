# Video 9: Testing

Test the pages, the call for papers, security, and the API against a real Postgres.

**Start:** `09-start` · **Answer:** `09-end` · **Needs:** JDK 27 and Docker

Each step below is one commit on `09-end`. To copy a step, run its command from your clone.

## New in Spring Boot 4

- Each starter has its own test starter, like `spring-boot-starter-webmvc-test`.
- `RestTestClient` is new in Spring Framework 7.

## 1. Test the pages with MockMvcTester

Type one test in `src/test/java/dev/danvega/vegacon/VegaconWebTests.java`:

```java
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@Transactional
class VegaconWebTests {

    @Autowired
    MockMvcTester mvc;

    @Test
    void scheduleOpensOnTheFirstConferenceDay() {
        assertThat(mvc.get().uri("/schedule")).hasStatusOk()
            .bodyText()
            .contains("Fundamentals of Software Engineering in the age of AI", "17 sessions on this day · 3 rooms");
    }

}
```

What each part does:

- `@SpringBootTest` starts the whole app, without a real web server.
- `@AutoConfigureMockMvc` gives you `MockMvcTester`, which calls your controllers directly.
- `@Import(TestcontainersConfiguration.class)` starts Postgres in a container. Flyway and the loader fill it, so the sample data is the test data.
- `@Transactional` rolls back anything a test changes.
- The test asks for `/schedule`, expects a 200, and checks the page text.

## 2. Bring in the rest of the tests

```bash
git restore --source=origin/09-end -- src/test
```

What they test:

- `VegaconWebTests`: the pages, and the call for papers. A fixed `Clock` on October 1, 2026 keeps the CFP open, and one test moves the closing date into the past to get a `409`.
- `SecurityTests`: each area as each demo user, logins, and CSRF.
- `OrganizerDashboardTests`: accepting and rejecting talks.
- `SampleDataLoaderTests`: the sample data loads once, and a broken JSON file fails with a clear message.
- `ScheduleApiTests`: `/api/schedule` over real HTTP with `RestTestClient`.

## Check your work

```bash
./mvnw test
```

All 40 tests pass.

## Using a coding agent?

```text
Add tests to this Spring Boot 4 app with the existing TestcontainersConfiguration. Use
MockMvcTester for the pages and the call for papers (with a fixed Clock bean for the closing
date), spring-security-test for each demo user, and RestTestClient for /api/schedule.
Don't change the app code. Make sure ./mvnw test passes.
```

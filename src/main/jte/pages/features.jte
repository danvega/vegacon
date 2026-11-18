!{record Tool(String name, String what) {}}
!{record Feature(String tag, String css, String name, String what, String linkText, String href) {}}
!{var stack = java.util.List.of(
    new Tool("Java 27", "The latest JDK: records, pattern matching, and virtual threads."),
    new Tool("Spring Boot 4.1", "On Spring Framework 7. The heart of the app."),
    new Tool("JTE", "Java Template Engine. Typed templates that compile to Java."),
    new Tool("PostgreSQL 18", "Runs in Docker. Spring Boot starts it for you."),
    new Tool("Flyway", "Versioned SQL migrations for the schema."),
    new Tool("Spring Data JDBC", "Records and plain SQL, without an ORM."),
    new Tool("Spring Security 7", "Logins, roles, and CSRF protection."),
    new Tool("Spring AI 2.0", "The Ask VegaCon chat, backed by OpenAI."),
    new Tool("OpenTelemetry", "Traces, logs, and metrics, sent to Grafana running in Docker."),
    new Tool("Testcontainers", "Tests run against a real Postgres."),
    new Tool("HTML, CSS, and a little JavaScript", "No frontend framework. Pages render on the server."));}
!{var features = java.util.List.of(
    new Feature("Spring Boot 4", "spring", "Modular starters",
        "Boot 4 splits the big starters into smaller ones. Add spring-boot-starter-webmvc or spring-boot-starter-restclient, and get only what you need.", null, null),
    new Feature("Spring Boot 4", "spring", "Jackson 3",
        "The new JsonMapper loads the conference, speakers, and talks from a JSON file when the app starts. Dates just work.", "See the schedule it loads", "/schedule"),
    new Feature("Spring Boot 4", "spring", "Null safety with JSpecify",
        "The code says what can be null. NullAway checks it when you compile, so a null bug fails the build, not production.", null, null),
    new Feature("Spring Framework 7", "spring", "API versioning",
        "The schedule API has two versions. Pick one in the path or in a header. Version 1 tells clients when it's going away.", "Try /api/versions", "/api/versions"),
    new Feature("Spring Framework 7", "spring", "HTTP interface clients",
        "A plain Java interface calls GitHub. Spring builds the client, and the base URL and headers live in YAML.", null, null),
    new Feature("Spring Framework 7", "spring", "Retries and concurrency limits",
        "@Retryable rides out a flaky GitHub, and @ConcurrencyLimit keeps us to 10 calls at once. No extra library needed.", null, null),
    new Feature("Java", "java", "Virtual threads",
        "Refresh every speaker from GitHub one at a time, or give each one a virtual thread. 15 seconds becomes 2.", null, null),
    new Feature("Spring Security 7", "spring", "Secure by default",
        "Everything is locked until you open it up. Speakers submit talks, attendees get tickets, and organizers decide.", "Log in with a demo account", "/login"),
    new Feature("Spring Boot 4", "spring", "Validation and problem details",
        "Bad input gets a clear message. The API answers with standard problem details, and bad settings stop the app at startup.", null, null),
    new Feature("Spring Boot", "spring", "Configuration metadata and profiles",
        "Typed settings come with IDE completion and descriptions. A performance profile overrides one setting while keeping the shared configuration.", null, null),
    new Feature("Spring Boot 4.1", "spring", "Lazy JDBC connections",
        "The performance profile delays borrowing a database connection until the first SQL statement. Transactions that never run SQL use no pooled connection.", null, null),
    new Feature("Spring Data 4", "spring", "AOT repositories",
        "An optional build generates repository query methods ahead of time. Inspect the Java and SQL behind the speaker queries, then run the generated code on the JVM.", null, null),
    new Feature("Spring Boot 4", "spring", "Docker Compose support",
        "Start the app and Postgres starts with it. No connection settings to copy around.", null, null),
    new Feature("Spring Boot 4", "spring", "OpenTelemetry starter",
        "One starter sends traces, logs, and metrics to Grafana. Watch a GitHub refresh as a trace, and count talks as they come in.", null, null),
    new Feature("Spring Boot 4", "spring", "Testing that reads well",
        "MockMvcTester gives web tests AssertJ-style assertions, and Testcontainers brings a real database to every test run.", null, null),
    new Feature("Spring AI 2", "ai", "Ask VegaCon",
        "A chat that answers from the real schedule. Tools look up the data, and a guard keeps questions on topic before they reach OpenAI.", "Open the chat", "#ask"));}
@template.layout.page(title = "Features · VegaCon", content = @`
<main class="wrap info-page">
    <div class="info-head">
        <a class="back" href="/">← VegaCon 2027</a>
        <h1>What's inside VegaCon</h1>
        <p class="lede">VegaCon is a fictional conference, but the app is real. It's the project for the Spring Boot 4 Crash Course. Here's what it's built with, and the Spring Boot 4 features you'll learn along the way.</p>
    </div>

    <section aria-labelledby="stack-heading">
        <div class="section-head">
            <h2 id="stack-heading">The tech stack</h2>
            <span class="info-meta">Every piece is open source</span>
        </div>
        <ul class="stack-list">
            @for(var tool : stack)
                <li><strong>${tool.name()}</strong><span>${tool.what()}</span></li>
            @endfor
        </ul>
    </section>

    <section class="info-extras" aria-labelledby="features-heading">
        <div class="section-head">
            <h2 id="features-heading">Spring Boot 4 features you'll learn</h2>
            <span class="info-meta">Plus the Spring projects that ship with it</span>
        </div>
        <div class="feature-grid">
            @for(var feature : features)
                <article class="info-card feature">
                    <span class="feature-tag feature-${feature.css()}">${feature.tag()}</span>
                    <h3>${feature.name()}</h3>
                    <p>${feature.what()}</p>
                    @if(feature.href() != null)
                        <a class="info-link" href="${feature.href()}" data-ask-open="${feature.href().equals("#ask") ? "" : null}">${feature.linkText()} →</a>
                    @endif
                </article>
            @endfor
        </div>
    </section>

    <section class="info-strip" aria-labelledby="build-it">
        <div>
            <h2 id="build-it">Build it yourself.</h2>
            <p>Follow along in the Spring Boot 4 Crash Course, and grab the code to see how every page works.</p>
        </div>
        <a class="btn btn-primary" href="https://www.youtube.com/@danvega">Watch the course</a>
    </section>
    <p class="demo-note">VegaCon is a fictional conference. The speakers, talks, sponsors, and prices are sample content.</p>
</main>
`)

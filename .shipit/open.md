# Open items

## Downloadable HTML, CSS, and JS for viewers (do at the end)

- **What:** when the UI is final, export every screen as plain static HTML with its CSS (and any JS) into one folder that viewers can download.
- **Why:** the finished app uses JTE templates. Viewers who follow along can take the plain HTML and build out the templates themselves.
- **Next action:** once the screens are done, render each page from the running app with the sample data. Save them as standalone `.html` files, fix the links and asset paths so they work offline, and copy `vegacon.css`. Put it all in a top-level folder such as `static-html/`, with a short README that maps each file to its JTE template.
- **Added:** 2026-09-24, at Dan's request.

## Refresh speakers from GitHub (parked by Dan, 2026-09-24)

- **What:** one feature that shows off three Spring Boot 4 features: an organizer clicks "Refresh from GitHub" on a speaker, or on all of them, and VegaCon updates name, bio, company, and avatar. This is story step 2 in PRODUCT.md.
- **HTTP interface client:** a `GitHub` interface with `@GetExchange("/users/{username}")`, registered with `@ImportHttpServices(group = "github", ...)` and configured under `spring.http.serviceclient.github`.
- **Fake GitHub:** needed because the fictional usernames could belong to real strangers, and the real API allows 60 unauthenticated calls an hour. It serves the fictional profiles with a latency dial (for virtual threads) and a failure-rate dial (for retries). Real `api.github.com` stays one YAML change away for `danvega` and `ntschutta`.
- **Virtual threads:** refresh all speakers, one at a time vs one virtual thread each. Then "the night the CFP closes" load test with `spring.threads.virtual.enabled`.
- **Resilience (Spring Framework 7, no Spring Retry):** `@Retryable` rides out the fake 503s, and `@ConcurrencyLimit` protects GitHub once virtual threads make unlimited calls cheap. `@EnableResilientMethods` turns them on.
- **Open questions:** fake service as a separate small app (recommended, for honest performance numbers) or inside VegaCon; fake only, or fake plus one real-GitHub moment; organizer only, or speakers refreshing their own profile too.
- **Why parked:** Dan felt the fake service would complicate things for now.
- **Next action:** when Dan picks this back up, answer the open questions, then build in order: client, fake service, virtual threads, resilience.

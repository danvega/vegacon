# Open items

## Downloadable HTML, CSS, and JS for viewers (do at the end)

- **What:** when the UI is final, export every screen as plain static HTML with its CSS (and any JS) into one folder that viewers can download.
- **Why:** the finished app uses JTE templates. Viewers who follow along can take the plain HTML and build out the templates themselves.
- **Next action:** once the screens are done, render each page from the running app with the sample data. Save them as standalone `.html` files, fix the links and asset paths so they work offline, and copy `vegacon.css`. Put it all in a top-level folder such as `static-html/`, with a short README that maps each file to its JTE template.
- **Added:** 2026-09-24, at Dan's request.

## Observability section (next, after Ask VegaCon)

- **What:** a quick intro to `spring-boot-starter-opentelemetry` (4.1.1). Traces, logs, and metrics in one `grafana/otel-lgtm` container in `compose.yaml`. Boot's Docker Compose support has OTLP connection details, so no endpoint YAML should be needed (not tried yet).
- **Demos:** the GitHub refresh as a trace (one at a time as a staircase, virtual threads as waves of 10, retries as extra 503 spans). Trace IDs in log lines, and logs in Grafana (probably needs the OpenTelemetry Logback appender). A `vegacon.submissions` counter by track and format, and a "need a decision" gauge. Spring AI model calls and token counts from Ask VegaCon. Maybe a counter for questions the guard blocked.
- **Next action:** Dan agreed to the plan in principle on 2026-09-24. Build it when he says go.

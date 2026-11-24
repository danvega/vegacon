# Video 8: Submit a talk

A speaker submits a talk, and an organizer accepts or rejects it.

**Start:** `08-start` · **Answer:** `08-end` · **Needs:** JDK 27 and Docker

Each step below is one commit on `08-end`. To copy a step, run its command from your clone.

## 1. Add the Validation starter

```bash
git restore --source=origin/08-end~6 -- pom.xml
```

Restart the app.

## 2. Show a speaker their own submissions

```bash
git restore --source=origin/08-end~5 -- src
```

Log in as `lenak` and open **My submissions**.

## 3. Add the call for papers form

Copy the form and the controller:

```bash
git restore --source=origin/08-end~4 -- src
```

Then type the validation in `TalkForm`:

```java
public record TalkForm(
        @NotBlank @Size(max = TalkForm.TITLE_MAX) String title,
        @NotBlank @Size(min = TalkForm.DESCRIPTION_MIN, max = TalkForm.DESCRIPTION_MAX) String description,
        @NotNull Track track,
        @NotNull Format format,
        @NotNull Level level) {
```

And `@Valid` in `CfpController`:

```java
ModelAndView submit(@Valid TalkForm form, BindingResult result, RedirectAttributes redirect) {
```

Try it: submit a description that's too short.

## 4. Enforce the CFP rules

```bash
git restore --source=origin/08-end~3 -- src
```

A speaker can send 3 talks. After the closing date, the form answers `409`.

## 5. Add the organizer dashboard

```bash
git restore --source=origin/08-end~2 -- src
```

Log in as `dvega`. You land on the dashboard. Accept a talk.

## 6. Check the seed file before loading it

```bash
git restore --source=origin/08-end~1 -- src
```

## 7. Answer API errors with problem details

```bash
git restore --source=origin/08-end -- src
```

```bash
curl -i -H 'Accept: application/xml' localhost:8080/api/schedule
```

You get a `406` as `application/problem+json`.

## Check your work

Log in as `lenak` and submit a talk. Log in as `dvega` and accept it.

## Using a coding agent?

```text
Add a call for papers to this Spring Boot 4 app. Speakers submit a talk at /cfp with Bean
Validation (title up to 90 characters, description 280 to 2,000, track, format and level
required, no KEYNOTE), at most 3 talks each, and a 409 after the CFP closes. Speakers see their
talks at /my/submissions. Organizers accept or reject talks at /organizer and land there after
login. Make sure ./mvnw test passes.
```

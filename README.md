# Video 11: Null safety

Turn on NullAway, and let the compiler find null bugs before the app runs.

**Start:** `11-start` · **Answer:** `11-end` · **Needs:** JDK 27 and Docker

Each step below is one commit on `11-end`. To copy a step, run its command from your clone.

## New in Spring Boot 4

- Spring Framework 7 and Boot 4 mark their APIs with JSpecify annotations (`@NullMarked`, `@Nullable`).

## 1. Add Error Prone and NullAway

```bash
git restore --source=origin/11-end~2 -- pom.xml .mvn
```

## 2. Mark what can be null

Type `src/main/java/dev/danvega/vegacon/submission/package-info.java`:

```java
@NullMarked
package dev.danvega.vegacon.submission;

import org.jspecify.annotations.NullMarked;
```

Run `./mvnw compile`. It fails in five places. Then copy the fixes:

```bash
git restore --source=origin/11-end~1 -- src
```

## 3. Mark every package @NullMarked

```bash
git restore --source=origin/11-end -- src
```

The build passes.

## Check your work

```bash
./mvnw test
```

All 46 tests pass. Add `return null;` where it isn't allowed, and `./mvnw compile` fails.

## Using a coding agent?

```text
Turn on null safety in this Spring Boot 4 app: Error Prone 2.50.0 and NullAway 0.14.1 in
maven-compiler-plugin (OnlyNullMarked, JSpecifyMode, tests excluded), with the .mvn/jvm.config
Error Prone needs. Add @NullMarked to every package and fix each error with @Nullable only where
null is real. Make sure ./mvnw test passes.
```

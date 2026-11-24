# Video 7: Security

Lock the app down with Spring Security, then open the public pages again one rule at a time.

**Start:** `07-start` · **Answer:** `07-end` · **Needs:** JDK 27 and Docker

Each step below is one commit on `07-end`. To copy a step, run its command from your clone.

## New in Spring Boot 4

Boot 4 brings Spring Security 7:

- Security has its own test starter, `spring-boot-starter-security-test`.
- The lambda DSL is the only DSL. `and()` and `authorizeRequests()` are gone.
- `http.build()` no longer throws `Exception`.
- `requestMatchers("/talks/*")` uses path patterns, like `@GetMapping`.
- The API is marked with JSpecify annotations.

## 1. Add the Spring Security starter

```bash
git restore --source=origin/07-end~5 -- pom.xml
```

Restart the app. Every page now asks for a login. The user is `user`, and the password is in the log.

## 2. Open the public site

Type `src/main/java/dev/danvega/vegacon/security/SecurityConfig.java`:

```java
@Configuration(proxyBeanMethods = false)
class SecurityConfig {

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) {
        http.authorizeHttpRequests(requests -> requests
            .requestMatchers("/css/**", "/images/**", "/favicon.svg", "/error").permitAll()
            .requestMatchers(HttpMethod.GET, "/", "/schedule", "/speakers", "/speakers/*", "/talks/*").permitAll()
            .requestMatchers(HttpMethod.GET, "/api/schedule").permitAll()
            .anyRequest().authenticated())
            .formLogin(Customizer.withDefaults());
        return http.build();
    }

}
```

Or copy the step:

```bash
git restore --source=origin/07-end~4 -- src
```

## 3. Add our own login page

```bash
git restore --source=origin/07-end~3 -- src
```

## 4. Add three demo users

```bash
git restore --source=origin/07-end~2 -- src
```

`dvega`, `lenak` and `jordan`. Each password is the username.

## 5. Let an organizer do what everyone can

```bash
git restore --source=origin/07-end~1 -- src
```

## 6. Show who's logged in

```bash
git restore --source=origin/07-end -- src
```

## Check your work

Open [/tickets](http://localhost:8080/tickets) as each user: `jordan` and `dvega` get in, `lenak` gets a 403.

## Using a coding agent?

```text
Add Spring Security to this Spring Boot 4 app. Keep GET /, /schedule, /speakers, /speakers/*,
/talks/*, /api/schedule, /css/**, /images/**, /favicon.svg and /error open, and lock the rest.
Use src/main/jte/pages/login.jte as the login page. Add in-memory users dvega (ORGANIZER),
lenak (SPEAKER) and jordan (ATTENDEE), password same as username. /tickets needs ATTENDEE, and
ORGANIZER can do everything. Show who's logged in in the nav. Make sure ./mvnw test passes.
```

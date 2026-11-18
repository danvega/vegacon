-- VegaCon 2027 sample data, as SQL: the same data as data/vegacon-2027.json.
-- Regenerate with ./mvnw -Pgenerate-sql-seed test-compile. SqlSeedTests checks they match.
-- The event is fictional, and so are most of its people and companies.
--
-- Normal startup uses the JSON loader. This alternative is for the Flyway seed lesson.
-- Add db/seed to spring.flyway.locations on a disposable database to use it.
--
-- This is a repeatable migration (R__). Flyway runs it after the versioned schema migrations,
-- and runs it again whenever this file changes, so it clears the demo tables first.

truncate table co_speaker, session, schedule_break, submission, speaker, conference restart identity cascade;

insert into conference (name, city, venue, time_zone, starts_on, ends_on, cfp_opens_at, cfp_closes_at)
values ('VegaCon 2027', 'Cleveland, OH', 'Lakeside Hall', 'America/New_York',
        '2027-06-08', '2027-06-10',
        '2026-09-01 00:00 America/New_York', '2027-02-15 23:59 America/New_York');

insert into speaker (name, email, job_title, company, bio, github_username, avatar_url)
values ('Maren Albrecht', 'maren-albrecht@example.com', 'Staff Engineer', 'Northwind', 'Maren runs the platform team at Northwind and has shipped Spring apps since Boot 1.0.', 'maren-albrecht', '/images/speakers/maren-albrecht.jpg'),
       ('Tomás Ferreira', 'tomas-ferreira@example.com', 'Java Champion', 'Quarkline', 'Tomás works on JVM performance and writes about what the JIT does to your code.', 'tomas-ferreira', '/images/speakers/tomas-ferreira.jpg'),
       ('Priya Raman', 'priya-raman@example.com', 'AI Platform Lead', 'Helio Health', 'Priya builds the AI platform at Helio Health, where every model call needs an audit trail.', 'priya-raman', '/images/speakers/priya-raman.jpg'),
       ('Jonas de Vries', 'jonas-devries@example.com', 'Principal Engineer', 'Brightpath', 'Jonas has taught Spring to more than a thousand developers.', 'jonas-devries', '/images/speakers/jonas-devries.jpg'),
       ('Aiko Tanaka', 'aiko-tanaka@example.com', 'Developer Advocate', 'Kestrel Cloud', 'Aiko helps Java teams add AI features without rewriting their apps.', 'aiko-tanaka', '/images/speakers/aiko-tanaka.jpg'),
       ('Sofia Marin', 'sofia-marin@example.com', 'Tech Lead', 'Ledgerly', 'Sofia leads a payments team that moved its whole domain model to records.', 'sofia-marin', '/images/speakers/sofia-marin.jpg'),
       ('Kwame Mensah', 'kwame-mensah@example.com', 'SRE Manager', 'Fjord Pay', 'Kwame keeps Fjord Pay up and has opinions about dashboards.', 'kwame-mensah', '/images/speakers/kwame-mensah.jpg'),
       ('Lena Kowalski', 'lena-kowalski@example.com', 'ML Engineer', 'Tidebase', 'Lena writes the tests that keep Tidebase''s LLM features honest.', 'lena-kowalski', '/images/speakers/lena-kowalski.jpg'),
       ('Daniel Okafor', 'daniel-okafor@example.com', 'Security Engineer', 'Northwind', 'Daniel has migrated more security configs than he would like to admit.', 'daniel-okafor', '/images/speakers/daniel-okafor.jpg'),
       ('Inês Carvalho', 'ines-carvalho@example.com', 'Software Architect', 'Ledgerly', 'Inês splits big apps into modules before anyone reaches for microservices.', 'ines-carvalho', '/images/speakers/ines-carvalho.jpg'),
       ('Ravi Iyer', 'ravi-iyer@example.com', 'Performance Engineer', 'Quarkline', 'Ravi measures startup time for a living.', 'ravi-iyer', '/images/speakers/ravi-iyer.jpg'),
       ('Hannah Berg', 'hannah-berg@example.com', 'Staff Engineer', 'Tidebase', 'Hannah reads every JDK release note so you do not have to.', 'hannah-berg', '/images/speakers/hannah-berg.jpg'),
       ('Mateo Rossi', 'mateo-rossi@example.com', 'Independent Consultant', null, 'Mateo helps teams get off JPA when it stops helping them.', 'mateo-rossi', '/images/speakers/mateo-rossi.jpg'),
       ('Yuki Sato', 'yuki-sato@example.com', 'Engineering Manager', 'Helio Health', 'Yuki manages the team that owns Helio Health''s oldest Java service.', 'yuki-sato', '/images/speakers/yuki-sato.jpg'),
       ('Emma Lindqvist', 'emma-lindqvist@example.com', 'Data Engineer', 'Fjord Pay', 'Emma builds the pipelines behind Fjord Pay''s support assistant.', 'emma-lindqvist', '/images/speakers/emma-lindqvist.jpg'),
       ('Noah Becker', 'noah-becker@example.com', 'Backend Engineer', 'Kestrel Cloud', 'Noah likes event logs more than most people do.', 'noah-becker', '/images/speakers/noah-becker.jpg'),
       ('Nate Schutta', 'ntschutta@example.com', 'Software Architect & Author', null, 'Nate Schutta is a software architect, Java Champion, and co-author of Fundamentals of Software Engineering. His work focuses on architecture, developer happiness, and building usable applications.', 'ntschutta', '/images/speakers/ntschutta-portrait.jpg'),
       ('Dan Vega', 'danvega@example.com', 'Spring Developer Advocate & Author', null, 'Dan Vega is a developer advocate, educator, and co-author of Fundamentals of Software Engineering. Based in Cleveland, he shares practical lessons on Java, Spring, and building software with AI.', 'danvega', '/images/speakers/danvega-photo.png'),
       ('Olu Adeyemi', 'olu-adeyemi@example.com', 'Platform Engineer', 'Brightpath', 'Olu runs the internal platform at Brightpath and turned on null checks for 40 services.', 'olu-adeyemi', '/images/speakers/olu-adeyemi.jpg'),
       ('Marta Nowak', 'marta-nowak@example.com', 'Principal Developer', 'Ledgerly', 'Marta designs the public APIs at Ledgerly and has retired three API versions without a single angry email.', 'marta-nowak', '/images/speakers/marta-nowak.jpg'),
       ('Diego Alvarez', 'diego-alvarez@example.com', 'Staff Engineer', 'Kestrel Cloud', 'Diego chases latency for a living and keeps a profiler open at all times.', 'diego-alvarez', '/images/speakers/diego-alvarez.jpg'),
       ('Freya Nilsen', 'freya-nilsen@example.com', 'Developer Advocate', 'Tidebase', 'Freya helps Java teams build AI features that call the code they already have.', 'freya-nilsen', '/images/speakers/freya-nilsen.jpg'),
       ('Samir Haddad', 'samir-haddad@example.com', 'Security Architect', 'Fjord Pay', 'Samir reviews every login page at Fjord Pay and likes secure defaults.', 'samir-haddad', '/images/speakers/samir-haddad.jpg'),
       ('Chris DeMars', 'chris-demars@example.com', 'Senior Developer Advocate', 'TuxCare', 'Chris DeMars is a Detroit-based developer advocate with more than two decades in technology. He speaks internationally about accessible web experiences, CSS, feature flags, and software security. Away from the keyboard, he enjoys fishing, paintball, and investigating the paranormal.', 'chrisdemars', '/images/speakers/chris-demars.jpg'),
       ('DaShaun Carter', 'dashaun@example.com', 'Spring Developer Advocate', 'Broadcom', 'DaShaun Carter helps teams build, run, and maintain Spring applications at Broadcom. His work explores continuous modernization and practical ways to keep software current. Outside of technology, he is a father of four, volunteer, and Raspberry Pi enthusiast.', 'dashaun', '/images/speakers/dashaun-carter.png'),
       ('Josh Long', 'joshlong@example.com', 'Spring Developer Advocate', 'Broadcom', 'Josh Long has advocated for Spring developers since 2010. A Java Champion, author, and open-source contributor, he shares practical ways to build applications across the Spring ecosystem. He creates the Spring Tips video series and hosts A Bootiful Podcast.', 'joshlong', '/images/speakers/josh-long.jpg'),
       ('Paul Bakker', 'paulbakker@example.com', 'Staff Software Engineer', 'Netflix', 'Paul Bakker works on the Java Platform team at Netflix, improving the frameworks and tools used across its services. He helped create the DGS GraphQL framework, is a Java Champion, and has co-authored two books on Java modularity.', 'paulbakker', '/images/speakers/paul-bakker.png'),
       ('Craig Walls', 'habuma@example.com', 'Principal Engineer & Author', 'Broadcom', 'Craig Walls is a Principal Engineer at Broadcom, a Java Champion, and the author of Spring in Action and Spring AI in Action. He teaches developers how to build applications with Spring and brings a practical approach to integrating generative AI into Java applications.', 'habuma', '/images/speakers/craig-walls.jpg'),
       ('Daniel Garnier-Moiroux', 'daniel-garnier-moiroux@example.com', 'Spring Software Engineer', 'Broadcom', 'Daniel Garnier-Moiroux is a software engineer on the Spring team at Broadcom. He works on Spring Security and single sign-on, and contributes to Spring AI and the Java SDK for Model Context Protocol. His talks make application security approachable through practical examples.', 'Kehrlann', '/images/speakers/daniel-garnier-moiroux.jpg'),
       ('Chris Judd', 'cjudd@example.com', 'Head of App/Dev', 'Intelliguard', 'Chris Judd is a Java Champion, author, and leader of the Central Ohio Java Users Group. He leads application development at Intelliguard and has extensive experience building enterprise software across industries. He enjoys mentoring developers and sharing practical approaches to Java, architecture, and observability.', 'cjudd', '/images/speakers/chris-judd.jpg'),
       ('Venkat Subramaniam', 'venkats@example.com', 'Founder & Author', 'Agile Developer, Inc.', 'Dr. Venkat Subramaniam is the founder of Agile Developer, Inc., an author, and an instructional professor at the University of Houston. He has trained and mentored thousands of developers worldwide and created the dev2next conference. His teaching focuses on practical software design and effective development practices.', 'venkats', '/images/speakers/venkat-subramaniam.png'),
       ('Spencer Gibb', 'spencergibb@example.com', 'Spring Cloud Co-founder & Lead', 'Broadcom', 'Spencer Gibb co-founded and leads the Spring Cloud Core projects at Broadcom. His work focuses on distributed systems, web services, and making application development simpler. He brings experience across e-commerce, public-sector systems, and business intelligence platforms.', 'spencergibb', '/images/speakers/spencer-gibb.jpg'),
       ('Cora Iberkleid', 'ciberkleid@example.com', 'Developer Advocate', 'Broadcom', 'Cora Iberkleid helps developers build and modernize enterprise applications with Spring, Kubernetes, and cloud-native practices. A developer advocate at Tanzu by Broadcom, she brings experience from solutions engineering at Pivotal and VMware and professional services at Sun Microsystems and Oracle. Her work connects practical application development with the organizational challenges teams face.', 'ciberkleid', '/images/speakers/cora-iberkleid.jpg'),
       ('Alina Yurenko', 'alina-yur@example.com', 'Developer Advocate, GraalVM', 'Oracle', 'Alina Yurenko is a developer advocate for GraalVM at Oracle. She enjoys exploring compilers, open source, and both programming and natural languages, and shares practical ways to get more from GraalVM and native Java applications.', 'alina-yur', '/images/speakers/alina-yurenko.jpg'),
       ('James Ward', 'jamesward@example.com', 'Developer Advocate', 'AWS', 'James Ward is a developer advocate at AWS and has been building software professionally since 1997. He helps developers put new ideas into practice, with interests spanning functional programming, Java, and AI. He combines a love of strong types and pure functions with a pragmatic approach to shipping useful software.', 'jamesward', '/images/speakers/james-ward.jpg');

insert into submission (conference_id, speaker_id, title, description, level, format, track, status, submitted_at)
select c.id, s.id, v.title, v.description, v.level, v.format, v.track, v.status, v.submitted_at::timestamptz
from (values
    ('maren-albrecht', 'Testing Spring Boot 4 apps with Testcontainers', 'Real databases in every test, without slow builds. The setup we use across twelve services.', 'INTERMEDIATE', 'TALK', 'SPRING', 'SUBMITTED', '2026-09-16 20:15 America/New_York'),
    ('maren-albrecht', 'Keynote: Spring Boot 4 in production', 'What a year of running Spring Boot 4 at Northwind taught us, and what we would do differently.', 'INTERMEDIATE', 'KEYNOTE', 'SPRING', 'ACCEPTED', '2026-09-01 09:00 America/New_York'),
    ('tomas-ferreira', 'Garbage collectors explained with one app', 'One app, four collectors, and the graphs that show when each one wins.', 'INTERMEDIATE', 'TALK', 'JAVA', 'ACCEPTED', '2026-09-14 14:20 America/New_York'),
    ('tomas-ferreira', 'Virtual threads, two years later', 'What changed after moving 40 endpoints off a thread pool, and the two places it got slower.', 'ADVANCED', 'TALK', 'JAVA', 'ACCEPTED', '2026-09-05 13:40 America/New_York'),
    ('priya-raman', 'Structured output with Spring AI', 'Turn model answers into Java records you can trust, and handle the times the model says no.', 'INTERMEDIATE', 'TALK', 'AI', 'ACCEPTED', '2026-09-09 10:45 America/New_York'),
    ('priya-raman', 'Build your first agent with Spring AI', 'Tools, memory, and structured output. You leave with an agent that answers questions about your own data.', 'INTERMEDIATE', 'WORKSHOP', 'AI', 'ACCEPTED', '2026-09-04 15:00 America/New_York'),
    ('jonas-devries', 'What''s actually new in Spring Boot 4', 'Modular starters, API versioning, null safety, and the small changes that break your build.', 'INTERMEDIATE', 'TALK', 'SPRING', 'ACCEPTED', '2026-09-05 09:15 America/New_York'),
    ('jonas-devries', 'Hands-on Spring Boot 4: from start.spring.io to production', 'A full day of building one app, step by step, with every Spring Boot 4 feature you need on the job.', 'BEGINNER', 'WORKSHOP', 'SPRING', 'ACCEPTED', '2026-09-03 10:00 America/New_York'),
    ('aiko-tanaka', 'Exposing your Spring app as an MCP server', 'Let AI assistants call your existing services, safely, with a few annotations.', 'INTERMEDIATE', 'TALK', 'AI', 'ACCEPTED', '2026-09-12 10:10 America/New_York'),
    ('aiko-tanaka', 'Retrieval-augmented generation without the hype', 'A plain walk through RAG with Spring AI and Postgres. No vector database required.', 'BEGINNER', 'TALK', 'AI', 'ACCEPTED', '2026-09-06 16:20 America/New_York'),
    ('sofia-marin', 'Pattern matching puzzlers', 'Five switch expressions. Guess what they print.', 'INTERMEDIATE', 'LIGHTNING', 'JAVA', 'SUBMITTED', '2026-09-17 12:00 America/New_York'),
    ('sofia-marin', 'Records, sealed types and pattern matching in real code', 'How a payments domain got smaller and safer with modern Java, and where it fought back.', 'INTERMEDIATE', 'TALK', 'JAVA', 'ACCEPTED', '2026-09-07 08:50 America/New_York'),
    ('kwame-mensah', 'Observability in Spring Boot 4 with Micrometer', 'Traces, metrics, and logs that line up, so you find the slow request before your users do.', 'INTERMEDIATE', 'TALK', 'SPRING', 'ACCEPTED', '2026-09-07 12:10 America/New_York'),
    ('lena-kowalski', 'Prompt injection for Java developers', 'How attackers talk to your model through your users, and the checks that stop them.', 'INTERMEDIATE', 'TALK', 'AI', 'ACCEPTED', '2026-09-15 10:30 America/New_York'),
    ('lena-kowalski', 'Testing code that calls an LLM', 'Fakes, recorded answers, and evaluations. How to keep a test suite fast when the model is slow.', 'ADVANCED', 'TALK', 'AI', 'ACCEPTED', '2026-09-08 17:05 America/New_York'),
    ('daniel-okafor', 'Declarative HTTP clients in Spring Boot 4', 'HTTP interface clients from first call to retries, timeouts, and tests.', 'BEGINNER', 'TALK', 'SPRING', 'ACCEPTED', '2026-09-14 11:00 America/New_York'),
    ('daniel-okafor', 'Migrating to Spring Security 7', 'The deprecations, the new defaults, and a checklist that got four apps upgraded in a week.', 'ADVANCED', 'TALK', 'SPRING', 'ACCEPTED', '2026-09-09 14:30 America/New_York'),
    ('ines-carvalho', 'Modular monoliths with Spring Modulith', 'Keep one deployable, get clear boundaries, and let the tests tell you when a module leaks.', 'INTERMEDIATE', 'TALK', 'SPRING', 'ACCEPTED', '2026-09-10 11:25 America/New_York'),
    ('ravi-iyer', 'Native images: startup versus throughput', 'Real numbers from three services, and why the fastest start was not the best choice.', 'ADVANCED', 'TALK', 'JAVA', 'ACCEPTED', '2026-09-11 15:50 America/New_York'),
    ('ravi-iyer', 'Java performance lab: profiling with JFR', 'Bring a laptop and a slow app. We record, read, and fix real flight recordings together.', 'ADVANCED', 'WORKSHOP', 'JAVA', 'ACCEPTED', '2026-09-04 11:30 America/New_York'),
    ('hannah-berg', 'Four lightning talks: JDK 25 features you missed', 'Four speakers, ten minutes each, one JDK feature each.', 'BEGINNER', 'LIGHTNING', 'JAVA', 'ACCEPTED', '2026-09-10 09:00 America/New_York'),
    ('mateo-rossi', 'Spring Data JDBC without the magic', 'Aggregates, records, and SQL you can read. What you give up when you leave JPA, and what you get back.', 'INTERMEDIATE', 'TALK', 'SPRING', 'ACCEPTED', '2026-09-12 13:00 America/New_York'),
    ('yuki-sato', 'Closing keynote: the next ten years of Java at work', 'What the teams at this conference will build next, and the skills that will matter.', 'INTERMEDIATE', 'KEYNOTE', 'JAVA', 'ACCEPTED', '2026-09-01 09:30 America/New_York'),
    ('yuki-sato', 'The Java module system, for people who avoided it', 'Why our oldest service finally got a module-info.java, and what broke on the way.', 'INTERMEDIATE', 'TALK', 'JAVA', 'ACCEPTED', '2026-09-13 09:40 America/New_York'),
    ('emma-lindqvist', 'Evaluating RAG answers in CI', 'A test suite that scores answers on every pull request, and the day it caught a bad prompt.', 'ADVANCED', 'TALK', 'AI', 'ACCEPTED', '2026-09-13 16:15 America/New_York'),
    ('noah-becker', 'Kotlin for Java teams', 'A gentle first look at Kotlin for teams that live in Java.', 'BEGINNER', 'TALK', 'JAVA', 'REJECTED', '2026-09-02 08:00 America/New_York'),
    ('noah-becker', 'Event sourcing with Spring Data JDBC', 'Store every change as an event with nothing but Postgres and Spring Data JDBC.', 'ADVANCED', 'TALK', 'SPRING', 'SUBMITTED', '2026-09-18 18:30 America/New_York'),
    ('ntschutta', 'Fundamentals of Software Engineering in the age of AI', 'AI can help us write code faster. Building software that lasts still takes engineering judgment. Join Nate Schutta and Dan Vega, co-authors of Fundamentals of Software Engineering, for a practical look at the skills that matter as our tools evolve: clear design, useful tests, maintainable systems, and thoughtful trade-offs. Explore where AI can help, how to evaluate its output, and why understanding the fundamentals makes us better collaborators with both people and machines.', 'BEGINNER', 'KEYNOTE', 'AI', 'ACCEPTED', '2026-09-01 09:00 America/New_York'),
    ('olu-adeyemi', 'Null safety you can compile: JSpecify in Spring Boot 4', 'Mark packages @NullMarked, add NullAway to the build, and let the compiler find the null bugs before your users do.', 'INTERMEDIATE', 'TALK', 'SPRING', 'ACCEPTED', '2026-09-18 10:00 America/New_York'),
    ('chrisdemars', 'Patching and Security in the AI Era', 'AI coding assistants can speed up development while quietly introducing outdated dependencies and insecure container images. Explore the security risks of generated code, the importance of checking software support lifecycles, and practical approaches to keeping applications patched. This fictional VegaCon session is inspired by Chris DeMars''s RedMonk conversation about AI-assisted development and software security.', 'INTERMEDIATE', 'TALK', 'AI', 'ACCEPTED', '2026-09-18 11:30 America/New_York'),
    ('freya-nilsen', 'Spring AI tool calling with the services you already have', 'Let a model call your existing Spring beans, safely, and see what it asks for.', 'BEGINNER', 'TALK', 'AI', 'ACCEPTED', '2026-09-18 14:00 America/New_York'),
    ('marta-nowak', 'API versioning in Spring Framework 7', 'Version by header or by path, keep old mobile apps working, and tell clients when an old version goes away.', 'INTERMEDIATE', 'TALK', 'SPRING', 'ACCEPTED', '2026-09-19 09:30 America/New_York'),
    ('diego-alvarez', 'Profiling Java apps without guessing', 'Async-profiler, JFR, and a checklist for finding the slow part on the first try.', 'INTERMEDIATE', 'TALK', 'JAVA', 'ACCEPTED', '2026-09-19 10:15 America/New_York'),
    ('samir-haddad', 'Guardrails for LLM features in Java', 'Input checks, output checks, and the logs you need when a model says something it shouldn''t.', 'ADVANCED', 'TALK', 'AI', 'ACCEPTED', '2026-09-19 13:45 America/New_York'),
    ('kwame-mensah', 'Testing Spring Boot 4 apps with MockMvcTester', 'AssertJ-style web tests that read like the page you''re checking, from status codes to JSON paths.', 'BEGINNER', 'TALK', 'SPRING', 'ACCEPTED', '2026-09-19 15:20 America/New_York'),
    ('sofia-marin', 'Java 27 for busy developers', 'The JDK 27 features worth knowing, and which ones you can ignore for now.', 'INTERMEDIATE', 'TALK', 'JAVA', 'ACCEPTED', '2026-09-20 09:00 America/New_York'),
    ('hannah-berg', 'Lightning talks: tools we can''t work without', 'Five speakers, ten minutes each, one tool each.', 'BEGINNER', 'LIGHTNING', 'JAVA', 'ACCEPTED', '2026-09-20 10:30 America/New_York'),
    ('samir-haddad', 'Securing a Spring Boot 4 app, one rule at a time', 'Start with everything locked, open up the public pages, and give each role only what it needs.', 'INTERMEDIATE', 'TALK', 'SPRING', 'ACCEPTED', '2026-09-20 11:15 America/New_York'),
    ('ines-carvalho', 'Data-oriented programming in Java', 'Records, sealed interfaces, and pattern matching as a way to design, not just syntax.', 'ADVANCED', 'TALK', 'JAVA', 'ACCEPTED', '2026-09-20 13:00 America/New_York'),
    ('emma-lindqvist', 'Choosing an embedding model for RAG', 'Three models, one support dataset, and the numbers that decided it.', 'INTERMEDIATE', 'TALK', 'AI', 'ACCEPTED', '2026-09-20 15:40 America/New_York'),
    ('mateo-rossi', 'Docker Compose and Testcontainers for local development', 'One compose.yaml for your laptop, Testcontainers for your tests, and no more "works on my machine".', 'BEGINNER', 'TALK', 'SPRING', 'ACCEPTED', '2026-09-21 09:10 America/New_York'),
    ('diego-alvarez', 'Virtual threads and your connection pool', 'Why ten thousand virtual threads still wait on ten database connections, and what to do about it.', 'ADVANCED', 'TALK', 'JAVA', 'ACCEPTED', '2026-09-21 10:40 America/New_York'),
    ('freya-nilsen', 'Evaluating AI agents with Spring AI', 'Test an agent the way you test a service: fixed inputs, scored outputs, and a CI job that catches regressions.', 'INTERMEDIATE', 'TALK', 'AI', 'ACCEPTED', '2026-09-21 14:25 America/New_York'),
    ('dashaun', 'Refactoring the ROI of Software: Continuous Modernization with Tanzu Platform', 'Keeping Spring applications current should be an everyday engineering practice. DaShaun Carter shares lessons from teams replacing infrequent, risky upgrades with continuous modernization. Explore how Application Advisor and Tanzu Platform help teams understand aging dependencies, automate upgrade work, and improve security while continuing to deliver features. Leave with a practical approach to making Spring maintenance a sustainable part of your delivery process.', 'INTERMEDIATE', 'TALK', 'SPRING', 'ACCEPTED', '2026-09-24 09:00 America/New_York'),
    ('joshlong', 'Bootiful Spring', 'Join Josh Long for a tour of what modern Spring makes possible. Explore how Spring Boot 4 connects application development with data, security, APIs, observability, and AI. Discover how the pieces of the Spring ecosystem fit together to help Java teams build useful services and bring them into production. This session draws on Josh’s Bootiful Spring Boot 4 talk and the opportunities it opens for today’s Spring developers.', 'INTERMEDIATE', 'TALK', 'SPRING', 'ACCEPTED', '2026-09-24 09:00 America/New_York'),
    ('paulbakker', 'How Netflix Uses Java: 2026 Edition', 'Explore the Java platform behind Netflix, from Spring Boot services and GraphQL with DGS to gRPC and dependency upgrades across thousands of services. Paul shares lessons from adopting modern JDKs, tuning garbage collection, using virtual threads, and bringing AI capabilities into a large Java ecosystem.', 'INTERMEDIATE', 'TALK', 'JAVA', 'ACCEPTED', '2026-09-24 12:00 America/New_York'),
    ('habuma', 'Spring AI Recipes: Practical Patterns for Building Intelligent Applications', 'Build a practical toolkit for Spring AI applications through focused examples. Craig demonstrates ways to retain conversation context, connect models to application tools, handle structured responses, and coordinate tasks across multiple steps. Learn how these patterns fit together to make AI features easier to maintain and ready for real application needs.', 'BEGINNER', 'TALK', 'AI', 'ACCEPTED', '2026-09-24 12:00 America/New_York'),
    ('Kehrlann', 'New in Spring Security 7: MFA, OAuth2 and more', 'Tour Spring Security 7 through practical demonstrations of multi-factor authentication and updated OAuth2 flows, including integrations for AI agents using MCP. Daniel explains the new security defaults, everyday configuration improvements, and Jackson 3 support, then shows what to consider when upgrading an application from Spring Security 6.', 'INTERMEDIATE', 'TALK', 'SPRING', 'ACCEPTED', '2026-09-24 12:00 America/New_York'),
    ('cjudd', 'Enterprise Observability with Trace Context & OpenTelemetry', 'Follow a request as it crosses gateways, services, and other parts of an enterprise application. Chris explains how W3C Trace Context and OpenTelemetry connect those separate signals into a useful view of the whole system. Learn how consistent tracing helps teams investigate production failures, identify performance bottlenecks, and understand what users experience.', 'INTERMEDIATE', 'TALK', 'JAVA', 'ACCEPTED', '2026-09-24 12:30 America/New_York'),
    ('venkats', 'OOP vs. Data Oriented Programming: Which One to Choose?', 'Object-oriented design and polymorphism are powerful tools, but some problems call for a different approach. Venkat works through an example where a class hierarchy becomes awkward and shows how data-oriented programming offers a clearer solution. Learn how to choose between the two styles and combine them thoughtfully in Java applications.', 'BEGINNER', 'TALK', 'JAVA', 'ACCEPTED', '2026-09-24 13:00 America/New_York'),
    ('spencergibb', 'Weaving Spring Cloud Gateway on Loom', 'Explore how Spring Cloud Gateway routes and filters requests, and why it was created to succeed Zuul. Spencer introduces the servlet-based gateway and its use of Java virtual threads, then compares that approach with the original WebFlux implementation. Learn the differences between the two models and how they fit into a Spring application architecture.', 'INTERMEDIATE', 'TALK', 'SPRING', 'ACCEPTED', '2026-09-24 13:30 America/New_York'),
    ('ciberkleid', 'Enabling High-Throughput, Low-Latency Inference for Your AI Applications', 'Give Spring AI agents access to fast predictions without sending every decision to a large language model. Cora explores running exported ONNX models close to application data, using GemFire as an example. Learn how local inference can support scoring, forecasting, and anomaly detection, while agents call these models as tools and reserve larger models for more complex reasoning.', 'INTERMEDIATE', 'TALK', 'AI', 'ACCEPTED', '2026-09-24 14:00 America/New_York'),
    ('alina-yur', 'What''s New and What''s Next for GraalVM', 'Explore how GraalVM helps Java applications become fast, secure native executables. Alina walks through migration with the Preserve options, machine-learning-based performance optimizations, profiling, and developer tools. The session also looks ahead to Project Crema and Native Image Layers, examining how dynamic class loading and reusable compilation layers could change the way native applications are built.', 'INTERMEDIATE', 'TALK', 'JAVA', 'ACCEPTED', '2026-09-24 15:00 America/New_York'),
    ('jamesward', 'Deep dive into Model Context Protocol (MCP)', 'Connect AI agents to application tools and data using the Model Context Protocol. Through Java examples, James explores MCP features, human-in-the-loop interactions, and the trade-offs between local and remote servers. Learn how hosting and scaling choices shape an MCP architecture as you move from a local experiment to a system other people can use.', 'INTERMEDIATE', 'TALK', 'AI', 'ACCEPTED', '2026-09-24 16:00 America/New_York')
) as v(speaker, title, description, level, format, track, status, submitted_at)
join speaker s on s.github_username = v.speaker
cross join conference c;

-- Talks with more than one speaker
insert into co_speaker (submission_id, speaker_id)
select sub.id, s.id
from (values
    ('Four lightning talks: JDK 25 features you missed', 'noah-becker'),
    ('Fundamentals of Software Engineering in the age of AI', 'danvega')
) as v(title, speaker)
join submission sub on sub.title = v.title
join speaker s on s.github_username = v.speaker;

insert into session (conference_id, submission_id, room, starts_at, ends_at)
select c.id, sub.id, v.room, v.starts_at::timestamptz, v.ends_at::timestamptz
from (values
    ('Java performance lab: profiling with JFR', 'Cuyahoga', '2027-06-08 09:00 America/New_York', '2027-06-08 17:00 America/New_York'),
    ('Build your first agent with Spring AI', 'Erie', '2027-06-08 09:00 America/New_York', '2027-06-08 17:00 America/New_York'),
    ('Hands-on Spring Boot 4: from start.spring.io to production', 'Main Hall', '2027-06-08 09:00 America/New_York', '2027-06-08 17:00 America/New_York'),
    ('Fundamentals of Software Engineering in the age of AI', 'Main Hall', '2027-06-09 09:00 America/New_York', '2027-06-09 09:45 America/New_York'),
    ('Virtual threads, two years later', 'Cuyahoga', '2027-06-09 10:00 America/New_York', '2027-06-09 10:45 America/New_York'),
    ('Retrieval-augmented generation without the hype', 'Erie', '2027-06-09 10:00 America/New_York', '2027-06-09 10:45 America/New_York'),
    ('Bootiful Spring', 'Main Hall', '2027-06-09 10:00 America/New_York', '2027-06-09 10:45 America/New_York'),
    ('Weaving Spring Cloud Gateway on Loom', 'Cuyahoga', '2027-06-09 11:15 America/New_York', '2027-06-09 12:00 America/New_York'),
    ('Testing code that calls an LLM', 'Erie', '2027-06-09 11:15 America/New_York', '2027-06-09 12:00 America/New_York'),
    ('OOP vs. Data Oriented Programming: Which One to Choose?', 'Main Hall', '2027-06-09 11:15 America/New_York', '2027-06-09 12:00 America/New_York'),
    ('New in Spring Security 7: MFA, OAuth2 and more', 'Cuyahoga', '2027-06-09 13:15 America/New_York', '2027-06-09 14:00 America/New_York'),
    ('Four lightning talks: JDK 25 features you missed', 'Erie', '2027-06-09 13:15 America/New_York', '2027-06-09 14:00 America/New_York'),
    ('Spring AI Recipes: Practical Patterns for Building Intelligent Applications', 'Main Hall', '2027-06-09 13:15 America/New_York', '2027-06-09 14:00 America/New_York'),
    ('What''s New and What''s Next for GraalVM', 'Cuyahoga', '2027-06-09 14:15 America/New_York', '2027-06-09 15:00 America/New_York'),
    ('Deep dive into Model Context Protocol (MCP)', 'Erie', '2027-06-09 14:15 America/New_York', '2027-06-09 15:00 America/New_York'),
    ('Modular monoliths with Spring Modulith', 'Main Hall', '2027-06-09 14:15 America/New_York', '2027-06-09 15:00 America/New_York'),
    ('Patching and Security in the AI Era', 'Cuyahoga', '2027-06-09 15:30 America/New_York', '2027-06-09 16:15 America/New_York'),
    ('Spring AI tool calling with the services you already have', 'Erie', '2027-06-09 15:30 America/New_York', '2027-06-09 16:15 America/New_York'),
    ('Null safety you can compile: JSpecify in Spring Boot 4', 'Main Hall', '2027-06-09 15:30 America/New_York', '2027-06-09 16:15 America/New_York'),
    ('Keynote: Spring Boot 4 in production', 'Main Hall', '2027-06-09 16:15 America/New_York', '2027-06-09 17:00 America/New_York'),
    ('The Java module system, for people who avoided it', 'Cuyahoga', '2027-06-10 09:00 America/New_York', '2027-06-10 09:45 America/New_York'),
    ('Evaluating RAG answers in CI', 'Erie', '2027-06-10 09:00 America/New_York', '2027-06-10 09:45 America/New_York'),
    ('Spring Data JDBC without the magic', 'Main Hall', '2027-06-10 09:00 America/New_York', '2027-06-10 09:45 America/New_York'),
    ('Garbage collectors explained with one app', 'Cuyahoga', '2027-06-10 10:00 America/New_York', '2027-06-10 10:45 America/New_York'),
    ('Prompt injection for Java developers', 'Erie', '2027-06-10 10:00 America/New_York', '2027-06-10 10:45 America/New_York'),
    ('Declarative HTTP clients in Spring Boot 4', 'Main Hall', '2027-06-10 10:00 America/New_York', '2027-06-10 10:45 America/New_York'),
    ('Enterprise Observability with Trace Context & OpenTelemetry', 'Cuyahoga', '2027-06-10 11:15 America/New_York', '2027-06-10 12:00 America/New_York'),
    ('Enabling High-Throughput, Low-Latency Inference for Your AI Applications', 'Erie', '2027-06-10 11:15 America/New_York', '2027-06-10 12:00 America/New_York'),
    ('API versioning in Spring Framework 7', 'Main Hall', '2027-06-10 11:15 America/New_York', '2027-06-10 12:00 America/New_York'),
    ('Java 27 for busy developers', 'Cuyahoga', '2027-06-10 13:00 America/New_York', '2027-06-10 13:45 America/New_York'),
    ('Lightning talks: tools we can''t work without', 'Erie', '2027-06-10 13:00 America/New_York', '2027-06-10 13:45 America/New_York'),
    ('Testing Spring Boot 4 apps with MockMvcTester', 'Main Hall', '2027-06-10 13:00 America/New_York', '2027-06-10 13:45 America/New_York'),
    ('How Netflix Uses Java: 2026 Edition', 'Cuyahoga', '2027-06-10 14:00 America/New_York', '2027-06-10 14:45 America/New_York'),
    ('Choosing an embedding model for RAG', 'Erie', '2027-06-10 14:00 America/New_York', '2027-06-10 14:45 America/New_York'),
    ('Securing a Spring Boot 4 app, one rule at a time', 'Main Hall', '2027-06-10 14:00 America/New_York', '2027-06-10 14:45 America/New_York'),
    ('Virtual threads and your connection pool', 'Cuyahoga', '2027-06-10 15:15 America/New_York', '2027-06-10 16:00 America/New_York'),
    ('Evaluating AI agents with Spring AI', 'Erie', '2027-06-10 15:15 America/New_York', '2027-06-10 16:00 America/New_York'),
    ('Refactoring the ROI of Software: Continuous Modernization with Tanzu Platform', 'Main Hall', '2027-06-10 15:15 America/New_York', '2027-06-10 16:00 America/New_York'),
    ('Closing keynote: the next ten years of Java at work', 'Main Hall', '2027-06-10 16:15 America/New_York', '2027-06-10 17:00 America/New_York')
) as v(title, room, starts_at, ends_at)
join submission sub on sub.title = v.title
cross join conference c;

insert into schedule_break (conference_id, label, starts_at, ends_at)
select c.id, v.label, v.starts_at::timestamptz, v.ends_at::timestamptz
from (values
    ('Lunch · Foyer', '2027-06-08 12:30 America/New_York', '2027-06-08 13:30 America/New_York'),
    ('Coffee break · Foyer', '2027-06-09 10:45 America/New_York', '2027-06-09 11:15 America/New_York'),
    ('Lunch · Foyer and terrace', '2027-06-09 12:00 America/New_York', '2027-06-09 13:15 America/New_York'),
    ('Coffee break · Foyer', '2027-06-09 15:00 America/New_York', '2027-06-09 15:30 America/New_York'),
    ('Coffee break · Foyer', '2027-06-10 10:45 America/New_York', '2027-06-10 11:15 America/New_York'),
    ('Lunch · Foyer and terrace', '2027-06-10 12:00 America/New_York', '2027-06-10 13:00 America/New_York'),
    ('Coffee break · Foyer', '2027-06-10 14:45 America/New_York', '2027-06-10 15:15 America/New_York')
) as v(label, starts_at, ends_at)
cross join conference c;

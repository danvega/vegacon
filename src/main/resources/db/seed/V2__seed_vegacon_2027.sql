-- Sample data for VegaCon 2027. Every person and company here is made up.

insert into conference (name, city, venue, time_zone, starts_on, ends_on, cfp_opens_at, cfp_closes_at)
values ('VegaCon 2027', 'Cleveland, OH', 'Lakeside Hall', 'America/New_York',
        '2027-06-08', '2027-06-10',
        '2026-09-01 00:00 America/New_York', '2027-02-15 23:59 America/New_York');

insert into speaker (name, email, job_title, company, bio, github_username)
values ('Maren Albrecht', 'maren-albrecht@example.com', 'Staff Engineer', 'Northwind', 'Maren runs the platform team at Northwind and has shipped Spring apps since Boot 1.0.', 'maren-albrecht'),
       ('Tomás Ferreira', 'tomas-ferreira@example.com', 'Java Champion', 'Quarkline', 'Tomás works on JVM performance and writes about what the JIT does to your code.', 'tomas-ferreira'),
       ('Priya Raman', 'priya-raman@example.com', 'AI Platform Lead', 'Helio Health', 'Priya builds the AI platform at Helio Health, where every model call needs an audit trail.', 'priya-raman'),
       ('Jonas de Vries', 'jonas-devries@example.com', 'Principal Engineer', 'Brightpath', 'Jonas has taught Spring to more than a thousand developers.', 'jonas-devries'),
       ('Aiko Tanaka', 'aiko-tanaka@example.com', 'Developer Advocate', 'Kestrel Cloud', 'Aiko helps Java teams add AI features without rewriting their apps.', 'aiko-tanaka'),
       ('Sofia Marin', 'sofia-marin@example.com', 'Tech Lead', 'Ledgerly', 'Sofia leads a payments team that moved its whole domain model to records.', 'sofia-marin'),
       ('Kwame Mensah', 'kwame-mensah@example.com', 'SRE Manager', 'Fjord Pay', 'Kwame keeps Fjord Pay up and has opinions about dashboards.', 'kwame-mensah'),
       ('Lena Kowalski', 'lena-kowalski@example.com', 'ML Engineer', 'Tidebase', 'Lena writes the tests that keep Tidebase''s LLM features honest.', 'lena-kowalski'),
       ('Daniel Okafor', 'daniel-okafor@example.com', 'Security Engineer', 'Northwind', 'Daniel has migrated more security configs than he would like to admit.', 'daniel-okafor'),
       ('Inês Carvalho', 'ines-carvalho@example.com', 'Software Architect', 'Ledgerly', 'Inês splits big apps into modules before anyone reaches for microservices.', 'ines-carvalho'),
       ('Ravi Iyer', 'ravi-iyer@example.com', 'Performance Engineer', 'Quarkline', 'Ravi measures startup time for a living.', 'ravi-iyer'),
       ('Hannah Berg', 'hannah-berg@example.com', 'Staff Engineer', 'Tidebase', 'Hannah reads every JDK release note so you do not have to.', 'hannah-berg'),
       ('Mateo Rossi', 'mateo-rossi@example.com', 'Independent Consultant', null, 'Mateo helps teams get off JPA when it stops helping them.', 'mateo-rossi'),
       ('Yuki Sato', 'yuki-sato@example.com', 'Engineering Manager', 'Helio Health', 'Yuki manages the team that owns Helio Health''s oldest Java service.', 'yuki-sato'),
       ('Emma Lindqvist', 'emma-lindqvist@example.com', 'Data Engineer', 'Fjord Pay', 'Emma builds the pipelines behind Fjord Pay''s support assistant.', 'emma-lindqvist'),
       ('Noah Becker', 'noah-becker@example.com', 'Backend Engineer', 'Kestrel Cloud', 'Noah likes event logs more than most people do.', 'noah-becker');

insert into submission (conference_id, speaker_id, title, description, level, format, track, status, submitted_at)
select c.id, s.id, v.title, v.description, v.level, v.format, v.track, v.status, v.submitted_at::timestamptz
from (values
    -- Tuesday workshops
    ('jonas-devries', 'Hands-on Spring Boot 4: from start.spring.io to production', 'A full day of building one app, step by step, with every Spring Boot 4 feature you need on the job.', 'BEGINNER', 'WORKSHOP', 'SPRING', 'ACCEPTED', '2026-09-03 10:00 America/New_York'),
    ('ravi-iyer', 'Java performance lab: profiling with JFR', 'Bring a laptop and a slow app. We record, read, and fix real flight recordings together.', 'ADVANCED', 'WORKSHOP', 'JAVA', 'ACCEPTED', '2026-09-04 11:30 America/New_York'),
    ('priya-raman', 'Build your first agent with Spring AI', 'Tools, memory, and structured output. You leave with an agent that answers questions about your own data.', 'INTERMEDIATE', 'WORKSHOP', 'AI', 'ACCEPTED', '2026-09-04 15:00 America/New_York'),
    -- Wednesday
    ('maren-albrecht', 'Opening keynote: Spring Boot 4 in production', 'What a year of running Spring Boot 4 at Northwind taught us, and what we would do differently.', 'INTERMEDIATE', 'KEYNOTE', 'SPRING', 'ACCEPTED', '2026-09-01 09:00 America/New_York'),
    ('jonas-devries', 'What''s actually new in Spring Boot 4', 'Modular starters, API versioning, null safety, and the small changes that break your build.', 'INTERMEDIATE', 'TALK', 'SPRING', 'ACCEPTED', '2026-09-05 09:15 America/New_York'),
    ('tomas-ferreira', 'Virtual threads, two years later', 'What changed after moving 40 endpoints off a thread pool, and the two places it got slower.', 'ADVANCED', 'TALK', 'JAVA', 'ACCEPTED', '2026-09-05 13:40 America/New_York'),
    ('aiko-tanaka', 'Retrieval-augmented generation without the hype', 'A plain walk through RAG with Spring AI and Postgres. No vector database required.', 'BEGINNER', 'TALK', 'AI', 'ACCEPTED', '2026-09-06 16:20 America/New_York'),
    ('sofia-marin', 'Records, sealed types and pattern matching in real code', 'How a payments domain got smaller and safer with modern Java, and where it fought back.', 'INTERMEDIATE', 'TALK', 'JAVA', 'ACCEPTED', '2026-09-07 08:50 America/New_York'),
    ('kwame-mensah', 'Observability in Spring Boot 4 with Micrometer', 'Traces, metrics, and logs that line up, so you find the slow request before your users do.', 'INTERMEDIATE', 'TALK', 'SPRING', 'ACCEPTED', '2026-09-07 12:10 America/New_York'),
    ('lena-kowalski', 'Testing code that calls an LLM', 'Fakes, recorded answers, and evaluations. How to keep a test suite fast when the model is slow.', 'ADVANCED', 'TALK', 'AI', 'ACCEPTED', '2026-09-08 17:05 America/New_York'),
    ('priya-raman', 'Structured output with Spring AI', 'Turn model answers into Java records you can trust, and handle the times the model says no.', 'INTERMEDIATE', 'TALK', 'AI', 'ACCEPTED', '2026-09-09 10:45 America/New_York'),
    ('daniel-okafor', 'Migrating to Spring Security 7', 'The deprecations, the new defaults, and a checklist that got four apps upgraded in a week.', 'ADVANCED', 'TALK', 'SPRING', 'ACCEPTED', '2026-09-09 14:30 America/New_York'),
    ('hannah-berg', 'Four lightning talks: JDK 25 features you missed', 'Four speakers, ten minutes each, one JDK feature each.', 'BEGINNER', 'LIGHTNING', 'JAVA', 'ACCEPTED', '2026-09-10 09:00 America/New_York'),
    ('ines-carvalho', 'Modular monoliths with Spring Modulith', 'Keep one deployable, get clear boundaries, and let the tests tell you when a module leaks.', 'INTERMEDIATE', 'TALK', 'SPRING', 'ACCEPTED', '2026-09-10 11:25 America/New_York'),
    ('ravi-iyer', 'Native images: startup versus throughput', 'Real numbers from three services, and why the fastest start was not the best choice.', 'ADVANCED', 'TALK', 'JAVA', 'ACCEPTED', '2026-09-11 15:50 America/New_York'),
    ('aiko-tanaka', 'Exposing your Spring app as an MCP server', 'Let AI assistants call your existing services, safely, with a few annotations.', 'INTERMEDIATE', 'TALK', 'AI', 'ACCEPTED', '2026-09-12 10:10 America/New_York'),
    -- Thursday
    ('mateo-rossi', 'Spring Data JDBC without the magic', 'Aggregates, records, and SQL you can read. What you give up when you leave JPA, and what you get back.', 'INTERMEDIATE', 'TALK', 'SPRING', 'ACCEPTED', '2026-09-12 13:00 America/New_York'),
    ('yuki-sato', 'The Java module system, for people who avoided it', 'Why our oldest service finally got a module-info.java, and what broke on the way.', 'INTERMEDIATE', 'TALK', 'JAVA', 'ACCEPTED', '2026-09-13 09:40 America/New_York'),
    ('emma-lindqvist', 'Evaluating RAG answers in CI', 'A test suite that scores answers on every pull request, and the day it caught a bad prompt.', 'ADVANCED', 'TALK', 'AI', 'ACCEPTED', '2026-09-13 16:15 America/New_York'),
    ('daniel-okafor', 'Declarative HTTP clients in Spring Boot 4', 'HTTP interface clients from first call to retries, timeouts, and tests.', 'BEGINNER', 'TALK', 'SPRING', 'ACCEPTED', '2026-09-14 11:00 America/New_York'),
    ('tomas-ferreira', 'Garbage collectors explained with one app', 'One app, four collectors, and the graphs that show when each one wins.', 'INTERMEDIATE', 'TALK', 'JAVA', 'ACCEPTED', '2026-09-14 14:20 America/New_York'),
    ('lena-kowalski', 'Prompt injection for Java developers', 'How attackers talk to your model through your users, and the checks that stop them.', 'INTERMEDIATE', 'TALK', 'AI', 'ACCEPTED', '2026-09-15 10:30 America/New_York'),
    ('yuki-sato', 'Closing keynote: the next ten years of Java at work', 'What the teams at this conference will build next, and the skills that will matter.', 'INTERMEDIATE', 'KEYNOTE', 'JAVA', 'ACCEPTED', '2026-09-01 09:30 America/New_York'),
    -- Still in review, or turned down
    ('maren-albrecht', 'Testing Spring Boot 4 apps with Testcontainers', 'Real databases in every test, without slow builds. The setup we use across twelve services.', 'INTERMEDIATE', 'TALK', 'SPRING', 'SUBMITTED', '2026-09-16 20:15 America/New_York'),
    ('sofia-marin', 'Pattern matching puzzlers', 'Five switch expressions. Guess what they print.', 'INTERMEDIATE', 'LIGHTNING', 'JAVA', 'SUBMITTED', '2026-09-17 12:00 America/New_York'),
    ('noah-becker', 'Event sourcing with Spring Data JDBC', 'Store every change as an event with nothing but Postgres and Spring Data JDBC.', 'ADVANCED', 'TALK', 'SPRING', 'SUBMITTED', '2026-09-18 18:30 America/New_York'),
    ('noah-becker', 'Kotlin for Java teams', 'A gentle first look at Kotlin for teams that live in Java.', 'BEGINNER', 'TALK', 'JAVA', 'REJECTED', '2026-09-02 08:00 America/New_York')
) as v(speaker, title, description, level, format, track, status, submitted_at)
join speaker s on s.github_username = v.speaker
cross join conference c
where c.name = 'VegaCon 2027';

insert into session (conference_id, submission_id, room, starts_at, ends_at)
select c.id, sub.id, v.room, (v.day || ' ' || v.starts || ' America/New_York')::timestamptz, (v.day || ' ' || v.ends || ' America/New_York')::timestamptz
from (values
    ('Hands-on Spring Boot 4: from start.spring.io to production', 'Main Hall', '2027-06-08', '09:00', '17:00'),
    ('Java performance lab: profiling with JFR', 'Cuyahoga', '2027-06-08', '09:00', '17:00'),
    ('Build your first agent with Spring AI', 'Erie', '2027-06-08', '09:00', '17:00'),
    ('Opening keynote: Spring Boot 4 in production', 'Main Hall', '2027-06-09', '09:00', '09:45'),
    ('What''s actually new in Spring Boot 4', 'Main Hall', '2027-06-09', '10:00', '10:45'),
    ('Virtual threads, two years later', 'Cuyahoga', '2027-06-09', '10:00', '10:45'),
    ('Retrieval-augmented generation without the hype', 'Erie', '2027-06-09', '10:00', '10:45'),
    ('Records, sealed types and pattern matching in real code', 'Main Hall', '2027-06-09', '11:15', '12:00'),
    ('Observability in Spring Boot 4 with Micrometer', 'Cuyahoga', '2027-06-09', '11:15', '12:00'),
    ('Testing code that calls an LLM', 'Erie', '2027-06-09', '11:15', '12:00'),
    ('Structured output with Spring AI', 'Main Hall', '2027-06-09', '13:15', '14:00'),
    ('Migrating to Spring Security 7', 'Cuyahoga', '2027-06-09', '13:15', '14:00'),
    ('Four lightning talks: JDK 25 features you missed', 'Erie', '2027-06-09', '13:15', '14:00'),
    ('Modular monoliths with Spring Modulith', 'Main Hall', '2027-06-09', '14:15', '15:00'),
    ('Native images: startup versus throughput', 'Cuyahoga', '2027-06-09', '14:15', '15:00'),
    ('Exposing your Spring app as an MCP server', 'Erie', '2027-06-09', '14:15', '15:00'),
    ('Spring Data JDBC without the magic', 'Main Hall', '2027-06-10', '09:30', '10:15'),
    ('The Java module system, for people who avoided it', 'Cuyahoga', '2027-06-10', '09:30', '10:15'),
    ('Evaluating RAG answers in CI', 'Erie', '2027-06-10', '09:30', '10:15'),
    ('Declarative HTTP clients in Spring Boot 4', 'Main Hall', '2027-06-10', '10:45', '11:30'),
    ('Garbage collectors explained with one app', 'Cuyahoga', '2027-06-10', '10:45', '11:30'),
    ('Prompt injection for Java developers', 'Erie', '2027-06-10', '10:45', '11:30'),
    ('Closing keynote: the next ten years of Java at work', 'Main Hall', '2027-06-10', '11:45', '12:30')
) as v(title, room, day, starts, ends)
join submission sub on sub.title = v.title
cross join conference c
where c.name = 'VegaCon 2027';

insert into schedule_break (conference_id, label, starts_at, ends_at)
select c.id, v.label, (v.day || ' ' || v.starts || ' America/New_York')::timestamptz, (v.day || ' ' || v.ends || ' America/New_York')::timestamptz
from (values
    ('Lunch · Foyer', '2027-06-08', '12:30', '13:30'),
    ('Coffee break · Foyer', '2027-06-09', '10:45', '11:15'),
    ('Lunch · Foyer and terrace', '2027-06-09', '12:00', '13:15'),
    ('Coffee break · Foyer', '2027-06-10', '10:15', '10:45'),
    ('Lunch and goodbye · Foyer', '2027-06-10', '12:30', '13:30')
) as v(label, day, starts, ends)
cross join conference c
where c.name = 'VegaCon 2027';

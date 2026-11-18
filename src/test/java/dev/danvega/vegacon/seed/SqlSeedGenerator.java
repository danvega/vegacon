package dev.danvega.vegacon.seed;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import tools.jackson.databind.json.JsonMapper;

/**
 * Development utility: {@code ./mvnw -Pgenerate-sql-seed test-compile}.
 * Uses the same records as the JSON loader, without starting Spring or connecting to a database.
 */
public class SqlSeedGenerator {

	private static final String HEADER = """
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
			""";

	public static void main(String[] args) throws Exception {
		Path resources = Path.of(args[0]).resolve("src/main/resources");
		// This is a standalone Java program, so there is no Spring context to provide a mapper.
		SampleData data = JsonMapper.builder().build().readValue(
				resources.resolve("data/vegacon-2027.json").toFile(), SampleData.class);
		Path target = resources.resolve("db/seed/R__seed_vegacon_2027.sql");
		Files.writeString(target, generate(data));
		System.out.printf("Wrote %s: %d speakers, %d talks, %d sessions, %d breaks%n", target,
				data.speakers().size(), data.talks().size(),
				data.talks().stream().filter(t -> t.session() != null).count(), data.breaks().size());
	}

	static String generate(SampleData data) {
		if (data.talks().stream().map(SampleData.TalkJson::title).distinct().count() != data.talks().size()) {
			throw new IllegalArgumentException("Talk titles must be unique: the SQL joins on them");
		}
		var c = data.conference();
		String zone = c.timeZone();
		List<String> parts = new ArrayList<>();
		parts.add(HEADER);
		parts.add("""
				insert into conference (name, city, venue, time_zone, starts_on, ends_on, cfp_opens_at, cfp_closes_at)
				values (%s, %s, %s, %s,
				        %s, %s,
				        %s, %s);
				""".formatted(q(c.name()), q(c.city()), q(c.venue()), q(zone), q(c.startsOn()), q(c.endsOn()),
						local(c.cfpOpensAt(), zone), local(c.cfpClosesAt(), zone)));

		List<String> rows = data.speakers().stream().map(s -> "(%s, %s, %s, %s, %s, %s, %s)".formatted(
				q(s.name()), q(s.email()), q(s.jobTitle()), q(s.company()), q(s.bio()), q(s.githubUsername()), q(s.avatarUrl())))
			.toList();
		parts.add("insert into speaker (name, email, job_title, company, bio, github_username, avatar_url)\nvalues "
				+ String.join(",\n       ", rows) + ";\n");

		rows = data.talks().stream().map(t -> "    (%s, %s, %s, %s, %s, %s, %s, %s)".formatted(
				q(t.speaker()), q(t.title()), q(t.description()), q(t.level()), q(t.format()), q(t.track()),
				q(t.status()), local(t.submittedAt(), zone))).toList();
		parts.add("""
				insert into submission (conference_id, speaker_id, title, description, level, format, track, status, submitted_at)
				select c.id, s.id, v.title, v.description, v.level, v.format, v.track, v.status, v.submitted_at::timestamptz
				from (values
				""" + String.join(",\n", rows) + """

				) as v(speaker, title, description, level, format, track, status, submitted_at)
				join speaker s on s.github_username = v.speaker
				cross join conference c;
				""");

		rows = new ArrayList<>();
		for (var t : data.talks()) {
			if (t.coSpeakers() != null) {
				for (String username : t.coSpeakers().stream().distinct().toList()) {
					if (!username.equals(t.speaker())) {
						rows.add("    (%s, %s)".formatted(q(t.title()), q(username)));
					}
				}
			}
		}
		if (!rows.isEmpty()) {
			parts.add("""
					-- Talks with more than one speaker
					insert into co_speaker (submission_id, speaker_id)
					select sub.id, s.id
					from (values
					""" + String.join(",\n", rows) + """

					) as v(title, speaker)
					join submission sub on sub.title = v.title
					join speaker s on s.github_username = v.speaker;
					""");
		}

		rows = data.talks().stream().filter(t -> t.session() != null)
			.sorted(Comparator.comparing((SampleData.TalkJson t) -> t.session().day())
				.thenComparing(t -> t.session().starts()).thenComparing(t -> t.session().room()))
			.map(t -> "    (%s, %s, %s, %s)".formatted(q(t.title()), q(t.session().room()),
					at(t.session().day(), t.session().starts(), zone), at(t.session().day(), t.session().ends(), zone)))
			.toList();
		if (!rows.isEmpty()) {
			parts.add("""
					insert into session (conference_id, submission_id, room, starts_at, ends_at)
					select c.id, sub.id, v.room, v.starts_at::timestamptz, v.ends_at::timestamptz
					from (values
					""" + String.join(",\n", rows) + """

					) as v(title, room, starts_at, ends_at)
					join submission sub on sub.title = v.title
					cross join conference c;
					""");
		}

		rows = data.breaks().stream().map(b -> "    (%s, %s, %s)".formatted(q(b.label()),
				at(b.day(), b.starts(), zone), at(b.day(), b.ends(), zone))).toList();
		if (!rows.isEmpty()) {
			parts.add("""
					insert into schedule_break (conference_id, label, starts_at, ends_at)
					select c.id, v.label, v.starts_at::timestamptz, v.ends_at::timestamptz
					from (values
					""" + String.join(",\n", rows) + """

					) as v(label, starts_at, ends_at)
					cross join conference c;
					""");
		}
		return String.join("\n", parts);
	}

	private static String q(Object value) {
		return value == null ? "null" : "'" + value.toString().replace("'", "''") + "'";
	}

	private static String local(LocalDateTime dateTime, String zone) {
		return q(dateTime.toString().replace('T', ' ') + " " + zone);
	}

	private static String at(LocalDate day, LocalTime time, String zone) {
		return local(day.atTime(time), zone);
	}

}

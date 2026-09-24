package dev.danvega.vegacon.seed;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Map;
import java.util.stream.Collectors;

import dev.danvega.vegacon.TestcontainersConfiguration;
import dev.danvega.vegacon.conference.ConferenceRepository;
import dev.danvega.vegacon.schedule.CoSpeakerRepository;
import dev.danvega.vegacon.schedule.ScheduleBreakRepository;
import dev.danvega.vegacon.schedule.SessionRepository;
import dev.danvega.vegacon.speaker.Speaker;
import dev.danvega.vegacon.speaker.SpeakerRepository;
import dev.danvega.vegacon.submission.Submission;
import dev.danvega.vegacon.submission.SubmissionRepository;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.core.io.ClassPathResource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

/**
 * The SQL seed in db/seed must load exactly what data/vegacon-2027.json loads. After
 * changing the JSON, run {@code python3 tools/generate-sql-seed.py}.
 */
@SpringBootTest(properties = "spring.flyway.locations=classpath:db/migration,classpath:db/seed")
@Import(TestcontainersConfiguration.class)
class SqlSeedTests {

	@Autowired
	JsonMapper jsonMapper;

	@Autowired
	ConferenceRepository conferences;

	@Autowired
	SpeakerRepository speakers;

	@Autowired
	SubmissionRepository submissions;

	@Autowired
	SessionRepository sessions;

	@Autowired
	ScheduleBreakRepository breaks;

	@Autowired
	CoSpeakerRepository coSpeakers;

	@Test
	void sqlSeedLoadsTheSameDataAsTheJsonFile() throws Exception {
		SampleData json = jsonMapper.readValue(new ClassPathResource("data/vegacon-2027.json").getInputStream(),
				SampleData.class);
		ZoneId zone = ZoneId.of(json.conference().timeZone());

		var conference = conferences.findFirstByOrderByStartsOnDesc().orElseThrow();
		assertThat(conference.name()).isEqualTo(json.conference().name());
		assertThat(conference.cfpClosesAt()).isEqualTo(json.conference().cfpClosesAt().atZone(zone).toInstant());

		assertThat(speakers.findAll())
			.extracting(Speaker::githubUsername, Speaker::name, Speaker::email, Speaker::avatarUrl)
			.containsExactlyInAnyOrderElementsOf(json.speakers().stream()
				.map(s -> tuple(s.githubUsername(), s.name(), s.email(), s.avatarUrl()))
				.toList());

		Map<Long, String> username = speakers.findAll().stream()
			.collect(Collectors.toMap(Speaker::requireId, s -> String.valueOf(s.githubUsername())));
		assertThat(submissions.findAll())
			.extracting(s -> tuple(s.title(), username.get(s.speakerId()), s.status(), s.format(), s.track(), s.level()))
			.containsExactlyInAnyOrderElementsOf(json.talks().stream()
				.map(t -> tuple(t.title(), t.speaker(), t.status(), t.format(), t.track(), t.level()))
				.toList());

		Map<Long, String> title = submissions.findAll().stream()
			.collect(Collectors.toMap(Submission::requireId, Submission::title));
		assertThat(sessions.findAll()).extracting(s -> tuple(title.get(s.submissionId()), s.room(), s.startsAt(), s.endsAt()))
			.containsExactlyInAnyOrderElementsOf(json.talks().stream()
				.filter(t -> t.session() != null)
				.map(t -> tuple(t.title(), t.session().room(), at(t.session().day(), t.session().starts(), zone),
						at(t.session().day(), t.session().ends(), zone)))
				.toList());

		assertThat(coSpeakers.findAll()).extracting(c -> tuple(title.get(c.submissionId()), username.get(c.speakerId())))
			.containsExactlyInAnyOrderElementsOf(json.talks().stream()
				.filter(t -> t.coSpeakers() != null)
				.flatMap(t -> t.coSpeakers().stream().filter(u -> !u.equals(t.speaker())).map(u -> tuple(t.title(), u)))
				.toList());

		assertThat(breaks.findAll()).extracting(b -> tuple(b.label(), b.startsAt(), b.endsAt()))
			.containsExactlyInAnyOrderElementsOf(json.breaks().stream()
				.map(b -> tuple(b.label(), at(b.day(), b.starts(), zone), at(b.day(), b.ends(), zone)))
				.toList());
	}

	private static java.time.Instant at(LocalDate day, LocalTime time, ZoneId zone) {
		return day.atTime(time).atZone(zone).toInstant();
	}

}

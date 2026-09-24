package dev.danvega.vegacon.seed;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;

import dev.danvega.vegacon.TestcontainersConfiguration;
import dev.danvega.vegacon.conference.ConferenceRepository;
import dev.danvega.vegacon.schedule.ScheduleBreakRepository;
import dev.danvega.vegacon.schedule.SessionRepository;
import dev.danvega.vegacon.speaker.SpeakerRepository;
import dev.danvega.vegacon.submission.SubmissionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import tools.jackson.databind.json.JsonMapper;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class SampleDataLoaderTests {

	@Autowired
	SampleDataLoader loader;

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

	@Test
	void loadsVegaCon2027OnStartup() {
		var conference = conferences.findFirstByOrderByStartsOnDesc().orElseThrow();
		assertThat(conference.city()).isEqualTo("Cleveland, OH");
		// 11:59 PM Eastern (EST) on Feb 15 is 4:59 AM UTC on Feb 16
		assertThat(conference.cfpClosesAt()).isEqualTo(Instant.parse("2027-02-16T04:59:00Z"));

		assertThat(speakers.count()).isEqualTo(16);
		assertThat(submissions.count()).isEqualTo(27);
		assertThat(sessions.count()).isEqualTo(23);
		assertThat(breaks.count()).isEqualTo(5);
		assertThat(speakers.findByGithubUsername("maren-albrecht").orElseThrow().avatarUrl())
			.isEqualTo("/images/speakers/maren-albrecht.jpg");

		// The opening keynote: 9:00 AM Eastern (EDT) on June 9 is 1:00 PM UTC
		assertThat(sessions.findAll()).anySatisfy(s -> {
			assertThat(s.room()).isEqualTo("Main Hall");
			assertThat(s.startsAt()).isEqualTo(Instant.parse("2027-06-09T13:00:00Z"));
		});
	}

	@Test
	void loadingTwiceDoesNotDuplicateAnything() throws Exception {
		loader.run();
		assertThat(speakers.count()).isEqualTo(16);
	}

	@Test
	@Transactional
	void aTypoInASpeakerNameFailsWithAClearMessage(@TempDir Path dir) throws Exception {
		// Start from an empty database. The transaction rolls all of this back.
		sessions.deleteAll();
		breaks.deleteAll();
		submissions.deleteAll();
		speakers.deleteAll();
		conferences.deleteAll();

		String json = new ClassPathResource("data/vegacon-2027.json").getContentAsString(StandardCharsets.UTF_8)
			.replaceFirst("\"speaker\": \"jonas-devries\"", "\"speaker\": \"jonas-devris\"");
		Path file = Files.writeString(dir.resolve("vegacon-2027.json"), json);
		var typo = new SampleDataLoader(jsonMapper, new FileSystemResource(file), conferences, speakers, submissions,
				sessions, breaks);

		assertThatIllegalStateException().isThrownBy(typo::run)
			.withMessage("Talk \"What's actually new in Spring Boot 4\" names speaker "
					+ "\"jonas-devris\", but vegacon-2027.json has no speaker with that GitHub username");
	}

}

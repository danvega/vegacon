package dev.danvega.vegacon.seed;

import java.io.IOException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

import dev.danvega.vegacon.conference.Conference;
import dev.danvega.vegacon.conference.ConferenceRepository;
import dev.danvega.vegacon.speaker.Speaker;
import dev.danvega.vegacon.speaker.SpeakerRepository;
import dev.danvega.vegacon.submission.Submission;
import dev.danvega.vegacon.submission.SubmissionRepository;

/**
 * Loads the VegaCon 2027 sample data from JSON on startup, when the database is empty.
 */
@Component
class SampleDataLoader implements CommandLineRunner {

	private static final Logger log = LoggerFactory.getLogger(SampleDataLoader.class);

	private final JsonMapper jsonMapper;

	private final Resource file;

	private final ConferenceRepository conferences;

	private final SpeakerRepository speakers;

	private final SubmissionRepository submissions;

	SampleDataLoader(JsonMapper jsonMapper, @Value("classpath:data/vegacon-2027.json") Resource file,
			ConferenceRepository conferences, SpeakerRepository speakers, SubmissionRepository submissions) {
		this.jsonMapper = jsonMapper;
		this.file = file;
		this.conferences = conferences;
		this.speakers = speakers;
		this.submissions = submissions;
	}

	@Override
	@Transactional
	public void run(String... args) throws IOException {
		if (conferences.count() > 0) {
			log.info("Sample data already loaded, skipping {}", file.getFilename());
			return;
		}

		// The auto-configured JsonMapper already knows java.time. No modules to register.
		SampleData data = jsonMapper.readValue(file.getInputStream(), SampleData.class);

		var c = data.conference();
		ZoneId zone = ZoneId.of(c.timeZone());
		Conference conference = conferences.save(new Conference(null, c.name(), c.city(), c.venue(), c.timeZone(),
				c.startsOn(), c.endsOn(), instant(c.cfpOpensAt(), zone), instant(c.cfpClosesAt(), zone)));

		Map<String, Speaker> byUsername = new HashMap<>();
		for (SampleData.SpeakerJson s : data.speakers()) {
			byUsername.put(s.githubUsername(), speakers.save(new Speaker(null, s.name(), s.email(), s.jobTitle(),
					s.company(), s.bio(), s.githubUsername(), s.avatarUrl())));
		}

		for (SampleData.TalkJson t : data.talks()) {
			// A typo in the file gets a clear message, not a NullPointerException.
			Speaker speaker = byUsername.get(t.speaker());
			if (speaker == null) {
				throw new IllegalStateException("Talk \"%s\" names speaker \"%s\", but %s has no speaker with that GitHub username"
					.formatted(t.title(), t.speaker(), file.getFilename()));
			}
			submissions.save(new Submission(null, conference.id(), speaker.id(), t.title(), t.description(),
					t.level(), t.format(), t.track(), t.status(), instant(t.submittedAt(), zone)));
		}

		log.info("Loaded {} with {} speakers and {} talks from {}", conference.name(), data.speakers().size(),
				data.talks().size(), file.getFilename());
	}

	private static Instant instant(LocalDateTime local, ZoneId zone) {
		return local.atZone(zone).toInstant();
	}

}

package dev.danvega.vegacon;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import dev.danvega.vegacon.conference.Conference;
import dev.danvega.vegacon.conference.ConferenceRepository;
import dev.danvega.vegacon.speaker.SpeakerRepository;
import dev.danvega.vegacon.submission.SubmissionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@AutoConfigureMockMvc
@Import({ TestcontainersConfiguration.class, VegaconWebTests.CfpIsOpen.class })
@Transactional
class VegaconWebTests {

	/** 1 October 2026: the CFP for VegaCon 2027 is open. */
	@TestConfiguration(proxyBeanMethods = false)
	static class CfpIsOpen {

		@Bean
		@Primary
		Clock testClock() {
			return Clock.fixed(Instant.parse("2026-10-01T10:00:00Z"), ZoneOffset.UTC);
		}

	}

	private static final String LONG_ENOUGH = "We replaced 60 JPA entities with records and sealed interfaces. "
			+ "This talk shows what got simpler, what didn't, and how we kept the database schema stable while the "
			+ "domain model changed underneath it. You will see the before and after code, the tests that caught our "
			+ "mistakes, and the three places where a plain class was still the better choice.";

	@Autowired
	MockMvcTester mvc;

	@Autowired
	ConferenceRepository conferences;

	@Autowired
	SpeakerRepository speakers;

	@Autowired
	SubmissionRepository submissions;

	Long conferenceId;

	Long maren;

	@BeforeEach
	void setUp() {
		conferenceId = conferences.findFirstByOrderByStartsOnDesc().orElseThrow().id();
		maren = speakers.findByGithubUsername("maren-albrecht").orElseThrow().id();
	}

	@Test
	void landingShowsTheConferenceAndItsCfpStatus() {
		assertThat(mvc.get().uri("/")).hasStatusOk()
			.bodyText()
			.contains("VegaCon 2027", "June 8–10, Lakeside Hall, Cleveland, OH", "CFP open until Feb 15, 2027", "Maren Albrecht",
					"Cfp.OPEN", "All 15 speakers");
	}

	@Test
	void scheduleOpensOnTheFirstConferenceDay() {
		assertThat(mvc.get().uri("/schedule")).hasStatusOk()
			.bodyText()
			.contains("Opening keynote: Spring Boot 4 in production", "Coffee break · Foyer", "13 sessions · 3 rooms",
					"1,200 seats", "9:00 AM", "All times are EDT", "Wed, June 9");
	}

	@Test
	void scheduleFiltersByTrack() {
		assertThat(mvc.get().uri("/schedule?day=2027-06-09&track=JAVA")).hasStatusOk()
			.bodyText()
			.contains("Virtual threads, two years later")
			.doesNotContain("Observability in Spring Boot 4 with Micrometer", "Opening keynote");
	}

	@Test
	void workshopDayShowsTheWorkshops() {
		assertThat(mvc.get().uri("/schedule?day=2027-06-08")).hasStatusOk()
			.bodyText()
			.contains("Build your first agent with Spring AI", "Workshops");
	}

	@Test
	void speakerCardsLinkToTheirPage() {
		assertThat(mvc.get().uri("/")).hasStatusOk().bodyText().contains("href=\"/speakers/" + maren + "\"");
		assertThat(mvc.get().uri("/speakers")).hasStatusOk().bodyText().contains("href=\"/speakers/" + maren + "\"");
	}

	@Test
	void speakerPageShowsBioAndScheduledTalks() {
		assertThat(mvc.get().uri("/speakers/{id}", maren)).hasStatusOk()
			.bodyText()
			.contains("Maren Albrecht", "Staff Engineer, Northwind", "Maren runs the platform team",
					"Opening keynote: Spring Boot 4 in production", "Wed, June 9 · 9:00 AM to 9:45 AM · Main Hall",
					"@maren-albrecht")
			// Talks still in review stay private.
			.doesNotContain("Testing Spring Boot 4 apps with Testcontainers");
	}

	@Test
	void speakerWithNothingScheduledHasNoPage() {
		Long noah = speakers.findByGithubUsername("noah-becker").orElseThrow().id();
		assertThat(mvc.get().uri("/speakers/{id}", noah)).hasStatus(HttpStatus.NOT_FOUND);
		assertThat(mvc.get().uri("/speakers/{id}", 999_999)).hasStatus(HttpStatus.NOT_FOUND);
	}

	@Test
	void talkPageShowsWhenWhereAndWho() {
		Long talk = talk("Virtual threads, two years later");
		assertThat(mvc.get().uri("/talks/{id}", talk)).hasStatusOk()
			.bodyText()
			.contains("Virtual threads, two years later", "What changed after moving 40 endpoints",
					"Wed, June 9", "10:00 AM to 10:45 AM", "Cuyahoga", "400 seats", "Tomás Ferreira",
					"href=\"/speakers/", "Also at this time", "Retrieval-augmented generation without the hype");
	}

	@Test
	void scheduleAndSpeakerPagesLinkToTalks() {
		Long keynote = talk("Opening keynote: Spring Boot 4 in production");
		Long virtualThreads = talk("Virtual threads, two years later");
		assertThat(mvc.get().uri("/schedule?day=2027-06-09")).hasStatusOk()
			.bodyText()
			.contains("href=\"/talks/" + keynote + "\"", "href=\"/talks/" + virtualThreads + "\"");
		assertThat(mvc.get().uri("/speakers/{id}", maren)).hasStatusOk()
			.bodyText()
			.contains("href=\"/talks/" + keynote + "\"");
	}

	@Test
	void talkStillInReviewHasNoPage() {
		assertThat(mvc.get().uri("/talks/{id}", talk("Testing Spring Boot 4 apps with Testcontainers")))
			.hasStatus(HttpStatus.NOT_FOUND);
	}

	@Test
	void validTalkIsSaved() {
		long before = mine();
		assertThat(submit("Records all the way down", LONG_ENOUGH, "JAVA", "TALK")).hasStatus3xxRedirection()
			.hasRedirectedUrl("/my/submissions");
		assertThat(mine()).isEqualTo(before + 1);
	}

	@Test
	void shortDescriptionIsRejected() {
		long before = mine();
		String description = "We replaced 60 JPA entities with records and sealed interfaces. This talk shows what got simpler and what didn't.";
		assertThat(submit("Records all the way down", description, "JAVA", "TALK")).hasStatus(HttpStatus.BAD_REQUEST)
			.bodyText()
			.contains("Fix 1 problem before you submit", "Description is too short (" + description.length() + " of 280 characters)",
					"TOO_SHORT");
		assertThat(mine()).isEqualTo(before);
	}

	@Test
	void speakersCannotPickKeynote() {
		assertThat(submit("A keynote, please", LONG_ENOUGH, "SPRING", "KEYNOTE")).hasStatus(HttpStatus.BAD_REQUEST)
			.bodyText()
			.contains("Pick a format");
	}

	@Test
	void thirdSubmissionIsTheLimit() {
		// Maren already has two talks in the seed data.
		assertThat(submit("Talk three", LONG_ENOUGH, "SPRING", "TALK")).hasStatus3xxRedirection();
		assertThat(submit("Talk four", LONG_ENOUGH, "SPRING", "TALK")).hasStatus(HttpStatus.BAD_REQUEST)
			.bodyText()
			.contains("You already have 3 submissions for VegaCon 2027");
		assertThat(mine()).isEqualTo(3);
	}

	@Test
	void talkSentAfterTheCfpClosesIsRejected() {
		closeCfp();
		long before = mine();
		assertThat(mvc.get().uri("/cfp")).hasStatusOk().bodyText().contains("CFP closed", "Submissions are closed");
		assertThat(submit("Too late", LONG_ENOUGH, "JAVA", "TALK")).hasStatus(HttpStatus.CONFLICT)
			.bodyText()
			.contains("CFP_CLOSED");
		assertThat(mine()).isEqualTo(before);
	}

	private MvcTestResult submit(String title, String description, String track, String format) {
		return mvc.post()
			.uri("/cfp")
			.param("title", title)
			.param("description", description)
			.param("track", track)
			.param("format", format)
			.param("level", "INTERMEDIATE")
			.exchange();
	}

	private Long talk(String title) {
		return submissions.findAll().stream().filter(s -> s.title().equals(title)).findFirst().orElseThrow().id();
	}

	private long mine() {
		return submissions.findByConferenceIdAndSpeakerIdOrderBySubmittedAtDesc(conferenceId, maren).size();
	}

	private void closeCfp() {
		Conference c = conferences.findById(conferenceId).orElseThrow();
		conferences.save(new Conference(c.id(), c.name(), c.city(), c.venue(), c.timeZone(), c.startsOn(), c.endsOn(),
				c.cfpOpensAt(), Instant.parse("2026-09-30T00:00:00Z")));
	}

}

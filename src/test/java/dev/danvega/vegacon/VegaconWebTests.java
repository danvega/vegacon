package dev.danvega.vegacon;

import dev.danvega.vegacon.speaker.Speaker;
import dev.danvega.vegacon.speaker.SpeakerRepository;
import dev.danvega.vegacon.submission.SubmissionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * The pages, tested the way a browser sees them. MockMvcTester calls the controllers without
 * starting a server, and the sample data in a real Postgres (from Testcontainers) is the test data.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@Transactional
class VegaconWebTests {

	@Autowired
	MockMvcTester mvc;

	@Autowired
	SpeakerRepository speakers;

	@Autowired
	SubmissionRepository submissions;

	Long nate;

	@BeforeEach
	void setUp() {
		nate = speakers.findByGithubUsername("ntschutta").orElseThrow().id();
	}

	@Test
	void landingShowsTheConferenceAndItsTracks() {
		assertThat(mvc.get().uri("/")).hasStatusOk()
			.bodyText()
			.contains("VegaCon 2027", "Lakeside Hall, Cleveland, OH", "3 tracks", "Spring", "Java", "AI",
					"/schedule?track=JAVA");
	}

	@Test
	void scheduleOpensOnTheFirstConferenceDay() {
		assertThat(mvc.get().uri("/schedule")).hasStatusOk()
			.bodyText()
			.contains("Fundamentals of Software Engineering in the age of AI", "Coffee break · Foyer",
					"17 sessions on this day · 3 rooms", "9:00 AM", "All times are EDT", "Wed, June 9");
	}

	@Test
	void conferenceDaysRunFromNineToFive() {
		for (String day : new String[] { "2027-06-09", "2027-06-10" }) {
			var page = assertThat(mvc.get().uri("/schedule?day=" + day)).hasStatusOk().bodyText();
			page.contains("9:00 AM", "5:00 PM");
			page.doesNotContain("8:", "5:15 PM", "6:00 PM");
		}
		assertThat(mvc.get().uri("/schedule?day=2027-06-10")).bodyText()
			.contains("Closing keynote: the next ten years of Java at work", "4:15 PM");
	}

	@Test
	void scheduleFiltersByTrack() {
		assertThat(mvc.get().uri("/schedule?day=2027-06-09&track=JAVA")).hasStatusOk()
			.bodyText()
			.contains("Virtual threads, two years later")
			.doesNotContain("Observability in Spring Boot 4 with Micrometer", "Fundamentals of Software Engineering in the age of AI");
	}

	@Test
	void workshopDayShowsTheWorkshops() {
		assertThat(mvc.get().uri("/schedule?day=2027-06-08")).hasStatusOk()
			.bodyText()
			.contains("Build your first agent with Spring AI", "Workshops");
	}

	@Test
	void fullSpeakerLineupIsAlphabeticalAndExcludesUnscheduledSpeakers() {
		speakers.save(new Speaker(null, "Aardvark Unscheduled", "unscheduled@example.com", null, null, null, null, null));
		assertThat(mvc.get().uri("/speakers")).hasStatusOk().bodyText()
			.contains("href=\"/speakers/" + nate + "\"")
			.containsSubsequence("Aiko Tanaka", "Alina Yurenko", "Chris DeMars", "Chris Judd", "Cora Iberkleid", "Craig Walls",
					"Daniel Garnier-Moiroux", "James Ward", "Nate Schutta", "Paul Bakker", "Spencer Gibb", "Venkat Subramaniam", "Yuki Sato")
			.doesNotContain("Aardvark Unscheduled");
	}

	@Test
	void speakerPageShowsBioAndScheduledTalks() {
		assertThat(mvc.get().uri("/speakers/{id}", nate)).hasStatusOk()
			.bodyText()
			.contains("Nate Schutta", "Software Architect &amp; Author", "Nate Schutta is a software architect",
					"Fundamentals of Software Engineering in the age of AI", "Wed, June 9 · 9:00 AM to 9:45 AM · Main Hall",
					"@ntschutta")
			// Talks still in review stay private.
			.doesNotContain("Testing Spring Boot 4 apps with Testcontainers");
	}

	@Test
	void speakerWithNothingScheduledHasNoPage() {
		// Everyone in the seed data is on the schedule, so add someone who isn't. The test rolls it back.
		Long unscheduled = speakers.save(new Speaker(null, "Sam Example", "sam@example.com", null, null, null, "sam-example", null)).id();
		assertThat(mvc.get().uri("/speakers/{id}", unscheduled)).hasStatus(HttpStatus.NOT_FOUND);
		assertThat(mvc.get().uri("/speakers/{id}", 999_999)).hasStatus(HttpStatus.NOT_FOUND);
	}

	@Test
	void talkPageShowsWhenWhereAndWho() {
		Long talk = talk("Virtual threads, two years later");
		assertThat(mvc.get().uri("/talks/{id}", talk)).hasStatusOk()
			.bodyText()
			.contains("Virtual threads, two years later", "What changed after moving 40 endpoints",
					"Wed, June 9", "10:00 AM to 10:45 AM", "Cuyahoga", "Tomás Ferreira",
					"href=\"/speakers/", "Also at this time", "Retrieval-augmented generation without the hype");
	}

	@Test
	void scheduleAndSpeakerPagesLinkToTalks() {
		Long keynote = talk("Fundamentals of Software Engineering in the age of AI");
		Long virtualThreads = talk("Virtual threads, two years later");
		assertThat(mvc.get().uri("/schedule?day=2027-06-09")).hasStatusOk()
			.bodyText()
			.contains("href=\"/talks/" + keynote + "\"", "href=\"/talks/" + virtualThreads + "\"");
		assertThat(mvc.get().uri("/speakers/{id}", nate)).hasStatusOk()
			.bodyText()
			.contains("href=\"/talks/" + keynote + "\"");
	}

	@Test
	void talkStillInReviewHasNoPage() {
		assertThat(mvc.get().uri("/talks/{id}", talk("Testing Spring Boot 4 apps with Testcontainers")))
			.hasStatus(HttpStatus.NOT_FOUND);
	}

	private Long talk(String title) {
		return submissions.findAll().stream().filter(s -> s.title().equals(title)).findFirst().orElseThrow().id();
	}

}

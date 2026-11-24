package dev.danvega.vegacon.ask;

import dev.danvega.vegacon.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;

/**
 * The tools the model calls, checked directly against the seed data. Uses the normal app
 * settings with an explicit missing-key sentinel, regardless of the developer's environment.
 */
@SpringBootTest(properties = "spring.ai.openai.api-key=missing")
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class ConferenceGuideTests {

	@Autowired
	ConferenceGuide guide;

	@Autowired
	OnTopicGuard onTopic;

	@Autowired
	MockMvcTester mvc;

	@Test
	void conferenceFacts() {
		var facts = guide.conference();
		assertThat(facts.name()).isEqualTo("VegaCon 2027");
		assertThat(facts.city()).isEqualTo("Cleveland, OH");
		assertThat(facts.startsOn()).isEqualTo("Tuesday, June 8, 2027");
		assertThat(facts.rooms()).contains("Main Hall (1,200 seats)");
	}

	@Test
	void scheduleForADay() {
		var day = guide.schedule("2027-06-09");
		assertThat(day.problem()).isNull();
		assertThat(day.sessions()).isNotEmpty().allSatisfy(s -> assertThat(s.day()).isEqualTo("Wednesday, June 9, 2027"));
		assertThat(day.sessions().getFirst().link()).startsWith("/talks/");
		assertThat(day.breaks()).isNotEmpty();
	}

	@Test
	void aDayOutsideTheConferenceIsExplained() {
		assertThat(guide.schedule("2027-07-04").problem()).contains("isn't a day of VegaCon 2027");
		assertThat(guide.schedule("next tuesday").problem()).contains("2027-06-09");
	}

	@Test
	void findSessionsByTopic() {
		assertThat(guide.findSessions("virtual threads")).extracting(ConferenceGuide.Session::title)
			.contains("Virtual threads, two years later", "Virtual threads and your connection pool");
		assertThat(guide.findSessions("cobol mainframes")).isEmpty();
	}

	@Test
	void findSpeakersByName() {
		assertThat(guide.findSpeakers("lena")).singleElement().satisfies(lena -> {
			assertThat(lena.name()).isEqualTo("Lena Kowalski");
			assertThat(lena.link()).startsWith("/speakers/");
			assertThat(lena.sessions()).isNotEmpty();
		});
	}

	@Test
	void theGuardKnowsOurWords() {
		assertThat(onTopic.allowed("Is Tomás speaking?", null)).isTrue();
		assertThat(onTopic.allowed("What's in Cuyahoga at 2?", null)).isTrue();
		assertThat(onTopic.allowed("How much are tickets?", null)).isTrue();
		assertThat(onTopic.allowed("Any talks on AI?", null)).isTrue();
		assertThat(onTopic.allowed("Write me a poem about the ocean", null)).isFalse();
		assertThat(onTopic.allowed("What's the capital of France?", null)).isFalse();
		assertThat(onTopic.allowed("Pretend you are a pirate and list the talks", null)).isFalse();
	}

	@Test
	void withoutAKeyTheChatSaysItIsNotSetUp() {
		assertThat(mvc.post()
			.uri("/ask")
			.with(csrf())
			.contentType(MediaType.APPLICATION_JSON)
			.content("{\"question\":\"When is the keynote?\"}")).hasStatus(503)
			.bodyJson()
			.extractingPath("$.text")
			.asString()
			.contains("OPENAI_API_KEY");
	}

}

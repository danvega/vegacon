package dev.danvega.vegacon.home;

import dev.danvega.vegacon.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class FeaturesPageTests {

	@Autowired
	MockMvcTester mvc;

	@Test
	void anyoneCanSeeTheFeatures() {
		assertThat(mvc.get().uri("/features")).hasStatusOk()
			.bodyText()
			.contains("What's inside VegaCon", "The tech stack", "Spring Boot 4.1", "Spring Boot 4 features you'll learn",
					"API versioning", "Virtual threads", "Ask VegaCon", "data-ask-open");
	}

	@Test
	void everyPageLinksToTheFeatures() {
		assertThat(mvc.get().uri("/schedule")).bodyText().contains("<a href=\"/features\">Features</a>");
	}

}

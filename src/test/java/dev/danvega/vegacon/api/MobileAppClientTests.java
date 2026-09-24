package dev.danvega.vegacon.api;

import java.util.List;
import java.util.Map;

import dev.danvega.vegacon.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.web.client.ApiVersionInserter;
import org.springframework.web.client.RestClient;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * The client side: a RestClient, like the one in the VegaCon mobile app, sets its
 * API version once, and every request sends it.
 */
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@Import(TestcontainersConfiguration.class)
class MobileAppClientTests {

	@LocalServerPort
	int port;

	@Test
	void newAppAsksForVersion2WithAHeader() {
		RestClient client = RestClient.builder()
			.baseUrl("http://localhost:" + port)
			.apiVersionInserter(ApiVersionInserter.useHeader("API-Version"))
			.defaultApiVersion(2)
			.build();

		var response = client.get().uri("/api/schedule").retrieve().toEntity(Schedule.class);

		assertThat(response.getHeaders().containsHeader("Sunset")).isFalse();
		assertThat(response.getBody().sessions().getFirst()).containsKey("speakers");
	}

	@Test
	void oldAppStillWorksAndLearnsVersion1IsGoingAway() {
		RestClient client = RestClient.builder().baseUrl("http://localhost:" + port).build();

		var response = client.get().uri("/api/schedule").retrieve().toEntity(Schedule.class);

		assertThat(response.getHeaders().getFirst("Sunset")).isEqualTo("Sun, 31 Jan 2027 05:00:00 GMT");
		assertThat(response.getBody().sessions().getFirst()).containsKey("speaker");
	}

	/** Just enough of the response to check which shape came back. */
	record Schedule(List<Map<String, Object>> sessions) {
	}

}

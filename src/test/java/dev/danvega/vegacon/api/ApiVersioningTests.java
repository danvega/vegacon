package dev.danvega.vegacon.api;

import dev.danvega.vegacon.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class ApiVersioningTests {

	@Autowired
	MockMvcTester mvc;

	@Test
	void headerAsksForVersion2() {
		assertThat(mvc.get().uri("/api/schedule").header("API-Version", "2")).hasStatusOk()
			.bodyJson()
			.hasPath("$.sessions[0].speakers[0].name")
			.doesNotHavePath("$.sessions[0].speaker");
	}

	@Test
	void pathAsksForVersion2() {
		assertThat(mvc.get().uri("/api/v2/schedule")).hasStatusOk().bodyJson().hasPath("$.sessions[0].speakers");
	}

	@Test
	void pathWinsOverTheHeader() {
		assertThat(mvc.get().uri("/api/v2/schedule").header("API-Version", "1")).hasStatusOk()
			.bodyJson()
			.hasPath("$.sessions[0].speakers");
	}

	@Test
	void noVersionMeansVersion1ForTheFirstMobileApp() {
		assertThat(mvc.get().uri("/api/schedule")).hasStatusOk()
			.bodyJson()
			.hasPath("$.sessions[0].speaker")
			.doesNotHavePath("$.sessions[0].speakers");
	}

	@Test
	void unknownVersionIsABadRequest() {
		assertThat(mvc.get().uri("/api/schedule").header("API-Version", "3")).hasStatus(HttpStatus.BAD_REQUEST);
	}

}

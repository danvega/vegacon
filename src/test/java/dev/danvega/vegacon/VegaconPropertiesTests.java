package dev.danvega.vegacon;

import org.junit.jupiter.api.Test;

import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.boot.validation.autoconfigure.ValidationAutoConfiguration;
import org.springframework.context.annotation.Configuration;

import static org.assertj.core.api.Assertions.assertThat;

/** A bad setting in application.yaml stops the app on startup, with a message that names it. */
class VegaconPropertiesTests {

	private final ApplicationContextRunner runner = new ApplicationContextRunner()
		.withConfiguration(AutoConfigurations.of(ValidationAutoConfiguration.class))
		.withUserConfiguration(Config.class)
		.withPropertyValues("vegacon.cfp.closing-soon-days=7", "vegacon.rooms[0].name=Main Hall",
				"vegacon.rooms[0].seats=1200", "vegacon.links.course=https://example.com/course",
				"vegacon.links.repo=https://example.com/repo");

	@Test
	void goodSettingsStart() {
		runner.withPropertyValues("vegacon.cfp.max-submissions-per-speaker=3")
			.run(context -> assertThat(context).hasNotFailed());
	}

	@Test
	void zeroSubmissionsPerSpeakerStopsTheApp() {
		runner.withPropertyValues("vegacon.cfp.max-submissions-per-speaker=0")
			.run(context -> assertThat(context).getFailure()
				.rootCause()
				.hasMessageContaining("cfp.maxSubmissionsPerSpeaker")
				.hasMessageContaining("must be greater than or equal to 1"));
	}

	@Configuration(proxyBeanMethods = false)
	@EnableConfigurationProperties(VegaconProperties.class)
	static class Config {

	}

}

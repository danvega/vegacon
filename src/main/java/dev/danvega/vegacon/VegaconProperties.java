package dev.danvega.vegacon;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * VegaCon settings from application.yaml, bound to a record.
 */
@ConfigurationProperties("vegacon")
public record VegaconProperties(Cfp cfp) {

	public record Cfp(int maxSubmissionsPerSpeaker, int closingSoonDays) {
	}

}

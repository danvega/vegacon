package dev.danvega.vegacon;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * VegaCon settings from application.yaml. {@code @Validated} checks them on startup, so
 * a typo like {@code max-submissions-per-speaker: 0} stops the app with a clear message.
 */
@Validated
@ConfigurationProperties("vegacon")
public record VegaconProperties(@NotNull @Valid Cfp cfp) {

	public record Cfp(@Min(1) int maxSubmissionsPerSpeaker, @Min(0) int closingSoonDays) {
	}

}

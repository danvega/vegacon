package dev.danvega.vegacon;

import java.util.List;
import java.util.Locale;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * VegaCon settings from application.yaml. {@code @Validated} checks them on startup, so
 * a typo like {@code max-submissions-per-speaker: 0} stops the app with a clear message.
 */
@Validated
@ConfigurationProperties("vegacon")
public record VegaconProperties(@NotNull @Valid Cfp cfp, @NotEmpty List<@Valid Room> rooms, @NotNull @Valid Links links) {

	public record Cfp(@Min(1) int maxSubmissionsPerSpeaker, @Min(0) int closingSoonDays) {
	}

	/** Where the tickets page sends people: the video course and the code. */
	public record Links(@NotBlank String course, @NotBlank String repo) {
	}

	public record Room(@NotBlank String name, @Positive int seats) {

		public String seatsLabel() {
			return String.format(Locale.US, "%,d seats", seats);
		}

	}

}

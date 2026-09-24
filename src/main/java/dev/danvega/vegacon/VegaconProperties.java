package dev.danvega.vegacon;

import java.util.List;
import java.util.Locale;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("vegacon")
public record VegaconProperties(Cfp cfp, List<Room> rooms, String signedInAs) {

	public record Cfp(int maxSubmissionsPerSpeaker, int closingSoonDays) {
	}

	public record Room(String name, int seats) {

		public String seatsLabel() {
			return String.format(Locale.US, "%,d seats", seats);
		}

	}

}

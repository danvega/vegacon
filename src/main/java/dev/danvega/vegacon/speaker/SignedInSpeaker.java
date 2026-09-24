package dev.danvega.vegacon.speaker;

import dev.danvega.vegacon.VegaconProperties;

import org.springframework.stereotype.Component;

/**
 * Who is using the speaker pages. Until Spring Security arrives, this is the
 * speaker named by {@code vegacon.signed-in-as}.
 */
@Component
public class SignedInSpeaker {

	private final SpeakerRepository speakers;

	private final VegaconProperties properties;

	SignedInSpeaker(SpeakerRepository speakers, VegaconProperties properties) {
		this.speakers = speakers;
		this.properties = properties;
	}

	public Speaker get() {
		return speakers.findByGithubUsername(properties.signedInAs())
			.orElseThrow(() -> new IllegalStateException("No speaker with GitHub username " + properties.signedInAs()));
	}

}

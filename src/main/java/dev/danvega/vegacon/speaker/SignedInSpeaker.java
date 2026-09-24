package dev.danvega.vegacon.speaker;

import java.util.Map;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/**
 * The speaker who is logged in. Speakers log in with their GitHub username, which
 * links the login to their speaker profile.
 */
@Component
public class SignedInSpeaker {

	/** Demo logins that aren't a GitHub username. The organizer, dvega, is Dan (danvega). */
	private static final Map<String, String> GITHUB_USERNAMES = Map.of("dvega", "danvega");

	private final SpeakerRepository speakers;

	SignedInSpeaker(SpeakerRepository speakers) {
		this.speakers = speakers;
	}

	public Speaker get() {
		var authentication = SecurityContextHolder.getContext().getAuthentication();
		if (authentication == null) {
			throw new IllegalStateException("No one is logged in");
		}
		String username = authentication.getName();
		return speakers.findByGithubUsername(GITHUB_USERNAMES.getOrDefault(username, username))
			.orElseThrow(() -> new IllegalStateException("Login " + username + " has no speaker profile"));
	}

}

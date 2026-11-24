package dev.danvega.vegacon.github;

import org.springframework.stereotype.Component;

/**
 * Fetches one GitHub profile, and counts the call.
 */
@Component
class GitHubProfiles {

	private final GitHub gitHub;

	GitHubProfiles(GitHub gitHub) {
		this.gitHub = gitHub;
	}

	public GitHubUser fetch(String username, SyncStats stats) {
		return stats.call(() -> gitHub.user(username));
	}

}

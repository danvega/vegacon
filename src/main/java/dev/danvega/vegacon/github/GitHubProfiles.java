package dev.danvega.vegacon.github;

import java.time.Duration;

import org.springframework.core.retry.RetryException;
import org.springframework.core.retry.RetryPolicy;
import org.springframework.core.retry.RetryTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpServerErrorException;

/**
 * Fetches one GitHub profile. GitHub has bad moments, so a 5xx gets three more tries,
 * 100ms apart and doubling. A 404 won't fix itself, so it fails right away.
 */
@Component
class GitHubProfiles {

	private final RetryTemplate retryTemplate = new RetryTemplate(RetryPolicy.builder()
		.includes(HttpServerErrorException.class)
		.maxRetries(3)
		.delay(Duration.ofMillis(100))
		.multiplier(2)
		.build());

	private final GitHub gitHub;

	GitHubProfiles(GitHub gitHub) {
		this.gitHub = gitHub;
	}

	public GitHubUser fetch(String username, SyncStats stats) {
		try {
			return retryTemplate.execute(() -> stats.call(() -> gitHub.user(username)));
		}
		catch (RetryException ex) {
			// Checked: thrown when the retries run out
			throw new GitHubUnavailable(username, ex.getLastException());
		}
	}

}

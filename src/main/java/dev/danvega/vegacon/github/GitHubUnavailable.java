package dev.danvega.vegacon.github;

/** GitHub still failed after every retry. */
class GitHubUnavailable extends RuntimeException {

	GitHubUnavailable(String username, Throwable cause) {
		super("GitHub didn't answer for " + username + ", even after retrying", cause);
	}

}

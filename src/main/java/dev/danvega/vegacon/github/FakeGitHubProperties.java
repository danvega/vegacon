package dev.danvega.vegacon.github;

import java.time.Duration;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/**
 * Dials for the fake GitHub, so the course can show slow calls and failures on purpose.
 *
 * @param latency how long each request takes, like a real network call
 * @param failEvery fail every Nth request with a 503, or 0 to never fail
 */
@ConfigurationProperties("vegacon.fake-github")
public record FakeGitHubProperties(@DefaultValue("500ms") Duration latency, @DefaultValue("0") int failEvery) {

}

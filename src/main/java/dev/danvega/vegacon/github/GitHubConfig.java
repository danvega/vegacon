package dev.danvega.vegacon.github;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.service.registry.ImportHttpServices;

/**
 * One annotation registers the GitHub HTTP interface client. Boot configures it from
 * {@code spring.http.serviceclient.github}: no RestClient or proxy factory to wire by hand.
 */
@Configuration(proxyBeanMethods = false)
@ImportHttpServices(group = "github", types = GitHub.class)
class GitHubConfig {

}

package dev.danvega.vegacon.api;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ApiVersionConfigurer;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Two ways for a client to ask for a version:
 * <ol>
 * <li>In the path: {@code GET /api/v2/schedule}</li>
 * <li>In a header: {@code GET /api/schedule} with {@code API-Version: 2}</li>
 * </ol>
 * Resolvers run in the order you add them, and the first one to find a version wins.
 * The path goes first, so {@code /api/v2/...} wins over an {@code API-Version} header.
 * The default version for requests with neither is in application.yaml.
 */
@Configuration(proxyBeanMethods = false)
class ApiVersioningConfig implements WebMvcConfigurer {

	@Override
	public void configureApiVersioning(ApiVersionConfigurer configurer) {
		configurer
			// Only paths like /api/v1/... carry a version. Everything else falls through to the header.
			.usePathSegment(1, path -> path.value().matches("/api/v\\d+/.*"))
			.useRequestHeader("API-Version");
	}

}

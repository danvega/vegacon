package dev.danvega.vegacon.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Secure by default: every request needs a login, except what's opened up here.
 */
@Configuration(proxyBeanMethods = false)
class SecurityConfig {

	@Bean
	SecurityFilterChain securityFilterChain(HttpSecurity http) {
		http.authorizeHttpRequests(requests -> requests
			// The public site: anyone can read it
			.requestMatchers("/css/**", "/images/**", "/favicon.svg", "/error").permitAll()
			.requestMatchers(HttpMethod.GET, "/", "/schedule", "/speakers", "/speakers/*", "/talks/*").permitAll()
			// The schedule API, for the mobile app
			.requestMatchers(HttpMethod.GET, "/api/schedule").permitAll()
			// Everything else needs a login
			.anyRequest().authenticated())
			// Our own login page, in the VegaCon theme, instead of Spring's default one
			.formLogin(form -> form.loginPage("/login").permitAll())
			.logout(logout -> logout.logoutSuccessUrl("/"));
		return http.build();
	}

}

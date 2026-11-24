package dev.danvega.vegacon;

import java.time.Clock;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
@ConfigurationPropertiesScan
public class VegaconApplication {

	public static void main(String[] args) {
		SpringApplication.run(VegaconApplication.class, args);
	}

	/** The one place the app asks for "now". Tests swap in a fixed clock. */
	@Bean
	Clock clock() {
		return Clock.systemUTC();
	}

}

package dev.danvega.vegacon;

import java.time.Clock;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.context.annotation.Bean;
import org.springframework.data.jdbc.core.dialect.JdbcDialect;
import org.springframework.data.jdbc.core.dialect.JdbcPostgresDialect;

@SpringBootApplication
@ConfigurationPropertiesScan
public class VegaconApplication {

	public static void main(String[] args) {
		SpringApplication.run(VegaconApplication.class, args);
	}

	@Bean
	Clock clock() {
		return Clock.systemUTC();
	}

	@Bean
	JdbcDialect jdbcDialect() {
		// AOT needs the SQL dialect at build time, before a database connection exists.
		return JdbcPostgresDialect.INSTANCE;
	}

}

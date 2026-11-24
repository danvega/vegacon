package dev.danvega.vegacon;

import org.springframework.boot.SpringApplication;

public class TestVegaconApplication {

	public static void main(String[] args) {
		SpringApplication.from(VegaconApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}

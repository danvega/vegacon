package dev.danvega.vegacon.api;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
class ScheduleApiController {

	@GetMapping("/api/schedule")
	Schedule schedule() {
		return new Schedule("VegaCon 2027", List.of(
				new Session("Fundamentals of Software Engineering in the age of AI", "Nate Schutta and Dan Vega",
						"Main Hall", LocalDateTime.of(2027, 6, 9, 9, 0)),
				new Session("Keynote: Spring Boot 4 in production", "Maren Albrecht", "Main Hall",
						LocalDateTime.of(2027, 6, 9, 16, 15)),
				new Session("Closing keynote: the next ten years of Java at work", "Yuki Sato", "Main Hall",
						LocalDateTime.of(2027, 6, 10, 16, 15))));
	}

}

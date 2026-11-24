package dev.danvega.vegacon.conference;

import java.time.Instant;
import java.time.LocalDate;

import org.springframework.data.annotation.Id;

public record Conference(
		@Id Long id,
		String name,
		String city,
		String venue,
		String timeZone,
		LocalDate startsOn,
		LocalDate endsOn,
		Instant cfpOpensAt,
		Instant cfpClosesAt) {
}

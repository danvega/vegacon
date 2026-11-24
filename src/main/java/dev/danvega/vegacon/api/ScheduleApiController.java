package dev.danvega.vegacon.api;

import java.time.LocalDateTime;
import java.time.ZoneId;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import dev.danvega.vegacon.conference.Conference;
import dev.danvega.vegacon.conference.Conferences;
import dev.danvega.vegacon.schedule.Program;

@RestController
class ScheduleApiController {

	private final Conferences conferences;

	private final Program program;

	ScheduleApiController(Conferences conferences, Program program) {
		this.conferences = conferences;
		this.program = program;
	}

	@GetMapping("/api/schedule")
	Schedule schedule() {
		Conference conference = conferences.current();
		// Postgres stores an instant. Show it in the conference's own time zone.
		ZoneId zone = ZoneId.of(conference.timeZone());
		return new Schedule(conference.name(), program.talks(conference).stream()
			.map(t -> new Session(t.submission().title(), t.speaker().name(), t.session().room(),
					LocalDateTime.ofInstant(t.session().startsAt(), zone)))
			.toList());
	}

}

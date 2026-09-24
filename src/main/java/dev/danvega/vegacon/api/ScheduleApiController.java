package dev.danvega.vegacon.api;

import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;

import dev.danvega.vegacon.conference.Conference;
import dev.danvega.vegacon.conference.Conferences;
import dev.danvega.vegacon.schedule.Program;
import dev.danvega.vegacon.schedule.ScheduledTalk;
import dev.danvega.vegacon.submission.Format;
import dev.danvega.vegacon.submission.Track;
import org.jspecify.annotations.Nullable;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * The schedule as JSON, for the VegaCon mobile app.
 * <p>
 * Ask for a version with the {@code API-Version} header ({@code /api/schedule}) or in
 * the path ({@code /api/v2/schedule}). Without either, you get version 1, because the
 * first mobile app never sent a version.
 */
@RestController
@RequestMapping("/api")
class ScheduleApiController {

	private final Conferences conferences;

	private final Program program;

	ScheduleApiController(Conferences conferences, Program program) {
		this.conferences = conferences;
		this.program = program;
	}

	/** Version 1, what the first mobile app shipped with: one speaker per session. */
	@GetMapping(path = { "/schedule", "/{version}/schedule" }, version = "1")
	ScheduleV1 scheduleV1() {
		Conference conference = conferences.current();
		ZoneId zone = conference.zone();
		return new ScheduleV1(conference.name(), program.talks(conference).stream()
			.map(t -> new ScheduleV1.Session(t.submission().requireId(), t.submission().title(),
					t.submission().track(), t.submission().format(), t.session().room(),
					t.session().startsAt().atZone(zone).toOffsetDateTime(),
					t.session().endsAt().atZone(zone).toOffsetDateTime(), t.speaker().name()))
			.toList());
	}

	/** Version 2 lists every speaker on a session, so a talk can have co-speakers. */
	@GetMapping(path = { "/schedule", "/{version}/schedule" }, version = "2")
	ScheduleV2 scheduleV2() {
		Conference conference = conferences.current();
		ZoneId zone = conference.zone();
		return new ScheduleV2(conference.name(), program.talks(conference).stream()
			.map(t -> new ScheduleV2.Session(t.submission().requireId(), t.submission().title(),
					t.submission().track(), t.submission().format(), t.session().room(),
					t.session().startsAt().atZone(zone).toOffsetDateTime(),
					t.session().endsAt().atZone(zone).toOffsetDateTime(), speakers(t)))
			.toList());
	}

	private static List<ScheduleV2.Speaker> speakers(ScheduledTalk talk) {
		return talk.speakers().stream().map(s -> new ScheduleV2.Speaker(s.name(), s.githubUsername())).toList();
	}

	record ScheduleV1(String conference, List<Session> sessions) {

		record Session(Long id, String title, Track track, Format format, String room, OffsetDateTime startsAt,
				OffsetDateTime endsAt, String speaker) {
		}

	}

	record ScheduleV2(String conference, List<Session> sessions) {

		record Session(Long id, String title, Track track, Format format, String room, OffsetDateTime startsAt,
				OffsetDateTime endsAt, List<Speaker> speakers) {
		}

		record Speaker(String name, @Nullable String github) {
		}

	}

}

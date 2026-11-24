package dev.danvega.vegacon.seed;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import dev.danvega.vegacon.submission.Format;
import dev.danvega.vegacon.submission.Level;
import dev.danvega.vegacon.submission.Status;
import dev.danvega.vegacon.submission.Track;

/**
 * The shape of {@code data/vegacon-2027.json}. Jackson 3 maps the file straight onto these
 * records, including the dates, times, and enums.
 * <p>
 * Times are local to the conference, the way a person would write them: "09:00" on
 * "2027-06-09". The {@code Json} suffix keeps these apart from the entities with the same
 * names, like {@code Conference} and {@code Speaker}.
 */
record SampleData(ConferenceJson conference, List<SpeakerJson> speakers, List<TalkJson> talks,
		List<BreakJson> breaks) {

	record ConferenceJson(String name, String city, String venue, String timeZone, LocalDate startsOn,
			LocalDate endsOn, LocalDateTime cfpOpensAt, LocalDateTime cfpClosesAt) {
	}

	record SpeakerJson(String name, String email, String jobTitle, String company, String bio,
			String githubUsername, String avatarUrl) {
	}

	/** A submission. It has a session once it's on the schedule. */
	record TalkJson(String speaker, String title, String description, Level level, Format format, Track track,
			Status status, LocalDateTime submittedAt, SlotJson session) {
	}

	record BreakJson(String label, LocalDate day, LocalTime starts, LocalTime ends) {
	}

	record SlotJson(String room, LocalDate day, LocalTime starts, LocalTime ends) {
	}

}

package dev.danvega.vegacon.schedule;

import java.time.ZoneId;
import java.util.LinkedHashMap;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import dev.danvega.vegacon.conference.Conference;
import dev.danvega.vegacon.speaker.Speaker;
import dev.danvega.vegacon.submission.Submission;
import dev.danvega.vegacon.submission.Format;
import dev.danvega.vegacon.submission.Track;

import org.springframework.stereotype.Service;

/**
 * The speakers on the schedule, each with the track of their first talk.
 */
@Service
public class Lineup {

	private final Program program;

	Lineup(Program program) {
		this.program = program;
	}

	public List<SpeakerCard> speakers(Conference conference) {
		Map<Long, SpeakerCard> cards = new LinkedHashMap<>();
		program.talks(conference).stream()
			.sorted(Comparator.comparing((ScheduledTalk t) -> t.submission().format() != Format.KEYNOTE))
			.forEach(t -> t.speakers().forEach(s -> cards.putIfAbsent(s.requireId(), new SpeakerCard(s, t.submission().track()))));
		return List.copyOf(cards.values());
	}

	/**
	 * One speaker and their talks on the schedule. Empty when the speaker has no
	 * scheduled talks, because talks still in review aren't public.
	 */
	public Optional<SpeakerProfile> speaker(Conference conference, Long speakerId) {
		ZoneId zone = conference.zone();
		List<ScheduledTalk> talks = program.talks(conference).stream()
			.filter(t -> t.speakers().stream().anyMatch(s -> s.requireId().equals(speakerId)))
			.toList();
		if (talks.isEmpty()) {
			return Optional.empty();
		}
		List<Talk> scheduled = talks.stream().map(t -> {
			var session = t.session();
			return new Talk(t.submission(), Times.day(session.startsAt(), zone),
					Times.range(session.startsAt(), session.endsAt(), zone), session.room(),
					session.startsAt().atZone(zone).toLocalDate().toString());
		}).toList();
		return Optional.of(new SpeakerProfile(talks.getFirst().speakers().stream().filter(s -> s.requireId().equals(speakerId)).findFirst().orElseThrow(), conference.name(), scheduled));
	}

	public record SpeakerCard(Speaker speaker, Track track) {
	}

	public record SpeakerProfile(Speaker speaker, String conferenceName, List<Talk> talks) {

		public List<Track> tracks() {
			return talks.stream().map(t -> t.submission().track()).distinct().toList();
		}

	}

	/** A scheduled talk, with its time already formatted for the conference's time zone. */
	public record Talk(Submission submission, String day, String time, String room, String date) {
	}

}

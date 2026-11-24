package dev.danvega.vegacon.schedule;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import dev.danvega.vegacon.conference.Conference;
import dev.danvega.vegacon.speaker.Speaker;
import dev.danvega.vegacon.speaker.SpeakerRepository;
import dev.danvega.vegacon.submission.Submission;
import dev.danvega.vegacon.submission.SubmissionRepository;

/**
 * The talks that made it onto the schedule, in time order.
 */
@Service
public class Program {

	private final SessionRepository sessions;

	private final SubmissionRepository submissions;

	private final SpeakerRepository speakers;

	Program(SessionRepository sessions, SubmissionRepository submissions, SpeakerRepository speakers) {
		this.sessions = sessions;
		this.submissions = submissions;
		this.speakers = speakers;
	}

	public List<ScheduledTalk> talks(Conference conference) {
		// Three queries in all, one per table, no matter how many talks there are
		List<Session> scheduled = sessions.findByConferenceIdOrderByStartsAt(conference.id());
		Map<Long, Submission> talks = byId(submissions.findAllById(scheduled.stream().map(Session::submissionId).toList()),
				Submission::id);
		Map<Long, Speaker> people = byId(speakers.findAllById(talks.values().stream().map(Submission::speakerId).toList()),
				Speaker::id);

		return scheduled.stream().map(session -> {
			Submission talk = talks.get(session.submissionId());
			return new ScheduledTalk(session, talk, people.get(talk.speakerId()));
		}).toList();
	}

	private static <T> Map<Long, T> byId(List<T> items, Function<T, Long> id) {
		return items.stream().collect(Collectors.toMap(id, Function.identity()));
	}

}

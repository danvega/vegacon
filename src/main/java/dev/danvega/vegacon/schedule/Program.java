package dev.danvega.vegacon.schedule;

import java.util.List;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import dev.danvega.vegacon.conference.Conference;
import dev.danvega.vegacon.speaker.Speaker;
import dev.danvega.vegacon.speaker.SpeakerRepository;
import dev.danvega.vegacon.submission.Submission;
import dev.danvega.vegacon.submission.SubmissionRepository;

import org.springframework.stereotype.Service;

/**
 * The talks that made it onto the schedule, in time order.
 */
@Service
public class Program {

	private final SessionRepository sessions;

	private final SubmissionRepository submissions;

	private final SpeakerRepository speakers;

	private final CoSpeakerRepository coSpeakers;

	Program(SessionRepository sessions, SubmissionRepository submissions, SpeakerRepository speakers,
			CoSpeakerRepository coSpeakers) {
		this.sessions = sessions;
		this.submissions = submissions;
		this.speakers = speakers;
		this.coSpeakers = coSpeakers;
	}

	public List<ScheduledTalk> talks(Conference conference) {
		List<Session> scheduled = sessions.findByConferenceIdOrderByStartsAt(conference.requireId());
		Map<Long, Submission> byId = byId(submissions.findAllById(scheduled.stream().map(Session::submissionId).toList()), Submission::requireId);
		List<CoSpeaker> additional = byId.isEmpty() ? List.of() : coSpeakers.findBySubmissionIdInOrderById(byId.keySet());
		var speakerIds = new HashSet<>(byId.values().stream().map(Submission::speakerId).toList());
		additional.forEach(s -> speakerIds.add(s.speakerId()));
		Map<Long, Speaker> speakersById = byId(speakers.findAllById(speakerIds), Speaker::requireId);
		Map<Long, List<CoSpeaker>> additionalByTalk = additional.stream().collect(Collectors.groupingBy(CoSpeaker::submissionId));
		return scheduled.stream().map(session -> {
			// Foreign keys make these lookups safe, but the compiler can't see the database.
			Submission submission = byId.get(session.submissionId());
			if (submission == null) {
				throw new IllegalStateException("A session points at talk " + session.submissionId() + ", which doesn't exist");
			}
			Speaker speaker = speakersById.get(submission.speakerId());
			if (speaker == null) {
				throw new IllegalStateException("Talk " + submission.id() + " points at speaker " + submission.speakerId() + ", who doesn't exist");
			}
			List<Speaker> presenters = new ArrayList<>();
			presenters.add(speaker);
			for (CoSpeaker link : additionalByTalk.getOrDefault(submission.requireId(), List.of())) {
				Speaker coSpeaker = speakersById.get(link.speakerId());
				if (coSpeaker == null) {
					throw new IllegalStateException("Missing co-speaker " + link.speakerId());
				}
				if (!presenters.contains(coSpeaker)) {
					presenters.add(coSpeaker);
				}
			}
			return new ScheduledTalk(session, submission, presenters);
		}).toList();
	}

	private static <T> Map<Long, T> byId(List<T> items, Function<T, Long> id) {
		return items.stream().collect(Collectors.toMap(id, Function.identity()));
	}

}

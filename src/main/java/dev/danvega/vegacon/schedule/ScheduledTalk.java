package dev.danvega.vegacon.schedule;

import java.util.List;
import java.util.stream.Collectors;
import dev.danvega.vegacon.speaker.Speaker;
import dev.danvega.vegacon.submission.Submission;

/**
 * A session together with its talk and all its presenters, owner first.
 */
public record ScheduledTalk(Session session, Submission submission, List<Speaker> speakers) {

    public ScheduledTalk {
        speakers = List.copyOf(speakers);
        if (speakers.isEmpty()) {
            throw new IllegalArgumentException("A scheduled talk needs a speaker");
        }
    }

    public Speaker speaker() {
        return speakers.getFirst();
    }

    public String speakerNames() {
        return speakers.stream().map(Speaker::name).collect(Collectors.joining(" & "));
    }

}

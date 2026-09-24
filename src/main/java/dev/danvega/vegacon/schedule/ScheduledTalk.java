package dev.danvega.vegacon.schedule;

import dev.danvega.vegacon.speaker.Speaker;
import dev.danvega.vegacon.submission.Submission;

/**
 * A session together with the talk and the speaker it belongs to.
 */
public record ScheduledTalk(Session session, Submission submission, Speaker speaker) {

}

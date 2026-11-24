package dev.danvega.vegacon.schedule;

import dev.danvega.vegacon.speaker.Speaker;
import dev.danvega.vegacon.submission.Submission;

/**
 * A session together with its talk and its speaker.
 */
public record ScheduledTalk(Session session, Submission submission, Speaker speaker) {
}

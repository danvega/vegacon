package dev.danvega.vegacon.organizer;

import java.util.List;

import dev.danvega.vegacon.conference.CfpBadge;
import dev.danvega.vegacon.conference.Conference;
import dev.danvega.vegacon.speaker.Speaker;
import dev.danvega.vegacon.submission.Status;
import dev.danvega.vegacon.submission.Submission;

/**
 * What the organizer sees after logging in: how the call for papers is going, and the
 * talks that still need a decision.
 */
public record OrganizerDashboard(Conference conference, CfpBadge cfp, List<Count> counts, List<ToDecide> toDecide) {

	public record Count(Status status, String label, long count) {
	}

	/** A talk still in review, with who submitted it and when. */
	public record ToDecide(Submission submission, Speaker speaker, String submittedOn) {
	}

}

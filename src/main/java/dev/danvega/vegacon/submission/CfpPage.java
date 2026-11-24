package dev.danvega.vegacon.submission;

import java.util.List;

import dev.danvega.vegacon.conference.Cfp;
import dev.danvega.vegacon.conference.CfpBadge;
import dev.danvega.vegacon.conference.Conference;
import dev.danvega.vegacon.speaker.Speaker;
import org.jspecify.annotations.Nullable;

/**
 * Everything the "Submit a talk" page shows.
 */
public record CfpPage(
		Conference conference,
		CfpBadge badge,
		Speaker me,
		TalkForm form,
		List<Problem> problems,
		List<FormatOption> formats,
		long mySubmissions,
		int maxSubmissions,
		String closedAt,
		String replyBy) {

	public @Nullable Problem problem(String field) {
		return problems.stream().filter(p -> field.equals(p.field())).findFirst().orElse(null);
	}

	public boolean open() {
		return badge.cfp() == Cfp.OPEN;
	}

	public record FormatOption(Format format, String blurb) {
	}

}

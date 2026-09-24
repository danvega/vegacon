package dev.danvega.vegacon.submission;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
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

	private static final DateTimeFormatter ISO = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mmXXX");

	public @Nullable Problem problem(String field) {
		return problems.stream().filter(p -> field.equals(p.field())).findFirst().orElse(null);
	}

	public boolean open() {
		return badge.cfp() == Cfp.OPEN;
	}

	/** The status line for the code panel, or null when there's nothing to report. */
	public @Nullable String status() {
		if (!open()) {
			return "409 Conflict";
		}
		return problems.isEmpty() ? null : "400 Bad Request";
	}

	/** The JSON body for the code panel. Values are already JSON, so strings keep their quotes. */
	public List<JsonField> response() {
		List<JsonField> fields = new ArrayList<>();
		if (!open()) {
			boolean closed = badge.cfp() == Cfp.CLOSED;
			var at = (closed ? conference.cfpClosesAt() : conference.cfpOpensAt()).atZone(conference.zone());
			fields.add(new JsonField("error", closed ? "\"CFP_CLOSED\"" : "\"CFP_NOT_OPEN\""));
			fields.add(new JsonField(closed ? "closedAt" : "opensAt", "\"" + ISO.format(at) + "\""));
			return fields;
		}
		if (problems.isEmpty()) {
			return fields;
		}
		Problem first = problems.getFirst();
		if (first.field() != null) {
			fields.add(new JsonField("field", "\"" + first.field() + "\""));
		}
		fields.add(new JsonField("error", "\"" + first.code() + "\""));
		first.facts().forEach((name, value) -> fields.add(new JsonField(name, String.valueOf(value))));
		return fields;
	}

	public record FormatOption(Format format, String blurb) {
	}

	public record JsonField(String name, String value) {
	}

}

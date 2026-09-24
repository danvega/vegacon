package dev.danvega.vegacon.home;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

import dev.danvega.vegacon.conference.CfpBadge;
import dev.danvega.vegacon.conference.Conference;
import dev.danvega.vegacon.schedule.Lineup.SpeakerCard;
import dev.danvega.vegacon.submission.Track;

public record LandingPage(Conference conference, CfpBadge cfp, List<SpeakerCard> featured, int speakerCount,
		List<TrackSummary> tracks) {

	/** "June 8–10", or "June 30 – July 2" across months. */
	public String dates() {
		var from = conference.startsOn();
		var to = conference.endsOn();
		var monthDay = DateTimeFormatter.ofPattern("MMMM d", Locale.US);
		if (from.getMonth() == to.getMonth()) {
			return monthDay.format(from) + "–" + to.getDayOfMonth();
		}
		return monthDay.format(from) + " – " + monthDay.format(to);
	}

	public record TrackSummary(Track track, long sessions) {
	}

}

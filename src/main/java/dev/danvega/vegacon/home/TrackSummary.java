package dev.danvega.vegacon.home;

import dev.danvega.vegacon.submission.Track;

/** One track on the home page, with how many sessions it has on the schedule. */
public record TrackSummary(Track track, long sessions) {
}

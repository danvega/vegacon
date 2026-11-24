package dev.danvega.vegacon.home;

import java.util.Arrays;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import dev.danvega.vegacon.conference.Conference;
import dev.danvega.vegacon.conference.Conferences;
import dev.danvega.vegacon.schedule.Program;
import dev.danvega.vegacon.schedule.ScheduledTalk;
import dev.danvega.vegacon.submission.Track;

@Controller
class LandingController {

	private final Conferences conferences;

	private final Program program;

	LandingController(Conferences conferences, Program program) {
		this.conferences = conferences;
		this.program = program;
	}

	@GetMapping("/")
	String landing(Model model) {
		Conference conference = conferences.current();
		List<ScheduledTalk> talks = program.talks(conference);

		// One summary per track, with how many scheduled talks it has
		List<TrackSummary> tracks = Arrays.stream(Track.values())
			.map(track -> new TrackSummary(track, talks.stream().filter(t -> t.submission().track() == track).count()))
			.toList();

		model.addAttribute("conference", conference);
		model.addAttribute("tracks", tracks);
		return "pages/landing";
	}

}

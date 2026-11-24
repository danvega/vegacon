package dev.danvega.vegacon.schedule;

import java.time.LocalDate;

import dev.danvega.vegacon.conference.Conferences;
import dev.danvega.vegacon.submission.Format;
import dev.danvega.vegacon.submission.Track;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
class ScheduleController {

	private final Conferences conferences;

	private final Schedule schedule;

	ScheduleController(Conferences conferences, Schedule schedule) {
		this.conferences = conferences;
		this.schedule = schedule;
	}

	@GetMapping("/schedule")
	String schedule(@RequestParam(required = false) LocalDate day,
			@RequestParam(required = false) Track track,
			@RequestParam(required = false) Format format, Model model) {
		model.addAttribute("schedule", schedule.day(conferences.current(), day, track, format));
		return "pages/schedule";
	}

}

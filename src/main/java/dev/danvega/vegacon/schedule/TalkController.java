package dev.danvega.vegacon.schedule;

import dev.danvega.vegacon.conference.Conferences;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.server.ResponseStatusException;

@Controller
class TalkController {

	private final Conferences conferences;

	private final Talks talks;

	TalkController(Conferences conferences, Talks talks) {
		this.conferences = conferences;
		this.talks = talks;
	}

	@GetMapping("/talks/{id}")
	String talk(@PathVariable Long id, Model model) {
		model.addAttribute("talk", talks.talk(conferences.current(), id)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND)));
		return "pages/talk";
	}

}

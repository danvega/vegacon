package dev.danvega.vegacon.submission;

import dev.danvega.vegacon.conference.Conference;
import dev.danvega.vegacon.conference.Conferences;
import dev.danvega.vegacon.speaker.SignedInSpeaker;
import dev.danvega.vegacon.speaker.Speaker;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
class MySubmissionsController {

	private final Conferences conferences;

	private final SignedInSpeaker signedIn;

	private final SubmissionRepository submissions;

	MySubmissionsController(Conferences conferences, SignedInSpeaker signedIn, SubmissionRepository submissions) {
		this.conferences = conferences;
		this.signedIn = signedIn;
		this.submissions = submissions;
	}

	@GetMapping("/my/submissions")
	String mySubmissions(Model model) {
		Conference conference = conferences.current();
		Speaker me = signedIn.get();
		model.addAttribute("conference", conference);
		model.addAttribute("me", me);
		model.addAttribute("submissions", submissions.findByConferenceIdAndSpeakerIdOrderBySubmittedAtDesc(conference.requireId(), me.requireId()));
		return "pages/my-submissions";
	}

}

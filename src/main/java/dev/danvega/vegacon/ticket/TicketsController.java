package dev.danvega.vegacon.ticket;

import dev.danvega.vegacon.VegaconProperties;
import dev.danvega.vegacon.security.CurrentRequest;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * VegaCon is fictional, so "Get a ticket" leads here: an attendee (logged in with the
 * ATTENDEE role) learns there's no real event, and where to learn the Spring behind it.
 */
@Controller
class TicketsController {

	private final VegaconProperties properties;

	TicketsController(VegaconProperties properties) {
		this.properties = properties;
	}

	@GetMapping("/tickets")
	String tickets(Model model) {
		model.addAttribute("links", properties.links());
		model.addAttribute("username", CurrentRequest.username());
		return "pages/tickets";
	}

}

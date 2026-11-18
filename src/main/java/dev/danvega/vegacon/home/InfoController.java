package dev.danvega.vegacon.home;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
class InfoController {

	@GetMapping("/code-of-conduct")
	String codeOfConduct() {
		return "pages/code-of-conduct";
	}

	@GetMapping("/contact")
	String contact() {
		return "pages/contact";
	}

	@GetMapping("/features")
	String features() {
		return "pages/features";
	}

	@GetMapping("/sponsorship")
	String sponsorship() {
		return "pages/sponsorship";
	}

}

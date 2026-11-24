package dev.danvega.vegacon.api;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
class ScheduleApiController {

	@GetMapping("/api/schedule")
	Schedule schedule() {
		return new Schedule("VegaCon 2027", List.of());
	}

}

package dev.danvega.vegacon.ask;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * The chat widget on every page posts questions here.
 */
@RestController
class AskController {

	private final AskVegaCon assistant;

	AskController(AskVegaCon assistant) {
		this.assistant = assistant;
	}

	@PostMapping("/ask")
	ResponseEntity<AskVegaCon.Answer> ask(@Valid @RequestBody Question question) {
		AskVegaCon.Answer answer = assistant.ask(question.question());
		return ResponseEntity.status(answer.answered() ? HttpStatus.OK : HttpStatus.SERVICE_UNAVAILABLE).body(answer);
	}

	record Question(@NotBlank @Size(max = 500) String question) {
	}

}

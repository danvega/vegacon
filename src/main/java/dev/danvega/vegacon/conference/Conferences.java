package dev.danvega.vegacon.conference;

import org.springframework.stereotype.Service;

/**
 * VegaCon runs one edition at a time. The current one is the latest.
 */
@Service
public class Conferences {

	private final ConferenceRepository repository;

	Conferences(ConferenceRepository repository) {
		this.repository = repository;
	}

	public Conference current() {
		return repository.findFirstByOrderByStartsOnDesc()
			.orElseThrow(() -> new IllegalStateException("No conference yet. Load the sample data first."));
	}

}

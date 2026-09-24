package dev.danvega.vegacon.submission;

import java.time.Instant;
import java.util.Objects;

import org.jspecify.annotations.Nullable;

import org.springframework.data.annotation.Id;

public record Submission(
		@Id @Nullable Long id,
		Long conferenceId,
		Long speakerId,
		String title,
		String description,
		Level level,
		Format format,
		Track track,
		Status status,
		Instant submittedAt) {

	/** The id of a saved row. It's only null before the first save. */
	public Long requireId() {
		return Objects.requireNonNull(id, "Submission isn't saved yet, so it has no id");
	}

}

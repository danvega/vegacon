package dev.danvega.vegacon.submission;

import java.time.Instant;

import org.springframework.data.annotation.Id;

public record Submission(
		@Id Long id,
		Long conferenceId,
		Long speakerId,
		String title,
		String description,
		Level level,
		Format format,
		Track track,
		Status status,
		Instant submittedAt) {
}

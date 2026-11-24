package dev.danvega.vegacon.schedule;

import java.time.Instant;

import org.springframework.data.annotation.Id;

/**
 * An accepted talk with a room and a time slot.
 */
public record Session(@Id Long id, Long conferenceId, Long submissionId, String room, Instant startsAt,
		Instant endsAt) {
}

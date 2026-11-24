package dev.danvega.vegacon.schedule;

import java.time.Instant;

import org.springframework.data.annotation.Id;

/**
 * Coffee, lunch, and anything else that spans every room.
 */
public record ScheduleBreak(@Id Long id, Long conferenceId, String label, Instant startsAt, Instant endsAt) {
}

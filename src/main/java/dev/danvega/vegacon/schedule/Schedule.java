package dev.danvega.vegacon.schedule;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import dev.danvega.vegacon.VegaconProperties;
import dev.danvega.vegacon.VegaconProperties.Room;
import dev.danvega.vegacon.conference.Conference;
import dev.danvega.vegacon.schedule.ScheduleView.Card;
import dev.danvega.vegacon.schedule.ScheduleView.Day;
import dev.danvega.vegacon.schedule.ScheduleView.Pause;
import dev.danvega.vegacon.schedule.ScheduleView.Plenary;
import dev.danvega.vegacon.schedule.ScheduleView.Row;
import dev.danvega.vegacon.schedule.ScheduleView.Slot;
import dev.danvega.vegacon.submission.Format;
import dev.danvega.vegacon.submission.Track;

import org.jspecify.annotations.Nullable;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

/**
 * Lays out one day of talks as rows of time slots and room columns.
 */
@Service
class Schedule {

	private final Program program;

	private final ScheduleBreakRepository breaks;

	private final VegaconProperties properties;

	Schedule(Program program, ScheduleBreakRepository breaks, VegaconProperties properties) {
		this.program = program;
		this.breaks = breaks;
		this.properties = properties;
	}

	ScheduleView day(Conference conference, @Nullable LocalDate requested, @Nullable Track track,
			@Nullable Format format) {
		ZoneId zone = conference.zone();
		List<ScheduledTalk> talks = program.talks(conference);
		List<Day> days = days(conference, talks);
		LocalDate day = requested != null ? requested : defaultDay(days);
		if (days.stream().noneMatch(d -> d.date().equals(day))) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND,
					day + " isn't a day of " + conference.name());
		}

		List<ScheduledTalk> today = talks.stream().filter(t -> dayOf(t.session().startsAt(), zone).equals(day)).toList();
		List<Room> rooms = rooms(today);
		List<Format> formats = today.stream()
			.map(t -> t.submission().format())
			.filter(f -> f != Format.KEYNOTE)
			.distinct()
			.sorted()
			.toList();

		// Talks that start together share a row. Breaks get their own row.
		Map<Instant, List<ScheduledTalk>> byStart = new TreeMap<>();
		today.forEach(t -> byStart.computeIfAbsent(t.session().startsAt(), _ -> new ArrayList<>()).add(t));
		List<Map.Entry<Instant, Row>> rows = new ArrayList<>();
		byStart.forEach((start, group) -> {
			Row row = row(group, rooms, track, format, zone);
			if (row != null) {
				rows.add(Map.entry(start, row));
			}
		});
		breaks.findByConferenceIdOrderByStartsAt(conference.requireId()).stream()
			.filter(b -> dayOf(b.startsAt(), zone).equals(day))
			.forEach(b -> rows.add(Map.entry(b.startsAt(), new Pause(Times.time(b.startsAt(), zone), Times.time(b.endsAt(), zone), b.label()))));
		rows.sort(Map.Entry.comparingByKey());

		String zoneName = Times.ZONE.format(day.atStartOfDay(zone));
		return new ScheduleView(conference.requireId(), days, day, zoneName, track, format, formats, rooms,
				rows.stream().map(Map.Entry::getValue).toList(), today.size());
	}

	private @Nullable Row row(List<ScheduledTalk> group, List<Room> rooms, @Nullable Track track,
			@Nullable Format format, ZoneId zone) {
		ScheduledTalk first = group.getFirst();
		String starts = Times.time(first.session().startsAt(), zone);
		String ends = Times.time(first.session().endsAt(), zone);
		if (first.submission().format() == Format.KEYNOTE) {
			return matches(first, track, format) ? new Plenary(starts, ends, card(first)) : null;
		}
		List<@Nullable Card> cells = new ArrayList<>();
		for (Room room : rooms) {
			cells.add(group.stream()
				.filter(t -> t.session().room().equals(room.name()) && matches(t, track, format))
				.findFirst()
				.map(Schedule::card)
				.orElse(null));
		}
		return cells.stream().allMatch(c -> c == null) ? null : new Slot(starts, ends, cells);
	}

	private static boolean matches(ScheduledTalk talk, @Nullable Track track, @Nullable Format format) {
		return (track == null || talk.submission().track() == track)
				&& (format == null || talk.submission().format() == format);
	}

	private static Card card(ScheduledTalk talk) {
		var s = talk.submission();
		return new Card(s.requireId(), s.title(), talk.speaker().name(), s.track(), s.format(), s.level(), talk.session().room());
	}

	/** Configured rooms first, in order, then any room that only shows up in the data. */
	private List<Room> rooms(List<ScheduledTalk> today) {
		Map<String, Room> rooms = new LinkedHashMap<>();
		properties.rooms().forEach(r -> rooms.put(r.name(), r));
		today.forEach(t -> rooms.putIfAbsent(t.session().room(), new Room(t.session().room(), 0)));
		return List.copyOf(rooms.values());
	}

	private static List<Day> days(Conference conference, List<ScheduledTalk> talks) {
		ZoneId zone = conference.zone();
		List<Day> days = new ArrayList<>();
		int conferenceDay = 0;
		for (LocalDate date = conference.startsOn(); !date.isAfter(conference.endsOn()); date = date.plusDays(1)) {
			LocalDate d = date;
			List<Format> formats = talks.stream()
				.filter(t -> dayOf(t.session().startsAt(), zone).equals(d))
				.map(t -> t.submission().format())
				.toList();
			boolean workshops = !formats.isEmpty() && formats.stream().allMatch(f -> f == Format.WORKSHOP);
			String caption = workshops ? "Workshops" : "Conference day " + (++conferenceDay);
			days.add(new Day(date, Times.DAY.format(date), Times.SHORT_DAY.format(date), caption));
		}
		return days;
	}

	private static LocalDate defaultDay(List<Day> days) {
		return days.stream()
			.filter(d -> !d.caption().equals("Workshops"))
			.findFirst()
			.or(() -> days.stream().findFirst())
			.map(Day::date)
			.orElseThrow();
	}

	private static LocalDate dayOf(Instant instant, ZoneId zone) {
		return instant.atZone(zone).toLocalDate();
	}

}

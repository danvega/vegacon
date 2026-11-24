package dev.danvega.vegacon;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** {@code vegacon.today} moves the app's clock to that date and keeps the real time of day. */
class DemoClockTests {

	/** Long after VegaCon 2027's call for papers closed. */
	private final Clock real = Clock.fixed(Instant.parse("2028-03-05T14:30:00Z"), ZoneOffset.UTC);

	@Test
	void withoutTodayItIsTheRealClock() {
		assertThat(VegaconApplication.demoClock(real, null)).isSameAs(real);
	}

	@Test
	void todayMovesTheDateAndKeepsTheTimeOfDay() {
		Clock clock = VegaconApplication.demoClock(real, LocalDate.of(2026, 10, 1));

		assertThat(clock.instant()).isEqualTo(Instant.parse("2026-10-01T14:30:00Z"));
	}

}

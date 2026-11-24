package dev.danvega.vegacon.ask;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;

import org.junit.jupiter.api.Test;

import org.springframework.mock.web.MockHttpSession;

import static dev.danvega.vegacon.ask.AskQuota.Result.DAILY_LIMIT;
import static dev.danvega.vegacon.ask.AskQuota.Result.OK;
import static dev.danvega.vegacon.ask.AskQuota.Result.VISITOR_LIMIT;
import static org.assertj.core.api.Assertions.assertThat;

class AskQuotaTests {

	private final MovableClock clock = new MovableClock(Instant.parse("2026-10-01T10:00:00Z"));

	@Test
	void oneVisitorStopsAtTheHourlyLimitAndStartsAgainAnHourLater() {
		var quota = new AskQuota(new AskLimits(2, 100), clock);
		var visitor = new MockHttpSession();

		assertThat(quota.take(visitor)).isEqualTo(OK);
		assertThat(quota.take(visitor)).isEqualTo(OK);
		assertThat(quota.take(visitor)).isEqualTo(VISITOR_LIMIT);

		clock.move(Duration.ofMinutes(61));
		assertThat(quota.take(visitor)).isEqualTo(OK);
	}

	@Test
	void theDailyLimitCountsEveryoneTogether() {
		var quota = new AskQuota(new AskLimits(10, 2), clock);

		assertThat(quota.take(new MockHttpSession())).isEqualTo(OK);
		assertThat(quota.take(new MockHttpSession())).isEqualTo(OK);
		// A script that drops its cookies is a new visitor every time. The daily limit still stops it.
		assertThat(quota.take(new MockHttpSession())).isEqualTo(DAILY_LIMIT);

		clock.move(Duration.ofDays(1));
		assertThat(quota.take(new MockHttpSession())).isEqualTo(OK);
	}

	@Test
	void aVisitorOverTheirLimitDoesNotUseUpTheDailyCount() {
		var quota = new AskQuota(new AskLimits(1, 2), clock);
		var busy = new MockHttpSession();

		assertThat(quota.take(busy)).isEqualTo(OK);
		assertThat(quota.take(busy)).isEqualTo(VISITOR_LIMIT);
		assertThat(quota.take(busy)).isEqualTo(VISITOR_LIMIT);

		assertThat(quota.take(new MockHttpSession())).isEqualTo(OK);
	}

	/** A clock the test can move forward. */
	static final class MovableClock extends Clock {

		private Instant now;

		MovableClock(Instant now) {
			this.now = now;
		}

		void move(Duration duration) {
			now = now.plus(duration);
		}

		@Override
		public ZoneId getZone() {
			return ZoneOffset.UTC;
		}

		@Override
		public Clock withZone(ZoneId zone) {
			return this;
		}

		@Override
		public Instant instant() {
			return now;
		}

	}

}

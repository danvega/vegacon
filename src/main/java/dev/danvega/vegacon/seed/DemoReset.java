package dev.danvega.vegacon.seed;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Puts the sample data back on a schedule. On the public site everyone shares the demo
 * logins, so talks submitted, accepted, or rejected by visitors pile up. This wipes them.
 *
 * <p>Off unless {@code vegacon.demo.reset-cron} is set. The prod profile sets it. On your own
 * machine nothing gets wiped.
 */
@Component
class DemoReset {

	private static final Logger log = LoggerFactory.getLogger(DemoReset.class);

	private final JdbcClient jdbc;

	private final SampleDataLoader loader;

	DemoReset(JdbcClient jdbc, SampleDataLoader loader) {
		this.jdbc = jdbc;
		this.loader = loader;
	}

	// "-" is Spring's way to say "never", so the job is off until the property is set
	@Scheduled(cron = "${vegacon.demo.reset-cron:-}", zone = "America/New_York")
	@Transactional
	public void reset() throws Exception {
		// One statement, so the order doesn't matter. RESTART IDENTITY puts the ids back to 1,
		// so links like /talks/12 point at the same talk every day.
		jdbc.sql("truncate table co_speaker, session, schedule_break, submission, speaker, conference "
				+ "restart identity").update();
		loader.load();
		log.info("Demo data reset to the sample data");
	}

}

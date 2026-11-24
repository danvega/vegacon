package dev.danvega.vegacon.seed;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;

import dev.danvega.vegacon.TestcontainersConfiguration;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class DemoResetTests {

	@Autowired
	DemoReset reset;

	@Autowired
	JdbcClient jdbc;

	@Test
	void resetPutsBackTheSampleDataWithTheSameIds() throws Exception {
		long talks = count("submission");
		long firstTalk = jdbc.sql("select min(id) from submission").query(Long.class).single();

		// What a day of visitors does: a talk gets rejected, another one disappears
		jdbc.sql("update submission set status = 'REJECTED' where id = :id").param("id", firstTalk).update();
		jdbc.sql("delete from co_speaker").update();
		jdbc.sql("delete from session where submission_id = :id").param("id", firstTalk + 1).update();

		reset.reset();

		assertThat(count("submission")).isEqualTo(talks);
		assertThat(count("conference")).isEqualTo(1);
		assertThat(count("co_speaker")).isPositive();
		assertThat(jdbc.sql("select min(id) from submission").query(Long.class).single()).isEqualTo(1L);
		assertThat(jdbc.sql("select count(*) from submission where status = 'REJECTED' and id = 1")
			.query(Long.class)
			.single()).isZero();
	}

	private long count(String table) {
		return jdbc.sql("select count(*) from " + table).query(Long.class).single();
	}

}

package dev.danvega.vegacon.seed;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;

import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

class SqlSeedGeneratorTests {

	private static final Path RESOURCES = Path.of("src/main/resources");

	@Test
	void checkedInSqlMatchesTheGenerator() throws Exception {
		assertThat(SqlSeedGenerator.generate(sampleData()))
			.as("Regenerate with ./mvnw -Pgenerate-sql-seed test-compile")
			.isEqualTo(Files.readString(RESOURCES.resolve("db/seed/R__seed_vegacon_2027.sql")));
	}

	@Test
	void duplicateTitlesAreRejectedBecauseTheSqlJoinsOnTitles() throws Exception {
		SampleData data = sampleData();
		var talks = new ArrayList<>(data.talks());
		talks.add(talks.getFirst());
		var duplicate = new SampleData(data.conference(), data.speakers(), talks, data.breaks());

		assertThatIllegalArgumentException().isThrownBy(() -> SqlSeedGenerator.generate(duplicate))
			.withMessage("Talk titles must be unique: the SQL joins on them");
	}

	private static SampleData sampleData() throws Exception {
		return JsonMapper.builder().build().readValue(RESOURCES.resolve("data/vegacon-2027.json").toFile(), SampleData.class);
	}

}

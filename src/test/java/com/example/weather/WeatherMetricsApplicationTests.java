package com.example.weather;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;
import static org.assertj.core.api.Assertions.assertThat;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;

@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@SpringBootTest
class WeatherMetricsApplicationTests {

	@Autowired
	private JdbcClient jdbcClient;

	@Test
	void metricReadingIsEmptyAfterSuccessfulFlywayV1() {
		Long count = jdbcClient.sql("SELECT COUNT(*) FROM metric_reading").query(Long.class).single();
		assertThat(count).isZero();

		Boolean success = jdbcClient.sql("SELECT success FROM flyway_schema_history WHERE version = '1'")
				.query(Boolean.class)
				.single();
		assertThat(success).isTrue();
	}

}

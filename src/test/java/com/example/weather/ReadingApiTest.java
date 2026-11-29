package com.example.weather;

import java.time.Instant;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class ReadingApiTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private JdbcClient jdbcClient;

	@Test
	void firstBatchStoresTheSensorAndThePoints() throws Exception {
		mockMvc.perform(post("/api/v1/readings")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{
						  "sensorId": "temp-monitor-3000",
						  "metric": "TEMPERATURE",
						  "readings": [
						    { "recordedAt": "2026-11-29T12:00:00Z", "value": 21.5 },
						    { "recordedAt": "2026-11-29T12:05:00Z", "value": 21.7 }
						  ]
						}
						"""))
				.andExpect(status().isCreated());

		Long sensors = jdbcClient.sql("SELECT COUNT(*) FROM sensor_metric WHERE sensor_id = 'temp-monitor-3000'")
				.query(Long.class)
				.single();
		String metric = jdbcClient.sql("SELECT metric_type FROM sensor_metric WHERE sensor_id = 'temp-monitor-3000'")
				.query(String.class)
				.single();
		Long points = jdbcClient.sql("SELECT COUNT(*) FROM metric_reading WHERE sensor_id = 'temp-monitor-3000'")
				.query(Long.class)
				.single();
		Instant first = jdbcClient.sql("""
				SELECT recorded_at FROM metric_reading
				WHERE sensor_id = 'temp-monitor-3000' AND metric_value = 21.5
				""")
				.query(Instant.class)
				.single();
		assertThat(sensors).isOne();
		assertThat(metric).isEqualTo("TEMPERATURE");
		assertThat(points).isEqualTo(2);
		assertThat(first).isEqualTo(Instant.parse("2026-11-29T12:00:00Z"));

		mockMvc.perform(get("/api/v1/sensors"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].sensorId").value("temp-monitor-3000"))
				.andExpect(jsonPath("$[0].metric").value("TEMPERATURE"));
	}
}

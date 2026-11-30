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
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@Transactional
class ReadingApiTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private JdbcClient jdbcClient;

	@Test
	void mixedMetricBatchStoresSensorMetricsAndPoints() throws Exception {
		mockMvc.perform(post("/api/v1/readings")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{
						  "sensorId": "temp-monitor-3000",
						  "readings": [
						    { "recordedAt": "2026-11-29T12:00:00Z", "metric": "HUMIDITY", "value": 55.0 },
						    { "recordedAt": "2026-11-29T12:00:00Z", "metric": "TEMPERATURE", "value": 21.5 }
						  ]
						}
						"""))
				.andExpect(status().isCreated());

		Long sensorMetrics = jdbcClient.sql("SELECT COUNT(*) FROM sensor_metric WHERE sensor_id = 'temp-monitor-3000'")
				.query(Long.class)
				.single();
		Long points = jdbcClient.sql("SELECT COUNT(*) FROM metric_reading WHERE sensor_id = 'temp-monitor-3000'")
				.query(Long.class)
				.single();
		Instant recordedAt = jdbcClient.sql("""
				SELECT recorded_at FROM metric_reading
				WHERE sensor_id = 'temp-monitor-3000' AND metric_type = 'TEMPERATURE'
				""")
				.query(Instant.class)
				.single();
		assertThat(sensorMetrics).isEqualTo(2);
		assertThat(points).isEqualTo(2);
		assertThat(recordedAt).isEqualTo(Instant.parse("2026-11-29T12:00:00Z"));

		mockMvc.perform(get("/api/v1/sensors"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].sensorId").value("temp-monitor-3000"))
				.andExpect(jsonPath("$[0].metrics.length()").value(2))
				.andExpect(jsonPath("$[0].metrics[0]").value("TEMPERATURE"))
				.andExpect(jsonPath("$[0].metrics[1]").value("HUMIDITY"));
	}
}

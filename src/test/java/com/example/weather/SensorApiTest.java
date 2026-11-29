package com.example.weather;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@Transactional
class SensorApiTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private JdbcClient jdbcClient;

	@Test
	void sensorsAreEmptyBeforeAnyRow() throws Exception {
		mockMvc.perform(get("/api/v1/sensors"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(0));
	}

	@Test
	void sensorsAreOrderedBySensorId() throws Exception {
		jdbcClient.sql("""
				INSERT INTO sensor_metric (sensor_id, metric_type)
				VALUES ('thermometer-2000', 'TEMPERATURE'), ('humiditymeter-1', 'HUMIDITY')
						""")
				.update();

		mockMvc.perform(get("/api/v1/sensors"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(2))
				.andExpect(jsonPath("$[0].sensorId").value("humiditymeter-1"))
				.andExpect(jsonPath("$[0].metric").value("HUMIDITY"))
				.andExpect(jsonPath("$[0].createdAt").doesNotExist())
				.andExpect(jsonPath("$[1].sensorId").value("thermometer-2000"))
				.andExpect(jsonPath("$[1].metric").value("TEMPERATURE"));
	}

	@Test
	void unknownStoredMetricTypeFailsTheList() throws Exception {
		jdbcClient.sql("""
				INSERT INTO sensor_metric (sensor_id, metric_type)
				VALUES ('station-ok', 'TEMPERATURE'), ('station-x', 'NOT_A_METRIC')
				""")
				.update();

		mockMvc.perform(get("/api/v1/sensors"))
				.andExpect(status().isInternalServerError())
				.andExpect(jsonPath("$.detail").doesNotExist());
	}
}

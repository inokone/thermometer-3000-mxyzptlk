package com.example.weather;

import com.example.weather.controller.MetricController;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(MetricController.class)
class MetricApiTest {

	@Autowired
	private MockMvc mockMvc;

	@Test
	void metricsListsNamesAndAggregationsInEnumOrder() throws Exception {
		mockMvc.perform(get("/api/v1/metrics"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(4))
				.andExpect(jsonPath("$[0].metric").value("TEMPERATURE"))
				.andExpect(jsonPath("$[0].aggregations[0]").value("AVG"))
				.andExpect(jsonPath("$[0].aggregations.length()").value(3))
				.andExpect(jsonPath("$[0].bounds").doesNotExist())
				.andExpect(jsonPath("$[0].units").doesNotExist())
				.andExpect(jsonPath("$[1].metric").value("HUMIDITY"))
				.andExpect(jsonPath("$[1].aggregations.length()").value(3))
				.andExpect(jsonPath("$[1].bounds").doesNotExist())
				.andExpect(jsonPath("$[2].metric").value("WIND_SPEED"))
				.andExpect(jsonPath("$[3].metric").value("RAINFALL"))
				.andExpect(jsonPath("$[3].aggregations[3]").value("SUM"))
				.andExpect(jsonPath("$[3].aggregations.length()").value(4));
	}
}

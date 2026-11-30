package com.example.weather.controller;

import java.time.Instant;
import java.util.List;

import com.example.weather.model.MetricType;
import com.example.weather.model.Reading;
import com.example.weather.service.InvalidReadingException;
import com.example.weather.service.ReadingService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ReadingController.class)
class ReadingControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private ReadingService readingService;

	@Test
	void validMixedMetricBatchReturns201AndDelegatesNormalizedInput() throws Exception {
		mockMvc.perform(post("/api/v1/readings")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{
						  "sensorId": "  temp-monitor-3000  ",
						  "readings": [
						    { "recordedAt": "2026-11-29T13:00:00+01:00", "metric": "TEMPERATURE", "value": 21.5 },
						    { "recordedAt": "2026-11-29T12:00:00Z", "metric": "HUMIDITY", "value": 55.0 }
						  ]
						}
						"""))
				.andExpect(status().isCreated())
				.andExpect(content().string(""));

		verify(readingService).create(
				"temp-monitor-3000",
				List.of(
						new Reading(Instant.parse("2026-11-29T12:00:00Z"), MetricType.TEMPERATURE, 21.5),
						new Reading(Instant.parse("2026-11-29T12:00:00Z"), MetricType.HUMIDITY, 55.0)));
	}

	@Test
	void invalidRequestReturns400WithoutCallingService() throws Exception {
		mockMvc.perform(post("/api/v1/readings")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"sensorId":"temp-monitor-3000","readings":[]}
						"""))
				.andExpect(status().isBadRequest());

		verifyNoInteractions(readingService);
	}

	@Test
	void unknownMetricReturns400WithoutCallingService() throws Exception {
		mockMvc.perform(post("/api/v1/readings")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{
						  "sensorId": "temp-monitor-3000",
						  "readings": [
						    { "recordedAt": "2026-11-29T12:00:00Z", "metric": "NOT_A_METRIC", "value": 21.5 }
						  ]
						}
						"""))
				.andExpect(status().isBadRequest());

		verifyNoInteractions(readingService);
	}

	@Test
	void invalidReadingExceptionReturns400WithDetail() throws Exception {
		doThrow(new InvalidReadingException(
				"A batch contains more than one reading for the same metric and timestamp."))
				.when(readingService).create(anyString(), anyList());

		mockMvc.perform(post("/api/v1/readings")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{
						  "sensorId": "temp-monitor-3000",
						  "readings": [
						    { "recordedAt": "2026-11-29T12:00:00Z", "metric": "TEMPERATURE", "value": 21.5 }
						  ]
						}
						"""))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.detail").value(
						"A batch contains more than one reading for the same metric and timestamp."));
	}
}

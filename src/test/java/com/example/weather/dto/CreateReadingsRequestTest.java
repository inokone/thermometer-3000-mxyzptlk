package com.example.weather.dto;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.List;

import com.example.weather.model.MetricType;
import com.example.weather.model.Reading;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CreateReadingsRequestTest {

	@Test
	void normalizedSensorIdTrimsSurroundingWhitespace() {
		CreateReadingsRequest request = new CreateReadingsRequest(
				"  temp-monitor-3000\t ",
				MetricType.TEMPERATURE,
				List.of(new ReadingInput(OffsetDateTime.parse("2026-11-29T12:00:00Z"), 21.5)));

		assertThat(request.normalizedSensorId()).isEqualTo("temp-monitor-3000");
	}

	@Test
	void toReadingsConvertsOffsetsToUtcInstantsInOrder() {
		CreateReadingsRequest request = new CreateReadingsRequest(
				"temp-monitor-3000",
				MetricType.TEMPERATURE,
				List.of(
						new ReadingInput(OffsetDateTime.parse("2026-11-29T13:00:00+01:00"), 21.5),
						new ReadingInput(OffsetDateTime.parse("2026-11-29T12:05:00Z"), 21.7)));

		assertThat(request.toReadings()).containsExactly(
				new Reading(Instant.parse("2026-11-29T12:00:00Z"), 21.5),
				new Reading(Instant.parse("2026-11-29T12:05:00Z"), 21.7));
	}
}

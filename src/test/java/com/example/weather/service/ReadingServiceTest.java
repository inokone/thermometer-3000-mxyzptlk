package com.example.weather.service;

import java.time.Instant;
import java.util.List;

import com.example.weather.model.MetricType;
import com.example.weather.model.Reading;
import com.example.weather.repository.ReadingRepository;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ReadingServiceTest {

	private final ReadingService service = new ReadingService(new ReadingRepository(null));

	@Test
	void rejectsReadingOutsideMetricBoundsBeforeTouchingRepository() {
		List<Reading> readings = List.of(
				new Reading(Instant.parse("2026-11-29T12:00:00Z"), 100.1));

		assertThatThrownBy(() -> service.create("station-7", MetricType.HUMIDITY, readings))
				.isInstanceOf(InvalidReadingException.class)
				.hasMessage("A reading value is outside the catalog rules.");
	}

	@Test
	void rejectsDuplicateTimestampInBatchBeforeTouchingRepository() {
		Instant ts = Instant.parse("2026-11-29T12:00:00Z");
		List<Reading> readings = List.of(
				new Reading(ts, 21.5),
				new Reading(ts, 22.0));

		assertThatThrownBy(() -> service.create("station-7", MetricType.TEMPERATURE, readings))
				.isInstanceOf(InvalidReadingException.class)
				.hasMessage("A batch contains more than one reading for the same timestamp.");
	}
}

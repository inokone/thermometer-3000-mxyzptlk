package com.example.weather.service;

import java.time.Instant;
import java.util.List;

import com.example.weather.model.MetricType;
import com.example.weather.model.Reading;
import com.example.weather.repository.ReadingRepository;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class ReadingServiceTest {

	@Test
	void rejectsReadingOutsideMetricBoundsBeforeTouchingRepository() {
		ReadingService service = new ReadingService(new ReadingRepository(null));
		List<Reading> readings = List.of(
				new Reading(Instant.parse("2026-11-29T12:00:00Z"), MetricType.HUMIDITY, 100.1));

		assertThatThrownBy(() -> service.create("station-47", readings))
				.isInstanceOf(InvalidReadingException.class)
				.hasMessage("A reading value is outside the catalog rules.");
	}

	@Test
	void rejectsDuplicateMetricAndTimestampInBatchBeforeTouchingRepository() {
		ReadingService service = new ReadingService(new ReadingRepository(null));
		Instant ts = Instant.parse("2026-11-29T12:00:00Z");
		List<Reading> readings = List.of(
				new Reading(ts, MetricType.TEMPERATURE, 21.5),
				new Reading(ts, MetricType.TEMPERATURE, 22.0));

		assertThatThrownBy(() -> service.create("station-47", readings))
				.isInstanceOf(InvalidReadingException.class)
				.hasMessage("A batch contains more than one reading for the same metric and timestamp.");
	}

	@Test
	void allowsSameTimestampForDifferentMetricsAndSavesBatch() {
		ReadingRepository repository = mock(ReadingRepository.class);
		ReadingService service = new ReadingService(repository);
		Instant ts = Instant.parse("2026-11-29T12:00:00Z");
		List<Reading> readings = List.of(
				new Reading(ts, MetricType.TEMPERATURE, 21.5),
				new Reading(ts, MetricType.HUMIDITY, 55.0));

		service.create("station-47", readings);

		verify(repository).saveBatch("station-47", readings);
	}
}

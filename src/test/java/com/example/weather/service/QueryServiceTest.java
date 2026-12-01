package com.example.weather.service;

import java.time.Instant;
import java.util.List;
import java.util.stream.IntStream;

import com.example.weather.dto.MetricSelection;
import com.example.weather.dto.QueryRequest;
import com.example.weather.model.AggregationType;
import com.example.weather.model.MetricType;
import com.example.weather.repository.QueryRepository;
import com.example.weather.repository.SensorRepository;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

class QueryServiceTest {

	private static final Instant FROM = Instant.parse("2026-11-23T00:00:00Z");
	private static final Instant TO = Instant.parse("2026-11-30T00:00:00Z");

	@Test
	void rejectsEmptySensorId() {
		QueryRequest request = request(List.of("   "), temperatureAverage(), FROM, TO);

		assertThatThrownBy(() -> service().query(request))
				.isInstanceOf(InvalidQueryException.class)
				.hasMessage("Sensor id must not be blank.");
	}

	@Test
	void rejectsTooLongSensorId() {
		QueryRequest request = request(List.of("s".repeat(101)), temperatureAverage(), FROM, TO);

		assertThatThrownBy(() -> service().query(request))
				.isInstanceOf(InvalidQueryException.class)
				.hasMessage("Sensor id must be at most 100 characters.");
	}

	@Test
	void rejectsTooManySensors() {
		List<String> sensorIds = IntStream.range(0, 101).mapToObj(i -> "meter-" + i).toList();
		QueryRequest request = request(sensorIds, temperatureAverage(), FROM, TO);

		assertThatThrownBy(() -> service().query(request))
				.isInstanceOf(InvalidQueryException.class)
				.hasMessage("A query can include at most 100 sensors.");
	}

	@Test
	void rejectsInvalidStatistic() {
		QueryRequest request = request(
				List.of("thermometer-3000"),
				List.of(new MetricSelection(MetricType.TEMPERATURE, AggregationType.SUM)),
				FROM,
				TO);

		assertThatThrownBy(() -> service().query(request))
				.isInstanceOf(InvalidQueryException.class)
				.hasMessage("TEMPERATURE does not allow SUM.");
	}

	@Test
	void rejectsMissingFrom() {
		QueryRequest request = request(List.of("thermometer-3000"), temperatureAverage(), FROM, null);

		assertThatThrownBy(() -> service().query(request))
				.isInstanceOf(InvalidQueryException.class)
				.hasMessage("from and to must be provided together.");
	}

	@Test
	void rejectsTooShortRange() {
		QueryRequest request = request(
				List.of("thermometer-3000"),
				temperatureAverage(),
				Instant.parse("2026-11-29T00:00:00Z"),
				Instant.parse("2026-11-29T23:00:00Z"));

		assertThatThrownBy(() -> service().query(request))
				.isInstanceOf(InvalidQueryException.class)
				.hasMessage("Date range must be at least 24 hours.");
	}

	@Test
	void rejectsTooLongRange() {
		QueryRequest request = request(
				List.of("thermometer-3000"),
				temperatureAverage(),
				Instant.parse("2026-10-29T00:00:00Z"),
				Instant.parse("2026-11-30T00:00:00Z"));

		assertThatThrownBy(() -> service().query(request))
				.isInstanceOf(InvalidQueryException.class)
				.hasMessage("Date range must be at most 31 days.");
	}

	private static QueryService service() {
		return new QueryService(new QueryRepository(null), new SensorRepository(null));
	}

	private static QueryRequest request(List<String> sensors, List<MetricSelection> metrics, Instant from, Instant to) {
		return new QueryRequest(sensors, metrics, from, to);
	}

	private static List<MetricSelection> temperatureAverage() {
		return List.of(new MetricSelection(MetricType.TEMPERATURE, AggregationType.AVG));
	}
}

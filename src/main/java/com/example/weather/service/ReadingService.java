package com.example.weather.service;

import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.example.weather.model.MetricType;
import com.example.weather.model.Reading;
import com.example.weather.repository.ReadingRepository;

import org.springframework.stereotype.Service;

@Service
public class ReadingService {

	private final ReadingRepository readings;

	public ReadingService(ReadingRepository readings) {
		this.readings = readings;
	}

	public void create(String sensorId, List<Reading> readings) {
		validate(readings);
		this.readings.saveBatch(sensorId, readings);
	}

	private static void validate(List<Reading> readings) {
		Set<MetricTimestamp> seen = new HashSet<>();
		for (Reading reading : readings) {
			if (reading.metric().rejectsValue(reading.value())) {
				throw new InvalidReadingException("A reading value is outside the catalog rules.");
			}
			if (!seen.add(new MetricTimestamp(reading.recordedAt(), reading.metric()))) {
				throw new InvalidReadingException(
						"A batch contains more than one reading for the same metric and timestamp.");
			}
		}
	}

	private record MetricTimestamp(Instant recordedAt, MetricType metric) {
	}
}

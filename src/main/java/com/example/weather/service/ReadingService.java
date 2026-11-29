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

	public void create(String sensorId, MetricType metric, List<Reading> readings) {
		validate(metric, readings);
		this.readings.saveSensorMetric(sensorId, metric);
		this.readings.saveReadings(sensorId, readings);
	}

	private static void validate(MetricType metric, List<Reading> readings) {
		Set<Instant> seen = new HashSet<>();
		for (Reading reading : readings) {
			if (metric.rejectsValue(reading.value())) {
				throw new InvalidReadingException("A reading value is outside the catalog rules.");
			}
			if (!seen.add(reading.recordedAt())) {
				throw new InvalidReadingException(
						"A batch contains more than one reading for the same timestamp.");
			}
		}
	}
}

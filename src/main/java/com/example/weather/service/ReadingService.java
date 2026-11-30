package com.example.weather.service;

import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.example.weather.model.Bounds;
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
				throw valueError(reading);
			}
			if (!seen.add(new MetricTimestamp(reading.recordedAt(), reading.metric()))) {
				throw new InvalidReadingException(
						"Duplicate %s reading at %s in batch.".formatted(reading.metric(), reading.recordedAt()));
			}
		}
	}

	private static InvalidReadingException valueError(Reading reading) {
		if (!Double.isFinite(reading.value())) {
			return new InvalidReadingException(
					"%s value at %s must be a finite number.".formatted(reading.metric(), reading.recordedAt()));
		}
		Bounds bounds = reading.metric().bounds();
		return new InvalidReadingException(
				"%s value %s at %s must be between %s and %s.".formatted(
						reading.metric(), reading.value(), reading.recordedAt(), bounds.min(), bounds.max()));
	}

	private record MetricTimestamp(Instant recordedAt, MetricType metric) {
	}
}

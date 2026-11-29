package com.example.weather.service;

import java.util.List;

import com.example.weather.model.MetricType;
import com.example.weather.model.StoredReading;
import com.example.weather.repository.ReadingRepository;

import org.springframework.stereotype.Service;

@Service
public class ReadingService {

	private final ReadingRepository readings;

	public ReadingService(ReadingRepository readings) {
		this.readings = readings;
	}

	public void create(String sensorId, MetricType metric, List<StoredReading> readings) {
		this.readings.saveSensorMetric(sensorId, metric);
		this.readings.saveReadings(sensorId, readings);
	}
}

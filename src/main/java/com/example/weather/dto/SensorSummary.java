package com.example.weather.dto;

import java.util.List;

import com.example.weather.model.MetricType;
import com.example.weather.model.Sensor;

public record SensorSummary(String sensorId, List<MetricType> metrics) {

	public static SensorSummary from(Sensor sensor) {
		return new SensorSummary(sensor.id(), sensor.metrics());
	}
}

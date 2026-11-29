package com.example.weather.dto;

import com.example.weather.model.MetricType;
import com.example.weather.model.Sensor;

public record SensorSummary(String sensorId, MetricType metric) {

	public static SensorSummary from(Sensor sensor) {
		return new SensorSummary(sensor.id(), sensor.metric());
	}
}

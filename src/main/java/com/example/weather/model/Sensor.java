package com.example.weather.model;

import java.util.List;

public record Sensor(String id, List<MetricType> metrics) {

	public Sensor {
		metrics = List.copyOf(metrics);
	}
}

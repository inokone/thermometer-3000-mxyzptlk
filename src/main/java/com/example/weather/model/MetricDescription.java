package com.example.weather.model;

import java.util.List;

public record MetricDescription(MetricType metric, List<AggregationType> aggregations) {

	public static MetricDescription from(MetricType type) {
		return new MetricDescription(type, type.aggregations());
	}
}

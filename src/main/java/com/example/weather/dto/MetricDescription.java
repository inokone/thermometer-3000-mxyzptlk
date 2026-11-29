package com.example.weather.dto;

import java.util.List;

import com.example.weather.model.AggregationType;
import com.example.weather.model.MetricType;

public record MetricDescription(MetricType metric, List<AggregationType> aggregations) {

	public static MetricDescription from(MetricType type) {
		return new MetricDescription(type, type.aggregations());
	}
}

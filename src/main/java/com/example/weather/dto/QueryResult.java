package com.example.weather.dto;

import com.example.weather.model.AggregationType;
import com.example.weather.model.MetricType;

public record QueryResult(String sensorId, MetricType metric, AggregationType statistic, double value) {
}

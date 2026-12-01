package com.example.weather.dto;

import com.example.weather.model.AggregationType;
import com.example.weather.model.MetricType;

import jakarta.validation.constraints.NotNull;

public record MetricSelection(@NotNull MetricType metric, @NotNull AggregationType statistic) {
}

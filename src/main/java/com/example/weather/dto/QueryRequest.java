package com.example.weather.dto;

import java.time.Instant;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public record QueryRequest(
		List<@NotNull String> sensors,
		@NotEmpty List<@NotNull @Valid MetricSelection> metrics,
		Instant from,
		Instant to) {

	public List<String> normalizedSensorIds() {
		if (sensors == null) {
			return List.of();
		}
		return sensors.stream().map(String::trim).distinct().toList();
	}
}

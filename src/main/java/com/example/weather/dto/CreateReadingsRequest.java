package com.example.weather.dto;

import java.util.List;

import com.example.weather.model.MetricType;
import com.example.weather.model.Reading;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateReadingsRequest(
		@NotBlank @Size(max = CreateReadingsRequest.MAX_SENSOR_ID_LENGTH) String sensorId,
		@NotNull MetricType metric,
		@NotEmpty @Size(max = CreateReadingsRequest.MAX_BATCH) List<@NotNull @Valid ReadingInput> readings) {

	public static final int MAX_BATCH = 1000;
	public static final int MAX_SENSOR_ID_LENGTH = 100;

	public String normalizedSensorId() {
		return sensorId.trim();
	}

	public List<Reading> toReadings() {
		return readings.stream().map(ReadingInput::toReading).toList();
	}
}

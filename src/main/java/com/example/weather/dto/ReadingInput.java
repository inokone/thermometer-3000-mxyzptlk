package com.example.weather.dto;

import java.time.OffsetDateTime;

import com.example.weather.model.Reading;

import jakarta.validation.constraints.NotNull;

public record ReadingInput(
		@NotNull OffsetDateTime recordedAt,
		@NotNull Double value) {

	public Reading toReading() {
		return new Reading(recordedAt.toInstant(), value);
	}
}

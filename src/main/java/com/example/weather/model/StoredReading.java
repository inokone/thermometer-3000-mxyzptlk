package com.example.weather.model;

import java.time.Instant;

public record StoredReading(Instant recordedAt, double value) {
}

package com.example.weather.model;

import java.time.Instant;

public record Reading(Instant recordedAt, MetricType metric, double value) {
}

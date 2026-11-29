package com.example.weather.model;

import com.google.errorprone.annotations.Immutable;

@Immutable
public record Bounds(double min, double max) {
}

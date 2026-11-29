package com.example.weather.model;

import java.util.List;

public enum MetricType {
	TEMPERATURE(
			List.of(AggregationType.AVG, AggregationType.MIN, AggregationType.MAX),
			null),
	HUMIDITY(
			List.of(AggregationType.AVG, AggregationType.MIN, AggregationType.MAX),
			new Bounds(0, 100)),
	WIND_SPEED(
			List.of(AggregationType.AVG, AggregationType.MIN, AggregationType.MAX),
			null),
	RAINFALL(
			List.of(AggregationType.AVG, AggregationType.MIN, AggregationType.MAX, AggregationType.SUM),
			null);

	
	@SuppressWarnings("ImmutableEnumChecker") // Unmodifiable copy of enum constants.
	private final List<AggregationType> aggregations;
	private final Bounds bounds;

	MetricType(List<AggregationType> aggregations, Bounds bounds) {
		this.aggregations = List.copyOf(aggregations);
		this.bounds = bounds;
	}

	public List<AggregationType> aggregations() {
		return aggregations;
	}

	public Bounds bounds() {
		return bounds;
	}

	public boolean allows(AggregationType aggregation) {
		return aggregations.contains(aggregation);
	}

	public boolean rejectsValue(double value) {
		if (!Double.isFinite(value)) {
			return true;
		}
		if (bounds == null) {
			return false;
		}
		return value < bounds.min() || value > bounds.max();
	}
}
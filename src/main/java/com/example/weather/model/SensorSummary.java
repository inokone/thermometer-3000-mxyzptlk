package com.example.weather.model;

public final class SensorSummary {

	private final String sensorId;
	private final MetricType metric;

	public SensorSummary(String sensorId, MetricType metric) {
		this.sensorId = sensorId;
		this.metric = metric;
	}

	public String getSensorId() {
		return sensorId;
	}

	public MetricType getMetric() {
		return metric;
	}
}

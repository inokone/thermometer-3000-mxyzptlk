package com.example.weather.repository;

public class UnknownStoredMetricException extends RuntimeException {

	public UnknownStoredMetricException(Throwable cause) {
		super("Stored metric type is not in the catalog", cause);
	}
}

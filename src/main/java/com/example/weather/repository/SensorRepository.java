package com.example.weather.repository;

import java.util.List;

import com.example.weather.model.MetricType;
import com.example.weather.model.SensorSummary;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class SensorRepository {

	private static final String SELECT_SENSORS = "SELECT sensor_id, metric_type FROM sensor_metric ORDER BY sensor_id";

	private final JdbcClient db;

	public SensorRepository(JdbcClient jdbcClient) {
		this.db = jdbcClient;
	}

	public List<SensorSummary> list() {
		return db.sql(SELECT_SENSORS).query((rs, row) -> new SensorSummary(
				rs.getString("sensor_id"),
				parseMetric(rs.getString("metric_type")))).list();
	}

	private static MetricType parseMetric(String metric) {
		try {
			return MetricType.valueOf(metric);
		} catch (IllegalArgumentException ex) {
			throw new UnknownStoredMetricException(ex);
		}
	}
}

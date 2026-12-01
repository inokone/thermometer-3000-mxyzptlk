package com.example.weather.repository;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Set;

import com.example.weather.model.MetricType;
import com.example.weather.model.Sensor;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class SensorRepository {

	private static final String LIST_SENSORS_BY_IDS = """
			SELECT DISTINCT sensor_id
			FROM sensor_metric
			WHERE sensor_id IN (:sensorIds)
			""";

	private static final String LIST_SENSORS_WITH_METRICS = """
			SELECT sensor_id, ARRAY_AGG(metric_type) AS metric_types
			FROM sensor_metric
			GROUP BY sensor_id
			ORDER BY sensor_id
			""";

	private final JdbcClient db;

	public SensorRepository(JdbcClient jdbcClient) {
		this.db = jdbcClient;
	}

	public Set<String> filterKnown(Collection<String> sensorIds) {
		return Set.copyOf(db.sql(LIST_SENSORS_BY_IDS)
				.param("sensorIds", sensorIds)
				.query(String.class)
				.list());
	}

	public List<Sensor> list() {
		return db.sql(LIST_SENSORS_WITH_METRICS).query((rs, row) -> new Sensor(
				rs.getString("sensor_id"),
				parseMetrics((String[]) rs.getArray("metric_types").getArray()))).list();
	}

	private static List<MetricType> parseMetrics(String[] metrics) {
		return Arrays.stream(metrics).map(SensorRepository::parseMetric).sorted().toList();
	}

	private static MetricType parseMetric(String metric) {
		try {
			return MetricType.valueOf(metric);
		} catch (IllegalArgumentException ex) {
			throw new UnknownStoredMetricException(ex);
		}
	}
}

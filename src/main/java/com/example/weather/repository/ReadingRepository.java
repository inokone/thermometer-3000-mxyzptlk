package com.example.weather.repository;

import java.time.ZoneOffset;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import com.example.weather.model.MetricType;
import com.example.weather.model.Reading;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public class ReadingRepository {

	private static final String SAVE_SENSOR_METRIC_SQL = """
			INSERT INTO sensor_metric (sensor_id, metric_type)
			VALUES (:sensorId, :metricType)
			ON CONFLICT (sensor_id, metric_type) DO NOTHING
			""";

	private static final String SAVE_READINGS_SQL = """
			INSERT INTO metric_reading (sensor_id, metric_type, metric_value, recorded_at)
			VALUES (:sensorId, :metricType, :metricValue, :recordedAt)
			ON CONFLICT (sensor_id, metric_type, recorded_at) DO UPDATE
			SET metric_value = EXCLUDED.metric_value
			""";

	private final JdbcClient db;

	public ReadingRepository(JdbcClient jdbcClient) {
		this.db = jdbcClient;
	}

	@Transactional
	public void saveBatch(String sensorId, List<Reading> readings) {
		Set<MetricType> metrics = EnumSet.noneOf(MetricType.class);
		for (Reading reading : readings) {
			metrics.add(reading.metric());
		}
		for (MetricType metric : metrics) {
			db.sql(SAVE_SENSOR_METRIC_SQL)
					.param("sensorId", sensorId)
					.param("metricType", metric.name())
					.update();
		}
		for (Reading reading : readings) {
			db.sql(SAVE_READINGS_SQL)
					.param("sensorId", sensorId)
					.param("metricType", reading.metric().name())
					.param("metricValue", reading.value())
					.param("recordedAt", reading.recordedAt().atOffset(ZoneOffset.UTC))
					.update();
		}
	}
}

package com.example.weather.repository;

import java.time.ZoneOffset;
import java.util.List;

import com.example.weather.model.MetricType;
import com.example.weather.model.StoredReading;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public class ReadingRepository {

	private static final String SAVE_SENSOR_METRIC_SQL = """
			INSERT INTO sensor_metric (sensor_id, metric_type)
			VALUES (:sensorId, :metricType)
			ON CONFLICT (sensor_id) DO NOTHING
			""";

	private static final String GET_SENSOR_METRIC_SQL = """
			SELECT metric_type FROM sensor_metric WHERE sensor_id = :sensorId
			""";

	private static final String SAVE_READINGS_SQL = """
			INSERT INTO metric_reading (sensor_id, metric_value, recorded_at)
			VALUES (:sensorId, :metricValue, :recordedAt)
			ON CONFLICT (sensor_id, recorded_at) DO UPDATE
			SET metric_value = EXCLUDED.metric_value
			""";

	private final JdbcClient db;

	public ReadingRepository(JdbcClient jdbcClient) {
		this.db = jdbcClient;
	}

	@Transactional
	public void saveSensorMetric(String sensorId, MetricType metric) {
		int inserted = db.sql(SAVE_SENSOR_METRIC_SQL)
				.param("sensorId", sensorId)
				.param("metricType", metric.name())
				.update();
		if (inserted == 0) {
			String stored = db.sql(GET_SENSOR_METRIC_SQL)
					.param("sensorId", sensorId)
					.query(String.class)
					.single();
			if (!metric.name().equals(stored)) {
				throw new SensorMetricConflictException();
			}
		}
	}

	@Transactional
	public void saveReadings(String sensorId, List<StoredReading> readings) {
		for (StoredReading reading : readings) {
			db.sql(SAVE_READINGS_SQL)
					.param("sensorId", sensorId)
					.param("metricValue", reading.value())
					.param("recordedAt", reading.recordedAt().atOffset(ZoneOffset.UTC))
					.update();
		}
	}
}

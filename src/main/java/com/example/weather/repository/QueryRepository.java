package com.example.weather.repository;

import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import com.example.weather.model.AggregationType;
import com.example.weather.model.MetricType;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class QueryRepository {

	private static final String AGGREGATE_METRIC_READINGS = """
			SELECT sensor_id, %s(metric_value) AS value
			FROM metric_reading
			WHERE metric_type = :metric
			  AND recorded_at >= :from
			  AND recorded_at < :to
			%s
			GROUP BY sensor_id
			ORDER BY sensor_id
			""";

	private final JdbcClient db;

	public QueryRepository(JdbcClient jdbcClient) {
		this.db = jdbcClient;
	}

	public List<SensorAggregate> aggregate(
			MetricType metric,
			AggregationType statistic,
			Instant from,
			Instant to,
			List<String> sensorIds) {
		var statement = db.sql(sql(statistic, sensorIds != null))
				.param("metric", metric.name())
				.param("from", from.atOffset(ZoneOffset.UTC))
				.param("to", to.atOffset(ZoneOffset.UTC));
		if (sensorIds != null) {
			statement = statement.param("sensorIds", sensorIds);
		}
		return statement.query((rs, row) -> new SensorAggregate(rs.getString("sensor_id"), rs.getDouble("value")))
				.list();
	}

	private static String sql(AggregationType statistic, boolean restrictSensors) {
		String function = switch (statistic) {
			case AVG -> "AVG";
			case MIN -> "MIN";
			case MAX -> "MAX";
			case SUM -> "SUM";
		};
		String sensorClause = restrictSensors ? "  AND sensor_id IN (:sensorIds)" : "";
		return AGGREGATE_METRIC_READINGS.formatted(function, sensorClause);
	}
}

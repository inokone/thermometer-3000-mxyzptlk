package com.example.weather.service;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import com.example.weather.dto.MetricSelection;
import com.example.weather.dto.QueryRequest;
import com.example.weather.dto.QueryResult;
import com.example.weather.model.MetricType;
import com.example.weather.repository.QueryRepository;
import com.example.weather.repository.SensorAggregate;
import com.example.weather.repository.SensorRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class QueryService {

	private static record Range(Instant from, Instant to) {
	}

	private static final int MAX_SENSORS = 100;
	private static final Duration MIN_RANGE = Duration.ofHours(24);
	private static final Duration MAX_RANGE = Duration.ofDays(31);

	private final QueryRepository queries;
	private final SensorRepository sensors;

	public QueryService(QueryRepository queries, SensorRepository sensors) {
		this.queries = queries;
		this.sensors = sensors;
	}

	@Transactional(readOnly = true)
	public List<QueryResult> query(QueryRequest request) {
		List<String> sensorIds = validateSensors(request.normalizedSensorIds());
		List<MetricSelection> metrics = validateMetrics(request.metrics());
		Range range = validateRage(request.from(), request.to());
		return queryMetrics(sensorIds, metrics, range);
	}

	private List<String> validateSensors(List<String> sensorIds) {
		for (String sensorId : sensorIds) {
			if (sensorId.isEmpty()) {
				throw new InvalidQueryException("Sensor id must not be blank.");
			}
			if (sensorId.length() > 100) {
				throw new InvalidQueryException("Sensor id must be at most 100 characters.");
			}
		}
		if (sensorIds.size() > MAX_SENSORS) {
			throw new InvalidQueryException("A query can include at most 100 sensors.");
		}
		if (!sensorIds.isEmpty()) {
			validateKnownSensors(sensorIds);
		}
		return sensorIds.isEmpty() ? null : sensorIds;
	}

	private void validateKnownSensors(List<String> sensorIds) {
		Set<String> existing = sensors.filterKnown(sensorIds);
		List<String> missing = sensorIds.stream()
				.filter(id -> !existing.contains(id))
				.sorted()
				.toList();
		if (!missing.isEmpty()) {
			throw new InvalidQueryException("Unknown sensors: " + String.join(", ", missing) + ".");
		}
	}

	private static List<MetricSelection> validateMetrics(List<MetricSelection> metrics) {
		var seen = EnumSet.noneOf(MetricType.class);
		for (MetricSelection selection : metrics) {
			if (!seen.add(selection.metric())) {
				throw new InvalidQueryException("Duplicate metric %s.".formatted(selection.metric()));
			}
			if (!selection.metric().allows(selection.statistic())) {
				throw new InvalidQueryException(
						"%s does not allow %s.".formatted(selection.metric(), selection.statistic()));
			}
		}
		return metrics;
	}

	private Range validateRage(Instant from, Instant to) {
		if (from == null || to == null) {
			throw new InvalidQueryException("from and to must be provided together.");
		}
		Duration span = Duration.between(from, to);
		if (span.compareTo(MIN_RANGE) < 0) {
			throw new InvalidQueryException("Date range must be at least 24 hours.");
		}
		if (span.compareTo(MAX_RANGE) > 0) {
			throw new InvalidQueryException("Date range must be at most 31 days.");
		}
		return resolveRange(from, to);
	}

	private Range resolveRange(Instant from, Instant to) {
		if (from == null && to == null) {
			Instant end = Instant.now();
			return new Range(end.minus(MIN_RANGE), end);
		}
		return new Range(from, to);
	}

	private List<QueryResult> queryMetrics(List<String> sensorIds, List<MetricSelection> metrics, Range range) {
		var rows = new ArrayList<QueryResult>();
		for (MetricSelection metric : metrics) {
			rows.addAll(queryMetric(range, sensorIds, metric));
		}
		return rows;
	}

	private List<QueryResult> queryMetric(Range range, List<String> sensors, MetricSelection metric) {
		var rows = new ArrayList<QueryResult>();
		for (SensorAggregate aggregate : queries.aggregate(
				metric.metric(),
				metric.statistic(),
				range.from(),
				range.to(),
				sensors)) {
			rows.add(new QueryResult(aggregate.sensorId(), metric.metric(), metric.statistic(), aggregate.value()));
		}
		return rows;
	}

}

package com.example.weather.model;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class MetricTypeTest {

	@Test
	void aggregationsMatchTheCatalogOrder() {
		assertThat(MetricType.TEMPERATURE.aggregations())
				.containsExactly(AggregationType.AVG, AggregationType.MIN, AggregationType.MAX);
		assertThat(MetricType.RAINFALL.aggregations())
				.containsExactly(AggregationType.AVG, AggregationType.MIN, AggregationType.MAX, AggregationType.SUM);
		assertThat(MetricType.TEMPERATURE.allows(AggregationType.SUM)).isFalse();
		assertThat(MetricType.RAINFALL.allows(AggregationType.SUM)).isTrue();
	}

	@Test
	void boundsRejectOnlyOutOfRangeValues() {
		assertThat(MetricType.HUMIDITY.bounds()).isEqualTo(new Bounds(0, 100));
		assertThat(MetricType.RAINFALL.bounds()).isNull();

		assertThat(MetricType.HUMIDITY.rejectsValue(0)).isFalse();
		assertThat(MetricType.HUMIDITY.rejectsValue(100)).isFalse();
		assertThat(MetricType.HUMIDITY.rejectsValue(27)).isFalse();
		assertThat(MetricType.HUMIDITY.rejectsValue(-0.1)).isTrue();
		assertThat(MetricType.HUMIDITY.rejectsValue(100.1)).isTrue();
		assertThat(MetricType.HUMIDITY.rejectsValue(Double.NaN)).isTrue();
		assertThat(MetricType.HUMIDITY.rejectsValue(Double.POSITIVE_INFINITY)).isTrue();
		assertThat(MetricType.HUMIDITY.rejectsValue(Double.NEGATIVE_INFINITY)).isTrue();

		assertThat(MetricType.TEMPERATURE.rejectsValue(-27)).isFalse();
		assertThat(MetricType.WIND_SPEED.rejectsValue(101)).isFalse();
	}
}

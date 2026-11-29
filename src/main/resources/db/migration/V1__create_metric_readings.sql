CREATE TABLE metric_readings (
    id BIGSERIAL PRIMARY KEY,
    sensor_id VARCHAR(100) NOT NULL,
    metric_code VARCHAR(50) NOT NULL,
    metric_value DOUBLE PRECISION NOT NULL,
    recorded_at TIMESTAMPTZ NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_metric_reading_metric_time
    ON metric_reading (metric_code, recorded_at);

CREATE INDEX idx_metric_reading_sensor_metric_time
    ON metric_reading (sensor_id, metric_code, recorded_at);
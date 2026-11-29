CREATE TABLE metric_reading (
    id BIGSERIAL PRIMARY KEY,
    sensor_id VARCHAR(100) NOT NULL,
    metric_value DOUBLE PRECISION NOT NULL,
    recorded_at TIMESTAMPTZ NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE UNIQUE INDEX idx_metric_reading_sensor_time
    ON metric_reading (sensor_id, recorded_at);

CREATE TABLE sensor_metric (
    sensor_id VARCHAR(100) PRIMARY KEY,
    metric_type VARCHAR(50) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
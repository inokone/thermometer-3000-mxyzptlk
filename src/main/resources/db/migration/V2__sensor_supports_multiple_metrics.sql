ALTER TABLE metric_reading ADD COLUMN metric_type VARCHAR(50);

DROP INDEX idx_metric_reading_sensor_time;

CREATE UNIQUE INDEX idx_metric_reading_sensor_metric_time
    ON metric_reading (sensor_id, metric_type, recorded_at);

ALTER TABLE sensor_metric
    DROP CONSTRAINT sensor_metric_pkey,
    ADD PRIMARY KEY (sensor_id, metric_type);

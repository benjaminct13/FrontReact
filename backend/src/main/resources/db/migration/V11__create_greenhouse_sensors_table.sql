CREATE TABLE greenhouse_sensors (
    id VARCHAR(20) PRIMARY KEY,
    greenhouse_id VARCHAR(20) NOT NULL,
    sensor_id VARCHAR(20) NOT NULL,
    operational_status VARCHAR(20) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    CONSTRAINT fk_greenhouse_sensors_greenhouse FOREIGN KEY (greenhouse_id) REFERENCES greenhouses(id) ON DELETE CASCADE,
    CONSTRAINT fk_greenhouse_sensors_sensor FOREIGN KEY (sensor_id) REFERENCES sensor_catalog(id) ON DELETE RESTRICT,
    CONSTRAINT uk_greenhouse_sensors_greenhouse_sensor UNIQUE (greenhouse_id, sensor_id),
    CONSTRAINT ck_greenhouse_sensors_status CHECK (operational_status IN ('OPERATIVE', 'INOPERATIVE'))
);

CREATE INDEX idx_greenhouse_sensors_greenhouse_id ON greenhouse_sensors(greenhouse_id);
CREATE INDEX idx_greenhouse_sensors_sensor_id ON greenhouse_sensors(sensor_id);

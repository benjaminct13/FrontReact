CREATE TABLE greenhouse_actuators (
    id VARCHAR(20) PRIMARY KEY,
    greenhouse_id VARCHAR(20) NOT NULL,
    actuator_id VARCHAR(20) NOT NULL,
    operational_status VARCHAR(20) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    CONSTRAINT fk_greenhouse_actuators_greenhouse FOREIGN KEY (greenhouse_id) REFERENCES greenhouses(id) ON DELETE CASCADE,
    CONSTRAINT fk_greenhouse_actuators_actuator FOREIGN KEY (actuator_id) REFERENCES actuator_catalog(id) ON DELETE RESTRICT,
    CONSTRAINT uk_greenhouse_actuators_greenhouse_actuator UNIQUE (greenhouse_id, actuator_id),
    CONSTRAINT ck_greenhouse_actuators_status CHECK (operational_status IN ('OPERATIVE', 'INOPERATIVE'))
);

CREATE INDEX idx_greenhouse_actuators_greenhouse_id ON greenhouse_actuators(greenhouse_id);
CREATE INDEX idx_greenhouse_actuators_actuator_id ON greenhouse_actuators(actuator_id);

CREATE TABLE simulation_actuator_states (
    id VARCHAR(40) PRIMARY KEY,
    session_id VARCHAR(40) NOT NULL,
    actuator_key VARCHAR(40) NOT NULL,
    label VARCHAR(80) NOT NULL,
    is_active BOOLEAN NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    CONSTRAINT fk_sim_actuator_session FOREIGN KEY (session_id) REFERENCES simulation_sessions(id) ON DELETE CASCADE,
    CONSTRAINT uk_sim_actuator_session_key UNIQUE (session_id, actuator_key)
);

CREATE INDEX idx_sim_actuator_session ON simulation_actuator_states(session_id);

CREATE TABLE simulation_climate_event_states (
    id VARCHAR(40) PRIMARY KEY,
    session_id VARCHAR(40) NOT NULL,
    event_key VARCHAR(40) NOT NULL,
    label VARCHAR(80) NOT NULL,
    is_active BOOLEAN NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    CONSTRAINT fk_sim_climate_session FOREIGN KEY (session_id) REFERENCES simulation_sessions(id) ON DELETE CASCADE,
    CONSTRAINT uk_sim_climate_session_key UNIQUE (session_id, event_key)
);

CREATE INDEX idx_sim_climate_session ON simulation_climate_event_states(session_id);

CREATE TABLE simulation_sessions (
    id VARCHAR(40) PRIMARY KEY,
    user_id VARCHAR(20) NOT NULL,
    greenhouse_id VARCHAR(20) NOT NULL,
    crop_id VARCHAR(20) NOT NULL,
    started_at TIMESTAMP NOT NULL,
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    CONSTRAINT fk_sim_sessions_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_sim_sessions_greenhouse FOREIGN KEY (greenhouse_id) REFERENCES greenhouses(id) ON DELETE CASCADE,
    CONSTRAINT fk_sim_sessions_crop FOREIGN KEY (crop_id) REFERENCES crops(id) ON DELETE CASCADE
);

CREATE INDEX idx_sim_sessions_user ON simulation_sessions(user_id);
CREATE INDEX idx_sim_sessions_greenhouse ON simulation_sessions(greenhouse_id);

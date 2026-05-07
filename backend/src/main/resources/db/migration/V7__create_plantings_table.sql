CREATE TABLE plantings (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL,
    greenhouse_id UUID NOT NULL,
    crop_id UUID NOT NULL,
    planted_at TIMESTAMP NOT NULL,
    finished_at TIMESTAMP,
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    CONSTRAINT fk_plantings_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_plantings_greenhouse FOREIGN KEY (greenhouse_id) REFERENCES greenhouses(id) ON DELETE CASCADE,
    CONSTRAINT fk_plantings_crop FOREIGN KEY (crop_id) REFERENCES crops(id) ON DELETE CASCADE,
    CONSTRAINT ck_plantings_status CHECK (status IN ('ACTIVE', 'INACTIVE')),
    CONSTRAINT ck_plantings_finished_ge_planted CHECK (finished_at IS NULL OR finished_at >= planted_at)
);

CREATE INDEX idx_plantings_user_id ON plantings(user_id);
CREATE INDEX idx_plantings_user_status ON plantings(user_id, status);

CREATE UNIQUE INDEX uk_plantings_active_combo
ON plantings(user_id, greenhouse_id, crop_id)
WHERE status = 'ACTIVE';

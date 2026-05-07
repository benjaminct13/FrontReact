CREATE TABLE crops (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL,
    name VARCHAR(120) NOT NULL,
    name_normalized VARCHAR(120) NOT NULL,
    min_temperature NUMERIC(5,2) NOT NULL,
    max_temperature NUMERIC(5,2) NOT NULL,
    min_humidity NUMERIC(5,2) NOT NULL,
    max_humidity NUMERIC(5,2) NOT NULL,
    min_soil_moisture NUMERIC(5,2) NOT NULL,
    max_soil_moisture NUMERIC(5,2) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    CONSTRAINT fk_crops_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT uk_crops_user_name UNIQUE (user_id, name_normalized),
    CONSTRAINT ck_crops_temp_range CHECK (min_temperature < max_temperature),
    CONSTRAINT ck_crops_humidity_range CHECK (min_humidity < max_humidity),
    CONSTRAINT ck_crops_soil_range CHECK (min_soil_moisture < max_soil_moisture)
);

CREATE INDEX idx_crops_user_id ON crops(user_id);

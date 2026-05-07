ALTER TABLE plantings DROP CONSTRAINT IF EXISTS fk_plantings_user;
ALTER TABLE plantings DROP CONSTRAINT IF EXISTS fk_plantings_greenhouse;
ALTER TABLE plantings DROP CONSTRAINT IF EXISTS fk_plantings_crop;
ALTER TABLE greenhouses DROP CONSTRAINT IF EXISTS fk_greenhouses_user;
ALTER TABLE crops DROP CONSTRAINT IF EXISTS fk_crops_user;
DO $$
BEGIN
    IF EXISTS (SELECT 1 FROM information_schema.tables WHERE table_name = 'simulation_sessions') THEN
        EXECUTE 'ALTER TABLE simulation_sessions DROP CONSTRAINT IF EXISTS fk_sim_sessions_user';
        EXECUTE 'ALTER TABLE simulation_sessions DROP CONSTRAINT IF EXISTS fk_sim_sessions_greenhouse';
        EXECUTE 'ALTER TABLE simulation_sessions DROP CONSTRAINT IF EXISTS fk_sim_sessions_crop';
    END IF;

    IF EXISTS (SELECT 1 FROM information_schema.tables WHERE table_name = 'simulation_actuator_states') THEN
        EXECUTE 'ALTER TABLE simulation_actuator_states DROP CONSTRAINT IF EXISTS fk_sim_actuator_session';
    END IF;

    IF EXISTS (SELECT 1 FROM information_schema.tables WHERE table_name = 'simulation_climate_event_states') THEN
        EXECUTE 'ALTER TABLE simulation_climate_event_states DROP CONSTRAINT IF EXISTS fk_sim_climate_session';
    END IF;
END
$$;

ALTER TABLE users
    ALTER COLUMN id TYPE VARCHAR(20) USING id::text;

ALTER TABLE greenhouses
    ALTER COLUMN id TYPE VARCHAR(20) USING id::text,
    ALTER COLUMN user_id TYPE VARCHAR(20) USING user_id::text;

ALTER TABLE crops
    ALTER COLUMN id TYPE VARCHAR(20) USING id::text,
    ALTER COLUMN user_id TYPE VARCHAR(20) USING user_id::text;

ALTER TABLE plantings
    ALTER COLUMN id TYPE VARCHAR(20) USING id::text,
    ALTER COLUMN user_id TYPE VARCHAR(20) USING user_id::text,
    ALTER COLUMN greenhouse_id TYPE VARCHAR(20) USING greenhouse_id::text,
    ALTER COLUMN crop_id TYPE VARCHAR(20) USING crop_id::text;

DO $$
BEGIN
    IF EXISTS (SELECT 1 FROM information_schema.tables WHERE table_name = 'simulation_sessions') THEN
        EXECUTE 'ALTER TABLE simulation_sessions ALTER COLUMN id TYPE VARCHAR(40) USING id::text';
        EXECUTE 'ALTER TABLE simulation_sessions ALTER COLUMN user_id TYPE VARCHAR(20) USING user_id::text';
        EXECUTE 'ALTER TABLE simulation_sessions ALTER COLUMN greenhouse_id TYPE VARCHAR(20) USING greenhouse_id::text';
        EXECUTE 'ALTER TABLE simulation_sessions ALTER COLUMN crop_id TYPE VARCHAR(20) USING crop_id::text';
    END IF;

    IF EXISTS (SELECT 1 FROM information_schema.tables WHERE table_name = 'simulation_actuator_states') THEN
        EXECUTE 'ALTER TABLE simulation_actuator_states ALTER COLUMN session_id TYPE VARCHAR(40) USING session_id::text';
    END IF;

    IF EXISTS (SELECT 1 FROM information_schema.tables WHERE table_name = 'simulation_climate_event_states') THEN
        EXECUTE 'ALTER TABLE simulation_climate_event_states ALTER COLUMN session_id TYPE VARCHAR(40) USING session_id::text';
    END IF;
END
$$;

ALTER TABLE sensor_catalog
    ALTER COLUMN id TYPE VARCHAR(20) USING id::text;

ALTER TABLE greenhouses
    ADD CONSTRAINT fk_greenhouses_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE;

ALTER TABLE crops
    ADD CONSTRAINT fk_crops_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE;

ALTER TABLE plantings
    ADD CONSTRAINT fk_plantings_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    ADD CONSTRAINT fk_plantings_greenhouse FOREIGN KEY (greenhouse_id) REFERENCES greenhouses(id) ON DELETE CASCADE,
    ADD CONSTRAINT fk_plantings_crop FOREIGN KEY (crop_id) REFERENCES crops(id) ON DELETE CASCADE;

DO $$
BEGIN
    IF EXISTS (SELECT 1 FROM information_schema.tables WHERE table_name = 'simulation_sessions') THEN
        EXECUTE 'ALTER TABLE simulation_sessions ADD CONSTRAINT fk_sim_sessions_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE';
        EXECUTE 'ALTER TABLE simulation_sessions ADD CONSTRAINT fk_sim_sessions_greenhouse FOREIGN KEY (greenhouse_id) REFERENCES greenhouses(id) ON DELETE CASCADE';
        EXECUTE 'ALTER TABLE simulation_sessions ADD CONSTRAINT fk_sim_sessions_crop FOREIGN KEY (crop_id) REFERENCES crops(id) ON DELETE CASCADE';
    END IF;

    IF EXISTS (SELECT 1 FROM information_schema.tables WHERE table_name = 'simulation_actuator_states') THEN
        EXECUTE 'ALTER TABLE simulation_actuator_states ADD CONSTRAINT fk_sim_actuator_session FOREIGN KEY (session_id) REFERENCES simulation_sessions(id) ON DELETE CASCADE';
    END IF;

    IF EXISTS (SELECT 1 FROM information_schema.tables WHERE table_name = 'simulation_climate_event_states') THEN
        EXECUTE 'ALTER TABLE simulation_climate_event_states ADD CONSTRAINT fk_sim_climate_session FOREIGN KEY (session_id) REFERENCES simulation_sessions(id) ON DELETE CASCADE';
    END IF;
END
$$;

UPDATE sensor_catalog SET id = 'SEN-0001' WHERE code = 'HUMEDAD';
UPDATE sensor_catalog SET id = 'SEN-0002' WHERE code = 'TEMPERATURA';
UPDATE sensor_catalog SET id = 'SEN-0003' WHERE code = 'LUZ';
UPDATE sensor_catalog SET id = 'SEN-0004' WHERE code = 'CO2';

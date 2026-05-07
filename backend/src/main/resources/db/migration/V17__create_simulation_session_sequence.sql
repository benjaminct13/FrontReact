CREATE SEQUENCE IF NOT EXISTS simulation_session_seq;

WITH max_id AS (
    SELECT COALESCE(MAX(CAST(SUBSTRING(id FROM 5) AS INTEGER)), 0) AS value
    FROM simulation_sessions
    WHERE id ~ '^SIM-[0-9]+$'
)
SELECT setval(
    'simulation_session_seq',
    CASE WHEN value > 0 THEN value ELSE 1 END,
    value > 0
)
FROM max_id;

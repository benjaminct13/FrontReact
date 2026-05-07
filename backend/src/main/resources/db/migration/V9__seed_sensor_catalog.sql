INSERT INTO sensor_catalog (id, code, name, unit, version, created_at, updated_at)
VALUES
    ('SEN-0001', 'HUMEDAD', 'Humedad', '%', 0, TIMESTAMP '2026-04-14 00:00:00', TIMESTAMP '2026-04-14 00:00:00'),
    ('SEN-0002', 'TEMPERATURA', 'Temperatura', '°C', 0, TIMESTAMP '2026-04-14 00:00:00', TIMESTAMP '2026-04-14 00:00:00'),
    ('SEN-0003', 'LUZ', 'Luz', 'lux', 0, TIMESTAMP '2026-04-14 00:00:00', TIMESTAMP '2026-04-14 00:00:00'),
    ('SEN-0004', 'CO2', 'CO2', 'ppm', 0, TIMESTAMP '2026-04-14 00:00:00', TIMESTAMP '2026-04-14 00:00:00')
ON CONFLICT (id) DO NOTHING;

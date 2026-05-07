ALTER TABLE greenhouses
DROP CONSTRAINT IF EXISTS ck_greenhouses_status;

ALTER TABLE greenhouses
ADD CONSTRAINT ck_greenhouses_status
CHECK (status IN ('ACTIVE', 'PRODUCTION', 'INACTIVE', 'MAINTENANCE'));
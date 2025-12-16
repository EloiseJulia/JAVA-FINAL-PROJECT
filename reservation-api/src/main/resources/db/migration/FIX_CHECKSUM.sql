-- This is a temporary fix script, NOT a migration file
-- Run this manually in your database to repair Flyway checksums
-- After running, DELETE this file and re-enable validate-on-migrate

-- Update checksum for V1 migration
UPDATE flyway_schema_history 
SET checksum = -475907531 
WHERE version = '1';

-- Update checksum for V2 migration  
UPDATE flyway_schema_history 
SET checksum = 1345197700 
WHERE version = '2';


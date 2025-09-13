-- Add room-related columns to the students table if they don't exist
ALTER TABLE students ADD COLUMN IF NOT EXISTS room_number text;
ALTER TABLE students ADD COLUMN IF NOT EXISTS building_name text;
ALTER TABLE students ADD COLUMN IF NOT EXISTS floor integer;

-- Check if the columns were added successfully
SELECT column_name, data_type
FROM information_schema.columns
WHERE table_name = 'students'
ORDER BY ordinal_position;
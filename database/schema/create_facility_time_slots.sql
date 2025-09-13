-- Create facility time slots for all facilities for the next 5 days (May 9-13, 2025)
-- Each day will have time slots with 3-hour periods

-- First, check if facility_time_slots table exists and create it if it doesn't
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM information_schema.tables
        WHERE table_name = 'facility_time_slots'
    ) THEN
        CREATE TABLE facility_time_slots (
            id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
            facility_id UUID NOT NULL REFERENCES facilities(id) ON DELETE CASCADE,
            day_of_week TEXT NOT NULL, -- Day name (e.g., 'Friday')
            actual_date DATE, -- Specific date (e.g., '2025-05-09')
            start_time TIME NOT NULL,
            end_time TIME NOT NULL,
            created_at TIMESTAMPTZ DEFAULT now(),
            CONSTRAINT valid_time_range CHECK (start_time < end_time)
        );
        RAISE NOTICE 'Created facility_time_slots table';
    ELSE
        -- Add actual_date column if it doesn't exist
        IF NOT EXISTS (
            SELECT 1
            FROM information_schema.columns
            WHERE table_name = 'facility_time_slots' AND column_name = 'actual_date'
        ) THEN
            ALTER TABLE facility_time_slots ADD COLUMN actual_date DATE;
            RAISE NOTICE 'Added actual_date column to facility_time_slots table';
        ELSE
            RAISE NOTICE 'actual_date column already exists';
        END IF;
        RAISE NOTICE 'facility_time_slots table already exists';
    END IF;
END $$;

-- Delete any existing time slots to avoid duplicates
DELETE FROM facility_time_slots;

-- Map the dates to their respective days of the week
WITH date_mapping AS (
    SELECT 
        '2025-05-09'::DATE AS date, 'Friday' AS day_of_week
    UNION ALL SELECT 
        '2025-05-10'::DATE, 'Saturday'
    UNION ALL SELECT 
        '2025-05-11'::DATE, 'Sunday'
    UNION ALL SELECT 
        '2025-05-12'::DATE, 'Monday'
    UNION ALL SELECT 
        '2025-05-13'::DATE, 'Tuesday'
),
-- Get all facility IDs
facility_ids AS (
    SELECT id FROM facilities
)
-- Insert time slots for each facility for each of the 5 days with 3-hour periods
INSERT INTO facility_time_slots (id, facility_id, day_of_week, actual_date, start_time, end_time, created_at)
SELECT 
    gen_random_uuid(),
    f.id,
    d.day_of_week,
    d.date,
    t.start_time::TIME,
    t.end_time::TIME,
    now()
FROM 
    facility_ids f
CROSS JOIN 
    date_mapping d
CROSS JOIN (
    VALUES 
        ('09:00:00', '12:00:00'),  -- 3-hour slots
        ('12:00:00', '15:00:00'),
        ('15:00:00', '18:00:00'),
        ('18:00:00', '21:00:00')
) AS t(start_time, end_time);

-- Create index for better performance
CREATE INDEX IF NOT EXISTS idx_facility_time_slots_date ON facility_time_slots (actual_date);
CREATE INDEX IF NOT EXISTS idx_facility_time_slots_facility ON facility_time_slots (facility_id);

-- Count how many time slots were created
SELECT 
    f.type AS facility_type,
    f.name AS facility_name,
    fts.day_of_week,
    fts.actual_date,
    COUNT(*) AS time_slot_count
FROM 
    facility_time_slots fts
JOIN 
    facilities f ON fts.facility_id = f.id
GROUP BY 
    f.type, f.name, fts.day_of_week, fts.actual_date
ORDER BY 
    fts.actual_date, f.name, fts.day_of_week;

-- Sample of time slots for verification (limit to 20 records)
SELECT 
    f.name AS facility_name, 
    fts.day_of_week, 
    fts.actual_date, 
    fts.start_time, 
    fts.end_time
FROM 
    facility_time_slots fts
JOIN 
    facilities f ON fts.facility_id = f.id
ORDER BY 
    fts.actual_date, f.name, fts.start_time
LIMIT 20;
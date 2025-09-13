-- Rearrange buildings table to include only the 5 specific dorms
-- First, let's check if buildings table exists and create it if it doesn't
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM information_schema.tables
        WHERE table_name = 'buildings'
    ) THEN
        CREATE TABLE buildings (
            id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
            name TEXT NOT NULL,
            location TEXT,
            floors INTEGER DEFAULT 1,
            created_at TIMESTAMPTZ DEFAULT now()
        );
        RAISE NOTICE 'Created buildings table';
    ELSE
        RAISE NOTICE 'buildings table already exists';
    END IF;
END $$;

-- Delete all existing building records to start fresh
DELETE FROM buildings;

-- Insert only the 5 dorms with proper UUIDs
INSERT INTO buildings (id, name, location, floors, created_at)
VALUES
    -- Using proper UUID format (fixed UUIDs)
    ('0fe214ea-af73-48a9-8e80-e73b1920d9c9', 'Bilkent 50th Year Dormitory', 'Main Campus - East', 5, now()),
    ('9c470864-f21e-4309-bf0c-fcb5e08306e2', 'Bilkent 76th Dormitory', 'Main Campus - West', 4, now()),
    ('fca54e8e-103c-40bf-b192-98fcb1cbd9a5', 'East Campus Residence', 'East Campus', 6, now()),
    ('eb2e0b29-5cde-40c0-9dda-22438bc82d41', 'Valley View Dormitory', 'Valley Area', 3, now()),
    ('80034b99-fcf0-4a88-abd9-3b3195da6b31', 'Highland Residence Hall', 'North Campus', 4, now());

-- Check that buildings were inserted correctly
SELECT id, name, location, floors, created_at
FROM buildings
ORDER BY name;

-- Make sure facilities table exists with the right structure
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM information_schema.tables
        WHERE table_name = 'facilities'
    ) THEN
        CREATE TABLE facilities (
            id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
            type TEXT NOT NULL,
            name TEXT NOT NULL,
            description TEXT,
            location TEXT,
            capacity INTEGER,
            image_url TEXT,
            building_id UUID REFERENCES buildings(id),
            associated_dorm TEXT
        );
        RAISE NOTICE 'Created facilities table';
    ELSE
        RAISE NOTICE 'facilities table already exists';
    END IF;
END $$;

-- Clear existing facilities to start fresh
DELETE FROM facilities;

-- Create laundromat and study room for each dorm
INSERT INTO facilities (id, type, name, description, location, capacity, image_url, building_id, associated_dorm)

-- Bilkent 50th Year Dormitory facilities
SELECT
    gen_random_uuid(), 
    'Laundromat',
    '50th Year Laundry Room',
    'Laundry facility with 8 washing machines and 8 dryers',
    'Ground Floor',
    16,
    'laundromat_icon.png',
    id,
    name
FROM buildings WHERE name = 'Bilkent 50th Year Dormitory'

UNION ALL

SELECT
    gen_random_uuid(), 
    'Study Room',
    '50th Year Study Hall',
    'Quiet study space with 24 individual desks and 4 group tables',
    'Second Floor',
    40,
    'study_room_icon.png',
    id,
    name
FROM buildings WHERE name = 'Bilkent 50th Year Dormitory'

UNION ALL

-- Bilkent 76th Dormitory facilities
SELECT
    gen_random_uuid(), 
    'Laundromat',
    '76th Dormitory Laundry Room',
    'Laundry facility with 6 washing machines and 6 dryers',
    'Basement Level',
    12,
    'laundromat_icon.png',
    id,
    name
FROM buildings WHERE name = 'Bilkent 76th Dormitory'

UNION ALL

SELECT
    gen_random_uuid(), 
    'Study Room',
    '76th Dormitory Study Center',
    'Modern study space with 20 individual desks, 2 group tables and quiet zones',
    'First Floor',
    30,
    'study_room_icon.png',
    id,
    name
FROM buildings WHERE name = 'Bilkent 76th Dormitory'

UNION ALL

-- East Campus Residence facilities
SELECT
    gen_random_uuid(), 
    'Laundromat',
    'East Campus Laundry Facility',
    'Large laundry facility with 10 washing machines and 10 dryers',
    'Lower Level',
    20,
    'laundromat_icon.png',
    id,
    name
FROM buildings WHERE name = 'East Campus Residence'

UNION ALL

SELECT
    gen_random_uuid(), 
    'Study Room',
    'East Campus Study Commons',
    'Spacious study area with 30 individual desks, 6 group tables and private study booths',
    'Sixth Floor',
    50,
    'study_room_icon.png',
    id,
    name
FROM buildings WHERE name = 'East Campus Residence'

UNION ALL

-- Valley View Dormitory facilities
SELECT
    gen_random_uuid(), 
    'Laundromat',
    'Valley View Laundry Room',
    'Laundry facility with 5 washing machines and 5 dryers',
    'First Floor',
    10,
    'laundromat_icon.png',
    id,
    name
FROM buildings WHERE name = 'Valley View Dormitory'

UNION ALL

SELECT
    gen_random_uuid(), 
    'Study Room',
    'Valley View Study Lounge',
    'Cozy study lounge with 15 individual desks and 3 group work areas',
    'Third Floor',
    25,
    'study_room_icon.png',
    id,
    name
FROM buildings WHERE name = 'Valley View Dormitory'

UNION ALL

-- Highland Residence Hall facilities
SELECT
    gen_random_uuid(), 
    'Laundromat',
    'Highland Laundry Center',
    'Laundry facility with 7 washing machines and 7 dryers',
    'Ground Floor',
    14,
    'laundromat_icon.png',
    id,
    name
FROM buildings WHERE name = 'Highland Residence Hall'

UNION ALL

SELECT
    gen_random_uuid(), 
    'Study Room',
    'Highland Study Hub',
    'Modern study space with 25 individual desks, 4 group areas and multimedia equipment',
    'Fourth Floor',
    35,
    'study_room_icon.png',
    id,
    name
FROM buildings WHERE name = 'Highland Residence Hall';

-- Verify that facilities were created properly
SELECT 
    b.name AS building_name, 
    f.type AS facility_type, 
    f.name AS facility_name, 
    f.location
FROM 
    facilities f
JOIN 
    buildings b ON f.building_id = b.id
ORDER BY 
    b.name, f.type;

-- Create indexes for better query performance
CREATE INDEX IF NOT EXISTS idx_buildings_name ON buildings (name);
CREATE INDEX IF NOT EXISTS idx_facilities_building_id ON facilities (building_id);
CREATE INDEX IF NOT EXISTS idx_facilities_type ON facilities (type);
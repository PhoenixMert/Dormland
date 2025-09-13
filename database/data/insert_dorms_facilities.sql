-- Insert Dormitory Buildings
INSERT INTO buildings (id, name, location, floors, created_at)
VALUES
    (gen_random_uuid(), 'Bilkent 50th Year Dormitory', 'Main Campus - East', 5, now()),
    (gen_random_uuid(), 'Bilkent 76th Dormitory', 'Main Campus - West', 4, now()),
    (gen_random_uuid(), 'East Campus Residence', 'East Campus', 6, now()),
    (gen_random_uuid(), 'Valley View Dormitory', 'Valley Area', 3, now()),
    (gen_random_uuid(), 'Highland Residence Hall', 'North Campus', 4, now());

-- Get IDs of inserted buildings for reference in facilities
WITH dorm_ids AS (
    SELECT id, name FROM buildings 
    WHERE name IN (
        'Bilkent 50th Year Dormitory',
        'Bilkent 76th Dormitory',
        'East Campus Residence',
        'Valley View Dormitory',
        'Highland Residence Hall'
    )
)

-- Insert Facilities for each dormitory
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
    d.id,
    d.name
FROM dorm_ids d WHERE d.name = 'Bilkent 50th Year Dormitory'
UNION ALL
SELECT
    gen_random_uuid(), 
    'Study Room',
    '50th Year Study Hall',
    'Quiet study space with 24 individual desks and 4 group tables',
    'Second Floor',
    40,
    'study_room_icon.png',
    d.id,
    d.name
FROM dorm_ids d WHERE d.name = 'Bilkent 50th Year Dormitory'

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
    d.id,
    d.name
FROM dorm_ids d WHERE d.name = 'Bilkent 76th Dormitory'
UNION ALL
SELECT
    gen_random_uuid(), 
    'Study Room',
    '76th Dormitory Study Center',
    'Modern study space with 20 individual desks, 2 group tables and quiet zones',
    'First Floor',
    30,
    'study_room_icon.png',
    d.id,
    d.name
FROM dorm_ids d WHERE d.name = 'Bilkent 76th Dormitory'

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
    d.id,
    d.name
FROM dorm_ids d WHERE d.name = 'East Campus Residence'
UNION ALL
SELECT
    gen_random_uuid(), 
    'Study Room',
    'East Campus Study Commons',
    'Spacious study area with 30 individual desks, 6 group tables and private study booths',
    'Sixth Floor',
    50,
    'study_room_icon.png',
    d.id,
    d.name
FROM dorm_ids d WHERE d.name = 'East Campus Residence'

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
    d.id,
    d.name
FROM dorm_ids d WHERE d.name = 'Valley View Dormitory'
UNION ALL
SELECT
    gen_random_uuid(), 
    'Study Room',
    'Valley View Study Lounge',
    'Cozy study lounge with 15 individual desks and 3 group work areas',
    'Third Floor',
    25,
    'study_room_icon.png',
    d.id,
    d.name
FROM dorm_ids d WHERE d.name = 'Valley View Dormitory'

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
    d.id,
    d.name
FROM dorm_ids d WHERE d.name = 'Highland Residence Hall'
UNION ALL
SELECT
    gen_random_uuid(), 
    'Study Room',
    'Highland Study Hub',
    'Modern study space with 25 individual desks, 4 group areas and multimedia equipment',
    'Fourth Floor',
    35,
    'study_room_icon.png',
    d.id,
    d.name
FROM dorm_ids d WHERE d.name = 'Highland Residence Hall';

-- Create facility time slots for each facility with 3-hour blocks
-- Since we don't have specific dates in the schema, we'll use days of the week

WITH facility_ids AS (
    SELECT id FROM facilities WHERE type IN ('Laundromat', 'Study Room')
)
INSERT INTO facility_time_slots (id, facility_id, day_of_week, start_time, end_time, created_at)
SELECT 
    gen_random_uuid(),
    f.id,
    day.day_name,
    time_slot.start_time::TIME,
    time_slot.end_time::TIME,
    now()
FROM 
    facility_ids f
CROSS JOIN (
    VALUES 
        ('Monday'),
        ('Tuesday'),
        ('Wednesday'),
        ('Thursday'),
        ('Friday'),
        ('Saturday'),
        ('Sunday')
) AS day(day_name)
CROSS JOIN (
    VALUES 
        ('09:00:00', '12:00:00'),  -- 3-hour slots
        ('12:00:00', '15:00:00'),
        ('15:00:00', '18:00:00'),
        ('18:00:00', '21:00:00')
) AS time_slot(start_time, end_time);

-- Create index for faster facility lookups
CREATE INDEX IF NOT EXISTS idx_facilities_associated_dorm ON facilities (associated_dorm);
CREATE INDEX IF NOT EXISTS idx_facility_time_slots_date ON facility_time_slots (day_of_week);
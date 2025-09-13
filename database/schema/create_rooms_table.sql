-- Create rooms table for dormland system
-- This script creates a rooms table linked to the buildings table
-- and populates it with rooms for all 5 buildings

-- First, check if rooms table exists and create it if it doesn't
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM information_schema.tables
        WHERE table_name = 'rooms'
    ) THEN
        CREATE TABLE rooms (
            id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
            room_number TEXT NOT NULL,
            building_id UUID NOT NULL REFERENCES buildings(id),
            floor INTEGER NOT NULL,
            wing TEXT,
            type TEXT NOT NULL,
            capacity INTEGER NOT NULL DEFAULT 1,
            square_feet INTEGER,
            is_occupied BOOLEAN DEFAULT FALSE,
            is_quiet_floor BOOLEAN DEFAULT FALSE,
            has_private_bathroom BOOLEAN DEFAULT FALSE,
            has_air_conditioning BOOLEAN DEFAULT FALSE,
            has_heating BOOLEAN DEFAULT TRUE,
            has_window BOOLEAN DEFAULT TRUE,
            has_ethernet BOOLEAN DEFAULT TRUE,
            has_desk BOOLEAN DEFAULT TRUE,
            has_wardrobe BOOLEAN DEFAULT TRUE,
            has_refrigerator BOOLEAN DEFAULT FALSE,
            has_microwave BOOLEAN DEFAULT FALSE,
            accessibility_features TEXT[],
            additional_facilities TEXT[],
            created_at TIMESTAMPTZ DEFAULT now(),
            updated_at TIMESTAMPTZ DEFAULT now()
        );
        RAISE NOTICE 'Created rooms table';

        -- Create indexes for better query performance
        CREATE INDEX idx_rooms_building_id ON rooms (building_id);
        CREATE INDEX idx_rooms_floor ON rooms (floor);
        CREATE INDEX idx_rooms_type ON rooms (type);
        CREATE INDEX idx_rooms_is_occupied ON rooms (is_occupied);
        CREATE INDEX idx_rooms_capacity ON rooms (capacity);
    ELSE
        RAISE NOTICE 'rooms table already exists';
    END IF;
END $$;

-- Clear any existing rooms to start fresh
DELETE FROM rooms;

-- Function to generate room numbers with building-specific formats
CREATE OR REPLACE FUNCTION generate_room_number(building_name TEXT, floor_num INTEGER, room_index INTEGER, wing TEXT DEFAULT NULL)
RETURNS TEXT AS $$
DECLARE
    room_num TEXT;
BEGIN
    IF building_name = 'Bilkent 50th Year Dormitory' THEN
        -- Format: 50-[Floor][Wing][Number] like 50-1A01
        room_num := '50-' || floor_num || COALESCE(wing, CASE WHEN room_index % 2 = 0 THEN 'A' ELSE 'B' END) || LPAD(room_index::TEXT, 2, '0');
    ELSIF building_name = 'Bilkent 76th Dormitory' THEN
        -- Format: 76-[Floor][Number] like 76-101
        room_num := '76-' || floor_num || LPAD(room_index::TEXT, 2, '0');
    ELSIF building_name = 'East Campus Residence' THEN
        -- Format: EC[Floor][Wing][Number] like EC1W01
        room_num := 'EC' || floor_num || COALESCE(wing, CASE 
            WHEN room_index % 3 = 0 THEN 'E'
            WHEN room_index % 3 = 1 THEN 'W'
            ELSE 'C' END) || LPAD(room_index::TEXT, 2, '0');
    ELSIF building_name = 'Valley View Dormitory' THEN
        -- Format: VV-[Floor][Number] like VV-101
        room_num := 'VV-' || floor_num || LPAD(room_index::TEXT, 2, '0');
    ELSIF building_name = 'Highland Residence Hall' THEN
        -- Format: HR[Floor][Number] like HR101
        room_num := 'HR' || floor_num || LPAD(room_index::TEXT, 2, '0');
    ELSE
        -- Default format for any other buildings
        room_num := 'RM-' || floor_num || LPAD(room_index::TEXT, 3, '0');
    END IF;
    
    RETURN room_num;
END;
$$ LANGUAGE plpgsql;

-- Function to determine room type and capacity based on position and building
CREATE OR REPLACE FUNCTION determine_room_type(building_name TEXT, room_index INTEGER)
RETURNS TABLE(room_type TEXT, room_capacity INTEGER) AS $$
BEGIN
    -- Different distribution of room types per building
    IF building_name = 'Bilkent 50th Year Dormitory' THEN
        -- More singles and doubles
        IF room_index % 10 < 5 THEN
            room_type := 'Single';
            room_capacity := 1;
        ELSIF room_index % 10 < 8 THEN
            room_type := 'Double';
            room_capacity := 2;
        ELSE
            room_type := 'Triple';
            room_capacity := 3;
        END IF;
    ELSIF building_name = 'Bilkent 76th Dormitory' THEN
        -- More doubles and triples
        IF room_index % 10 < 3 THEN
            room_type := 'Single';
            room_capacity := 1;
        ELSIF room_index % 10 < 7 THEN
            room_type := 'Double';
            room_capacity := 2;
        ELSE
            room_type := 'Triple';
            room_capacity := 3;
        END IF;
    ELSIF building_name = 'East Campus Residence' THEN
        -- More variety, including quads
        IF room_index % 12 < 2 THEN
            room_type := 'Single';
            room_capacity := 1;
        ELSIF room_index % 12 < 6 THEN
            room_type := 'Double';
            room_capacity := 2;
        ELSIF room_index % 12 < 10 THEN
            room_type := 'Triple';
            room_capacity := 3;
        ELSE
            room_type := 'Quad';
            room_capacity := 4;
        END IF;
    ELSIF building_name = 'Valley View Dormitory' THEN
        -- Mainly doubles
        IF room_index % 10 < 2 THEN
            room_type := 'Single';
            room_capacity := 1;
        ELSIF room_index % 10 < 8 THEN
            room_type := 'Double';
            room_capacity := 2;
        ELSE
            room_type := 'Triple';
            room_capacity := 3;
        END IF;
    ELSIF building_name = 'Highland Residence Hall' THEN
        -- Mix of all types
        IF room_index % 12 < 3 THEN
            room_type := 'Single';
            room_capacity := 1;
        ELSIF room_index % 12 < 7 THEN
            room_type := 'Double';
            room_capacity := 2;
        ELSIF room_index % 12 < 10 THEN
            room_type := 'Triple';
            room_capacity := 3;
        ELSE
            room_type := 'Quad';
            room_capacity := 4;
        END IF;
    ELSE
        -- Default distribution
        IF room_index % 10 < 4 THEN
            room_type := 'Double';
            room_capacity := 2;
        ELSE
            room_type := 'Single';
            room_capacity := 1;
        END IF;
    END IF;
    
    RETURN NEXT;
    RETURN;
END;
$$ LANGUAGE plpgsql;

-- Function to determine room size in square feet based on type
CREATE OR REPLACE FUNCTION determine_room_size(room_type TEXT)
RETURNS INTEGER AS $$
DECLARE
    size INTEGER;
BEGIN
    CASE room_type
        WHEN 'Single' THEN
            size := 120 + floor(random() * 30)::INTEGER; -- 120-150 sq ft
        WHEN 'Double' THEN
            size := 180 + floor(random() * 40)::INTEGER; -- 180-220 sq ft
        WHEN 'Triple' THEN
            size := 240 + floor(random() * 60)::INTEGER; -- 240-300 sq ft
        WHEN 'Quad' THEN
            size := 320 + floor(random() * 80)::INTEGER; -- 320-400 sq ft
        ELSE
            size := 150 + floor(random() * 50)::INTEGER; -- Default size
    END CASE;
    
    RETURN size;
END;
$$ LANGUAGE plpgsql;

-- Function to determine if a room should be on a quiet floor
CREATE OR REPLACE FUNCTION is_quiet_floor(building_name TEXT, floor_num INTEGER)
RETURNS BOOLEAN AS $$
BEGIN
    -- Define certain floors as quiet floors
    IF (building_name = 'Bilkent 50th Year Dormitory' AND floor_num = 4) OR
       (building_name = 'Bilkent 76th Dormitory' AND floor_num = 3) OR
       (building_name = 'East Campus Residence' AND floor_num = 5) OR
       (building_name = 'Valley View Dormitory' AND floor_num = 2) OR
       (building_name = 'Highland Residence Hall' AND floor_num = 3) THEN
        RETURN TRUE;
    ELSE
        RETURN FALSE;
    END IF;
END;
$$ LANGUAGE plpgsql;

-- Function to generate additional facilities based on room type and building
CREATE OR REPLACE FUNCTION generate_facilities(building_name TEXT, room_type TEXT)
RETURNS TEXT[] AS $$
DECLARE
    facilities TEXT[] := ARRAY['Wi-Fi', 'Power Outlets'];
BEGIN
    -- Add basic facilities based on room type
    IF room_type IN ('Triple', 'Quad') THEN
        facilities := facilities || ARRAY['Mini-fridge'];
    END IF;
    
    -- Add building-specific features
    IF building_name = 'Bilkent 50th Year Dormitory' THEN
        facilities := facilities || ARRAY['Study Lamp', 'Bulletin Board'];
    ELSIF building_name = 'Bilkent 76th Dormitory' THEN
        facilities := facilities || ARRAY['Bookshelf', 'Coat Rack'];
    ELSIF building_name = 'East Campus Residence' THEN
        facilities := facilities || ARRAY['Ceiling Fan', 'Extra Storage'];
        
        -- Add microwave to some rooms in East Campus
        IF random() < 0.4 THEN
            facilities := facilities || ARRAY['Microwave'];
        END IF;
    ELSIF building_name = 'Valley View Dormitory' THEN
        facilities := facilities || ARRAY['Valley View', 'Natural Lighting'];
    ELSIF building_name = 'Highland Residence Hall' THEN
        facilities := facilities || ARRAY['Modern Furniture', 'USB Charging Ports'];
    END IF;
    
    RETURN facilities;
END;
$$ LANGUAGE plpgsql;

-- Insert rooms for each building
DO $$
DECLARE
    building_record RECORD;
    floor_num INTEGER;
    rooms_per_floor INTEGER;
    room_index INTEGER;
    room_type TEXT;
    room_capacity INTEGER;
    room_id UUID;
    has_private_bath BOOLEAN;
    has_ac BOOLEAN;
    room_wing TEXT;
BEGIN
    -- For each building, create rooms on each floor
    FOR building_record IN SELECT id, name, floors FROM buildings ORDER BY name LOOP
        -- For each floor in this building
        FOR floor_num IN 1..building_record.floors LOOP
            -- Determine rooms per floor (varies by building)
            CASE building_record.name
                WHEN 'Bilkent 50th Year Dormitory' THEN rooms_per_floor := 20;
                WHEN 'Bilkent 76th Dormitory' THEN rooms_per_floor := 16;
                WHEN 'East Campus Residence' THEN rooms_per_floor := 24;
                WHEN 'Valley View Dormitory' THEN rooms_per_floor := 12;
                WHEN 'Highland Residence Hall' THEN rooms_per_floor := 18;
                ELSE rooms_per_floor := 15;
            END CASE;
            
            -- Create rooms on this floor
            FOR room_index IN 1..rooms_per_floor LOOP
                -- Determine room type and capacity
                SELECT t.room_type, t.room_capacity INTO room_type, room_capacity 
                FROM determine_room_type(building_record.name, room_index) t;
                
                -- Determine wing based on room index and building
                IF building_record.name = 'Bilkent 50th Year Dormitory' THEN
                    room_wing := CASE 
                        WHEN room_index <= rooms_per_floor/2 THEN 'A' 
                        ELSE 'B' 
                    END;
                ELSIF building_record.name = 'East Campus Residence' THEN
                    room_wing := CASE 
                        WHEN room_index % 3 = 0 THEN 'E' -- East wing
                        WHEN room_index % 3 = 1 THEN 'W' -- West wing
                        ELSE 'C' -- Center
                    END;
                ELSE
                    room_wing := NULL; -- Other buildings don't have wings
                END IF;
                
                -- Determine if room has private bathroom (more common in higher floors and larger rooms)
                has_private_bath := (floor_num >= building_record.floors - 1) OR 
                                   (room_type IN ('Triple', 'Quad')) OR 
                                   (random() < 0.2);
                
                -- Determine if room has AC (varies by building)
                has_ac := CASE 
                    WHEN building_record.name IN ('East Campus Residence', 'Highland Residence Hall') THEN TRUE
                    WHEN building_record.name = 'Bilkent 50th Year Dormitory' AND floor_num > 3 THEN TRUE
                    WHEN random() < 0.3 THEN TRUE
                    ELSE FALSE
                END;
                
                -- Insert room with computed attributes
                INSERT INTO rooms (
                    room_number,
                    building_id,
                    floor,
                    wing,
                    type,
                    capacity,
                    square_feet,
                    is_occupied,
                    is_quiet_floor,
                    has_private_bathroom,
                    has_air_conditioning,
                    has_heating,
                    has_window,
                    has_ethernet,
                    has_desk,
                    has_wardrobe,
                    has_refrigerator,
                    has_microwave,
                    additional_facilities
                ) VALUES (
                    generate_room_number(building_record.name, floor_num, room_index, room_wing),
                    building_record.id,
                    floor_num,
                    room_wing,
                    room_type,
                    room_capacity,
                    determine_room_size(room_type),
                    (random() < 0.4), -- 40% chance of being occupied
                    is_quiet_floor(building_record.name, floor_num),
                    has_private_bath,
                    has_ac,
                    TRUE, -- All rooms have heating
                    TRUE, -- All rooms have windows
                    TRUE, -- All rooms have ethernet
                    TRUE, -- All rooms have desks
                    TRUE, -- All rooms have wardrobes
                    (room_type IN ('Triple', 'Quad') OR random() < 0.3), -- Larger rooms and 30% of others have fridges
                    (building_record.name = 'East Campus Residence' AND random() < 0.2), -- Some East Campus rooms have microwaves
                    generate_facilities(building_record.name, room_type)
                );
            END LOOP;
        END LOOP;
    END LOOP;
END$$;

-- Clean up temporary functions
DROP FUNCTION IF EXISTS generate_room_number(TEXT, INTEGER, INTEGER, TEXT);
DROP FUNCTION IF EXISTS determine_room_type(TEXT, INTEGER);
DROP FUNCTION IF EXISTS determine_room_size(TEXT);
DROP FUNCTION IF EXISTS is_quiet_floor(TEXT, INTEGER);
DROP FUNCTION IF EXISTS generate_facilities(TEXT, TEXT);

-- Create views for easy access to room information
CREATE OR REPLACE VIEW room_details AS
SELECT 
    r.id,
    r.room_number,
    b.name AS building_name,
    r.floor,
    r.wing,
    r.type,
    r.capacity,
    r.square_feet,
    r.is_occupied,
    r.is_quiet_floor,
    r.has_private_bathroom,
    r.has_air_conditioning,
    r.has_refrigerator,
    r.has_microwave,
    r.additional_facilities,
    r.created_at,
    r.updated_at
FROM 
    rooms r
JOIN 
    buildings b ON r.building_id = b.id;

-- Update any existing student/room assignments to link to valid rooms
-- Fixed: Replaced LIMIT with a proper subquery approach for PostgreSQL
UPDATE students s
SET room_number = r.room_number,
    building_name = b.name,
    floor = r.floor
FROM rooms r
JOIN buildings b ON r.building_id = b.id
WHERE s.room_number IS NULL 
  AND r.is_occupied = TRUE
  AND r.id = (SELECT r2.id FROM rooms r2 
              JOIN buildings b2 ON r2.building_id = b2.id
              WHERE r2.is_occupied = TRUE
              LIMIT 1);

-- Count rooms per building
SELECT 
    b.name AS building_name, 
    COUNT(r.id) AS total_rooms,
    SUM(CASE WHEN r.is_occupied THEN 1 ELSE 0 END) AS occupied_rooms,
    SUM(CASE WHEN r.type = 'Single' THEN 1 ELSE 0 END) AS single_rooms,
    SUM(CASE WHEN r.type = 'Double' THEN 1 ELSE 0 END) AS double_rooms,
    SUM(CASE WHEN r.type = 'Triple' THEN 1 ELSE 0 END) AS triple_rooms,
    SUM(CASE WHEN r.type = 'Quad' THEN 1 ELSE 0 END) AS quad_rooms
FROM 
    rooms r
JOIN 
    buildings b ON r.building_id = b.id
GROUP BY 
    b.name
ORDER BY 
    b.name;
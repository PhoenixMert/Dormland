-- Create a maintenance_requests table for storing student maintenance reports
CREATE TABLE IF NOT EXISTS maintenance_requests (
  id UUID DEFAULT gen_random_uuid() PRIMARY KEY,
  student_id UUID REFERENCES students(id) NOT NULL,
  room_id UUID REFERENCES rooms(id),
  building_id UUID REFERENCES buildings(id),
  request_type TEXT NOT NULL,
  description TEXT NOT NULL,
  location TEXT NOT NULL,
  status TEXT NOT NULL DEFAULT 'Pending',
  priority TEXT NOT NULL DEFAULT 'Medium',
  submitted_at TIMESTAMPTZ DEFAULT now() NOT NULL,
  updated_at TIMESTAMPTZ,
  scheduled_date DATE,
  assigned_to TEXT,
  notes TEXT,
  images TEXT[] -- Array of image URLs if you want to support attachments
);

-- Create an index for faster queries by student
CREATE INDEX IF NOT EXISTS maintenance_requests_student_id_idx ON maintenance_requests(student_id);

-- Create an index for filtering by status
CREATE INDEX IF NOT EXISTS maintenance_requests_status_idx ON maintenance_requests(status);

-- Create an index for filtering by building
CREATE INDEX IF NOT EXISTS maintenance_requests_building_id_idx ON maintenance_requests(building_id);

-- Add RLS (Row Level Security) policies
ALTER TABLE maintenance_requests ENABLE ROW LEVEL SECURITY;

-- Allow students to view their own maintenance requests only
CREATE POLICY student_select_own_requests 
  ON maintenance_requests 
  FOR SELECT 
  USING (auth.uid()::uuid = student_id);

-- Allow students to insert their own maintenance requests
CREATE POLICY student_insert_own_requests 
  ON maintenance_requests 
  FOR INSERT 
  WITH CHECK (auth.uid()::uuid = student_id);

-- Allow admins to see all maintenance requests
CREATE POLICY admin_select_all_requests 
  ON maintenance_requests 
  FOR SELECT 
  USING (auth.role()::text = 'admin');

-- Allow admins to update any maintenance request
CREATE POLICY admin_update_all_requests 
  ON maintenance_requests 
  FOR UPDATE 
  USING (auth.role()::text = 'admin');

# Database Setup Guide

This directory contains all database-related files for the DormLand application. The database uses PostgreSQL with Supabase for cloud hosting.

## Directory Structure

```
database/
├── schema/           # Database schema creation scripts
├── data/             # Data insertion and update scripts
└── README.md         # This file
```

## Database Setup Instructions

### 1. Prerequisites
- PostgreSQL database (local or Supabase)
- Database admin access
- SQL client (pgAdmin, DBeaver, or psql)

### 2. Run the scripts in this order

1. `data/rearrange_buildings.sql` - creates `buildings` and `facilities` and fills them. It clears both tables first.
2. `schema/create_rooms_table.sql` - creates `rooms` and fills it for the five buildings
3. `schema/create_maintenance_table.sql` - creates `maintenance_requests`. It needs a `students` table.
4. `schema/create_facility_time_slots.sql` - creates `facility_time_slots`
5. `schema/add_room_columns.sql` - adds room columns to `students`

`data/insert_dorms_facilities.sql` is an alternative seed for step 1 with generated IDs. Do not run both.

### 3. Not in this repository

These were created directly in the Supabase dashboard during the course. That project has since been deleted, so their exact definitions are lost. `demo/server.py` shows the columns and calls the app relies on.

- Tables: `students`, `student_preferences`, `reservations`
- Functions: `create_reservation`, `cancel_reservation`, `get_available_time_slots`

## Database Schema Overview

### Core Tables

#### Students
- User authentication and profile information
- Room assignments and preferences
- Contact information

#### Rooms
- Room details (number, capacity, building)
- Occupancy status
- Room features and amenities

#### Buildings
- Dormitory building information
- Location and capacity details

#### Maintenance Requests
- Request tracking and status
- Assignment to staff members
- Resolution history

#### Facilities
- Common area definitions
- Capacity and availability
- Equipment and features

#### Reservations
- Facility booking system
- Time slot management
- User booking history

### Key Relationships

- Students ↔ Rooms (many-to-one)
- Students ↔ Maintenance Requests (one-to-many)
- Students ↔ Reservations (one-to-many)
- Rooms ↔ Buildings (many-to-one)
- Facilities ↔ Reservations (one-to-many)

## Configuration

### Database Connection

The application talks to Supabase over its REST API. Set `SUPABASE_URL` and
`SUPABASE_ANON_KEY` as environment variables; see `.env.example` in the
repository root. Never put the database password or the service role key in
the client.

### Supabase Setup
If using Supabase:
1. Create a new project at https://supabase.com
2. Get your database URL from the project settings
3. Configure Row Level Security (RLS) for data protection
4. Set up appropriate policies for different user roles

## Security Considerations

- Enable Row Level Security (RLS) on all tables
- Create appropriate policies for student, staff, and admin access
- Use environment variables for database credentials
- Implement proper authentication and authorization

## Maintenance

### Regular Tasks
- Monitor database performance
- Clean up old maintenance requests
- Archive completed reservations
- Update facility information as needed

### Backup Strategy
- Regular automated backups
- Test restoration procedures
- Store backups securely

## Troubleshooting

### Common Issues
1. **Connection Failed**: Check database URL and credentials
2. **Permission Denied**: Verify user privileges and RLS policies
3. **Schema Errors**: Ensure scripts are run in the correct order
4. **Data Conflicts**: Check for duplicate entries or constraint violations

### Performance Tips
- Add indexes on frequently queried columns
- Monitor slow queries
- Consider partitioning for large tables
- Regular VACUUM and ANALYZE operations

## Development Notes

This database schema was designed with the following principles:
- Normalization to reduce redundancy
- Referential integrity with foreign keys
- Flexible preference system for room matching
- Audit trail for maintenance requests
- Scalable facility reservation system
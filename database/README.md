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

### 2. Schema Creation (Execute in Order)

Run these scripts in the following order to create the database schema:

1. **create_rooms_table.sql** - Creates the main rooms and buildings tables
2. **create_maintenance_table.sql** - Creates maintenance request tracking tables
3. **create_facility_time_slots.sql** - Creates facility reservation system tables
4. **add_room_columns.sql** - Adds additional columns to existing tables

### 3. Sample Data Insertion

After creating the schema, populate the database with sample data:

1. **insert_dorms_facilities.sql** - Inserts dormitory buildings and facilities
2. **sample_facilities.sql** - Adds sample facility data
3. **src/main/resources/db/insert_facilities.sql** - Additional facility data
4. **rearrange_buildings.sql** - Reorganizes building data (if needed)
5. **update_facilities.sql** - Updates facility information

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
Update your application configuration with your database credentials:

```properties
# Example configuration (do not commit real credentials)
db.url=jdbc:postgresql://your-host:5432/your-database
db.username=your-username
db.password=your-password
```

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
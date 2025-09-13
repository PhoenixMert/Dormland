# 🏠 DormLand - University Dormitory Management System

**DormLand** is a comprehensive desktop dormitory management system built with JavaFX and PostgreSQL. This application was developed as a second-semester project at Bilkent University, providing a complete solution for managing student accommodations, maintenance requests, facility reservations, and inter-student communication.

## 🎯 Project Overview

DormLand streamlines dormitory operations with three distinct user roles, each with tailored interfaces and functionalities. The system implements intelligent room matching based on student preferences, comprehensive maintenance tracking, and facility booking capabilities.

## ✨ Features

### 👨‍🎓 Student Portal
- **Account Management**: Secure signup/login with university email validation
- **Preference-Based Room Selection**: Set personal preferences for lifestyle, study habits, sleep schedule, and social preferences
- **Smart Room Matching**: Algorithm matches students with compatible roommates based on preferences
- **Room Browsing**: View available rooms across different dormitory buildings with detailed information
- **Maintenance Requests**: Submit and track maintenance requests with status updates
- **Facility Reservations**: Book common areas like study rooms, gyms, and recreational facilities
- **Messaging System**: Communicate with roommates and dorm community
- **Profile Management**: Update personal information and preferences

### 👷‍♂️ Staff Interface
- **Maintenance Management**: View, assign, and update maintenance request statuses
- **Resident Overview**: Access resident information and room assignments
- **Request Tracking**: Add notes and updates to maintenance requests
- **Status Management**: Update request progress from open to completed

### 👨‍💼 Admin Dashboard
- **Comprehensive Resident Management**: View all students with detailed information
- **Advanced Maintenance Oversight**: Complete maintenance request management with filtering
- **System Administration**: Manage dormitory settings and configurations
- **Facility Management**: Oversee facility usage and reservations
- **Messaging Oversight**: Monitor communication within the dormitory system

## 🛠 Tech Stack

- **Frontend**: JavaFX 21 with FXML for modern, responsive UI
- **Backend**: Java 17 with Maven for dependency management
- **Database**: PostgreSQL (hosted on Supabase) with Row Level Security (RLS)
- **Architecture**: MVC pattern with separation of concerns
- **Build Tool**: Maven 3.x
- **Styling**: CSS for custom UI theming

## 📋 Prerequisites

- **Java Development Kit (JDK) 17** or higher
- **Maven 3.6+** for dependency management and building
- **PostgreSQL Database** (Supabase recommended for cloud hosting)
- **Internet connection** for database connectivity

## 🚀 Installation & Setup

### 1. Clone the Repository
```bash
git clone https://github.com/yourusername/dormland.git
cd dormland
```

### 2. Database Setup
1. Create a PostgreSQL database (or use Supabase)
2. Run the SQL scripts in the following order:
   ```bash
   # Navigate to the project directory
   # Execute SQL scripts in your database:
   # - create_rooms_table.sql
   # - create_maintenance_table.sql
   # - create_facility_time_slots.sql
   # - insert_dorms_facilities.sql
   # - src/main/resources/db/insert_facilities.sql
   ```

### 3. Build the Application
```bash
mvn clean compile
```

### 4. Run the Application
```bash
# Option 1: Using Maven
mvn javafx:run

# Option 2: Build and run JAR (after mvn clean package)
java -jar target/dormland-app-1.0-SNAPSHOT-jar-with-dependencies.jar
```

## 🔑 Default Test Accounts

| Role    | Email/Username | Password |
|---------|---------------|----------|
| **Student** | `demiralp.demir@ug.bilkent.edu.tr` | `0987654321` |
| **Staff** | Any email ending with `@staff.bilkent.edu.tr` | `1234` |
| **Admin** | Use staff credentials with admin privileges | - |

## 🏗 Project Structure

```
dormland/
├── src/main/java/com/dormland/
│   ├── MainApp.java              # Application entry point
│   ├── controller/               # JavaFX controllers
│   ├── model/                    # Data models and entities
│   └── service/                  # Business logic and database services
├── src/main/resources/
│   ├── fxml/                     # JavaFX FXML layouts
│   ├── styles/                   # CSS stylesheets
│   ├── images/                   # Application icons and images
│   └── db/                       # Database scripts
├── SQL files/                    # Database schema and data scripts
└── pom.xml                       # Maven configuration
```

## 🎨 Application Screenshots

*[Screenshots would be added here showcasing different interfaces]*

## 🔧 Key Components

### Smart Room Matching Algorithm
The system implements an intelligent matching algorithm that considers:
- Study habits (quiet vs. collaborative)
- Sleep schedules (early bird vs. night owl)
- Social preferences (social vs. private)
- Cleanliness standards
- Lifestyle choices (smoking, alcohol, music preferences)

### Maintenance Request System
- Real-time status tracking
- Priority-based assignment
- Staff workflow management
- Automated notifications

### Facility Reservation System
- Time slot-based booking
- Conflict prevention
- Capacity management
- Booking history tracking

## 🤝 Contributing

This project was developed as an academic exercise. If you'd like to contribute or use it as a reference:

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Submit a pull request

## 📝 License

This project is open source and available under the [MIT License](LICENSE).

## 👨‍💻 Developer

**Tuğrul Mert**  
Computer Science Student, Bilkent University  
*Second Semester, First Year Project*

## 🎓 Academic Context

This project was developed during the second semester of the first year in the Computer Science program at Bilkent University. It demonstrates:
- Object-oriented programming principles
- GUI development with JavaFX
- Database design and integration
- Software architecture patterns
- User experience design

## 📞 Support

For questions about this project or academic inquiries, please open an issue in the GitHub repository.


## Project Structure

```
DormLand/                         # JavaFX application sources
  src/main/java/com/dormland      # Controllers, models, services
  src/main/resources/fxml         # UI layouts
  src/main/resources/db           # SQL seed scripts
  src/main/resources/styles       # CSS styles

*.sql                             # Database schema & migration scripts
pom.xml                           # Maven build configuration
```




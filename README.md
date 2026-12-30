# DormLand

[![CI](https://github.com/PhoenixMert/Dormland/actions/workflows/ci.yml/badge.svg)](https://github.com/PhoenixMert/Dormland/actions/workflows/ci.yml)

A desktop app for running a university dormitory. Students pick a room, book shared facilities and report things that are broken; staff see the requests and residents in their own dashboard.

We built it as a team of four for CS102 (Algorithms and Programming II) at Bilkent University in spring 2025.

![Student dashboard](docs/dashboard.png)

| Choosing a building | Staff view of maintenance requests |
|---|---|
| ![Room selection](docs/rooms.png) | ![Maintenance requests](docs/admin-maintenance.png) |

<sub>Screenshots use sample data.</sub>

## What it does

**Students**
- Sign up and log in with an email address
- Fill in a lifestyle profile: study habits, sleep schedule, cleanliness, guests and more
- Browse rooms by building and choose one
- Reserve study rooms and other facilities by time slot
- Send maintenance requests and follow their status

**Staff**
- Review and update maintenance requests
- Look up residents and their rooms
- See an overview of the dormitory on a dashboard

## Built with

Java 17, JavaFX 21 (FXML + CSS), Supabase (PostgreSQL, Auth, REST API), Jackson, Maven, JUnit 5

## Running it

You need JDK 17+, Maven and a [Supabase](https://supabase.com) project.

1. Set up the database as described in [`database/README.md`](database/README.md).
2. Set the environment variables listed in [`.env.example`](.env.example):

   ```bash
   export SUPABASE_URL=https://your-project.supabase.co
   export SUPABASE_ANON_KEY=your-anon-key
   export DORMLAND_STAFF_PASSWORD=choose-one
   ```

3. Start the app:

   ```bash
   mvn javafx:run
   ```

Run the tests with `mvn test`.

## How the code is organised

```
src/main/java/com/dormland/
  controller/   one controller per screen
  model/        Student, Room, Preferences, Reservation, ...
  service/      calls to the Supabase REST and Auth APIs
  config/       settings read from environment variables
src/main/resources/
  fxml/         screen layouts
  styles/       stylesheets
database/       schema and seed scripts
```

`Preferences.calculateCompatibilityScore` compares two lifestyle profiles and returns a score from 0 to 100. Sleep schedule and study habits weigh the most, and questions either person left blank are ignored.

## Known limits

- The database scripts are incomplete: `students`, `student_preferences`, `reservations` and three functions were created in the Supabase dashboard. See [`database/README.md`](database/README.md).
- This was a course project and is not hardened for real use. Staff login is a shared password checked in the client.
- The compatibility score is calculated in the model but is not shown on the room screen yet.

## License

[MIT](LICENSE)

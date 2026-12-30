# DormLand

[![CI](https://github.com/PhoenixMert/Dormland/actions/workflows/ci.yml/badge.svg)](https://github.com/PhoenixMert/Dormland/actions/workflows/ci.yml)

A desktop app for running a university dormitory. Students pick a room, book shared facilities and report things that are broken; staff see the requests and residents in their own dashboard.

We built it as a team of four for CS102 (Algorithms and Programming II) at Bilkent University in spring 2025. The project is finished; I keep it here as a record of that work.

![Student dashboard](docs/dashboard.png)

| Choosing a room | Staff view of maintenance requests |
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

You need JDK 17+, Maven and Python 3. The original Supabase project has been shut down, so the repository includes a small demo backend with sample data. It keeps everything in memory and needs no account.

1. Start the demo backend:

   ```bash
   python3 demo/server.py
   ```

2. In a second terminal, start the app:

   ```bash
   export DORMLAND_STAFF_PASSWORD=demo
   mvn javafx:run
   ```

3. Log in:

   | Role | Email | Password |
   |---|---|---|
   | Student | `demo@example.com` | anything |
   | Staff (use the "Admin Login" link) | any address ending in `@staff.bilkent.edu.tr` | `demo` |

To use your own Supabase project instead, follow [`database/README.md`](database/README.md) and set the variables in [`.env.example`](.env.example).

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
demo/           in-memory backend with sample data
```

`Preferences.calculateCompatibilityScore` compares two lifestyle profiles and returns a score from 0 to 100. Sleep schedule and study habits weigh the most, and questions either person left blank are ignored.

## Known limits

- This was a first-year course project and is not hardened for real use. Staff login is a shared password checked in the client.
- When a room has no real residents, the room screen fills it with generated roommates and random match ratings. `calculateCompatibilityScore` is implemented and tested but not connected to that screen.
- The database scripts are incomplete. Some tables and functions existed only in the Supabase dashboard; see [`database/README.md`](database/README.md).

## License

[MIT](LICENSE)

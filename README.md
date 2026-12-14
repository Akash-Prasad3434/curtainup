# Curtainup

A movie ticket booking web app: browse movies and showtimes by city, pick seats on a live seat map, and manage bookings. Includes an admin area for managing the catalogue.

**Stack:** Java 21 · Spring Boot 4 · Spring Security (JWT) · Spring Data JPA · MySQL 8 · plain HTML, CSS and JavaScript

## Features
- Browse movies, theaters and shows by city, with search
- Seat selection with a live availability map (Regular / Premium / VIP)
- Register and log in (BCrypt-hashed passwords, JWT tokens)
- Book seats and cancel bookings; users can only see their own bookings
- Seats can't be double-booked (the show is locked while a booking is processed)
- Admin page to add and edit cities, movies, theaters, screens, seats and shows

## Project structure
```
BMS/
├── pom.xml
├── src/main/java/com/cfs/BMS/   controller · service · repository · entity · dto · config · exception
├── src/main/resources/          application.properties · BMS.sql (sample data)
└── UI/UI/                       index.html · pages/ · css/ · js/
```

## Getting started

**You need:** Java 21, MySQL 8, and any static file server for the UI (VS Code *Live Server* works well).

1. **Create your local settings.** Copy `src/main/resources/local.properties.example` to `src/main/resources/local.properties` and fill in your MySQL password and a JWT secret. This file is git-ignored.
2. **Start MySQL**, then run the backend:
   ```bash
   ./mvnw spring-boot:run        # Windows: mvnw.cmd spring-boot:run
   ```
   On first start it creates the `BMS` database and all tables. The API is at `http://localhost:8080`.
3. **Load the sample data.** Run `src/main/resources/BMS.sql` in MySQL Workbench (or the `mysql` command line). It adds cities, movies, theaters, screens, seats, shows and four demo users.
4. **Open the UI.** Serve the `UI/UI` folder (for example, right-click `index.html` → *Open with Live Server*). Open it through a server, not by double-clicking the file.

### Demo accounts
The sample users are `rahul@example.com`, `priya@example.com`, `amit@example.com` and `sneha@example.com`, all with the password `pass123`. These are for local demos only.

### Becoming an admin
Nobody is an admin by default. Log in once, then promote an account in MySQL and log in again:
```sql
USE bms;
UPDATE users SET role = 'ADMIN' WHERE id = 1;
```
The **Admin** link then appears in the navigation bar.

### Keeping demo shows bookable
The sample shows have fixed dates, and shows that have already started can't be booked. For a demo database you can have MySQL move them to tomorrow every night:
```sql
USE bms;
CREATE EVENT refresh_demo_shows
ON SCHEDULE EVERY 1 DAY
STARTS (CURDATE() + INTERVAL 1 DAY + INTERVAL 5 MINUTE)
DO UPDATE shows SET show_date = CURDATE() + INTERVAL 1 DAY WHERE id > 0 AND show_date <= CURDATE();
```
Don't use this on real data. Alternatively set `bms.booking.block-past-shows=false` in `local.properties` to disable the check.

## API overview
| Access | Endpoints |
|---|---|
| Public | `POST /api/users/register`, `POST /api/users/login`; `GET` on `/api/movies`, `/api/cities`, `/api/theaters`, `/api/screens`, `/api/seats`, `/api/shows`; `GET /api/bookings/show/{id}/available-seats` |
| Logged in | `POST /api/bookings`, `GET /api/bookings/{id}`, `GET /api/bookings/user/{userId}`, `PUT /api/bookings/{id}/cancel`, `GET /api/users/{id}` (own data only) |
| Admin | `POST`/`PUT`/`DELETE` on the catalogue endpoints above, and `GET /api/users` |

Send the token from login as `Authorization: Bearer <token>`.

## Security notes
- Passwords are hashed with BCrypt and never returned by the API.
- Secrets live in `local.properties` or environment variables, not in Git.
- Known limitations: no login rate limiting, no HTTPS configuration, tokens live in browser `localStorage` and can't be revoked before they expire (2 hours by default), and there is no payment step.

## Troubleshooting
- **`Could not resolve placeholder 'DB_PASSWORD'`**: create `local.properties` (step 1) or set the `DB_PASSWORD` environment variable.
- **`Access denied for user 'root'`**: the password in `local.properties` doesn't match your MySQL password.
- **No movies on the site**: you haven't run `BMS.sql` yet, or Workbench is connected to a different MySQL server than the app.
- **"This show has already started"**: the show dates are in the past; see *Keeping demo shows bookable*.
- **Red errors in IntelliJ on getters/builders**: install the Lombok plugin and enable annotation processing.

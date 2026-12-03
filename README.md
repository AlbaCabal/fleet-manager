# Fleet Manager

JavaFX desktop application to manage a company vehicle fleet: employees book vehicles, administrators manage vehicles, employees, reservations and incidents, and affected employees are notified automatically when a vehicle breaks down.

Built as the first-year intermodular project of the *Web Application Development* (DAW) programme.

## Features

| Role | What they can do |
|---|---|
| Employee | View their profile, search vehicles available by office and dates, book a vehicle, see and update their reservations, read/delete notifications |
| Administrator | Everything above plus CRUD for vehicles, employees, reservations (edit/delete) and incidents |

Business rules worth knowing:

- A vehicle cannot be booked twice for overlapping dates, nor while it is *Out of Service*.
- Opening an incident puts the vehicle *Out of Service*, **cancels the pending/active reservations that overlap it and notifies their owners**. Closing the incident (setting its end date) puts the vehicle back in service.
- Passwords are stored as salted PBKDF2 hashes (JDK only, no extra dependency).

## Tech stack

Java 17 · JavaFX 17 (FXML + CSS) · MySQL 8 / JDBC · Maven · JUnit 5

Architecture: **MVC** with a service layer — `controller` (JavaFX controllers) → `service` (validation and business rules) → `database` (DAOs, plain JDBC with prepared statements) → `model`.

## Getting started

1. **Database** (MySQL 8+):
   ```bash
   mysql -u root -p < database/schema.sql
   mysql -u root -p < database/seed.sql
   ```
2. **Configuration**: copy `src/main/resources/config.properties.example` to `src/main/resources/config.properties` and set your host, user and password (the file is git-ignored).
3. **Run**:
   ```bash
   ./mvnw javafx:run
   ```

Demo accounts (from `seed.sql`): `alice` / `admin123` (administrator), `bob` / `employee123` (employee).

To create the hash for another password: `java -cp target/classes com.company.util.PasswordHasher <password>`.

## Tests

```bash
./mvnw test                  # unit tests, no database needed
./mvnw test -Pintegration    # also runs DAO/service tests against a real MySQL (schema + seed loaded)
```

## Project layout

```
src/main/java/com/company/{controller,service,database,model,util}
src/main/resources/com/company/   FXML views and css/app.css
database/                          schema.sql and seed.sql
docs/                              ER diagram, use cases, class diagram
```

## Possible improvements

- Replace the single shared JDBC connection with a connection pool.
- Let administrators manage users, roles, offices and job positions from the UI (the DAOs already exist).
- Update vehicle status automatically when reservations start and end.
- Pagination/server-side filtering instead of loading whole tables.

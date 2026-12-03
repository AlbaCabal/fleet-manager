# Fleet Manager – design documentation

All diagrams are written in [Mermaid](https://mermaid.js.org/), so GitHub renders them directly and they live in the repository as plain text (easy to diff and update together with the code).

- [1. Use cases](#1-use-cases)
- [2. Entity–relationship model](#2-entityrelationship-model)
- [3. Application architecture](#3-application-architecture)
- [4. Domain classes](#4-domain-classes)
- [5. Key flow: registering an incident](#5-key-flow-registering-an-incident)
- [6. Status lifecycles](#6-status-lifecycles)
- [7. Business rules](#7-business-rules)

## 1. Use cases

Two roles exist. An **Administrator** can also switch to the employee view, so they can do everything an **Employee** can.

```mermaid
flowchart LR
    emp([Employee])
    adm([Administrator])
    adm -. "can also do everything an employee does" .-> emp

    subgraph Employee features
        login[Log in]
        profile[View own profile]
        search[Search available vehicles<br/>by office and dates]
        book[Book a vehicle]
        validate[Validate dates]
        overlap[Check overlapping bookings]
        myres[View / update own reservations]
        notif[Read, mark as read and delete notifications]
    end

    subgraph Administrator features
        mgEmp[Manage employees<br/>create, edit, delete]
        mgVeh[Manage vehicles<br/>create, edit, delete]
        mgRes[Manage reservations<br/>edit, delete]
        mgInc[Manage incidents<br/>create, edit, delete]
        regInc[Register incident]
        outOfService[Mark vehicle out of service]
        cancel[Cancel affected reservations]
        notify[Notify affected employees]
        close[Close incident]
        release[Release the vehicle]
    end

    emp --> profile & search & book & myres & notif
    adm --> mgEmp & mgVeh & mgRes & mgInc

    book -- include --> validate
    validate -- include --> overlap
    mgInc -- include --> regInc
    regInc -- include --> outOfService
    regInc -- include --> cancel
    cancel -- include --> notify
    mgInc -- include --> close
    close -- include --> release

    profile & search & book & myres & notif & mgEmp & mgVeh & mgRes & mgInc -. require .-> login
```

## 2. Entity–relationship model

The model has 12 tables. `vehicle`, `incident`, `reservation` and `notification` were designed by the author from scratch; the company/HR/user tables (`company`, `office`, `department`, `job_category`, `job_position`, `employee`, `role`, `user`) follow the base design provided by the course and were implemented by the author.

Solid lines are foreign keys. Dashed lines are *soft references*: `notification` stores the ids of the incident, employee and reservation it refers to, with indexes but no foreign keys, so notifications remain as a history even if the original rows are deleted.

```mermaid
erDiagram
    company ||--o{ office : has
    company ||--o{ department : has
    company ||--o{ job_category : defines
    office ||--o{ job_position : hosts
    department ||--o{ job_position : groups
    job_category ||--o{ job_position : classifies
    job_position ||--o{ employee : "current position"
    job_category ||--o{ employee : "current category"
    employee ||--o{ user : "logs in as"
    role ||--o{ user : grants
    office ||--o{ vehicle : "is parked at"
    vehicle ||--o{ incident : suffers
    vehicle ||--o{ reservation : "is booked in"
    employee ||--o{ reservation : makes
    incident ||..o{ notification : "triggers (soft ref)"
    reservation ||..o{ notification : "concerns (soft ref)"
    employee ||..o{ notification : "receives (soft ref)"

    company {
        bigint id PK
        varchar legal_name
        varchar trade_name
        varchar legal_form
        varchar tax_id UK
        varchar tax_address
    }
    office {
        bigint id PK
        bigint company_id FK
        varchar type
        varchar contact_email
        varchar city
    }
    department {
        bigint id PK
        bigint company_id FK
        varchar code
        varchar name
    }
    job_category {
        bigint id PK
        bigint company_id FK
        varchar agreement
        varchar professional_group
        varchar level
    }
    job_position {
        bigint id PK
        bigint office_id FK
        bigint department_id FK
        bigint job_category_reference FK
        varchar name
        boolean active
    }
    employee {
        bigint id PK
        bigint current_position_id FK
        bigint current_category_id FK
        varchar national_id UK
        varchar first_name
        varchar corporate_email UK
        date start_date
        date end_date
        varchar employment_status
    }
    role {
        bigint id PK
        varchar name UK
    }
    user {
        bigint id PK
        bigint employee_id FK
        bigint role_id FK
        varchar username UK
        varchar password_hash
        boolean active
    }
    vehicle {
        char license_plate PK
        varchar model
        int kilometers
        int seats
        enum fuel_type
        enum availability
        enum transmission_type
        bigint office_id FK
    }
    incident {
        int id PK
        char vehicle_license_plate FK
        enum type
        decimal cost
        date start_date
        date end_date
        date expected_end_date
    }
    reservation {
        int id PK
        char vehicle_license_plate FK
        bigint employee_id FK
        date start_date
        date end_date
        int distance_traveled
        enum status
    }
    notification {
        int id PK
        int incident_id
        bigint employee_id
        int reservation_id
        date date
        boolean is_read
        text comment
    }
```

Design decisions for the tables designed from scratch:

- **`vehicle.license_plate` is the primary key** (`CHAR(7)`, Spanish format: 4 digits + 3 consonants, no vowels, no Ñ, no Q). It is a natural, unique identifier.
- **`ENUM` columns** (`fuel_type`, `availability`, `transmission_type`, `incident.type`, `reservation.status`) because the sets of values are closed; the application validates the same values.
- **`incident.end_date` is nullable**: an incident without end date is *open*. `expected_end_date` is the estimate used to decide which reservations are affected.
- **`incident.cost` is `DECIMAL(10,2)`**, never a floating-point type, because it is money.
- **`reservation.status`** (`Pending`, `Active`, `Completed`, `Cancelled`) defaults to `Pending`; only pending and active reservations can be affected by an incident.
- **`user.password_hash`** stores a salted PBKDF2 hash (see `PasswordHasher`), never the password.

## 3. Application architecture

Layered MVC. Each layer only talks to the one below it; controllers never touch JDBC and DAOs never contain business rules.

```mermaid
flowchart TD
    subgraph View["View (FXML + CSS)"]
        fxml["login, menu-admin / menu-user,<br/>vehicle-*, reservation-*, incident-admin,<br/>employee-*, notification-user, modal-*"]
    end
    subgraph Controller["Controller (JavaFX)"]
        ctl["LoginController, MenuController, SessionManager,<br/>Vehicle*/Reservation*/Incident*/Employee*/<br/>NotificationController"]
    end
    subgraph Service["Service (validation + business rules)"]
        vs[VehicleService]
        rs[ReservationService]
        is[IncidentService]
        es[EmployeeService]
        ns[NotificationService]
    end
    subgraph DAO["DAO (JDBC, prepared statements)"]
        dao["GenericDAO&lt;T, K&gt; implemented by<br/>Vehicle, Reservation, Incident, Notification,<br/>Employee, User, Role, Office, JobPosition,<br/>JobCategory, Department, Company DAO"]
    end
    db[("MySQL")]

    fxml --> ctl --> vs & rs & is & es & ns
    rs --> vs
    rs --> es
    is --> vs
    is --> rs
    vs & rs & is & es & ns --> dao
    dao -- "DatabaseConnection (singleton)" --> db
```

Services receive their DAOs through the constructor (the no-argument constructor wires the real ones). That is what lets `BusinessRulesTest` run the business rules against in-memory DAOs without a database.

## 4. Domain classes

Associations are by id (`Reservation.licensePlate`, `Reservation.employeeId`, …), mirroring the foreign keys, not by object reference.

```mermaid
classDiagram
    class Vehicle {
        -String licensePlate
        -String model
        -int kilometers
        -int seats
        -String fuelType
        -String availability
        -String transmissionType
        -long officeId
    }
    class Incident {
        -int id
        -String vehicleLicensePlate
        -String type
        -BigDecimal cost
        -String description
        -LocalDate startDate
        -LocalDate endDate
        -LocalDate expectedEndDate
    }
    class Reservation {
        -long id
        -String licensePlate
        -long employeeId
        -LocalDate startDate
        -LocalDate endDate
        -int kilometersTraveled
        -String purpose
        -String status
    }
    class Notification {
        -int id
        -int idIncident
        -long employeeId
        -int reservationId
        -LocalDate date
        -boolean read
        -String comment
    }
    class Employee {
        -long id
        -String nationalId
        -String name
        -String surnames
        -String corporateEmail
        -long currentPositionId
        -long currentCategoryId
        -LocalDate startDate
        -LocalDate endDate
        -String employmentStatus
    }
    class User {
        -long id
        -long employeeId
        -String username
        -String passwordHash
        -boolean active
        -long roleId
    }
    class Role {
        -long id
        -String name
    }

    Vehicle "1" --> "0..*" Incident : has
    Vehicle "1" --> "0..*" Reservation : is booked in
    Employee "1" --> "0..*" Reservation : makes
    Employee "1" --> "0..*" User : logs in as
    Role "1" --> "0..*" User : grants
    Incident "1" ..> "0..*" Notification : triggers
    Reservation "1" ..> "0..*" Notification : concerns
    Employee "1" ..> "0..*" Notification : receives
```

(`Company`, `Office`, `Department`, `JobCategory` and `JobPosition` complete the organisation structure; see the ER diagram.)

## 5. Key flow: registering an incident

This is the most important business rule of the application.

```mermaid
sequenceDiagram
    actor Admin
    participant UI as IncidentModalController
    participant IS as IncidentService
    participant VS as VehicleService
    participant RS as ReservationService
    participant ND as NotificationDAO
    actor Emp as Affected employee

    Admin->>UI: Save new incident
    UI->>IS: createIncident(incident)
    IS->>IS: validateIncident (plate exists, type, dates, cost)
    IS->>IS: insert incident
    alt incident is open (no end date)
        IS->>VS: markOutOfService(plate)
        IS->>RS: getAll()
        Note over IS: collect pending/active reservations<br/>of that vehicle overlapping the incident<br/>(collected BEFORE cancelling)
        loop each affected reservation
            IS->>RS: updateReservation(status = Cancelled)
            IS->>ND: insert notification
        end
    end
    IS-->>UI: null (ok) or error message
    Emp->>Emp: sees the notification in "Notifications"
```

Closing an incident (setting its end date, from the edit dialog) puts the vehicle back in service unless it still has another open incident.

## 6. Status lifecycles

```mermaid
stateDiagram-v2
    direction LR
    state "Reservation" as R {
        [*] --> Pending
        Pending --> Active
        Active --> Completed : kilometres > 0
        Pending --> Cancelled
        Active --> Cancelled
        Completed --> [*]
        Cancelled --> [*]
    }
```

```mermaid
stateDiagram-v2
    direction LR
    state "Vehicle availability" as V {
        [*] --> Available
        Available --> OutOfService : incident opened
        Reserved --> OutOfService : incident opened
        OutOfService --> Available : incident closed
        OutOfService --> Reserved : incident closed and booked today
    }
```

Reservation status is changed by the administrator (and automatically to `Cancelled` by an incident). The `Reserved` vehicle status is currently only set when an incident is closed on a vehicle that has a booking that day; making reservations drive the vehicle status is listed as a future improvement in the README.

## 7. Business rules

| Rule | Where it is enforced |
|---|---|
| A vehicle cannot be booked for dates that overlap another pending/active booking | `ReservationService.overlaps` |
| A new booking cannot start in the past and must end on or after its start | `ReservationService.validateRangeDates` |
| A vehicle that is out of service cannot be booked | `ReservationService.createReservation` |
| A booking can only be completed with kilometres greater than zero | `ReservationService.updateReservation` |
| Opening an incident puts the vehicle out of service, cancels overlapping pending/active bookings and notifies their owners | `IncidentService.createIncident` |
| An incident created already closed is only a historical record (no side effects) | `IncidentService.createIncident` |
| Closing or deleting an open incident releases the vehicle (unless another incident is open) | `IncidentService` |
| License plate: 4 digits + 3 consonants; National ID: 8 digits + letter; valid e-mails; end dates not before start dates | `VehicleService`, `EmployeeService` |
| Passwords are stored as salted PBKDF2 hashes | `PasswordHasher`, `UserDAO.login` |

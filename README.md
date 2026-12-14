# Clinic Management System

A REST API for running a medical clinic, built with Spring Boot. Patients sign up and book appointments with doctors, doctors manage their working hours and time off, and admins manage departments and doctor accounts. Access is controlled with stateless JWT authentication and three roles: `ADMIN`, `DOCTOR` and `PATIENT`.

## Table of contents

- [Features](#features)
- [Tech stack](#tech-stack)
- [Getting started](#getting-started)
- [Configuration](#configuration)
- [Authentication and roles](#authentication-and-roles)
- [API reference](#api-reference)
- [Business rules](#business-rules)
- [Architecture and data model](#architecture-and-data-model)
- [Quick walkthrough](#quick-walkthrough)
- [Project structure](#project-structure)
- [Current status and known gaps](#current-status-and-known-gaps)

## Features

- **JWT authentication** with BCrypt password hashing and stateless sessions.
- **Role-based access control** at both the URL level and the method level (`@PreAuthorize`).
- **Patient self-registration.** Signing up creates the user and the linked patient profile.
- **First-admin bootstrap** from environment variables, so there is no manual SQL to get started.
- **Departments and doctors** managed by admins; doctors are created by promoting an existing user.
- **Doctor availability.** Weekly working schedules with configurable slot length, plus time-off periods.
- **Appointment booking** that validates working hours, time off, and double-booking for both doctor and patient.
- **Prescriptions** with line items and a draft/issued/voided lifecycle.
- Bean Validation on all request bodies, including an Algerian phone number format check.

## Tech stack

| Area | Technology |
| --- | --- |
| Language / runtime | Java 27 (as set in `pom.xml`) |
| Framework | Spring Boot 4.2.0 (Web MVC, Data JPA, Security, Validation) |
| Database | PostgreSQL |
| Auth | JSON Web Tokens via [jjwt](https://github.com/jwtk/jjwt) 0.12.6 |
| Boilerplate | Lombok |
| Build | Maven (wrapper included) |

## Getting started

### Prerequisites

- JDK 27 (or whichever version `java.version` in `pom.xml` is set to)
- A running PostgreSQL instance
- Nothing else for Maven, since the wrapper (`mvnw` / `mvnw.cmd`) is included

### 1. Clone the repository

```bash
git clone https://github.com/yahiamana/clinic-management-system.git
cd clinic-management-system/ClinicManagementSystem
```

The Maven project lives in the inner `ClinicManagementSystem/` folder, next to `pom.xml`.

### 2. Create the database

```bash
createdb clinic_db
```

### 3. Create a `.env` file

Create a file named `.env` next to `pom.xml`:

```properties
# PostgreSQL
DB_URL=jdbc:postgresql://localhost:5432/clinic_db
DB_USERNAME=postgres
DB_PASSWORD=your_db_password

# JWT (Base64 string that decodes to at least 32 bytes)
JWT_SECRET=paste_a_generated_secret_here
JWT_EXPIRATION=3600000

# Optional: create the first admin on startup
ADMIN_EMAIL=admin@clinic.local
ADMIN_PASSWORD=choose_a_strong_password
```

Generate a valid `JWT_SECRET` with:

```bash
openssl rand -base64 32
```

`.env` is listed in `.gitignore`. Keep it out of version control and out of any zip you share.

### 4. Run the application

```bash
# Linux / macOS
./mvnw spring-boot:run

# Windows
mvnw.cmd spring-boot:run
```

The API starts on `http://localhost:8080` (the Spring default, since no port is configured). Hibernate creates and updates the tables automatically on first run.

### Build a jar

```bash
./mvnw clean package
java -jar target/ClinicManagementSystem-0.0.1-SNAPSHOT.jar
```

When running the jar, run it from a directory where `.env` is reachable, or provide the same values as real environment variables.

## Configuration

Settings are read from environment variables, or from `.env` through `spring.config.import`.

| Variable | Required | Default | Description |
| --- | --- | --- | --- |
| `DB_URL` | Yes | | JDBC URL, e.g. `jdbc:postgresql://localhost:5432/clinic_db` |
| `DB_USERNAME` | Yes | | Database user |
| `DB_PASSWORD` | Yes | | Database password |
| `JWT_SECRET` | Yes | | Base64-encoded signing key, at least 32 bytes. The app fails at startup if it is missing, not Base64, or too short. |
| `JWT_EXPIRATION` | No | `3600000` | Token lifetime in milliseconds (1 hour) |
| `ADMIN_EMAIL` | No | empty | Email for the bootstrap admin |
| `ADMIN_PASSWORD` | No | empty | Password for the bootstrap admin |
| `DDL_AUTO` | No | `update` | Hibernate schema mode. Use `validate` (with a migration tool) in production. |
| `SHOW_SQL` | No | `false` | Log SQL statements |

**Admin bootstrap.** If both `ADMIN_EMAIL` and `ADMIN_PASSWORD` are set and no user with that email exists, an `ADMIN` account named "System Admin" is created at startup. It is skipped on later starts once the user exists. The admin's phone number defaults to `0500000000` and can be overridden with the `app.admin.phone` property.

## Authentication and roles

1. `POST /api/v1/auth/signup` creates a **patient** account and returns a token.
2. `POST /api/v1/auth/login` returns a token for any existing user.
3. Send the token on every other request:

```
Authorization: Bearer <accessToken>
```

| Role | How it is obtained | Can do |
| --- | --- | --- |
| `PATIENT` | Self sign-up | Browse departments and doctors, book and manage their own appointments |
| `DOCTOR` | An admin promotes a user via `POST /api/v1/admin/doctors` | Manage their own schedule and time off, work with prescriptions, see their appointments |
| `ADMIN` | Bootstrap via `.env` | Manage departments and doctors, list all appointments |

Deleting a doctor through the admin endpoint turns the user back into a `PATIENT`.

URL rules enforced in `SecurityConfig`:

| Path | Access |
| --- | --- |
| `POST /api/v1/auth/login`, `POST /api/v1/auth/signup` | Public |
| `/api/v1/admin/**` | `ADMIN` |
| `/api/v1/doctor/**` | `DOCTOR` |
| `/api/v1/patient/**` | `PATIENT` |
| Everything else | Any authenticated user |

Phone numbers must match the Algerian format `^(\+213|00213|0)(5|6|7)[0-9]{8}$`, for example `0550123456` or `+213550123456`.

## API reference

All endpoints are prefixed with `/api/v1`. Request bodies are JSON. IDs are UUIDs.

### Auth

| Method | Path | Access | Description |
| --- | --- | --- | --- |
| `POST` | `/auth/signup` | Public | Register a patient (`fullName`, `email`, `phone`, `password`, `confirmPassword`) |
| `POST` | `/auth/login` | Public | Log in (`email`, `password`), returns `{ "accessToken": "..." }` |
| `GET` | `/auth/me` | Authenticated | Current user's profile |

### Departments

| Method | Path | Access | Description |
| --- | --- | --- | --- |
| `GET` | `/patient/departments` | Patient | List departments |
| `GET` | `/patient/departments/{departmentId}` | Patient | Get one department |
| `POST` | `/admin/departments` | Admin | Create (`name`, `slug`, `description`) |
| `GET` | `/admin/departments` | Admin | List |
| `GET` | `/admin/departments/{departmentId}` | Admin | Get one |
| `PUT` | `/admin/departments/{departmentId}` | Admin | Update |
| `DELETE` | `/admin/departments/{departmentId}` | Admin | Delete |

### Doctors

| Method | Path | Access | Description |
| --- | --- | --- | --- |
| `GET` | `/doctors` | Authenticated | List doctors |
| `GET` | `/doctors/{doctorId}` | Authenticated | Get one doctor |
| `POST` | `/admin/doctors` | Admin | Promote a user to doctor (`userId`, `departmentId`, `licenseNumber`, `experienceYear`, `bio`) |
| `GET` | `/admin/doctors` | Admin | List |
| `GET` | `/admin/doctors/{doctorId}` | Admin | Get one |
| `PUT` | `/admin/doctors/{doctorId}` | Admin | Update department, license, experience, bio |
| `DELETE` | `/admin/doctors/{doctorId}` | Admin | Remove the doctor profile (user reverts to patient) |

### Doctor schedule (the logged-in doctor's own)

| Method | Path | Description |
| --- | --- | --- |
| `GET` | `/doctor/doctorschedule` | List my schedules |
| `GET` | `/doctor/doctorschedule/{scheduleId}` | Get one |
| `POST` | `/doctor/doctorschedule` | Create (`dayOfWeek`, `startTime`, `endTime`, `slotDurationMinutes`) |
| `PUT` | `/doctor/doctorschedule/{scheduleId}` | Update |
| `DELETE` | `/doctor/doctorschedule/{scheduleId}` | Delete |

### Doctor time off

| Method | Path | Description |
| --- | --- | --- |
| `GET` | `/doctor/doctortimeoffs` | List all time-off entries |
| `GET` | `/doctor/doctortimeoffs/{doctorId}` | List for one doctor |
| `GET` | `/doctor/doctortimeoffs/{doctorId}/period?startAt=&endAt=` | List for one doctor within an ISO date-time range |
| `POST` | `/doctor/doctortimeoffs` | Create (`doctorId`, `startTime`, `endTime`, `reason`) |
| `PUT` | `/doctor/doctortimeoffs/{doctorTimeOffId}` | Update |
| `DELETE` | `/doctor/doctortimeoffs/{doctorTimeOffId}` | Delete |

### Appointments

| Method | Path | Access | Description |
| --- | --- | --- | --- |
| `GET` | `/appointments` | Admin | All appointments |
| `GET` | `/appointments/my` | Authenticated | The caller's appointments (as patient or doctor), newest first |
| `GET` | `/appointments/{id}` | Admin, owning patient, or assigned doctor | Get one |
| `POST` | `/appointments` | Patient | Book (`doctorId`, `startTime`, `endTime`, `reason`) |
| `PUT` | `/appointments/{id}` | Admin or owning patient | Reschedule or change the reason |
| `DELETE` | `/appointments/{id}` | Admin or owning patient | Cancel (sets status to `CANCELLED`) |

### Prescriptions

| Method | Path | Description |
| --- | --- | --- |
| `GET` | `/doctor/prescription` | List prescriptions |
| `GET` | `/doctor/prescription/{prescriptionId}` | Get one |
| `POST` | `/doctor/prescription` | Create from a medical record (`medicalRecordId`, `items[]`) |
| `PUT` | `/doctor/prescription/{prescriptionId}` | Replace the items of a draft |
| `DELETE` | `/doctor/prescription/{prescriptionId}` | Delete a draft |

Each prescription item has `medicationName`, `strength`, `dosage`, `route`, `frequency`, `duration`, `quantity` and optional `instructions`.

## Business rules

**Appointments**

- New appointments start as `PENDING`.
- The start time must be in the future, and the appointment must start and end on the same day.
- It must fall entirely inside one of the doctor's **active** schedule blocks for that weekday.
- It cannot overlap a doctor time-off period.
- It cannot overlap another appointment of the same doctor or the same patient in a blocking status (`PENDING`, `CONFIRMED`, `CHECKED_IN`, `IN_PROGRESS`).
- Rescheduling moves the appointment back to `PENDING`.
- Cancelled, rejected, completed and no-show appointments are final and can no longer be changed.
- Possible statuses: `PENDING`, `CONFIRMED`, `REJECTED`, `CANCELLED`, `CHECKED_IN`, `IN_PROGRESS`, `COMPLETED`, `NO_SHOW`.

**Schedules and time off**

- `startTime` must be before `endTime`.
- Slot duration must be between 5 and 240 minutes.
- Schedule blocks for the same doctor cannot overlap, and neither can time-off periods.

**Prescriptions**

- One prescription per medical record, created as `DRAFT` with 1 to 30 items.
- Only drafts can be updated or deleted. An update replaces all existing items.
- Statuses: `DRAFT`, `ISSUED`, `VOIDED`.

**Accounts**

- Email and phone must be unique. Emails are stored lowercased.
- Passwords are 8 to 72 characters and stored as BCrypt hashes.
- Only accounts with status `ACTIVE` can authenticate.

## Architecture and data model

The diagrams below are written in [Mermaid](https://mermaid.js.org/) and render automatically on GitHub.

### System architecture

The app is a classic layered Spring Boot service. Every request passes through the JWT filter and the security rules before it reaches a controller. Controllers stay thin, services hold the business rules, and repositories talk to PostgreSQL through Hibernate.

```mermaid
flowchart LR
    Client["Client<br/>(web, mobile, Postman)"]

    subgraph App["Spring Boot application"]
        direction TB
        Filter["JwtAuthFilter<br/>reads the Bearer token"]
        Sec["SecurityConfig<br/>URL role rules + @PreAuthorize"]
        Ctrl["Controllers<br/>REST endpoints + DTO validation"]
        Svc["Services<br/>business rules + ownership checks"]
        Repo["Repositories<br/>Spring Data JPA"]
        Filter --> Sec --> Ctrl --> Svc --> Repo
    end

    DB[("PostgreSQL")]

    Client -- "HTTP + JSON" --> Filter
    Repo -- "Hibernate / JDBC" --> DB
```

### Authentication flow

The token only carries the user's email and expiry. On every request the filter reloads the user from the database, so a role change or a suspended account takes effect immediately, without waiting for the token to expire.

```mermaid
sequenceDiagram
    autonumber
    actor C as Client
    participant AS as AuthService
    participant J as JwtService
    participant F as JwtAuthFilter
    participant U as CustomUserDetailsService
    participant DB as PostgreSQL

    C->>AS: POST /auth/login (email, password)
    AS->>DB: load user, check BCrypt password
    AS->>J: generateToken(user)
    J-->>AS: signed JWT (subject = email)
    AS-->>C: accessToken

    C->>F: any request + Authorization: Bearer token
    F->>J: verify signature and expiry
    F->>U: loadUserByUsername(email)
    U->>DB: find user by email
    DB-->>F: user (role, account status)
    Note over F: continues only if the account is ACTIVE and the token is valid
    F-->>C: request proceeds to the controller (401 if not authenticated, 403 if the role is not allowed)
```

### Data model

```mermaid
erDiagram
    USERS ||--o| PATIENT : "has profile"
    USERS ||--o| DOCTOR : "has profile"
    DEPARTMENT ||--o{ DOCTOR : "groups"
    DOCTOR ||--o{ DOCTOR_SCHEDULE : "works"
    DOCTOR ||--o{ DOCTOR_TIME_OFF : "takes"
    PATIENT ||--o{ APPOINTMENT : "books"
    DOCTOR ||--o{ APPOINTMENT : "attends"
    APPOINTMENT ||--o| MEDICAL_RECORD : "documented by"
    MEDICAL_RECORD ||--o| PRESCRIPTION : "results in"
    PRESCRIPTION ||--|{ PRESCRIPTION_ITEM : "contains"

    USERS {
        uuid id PK
        string full_name
        string email UK
        string password "BCrypt hash"
        string phone UK
        string role "ADMIN, DOCTOR, PATIENT"
        string account_status "ACTIVE, INVITED, SUSPENDED, DEACTIVATED"
    }

    PATIENT {
        uuid id PK
        uuid user_id FK, UK
        date date_of_birth
        string gender
    }

    DEPARTMENT {
        uuid id PK
        string name
        string slug
        string description
        boolean is_active
    }

    DOCTOR {
        uuid id PK
        uuid user_id FK, UK
        uuid department_id FK
        string license_number UK
        int experience_year
        string bio
    }

    DOCTOR_SCHEDULE {
        uuid id PK
        uuid doctor_id FK
        string day_of_week "SATURDAY to FRIDAY"
        time start_time
        time end_time
        int slot_duration_minutes "5 to 240"
        boolean is_active
    }

    DOCTOR_TIME_OFF {
        uuid id PK
        uuid doctor_id FK
        datetime start_time
        datetime end_time "must be after start_time"
        string reason
    }

    APPOINTMENT {
        uuid id PK
        uuid patient_id FK
        uuid doctor_id FK
        datetime start_time
        datetime end_time
        string status "see lifecycle below"
        string reason
        string rejection_reason
        string cancellation_reason
    }

    MEDICAL_RECORD {
        uuid id PK
        uuid appointment_id FK, UK
        string chief_complaint
        string symptoms
        string clinical_observation
        string diagnosis
        string clinical_nots "column name as defined in the entity"
        string treatment_plan
    }

    PRESCRIPTION {
        uuid id PK
        uuid medical_record_id FK
        string status "DRAFT, ISSUED, VOIDED"
        datetime issued_at
    }

    PRESCRIPTION_ITEM {
        uuid id PK
        uuid prescription_id FK
        string medication_name
        string strength
        string dosage
        string route
        string frequency
        string duration
        int quantity
        string instructions
    }
```

Notes on the model:

- `created_at` and `updated_at` audit columns exist on most tables and are left out of the diagram for readability. They are set automatically by JPA lifecycle callbacks.
- Every primary key is a UUID generated by Hibernate.
- A user has exactly one role. `PATIENT` users get a `patient` row at sign-up, and `DOCTOR` users get a `doctor` row when an admin promotes them.
- "One prescription per medical record" is enforced in the service layer, not by a database constraint.
- Appointment and prescription statuses are stored as strings (`@Enumerated(EnumType.STRING)`).

### Appointment lifecycle

This is the intended flow implied by the status values. Today the API supports creating, rescheduling and cancelling. The remaining transitions (`CONFIRMED`, `REJECTED`, `CHECKED_IN`, `IN_PROGRESS`, `COMPLETED`, `NO_SHOW`) have no endpoint yet (see [Current status](#current-status-and-known-gaps)).

```mermaid
stateDiagram-v2
    [*] --> PENDING: patient books
    PENDING --> PENDING: rescheduled
    PENDING --> CONFIRMED: doctor accepts (planned)
    PENDING --> REJECTED: doctor declines (planned)
    CONFIRMED --> PENDING: rescheduled
    CONFIRMED --> CHECKED_IN: patient arrives (planned)
    CHECKED_IN --> IN_PROGRESS: consultation starts (planned)
    IN_PROGRESS --> COMPLETED: consultation ends (planned)
    CONFIRMED --> NO_SHOW: patient absent (planned)
    PENDING --> CANCELLED: cancelled
    CONFIRMED --> CANCELLED: cancelled
    REJECTED --> [*]
    CANCELLED --> [*]
    COMPLETED --> [*]
    NO_SHOW --> [*]
```

`REJECTED`, `CANCELLED`, `COMPLETED` and `NO_SHOW` are final: the appointment can no longer be updated or cancelled. Any non-final appointment can be cancelled.

### Booking validation flow

What happens on `POST /appointments`, in the order the checks run:

```mermaid
flowchart TD
    A["POST /appointments"] --> B{"Patient profile and<br/>doctor exist?"}
    B -- no --> E1["404 Not Found"]
    B -- yes --> C{"Start before end<br/>and in the future?"}
    C -- no --> E2["400 Bad Request"]
    C -- yes --> D{"Starts and ends<br/>on the same day?"}
    D -- no --> E2
    D -- yes --> F{"Inside an active<br/>schedule block?"}
    F -- no --> E3["409 Doctor does not work at this time"]
    F -- yes --> G{"Overlaps doctor<br/>time off?"}
    G -- yes --> E4["409 Doctor is on time off"]
    G -- no --> H{"Doctor free in<br/>this period?"}
    H -- no --> E5["409 Doctor already booked"]
    H -- yes --> I{"Patient free in<br/>this period?"}
    I -- no --> E6["409 Patient already booked"]
    I -- yes --> OK["Saved as PENDING<br/>201 Created"]
```

## Quick walkthrough

```bash
BASE=http://localhost:8080/api/v1

# 1. Log in as the bootstrap admin
ADMIN_TOKEN=$(curl -s -X POST $BASE/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@clinic.local","password":"choose_a_strong_password"}' | jq -r .accessToken)

# 2. Create a department
curl -X POST $BASE/admin/departments \
  -H "Authorization: Bearer $ADMIN_TOKEN" -H "Content-Type: application/json" \
  -d '{"name":"Cardiology","slug":"cardiology","description":"Heart and vascular care"}'

# 3. A future doctor signs up like any user
curl -X POST $BASE/auth/signup \
  -H "Content-Type: application/json" \
  -d '{"fullName":"Dr. Sara Benali","email":"sara@clinic.local","phone":"0661234567",
       "password":"Passw0rd!123","confirmPassword":"Passw0rd!123"}'

# 4. Admin promotes that user to doctor (use the user and department ids)
curl -X POST $BASE/admin/doctors \
  -H "Authorization: Bearer $ADMIN_TOKEN" -H "Content-Type: application/json" \
  -d '{"userId":"<USER_UUID>","departmentId":"<DEPARTMENT_UUID>",
       "licenseNumber":"DZ-12345","experienceYear":8,"bio":"Interventional cardiologist"}'

# 5. The doctor sets Monday working hours
curl -X POST $BASE/doctor/doctorschedule \
  -H "Authorization: Bearer $DOCTOR_TOKEN" -H "Content-Type: application/json" \
  -d '{"dayOfWeek":"MONDAY","startTime":"09:00","endTime":"17:00","slotDurationMinutes":30}'

# 6. A patient books a slot inside those hours
curl -X POST $BASE/appointments \
  -H "Authorization: Bearer $PATIENT_TOKEN" -H "Content-Type: application/json" \
  -d '{"doctorId":"<DOCTOR_UUID>","startTime":"2026-12-21T10:00:00",
       "endTime":"2026-12-21T10:30:00","reason":"Routine checkup"}'
```

## Project structure

```
ClinicManagementSystem/
├── pom.xml
├── mvnw, mvnw.cmd
├── .env                          # local secrets (git-ignored)
└── src/main/
    ├── resources/application.properties
    └── java/com/clinic/clinic/ClinicManagementSystem/
        ├── ClinicManagementSystemApplication.java
        ├── config/               # SecurityConfig, AdminInitializer
        ├── jwt/                  # JwtService, JwtAuthFilter
        ├── controllers/          # REST controllers (admin, doctor, patient, appointments)
        ├── abstracts/            # Service interfaces
        ├── services/             # Service implementations and business rules
        ├── repositories/         # Spring Data JPA repositories
        ├── models/               # JPA entities
        │   └── enums/            # Role, AccountStatus, AppointmentStatus, DayOfWeek, PrescriptionStatus
        └── dtos/                 # Request and response records
```

See [Architecture and data model](#architecture-and-data-model) for the entity relationships.

## Current status and known gaps

This project is under active development. Things that exist in the code but are not yet reachable or complete:

- **Medical records have no REST endpoints yet.** The entity, repository, DTOs and service exist, but there is no controller, so prescriptions cannot currently be created through the API without a medical record id.
- **No endpoint changes appointment status.** The `UpdateAppointmentStatus` DTO exists, but nothing uses it, so doctors cannot yet confirm, reject, check in or complete appointments.
- **Prescriptions have no "issue" step** to move a draft to `ISSUED`, and the prescription endpoints do not yet restrict a doctor to their own patients' records.
- **Tests:** only the default `contextLoads` test exists, and it needs a configured database.
- **No API docs UI** (Swagger/OpenAPI) is configured. Use the tables above.
- `spring.jpa.hibernate.ddl-auto` defaults to `update`. Move to `validate` with Flyway or Liquibase before production.

## Author

Built by [@yahiamana](https://github.com/yahiamana).

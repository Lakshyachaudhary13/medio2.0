# MediSlot — Hospital Appointment Management System

**A complete, professional desktop application built with Core Java, Java Swing, JDBC, and MySQL.**

---

## Overview

MediSlot is a real-world Hospital Appointment Management System that allows:
- **Patients** to register, book appointments, view prescriptions, and manage their profile
- **Doctors** to manage appointments, add prescriptions, and track patient records
- **Admins** to manage doctors, patients, view analytics, and generate reports

---

## Technology Stack

| Layer       | Technology                       |
|-------------|----------------------------------|
| Language    | Core Java 17+                    |
| GUI         | Java Swing + AWT                 |
| Database    | MySQL 8.x                        |
| JDBC Driver | mysql-connector-j 8.x            |
| Build       | Manual `javac` (no build tools)  |
| OOP         | Inheritance, Polymorphism, Encapsulation, Abstraction, Interfaces |
| Collections | ArrayList, HashMap, PriorityQueue |
| Threading   | SwingWorker, daemon Threads      |

---

## Project Structure

```
HospitalAppointmentSystem/
│
├── src/
│   ├── main/
│   │   └── Main.java                      ← Application entry point
│   ├── model/
│   │   ├── User.java                      ← Abstract base class (Abstraction)
│   │   ├── Patient.java                   ← Extends User (Inheritance)
│   │   ├── Doctor.java                    ← Extends User (Inheritance)
│   │   ├── Admin.java                     ← Extends User (Inheritance)
│   │   ├── Appointment.java               ← Appointment with Status enum
│   │   └── Prescription.java             ← Prescription model
│   ├── database/
│   │   └── DatabaseConnection.java        ← Singleton JDBC connection
│   ├── service/
│   │   ├── AuthService.java               ← Login + registration logic
│   │   ├── PatientService.java            ← Patient CRUD
│   │   ├── DoctorService.java             ← Doctor CRUD + search
│   │   ├── AppointmentService.java        ← Booking + status workflow
│   │   └── PrescriptionService.java       ← Prescription management
│   ├── ui/
│   │   ├── SplashScreen.java              ← Animated splash (SwingWorker)
│   │   ├── LoginScreen.java               ← Role-based login
│   │   ├── RegistrationScreen.java        ← Patient registration
│   │   ├── AdminDashboard.java            ← Admin main frame (CardLayout)
│   │   ├── AdminHomePanel.java            ← Admin stat cards
│   │   ├── ManageDoctorsPanel.java        ← Doctor CRUD with JTable
│   │   ├── AllPatientsPanel.java          ← All patients view
│   │   ├── AllAppointmentsPanel.java      ← All appointments + filter
│   │   ├── ReportsPanel.java              ← Analytics + revenue reports
│   │   ├── DoctorDashboard.java           ← Doctor main frame
│   │   ├── PatientDashboard.java          ← Patient main frame
│   │   ├── PatientHomePanel.java          ← Patient stat cards
│   │   ├── BookAppointmentPanel.java      ← Book appointment + doctor search
│   │   ├── AppointmentHistoryPanel.java   ← Patient appointment history
│   │   ├── PatientPrescriptionPanel.java  ← Patient prescriptions
│   │   └── PatientProfilePanel.java       ← Profile edit + password change
│   ├── service/
│   ├── validation/
│   │   └── Validator.java                 ← Email, phone, password validation
│   ├── exception/
│   │   ├── DatabaseException.java         ← Custom DB exception
│   │   ├── ValidationException.java       ← Input validation exception
│   │   ├── AuthenticationException.java   ← Auth exception
│   │   └── AppointmentException.java      ← Appointment business exception
│   └── util/
│       ├── AppColors.java                 ← Color palette constants
│       ├── AppFonts.java                  ← Font definitions
│       ├── UIHelper.java                  ← Reusable Swing component factory
│       └── SessionManager.java            ← Singleton session state
│
├── lib/
│   └── mysql-connector-j-8.x.x.jar        ← Place JDBC driver here
│
├── database.sql                            ← Full DB schema + seed data
├── compile.bat                             ← Windows compile script
├── compile.sh                              ← Linux/macOS compile script
├── run.bat                                 ← Windows run script
└── run.sh                                  ← Linux/macOS run script
```

---

## Prerequisites

1. **Java JDK 17+** — [Download](https://adoptium.net/)
2. **MySQL 8.x** — [Download](https://dev.mysql.com/downloads/)
3. **MySQL Connector/J** — [Download](https://dev.mysql.com/downloads/connector/j/)

---

## Setup Instructions

### Step 1 — MySQL Setup

Open MySQL Workbench or MySQL CLI and run:

```sql
source /path/to/HospitalAppointmentSystem/database.sql
```

Or paste the contents of `database.sql` into your MySQL client.

This creates:
- The `hospital_management_system` database
- All 5 tables with proper foreign keys and indexes
- 10 sample doctors
- Default admin account

### Step 2 — JDBC Driver

Download `mysql-connector-j-8.x.x.jar` from the MySQL website and place it in:
```
HospitalAppointmentSystem/lib/
```

### Step 3 — Configure Database Credentials

Open `src/database/DatabaseConnection.java` and update:

```java
private static final String HOST     = "localhost";   // MySQL host
private static final int    PORT     = 3306;           // MySQL port
private static final String DATABASE = "hospital_management_system";
private static final String USERNAME = "root";         // Your MySQL username
private static final String PASSWORD = "";             // Your MySQL password
```

### Step 4 — Compile

**Windows:**
```
compile.bat
```

**Linux / macOS:**
```bash
chmod +x compile.sh run.sh
./compile.sh
```

### Step 5 — Run

**Windows:**
```
run.bat
```

**Linux / macOS:**
```bash
./run.sh
```

---

## Default Login Credentials

| Role    | Username / Email               | Password                          |
|---------|-------------------------------|-----------------------------------|
| Admin   | `admin`                        | `Admin@123`                       |
| Doctor  | doctor's email (e.g. `rajesh.kumar@medislot.com`) | `Doc@` + last 4 digits of phone (e.g. `Doc@3210`) |
| Patient | registered email               | password set during registration  |

---

## Feature Summary

### Patient Features
- Self-registration with validation (email, phone, password strength)
- Login with session management
- Browse and search doctors by specialization
- Book appointments with time slot selection
- Emergency / priority booking (PriorityQueue handling)
- Cancel pending/approved appointments
- View full appointment history with status filter
- View prescriptions with detailed popup
- Update profile and change password

### Doctor Features
- Login with role-based authentication
- Dashboard with today's stats (appointments, pending, total)
- View all appointments sorted by emergency priority
- Approve, Reject, or Complete appointments
- Add prescriptions (medicines, notes, next visit date)
- Emergency Queue panel (PriorityQueue sorted by priority level)
- Toggle availability status (Available / Unavailable / On Leave)
- View full patient details from appointments

### Admin Features
- Login with admin credentials
- Dashboard with stat cards (doctors, patients, today, revenue)
- Add, edit, delete doctors with full validation
- View all registered patients with search
- View all appointments with status/date filters
- Analytics and reports panel (status breakdown, revenue)
- Quick action buttons for common workflows

---

## Business Logic

### Double Booking Prevention
- Database-level UNIQUE constraint on `(doctor_id, appointment_date, appointment_time)`
- Application-level pre-check before INSERT
- `AppointmentException.Type.DOUBLE_BOOKING` thrown on conflict

### Appointment Status Workflow
```
PENDING → APPROVED → COMPLETED
       → REJECTED
PENDING / APPROVED → CANCELLED (by patient)
```

### Emergency Priority Booking
- Patients can mark an appointment as EMERGENCY
- `is_emergency = TRUE` and `priority_level = 10` set in DB
- Doctors see Emergency Queue panel powered by `PriorityQueue<Appointment>`
- Queue sorted descending by `priority_level`

### Appointment Reminder
- Background daemon thread starts after patient login
- Checks for approved appointments today
- Shows popup notification if found

---

## OOP Concepts Used

| Concept        | Where Used                                                       |
|----------------|------------------------------------------------------------------|
| Abstraction    | `User` abstract class with abstract `getDisplayName()`, `getRole()` |
| Inheritance    | `Patient`, `Doctor`, `Admin` extend `User`                       |
| Polymorphism   | `User` reference holds any role, method overriding in subclasses |
| Encapsulation  | All model fields private with getters/setters                    |
| Interfaces     | `TableCellRenderer`, `TableCellEditor`, `Runnable`, `SwingWorker` |
| Method Overloading | Multiple constructors in model classes                       |
| Method Overriding  | `getDisplayName()`, `getRole()`, `paintComponent()` in UI    |

---

## Collections Used

| Collection      | Where Used                                                      |
|-----------------|-----------------------------------------------------------------|
| `ArrayList`     | All service methods returning lists of doctors/patients/appts   |
| `HashMap`       | Revenue by doctor report in `DoctorService`                     |
| `LinkedHashMap` | Status breakdown in Reports (ordered insertion)                 |
| `PriorityQueue` | Emergency appointment queue in `AppointmentService`             |

---

## Exception Handling

| Exception Class            | Purpose                                       |
|----------------------------|-----------------------------------------------|
| `DatabaseException`        | Wraps `SQLException` with friendly messages   |
| `ValidationException`      | Input validation failures with field context  |
| `AuthenticationException`  | Login failures (wrong credentials, no account)|
| `AppointmentException`     | Business rule violations (double booking etc) |

---

## Security

- All database operations use `PreparedStatement` — SQL injection impossible
- Password masking in all password fields (`JPasswordField`)
- Input sanitization via `Validator` class before any DB operation
- Custom exceptions prevent raw error messages leaking to UI
- Role-based session management via `SessionManager` singleton

---

## Color Theme

| Color       | Hex       | Usage                          |
|-------------|-----------|--------------------------------|
| Primary     | `#2563EB` | Buttons, links, primary actions|
| Dark Navy   | `#0F172A` | Sidebar, backgrounds           |
| Teal        | `#14B8A6` | Accent, completed status       |
| Red         | `#DC2626` | Danger, rejected, errors       |
| Green       | `#16A34A` | Success, approved, completed   |
| Orange      | `#EA580C` | Warnings, today's stats        |
| Light Gray  | `#F1F5F9` | Page backgrounds               |

---

## Screens

| Screen                    | Description                                  |
|---------------------------|----------------------------------------------|
| Splash Screen             | Animated loading with progress bar           |
| Login Screen              | Role-based login with branding panel         |
| Registration Screen       | Patient self-registration with validation    |
| Admin Dashboard           | Sidebar + CardLayout multi-panel layout      |
| Admin Home                | Stat cards with click navigation             |
| Manage Doctors            | JTable with add/edit/delete inline actions   |
| All Patients              | Searchable patient table                     |
| All Appointments          | Filterable appointment list                  |
| Reports                   | Status breakdown + revenue analytics         |
| Doctor Dashboard          | Appointment management + prescription        |
| Emergency Queue           | PriorityQueue-backed emergency panel         |
| Patient Dashboard         | Home, book, history, prescriptions, profile  |
| Book Appointment          | Doctor browser + booking form                |
| Appointment History       | Status-filtered patient appointments         |
| Prescriptions             | Prescription list + detail popup             |
| Patient Profile           | Edit profile + change password               |

---

## Multithreading

MediSlot uses proper Swing threading:
- **EDT (Event Dispatch Thread)** — All UI updates via `SwingUtilities.invokeLater()`
- **SwingWorker** — All database calls run in background threads (never on EDT)
- **Daemon Thread** — Appointment reminder runs silently in background
- **Splash Animation** — Progress animation via `SwingWorker`

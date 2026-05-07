# MediSlot — Viva Questions & Answers

## Section 1: Core Java Concepts

---

**Q1. What is the difference between an abstract class and an interface in Java? Which did you use and why?**

**A:** An **abstract class** can have both abstract (unimplemented) and concrete (implemented) methods, and it can hold state (fields). An **interface** (before Java 8) could only have abstract methods; since Java 8, it supports `default` and `static` methods.

In MediSlot, I used an **abstract class `User`** because:
- All roles (Patient, Doctor, Admin) share common fields like `id`, `email`, `phone`
- The abstract methods `getDisplayName()` and `getRole()` must be implemented by each subclass (polymorphism)
- An interface cannot hold instance fields or a constructor, making it unsuitable as a base for data models

```java
public abstract class User {
    protected int id;
    protected String email;
    public abstract String getDisplayName();
    public abstract String getRole();
}
```

---

**Q2. Explain Inheritance and Polymorphism with examples from your project.**

**A:**
- **Inheritance**: `Patient`, `Doctor`, and `Admin` all `extend User`, inheriting the `id`, `email`, and `phone` fields and their getters/setters.
- **Polymorphism**: The `AuthService.login()` method returns a `User` reference, but at runtime it holds a `Patient`, `Doctor`, or `Admin` object. The `SessionManager` stores a `User` and casts it at runtime.

```java
User user = authService.login(role, email, password);  // returns Patient/Doctor/Admin
SessionManager.getInstance().login(user);              // stored as User

// Later — runtime polymorphism
String role = user.getRole();       // calls Patient.getRole() or Doctor.getRole()
String name = user.getDisplayName();// calls overridden method
```

---

**Q3. What is Encapsulation and how did you implement it?**

**A:** Encapsulation is bundling data and methods that operate on the data within a class, and restricting direct access to the data via access modifiers.

All model fields in MediSlot are `private` with public getters and setters:
```java
public class Patient extends User {
    private String fullName;  // cannot access directly from outside
    private int    age;
    
    public String getFullName() { return fullName; }   // controlled access
    public void setFullName(String n) { this.fullName = n; }
}
```

This prevents invalid state — for example, validation logic can be placed inside setters.

---

**Q4. What is Method Overloading vs Method Overriding?**

**A:**
- **Overloading**: Same method name, different parameter lists in the same class. Resolved at **compile time** (static polymorphism).
- **Overriding**: Subclass provides its own implementation of a parent class method. Resolved at **runtime** (dynamic polymorphism).

```java
// Overloading — multiple constructors in Patient.java
public Patient() {}
public Patient(String fullName, int age, ...) { ... }
public Patient(int id, String fullName, int age, ...) { ... }

// Overriding — getRole() in each subclass
@Override
public String getRole() { return "Patient"; }  // in Patient.java
@Override
public String getRole() { return "Doctor"; }   // in Doctor.java
```

---

**Q5. What is the Singleton design pattern? Where did you use it?**

**A:** Singleton ensures only one instance of a class exists throughout the application lifecycle. It's useful for shared resources like database connections and session state.

MediSlot uses it in two places:

1. **`DatabaseConnection`**: Single JDBC connection shared by all service classes
```java
public static Connection getConnection() {
    if (connection == null || connection.isClosed()) {
        connection = DriverManager.getConnection(URL, USERNAME, PASSWORD);
    }
    return connection;
}
```

2. **`SessionManager`**: Stores the logged-in user across all UI panels
```java
public static SessionManager getInstance() {
    if (instance == null) instance = new SessionManager();
    return instance;
}
```

---

## Section 2: JDBC & Database

---

**Q6. Why is JDBC used? What is its purpose?**

**A:** JDBC (Java Database Connectivity) is the standard Java API for connecting to relational databases. It provides:
- A uniform interface to talk to any JDBC-compliant database (MySQL, Oracle, PostgreSQL, etc.)
- Connection management, query execution, and result set processing
- No need for heavy frameworks — pure Java, no external dependencies beyond the driver JAR

In MediSlot, every database operation goes through JDBC `PreparedStatement`s in the service layer.

---

**Q7. Why is PreparedStatement better than Statement?**

**A:**

| Feature                  | `Statement`        | `PreparedStatement` |
|--------------------------|--------------------|---------------------|
| SQL Injection Prevention | ❌ Vulnerable       | ✅ Safe (parameterized) |
| Performance              | Recompiled each time | ✅ Pre-compiled, cached |
| Type Safety              | ❌ Manual escaping  | ✅ Auto type binding |
| Readability              | String concatenation | Clean `?` placeholders |

**MediSlot never uses raw string concatenation in SQL:**
```java
// WRONG — SQL injection risk:
String sql = "SELECT * FROM patients WHERE email = '" + email + "'";

// CORRECT — PreparedStatement used everywhere:
PreparedStatement ps = conn.prepareStatement("SELECT * FROM patients WHERE email = ?");
ps.setString(1, email);
```

---

**Q8. Explain the database schema and foreign key relationships.**

**A:**

```
patients (patient_id PK)
    ↓ 1:N
appointments (appointment_id PK, patient_id FK, doctor_id FK)
    ↓ 1:1
prescriptions (prescription_id PK, appointment_id FK UNIQUE)
    
doctors (doctor_id PK)
    ↓ 1:N
appointments (doctor_id FK)
```

- A **patient** can have many **appointments** (1:N)
- A **doctor** can have many **appointments** (1:N)
- Each **appointment** can have at most one **prescription** (1:1 via UNIQUE constraint)
- `ON DELETE CASCADE` ensures appointments are removed when a patient/doctor is deleted

---

**Q9. How did you prevent double booking?**

**A:** Two layers of protection:

1. **Database constraint** — UNIQUE index on `(doctor_id, appointment_date, appointment_time)`:
```sql
CONSTRAINT uq_doctor_slot UNIQUE (doctor_id, appointment_date, appointment_time)
```

2. **Application-level check** — Before INSERT, `AppointmentService.isSlotTaken()` queries:
```java
String sql = "SELECT COUNT(*) FROM appointments WHERE doctor_id=? AND appointment_date=? " +
             "AND appointment_time=? AND appointment_status NOT IN ('Cancelled','Rejected')";
```

If either catches a duplicate, an `AppointmentException` with `Type.DOUBLE_BOOKING` is thrown.

---

**Q10. Why did you use MySQL specifically?**

**A:**
- **Open source** and widely used in enterprise applications
- **Strong ACID compliance** — transactions, foreign keys, cascading
- Excellent **JDBC driver** (`mysql-connector-j`) with Java
- Supports **normalized relational schema** with proper constraints
- Familiar query syntax; MySQL Workbench makes schema management easy
- Production-ready — powers many hospital and healthcare systems

---

## Section 3: Java Swing & UI

---

**Q11. What is the difference between AWT and Swing?**

**A:**

| Feature         | AWT                          | Swing                           |
|-----------------|------------------------------|---------------------------------|
| Components      | Heavyweight (OS-rendered)    | Lightweight (Java-rendered)     |
| Look & Feel     | Platform-native only         | Pluggable L&F (cross-platform)  |
| Components      | Basic (Button, List)         | Rich (JTable, JTree, JTabbedPane)|
| Extensibility   | Limited                      | Fully extensible via subclassing|
| Package         | `java.awt`                   | `javax.swing`                   |

MediSlot uses **Swing** for all UI components and uses **AWT** for layout managers (`BorderLayout`, `GridLayout`, `FlowLayout`), `Color`, `Font`, `Graphics2D`, and `Cursor`.

---

**Q12. What Swing components did you use and why?**

**A:**

| Component         | Used For                                    |
|-------------------|---------------------------------------------|
| `JFrame`          | Main application windows (dashboards)       |
| `JPanel`          | Layout containers, custom painted panels    |
| `JTable`          | Displaying doctor/patient/appointment lists |
| `DefaultTableModel`| Mutable table data model                  |
| `JDialog`         | Modal popups (add doctor, prescription)     |
| `JButton`         | Actions (custom painted rounded buttons)    |
| `JTextField`      | Text input fields                           |
| `JPasswordField`  | Masked password input                       |
| `JTextArea`       | Multi-line input (symptoms, medicines)      |
| `JScrollPane`     | Scrollable wrappers for tables/text areas   |
| `JComboBox`       | Dropdown selectors (role, gender, status)   |
| `JCheckBox`       | Emergency booking toggle                    |
| `JProgressBar`    | Splash screen loading animation             |
| `JLabel`          | Text display, status badges                 |
| `CardLayout`      | Panel switching in dashboards               |
| `SwingWorker`     | Background threads for DB operations        |
| `JWindow`         | Undecorated splash screen                   |

---

**Q13. What is SwingWorker and why is it important?**

**A:** `SwingWorker<T,V>` executes time-consuming tasks (like database queries) on a **background thread**, then safely updates the UI on the **Event Dispatch Thread (EDT)**.

**Why this matters**: Swing is **single-threaded**. All UI updates must happen on the EDT. If you run a slow DB query on the EDT, the entire UI freezes.

```java
SwingWorker<List<Doctor>, Void> worker = new SwingWorker<>() {
    @Override
    protected List<Doctor> doInBackground() {
        return doctorService.getAll(); // runs on background thread
    }
    @Override
    protected void done() {
        renderTable(get()); // called on EDT — safe to update UI
    }
};
worker.execute();
```

MediSlot uses `SwingWorker` in every panel that loads data from the database.

---

**Q14. How did you implement custom painting in Swing?**

**A:** By overriding `paintComponent(Graphics g)` in `JPanel` or `JButton` subclasses and using `Graphics2D`:

```java
JPanel sidebar = new JPanel() {
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        GradientPaint gp = new GradientPaint(0, 0, AppColors.NAVY, 0, getHeight(), new Color(0x1E3A5F));
        g2.setPaint(gp);
        g2.fillRect(0, 0, getWidth(), getHeight());
        g2.dispose();
    }
};
```

Rounded buttons are painted using `fillRoundRect()` instead of the default rectangular look.

---

## Section 4: Collections & Data Structures

---

**Q15. Which Collections did you use and why?**

**A:**

| Collection      | Used Where                          | Why                                    |
|-----------------|-------------------------------------|----------------------------------------|
| `ArrayList<T>`  | All service `getAll()`, `search()` methods | Ordered, resizable list for DB results |
| `HashMap<K,V>`  | `DoctorService.getRevenueByDoctor()` | Key-value map of doctor → revenue      |
| `LinkedHashMap` | Reports status breakdown            | Maintains insertion order for display  |
| `PriorityQueue` | `AppointmentService.getEmergencyQueue()` | Auto-sorts by `priority_level DESC`   |
| `List<Object>`  | Dynamic SQL parameter binding       | Flexible param list for filter queries |

```java
// PriorityQueue — emergency appointments sorted by priority (highest first)
PriorityQueue<Appointment> queue = new PriorityQueue<>((a, b) ->
    Integer.compare(b.getPriorityLevel(), a.getPriorityLevel())
);
```

---

## Section 5: Exception Handling

---

**Q16. What is the difference between checked and unchecked exceptions?**

**A:**
- **Checked exceptions** extend `Exception` — must be declared with `throws` or caught with `try-catch`. The compiler enforces this. Example: `SQLException`, `AuthenticationException`, `AppointmentException`, `ValidationException`.
- **Unchecked exceptions** extend `RuntimeException` — compiler does not require handling. Example: `DatabaseException`, `NullPointerException`, `IllegalArgumentException`.

In MediSlot:
- `ValidationException` and `AuthenticationException` are **checked** — callers must handle them
- `DatabaseException` is **unchecked** (extends `RuntimeException`) — wraps `SQLException` and propagates up to the UI layer

---

**Q17. How did you use custom exceptions?**

**A:** Custom exceptions allow precise error handling with context:

```java
// AppointmentException carries a Type enum for specific handling
throw new AppointmentException(
    "Doctor is already booked at this time.",
    AppointmentException.Type.DOUBLE_BOOKING
);

// Caller can check the type
} catch (AppointmentException ex) {
    if (ex.getType() == AppointmentException.Type.DOUBLE_BOOKING) {
        // Show specific message about time slot
    }
}
```

This is better than catching generic `Exception` because it gives specific, actionable error information.

---

## Section 6: Multithreading

---

**Q18. What is the Event Dispatch Thread (EDT)?**

**A:** The EDT is a dedicated thread that Swing uses to process all UI events (mouse clicks, keyboard input, repainting). All Swing component updates **must** occur on the EDT to avoid race conditions and visual artifacts.

`SwingUtilities.invokeLater(Runnable)` schedules code to run on the EDT:
```java
SwingUtilities.invokeLater(() -> new LoginScreen().setVisible(true));
```

---

**Q19. How did you implement the appointment reminder?**

**A:** A **daemon thread** starts after patient login:
```java
Thread reminderThread = new Thread(() -> {
    Thread.sleep(3000); // wait 3 seconds
    List<Appointment> appts = apptService.getByPatient(patient.getId());
    // Check for today's approved appointments
    for (Appointment a : appts) {
        if (today.equals(a.getAppointmentDate()) && 
            a.getAppointmentStatus() == Status.APPROVED) {
            SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(...));
            break;
        }
    }
}, "ReminderThread");
reminderThread.setDaemon(true); // won't prevent JVM shutdown
reminderThread.start();
```

It's a **daemon thread** so it doesn't keep the JVM alive after the main window closes.

---

## Section 7: Architecture & Design

---

**Q20. Explain the layered architecture of MediSlot.**

**A:** MediSlot follows a 3-layer architecture:

```
┌─────────────────────────────────────────┐
│         UI Layer (Java Swing)           │  Screens, panels, dialogs
│  LoginScreen, AdminDashboard, etc.      │  No direct DB access
└─────────────────┬───────────────────────┘
                  │ calls
┌─────────────────▼───────────────────────┐
│         Service Layer                    │  Business logic
│  AuthService, AppointmentService, etc.  │  Validation, rules, JDBC queries
└─────────────────┬───────────────────────┘
                  │ uses
┌─────────────────▼───────────────────────┐
│         Data Layer (JDBC + MySQL)        │  PreparedStatement
│  DatabaseConnection + tables            │  SQL via JDBC driver
└─────────────────────────────────────────┘
```

**Benefits**:
- UI doesn't know SQL — service layer does
- Business logic is testable independently of UI
- Changing the database only requires changing the service layer

---

**Q21. What is the Appointment Status workflow?**

**A:**

```
Patient Books → PENDING
Doctor Approves → APPROVED → Patient attends → Doctor marks → COMPLETED
                                                Doctor adds PRESCRIPTION
Doctor Rejects → REJECTED
Patient/Doctor → CANCELLED (from PENDING or APPROVED only)
```

This is enforced in `AppointmentService.updateStatus()` and validated in `cancelAppointment()`.

---

**Q22. How does the role-based authentication work?**

**A:**
1. Login screen shows a role selector (`Patient`, `Doctor`, `Admin`)
2. `AuthService.login(role, identifier, password)` routes to the correct method
3. Each method queries the appropriate table with `PreparedStatement`
4. On success, a `User` object (Patient/Doctor/Admin) is returned
5. `SessionManager.getInstance().login(user)` stores the authenticated user
6. The correct dashboard is opened based on `user.getRole()`
7. `SessionManager` is checked by all panels to get the current user's data

```java
User user = authService.login(role, identifier, password);
SessionManager.getInstance().login(user);
// Then:
String role = SessionManager.getInstance().getUserRole(); // "Admin", "Doctor", or "Patient"
```

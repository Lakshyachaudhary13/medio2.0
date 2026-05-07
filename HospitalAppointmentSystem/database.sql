-- ============================================================
-- MediSlot Hospital Appointment Management System
-- Database Schema - MySQL
-- ============================================================

CREATE DATABASE IF NOT EXISTS hospital_management_system
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE hospital_management_system;

-- ============================================================
-- TABLE: admins
-- ============================================================
CREATE TABLE IF NOT EXISTS admins (
    admin_id    INT AUTO_INCREMENT PRIMARY KEY,
    username    VARCHAR(50)  NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,
    full_name   VARCHAR(100) NOT NULL DEFAULT 'Administrator',
    email       VARCHAR(100),
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- ============================================================
-- TABLE: doctors
-- ============================================================
CREATE TABLE IF NOT EXISTS doctors (
    doctor_id           INT AUTO_INCREMENT PRIMARY KEY,
    doctor_name         VARCHAR(100) NOT NULL,
    specialization      VARCHAR(100) NOT NULL,
    experience          INT          NOT NULL DEFAULT 0,
    consultation_fee    DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    availability_status ENUM('Available','Unavailable','On Leave') NOT NULL DEFAULT 'Available',
    phone               VARCHAR(15)  NOT NULL,
    email               VARCHAR(100) NOT NULL UNIQUE,
    qualification       VARCHAR(200),
    created_at          TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- ============================================================
-- TABLE: patients
-- ============================================================
CREATE TABLE IF NOT EXISTS patients (
    patient_id  INT AUTO_INCREMENT PRIMARY KEY,
    full_name   VARCHAR(100) NOT NULL,
    age         INT          NOT NULL,
    gender      ENUM('Male','Female','Other') NOT NULL,
    phone       VARCHAR(15)  NOT NULL,
    email       VARCHAR(100) NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,
    address     TEXT,
    blood_group VARCHAR(5),
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- ============================================================
-- TABLE: appointments
-- ============================================================
CREATE TABLE IF NOT EXISTS appointments (
    appointment_id      INT AUTO_INCREMENT PRIMARY KEY,
    patient_id          INT NOT NULL,
    doctor_id           INT NOT NULL,
    appointment_date    DATE NOT NULL,
    appointment_time    TIME NOT NULL,
    appointment_status  ENUM('Pending','Approved','Rejected','Completed','Cancelled') NOT NULL DEFAULT 'Pending',
    symptoms            TEXT,
    is_emergency        BOOLEAN DEFAULT FALSE,
    priority_level      INT DEFAULT 0,
    created_at          TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_appointment_patient FOREIGN KEY (patient_id) REFERENCES patients(patient_id) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_appointment_doctor  FOREIGN KEY (doctor_id)  REFERENCES doctors(doctor_id)  ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT uq_doctor_slot UNIQUE (doctor_id, appointment_date, appointment_time)
) ENGINE=InnoDB;

-- ============================================================
-- TABLE: prescriptions
-- ============================================================
CREATE TABLE IF NOT EXISTS prescriptions (
    prescription_id INT AUTO_INCREMENT PRIMARY KEY,
    appointment_id  INT NOT NULL UNIQUE,
    medicines       TEXT NOT NULL,
    notes           TEXT,
    next_visit_date DATE,
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_prescription_appointment FOREIGN KEY (appointment_id) REFERENCES appointments(appointment_id) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB;

-- ============================================================
-- INDEXES for performance
-- ============================================================
CREATE INDEX idx_appointments_patient   ON appointments(patient_id);
CREATE INDEX idx_appointments_doctor    ON appointments(doctor_id);
CREATE INDEX idx_appointments_date      ON appointments(appointment_date);
CREATE INDEX idx_appointments_status    ON appointments(appointment_status);
CREATE INDEX idx_doctors_specialization ON doctors(specialization);

-- ============================================================
-- SEED DATA
-- ============================================================

-- Default admin (password: Admin@123)
INSERT INTO admins (username, password, full_name, email) VALUES
('admin', 'Admin@123', 'System Administrator', 'admin@medislot.com');

-- Sample doctors
INSERT INTO doctors (doctor_name, specialization, experience, consultation_fee, availability_status, phone, email, qualification) VALUES
('Dr. Rajesh Kumar',    'Cardiology',        15, 800.00, 'Available',   '9876543210', 'rajesh.kumar@medislot.com',    'MD, DM Cardiology - AIIMS Delhi'),
('Dr. Priya Sharma',   'Neurology',         12, 900.00, 'Available',   '9876543211', 'priya.sharma@medislot.com',    'MD, DM Neurology - PGI Chandigarh'),
('Dr. Amit Patel',     'Orthopedics',       10, 700.00, 'Available',   '9876543212', 'amit.patel@medislot.com',      'MS Orthopedics - Grant Medical College'),
('Dr. Sunita Verma',   'Pediatrics',         8, 600.00, 'Available',   '9876543213', 'sunita.verma@medislot.com',    'MD Pediatrics - Lady Hardinge Hospital'),
('Dr. Vikram Singh',   'Dermatology',        6, 550.00, 'Available',   '9876543214', 'vikram.singh@medislot.com',    'MD Dermatology - Maulana Azad Medical'),
('Dr. Meena Iyer',     'Gynecology',        14, 750.00, 'Available',   '9876543215', 'meena.iyer@medislot.com',      'MS Gynecology - CMC Vellore'),
('Dr. Arun Nair',      'General Medicine',   5, 500.00, 'Available',   '9876543216', 'arun.nair@medislot.com',       'MBBS, MD General Medicine'),
('Dr. Kavita Joshi',   'Ophthalmology',      9, 650.00, 'On Leave',    '9876543217', 'kavita.joshi@medislot.com',    'MS Ophthalmology - AIIMS Bhopal'),
('Dr. Suresh Reddy',   'ENT',               11, 600.00, 'Available',   '9876543218', 'suresh.reddy@medislot.com',    'MS ENT - Osmania Medical College'),
('Dr. Pooja Gupta',    'Psychiatry',         7, 700.00, 'Available',   '9876543219', 'pooja.gupta@medislot.com',     'MD Psychiatry - NIMHANS Bangalore');

-- ============================================================
-- USEFUL VIEWS
-- ============================================================

CREATE OR REPLACE VIEW vw_appointment_details AS
SELECT
    a.appointment_id,
    p.full_name   AS patient_name,
    p.phone       AS patient_phone,
    p.email       AS patient_email,
    d.doctor_name,
    d.specialization,
    d.consultation_fee,
    a.appointment_date,
    a.appointment_time,
    a.appointment_status,
    a.symptoms,
    a.is_emergency,
    a.created_at
FROM appointments a
JOIN patients p ON a.patient_id = p.patient_id
JOIN doctors  d ON a.doctor_id  = d.doctor_id;

CREATE OR REPLACE VIEW vw_dashboard_stats AS
SELECT
    (SELECT COUNT(*) FROM doctors  WHERE availability_status = 'Available') AS available_doctors,
    (SELECT COUNT(*) FROM doctors)                                           AS total_doctors,
    (SELECT COUNT(*) FROM patients)                                          AS total_patients,
    (SELECT COUNT(*) FROM appointments WHERE appointment_date = CURDATE())   AS todays_appointments,
    (SELECT COUNT(*) FROM appointments WHERE appointment_status = 'Pending') AS pending_appointments,
    (SELECT COALESCE(SUM(d.consultation_fee),0)
     FROM appointments a JOIN doctors d ON a.doctor_id = d.doctor_id
     WHERE a.appointment_status = 'Completed')                               AS total_revenue;

package service;

import database.DatabaseConnection;
import exception.AuthenticationException;
import exception.DatabaseException;
import model.Admin;
import model.Doctor;
import model.Patient;
import model.User;

import java.sql.*;

/**
 * Authentication service — login and registration logic.
 * Uses PreparedStatement exclusively to prevent SQL injection.
 */
public class AuthService {

    /**
     * Authenticate a user by role, email/username, and password.
     * @return the authenticated User object
     */
    public User login(String role, String identifier, String password)
            throws AuthenticationException {
        try {
            switch (role) {
                case "Admin":   return loginAdmin(identifier, password);
                case "Doctor":  return loginDoctor(identifier, password);
                case "Patient": return loginPatient(identifier, password);
                default: throw new AuthenticationException("Invalid role: " + role);
            }
        } catch (SQLException e) {
            throw new AuthenticationException("Database error during login: " + e.getMessage(), e);
        }
    }

    private Admin loginAdmin(String username, String password) throws SQLException, AuthenticationException {
        String sql = "SELECT * FROM admins WHERE username = ? AND password = ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, username.trim());
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Admin(
                        rs.getInt("admin_id"),
                        rs.getString("username"),
                        rs.getString("password"),
                        rs.getString("full_name"),
                        rs.getString("email")
                    );
                }
            }
        }
        throw new AuthenticationException("Invalid admin credentials.");
    }

    private Doctor loginDoctor(String email, String password) throws SQLException, AuthenticationException {
        // Doctors authenticate with email — password stored in separate table
        // For simplicity, we check a doctor_auth table or use phone as password seed
        // Here we match email and a default pattern; extend as needed
        String sql = "SELECT * FROM doctors WHERE email = ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, email.trim().toLowerCase());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    // Simple password check — in production, use BCrypt
                    String storedPhone = rs.getString("phone");
                    // Default password = Doc@ + phone last 4 digits
                    String defaultPass = "Doc@" + storedPhone.substring(Math.max(0, storedPhone.length()-4));
                    if (!password.equals(defaultPass)) {
                        throw new AuthenticationException("Invalid doctor credentials.");
                    }
                    return new Doctor(
                        rs.getInt("doctor_id"),
                        rs.getString("doctor_name"),
                        rs.getString("specialization"),
                        rs.getInt("experience"),
                        rs.getDouble("consultation_fee"),
                        rs.getString("availability_status"),
                        rs.getString("phone"),
                        rs.getString("email"),
                        rs.getString("qualification"),
                        rs.getTimestamp("created_at")
                    );
                }
            }
        }
        throw new AuthenticationException("No doctor account found for this email.");
    }

    private Patient loginPatient(String email, String password) throws SQLException, AuthenticationException {
        String sql = "SELECT * FROM patients WHERE email = ? AND password = ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, email.trim().toLowerCase());
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Patient(
                        rs.getInt("patient_id"),
                        rs.getString("full_name"),
                        rs.getInt("age"),
                        rs.getString("gender"),
                        rs.getString("phone"),
                        rs.getString("email"),
                        rs.getString("password"),
                        rs.getString("address"),
                        rs.getString("blood_group"),
                        rs.getTimestamp("created_at")
                    );
                }
            }
        }
        throw new AuthenticationException("Invalid email or password.");
    }

    /**
     * Register a new patient account.
     */
    public boolean registerPatient(Patient patient) throws Exception {
        // Check duplicate email
        if (emailExistsInPatients(patient.getEmail())) {
            throw new Exception("An account with this email already exists.");
        }
        String sql = "INSERT INTO patients (full_name, age, gender, phone, email, password, address) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, patient.getFullName().trim());
            ps.setInt(2,    patient.getAge());
            ps.setString(3, patient.getGender());
            ps.setString(4, patient.getPhone().trim());
            ps.setString(5, patient.getEmail().trim().toLowerCase());
            ps.setString(6, patient.getPassword());
            ps.setString(7, patient.getAddress() != null ? patient.getAddress().trim() : "");
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Registration failed: " + e.getMessage(), e);
        }
    }

    private boolean emailExistsInPatients(String email) throws SQLException {
        String sql = "SELECT COUNT(*) FROM patients WHERE email = ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, email.trim().toLowerCase());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }
}

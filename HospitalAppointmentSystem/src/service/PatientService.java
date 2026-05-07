package service;

import database.DatabaseConnection;
import exception.DatabaseException;
import model.Patient;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Patient CRUD operations using JDBC PreparedStatement.
 */
public class PatientService {

    public Patient getById(int patientId) {
        String sql = "SELECT * FROM patients WHERE patient_id = ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, patientId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to fetch patient: " + e.getMessage(), e);
        }
        return null;
    }

    public List<Patient> getAll() {
        List<Patient> list = new ArrayList<>();
        String sql = "SELECT * FROM patients ORDER BY created_at DESC";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            throw new DatabaseException("Failed to fetch patients: " + e.getMessage(), e);
        }
        return list;
    }

    public List<Patient> search(String keyword) {
        List<Patient> list = new ArrayList<>();
        String sql = "SELECT * FROM patients WHERE full_name LIKE ? OR email LIKE ? OR phone LIKE ? ORDER BY full_name";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            String kw = "%" + keyword + "%";
            ps.setString(1, kw);
            ps.setString(2, kw);
            ps.setString(3, kw);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Search failed: " + e.getMessage(), e);
        }
        return list;
    }

    public boolean updateProfile(Patient patient) {
        String sql = "UPDATE patients SET full_name=?, age=?, gender=?, phone=?, address=?, blood_group=? " +
                     "WHERE patient_id=?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, patient.getFullName().trim());
            ps.setInt(2,    patient.getAge());
            ps.setString(3, patient.getGender());
            ps.setString(4, patient.getPhone().trim());
            ps.setString(5, patient.getAddress() != null ? patient.getAddress().trim() : "");
            ps.setString(6, patient.getBloodGroup() != null ? patient.getBloodGroup() : "");
            ps.setInt(7,    patient.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Profile update failed: " + e.getMessage(), e);
        }
    }

    public boolean changePassword(int patientId, String oldPassword, String newPassword) throws Exception {
        String check = "SELECT COUNT(*) FROM patients WHERE patient_id=? AND password=?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(check)) {
            ps.setInt(1, patientId);
            ps.setString(2, oldPassword);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next() || rs.getInt(1) == 0) {
                    throw new Exception("Current password is incorrect.");
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Password check failed: " + e.getMessage(), e);
        }
        String sql = "UPDATE patients SET password=? WHERE patient_id=?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, newPassword);
            ps.setInt(2, patientId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Password update failed: " + e.getMessage(), e);
        }
    }

    public int getTotalCount() {
        String sql = "SELECT COUNT(*) FROM patients";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            throw new DatabaseException("Count query failed: " + e.getMessage(), e);
        }
        return 0;
    }

    private Patient mapRow(ResultSet rs) throws SQLException {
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

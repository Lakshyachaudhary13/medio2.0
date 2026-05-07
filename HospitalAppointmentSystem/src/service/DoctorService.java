package service;

import database.DatabaseConnection;
import exception.DatabaseException;
import model.Doctor;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Doctor CRUD and business logic operations.
 */
public class DoctorService {

    public boolean addDoctor(Doctor doctor) {
        String sql = "INSERT INTO doctors (doctor_name, specialization, experience, consultation_fee, " +
                     "availability_status, phone, email, qualification) VALUES (?,?,?,?,?,?,?,?)";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, doctor.getDoctorName().trim());
            ps.setString(2, doctor.getSpecialization().trim());
            ps.setInt(3,    doctor.getExperience());
            ps.setDouble(4, doctor.getConsultationFee());
            ps.setString(5, doctor.getAvailabilityStatus() != null ? doctor.getAvailabilityStatus() : "Available");
            ps.setString(6, doctor.getPhone().trim());
            ps.setString(7, doctor.getEmail().trim().toLowerCase());
            ps.setString(8, doctor.getQualification() != null ? doctor.getQualification().trim() : "");
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                throw new DatabaseException("A doctor with this email already exists.", e);
            }
            throw new DatabaseException("Failed to add doctor: " + e.getMessage(), e);
        }
    }

    public boolean updateDoctor(Doctor doctor) {
        String sql = "UPDATE doctors SET doctor_name=?, specialization=?, experience=?, " +
                     "consultation_fee=?, availability_status=?, phone=?, email=?, qualification=? " +
                     "WHERE doctor_id=?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, doctor.getDoctorName().trim());
            ps.setString(2, doctor.getSpecialization().trim());
            ps.setInt(3,    doctor.getExperience());
            ps.setDouble(4, doctor.getConsultationFee());
            ps.setString(5, doctor.getAvailabilityStatus());
            ps.setString(6, doctor.getPhone().trim());
            ps.setString(7, doctor.getEmail().trim().toLowerCase());
            ps.setString(8, doctor.getQualification() != null ? doctor.getQualification().trim() : "");
            ps.setInt(9,    doctor.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to update doctor: " + e.getMessage(), e);
        }
    }

    public boolean deleteDoctor(int doctorId) {
        String sql = "DELETE FROM doctors WHERE doctor_id=?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, doctorId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to delete doctor: " + e.getMessage(), e);
        }
    }

    public Doctor getById(int doctorId) {
        String sql = "SELECT * FROM doctors WHERE doctor_id=?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, doctorId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to fetch doctor: " + e.getMessage(), e);
        }
        return null;
    }

    public List<Doctor> getAll() {
        List<Doctor> list = new ArrayList<>();
        String sql = "SELECT * FROM doctors ORDER BY doctor_name";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            throw new DatabaseException("Failed to fetch doctors: " + e.getMessage(), e);
        }
        return list;
    }

    public List<Doctor> getAvailable() {
        List<Doctor> list = new ArrayList<>();
        String sql = "SELECT * FROM doctors WHERE availability_status='Available' ORDER BY doctor_name";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            throw new DatabaseException("Failed to fetch available doctors: " + e.getMessage(), e);
        }
        return list;
    }

    public List<Doctor> searchBySpecialization(String specialization) {
        List<Doctor> list = new ArrayList<>();
        String sql = "SELECT * FROM doctors WHERE specialization LIKE ? ORDER BY doctor_name";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, "%" + specialization + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Search failed: " + e.getMessage(), e);
        }
        return list;
    }

    public List<Doctor> search(String keyword) {
        List<Doctor> list = new ArrayList<>();
        String sql = "SELECT * FROM doctors WHERE doctor_name LIKE ? OR specialization LIKE ? OR email LIKE ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            String kw = "%" + keyword + "%";
            ps.setString(1, kw); ps.setString(2, kw); ps.setString(3, kw);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Search failed: " + e.getMessage(), e);
        }
        return list;
    }

    public boolean updateAvailability(int doctorId, String status) {
        String sql = "UPDATE doctors SET availability_status=? WHERE doctor_id=?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, doctorId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to update availability: " + e.getMessage(), e);
        }
    }

    public int getTotalCount() {
        String sql = "SELECT COUNT(*) FROM doctors";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { throw new DatabaseException("Count failed", e); }
        return 0;
    }

    public int getAvailableCount() {
        String sql = "SELECT COUNT(*) FROM doctors WHERE availability_status='Available'";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { throw new DatabaseException("Count failed", e); }
        return 0;
    }

    /** Returns distinct specializations for filter dropdowns. */
    public List<String> getSpecializations() {
        List<String> list = new ArrayList<>();
        list.add("All Specializations");
        String sql = "SELECT DISTINCT specialization FROM doctors ORDER BY specialization";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(rs.getString(1));
        } catch (SQLException e) { throw new DatabaseException("Query failed", e); }
        return list;
    }

    /** Revenue by doctor — for admin reports. */
    public Map<String, Double> getRevenueByDoctor() {
        Map<String, Double> map = new HashMap<>();
        String sql = "SELECT d.doctor_name, COALESCE(SUM(d.consultation_fee),0) as revenue " +
                     "FROM appointments a JOIN doctors d ON a.doctor_id=d.doctor_id " +
                     "WHERE a.appointment_status='Completed' GROUP BY d.doctor_id, d.doctor_name";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) map.put(rs.getString(1), rs.getDouble(2));
        } catch (SQLException e) { throw new DatabaseException("Revenue query failed", e); }
        return map;
    }

    private Doctor mapRow(ResultSet rs) throws SQLException {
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

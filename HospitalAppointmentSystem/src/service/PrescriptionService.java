package service;

import database.DatabaseConnection;
import exception.DatabaseException;
import model.Prescription;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Prescription management — JDBC operations.
 */
public class PrescriptionService {

    public boolean addPrescription(Prescription p) {
        String sql = "INSERT INTO prescriptions (appointment_id, medicines, notes, next_visit_date) " +
                     "VALUES (?,?,?,?)";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, p.getAppointmentId());
            ps.setString(2, p.getMedicines().trim());
            ps.setString(3, p.getNotes() != null ? p.getNotes().trim() : "");
            if (p.getNextVisitDate() != null) {
                ps.setDate(4, p.getNextVisitDate());
            } else {
                ps.setNull(4, Types.DATE);
            }
            return ps.executeUpdate() > 0;
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new DatabaseException("Prescription already exists for this appointment.", e);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to save prescription: " + e.getMessage(), e);
        }
    }

    public boolean updatePrescription(Prescription p) {
        String sql = "UPDATE prescriptions SET medicines=?, notes=?, next_visit_date=? WHERE prescription_id=?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, p.getMedicines().trim());
            ps.setString(2, p.getNotes() != null ? p.getNotes().trim() : "");
            if (p.getNextVisitDate() != null) {
                ps.setDate(3, p.getNextVisitDate());
            } else {
                ps.setNull(3, Types.DATE);
            }
            ps.setInt(4, p.getPrescriptionId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to update prescription: " + e.getMessage(), e);
        }
    }

    public Prescription getByAppointmentId(int appointmentId) {
        String sql = "SELECT pr.*, p.full_name AS patient_name, d.doctor_name, " +
                     "a.appointment_date " +
                     "FROM prescriptions pr " +
                     "JOIN appointments a ON pr.appointment_id=a.appointment_id " +
                     "JOIN patients p ON a.patient_id=p.patient_id " +
                     "JOIN doctors  d ON a.doctor_id=d.doctor_id " +
                     "WHERE pr.appointment_id=?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, appointmentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (SQLException e) {
            throw new DatabaseException("Fetch prescription failed: " + e.getMessage(), e);
        }
        return null;
    }

    public List<Prescription> getByPatientId(int patientId) {
        List<Prescription> list = new ArrayList<>();
        String sql = "SELECT pr.*, p.full_name AS patient_name, d.doctor_name, " +
                     "a.appointment_date " +
                     "FROM prescriptions pr " +
                     "JOIN appointments a ON pr.appointment_id=a.appointment_id " +
                     "JOIN patients p ON a.patient_id=p.patient_id " +
                     "JOIN doctors  d ON a.doctor_id=d.doctor_id " +
                     "WHERE a.patient_id=? ORDER BY pr.created_at DESC";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, patientId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Fetch prescriptions failed: " + e.getMessage(), e);
        }
        return list;
    }

    public List<Prescription> getAll() {
        List<Prescription> list = new ArrayList<>();
        String sql = "SELECT pr.*, p.full_name AS patient_name, d.doctor_name, " +
                     "a.appointment_date " +
                     "FROM prescriptions pr " +
                     "JOIN appointments a ON pr.appointment_id=a.appointment_id " +
                     "JOIN patients p ON a.patient_id=p.patient_id " +
                     "JOIN doctors  d ON a.doctor_id=d.doctor_id " +
                     "ORDER BY pr.created_at DESC";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            throw new DatabaseException("Fetch all prescriptions failed: " + e.getMessage(), e);
        }
        return list;
    }

    private Prescription mapRow(ResultSet rs) throws SQLException {
        Prescription p = new Prescription();
        p.setPrescriptionId(rs.getInt("prescription_id"));
        p.setAppointmentId(rs.getInt("appointment_id"));
        p.setMedicines(rs.getString("medicines"));
        p.setNotes(rs.getString("notes"));
        p.setNextVisitDate(rs.getDate("next_visit_date"));
        p.setCreatedAt(rs.getTimestamp("created_at"));
        try { p.setPatientName(rs.getString("patient_name")); } catch (SQLException ignored) {}
        try { p.setDoctorName(rs.getString("doctor_name")); } catch (SQLException ignored) {}
        try {
            java.sql.Date d = rs.getDate("appointment_date");
            p.setAppointmentDateStr(d != null ? d.toString() : "");
        } catch (SQLException ignored) {}
        return p;
    }
}

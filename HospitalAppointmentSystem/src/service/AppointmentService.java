package service;

import database.DatabaseConnection;
import exception.AppointmentException;
import exception.DatabaseException;
import model.Appointment;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.PriorityQueue;

/**
 * Appointment business logic.
 * Demonstrates: Collections (ArrayList, PriorityQueue for emergency),
 * JDBC PreparedStatement, custom Exception handling.
 */
public class AppointmentService {

    /**
     * Book an appointment with double-booking prevention.
     * Emergency cases use priority queue handling.
     */
    public int bookAppointment(Appointment appt) throws AppointmentException {
        // 1. Check doctor availability
        checkDoctorAvailable(appt.getDoctorId());

        // 2. Prevent double booking — unique constraint + explicit check
        if (isSlotTaken(appt.getDoctorId(), appt.getAppointmentDate(), appt.getAppointmentTime())) {
            throw new AppointmentException(
                "This doctor already has an appointment at " + appt.getAppointmentTime() +
                " on " + appt.getAppointmentDate() + ". Please choose a different time slot.",
                AppointmentException.Type.DOUBLE_BOOKING
            );
        }

        String sql = "INSERT INTO appointments (patient_id, doctor_id, appointment_date, " +
                     "appointment_time, appointment_status, symptoms, is_emergency, priority_level) " +
                     "VALUES (?,?,?,?,?,?,?,?)";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1,    appt.getPatientId());
            ps.setInt(2,    appt.getDoctorId());
            ps.setDate(3,   appt.getAppointmentDate());
            ps.setTime(4,   appt.getAppointmentTime());
            ps.setString(5, "Pending");
            ps.setString(6, appt.getSymptoms() != null ? appt.getSymptoms().trim() : "");
            ps.setBoolean(7,appt.isEmergency());
            ps.setInt(8,    appt.isEmergency() ? 10 : 0);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new AppointmentException(
                "This time slot is already booked for the selected doctor.",
                AppointmentException.Type.DOUBLE_BOOKING
            );
        } catch (SQLException e) {
            throw new DatabaseException("Failed to book appointment: " + e.getMessage(), e);
        }
        return -1;
    }

    public boolean updateStatus(int appointmentId, String status) {
        String sql = "UPDATE appointments SET appointment_status=? WHERE appointment_id=?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, appointmentId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Status update failed: " + e.getMessage(), e);
        }
    }

    public boolean cancelAppointment(int appointmentId, int patientId) throws AppointmentException {
        // Verify ownership
        Appointment appt = getById(appointmentId);
        if (appt == null || appt.getPatientId() != patientId) {
            throw new AppointmentException("Unauthorized to cancel this appointment.",
                AppointmentException.Type.UNAUTHORIZED);
        }
        if (appt.getAppointmentStatus() == Appointment.Status.CANCELLED) {
            throw new AppointmentException("Appointment is already cancelled.",
                AppointmentException.Type.ALREADY_CANCELLED);
        }
        return updateStatus(appointmentId, "Cancelled");
    }

    public Appointment getById(int appointmentId) {
        String sql = "SELECT a.*, p.full_name AS patient_name, p.phone AS patient_phone, " +
                     "p.email AS patient_email, d.doctor_name, d.specialization, d.consultation_fee " +
                     "FROM appointments a " +
                     "JOIN patients p ON a.patient_id=p.patient_id " +
                     "JOIN doctors  d ON a.doctor_id=d.doctor_id " +
                     "WHERE a.appointment_id=?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, appointmentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (SQLException e) {
            throw new DatabaseException("Fetch failed: " + e.getMessage(), e);
        }
        return null;
    }

    public List<Appointment> getByPatient(int patientId) {
        return queryList(
            "SELECT a.*, p.full_name AS patient_name, p.phone AS patient_phone, " +
            "p.email AS patient_email, d.doctor_name, d.specialization, d.consultation_fee " +
            "FROM appointments a " +
            "JOIN patients p ON a.patient_id=p.patient_id " +
            "JOIN doctors  d ON a.doctor_id=d.doctor_id " +
            "WHERE a.patient_id=? ORDER BY a.appointment_date DESC, a.appointment_time DESC",
            patientId);
    }

    public List<Appointment> getByDoctor(int doctorId) {
        return queryList(
            "SELECT a.*, p.full_name AS patient_name, p.phone AS patient_phone, " +
            "p.email AS patient_email, d.doctor_name, d.specialization, d.consultation_fee " +
            "FROM appointments a " +
            "JOIN patients p ON a.patient_id=p.patient_id " +
            "JOIN doctors  d ON a.doctor_id=d.doctor_id " +
            "WHERE a.doctor_id=? ORDER BY a.is_emergency DESC, a.appointment_date ASC, a.appointment_time ASC",
            doctorId);
    }

    public List<Appointment> getAll() {
        List<Appointment> list = new ArrayList<>();
        String sql = "SELECT a.*, p.full_name AS patient_name, p.phone AS patient_phone, " +
                     "p.email AS patient_email, d.doctor_name, d.specialization, d.consultation_fee " +
                     "FROM appointments a " +
                     "JOIN patients p ON a.patient_id=p.patient_id " +
                     "JOIN doctors  d ON a.doctor_id=d.doctor_id " +
                     "ORDER BY a.created_at DESC";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            throw new DatabaseException("Fetch all failed: " + e.getMessage(), e);
        }
        return list;
    }

    public List<Appointment> getTodaysAppointments() {
        List<Appointment> list = new ArrayList<>();
        String sql = "SELECT a.*, p.full_name AS patient_name, p.phone AS patient_phone, " +
                     "p.email AS patient_email, d.doctor_name, d.specialization, d.consultation_fee " +
                     "FROM appointments a " +
                     "JOIN patients p ON a.patient_id=p.patient_id " +
                     "JOIN doctors  d ON a.doctor_id=d.doctor_id " +
                     "WHERE a.appointment_date=CURDATE() " +
                     "ORDER BY a.is_emergency DESC, a.appointment_time ASC";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            throw new DatabaseException("Fetch today failed: " + e.getMessage(), e);
        }
        return list;
    }

    /** Filter appointments by status, date range, or doctor. */
    public List<Appointment> filter(String status, String dateFrom, String dateTo, Integer doctorId) {
        List<Appointment> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
            "SELECT a.*, p.full_name AS patient_name, p.phone AS patient_phone, " +
            "p.email AS patient_email, d.doctor_name, d.specialization, d.consultation_fee " +
            "FROM appointments a " +
            "JOIN patients p ON a.patient_id=p.patient_id " +
            "JOIN doctors  d ON a.doctor_id=d.doctor_id WHERE 1=1"
        );
        List<Object> params = new ArrayList<>();
        if (status != null && !status.isEmpty() && !"All".equals(status)) {
            sql.append(" AND a.appointment_status=?");
            params.add(status);
        }
        if (dateFrom != null && !dateFrom.isEmpty()) {
            sql.append(" AND a.appointment_date>=?");
            params.add(java.sql.Date.valueOf(dateFrom));
        }
        if (dateTo != null && !dateTo.isEmpty()) {
            sql.append(" AND a.appointment_date<=?");
            params.add(java.sql.Date.valueOf(dateTo));
        }
        if (doctorId != null && doctorId > 0) {
            sql.append(" AND a.doctor_id=?");
            params.add(doctorId);
        }
        sql.append(" ORDER BY a.appointment_date DESC, a.appointment_time DESC");
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                Object p = params.get(i);
                if (p instanceof String) ps.setString(i+1, (String)p);
                else if (p instanceof java.sql.Date) ps.setDate(i+1, (java.sql.Date)p);
                else if (p instanceof Integer) ps.setInt(i+1, (Integer)p);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Filter failed: " + e.getMessage(), e);
        }
        return list;
    }

    /** Emergency priority queue — returns sorted emergency appointments. */
    public PriorityQueue<Appointment> getEmergencyQueue(int doctorId) {
        PriorityQueue<Appointment> queue = new PriorityQueue<>((a, b) ->
            Integer.compare(b.getPriorityLevel(), a.getPriorityLevel())
        );
        String sql = "SELECT a.*, p.full_name AS patient_name, p.phone AS patient_phone, " +
                     "p.email AS patient_email, d.doctor_name, d.specialization, d.consultation_fee " +
                     "FROM appointments a " +
                     "JOIN patients p ON a.patient_id=p.patient_id " +
                     "JOIN doctors  d ON a.doctor_id=d.doctor_id " +
                     "WHERE a.doctor_id=? AND a.is_emergency=TRUE AND a.appointment_status='Pending'";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, doctorId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) queue.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Emergency queue fetch failed", e);
        }
        return queue;
    }

    public int getTotalCount() {
        return getCount("SELECT COUNT(*) FROM appointments");
    }

    public int getTodayCount() {
        return getCount("SELECT COUNT(*) FROM appointments WHERE appointment_date=CURDATE()");
    }

    public int getPendingCount() {
        return getCount("SELECT COUNT(*) FROM appointments WHERE appointment_status='Pending'");
    }

    public double getTotalRevenue() {
        String sql = "SELECT COALESCE(SUM(d.consultation_fee),0) FROM appointments a " +
                     "JOIN doctors d ON a.doctor_id=d.doctor_id WHERE a.appointment_status='Completed'";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getDouble(1);
        } catch (SQLException e) { throw new DatabaseException("Revenue query failed", e); }
        return 0;
    }

    private int getCount(String sql) {
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { throw new DatabaseException("Count failed", e); }
        return 0;
    }

    private boolean isSlotTaken(int doctorId, java.sql.Date date, java.sql.Time time) {
        String sql = "SELECT COUNT(*) FROM appointments WHERE doctor_id=? AND appointment_date=? " +
                     "AND appointment_time=? AND appointment_status NOT IN ('Cancelled','Rejected')";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, doctorId);
            ps.setDate(2, date);
            ps.setTime(3, time);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Slot check failed", e);
        }
    }

    private void checkDoctorAvailable(int doctorId) throws AppointmentException {
        String sql = "SELECT availability_status FROM doctors WHERE doctor_id=?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, doctorId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String status = rs.getString(1);
                    if (!"Available".equals(status)) {
                        throw new AppointmentException(
                            "Doctor is currently " + status + " and cannot accept appointments.",
                            AppointmentException.Type.DOCTOR_UNAVAILABLE
                        );
                    }
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Doctor availability check failed", e);
        }
    }

    private List<Appointment> queryList(String sql, int id) {
        List<Appointment> list = new ArrayList<>();
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Query failed: " + e.getMessage(), e);
        }
        return list;
    }

    private Appointment mapRow(ResultSet rs) throws SQLException {
        Appointment a = new Appointment();
        a.setAppointmentId(rs.getInt("appointment_id"));
        a.setPatientId(rs.getInt("patient_id"));
        a.setDoctorId(rs.getInt("doctor_id"));
        a.setAppointmentDate(rs.getDate("appointment_date"));
        a.setAppointmentTime(rs.getTime("appointment_time"));
        a.setAppointmentStatus(Appointment.Status.fromString(rs.getString("appointment_status")));
        a.setSymptoms(rs.getString("symptoms"));
        a.setEmergency(rs.getBoolean("is_emergency"));
        a.setPriorityLevel(rs.getInt("priority_level"));
        a.setCreatedAt(rs.getTimestamp("created_at"));
        // Joined fields
        try { a.setPatientName(rs.getString("patient_name")); } catch (SQLException ignored) {}
        try { a.setPatientPhone(rs.getString("patient_phone")); } catch (SQLException ignored) {}
        try { a.setPatientEmail(rs.getString("patient_email")); } catch (SQLException ignored) {}
        try { a.setDoctorName(rs.getString("doctor_name")); } catch (SQLException ignored) {}
        try { a.setSpecialization(rs.getString("specialization")); } catch (SQLException ignored) {}
        try { a.setConsultationFee(rs.getDouble("consultation_fee")); } catch (SQLException ignored) {}
        return a;
    }
}

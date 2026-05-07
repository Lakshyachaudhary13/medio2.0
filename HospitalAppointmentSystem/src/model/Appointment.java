package model;

import java.sql.Date;
import java.sql.Time;
import java.sql.Timestamp;

/**
 * Appointment model with status workflow management.
 */
public class Appointment {
    public enum Status {
        PENDING, APPROVED, REJECTED, COMPLETED, CANCELLED;

        public static Status fromString(String s) {
            switch (s.toUpperCase()) {
                case "PENDING":   return PENDING;
                case "APPROVED":  return APPROVED;
                case "REJECTED":  return REJECTED;
                case "COMPLETED": return COMPLETED;
                case "CANCELLED": return CANCELLED;
                default: throw new IllegalArgumentException("Unknown status: " + s);
            }
        }

        public String display() {
            String s = name();
            return s.charAt(0) + s.substring(1).toLowerCase();
        }
    }

    private int       appointmentId;
    private int       patientId;
    private int       doctorId;
    private Date      appointmentDate;
    private Time      appointmentTime;
    private Status    appointmentStatus;
    private String    symptoms;
    private boolean   isEmergency;
    private int       priorityLevel;
    private Timestamp createdAt;

    // Joined display fields (from views)
    private String patientName;
    private String doctorName;
    private String specialization;
    private double consultationFee;
    private String patientPhone;
    private String patientEmail;

    public Appointment() {}

    public Appointment(int patientId, int doctorId, Date appointmentDate,
                       Time appointmentTime, String symptoms, boolean isEmergency) {
        this.patientId       = patientId;
        this.doctorId        = doctorId;
        this.appointmentDate = appointmentDate;
        this.appointmentTime = appointmentTime;
        this.symptoms        = symptoms;
        this.isEmergency     = isEmergency;
        this.priorityLevel   = isEmergency ? 10 : 0;
        this.appointmentStatus = Status.PENDING;
    }

    // Getters
    public int       getAppointmentId()     { return appointmentId; }
    public int       getPatientId()         { return patientId; }
    public int       getDoctorId()          { return doctorId; }
    public Date      getAppointmentDate()   { return appointmentDate; }
    public Time      getAppointmentTime()   { return appointmentTime; }
    public Status    getAppointmentStatus() { return appointmentStatus; }
    public String    getSymptoms()          { return symptoms; }
    public boolean   isEmergency()          { return isEmergency; }
    public int       getPriorityLevel()     { return priorityLevel; }
    public Timestamp getCreatedAt()         { return createdAt; }
    public String    getPatientName()       { return patientName; }
    public String    getDoctorName()        { return doctorName; }
    public String    getSpecialization()    { return specialization; }
    public double    getConsultationFee()   { return consultationFee; }
    public String    getPatientPhone()      { return patientPhone; }
    public String    getPatientEmail()      { return patientEmail; }

    // Setters
    public void setAppointmentId(int id)          { this.appointmentId     = id; }
    public void setPatientId(int id)              { this.patientId         = id; }
    public void setDoctorId(int id)               { this.doctorId          = id; }
    public void setAppointmentDate(Date d)        { this.appointmentDate   = d; }
    public void setAppointmentTime(Time t)        { this.appointmentTime   = t; }
    public void setAppointmentStatus(Status s)    { this.appointmentStatus = s; }
    public void setSymptoms(String s)             { this.symptoms          = s; }
    public void setEmergency(boolean e)           { this.isEmergency       = e; }
    public void setPriorityLevel(int p)           { this.priorityLevel     = p; }
    public void setCreatedAt(Timestamp t)         { this.createdAt         = t; }
    public void setPatientName(String n)          { this.patientName       = n; }
    public void setDoctorName(String n)           { this.doctorName        = n; }
    public void setSpecialization(String s)       { this.specialization    = s; }
    public void setConsultationFee(double f)      { this.consultationFee   = f; }
    public void setPatientPhone(String p)         { this.patientPhone      = p; }
    public void setPatientEmail(String e)         { this.patientEmail      = e; }

    @Override
    public String toString() {
        return "Appointment{id=" + appointmentId + ", patient=" + patientName +
               ", doctor=" + doctorName + ", date=" + appointmentDate +
               ", status=" + appointmentStatus + "}";
    }
}

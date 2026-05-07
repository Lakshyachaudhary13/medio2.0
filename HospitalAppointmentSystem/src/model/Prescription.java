package model;

import java.sql.Date;
import java.sql.Timestamp;

/**
 * Prescription model linked to a completed appointment.
 */
public class Prescription {
    private int       prescriptionId;
    private int       appointmentId;
    private String    medicines;
    private String    notes;
    private Date      nextVisitDate;
    private Timestamp createdAt;

    // Joined display fields
    private String patientName;
    private String doctorName;
    private String appointmentDateStr;

    public Prescription() {}

    public Prescription(int appointmentId, String medicines, String notes, Date nextVisitDate) {
        this.appointmentId = appointmentId;
        this.medicines     = medicines;
        this.notes         = notes;
        this.nextVisitDate = nextVisitDate;
    }

    // Getters
    public int       getPrescriptionId()    { return prescriptionId; }
    public int       getAppointmentId()     { return appointmentId; }
    public String    getMedicines()         { return medicines; }
    public String    getNotes()             { return notes; }
    public Date      getNextVisitDate()     { return nextVisitDate; }
    public Timestamp getCreatedAt()         { return createdAt; }
    public String    getPatientName()       { return patientName; }
    public String    getDoctorName()        { return doctorName; }
    public String    getAppointmentDateStr(){ return appointmentDateStr; }

    // Setters
    public void setPrescriptionId(int id)       { this.prescriptionId    = id; }
    public void setAppointmentId(int id)        { this.appointmentId     = id; }
    public void setMedicines(String m)          { this.medicines         = m; }
    public void setNotes(String n)              { this.notes             = n; }
    public void setNextVisitDate(Date d)        { this.nextVisitDate     = d; }
    public void setCreatedAt(Timestamp t)       { this.createdAt         = t; }
    public void setPatientName(String n)        { this.patientName       = n; }
    public void setDoctorName(String n)         { this.doctorName        = n; }
    public void setAppointmentDateStr(String s) { this.appointmentDateStr = s; }
}

package model;

import java.sql.Timestamp;

/**
 * Doctor model — extends User (Inheritance).
 */
public class Doctor extends User {
    private String    doctorName;
    private String    specialization;
    private int       experience;
    private double    consultationFee;
    private String    availabilityStatus;
    private String    qualification;
    private Timestamp createdAt;

    public Doctor() { super(); }

    public Doctor(int id, String doctorName, String specialization,
                  int experience, double consultationFee,
                  String availabilityStatus, String phone, String email,
                  String qualification, Timestamp createdAt) {
        super(id, email, phone);
        this.doctorName         = doctorName;
        this.specialization     = specialization;
        this.experience         = experience;
        this.consultationFee    = consultationFee;
        this.availabilityStatus = availabilityStatus;
        this.qualification      = qualification;
        this.createdAt          = createdAt;
    }

    @Override public String getDisplayName() { return doctorName; }
    @Override public String getRole()        { return "Doctor"; }

    // Getters
    public String    getDoctorName()         { return doctorName; }
    public String    getSpecialization()     { return specialization; }
    public int       getExperience()         { return experience; }
    public double    getConsultationFee()    { return consultationFee; }
    public String    getAvailabilityStatus() { return availabilityStatus; }
    public String    getQualification()      { return qualification; }
    public Timestamp getCreatedAt()          { return createdAt; }

    // Setters
    public void setDoctorName(String n)          { this.doctorName         = n; }
    public void setSpecialization(String s)      { this.specialization     = s; }
    public void setExperience(int e)             { this.experience         = e; }
    public void setConsultationFee(double f)     { this.consultationFee    = f; }
    public void setAvailabilityStatus(String s)  { this.availabilityStatus = s; }
    public void setQualification(String q)       { this.qualification      = q; }
    public void setCreatedAt(Timestamp t)        { this.createdAt          = t; }

    @Override
    public String toString() {
        return doctorName + " (" + specialization + ")";
    }
}

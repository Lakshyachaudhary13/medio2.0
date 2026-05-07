package model;

import java.sql.Timestamp;

/**
 * Patient model — extends User (Inheritance).
 * Encapsulates all patient-related data.
 */
public class Patient extends User {
    private String    fullName;
    private int       age;
    private String    gender;
    private String    password;
    private String    address;
    private String    bloodGroup;
    private Timestamp createdAt;

    // Default constructor
    public Patient() { super(); }

    // Full constructor
    public Patient(int id, String fullName, int age, String gender,
                   String phone, String email, String password,
                   String address, String bloodGroup, Timestamp createdAt) {
        super(id, email, phone);
        this.fullName   = fullName;
        this.age        = age;
        this.gender     = gender;
        this.password   = password;
        this.address    = address;
        this.bloodGroup = bloodGroup;
        this.createdAt  = createdAt;
    }

    // Constructor for registration
    public Patient(String fullName, int age, String gender,
                   String phone, String email, String password, String address) {
        super(0, email, phone);
        this.fullName = fullName;
        this.age      = age;
        this.gender   = gender;
        this.password = password;
        this.address  = address;
    }

    // Abstract method implementations (Polymorphism)
    @Override public String getDisplayName() { return fullName; }
    @Override public String getRole()        { return "Patient"; }

    // Getters
    public String    getFullName()   { return fullName; }
    public int       getAge()        { return age; }
    public String    getGender()     { return gender; }
    public String    getPassword()   { return password; }
    public String    getAddress()    { return address; }
    public String    getBloodGroup() { return bloodGroup; }
    public Timestamp getCreatedAt()  { return createdAt; }

    // Setters
    public void setFullName(String fullName)     { this.fullName   = fullName; }
    public void setAge(int age)                  { this.age        = age; }
    public void setGender(String gender)         { this.gender     = gender; }
    public void setPassword(String password)     { this.password   = password; }
    public void setAddress(String address)       { this.address    = address; }
    public void setBloodGroup(String bloodGroup) { this.bloodGroup = bloodGroup; }
    public void setCreatedAt(Timestamp t)        { this.createdAt  = t; }

    @Override
    public String toString() {
        return "Patient{id=" + id + ", name='" + fullName + "', age=" + age +
               ", gender='" + gender + "', email='" + email + "'}";
    }
}

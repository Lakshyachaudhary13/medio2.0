package util;

import model.User;
import model.Patient;
import model.Doctor;
import model.Admin;

/**
 * Singleton session manager — holds authenticated user across screens.
 * Demonstrates Singleton pattern and encapsulation.
 */
public class SessionManager {
    private static SessionManager instance;

    private User    currentUser;
    private int     userId;
    private String  userRole;  // "Admin", "Doctor", "Patient"
    private boolean loggedIn;

    private SessionManager() {}

    public static SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();
        }
        return instance;
    }

    public void login(User user) {
        this.currentUser = user;
        this.userId      = user.getId();
        this.userRole    = user.getRole();
        this.loggedIn    = true;
    }

    public void logout() {
        this.currentUser = null;
        this.userId      = 0;
        this.userRole    = null;
        this.loggedIn    = false;
    }

    public boolean isLoggedIn()    { return loggedIn; }
    public User    getCurrentUser(){ return currentUser; }
    public int     getUserId()     { return userId; }
    public String  getUserRole()   { return userRole; }

    public Patient  getPatient()   { return (Patient)  currentUser; }
    public Doctor   getDoctor()    { return (Doctor)   currentUser; }
    public Admin    getAdmin()     { return (Admin)    currentUser; }

    public boolean isAdmin()       { return "Admin".equals(userRole); }
    public boolean isDoctor()      { return "Doctor".equals(userRole); }
    public boolean isPatient()     { return "Patient".equals(userRole); }
}

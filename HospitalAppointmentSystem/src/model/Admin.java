package model;

/**
 * Admin model — extends User (Inheritance).
 */
public class Admin extends User {
    private String username;
    private String password;
    private String fullName;

    public Admin() { super(); }

    public Admin(int id, String username, String password, String fullName, String email) {
        super(id, email, "");
        this.username = username;
        this.password = password;
        this.fullName = fullName;
    }

    @Override public String getDisplayName() { return fullName != null ? fullName : username; }
    @Override public String getRole()        { return "Admin"; }

    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getFullName() { return fullName; }

    public void setUsername(String u) { this.username = u; }
    public void setPassword(String p) { this.password = p; }
    public void setFullName(String f) { this.fullName = f; }
}

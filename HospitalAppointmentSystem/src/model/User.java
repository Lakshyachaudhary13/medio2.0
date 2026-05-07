package model;

/**
 * Abstract base class demonstrating Abstraction and Inheritance.
 * All role-based users extend this class.
 */
public abstract class User {
    protected int    id;
    protected String email;
    protected String phone;

    public User() {}

    public User(int id, String email, String phone) {
        this.id    = id;
        this.email = email;
        this.phone = phone;
    }

    // Abstract methods — must be implemented by subclasses (Polymorphism)
    public abstract String getDisplayName();
    public abstract String getRole();

    // Getters and Setters (Encapsulation)
    public int    getId()    { return id; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }

    public void setId(int id)          { this.id    = id; }
    public void setEmail(String email) { this.email = email; }
    public void setPhone(String phone) { this.phone = phone; }

    @Override
    public String toString() {
        return getRole() + "[id=" + id + ", email=" + email + "]";
    }
}

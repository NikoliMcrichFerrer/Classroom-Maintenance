package model;

public class User {
    private final String username;
    private final String password; // plain text is acceptable for a school project; say so in our docs
    private final String fullName;
    private final Role role;

    public User(String username, String password, String fullName, Role role) {
        this.username = username;
        this.password = password;
        this.fullName = fullName;
        this.role = role;
    }

    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getFullName() { return fullName; }
    public Role getRole() { return role; }
}
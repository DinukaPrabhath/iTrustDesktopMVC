package model;

import java.util.Objects;

/** Application user. Passwords are never held on this model. */
public class User {

    private int id;
    private String username;
    private String role;

    /** For creating a new user (id assigned by the database). */
    public User(String username, String role) {
        this.username = username;
        this.role = role;
    }

    /** For users loaded from the database. */
    public User(int id, String username, String role) {
        this(username, role);
        this.id = id;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    @Override
    public boolean equals(Object o) {
        return o instanceof User u && id == u.id
                && Objects.equals(username, u.username) && Objects.equals(role, u.role);
    }

    @Override
    public int hashCode() { return Objects.hash(id, username, role); }

    @Override
    public String toString() { return "User{id=" + id + ", username='" + username + "', role='" + role + "'}"; }
}

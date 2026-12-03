package com.company.model;

public class User {
    private long id;
    private long employeeId;
    private String username;
    private String passwordHash;
    private boolean active;
    private long roleId;

    public User(long id, long employeeId, String username, String passwordHash, boolean active, long roleId) {
        this.id = id;
        this.employeeId = employeeId;
        this.username = username;
        this.passwordHash = passwordHash;
        this.active = active;
        this.roleId = roleId;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(long employeeId) {
        this.employeeId = employeeId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public long getRoleId() {
        return roleId;
    }

    public void setRoleId(long roleId) {
        this.roleId = roleId;
    }

    @Override
    public String toString() {
        // The password hash is deliberately left out so it can never end up in a log.
        return "User{" +
                "id=" + id +
                ", employeeId=" + employeeId +
                ", username='" + username + '\'' +
                ", active=" + active +
                ", roleId=" + roleId +
                '}';
    }
}

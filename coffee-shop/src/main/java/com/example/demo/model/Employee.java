package com.example.demo.model;

import java.io.Serializable;
import java.util.Objects;

/**
 * Coffee shop employee. Every employee has a login (username + password).
 * Role "Manager" can open the admin panel, other roles open the staff panel.
 */
public class Employee implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private String name;
    private String surname;
    private String role;          // Barista, Cashier, Manager
    private double salary;
    private String username;
    private String password;      // plain text only from the form, never saved
    private String passwordHash;  // SHA-256 hash, saved in the database

    public Employee() {
    }

    public Employee(Long id, String name, String surname, String role, double salary) {
        this.id = id;
        this.name = name;
        this.surname = surname;
        this.role = role;
        this.salary = salary;
    }

    public boolean isManager() {
        return "Manager".equals(role);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getSurname() { return surname; }
    public void setSurname(String surname) { this.surname = surname; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public double getSalary() { return salary; }
    public void setSalary(double salary) { this.salary = salary; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Employee)) return false;
        Employee other = (Employee) o;
        return id != null && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    @Override
    public String toString() {
        // password and hash are not printed on purpose
        return "Employee{id=" + id + ", " + name + " " + surname + ", role=" + role + ", username=" + username + "}";
    }
}

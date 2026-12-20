package com.example.demo.service;

import com.example.demo.exception.NotFoundException;
import com.example.demo.exception.ValidationException;
import com.example.demo.model.Employee;
import com.example.demo.repository.EmployeeRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Business logic for employees and their logins.
 */
@Service
public class EmployeeService {

    public static final List<String> ROLES = List.of("Barista", "Cashier", "Manager");
    private static final int MIN_PASSWORD_LENGTH = 6;

    private final EmployeeRepository employeeRepository;

    public EmployeeService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    public List<Employee> getAll() {
        return employeeRepository.findAll();
    }

    public Employee getById(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Employee with id " + id + " not found"));
    }

    /**
     * Login check. Returns the employee if username and password are correct.
     * The same message for "no such user" and "wrong password" — so nobody can guess usernames.
     */
    public Employee login(String username, String password) {
        Employee employee = employeeRepository.findByUsername(username == null ? "" : username.trim())
                .orElseThrow(() -> new ValidationException("Wrong username or password."));
        if (!PasswordHasher.matches(password, employee.getPasswordHash())) {
            throw new ValidationException("Wrong username or password.");
        }
        employee.setPasswordHash(null); // the hash is not needed in the session
        return employee;
    }

    /** Creates a new employee (id == null) or updates an existing one. */
    public void save(Employee employee) {
        validate(employee);
        boolean newPassword = employee.getPassword() != null && !employee.getPassword().isBlank();

        if (employee.getId() == null) {
            if (!newPassword) {
                throw new ValidationException("Password is required for a new employee.");
            }
        } else if (!newPassword) {
            // editing without a new password: keep the old one
            employee.setPasswordHash(getById(employee.getId()).getPasswordHash());
        }

        if (newPassword) {
            if (employee.getPassword().length() < MIN_PASSWORD_LENGTH) {
                throw new ValidationException("Password must be at least " + MIN_PASSWORD_LENGTH + " characters.");
            }
            employee.setPasswordHash(PasswordHasher.hash(employee.getPassword()));
        }

        if (employee.getId() == null) {
            employeeRepository.insert(employee);
        } else {
            getById(employee.getId());
            employeeRepository.update(employee);
        }
    }

    /** @param currentUserId the logged-in manager — he cannot delete himself */
    public void delete(Long id, Long currentUserId) {
        getById(id);
        if (id.equals(currentUserId)) {
            throw new ValidationException("You cannot delete your own account.");
        }
        employeeRepository.deleteById(id);
    }

    private void validate(Employee e) {
        if (e.getName() == null || e.getName().isBlank()
                || e.getSurname() == null || e.getSurname().isBlank()) {
            throw new ValidationException("Name and surname are required.");
        }
        e.setName(e.getName().trim());
        e.setSurname(e.getSurname().trim());
        if (!ROLES.contains(e.getRole())) {
            throw new ValidationException("Role must be one of: " + ROLES);
        }
        if (e.getSalary() <= 0) {
            throw new ValidationException("Salary must be greater than 0.");
        }
        if (e.getUsername() == null || !e.getUsername().trim().matches("[A-Za-z0-9_]{3,30}")) {
            throw new ValidationException("Username: 3-30 letters, digits or _ (no spaces).");
        }
        e.setUsername(e.getUsername().trim());
        if (employeeRepository.existsByUsername(e.getUsername(), e.getId())) {
            throw new ValidationException("Username '" + e.getUsername() + "' is already taken.");
        }
    }
}

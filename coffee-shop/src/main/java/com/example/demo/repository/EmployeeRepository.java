package com.example.demo.repository;

import com.example.demo.model.Employee;

import java.util.List;
import java.util.Optional;

/**
 * Database operations for employees.
 */
public interface EmployeeRepository {
    List<Employee> findAll();
    Optional<Employee> findById(Long id);
    Optional<Employee> findByUsername(String username);
    boolean existsByUsername(String username, Long excludeId);
    void insert(Employee employee);
    void update(Employee employee);
    void deleteById(Long id);
}
